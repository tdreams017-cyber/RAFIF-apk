package com.rafif.core.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class RafifEntryMode {
    UNIFIED_ECOSYSTEM,
    CUSTOMER_ONLY,
    ADMIN_ONLY,
    CAPTAIN_ONLY
}

enum class AppRole(val labelAr: String, val labelEn: String) {
    CUSTOMER("الزبونة", "Customer"),
    ADMIN("الإدارة", "Admin"),
    CAPTAIN("الكابتن", "Captain")
}

enum class AdminPermission(val labelAr: String, val labelEn: String) {
    MANAGE_PRODUCTS("إدارة المنتجات والأقسام", "Products & Categories"),
    MANAGE_ORDERS("إدارة الطلبات والتوصيل", "Orders & Dispatch"),
    MANAGE_MARKETING("العروض والبنرات والإشعارات", "Marketing & Alerts"),
    MANAGE_SUPPORT("الدعم والزبائن والتقييمات", "Support & Customers"),
    MANAGE_FLEET("إدارة الكباتن", "Delivery Fleet"),
    MANAGE_SETTINGS("إعدادات المتجر", "Store Settings"),
    MANAGE_HIRING("التوظيف والصلاحيات", "Hiring & Team Access")
}

enum class AdminRole(val labelAr: String, val labelEn: String) {
    SUPER_ADMIN("مدير عام", "Super Admin"),
    ADMIN("مدير", "Admin"),
    PRODUCT_MANAGER("مدير المنتجات", "Product Manager"),
    ORDER_MANAGER("مدير الطلبات", "Order Manager"),
    SUPPORT_MANAGER("مدير الدعم", "Support Manager"),
    FINANCE_MANAGER("مدير المالية", "Finance Manager"),
    CUSTOM("صلاحيات مخصصة", "Custom Access");

    val defaultPermissions: Set<AdminPermission>
        get() = when (this) {
            SUPER_ADMIN -> AdminPermission.entries.toSet()
            ADMIN -> setOf(
                AdminPermission.MANAGE_PRODUCTS,
                AdminPermission.MANAGE_ORDERS,
                AdminPermission.MANAGE_MARKETING,
                AdminPermission.MANAGE_SUPPORT,
                AdminPermission.MANAGE_FLEET,
                AdminPermission.MANAGE_SETTINGS
            )
            PRODUCT_MANAGER -> setOf(AdminPermission.MANAGE_PRODUCTS, AdminPermission.MANAGE_MARKETING)
            ORDER_MANAGER -> setOf(AdminPermission.MANAGE_ORDERS, AdminPermission.MANAGE_FLEET)
            SUPPORT_MANAGER -> setOf(AdminPermission.MANAGE_SUPPORT)
            FINANCE_MANAGER -> setOf(AdminPermission.MANAGE_MARKETING)
            CUSTOM -> emptySet()
        }

    val canManageProducts: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_PRODUCTS)

    val canManageOrders: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_ORDERS)

    val canManageSupport: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_SUPPORT)

    val canManageFinance: Boolean
        get() = this in listOf(SUPER_ADMIN, ADMIN, FINANCE_MANAGER)

    val canManageMarketing: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_MARKETING)

    val canManageFleet: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_FLEET)

    val canManageSystem: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_SETTINGS)

    val canManageRbac: Boolean
        get() = defaultPermissions.contains(AdminPermission.MANAGE_HIRING)

    companion object {
        fun fromRaw(raw: String?): AdminRole =
            entries.firstOrNull { it.name == raw } ?: ADMIN

        fun resolvePermissions(member: AdminMember?): Set<AdminPermission> {
            if (member == null || !member.active) return emptySet()
            val role = fromRaw(member.role)
            if (role == SUPER_ADMIN) return AdminPermission.entries.toSet()
            return if (member.permissions.isNotEmpty()) {
                member.permissions.mapNotNull { key ->
                    AdminPermission.entries.firstOrNull { it.name == key }
                }.toSet()
            } else {
                role.defaultPermissions
            }
        }
    }
}

enum class OrderStatus(val labelAr: String, val labelEn: String, val stepIndex: Int) {
    RECEIVED("تم استلام الطلب", "Order Received", 0),
    UNDER_REVIEW("قيد المراجعة", "Under Review", 1),
    PREPARING("جارٍ التجهيز", "Preparing", 2),
    READY_FOR_PICKUP("جاهز للاستلام", "Ready for Pickup", 3),
    CAPTAIN_ASSIGNED("تم تعيين كابتن", "Captain Assigned", 4),
    ON_WAY_TO_PICKUP("الكابتن في طريقه للاستلام", "On Way to Pickup", 5),
    ON_WAY_TO_CUSTOMER("الكابتن في طريقه إليكِ", "On Way to Customer", 6),
    DELIVERED("تم التسليم", "Delivered", 7),
    FAILED_DELIVERY("تعذّر التوصيل", "Delivery Failed", -2),
    CANCELLED("تم الإلغاء", "Cancelled", -1);

    companion object {
        fun fromRaw(raw: String?): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: RECEIVED
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val loyaltyPoints: Long = 0L,
    val preferredLang: String = "ar",
    val accountStatus: String = "ACTIVE",
    val lastEntryApp: String = "CUSTOMER",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Address(
    @DocumentId val id: String = "",
    val label: String = "",
    val city: String = "",
    val district: String = "",
    val street: String = "",
    val landmark: String = "",
    val phone: String = "",
    val lat: Double = 33.3152,
    val lng: Double = 44.3661,
    val primaryAddress: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val parentId: String = "",
    val iconKey: String = "local_mall",
    val imageKey: String = "fashion",
    val sortOrder: Long = 0L,
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val descriptionAr: String = "",
    val descriptionEn: String = "",
    val categoryId: String = "",
    val priceIqd: Long = 0L,
    val originalPriceIqd: Long = 0L,
    val discountPercent: Long = 0L,
    val stock: Long = 0L,
    val rating: Double = 4.8,
    val reviewCount: Long = 0L,
    val imageKey: String = "fashion",
    val galleryKeys: List<String> = emptyList(),
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val tag: String = "REGULAR",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Banner(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val subtitleAr: String = "",
    val subtitleEn: String = "",
    val imageKey: String = "hero",
    val targetCategoryId: String = "",
    val sortOrder: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Coupon(
    @DocumentId val id: String = "",
    val code: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val discountPercent: Long = 0L,
    val minOrderIqd: Long = 0L,
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CartItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val imageKey: String = "fashion",
    val unitPriceIqd: Long = 0L,
    val quantity: Long = 1L,
    val selectedSize: String = "",
    val selectedColor: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val productId: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val priceIqd: Long = 0L,
    val imageKey: String = "fashion",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val orderNumber: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryAddress: String = "",
    val deliveryZone: String = "",
    val captainId: String = "",
    val captainName: String = "",
    val status: String = "RECEIVED",
    val paymentMethod: String = "COD",
    val couponCode: String = "",
    val subtotalIqd: Long = 0L,
    val deliveryFeeIqd: Long = 0L,
    val discountIqd: Long = 0L,
    val totalIqd: Long = 0L,
    val itemCount: Long = 1L,
    val itemsSummary: List<String> = emptyList(),
    val statusHistory: List<String> = emptyList(),
    val failureReason: String = "",
    val deliveryProofNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedStatus: OrderStatus get() = OrderStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class Captain(
    @DocumentId val id: String = "",
    val captainId: String = "",
    val name: String = "",
    val phone: String = "",
    val vehicle: String = "",
    val zone: String = "",
    val online: Boolean = true,
    val active: Boolean = true,
    val completedDeliveries: Long = 0L,
    val earningsIqd: Long = 0L,
    val rating: Double = 4.9,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val productId: String = "",
    val userId: String = "",
    val userName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val approved: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val titleAr: String = "",
    val titleEn: String = "",
    val bodyAr: String = "",
    val bodyEn: String = "",
    val category: String = "SYSTEM",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminNotification(
    @DocumentId val id: String = "",
    val type: String = "SYSTEM",
    val titleAr: String = "",
    val titleEn: String = "",
    val bodyAr: String = "",
    val bodyEn: String = "",
    val actorId: String = "",
    val targetId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportMessage(
    @DocumentId val id: String = "",
    val sender: String = "CUSTOMER",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val orderNumber: String = "",
    val subject: String = "",
    val details: String = "",
    val status: String = "OPEN",
    val resolutionNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminMember(
    @DocumentId val id: String = "",
    val email: String = "",
    val name: String = "",
    val role: String = "ADMIN",
    val permissions: List<String> = emptyList(),
    val jobTitle: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class InventoryLog(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val change: Long = 0L,
    val previousStock: Long = 0L,
    val newStock: Long = 0L,
    val reason: String = "",
    val actorId: String = "",
    val actorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val actorEmail: String = "",
    val actorRole: String = "",
    val action: String = "",
    val targetCollection: String = "",
    val targetId: String = "",
    val details: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SystemSettings(
    @DocumentId val id: String = "platform",
    val storeNameAr: String = "رَفِيف",
    val storeNameEn: String = "RAFIF",
    val supportPhone: String = "07701234567",
    val minOrderIqd: Long = 15000L,
    val defaultDeliveryFeeIqd: Long = 5000L,
    val freeDeliveryThresholdIqd: Long = 100000L,
    val expressFeeIqd: Long = 8000L,
    val deliveryZones: List<String> = listOf(
        "بغداد - المنصور والكرخ:5000",
        "بغداد - الكرادة وزيونة:5000",
        "بغداد - الجادرية والأعظمية:6000",
        "أربيل والبصرة والمحافظات:8000"
    ),
    val cancellationPolicyAr: String = "يمكنكِ إلغاء الطلب مجاناً قبل استلامه من قِبل كابتن التوصيل. بعد خروج الطلب للتوصيل يرجى التواصل مع خدمة العملاء.",
    val cancellationPolicyEn: String = "Orders may be cancelled free of charge before captain dispatch. Once dispatched, please contact RAFIF Concierge.",
    val privacyPolicyAr: String = "تلتزم منصة رَفِيف بحماية بياناتكِ الشخصية وعناوين التوصيل وفق أعلى معايير الخصوصية، ولا تتم مشاركة أي معلومات خارج نطاق توصيل طلباتكِ.",
    val privacyPolicyEn: String = "RAFIF strictly protects your personal profile and delivery addresses. Information is used solely to fulfill and deliver your orders.",
    val termsAr: String = "باستخدامكِ منصة رَفِيف فإنكِ توافقين على سياسة الدفع عند الاستلام وفحص المنتج عند التسليم وضمان الأصالة 100%.",
    val termsEn: String = "By shopping with RAFIF, you agree to Cash-on-Delivery inspection terms and our 100% authenticity guarantee.",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parseZoneFees(): List<Pair<String, Long>> =
        deliveryZones.mapNotNull { entry ->
            val parts = entry.split(":")
            val name = parts.firstOrNull()?.trim().orEmpty()
            val fee = parts.getOrNull(1)?.trim()?.toLongOrNull() ?: defaultDeliveryFeeIqd
            if (name.isNotBlank()) name to fee else null
        }.ifEmpty { listOf("بغداد - التوصيل القياسي" to defaultDeliveryFeeIqd) }

    companion object {
        fun default(): SystemSettings = SystemSettings()
    }
}
