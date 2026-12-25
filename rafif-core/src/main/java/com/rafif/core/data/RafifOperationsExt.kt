package com.rafif.core.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

// --- Admin & Captain Real-time Streams ---

fun RafifRepository.observeAllOrders(): Flow<List<Order>> =
    db.collection("orders")
        .snapshots()
        .map { snap ->
            snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logAndRethrow(OperationType.LIST, "orders")

fun RafifRepository.observeCaptainOrders(captainId: String): Flow<List<Order>> =
    db.collection("orders")
        .whereEqualTo("captainId", captainId)
        .snapshots()
        .map { snap ->
            snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logAndRethrow(OperationType.LIST, "orders", captainId)

fun RafifRepository.observeCaptainAvailableOrders(): Flow<List<Order>> =
    db.collection("orders")
        .whereEqualTo("status", OrderStatus.READY_FOR_PICKUP.name)
        .snapshots()
        .map { snap ->
            snap.toObjects(Order::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { emit(emptyList()) }

fun RafifRepository.observeCaptains(): Flow<List<Captain>> =
    db.collection("captains")
        .snapshots()
        .map { snap -> snap.toObjects(Captain::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "captains")

fun RafifRepository.observeAllUsers(): Flow<List<UserProfile>> =
    db.collection("users")
        .snapshots()
        .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .logAndRethrow(OperationType.LIST, "users")

fun RafifRepository.observeComplaints(): Flow<List<Complaint>> =
    db.collection("complaints")
        .snapshots()
        .map { snap ->
            snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .logAndRethrow(OperationType.LIST, "complaints")

fun RafifRepository.observeAdmins(): Flow<List<AdminMember>> =
    db.collection("admins")
        .snapshots()
        .map { snap -> snap.toObjects(AdminMember::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
        .catch { emit(emptyList()) }

fun RafifRepository.observeInventoryLogs(): Flow<List<InventoryLog>> =
    db.collection("inventoryLogs")
        .snapshots()
        .map { snap ->
            snap.toObjects(InventoryLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { emit(emptyList()) }

fun RafifRepository.observeAuditLogs(): Flow<List<AuditLog>> =
    db.collection("auditLogs")
        .snapshots()
        .map { snap ->
            snap.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }
        .catch { emit(emptyList()) }

// --- Admin Audit Trail Helper ---

suspend fun RafifRepository.recordAuditLog(
    actorEmail: String,
    actorRole: String,
    action: String,
    targetCollection: String,
    targetId: String,
    details: String
) {
    try {
        val uid = requireUserId()
        val id = "aud_${UUID.randomUUID().toString().replace("-", "").take(10)}"
        db.collection("auditLogs").document(id).set(
            mapOf(
                "actorId" to uid,
                "actorEmail" to actorEmail.ifBlank { "$uid@rafif.app" }.take(120),
                "actorRole" to actorRole.take(40),
                "action" to action.take(100),
                "targetCollection" to targetCollection.take(60),
                "targetId" to targetId.take(128),
                "details" to details.take(500),
                "createdAt" to FieldValue.serverTimestamp()
            )
        ).await()
    } catch (_: Exception) {
        // Never fail primary user/admin flow if audit log write rejects in preview mode
    }
}

// --- Admin Order, Catalog, Marketing, Fleet, RBAC & Settings Mutations ---

suspend fun RafifRepository.adminUpdateOrderStatus(
    order: Order,
    newStatus: OrderStatus,
    captainId: String? = null,
    captainName: String? = null,
    actorEmail: String = "",
    actorRole: String = "ADMIN"
): Result<Unit> {
    var docPath = "orders/${order.id}"
    return try {
        requireUserId()
        val ref = db.collection("orders").document(order.id)
        docPath = ref.path
        val history = (order.statusHistory + newStatus.name).takeLast(30)
        val payload = mutableMapOf<String, Any>(
            "status" to newStatus.name,
            "statusHistory" to history,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (captainId != null) payload["captainId"] = captainId.take(128)
        if (captainName != null) payload["captainName"] = captainName.take(100)
        ref.update(payload).await()

        createNotification(
            userId = order.customerId,
            titleAr = "تحديث طلب ${order.orderNumber}: ${newStatus.labelAr}",
            titleEn = "Order ${order.orderNumber}: ${newStatus.labelEn}",
            bodyAr = if (!captainName.isNullOrBlank()) "الكابتن المعين: $captainName" else "تم تحديث حالة طلبكِ بنجاح.",
            bodyEn = if (!captainName.isNullOrBlank()) "Assigned Captain: $captainName" else "Your order status has been updated.",
            category = "ORDER"
        )
        if (!captainId.isNullOrBlank()) {
            createNotification(
                userId = captainId,
                titleAr = "مهمة توصيل جديدة • ${order.orderNumber}",
                titleEn = "New Delivery Assignment • ${order.orderNumber}",
                bodyAr = "${order.customerName} • ${order.deliveryAddress}",
                bodyEn = "${order.customerName} • ${order.deliveryAddress}",
                category = "DELIVERY"
            )
        }
        recordAuditLog(actorEmail, actorRole, "ORDER_${newStatus.name}", "orders", order.id, "Order ${order.orderNumber} -> ${newStatus.name}")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveProduct(
    product: Product,
    actorEmail: String = "",
    actorRole: String = "PRODUCT_MANAGER"
): Result<Unit> {
    var docPath = "products"
    return try {
        val uid = requireUserId()
        val docId = product.id.ifBlank { "prod_${UUID.randomUUID().toString().take(8)}" }
        val ref = db.collection("products").document(docId)
        docPath = ref.path
        val snap = ref.get().await()
        val primaryImage = product.imageKey.take(240000).ifBlank { "fashion" }
        val boundedGallery = product.galleryKeys
            .map { it.take(180000) }
            .filter { it.isNotBlank() }
            .take(4)
            .ifEmpty { listOf(primaryImage) }
        if (snap.exists()) {
            val prevStock = snap.getLong("stock") ?: product.stock
            ref.update(
                mapOf(
                    "nameAr" to product.nameAr.take(120),
                    "nameEn" to product.nameEn.take(120),
                    "descriptionAr" to product.descriptionAr.take(1000),
                    "descriptionEn" to product.descriptionEn.take(1000),
                    "categoryId" to product.categoryId.take(128),
                    "priceIqd" to product.priceIqd.coerceAtLeast(0L),
                    "originalPriceIqd" to product.originalPriceIqd.coerceAtLeast(0L),
                    "discountPercent" to product.discountPercent.coerceIn(0L, 95L),
                    "stock" to product.stock.coerceAtLeast(0L),
                    "imageKey" to primaryImage,
                    "galleryKeys" to boundedGallery,
                    "tag" to product.tag,
                    "active" to product.active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            if (prevStock != product.stock) {
                db.collection("inventoryLogs").document("inv_${UUID.randomUUID().toString().take(8)}").set(
                    mapOf(
                        "productId" to docId,
                        "productName" to product.nameEn.ifBlank { product.nameAr }.take(120),
                        "change" to (product.stock - prevStock),
                        "previousStock" to prevStock,
                        "newStock" to product.stock,
                        "reason" to "ADMIN_STOCK_UPDATE",
                        "actorId" to uid,
                        "actorName" to actorEmail.ifBlank { "Admin" }.take(100),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            recordAuditLog(actorEmail, actorRole, "UPDATE_PRODUCT", "products", docId, product.nameEn)
        } else {
            ref.set(
                mapOf(
                    "nameAr" to product.nameAr.take(120),
                    "nameEn" to product.nameEn.take(120),
                    "descriptionAr" to product.descriptionAr.take(1000),
                    "descriptionEn" to product.descriptionEn.take(1000),
                    "categoryId" to product.categoryId.take(128).ifBlank { "cat_women_clothing" },
                    "priceIqd" to product.priceIqd.coerceAtLeast(0L),
                    "originalPriceIqd" to product.originalPriceIqd.coerceAtLeast(0L),
                    "discountPercent" to product.discountPercent.coerceIn(0L, 95L),
                    "stock" to product.stock.coerceAtLeast(0L),
                    "rating" to product.rating.coerceIn(0.0, 5.0),
                    "reviewCount" to product.reviewCount.coerceAtLeast(0L),
                    "imageKey" to primaryImage,
                    "galleryKeys" to boundedGallery,
                    "sizes" to product.sizes.ifEmpty { listOf("S", "M", "L") },
                    "colors" to product.colors.ifEmpty { listOf("#A71950", "#FCE5ED") },
                    "tag" to product.tag.ifBlank { "NEW_ARRIVAL" },
                    "active" to product.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            recordAuditLog(actorEmail, actorRole, "CREATE_PRODUCT", "products", docId, product.nameEn)
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.deleteProduct(productId: String, actorEmail: String = "", actorRole: String = "PRODUCT_MANAGER"): Result<Unit> {
    var docPath = "products/$productId"
    return try {
        requireUserId()
        val ref = db.collection("products").document(productId)
        docPath = ref.path
        ref.delete().await()
        recordAuditLog(actorEmail, actorRole, "DELETE_PRODUCT", "products", productId, "Deleted product")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.deleteProducts(productIds: List<String>, actorEmail: String = "", actorRole: String = "PRODUCT_MANAGER"): Result<Int> {
    val docPath = "products"
    return try {
        requireUserId()
        val distinct = productIds.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        distinct.chunked(200).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { pid ->
                batch.delete(db.collection("products").document(pid))
            }
            batch.commit().await()
        }
        recordAuditLog(actorEmail, actorRole, "DELETE_PRODUCTS_BATCH", "products", "batch_${distinct.size}", "Deleted ${distinct.size} products")
        Result.success(distinct.size)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveCategory(category: Category, actorEmail: String = "", actorRole: String = "PRODUCT_MANAGER"): Result<Unit> {
    var docPath = "categories"
    return try {
        requireUserId()
        val docId = category.id.ifBlank { "cat_${UUID.randomUUID().toString().take(8)}" }
        val ref = db.collection("categories").document(docId)
        docPath = ref.path
        val exists = ref.get().await().exists()
        val base = mutableMapOf<String, Any>(
            "nameAr" to category.nameAr.take(60),
            "nameEn" to category.nameEn.take(60),
            "iconKey" to category.iconKey.take(40).ifBlank { "local_mall" },
            "imageKey" to category.imageKey.take(240000).ifBlank { "fashion" },
            "sortOrder" to category.sortOrder.coerceIn(0L, 1000L),
            "visible" to category.visible,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (category.parentId.isNotBlank()) base["parentId"] = category.parentId.take(128)
        if (exists) {
            ref.update(base).await()
        } else {
            base["createdAt"] = FieldValue.serverTimestamp()
            ref.set(base).await()
        }
        recordAuditLog(actorEmail, actorRole, "SAVE_CATEGORY", "categories", docId, category.nameEn)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.deleteCategory(categoryId: String, actorEmail: String = "", actorRole: String = "PRODUCT_MANAGER"): Result<Unit> {
    var docPath = "categories/$categoryId"
    return try {
        requireUserId()
        val ref = db.collection("categories").document(categoryId)
        docPath = ref.path
        ref.delete().await()
        recordAuditLog(actorEmail, actorRole, "DELETE_CATEGORY", "categories", categoryId, "Deleted category $categoryId")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.restoreDefaultCategories(
    replaceCustom: Boolean,
    actorEmail: String = "",
    actorRole: String = "PRODUCT_MANAGER"
): Result<Unit> {
    val docPath = "categories"
    return try {
        requireUserId()
        val defaultIds = SeedCatalog.categories.map { it.first }.toSet()
        val existingSnap = db.collection("categories").get().await()
        val batch = db.batch()
        if (replaceCustom) {
            existingSnap.documents.forEach { doc ->
                if (!defaultIds.contains(doc.id)) {
                    batch.delete(doc.reference)
                }
            }
        }
        SeedCatalog.categories.forEach { (id, cat, _) ->
            val catMap = mutableMapOf<String, Any>(
                "nameAr" to cat.nameAr,
                "nameEn" to cat.nameEn,
                "iconKey" to cat.iconKey,
                "imageKey" to cat.imageKey,
                "sortOrder" to cat.sortOrder,
                "visible" to cat.visible,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cat.parentId.isNotBlank()) catMap["parentId"] = cat.parentId
            batch.set(db.collection("categories").document(id), catMap)
        }
        batch.commit().await()
        recordAuditLog(
            actorEmail,
            actorRole,
            if (replaceCustom) "RESET_DEFAULT_CATEGORIES" else "RESTORE_DEFAULT_CATEGORIES",
            "categories",
            "defaults_${SeedCatalog.categories.size}",
            if (replaceCustom) "Replaced all categories with 20 defaults" else "Restored 20 default categories"
        )
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveCoupon(coupon: Coupon, actorEmail: String = "", actorRole: String = "ADMIN"): Result<Unit> {
    var docPath = "coupons"
    return try {
        requireUserId()
        val docId = coupon.id.ifBlank { "cpn_${UUID.randomUUID().toString().take(8)}" }
        val ref = db.collection("coupons").document(docId)
        docPath = ref.path
        val exists = ref.get().await().exists()
        val payload = mutableMapOf<String, Any>(
            "code" to coupon.code.uppercase().take(30),
            "titleAr" to coupon.titleAr.take(100),
            "titleEn" to coupon.titleEn.take(100),
            "discountPercent" to coupon.discountPercent.coerceIn(1L, 90L),
            "minOrderIqd" to coupon.minOrderIqd.coerceAtLeast(0L),
            "active" to coupon.active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (exists) {
            ref.update(payload).await()
        } else {
            payload["createdAt"] = FieldValue.serverTimestamp()
            ref.set(payload).await()
        }
        recordAuditLog(actorEmail, actorRole, "SAVE_COUPON", "coupons", docId, coupon.code)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveBanner(banner: Banner, actorEmail: String = "", actorRole: String = "ADMIN"): Result<Unit> {
    var docPath = "banners"
    return try {
        requireUserId()
        val docId = banner.id.ifBlank { "ban_${UUID.randomUUID().toString().take(8)}" }
        val ref = db.collection("banners").document(docId)
        docPath = ref.path
        val exists = ref.get().await().exists()
        val payload = mutableMapOf<String, Any>(
            "titleAr" to banner.titleAr.take(100),
            "titleEn" to banner.titleEn.take(100),
            "subtitleAr" to banner.subtitleAr.take(200),
            "subtitleEn" to banner.subtitleEn.take(200),
            "imageKey" to banner.imageKey.take(240000).ifBlank { "hero" },
            "targetCategoryId" to banner.targetCategoryId.take(128),
            "sortOrder" to banner.sortOrder.coerceIn(0L, 100L),
            "active" to banner.active,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (exists) {
            ref.update(payload).await()
        } else {
            payload["createdAt"] = FieldValue.serverTimestamp()
            ref.set(payload).await()
        }
        recordAuditLog(actorEmail, actorRole, "SAVE_BANNER", "banners", docId, banner.titleEn)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.broadcastNotification(
    userIds: List<String>,
    titleAr: String,
    titleEn: String,
    bodyAr: String,
    bodyEn: String,
    category: String = "PROMO",
    actorEmail: String = "",
    actorRole: String = "ADMIN"
): Result<Int> {
    return try {
        requireUserId()
        val distinct = userIds.distinct().take(100)
        distinct.forEach { targetUid ->
            createNotification(targetUid, titleAr, titleEn, bodyAr, bodyEn, category = category)
        }
        recordAuditLog(actorEmail, actorRole, "SEND_NOTIFICATION", "notifications", "batch_${distinct.size}", titleEn)
        Result.success(distinct.size)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveCaptain(captain: Captain, actorEmail: String = "", actorRole: String = "ADMIN"): Result<Unit> {
    var docPath = "captains"
    return try {
        requireUserId()
        val docId = captain.captainId.ifBlank { captain.id }.ifBlank { "cap_${UUID.randomUUID().toString().take(8)}" }
        val ref = db.collection("captains").document(docId)
        docPath = ref.path
        val exists = ref.get().await().exists()
        if (exists) {
            ref.update(
                mapOf(
                    "name" to captain.name.take(80),
                    "phone" to captain.phone.take(30),
                    "vehicle" to captain.vehicle.take(80),
                    "zone" to captain.zone.take(80),
                    "online" to captain.online,
                    "active" to captain.active,
                    "completedDeliveries" to captain.completedDeliveries.coerceAtLeast(0L),
                    "earningsIqd" to captain.earningsIqd.coerceAtLeast(0L),
                    "rating" to captain.rating.coerceIn(0.0, 5.0),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "captainId" to docId,
                    "name" to captain.name.take(80),
                    "phone" to captain.phone.take(30),
                    "vehicle" to captain.vehicle.take(80),
                    "zone" to captain.zone.take(80),
                    "online" to captain.online,
                    "active" to captain.active,
                    "completedDeliveries" to captain.completedDeliveries.coerceAtLeast(0L),
                    "earningsIqd" to captain.earningsIqd.coerceAtLeast(0L),
                    "rating" to captain.rating.coerceIn(0.0, 5.0),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        if (!docId.startsWith("cap_")) {
            createNotification(
                userId = docId,
                titleAr = if (captain.active) "تم تفعيل حسابك ككابتن رَفِيف" else "تحديث حالة حساب الكابتن",
                titleEn = if (captain.active) "RAFIF Captain Account Activated" else "Captain Account Status Updated",
                bodyAr = if (captain.active) "يمكنك الآن استلام طلبات التوصيل في ${captain.zone}" else "تم إيقاف استقبال الطلبات مؤقتاً لحسابك.",
                bodyEn = if (captain.active) "You can now accept deliveries in ${captain.zone}." else "Your captain dispatch access has been paused.",
                category = "STAFF"
            )
        }
        recordAuditLog(actorEmail, actorRole, "SAVE_CAPTAIN", "captains", docId, captain.name)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.updateUserStatus(userId: String, status: String, actorEmail: String = "", actorRole: String = "SUPPORT_MANAGER"): Result<Unit> {
    var docPath = "users/$userId"
    return try {
        requireUserId()
        val ref = db.collection("users").document(userId)
        docPath = ref.path
        ref.update(mapOf("accountStatus" to status, "updatedAt" to FieldValue.serverTimestamp())).await()
        recordAuditLog(actorEmail, actorRole, "USER_STATUS_$status", "users", userId, "Account status -> $status")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.resolveComplaint(
    complaintId: String,
    status: String,
    resolutionNote: String,
    actorEmail: String = "",
    actorRole: String = "SUPPORT_MANAGER"
): Result<Unit> {
    var docPath = "complaints/$complaintId"
    return try {
        requireUserId()
        val ref = db.collection("complaints").document(complaintId)
        docPath = ref.path
        ref.update(
            mapOf(
                "status" to status,
                "resolutionNote" to resolutionNote.take(400),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        recordAuditLog(actorEmail, actorRole, "COMPLAINT_$status", "complaints", complaintId, resolutionNote)
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.moderateReview(reviewId: String, approved: Boolean, actorEmail: String = "", actorRole: String = "SUPPORT_MANAGER"): Result<Unit> {
    var docPath = "reviews/$reviewId"
    return try {
        requireUserId()
        val ref = db.collection("reviews").document(reviewId)
        docPath = ref.path
        ref.update(mapOf("approved" to approved)).await()
        recordAuditLog(actorEmail, actorRole, "MODERATE_REVIEW", "reviews", reviewId, "approved=$approved")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.deleteReview(reviewId: String, actorEmail: String = "", actorRole: String = "SUPPORT_MANAGER"): Result<Unit> {
    var docPath = "reviews/$reviewId"
    return try {
        requireUserId()
        val ref = db.collection("reviews").document(reviewId)
        docPath = ref.path
        ref.delete().await()
        recordAuditLog(actorEmail, actorRole, "DELETE_REVIEW", "reviews", reviewId, "Removed review")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveAdminMember(
    uid: String,
    member: AdminMember,
    actorEmail: String = "",
    actorRole: String = "SUPER_ADMIN"
): Result<Unit> {
    var docPath = "admins/$uid"
    return try {
        requireUserId()
        val cleanUid = uid.trim()
        val ref = db.collection("admins").document(cleanUid)
        docPath = ref.path
        val exists = ref.get().await().exists()
        val permsList = member.permissions.distinct().take(15)
        if (exists) {
            ref.update(
                mapOf(
                    "name" to member.name.take(80),
                    "role" to member.role,
                    "permissions" to permsList,
                    "jobTitle" to member.jobTitle.take(80),
                    "active" to member.active
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "email" to member.email.take(120),
                    "name" to member.name.take(80),
                    "role" to member.role,
                    "permissions" to permsList,
                    "jobTitle" to member.jobTitle.take(80),
                    "active" to member.active,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        createNotification(
            userId = cleanUid,
            titleAr = if (member.active) "تم تحديث صلاحياتك في إدارة رَفِيف" else "تحديث حالة حساب الإدارة",
            titleEn = if (member.active) "RAFIF Management Access Updated" else "Management Access Paused",
            bodyAr = if (member.active) "تم تعيينك (${member.jobTitle.ifBlank { AdminRole.fromRaw(member.role).labelAr }}) ومنحك الصلاحيات المختارة." else "تم إيقاف صلاحيات الإدارة لهذا الحساب.",
            bodyEn = if (member.active) "Assigned role: ${member.jobTitle.ifBlank { AdminRole.fromRaw(member.role).labelEn }}." else "Management access has been paused.",
            category = "STAFF"
        )
        recordAuditLog(actorEmail, actorRole, "HIRE_OR_UPDATE_STAFF", "admins", cleanUid, "${member.email} -> ${member.role} (${permsList.joinToString(",")}) active=${member.active}")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.revokeAdminMember(
    uid: String,
    actorEmail: String = "",
    actorRole: String = "SUPER_ADMIN"
): Result<Unit> {
    var docPath = "admins/$uid"
    return try {
        requireUserId()
        val cleanUid = uid.trim()
        val ref = db.collection("admins").document(cleanUid)
        docPath = ref.path
        ref.delete().await()
        createNotification(
            userId = cleanUid,
            titleAr = "تم إنهاء الصلاحيات الإدارية",
            titleEn = "Management Access Removed",
            bodyAr = "تم سحب الصلاحيات الإدارية من حسابك من قِبل الإدارة.",
            bodyEn = "Your RAFIF management permissions have been revoked.",
            category = "STAFF"
        )
        recordAuditLog(actorEmail, actorRole, "REVOKE_STAFF", "admins", cleanUid, "Revoked admin access for $cleanUid")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.saveSystemSettings(settings: SystemSettings, actorEmail: String = "", actorRole: String = "SUPER_ADMIN"): Result<Unit> {
    val docPath = "systemSettings/platform"
    return try {
        requireUserId()
        db.collection("systemSettings").document("platform").set(
            mapOf(
                "storeNameAr" to settings.storeNameAr.take(80),
                "storeNameEn" to settings.storeNameEn.take(80),
                "supportPhone" to settings.supportPhone.take(30),
                "minOrderIqd" to settings.minOrderIqd.coerceAtLeast(0L),
                "defaultDeliveryFeeIqd" to settings.defaultDeliveryFeeIqd.coerceAtLeast(0L),
                "freeDeliveryThresholdIqd" to settings.freeDeliveryThresholdIqd.coerceAtLeast(0L),
                "expressFeeIqd" to settings.expressFeeIqd.coerceAtLeast(0L),
                "deliveryZones" to settings.deliveryZones.take(30),
                "cancellationPolicyAr" to settings.cancellationPolicyAr.take(1000),
                "cancellationPolicyEn" to settings.cancellationPolicyEn.take(1000),
                "privacyPolicyAr" to settings.privacyPolicyAr.take(2000),
                "privacyPolicyEn" to settings.privacyPolicyEn.take(2000),
                "termsAr" to settings.termsAr.take(2000),
                "termsEn" to settings.termsEn.take(2000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
        recordAuditLog(actorEmail, actorRole, "UPDATE_SETTINGS", "systemSettings", "platform", "Updated store settings & policies")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

// --- Captain Operations ---

suspend fun RafifRepository.ensureCaptainProfile(name: String, phone: String): Result<Unit> {
    var docPath = "captains/unknown"
    return try {
        val uid = requireUserId()
        val ref = db.collection("captains").document(uid)
        docPath = ref.path
        if (!ref.get().await().exists()) {
            val safeName = name.ifBlank { "RAFIF Captain" }.take(80)
            ref.set(
                mapOf(
                    "captainId" to uid,
                    "name" to safeName,
                    "phone" to phone.ifBlank { "07700000000" }.take(30),
                    "vehicle" to "RAFIF Express Fleet",
                    "zone" to "بغداد",
                    "online" to true,
                    "active" to false, // Pending Admin activation for zero-trust safety
                    "completedDeliveries" to 0L,
                    "earningsIqd" to 0L,
                    "rating" to 5.0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            createAdminNotification(
                type = "CAPTAIN_SIGNUP",
                titleAr = "طلب انضمام كابتن جديد",
                titleEn = "New Captain Registration",
                bodyAr = "$safeName بانتظار التفعيل من الإدارة.",
                bodyEn = "$safeName is awaiting management activation.",
                targetId = uid
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.toggleCaptainOnline(captainId: String, online: Boolean): Result<Unit> {
    var docPath = "captains/$captainId"
    return try {
        requireUserId()
        val ref = db.collection("captains").document(captainId)
        docPath = ref.path
        ref.update(mapOf("online" to online, "updatedAt" to FieldValue.serverTimestamp())).await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, docPath)
        Result.failure(e)
    }
}

suspend fun RafifRepository.captainUpdateDelivery(
    order: Order,
    nextStatus: OrderStatus,
    captainName: String,
    proofNote: String = "",
    failureReason: String = ""
): Result<Unit> {
    var docPath = "orders/${order.id}"
    return try {
        val uid = requireUserId()
        val ref = db.collection("orders").document(order.id)
        docPath = ref.path
        val history = (order.statusHistory + nextStatus.name).takeLast(30)
        val payload = mutableMapOf<String, Any>(
            "status" to nextStatus.name,
            "statusHistory" to history,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        when {
            order.parsedStatus == OrderStatus.READY_FOR_PICKUP && nextStatus == OrderStatus.CAPTAIN_ASSIGNED -> {
                payload["captainId"] = uid
                payload["captainName"] = captainName.take(100)
            }
            order.parsedStatus == OrderStatus.CAPTAIN_ASSIGNED && nextStatus == OrderStatus.READY_FOR_PICKUP -> {
                // Reject assignment
                payload["captainId"] = ""
                payload["captainName"] = ""
            }
        }
        if (proofNote.isNotBlank()) payload["deliveryProofNote"] = proofNote.take(200)
        if (failureReason.isNotBlank()) payload["failureReason"] = failureReason.take(300)
        ref.update(payload).await()
        if (order.customerId.isNotBlank()) {
            val (titleAr, titleEn, bodyAr, bodyEn) = when (nextStatus) {
                OrderStatus.CAPTAIN_ASSIGNED -> listOf(
                    "تم استلام طلبكِ ${order.orderNumber}",
                    "Captain Assigned • ${order.orderNumber}",
                    "الكابتن $captainName تسلّم مهمة توصيل طلبكِ.",
                    "Captain $captainName accepted your delivery mission."
                )
                OrderStatus.ON_WAY_TO_PICKUP -> listOf(
                    "الكابتن في طريقه للمتجر • ${order.orderNumber}",
                    "Captain Heading to Boutique • ${order.orderNumber}",
                    "الكابتن $captainName في طريقه لاستلام طلبكِ وتغليفه.",
                    "Captain $captainName is heading to pick up your RAFIF box."
                )
                OrderStatus.ON_WAY_TO_CUSTOMER -> listOf(
                    "طلبكِ في الطريق إليكِ • ${order.orderNumber}",
                    "On the Way to You • ${order.orderNumber}",
                    "الكابتن $captainName في طريقه إلى عنوانكِ الآن.",
                    "Captain $captainName is on the way to your address."
                )
                OrderStatus.DELIVERED -> listOf(
                    "تم تسليم طلبكِ بنجاح • ${order.orderNumber}",
                    "Delivered • ${order.orderNumber}",
                    "نتمنى لكِ إطلالة ساحرة مع رَفِيف!",
                    "Your RAFIF box has been delivered. Enjoy!"
                )
                OrderStatus.FAILED_DELIVERY -> listOf(
                    "تحديث التوصيل • ${order.orderNumber}",
                    "Delivery Update • ${order.orderNumber}",
                    failureReason.ifBlank { "تعذّر تسليم الطلب، سيتواصل معكِ فريقنا قريباً." },
                    failureReason.ifBlank { "Delivery attempt could not be completed. Our team will reach out." }
                )
                else -> listOf(
                    "تحديث طلب ${order.orderNumber}",
                    "Order ${order.orderNumber} Update",
                    "الحالة الحالية: ${nextStatus.labelAr}",
                    "Current status: ${nextStatus.labelEn}"
                )
            }
            createNotification(order.customerId, titleAr, titleEn, bodyAr, bodyEn, category = "DELIVERY")
        }
        if (nextStatus == OrderStatus.FAILED_DELIVERY) {
            createAdminNotification(
                type = "DELIVERY_FAILED",
                titleAr = "تعذّر توصيل الطلب ${order.orderNumber}",
                titleEn = "Delivery Failed • ${order.orderNumber}",
                bodyAr = failureReason.ifBlank { "الكابتن: $captainName" },
                bodyEn = failureReason.ifBlank { "Captain: $captainName" },
                targetId = order.orderNumber
            )
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.UPDATE, docPath)
        Result.failure(e)
    }
}

/**
 * One-tap Admin bootstrap pushing the full RAFIF seed catalog & settings into Firestore.
 */
suspend fun RafifRepository.seedCatalogToFirestore(actorEmail: String = ""): Result<Unit> {
    return try {
        requireUserId()
        val batch = db.batch()
        SeedCatalog.categories.forEach { (id, cat, _) ->
            val catMap = mutableMapOf<String, Any>(
                "nameAr" to cat.nameAr,
                "nameEn" to cat.nameEn,
                "iconKey" to cat.iconKey,
                "imageKey" to cat.imageKey,
                "sortOrder" to cat.sortOrder,
                "visible" to cat.visible,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cat.parentId.isNotBlank()) catMap["parentId"] = cat.parentId
            batch.set(db.collection("categories").document(id), catMap)
        }
        SeedCatalog.products.forEach { (id, p) ->
            batch.set(
                db.collection("products").document(id),
                mapOf(
                    "nameAr" to p.nameAr,
                    "nameEn" to p.nameEn,
                    "descriptionAr" to p.descriptionAr,
                    "descriptionEn" to p.descriptionEn,
                    "categoryId" to p.categoryId,
                    "priceIqd" to p.priceIqd,
                    "originalPriceIqd" to p.originalPriceIqd,
                    "discountPercent" to p.discountPercent,
                    "stock" to p.stock,
                    "rating" to p.rating,
                    "reviewCount" to p.reviewCount,
                    "imageKey" to p.imageKey,
                    "galleryKeys" to p.galleryKeys,
                    "sizes" to p.sizes,
                    "colors" to p.colors,
                    "tag" to p.tag,
                    "active" to p.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        SeedCatalog.banners.forEach { (id, b) ->
            batch.set(
                db.collection("banners").document(id),
                mapOf(
                    "titleAr" to b.titleAr,
                    "titleEn" to b.titleEn,
                    "subtitleAr" to b.subtitleAr,
                    "subtitleEn" to b.subtitleEn,
                    "imageKey" to b.imageKey,
                    "targetCategoryId" to b.targetCategoryId,
                    "sortOrder" to b.sortOrder,
                    "active" to b.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        SeedCatalog.coupons.forEach { (id, c) ->
            batch.set(
                db.collection("coupons").document(id),
                mapOf(
                    "code" to c.code,
                    "titleAr" to c.titleAr,
                    "titleEn" to c.titleEn,
                    "discountPercent" to c.discountPercent,
                    "minOrderIqd" to c.minOrderIqd,
                    "active" to c.active,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        SeedCatalog.captains.forEach { (id, cap) ->
            batch.set(
                db.collection("captains").document(id),
                mapOf(
                    "captainId" to cap.captainId,
                    "name" to cap.name,
                    "phone" to cap.phone,
                    "vehicle" to cap.vehicle,
                    "zone" to cap.zone,
                    "online" to cap.online,
                    "active" to cap.active,
                    "completedDeliveries" to cap.completedDeliveries,
                    "earningsIqd" to cap.earningsIqd,
                    "rating" to cap.rating,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        val defSettings = SystemSettings.default()
        batch.set(
            db.collection("systemSettings").document("platform"),
            mapOf(
                "storeNameAr" to defSettings.storeNameAr,
                "storeNameEn" to defSettings.storeNameEn,
                "supportPhone" to defSettings.supportPhone,
                "minOrderIqd" to defSettings.minOrderIqd,
                "defaultDeliveryFeeIqd" to defSettings.defaultDeliveryFeeIqd,
                "freeDeliveryThresholdIqd" to defSettings.freeDeliveryThresholdIqd,
                "expressFeeIqd" to defSettings.expressFeeIqd,
                "deliveryZones" to defSettings.deliveryZones,
                "cancellationPolicyAr" to defSettings.cancellationPolicyAr,
                "cancellationPolicyEn" to defSettings.cancellationPolicyEn,
                "privacyPolicyAr" to defSettings.privacyPolicyAr,
                "privacyPolicyEn" to defSettings.privacyPolicyEn,
                "termsAr" to defSettings.termsAr,
                "termsEn" to defSettings.termsEn,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()
        recordAuditLog(actorEmail, "SUPER_ADMIN", "SEED_CATALOG", "all", "seed", "Seeded 20 categories, products, banners, coupons, captains & systemSettings")
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "seed_catalog")
        Result.failure(e)
    }
}
