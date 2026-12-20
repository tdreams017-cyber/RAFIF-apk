package com.rafif.core.data

import android.content.Context
import com.rafif.core.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class RafifRepository(
    internal val db: FirebaseFirestore,
    internal val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(
                context.resources.getIdentifier("firestore_database_id", "string", context.packageName)
                    .takeIf { it != 0 } ?: R.string.firestore_database_id
            )
        )
    )

    internal fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    internal fun <T> Flow<T>.logAndRethrow(op: OperationType, path: String, expectedUid: String? = null): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val ex = firestoreError ?: (error as? Exception)
            val stillValid = expectedUid == null || auth.currentUser?.uid == expectedUid
            if (ex != null && stillValid) {
                handleFirestoreError(ex, op, path)
            }
            throw error
        }

    // --- Profile & RBAC Membership ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snap -> snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(OperationType.GET, "users/$userId", userId)

    fun observeAdminMembership(userId: String): Flow<AdminMember?> =
        db.collection("admins").document(userId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(AdminMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { emit(null) }

    fun observeCaptainProfile(captainId: String): Flow<Captain?> =
        db.collection("captains").document(captainId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) null
                else snap.toObject(Captain::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { emit(null) }

    suspend fun ensureUserProfile(
        displayName: String,
        email: String,
        photoUrl: String,
        preferredLang: String,
        entryApp: String = "CUSTOMER"
    ): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val safeEntryApp = if (entryApp in listOf("CUSTOMER", "ADMIN", "CAPTAIN", "UNIFIED")) entryApp else "CUSTOMER"
            val snap = ref.get().await()
            if (!snap.exists()) {
                val safeName = displayName.ifBlank { email.substringBefore("@").ifBlank { "RAFIF Guest" } }.take(80)
                val safeEmail = email.ifBlank { "$uid@rafif.app" }.take(120)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "photoUrl" to photoUrl.take(500),
                    "loyaltyPoints" to 0L,
                    "preferredLang" to if (preferredLang == "en") "en" else "ar",
                    "accountStatus" to "ACTIVE",
                    "lastEntryApp" to safeEntryApp,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val existingEntry = snap.getString("lastEntryApp").orEmpty()
                if (existingEntry != safeEntryApp) {
                    ref.update(
                        mapOf(
                            "lastEntryApp" to safeEntryApp,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(displayName: String, phone: String, preferredLang: String): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.update(
                mapOf(
                    "displayName" to displayName.trim().take(80).ifBlank { "RAFIF Member" },
                    "phone" to phone.trim().take(30),
                    "preferredLang" to if (preferredLang == "en") "en" else "ar",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAccountDoc(): Result<Unit> {
        var docPath = "users/unknown"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Public-for-signed-in Catalog & Settings ---
    fun observeCategories(): Flow<List<Category>> =
        db.collection("categories")
            .snapshots()
            .map { snap ->
                snap.toObjects(Category::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logAndRethrow(OperationType.LIST, "categories")

    fun observeProducts(): Flow<List<Product>> =
        db.collection("products")
            .snapshots()
            .map { snap -> snap.toObjects(Product::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(OperationType.LIST, "products")

    fun observeBanners(): Flow<List<Banner>> =
        db.collection("banners")
            .snapshots()
            .map { snap ->
                snap.toObjects(Banner::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.sortOrder }
            }
            .logAndRethrow(OperationType.LIST, "banners")

    fun observeCoupons(): Flow<List<Coupon>> =
        db.collection("coupons")
            .snapshots()
            .map { snap -> snap.toObjects(Coupon::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .logAndRethrow(OperationType.LIST, "coupons")

    fun observeReviews(): Flow<List<Review>> =
        db.collection("reviews")
            .snapshots()
            .map { snap ->
                snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "reviews")

    fun observeSystemSettings(): Flow<SystemSettings> =
        db.collection("systemSettings").document("platform")
            .snapshots()
            .map { snap ->
                if (!snap.exists()) SystemSettings.default()
                else snap.toObject(SystemSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: SystemSettings.default()
            }
            .catch { emit(SystemSettings.default()) }

    // --- User Subcollections ---
    fun observeCart(userId: String): Flow<List<CartItem>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("cart")
                .snapshots()
                .map { snap -> snap.toObjects(CartItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "users/$userId/cart", userId)
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("favorites")
                .snapshots()
                .map { snap -> snap.toObjects(FavoriteItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "users/$userId/favorites", userId)
        )
    }

    fun observeAddresses(userId: String): Flow<List<Address>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("addresses")
                .snapshots()
                .map { snap -> snap.toObjects(Address::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(OperationType.LIST, "users/$userId/addresses", userId)
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .snapshots()
                .map { snap ->
                    snap.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(OperationType.LIST, "users/$userId/notifications", userId)
        )
    }

    fun observeAdminNotifications(): Flow<List<AdminNotification>> =
        db.collection("admin_notifications")
            .snapshots()
            .map { snap ->
                snap.toObjects(AdminNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .catch { emit(emptyList()) }

    fun observeSupportMessages(userId: String): Flow<List<SupportMessage>> = flow {
        emitAll(
            db.collection("users").document(userId).collection("support_messages")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SupportMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logAndRethrow(OperationType.LIST, "users/$userId/support_messages", userId)
        )
    }

    fun observeCustomerOrders(userId: String): Flow<List<Order>> =
        db.collection("orders")
            .whereEqualTo("customerId", userId)
            .snapshots()
            .map { snap ->
                snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
            .logAndRethrow(OperationType.LIST, "orders", userId)

    // --- Cart & Wishlist ---
    suspend fun addToCart(
        product: Product,
        size: String,
        color: String,
        quantity: Long = 1L
    ): Result<Unit> {
        var docPath = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            val safeKey = "${product.id}_${size}_${color}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
            val ref = db.collection("users").document(uid).collection("cart").document(safeKey)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                val prevQty = existing.getLong("quantity") ?: 1L
                val newQty = (prevQty + quantity).coerceIn(1L, 99L)
                ref.update(mapOf("quantity" to newQty, "updatedAt" to FieldValue.serverTimestamp())).await()
            } else {
                val payload = mapOf(
                    "productId" to product.id.ifBlank { "prod_item" },
                    "nameAr" to product.nameAr.take(120),
                    "nameEn" to product.nameEn.take(120),
                    "imageKey" to product.imageKey.take(240000),
                    "unitPriceIqd" to product.priceIqd.coerceAtLeast(0L),
                    "quantity" to quantity.coerceIn(1L, 99L),
                    "selectedSize" to size.take(30),
                    "selectedColor" to color.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCartQuantity(cartItemId: String, quantity: Long): Result<Unit> {
        var docPath = "users/unknown/cart/$cartItemId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("cart").document(cartItemId)
            docPath = ref.path
            if (quantity <= 0L) {
                ref.delete().await()
            } else {
                ref.update(mapOf("quantity" to quantity.coerceIn(1L, 99L), "updatedAt" to FieldValue.serverTimestamp())).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearCart(): Result<Unit> {
        var path = "users/unknown/cart"
        return try {
            val uid = requireUserId()
            path = "users/$uid/cart"
            val snap = db.collection("users").document(uid).collection("cart").get().await()
            val batch = db.batch()
            snap.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(product: Product, currentlyFavorite: Boolean): Result<Unit> {
        var docPath = "users/unknown/favorites/${product.id}"
        return try {
            val uid = requireUserId()
            val safeId = product.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "prod_fav" }
            val ref = db.collection("users").document(uid).collection("favorites").document(safeId)
            docPath = ref.path
            if (currentlyFavorite) {
                ref.delete().await()
            } else {
                val payload = mapOf(
                    "productId" to safeId,
                    "nameAr" to product.nameAr.take(120),
                    "nameEn" to product.nameEn.take(120),
                    "priceIqd" to product.priceIqd.coerceAtLeast(0L),
                    "imageKey" to product.imageKey.take(240000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // --- Addresses ---
    suspend fun saveAddress(address: Address): Result<Unit> {
        var docPath = "users/unknown/addresses"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("addresses")
            val ref = if (address.id.isNotBlank()) col.document(address.id) else col.document("addr_${UUID.randomUUID().toString().take(8)}")
            docPath = ref.path
            val exists = ref.get().await().exists()
            if (exists) {
                ref.update(
                    mapOf(
                        "label" to address.label.trim().take(40).ifBlank { "Home" },
                        "city" to address.city.trim().take(60).ifBlank { "Baghdad" },
                        "district" to address.district.trim().take(80).ifBlank { "Mansour" },
                        "street" to address.street.trim().take(120).ifBlank { "St 14" },
                        "landmark" to address.landmark.trim().take(120),
                        "phone" to address.phone.trim().take(30).ifBlank { "07700000000" },
                        "lat" to address.lat,
                        "lng" to address.lng,
                        "primaryAddress" to address.primaryAddress,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "label" to address.label.trim().take(40).ifBlank { "Home" },
                        "city" to address.city.trim().take(60).ifBlank { "Baghdad" },
                        "district" to address.district.trim().take(80).ifBlank { "Mansour" },
                        "street" to address.street.trim().take(120).ifBlank { "St 14" },
                        "landmark" to address.landmark.trim().take(120),
                        "phone" to address.phone.trim().take(30).ifBlank { "07700000000" },
                        "lat" to address.lat,
                        "lng" to address.lng,
                        "primaryAddress" to address.primaryAddress,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(addressId: String): Result<Unit> {
        var docPath = "users/unknown/addresses/$addressId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("addresses").document(addressId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- Orders (with atomic stock decrement + inventory logs) ---
    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        deliveryZone: String,
        items: List<CartItem>,
        couponCode: String,
        subtotalIqd: Long,
        deliveryFeeIqd: Long,
        discountIqd: Long
    ): Result<String> {
        var docPath = "orders"
        return try {
            val uid = requireUserId()
            if (items.isEmpty()) return Result.failure(IllegalStateException("Cart is empty"))
            val orderId = "ord_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            val orderNumber = "RF-${(100000..999999).random()}"
            val orderRef = db.collection("orders").document(orderId)
            docPath = orderRef.path
            val total = (subtotalIqd + deliveryFeeIqd - discountIqd).coerceAtLeast(0L)
            val summary = items.take(50).map { "${it.nameEn.ifBlank { it.nameAr }} x${it.quantity}" }
            val safeCustomerName = customerName.trim().take(100).ifBlank { "RAFIF Customer" }

            db.runTransaction { tx ->
                // Read existing product docs first (Firestore transaction requirement: reads before writes)
                val productSnapshots = items.distinctBy { it.productId }.mapNotNull { item ->
                    if (item.productId.isBlank()) null
                    else {
                        val ref = db.collection("products").document(item.productId)
                        Triple(item, ref, tx.get(ref))
                    }
                }

                val orderPayload = mutableMapOf<String, Any>(
                    "orderNumber" to orderNumber,
                    "customerId" to uid,
                    "customerName" to safeCustomerName,
                    "customerPhone" to customerPhone.trim().take(30).ifBlank { "07700000000" },
                    "deliveryAddress" to deliveryAddress.trim().take(300).ifBlank { "Baghdad, Mansour" },
                    "deliveryZone" to deliveryZone.trim().take(80),
                    "status" to "RECEIVED",
                    "paymentMethod" to "COD",
                    "subtotalIqd" to subtotalIqd.coerceAtLeast(0L),
                    "deliveryFeeIqd" to deliveryFeeIqd.coerceAtLeast(0L),
                    "discountIqd" to discountIqd.coerceAtLeast(0L),
                    "totalIqd" to total,
                    "itemCount" to items.sumOf { it.quantity }.coerceIn(1L, 200L),
                    "itemsSummary" to summary,
                    "statusHistory" to listOf("RECEIVED"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (couponCode.isNotBlank()) orderPayload["couponCode"] = couponCode.trim().take(30)
                tx.set(orderRef, orderPayload)

                // Atomically decrement stock & log movement for persisted products
                val totalQtyByProduct = items.groupBy { it.productId }.mapValues { (_, list) -> list.sumOf { it.quantity } }
                productSnapshots.forEach { (item, prodRef, snap) ->
                    if (snap.exists()) {
                        val currentStock = snap.getLong("stock") ?: 0L
                        val dec = (totalQtyByProduct[item.productId] ?: 1L).coerceAtLeast(1L)
                        if (currentStock > 0L) {
                            val newStock = (currentStock - dec).coerceAtLeast(0L)
                            if (newStock < currentStock) {
                                tx.update(
                                    prodRef,
                                    mapOf(
                                        "stock" to newStock,
                                        "updatedAt" to FieldValue.serverTimestamp()
                                    )
                                )
                                val logId = "inv_${UUID.randomUUID().toString().replace("-", "").take(10)}"
                                val logRef = db.collection("inventoryLogs").document(logId)
                                tx.set(
                                    logRef,
                                    mapOf(
                                        "productId" to item.productId.take(128),
                                        "productName" to item.nameEn.ifBlank { item.nameAr }.take(120),
                                        "change" to -(currentStock - newStock),
                                        "previousStock" to currentStock,
                                        "newStock" to newStock,
                                        "reason" to "ORDER_PLACED",
                                        "actorId" to uid,
                                        "actorName" to safeCustomerName.take(100),
                                        "createdAt" to FieldValue.serverTimestamp()
                                    )
                                )
                            }
                        }
                    }
                }
                null
            }.await()

            clearCart()
            createNotification(
                userId = uid,
                titleAr = "تم تأكيد طلبكِ $orderNumber",
                titleEn = "Order $orderNumber Confirmed",
                bodyAr = "نشكركِ للتسوق من رَفِيف. سنبدأ بتجهيز طلبكِ فوراً.",
                bodyEn = "Thank you for shopping with RAFIF. We're preparing your order now.",
                category = "ORDER"
            )
            createAdminNotification(
                type = "NEW_ORDER",
                titleAr = "طلب جديد $orderNumber",
                titleEn = "New Order $orderNumber",
                bodyAr = "$safeCustomerName • $deliveryAddress",
                bodyEn = "$safeCustomerName • $deliveryAddress",
                targetId = orderNumber
            )
            Result.success(orderNumber)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun cancelCustomerOrder(order: Order): Result<Unit> {
        var docPath = "orders/${order.id}"
        return try {
            requireUserId()
            val ref = db.collection("orders").document(order.id)
            docPath = ref.path
            val updatedHistory = (order.statusHistory + "CANCELLED").takeLast(30)
            ref.update(
                mapOf(
                    "status" to OrderStatus.CANCELLED.name,
                    "statusHistory" to updatedHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    // --- Notifications, Support, Reviews, Complaints ---
    suspend fun createNotification(
        userId: String,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String,
        category: String = "SYSTEM"
    ): Result<Unit> {
        var docPath = "users/$userId/notifications"
        return try {
            val id = "ntf_${UUID.randomUUID().toString().take(8)}"
            val ref = db.collection("users").document(userId).collection("notifications").document(id)
            docPath = ref.path
        val safeCategory = if (category in listOf("ORDER", "PROMO", "DELIVERY", "STAFF", "ALERT", "SYSTEM")) category else "SYSTEM"
            val cleanTitleAr = if (safeCategory == "STAFF") titleAr else titleAr.replace("RAFIF ADMIN", "RAFIF", ignoreCase = true).replace("تطبيق الإدارة", "رَفِيف")
            val cleanTitleEn = if (safeCategory == "STAFF") titleEn else titleEn.replace("RAFIF ADMIN", "RAFIF", ignoreCase = true)
            val cleanBodyAr = if (safeCategory == "STAFF") bodyAr else bodyAr.replace("RAFIF ADMIN", "RAFIF", ignoreCase = true).replace("تطبيق الإدارة", "رَفِيف")
            val cleanBodyEn = if (safeCategory == "STAFF") bodyEn else bodyEn.replace("RAFIF ADMIN", "RAFIF", ignoreCase = true)
            ref.set(
                mapOf(
                    "titleAr" to cleanTitleAr.take(120),
                    "titleEn" to cleanTitleEn.take(120),
                    "bodyAr" to cleanBodyAr.take(300),
                    "bodyEn" to cleanBodyEn.take(300),
                    "category" to safeCategory,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createAdminNotification(
        type: String,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String,
        targetId: String = ""
    ): Result<Unit> {
        var docPath = "admin_notifications"
        return try {
            val uid = requireUserId()
            val id = "admntf_${UUID.randomUUID().toString().take(8)}"
            val ref = db.collection("admin_notifications").document(id)
            docPath = ref.path
            val safeType = if (type in listOf("NEW_ORDER", "NEW_COMPLAINT", "CAPTAIN_SIGNUP", "DELIVERY_FAILED", "LOW_STOCK", "SYSTEM")) type else "SYSTEM"
            val payload = mutableMapOf<String, Any>(
                "type" to safeType,
                "titleAr" to titleAr.take(120),
                "titleEn" to titleEn.take(120),
                "bodyAr" to bodyAr.take(300),
                "bodyEn" to bodyEn.take(300),
                "actorId" to uid,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (targetId.isNotBlank()) payload["targetId"] = targetId.take(128)
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notificationId: String): Result<Unit> {
        var docPath = "users/unknown/notifications/$notificationId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("notifications").document(notificationId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllNotificationsRead(notificationIds: List<String>): Result<Unit> {
        var docPath = "users/unknown/notifications"
        return try {
            val uid = requireUserId()
            docPath = "users/$uid/notifications"
            if (notificationIds.isNotEmpty()) {
                val batch = db.batch()
                notificationIds.distinct().take(100).forEach { id ->
                    val ref = db.collection("users").document(uid).collection("notifications").document(id)
                    batch.delete(ref)
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAdminNotificationRead(notificationId: String): Result<Unit> {
        var docPath = "admin_notifications/$notificationId"
        return try {
            requireUserId()
            val ref = db.collection("admin_notifications").document(notificationId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markAllAdminNotificationsRead(notificationIds: List<String>): Result<Unit> {
        val docPath = "admin_notifications"
        return try {
            requireUserId()
            if (notificationIds.isNotEmpty()) {
                val batch = db.batch()
                notificationIds.distinct().take(100).forEach { id ->
                    batch.delete(db.collection("admin_notifications").document(id))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendSupportMessage(text: String, sender: String = "CUSTOMER", targetUserId: String? = null): Result<Unit> {
        var docPath = "users/unknown/support_messages"
        return try {
            val uid = targetUserId ?: requireUserId()
            val id = "msg_${UUID.randomUUID().toString().take(8)}"
            val ref = db.collection("users").document(uid).collection("support_messages").document(id)
            docPath = ref.path
            ref.set(
                mapOf(
                    "sender" to sender,
                    "text" to text.trim().take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (sender == "SUPPORT" && !targetUserId.isNullOrBlank()) {
                createNotification(
                    userId = targetUserId,
                    titleAr = "رد جديد من خدمة عملاء رَفِيف",
                    titleEn = "New Reply from RAFIF Concierge",
                    bodyAr = text.trim().take(200),
                    bodyEn = text.trim().take(200),
                    category = "ALERT"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addReview(productId: String, userName: String, rating: Int, comment: String): Result<Unit> {
        var docPath = "reviews"
        return try {
            val uid = requireUserId()
            val id = "rev_${UUID.randomUUID().toString().take(8)}"
            val ref = db.collection("reviews").document(id)
            docPath = ref.path
            ref.set(
                mapOf(
                    "productId" to productId.take(128),
                    "userId" to uid,
                    "userName" to userName.trim().take(80).ifBlank { "RAFIF Member" },
                    "rating" to rating.coerceIn(1, 5).toLong(),
                    "comment" to comment.trim().take(500),
                    "approved" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitComplaint(userName: String, orderNumber: String, subject: String, details: String): Result<Unit> {
        var docPath = "complaints"
        return try {
            val uid = requireUserId()
            val id = "cmp_${UUID.randomUUID().toString().take(8)}"
            val ref = db.collection("complaints").document(id)
            docPath = ref.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "userName" to userName.take(80).ifBlank { "Customer" },
                "subject" to subject.trim().take(120),
                "details" to details.trim().take(600),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (orderNumber.isNotBlank()) payload["orderNumber"] = orderNumber.take(40)
            ref.set(payload).await()
            createAdminNotification(
                type = "NEW_COMPLAINT",
                titleAr = "بلاغ جديد: ${subject.trim().take(60)}",
                titleEn = "New Support Report: ${subject.trim().take(60)}",
                bodyAr = "${userName.take(40)} • ${details.trim().take(150)}",
                bodyEn = "${userName.take(40)} • ${details.trim().take(150)}",
                targetId = id
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
