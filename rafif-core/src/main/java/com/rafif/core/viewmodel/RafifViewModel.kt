package com.rafif.core.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafif.core.data.Address
import com.rafif.core.data.AdminMember
import com.rafif.core.data.AdminNotification
import com.rafif.core.data.AdminPermission
import com.rafif.core.data.AdminRole
import com.rafif.core.data.AppRole
import com.rafif.core.data.AuditLog
import com.rafif.core.data.Banner
import com.rafif.core.data.Captain
import com.rafif.core.data.CartItem
import com.rafif.core.data.Category
import com.rafif.core.data.Complaint
import com.rafif.core.data.Coupon
import com.rafif.core.data.FavoriteItem
import com.rafif.core.data.InventoryLog
import com.rafif.core.data.NotificationItem
import com.rafif.core.data.Order
import com.rafif.core.data.OrderStatus
import com.rafif.core.data.Product
import com.rafif.core.data.RafifEntryMode
import com.rafif.core.data.RafifRepository
import com.rafif.core.data.Review
import com.rafif.core.data.SeedCatalog
import com.rafif.core.data.SupportMessage
import com.rafif.core.data.SystemSettings
import com.rafif.core.data.UiState
import com.rafif.core.data.UserProfile
import com.rafif.core.data.adminUpdateOrderStatus
import com.rafif.core.data.broadcastNotification
import com.rafif.core.data.captainUpdateDelivery
import com.rafif.core.data.deleteCategory
import com.rafif.core.data.deleteProduct
import com.rafif.core.data.deleteProducts
import com.rafif.core.data.deleteReview
import com.rafif.core.data.ensureCaptainProfile
import com.rafif.core.data.moderateReview
import com.rafif.core.data.observeAdmins
import com.rafif.core.data.observeAllOrders
import com.rafif.core.data.observeAllUsers
import com.rafif.core.data.observeAuditLogs
import com.rafif.core.data.observeCaptainAvailableOrders
import com.rafif.core.data.observeCaptainOrders
import com.rafif.core.data.observeCaptains
import com.rafif.core.data.observeComplaints
import com.rafif.core.data.observeInventoryLogs
import com.rafif.core.data.resolveComplaint
import com.rafif.core.data.restoreDefaultCategories
import com.rafif.core.data.revokeAdminMember
import com.rafif.core.data.saveAdminMember
import com.rafif.core.data.saveBanner
import com.rafif.core.data.saveCaptain
import com.rafif.core.data.saveCategory
import com.rafif.core.data.saveCoupon
import com.rafif.core.data.saveProduct
import com.rafif.core.data.saveSystemSettings
import com.rafif.core.data.seedCatalogToFirestore
import com.rafif.core.data.toggleCaptainOnline
import com.rafif.core.data.updateUserStatus
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NotificationAudience(val labelAr: String, val labelEn: String) {
    ALL("الجميع", "All Users"),
    CUSTOMERS("الزبائن فقط", "Customers Only"),
    CAPTAINS("الكباتن فقط", "Captains Only"),
    STAFF("فريق الإدارة", "Management Team"),
    SELECTED("أشخاص محددون", "Selected Accounts")
}

@OptIn(ExperimentalCoroutinesApi::class)
class RafifViewModel(
    private val repository: RafifRepository,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String,
    val userPhotoUrl: String,
    val entryMode: RafifEntryMode = RafifEntryMode.UNIFIED_ECOSYSTEM
) : ViewModel() {

    val isSuperAdminEmail: Boolean = userEmail.equals("tdreams017@gmail.com", ignoreCase = true)

    private val initialRole: AppRole = when (entryMode) {
        RafifEntryMode.CUSTOMER_ONLY -> AppRole.CUSTOMER
        RafifEntryMode.ADMIN_ONLY -> AppRole.ADMIN
        RafifEntryMode.CAPTAIN_ONLY -> AppRole.CAPTAIN
        RafifEntryMode.UNIFIED_ECOSYSTEM -> AppRole.CUSTOMER
    }

    private val _appRole = MutableStateFlow(initialRole)
    val appRole: StateFlow<AppRole> = _appRole.asStateFlow()

    private val _selectedPreviewAdminRole = MutableStateFlow(AdminRole.SUPER_ADMIN)

    private val _isArabic = MutableStateFlow(true)
    val isArabic: StateFlow<Boolean> = _isArabic.asStateFlow()

    private val _reducedMotion = MutableStateFlow(false)
    val reducedMotion: StateFlow<Boolean> = _reducedMotion.asStateFlow()

    private val _systemAlertsEnabled = MutableStateFlow(true)
    val systemAlertsEnabled: StateFlow<Boolean> = _systemAlertsEnabled.asStateFlow()

    private val _localCaptainOnline = MutableStateFlow(true)

    private val _selectedCouponCode = MutableStateFlow("")
    val selectedCouponCode: StateFlow<String> = _selectedCouponCode.asStateFlow()

    private val _recentlyViewedIds = MutableStateFlow<List<String>>(emptyList())
    val recentlyViewedIds: StateFlow<List<String>> = _recentlyViewedIds.asStateFlow()

    private val _comparedProductIds = MutableStateFlow<List<String>>(emptyList())
    val comparedProductIds: StateFlow<List<String>> = _comparedProductIds.asStateFlow()

    private val _isPlacingOrder = MutableStateFlow(false)
    val isPlacingOrder: StateFlow<Boolean> = _isPlacingOrder.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val _deletedFallbackProductIds = MutableStateFlow<Set<String>>(emptySet())
    private val _allowEmptyProductsAfterDelete = MutableStateFlow(false)

    private val fallbackCategories = SeedCatalog.categories.map { (id, cat, _) -> cat.copy(id = id) }
    private val fallbackProducts = SeedCatalog.products.map { (id, p) -> p.copy(id = id) }
    private val fallbackBanners = SeedCatalog.banners.map { (id, b) -> b.copy(id = id) }
    private val fallbackCoupons = SeedCatalog.coupons.map { (id, c) -> c.copy(id = id) }
    private val fallbackCaptains = SeedCatalog.captains.map { (id, cap) -> cap.copy(id = id) }

    private fun friendlyError(error: Throwable, ar: String, en: String): String {
        val raw = error.message.orEmpty()
        val isPerm = error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED ||
            raw.contains("PERMISSION_DENIED", ignoreCase = true)
        return if (isPerm) {
            if (_isArabic.value) "لا تملكين صلاحية تنفيذ هذا الإجراء حالياً" else "Permission required for this action"
        } else {
            if (_isArabic.value) ar else en
        }
    }

    private fun <T> Flow<T>.toSafeState(initial: UiState<T>): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(UiState.Error(if (_isArabic.value) "تعذّر تحميل البيانات حالياً" else "Unable to load data right now"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val adminMembership: StateFlow<AdminMember?> =
        repository.observeAdminMembership(currentUserId)
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val isAdminUser: StateFlow<Boolean> =
        adminMembership
            .map { member -> isSuperAdminEmail || (member?.active == true) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), isSuperAdminEmail)

    val effectiveAdminRole: StateFlow<AdminRole> =
        combine(adminMembership, _selectedPreviewAdminRole) { member, preview ->
            when {
                isSuperAdminEmail -> preview
                member?.active == true -> AdminRole.fromRaw(member.role)
                else -> AdminRole.ADMIN
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AdminRole.SUPER_ADMIN)

    val effectiveAdminPermissions: StateFlow<Set<AdminPermission>> =
        combine(adminMembership, _selectedPreviewAdminRole) { member, preview ->
            when {
                isSuperAdminEmail -> preview.defaultPermissions
                member?.active == true -> AdminRole.resolvePermissions(member)
                else -> emptySet()
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            if (isSuperAdminEmail) AdminRole.SUPER_ADMIN.defaultPermissions else emptySet()
        )

    val userProfile: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toSafeState(UiState.Loading)

    val systemSettings: StateFlow<SystemSettings> =
        repository.observeSystemSettings()
            .catch { emit(SystemSettings.default()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), SystemSettings.default())

    val categories: StateFlow<List<Category>> =
        repository.observeCategories()
            .map { list -> if (list.isEmpty()) fallbackCategories else list }
            .catch { emit(fallbackCategories) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), fallbackCategories)

    val products: StateFlow<List<Product>> =
        combine(
            repository.observeProducts(),
            _deletedFallbackProductIds,
            _allowEmptyProductsAfterDelete
        ) { list, deletedFallbacks, allowEmpty ->
            when {
                list.isNotEmpty() -> list
                allowEmpty -> emptyList()
                else -> fallbackProducts.filterNot { it.id in deletedFallbacks }
            }
        }
            .catch { emit(fallbackProducts) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), fallbackProducts)

    val banners: StateFlow<List<Banner>> =
        repository.observeBanners()
            .map { list -> if (list.isEmpty()) fallbackBanners else list }
            .catch { emit(fallbackBanners) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), fallbackBanners)

    val coupons: StateFlow<List<Coupon>> =
        repository.observeCoupons()
            .map { list -> if (list.isEmpty()) fallbackCoupons else list }
            .catch { emit(fallbackCoupons) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), fallbackCoupons)

    val cartItems: StateFlow<UiState<List<CartItem>>> =
        repository.observeCart(currentUserId).toSafeState(UiState.Loading)

    val favorites: StateFlow<UiState<List<FavoriteItem>>> =
        repository.observeFavorites(currentUserId).toSafeState(UiState.Loading)

    val addresses: StateFlow<UiState<List<Address>>> =
        repository.observeAddresses(currentUserId).toSafeState(UiState.Loading)

    val notifications: StateFlow<UiState<List<NotificationItem>>> =
        repository.observeNotifications(currentUserId).toSafeState(UiState.Loading)

    val supportMessages: StateFlow<UiState<List<SupportMessage>>> =
        repository.observeSupportMessages(currentUserId).toSafeState(UiState.Loading)

    val customerOrders: StateFlow<UiState<List<Order>>> =
        repository.observeCustomerOrders(currentUserId).toSafeState(UiState.Loading)

    val reviews: StateFlow<List<Review>> =
        repository.observeReviews()
            .catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminOrders: StateFlow<List<Order>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeAllOrders() else repository.observeCustomerOrders(currentUserId)
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val captains: StateFlow<List<Captain>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeCaptains() else flowOf(fallbackCaptains)
        }.map { list -> if (list.isEmpty()) fallbackCaptains else list }
            .catch { emit(fallbackCaptains) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), fallbackCaptains)

    val adminUsers: StateFlow<List<UserProfile>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeAllUsers() else flowOf(emptyList())
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val complaints: StateFlow<List<Complaint>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeComplaints() else flowOf(emptyList())
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val admins: StateFlow<List<AdminMember>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeAdmins() else flowOf(emptyList())
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val inventoryLogs: StateFlow<List<InventoryLog>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeInventoryLogs() else flowOf(emptyList())
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeAuditLogs() else flowOf(emptyList())
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val adminNotifications: StateFlow<List<AdminNotification>> =
        isAdminUser.flatMapLatest { admin ->
            if (admin) repository.observeAdminNotifications() else flowOf(emptyList())
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val captainProfile: StateFlow<Captain?> =
        repository.observeCaptainProfile(currentUserId)
            .catch { emit(null) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val captainOnline: StateFlow<Boolean> =
        combine(captainProfile, _localCaptainOnline) { profile, local ->
            profile?.online ?: local
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), true)

    val captainOrders: StateFlow<List<Order>> =
        combine(
            repository.observeCaptainOrders(currentUserId).catch { emit(emptyList()) },
            repository.observeCaptainAvailableOrders().catch { emit(emptyList()) },
            adminOrders
        ) { assigned, available, adminList ->
            val base = if (isSuperAdminEmail && entryMode == RafifEntryMode.UNIFIED_ECOSYSTEM) {
                (assigned + available + adminList)
            } else {
                (assigned + available)
            }
            base.distinctBy { it.id }.sortedByDescending { it.createdAt?.seconds ?: 0L }
        }.catch { emit(emptyList()) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        val entryAppTag = when (entryMode) {
            RafifEntryMode.CUSTOMER_ONLY -> "CUSTOMER"
            RafifEntryMode.ADMIN_ONLY -> "ADMIN"
            RafifEntryMode.CAPTAIN_ONLY -> "CAPTAIN"
            RafifEntryMode.UNIFIED_ECOSYSTEM -> "UNIFIED"
        }
        viewModelScope.launch {
            repository.ensureUserProfile(
                displayName = userDisplayName,
                email = userEmail,
                photoUrl = userPhotoUrl,
                preferredLang = if (_isArabic.value) "ar" else "en",
                entryApp = entryAppTag
            )
            if (entryMode == RafifEntryMode.CAPTAIN_ONLY) {
                repository.ensureCaptainProfile(
                    name = userDisplayName.ifBlank { userEmail.substringBefore("@") },
                    phone = "07700000000"
                )
            }
        }
    }

    fun selectAppRole(role: AppRole) {
        if (entryMode == RafifEntryMode.UNIFIED_ECOSYSTEM) {
            _appRole.value = role
            if (role == AppRole.CAPTAIN) ensureCaptainProfileOnEntry()
        }
    }

    fun selectAdminRole(role: AdminRole) {
        if (isSuperAdminEmail) {
            _selectedPreviewAdminRole.value = role
        }
    }

    fun ensureCaptainProfileOnEntry() {
        viewModelScope.launch {
            val phone = (userProfile.value as? UiState.Success)?.data?.phone.orEmpty()
            val name = (userProfile.value as? UiState.Success)?.data?.displayName?.ifBlank { userDisplayName } ?: userDisplayName
            repository.ensureCaptainProfile(name, phone)
        }
    }

    fun toggleLanguage() {
        val nextArabic = !_isArabic.value
        _isArabic.value = nextArabic
        viewModelScope.launch {
            val currentName = (userProfile.value as? UiState.Success)?.data?.displayName ?: userDisplayName
            val currentPhone = (userProfile.value as? UiState.Success)?.data?.phone ?: ""
            repository.updateProfile(currentName, currentPhone, if (nextArabic) "ar" else "en")
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        _reducedMotion.value = enabled
    }

    fun toggleSystemAlerts(enabled: Boolean) {
        _systemAlertsEnabled.value = enabled
    }

    fun toggleCaptainOnline() {
        val next = !captainOnline.value
        _localCaptainOnline.value = next
        viewModelScope.launch {
            if (captainProfile.value != null) {
                repository.toggleCaptainOnline(currentUserId, next)
            }
            val msg = if (_isArabic.value) {
                if (next) "أنت الآن متاح لاستلام الطلبات" else "تم التحويل إلى غير متاح"
            } else {
                if (next) "You are now Available" else "You are now Unavailable"
            }
            _toastEvents.tryEmit(msg)
        }
    }

    fun markProductViewed(productId: String) {
        val list = _recentlyViewedIds.value.toMutableList()
        list.remove(productId)
        list.add(0, productId)
        _recentlyViewedIds.value = list.take(10)
    }

    fun toggleCompareProduct(productId: String) {
        val current = _comparedProductIds.value.toMutableList()
        if (current.contains(productId)) {
            current.remove(productId)
            _comparedProductIds.value = current
        } else {
            if (current.size >= 3) {
                _toastEvents.tryEmit(
                    if (_isArabic.value) "يمكن مقارنة 3 منتجات كحد أقصى" else "Compare up to 3 products max"
                )
                return
            }
            current.add(productId)
            _comparedProductIds.value = current
            _toastEvents.tryEmit(
                if (_isArabic.value) "تمت الإضافة للمقارنة (${current.size}/3)" else "Added to compare (${current.size}/3)"
            )
        }
    }

    fun clearCompareProducts() {
        _comparedProductIds.value = emptyList()
    }

    fun applyCoupon(code: String) {
        val clean = code.trim().uppercase()
        val found = coupons.value.firstOrNull { it.code.equals(clean, ignoreCase = true) && it.active }
        if (found != null) {
            _selectedCouponCode.value = found.code
            _toastEvents.tryEmit(
                if (_isArabic.value) "تم تفعيل كوبون ${found.code} بخصم ${found.discountPercent}%"
                else "Coupon ${found.code} applied (${found.discountPercent}% off)"
            )
        } else {
            _selectedCouponCode.value = ""
            _toastEvents.tryEmit(
                if (_isArabic.value) "الكوبون غير صالح أو منتهي" else "Invalid or expired coupon"
            )
        }
    }

    fun clearCoupon() {
        _selectedCouponCode.value = ""
    }

    fun addToCart(product: Product, size: String = "", color: String = "", quantity: Long = 1L) {
        val chosenSize = size.ifBlank { product.sizes.firstOrNull() ?: "Standard" }
        val chosenColor = color.ifBlank { product.colors.firstOrNull() ?: "#A71950" }
        viewModelScope.launch {
            repository.addToCart(product, chosenSize, chosenColor, quantity)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تمت إضافة المنتج إلى السلة" else "Added to bag")
                }
                .onFailure {
                    _toastEvents.tryEmit(friendlyError(it, "تعذّرت إضافة المنتج للسلة", "Could not add item to bag"))
                }
        }
    }

    fun updateCartQuantity(itemId: String, qty: Long) {
        viewModelScope.launch {
            repository.updateCartQuantity(itemId, qty)
        }
    }

    fun toggleFavorite(product: Product) {
        val currentFavs = (favorites.value as? UiState.Success)?.data ?: emptyList()
        val isFav = currentFavs.any { it.productId == product.id }
        viewModelScope.launch {
            repository.toggleFavorite(product, isFav)
                .onSuccess {
                    val msg = if (_isArabic.value) {
                        if (isFav) "تمت الإزالة من المفضلة" else "تمت الإضافة للمفضلة"
                    } else {
                        if (isFav) "Removed from favorites" else "Saved to favorites"
                    }
                    _toastEvents.tryEmit(msg)
                }
        }
    }

    fun saveAddress(address: Address) {
        viewModelScope.launch {
            repository.saveAddress(address)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ العنوان" else "Address saved")
                }
                .onFailure {
                    _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ العنوان", "Could not save address"))
                }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch {
            repository.deleteAddress(addressId)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تم حذف العنوان" else "Address removed")
                }
        }
    }

    fun setPrimaryAddress(target: Address, allAddresses: List<Address>) {
        viewModelScope.launch {
            allAddresses.forEach { addr ->
                if (addr.id == target.id && !addr.primaryAddress) {
                    repository.saveAddress(addr.copy(primaryAddress = true))
                } else if (addr.id != target.id && addr.primaryAddress) {
                    repository.saveAddress(addr.copy(primaryAddress = false))
                }
            }
            _toastEvents.tryEmit(if (_isArabic.value) "تم تعيين العنوان الرئيسي" else "Primary address updated")
        }
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        deliveryZone: String,
        items: List<CartItem>,
        deliveryFeeIqd: Long,
        onSuccess: (String) -> Unit
    ) {
        if (_isPlacingOrder.value) return
        val subtotal = items.sumOf { it.unitPriceIqd * it.quantity }
        val minOrder = systemSettings.value.minOrderIqd
        if (subtotal < minOrder) {
            _toastEvents.tryEmit(
                if (_isArabic.value) "الحد الأدنى للطلب هو $minOrder د.ع" else "Minimum order is $minOrder IQD"
            )
            return
        }
        val coupon = coupons.value.firstOrNull {
            it.code.equals(_selectedCouponCode.value, ignoreCase = true) && it.active && subtotal >= it.minOrderIqd
        }
        val discount = if (coupon != null) (subtotal * coupon.discountPercent) / 100L else 0L
        _isPlacingOrder.value = true
        viewModelScope.launch {
            try {
                repository.placeOrder(
                    customerName = customerName,
                    customerPhone = customerPhone,
                    deliveryAddress = deliveryAddress,
                    deliveryZone = deliveryZone,
                    items = items,
                    couponCode = coupon?.code ?: "",
                    subtotalIqd = subtotal,
                    deliveryFeeIqd = deliveryFeeIqd,
                    discountIqd = discount
                ).onSuccess { orderNumber ->
                    _selectedCouponCode.value = ""
                    onSuccess(orderNumber)
                }.onFailure {
                    _toastEvents.tryEmit(friendlyError(it, "تعذّر إرسال الطلب، يرجى المحاولة مجدداً", "Could not place order, please try again"))
                }
            } finally {
                _isPlacingOrder.value = false
            }
        }
    }

    fun cancelOrder(order: Order) {
        viewModelScope.launch {
            repository.cancelCustomerOrder(order)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تم إلغاء الطلب" else "Order cancelled")
                }
                .onFailure {
                    _toastEvents.tryEmit(friendlyError(it, "تعذّر إلغاء الطلب حالياً", "Cannot cancel order right now"))
                }
        }
    }

    fun reorderOrder(order: Order, onDone: () -> Unit) {
        viewModelScope.launch {
            var addedCount = 0
            order.itemsSummary.forEach { entry ->
                val rawName = entry.substringBeforeLast(" x").trim()
                val qty = entry.substringAfterLast(" x", "1").trim().toLongOrNull() ?: 1L
                val matched = products.value.firstOrNull {
                    it.nameEn.equals(rawName, ignoreCase = true) ||
                        it.nameAr.equals(rawName, ignoreCase = true)
                }
                if (matched != null) {
                    repository.addToCart(
                        matched,
                        matched.sizes.firstOrNull() ?: "Standard",
                        matched.colors.firstOrNull() ?: "#A71950",
                        qty
                    )
                    addedCount++
                }
            }
            if (addedCount > 0) {
                _toastEvents.tryEmit(
                    if (_isArabic.value) "تمت إعادة إضافة $addedCount منتجات إلى السلة"
                    else "Re-added $addedCount items to bag"
                )
                onDone()
            } else {
                _toastEvents.tryEmit(
                    if (_isArabic.value) "تعذّر العثور على نفس المنتجات متوفرة حالياً"
                    else "No matching items currently available"
                )
            }
        }
    }

    fun updateOrderStatus(order: Order, status: OrderStatus, captainId: String? = null, captainName: String? = null) {
        viewModelScope.launch {
            repository.adminUpdateOrderStatus(
                order = order,
                newStatus = status,
                captainId = captainId,
                captainName = captainName,
                actorEmail = userEmail,
                actorRole = effectiveAdminRole.value.name
            ).onSuccess {
                _toastEvents.tryEmit(
                    if (_isArabic.value) "تم تحديث الحالة: ${status.labelAr}" else "Status: ${status.labelEn}"
                )
            }.onFailure {
                _toastEvents.tryEmit(friendlyError(it, "تعذّر تحديث حالة الطلب", "Could not update order status"))
            }
        }
    }

    fun captainAcceptOrder(order: Order) {
        val capName = captainProfile.value?.name ?: userDisplayName.ifBlank { "كابتن رفيف" }
        viewModelScope.launch {
            repository.captainUpdateDelivery(order, OrderStatus.CAPTAIN_ASSIGNED, capName)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم قبول طلب التوصيل" else "Delivery accepted") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "يجب تفعيل حساب الكابتن من الإدارة أولاً", "Captain account must be activated by Management")) }
        }
    }

    fun captainRejectOrder(order: Order) {
        val capName = captainProfile.value?.name ?: userDisplayName
        viewModelScope.launch {
            repository.captainUpdateDelivery(order, OrderStatus.READY_FOR_PICKUP, capName)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تمت إعادة الطلب لقائمة الانتظار" else "Order returned to queue") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر تنفيذ الإجراء", "Action could not be completed")) }
        }
    }

    fun captainProgressDelivery(order: Order, nextStatus: OrderStatus) {
        val capName = captainProfile.value?.name ?: userDisplayName
        viewModelScope.launch {
            repository.captainUpdateDelivery(order, nextStatus, capName)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) nextStatus.labelAr else nextStatus.labelEn)
                }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر تحديث حالة التوصيل", "Could not update delivery")) }
        }
    }

    fun captainCompleteDelivery(order: Order, proofNote: String) {
        val capName = captainProfile.value?.name ?: userDisplayName
        viewModelScope.launch {
            repository.captainUpdateDelivery(order, OrderStatus.DELIVERED, capName, proofNote = proofNote)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تم تأكيد التسليم واستلام المبلغ" else "Delivery & payment confirmed")
                }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر تأكيد التسليم", "Confirmation could not be saved")) }
        }
    }

    fun captainFailDelivery(order: Order, reason: String) {
        val capName = captainProfile.value?.name ?: userDisplayName
        viewModelScope.launch {
            repository.captainUpdateDelivery(order, OrderStatus.FAILED_DELIVERY, capName, failureReason = reason)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تم تسجيل تعذّر التوصيل" else "Delivery update recorded")
                }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر تسجيل الحالة", "Could not record update")) }
        }
    }

    fun sendSupportMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch { repository.sendSupportMessage(text) }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead(ids: List<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            repository.markAllNotificationsRead(ids)
                .onSuccess {
                    _toastEvents.tryEmit(if (_isArabic.value) "تمت قراءة وحذف جميع الإشعارات" else "All notifications read & cleared")
                }
        }
    }

    fun markAdminNotificationRead(id: String) {
        viewModelScope.launch { repository.markAdminNotificationRead(id) }
    }

    fun markAllAdminNotificationsRead() {
        val allAdminIds = adminNotifications.value.map { it.id }
        val allPersonalIds = (notifications.value as? UiState.Success)?.data?.map { it.id }.orEmpty()
        viewModelScope.launch {
            if (allAdminIds.isNotEmpty()) repository.markAllAdminNotificationsRead(allAdminIds)
            if (allPersonalIds.isNotEmpty()) repository.markAllNotificationsRead(allPersonalIds)
            if (allAdminIds.isNotEmpty() || allPersonalIds.isNotEmpty()) {
                _toastEvents.tryEmit(if (_isArabic.value) "تمت قراءة وحذف جميع التنبيهات" else "All alerts read & cleared")
            }
        }
    }

    fun addReview(productId: String, rating: Int, comment: String) {
        if (comment.isBlank()) return
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: userDisplayName.ifBlank { "RAFIF Member" }
        viewModelScope.launch {
            repository.addReview(productId, name, rating, comment)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "شكراً لتقييمكِ!" else "Thanks for your review!") }
        }
    }

    fun updateProfile(name: String, phone: String) {
        viewModelScope.launch {
            repository.updateProfile(name, phone, if (_isArabic.value) "ar" else "en")
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم تحديث الملف الشخصي" else "Profile updated") }
        }
    }

    fun deleteAccount(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAccountDoc().onSuccess { onDone() }
        }
    }

    fun saveProduct(product: Product) {
        viewModelScope.launch {
            repository.saveProduct(product, userEmail, effectiveAdminRole.value.name)
                .onSuccess {
                    _allowEmptyProductsAfterDelete.value = false
                    _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ المنتج بنجاح" else "Product saved")
                }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ المنتج", "Could not save product")) }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId, userEmail, effectiveAdminRole.value.name)
                .onSuccess {
                    _deletedFallbackProductIds.value = _deletedFallbackProductIds.value + productId
                    _allowEmptyProductsAfterDelete.value = true
                    _toastEvents.tryEmit(if (_isArabic.value) "تم حذف المنتج بنجاح" else "Product deleted")
                }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حذف المنتج", "Could not delete product")) }
        }
    }

    fun deleteProducts(productIds: List<String>) {
        if (productIds.isEmpty()) return
        viewModelScope.launch {
            repository.deleteProducts(productIds, userEmail, effectiveAdminRole.value.name)
                .onSuccess { count ->
                    _deletedFallbackProductIds.value = _deletedFallbackProductIds.value + productIds
                    _allowEmptyProductsAfterDelete.value = true
                    _toastEvents.tryEmit(
                        if (_isArabic.value) "تم حذف $count منتجات بنجاح"
                        else "Deleted $count products"
                    )
                }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حذف المنتجات", "Could not delete products")) }
        }
    }

    fun saveCategory(category: Category) {
        viewModelScope.launch {
            repository.saveCategory(category, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ القسم" else "Category saved") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ القسم", "Could not save category")) }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deleteCategory(categoryId, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حذف القسم" else "Category deleted") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حذف القسم", "Could not delete category")) }
        }
    }

    fun restoreDefaultCategories(replaceCustom: Boolean) {
        viewModelScope.launch {
            repository.restoreDefaultCategories(replaceCustom, userEmail, effectiveAdminRole.value.name)
                .onSuccess {
                    _toastEvents.tryEmit(
                        if (_isArabic.value) "تمت استعادة الأقسام الافتراضية لـ رَفِيف بنجاح"
                        else "Default RAFIF categories restored"
                    )
                }
                .onFailure {
                    _toastEvents.tryEmit(friendlyError(it, "تعذّر استعادة الأقسام الافتراضية", "Could not restore default categories"))
                }
        }
    }

    fun saveCoupon(coupon: Coupon) {
        viewModelScope.launch {
            repository.saveCoupon(coupon, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ الكوبون" else "Coupon saved") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ الكوبون", "Could not save coupon")) }
        }
    }

    fun saveBanner(banner: Banner) {
        viewModelScope.launch {
            repository.saveBanner(banner, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ البنر الإعلاني" else "Banner saved") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ البنر الإعلاني", "Could not save banner")) }
        }
    }

    fun sendTargetedNotification(
        audience: NotificationAudience,
        selectedUserIds: List<String>,
        category: String,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String
    ) {
        val allUserIds = adminUsers.value.map { it.userId.ifBlank { it.id } }.filter { it.isNotBlank() }
        val staffIds = admins.value.filter { it.active }.map { it.id }.filter { it.isNotBlank() }
        val captainIds = captains.value.filter { it.active && !it.captainId.startsWith("cap_") }.map { it.captainId.ifBlank { it.id } }
        val targetIds = when (audience) {
            NotificationAudience.ALL -> (allUserIds + staffIds + captainIds + currentUserId).distinct()
            NotificationAudience.CUSTOMERS -> {
                val nonStaff = allUserIds.filterNot { it in staffIds || it in captainIds }
                nonStaff.ifEmpty { allUserIds }.ifEmpty { listOf(currentUserId) }
            }
            NotificationAudience.CAPTAINS -> captainIds.ifEmpty { listOf(currentUserId) }
            NotificationAudience.STAFF -> (staffIds + currentUserId).distinct()
            NotificationAudience.SELECTED -> selectedUserIds.ifEmpty { listOf(currentUserId) }
        }
        viewModelScope.launch {
            repository.broadcastNotification(
                userIds = targetIds,
                titleAr = titleAr.ifBlank { titleEn },
                titleEn = titleEn.ifBlank { titleAr },
                bodyAr = bodyAr.ifBlank { bodyEn },
                bodyEn = bodyEn.ifBlank { bodyAr },
                category = category,
                actorEmail = userEmail,
                actorRole = effectiveAdminRole.value.name
            ).onSuccess { count ->
                _toastEvents.tryEmit(
                    if (_isArabic.value) "تم إرسال الإشعار بنجاح إلى $count حساب"
                    else "Notification delivered to $count accounts"
                )
            }.onFailure {
                _toastEvents.tryEmit(friendlyError(it, "تعذّر إرسال الإشعار", "Could not send notification"))
            }
        }
    }

    fun broadcastNotification(titleAr: String, titleEn: String, bodyAr: String, bodyEn: String) {
        sendTargetedNotification(NotificationAudience.ALL, emptyList(), "PROMO", titleAr, titleEn, bodyAr, bodyEn)
    }

    fun saveCaptain(captain: Captain) {
        viewModelScope.launch {
            repository.saveCaptain(captain, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ بيانات الكابتن" else "Captain saved") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ بيانات الكابتن", "Could not save captain")) }
        }
    }

    fun hireUserAsCaptain(
        user: UserProfile,
        phone: String,
        vehicle: String,
        zone: String,
        active: Boolean
    ) {
        val uid = user.userId.ifBlank { user.id }
        saveCaptain(
            Captain(
                id = uid,
                captainId = uid,
                name = user.displayName.ifBlank { user.email.substringBefore("@") },
                phone = phone.ifBlank { user.phone.ifBlank { "07700000000" } },
                vehicle = vehicle.ifBlank { "RAFIF Express" },
                zone = zone.ifBlank { "بغداد" },
                online = true,
                active = active
            )
        )
    }

    fun updateUserStatus(userId: String, status: String) {
        viewModelScope.launch {
            repository.updateUserStatus(userId, status, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم تحديث حالة الحساب" else "Account status updated") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر تحديث حالة الحساب", "Could not update status")) }
        }
    }

    fun resolveComplaint(complaintId: String, status: String, resolutionNote: String) {
        viewModelScope.launch {
            repository.resolveComplaint(complaintId, status, resolutionNote, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم تحديث الشكوى" else "Complaint updated") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر تحديث الشكوى", "Could not update complaint")) }
        }
    }

    fun moderateReview(reviewId: String, approved: Boolean) {
        viewModelScope.launch {
            repository.moderateReview(reviewId, approved, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم تحديث حالة التقييم" else "Review updated") }
        }
    }

    fun deleteReview(reviewId: String) {
        viewModelScope.launch {
            repository.deleteReview(reviewId, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حذف التقييم" else "Review deleted") }
        }
    }

    fun saveAdminMember(uid: String, member: AdminMember) {
        viewModelScope.launch {
            repository.saveAdminMember(uid, member, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ التوظيف والصلاحيات" else "Staff permissions saved") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تتطلب هذه العملية صلاحية التوظيف", "Hiring permission required")) }
        }
    }

    fun hireUserAsAdmin(
        user: UserProfile,
        jobTitle: String,
        presetRole: AdminRole,
        permissions: Set<AdminPermission>,
        active: Boolean
    ) {
        val uid = user.userId.ifBlank { user.id }
        val cleanName = user.displayName.ifBlank { user.email.substringBefore("@") }
        val resolvedRole = if (presetRole != AdminRole.CUSTOM && permissions == presetRole.defaultPermissions) {
            presetRole.name
        } else {
            AdminRole.CUSTOM.name
        }
        saveAdminMember(
            uid = uid,
            member = AdminMember(
                id = uid,
                email = user.email,
                name = cleanName,
                role = resolvedRole,
                permissions = permissions.map { it.name },
                jobTitle = jobTitle.trim(),
                active = active
            )
        )
    }

    fun revokeAdminMember(uid: String) {
        viewModelScope.launch {
            repository.revokeAdminMember(uid, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم إنهاء الصلاحيات الإدارية" else "Staff access removed") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تتطلب هذه العملية صلاحية التوظيف", "Hiring permission required")) }
        }
    }

    fun saveSystemSettings(settings: SystemSettings) {
        viewModelScope.launch {
            repository.saveSystemSettings(settings, userEmail, effectiveAdminRole.value.name)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم حفظ إعدادات المتجر" else "Store settings saved") }
                .onFailure { _toastEvents.tryEmit(friendlyError(it, "تعذّر حفظ الإعدادات", "Could not save settings")) }
        }
    }

    fun seedCatalog() {
        viewModelScope.launch {
            repository.seedCatalogToFirestore(userEmail)
                .onSuccess {
                    _deletedFallbackProductIds.value = emptySet()
                    _allowEmptyProductsAfterDelete.value = false
                    _toastEvents.tryEmit(
                        if (_isArabic.value) "تم تحميل التشكيلة الكاملة وإعدادات المتجر بنجاح"
                        else "Starter boutique collection & settings loaded"
                    )
                }
                .onFailure {
                    _toastEvents.tryEmit(friendlyError(it, "تتطلب هذه العملية صلاحية الإدارة", "Management access required"))
                }
        }
    }

    fun submitComplaint(orderNumber: String, subject: String, details: String) {
        val name = (userProfile.value as? UiState.Success)?.data?.displayName ?: userDisplayName
        viewModelScope.launch {
            repository.submitComplaint(name, orderNumber, subject, details)
                .onSuccess { _toastEvents.tryEmit(if (_isArabic.value) "تم إرسال البلاغ بنجاح" else "Report submitted") }
        }
    }
}
