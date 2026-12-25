package com.rafif.core.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafif.core.data.AdminMember
import com.rafif.core.data.AdminNotification
import com.rafif.core.data.AdminPermission
import com.rafif.core.data.AdminRole
import com.rafif.core.data.AppRole
import com.rafif.core.data.AuditLog
import com.rafif.core.data.Banner
import com.rafif.core.data.Captain
import com.rafif.core.data.Category
import com.rafif.core.data.Complaint
import com.rafif.core.data.Coupon
import com.rafif.core.data.InventoryLog
import com.rafif.core.data.NotificationItem
import com.rafif.core.data.Order
import com.rafif.core.data.OrderStatus
import com.rafif.core.data.Product
import com.rafif.core.data.Review
import com.rafif.core.data.SystemSettings
import com.rafif.core.data.UserProfile
import com.rafif.core.viewmodel.NotificationAudience
import com.rafif.core.ui.components.AnimatedCounterText
import com.rafif.core.ui.components.LogoVariant
import com.rafif.core.ui.components.RafifBrandLockup
import com.rafif.core.ui.components.RafifImage
import com.rafif.core.ui.components.RafifImagePickerSection
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.components.RafifRoleSwitcher
import com.rafif.core.ui.components.RafifSecondaryButton
import com.rafif.core.ui.components.encodePickedImageToDataUri
import com.rafif.core.ui.components.formatIqd
import kotlinx.coroutines.launch
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.ErrorCrimson
import com.rafif.core.ui.theme.ErrorSoft
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import com.rafif.core.ui.theme.SuccessEmerald
import com.rafif.core.ui.theme.SuccessSoft
import com.rafif.core.ui.theme.WarningAmber

private enum class AdminTab(val labelAr: String, val labelEn: String) {
    DASHBOARD("لوحة التحكم", "Dashboard"),
    PRODUCTS("المنتجات", "Products"),
    CATEGORIES("الأقسام", "Categories"),
    ORDERS("الطلبات", "Orders"),
    MARKETING("التسويق والبنرات", "Marketing"),
    NOTIFICATIONS("الإشعارات", "Notifications"),
    HIRING("التوظيف والفريق", "Hiring & Team"),
    SUPPORT("الزبائن والدعم", "Support & Users"),
    SETTINGS("الإعدادات والنشاط", "Settings & Activity")
}

private fun productTagLabel(tag: String, isArabic: Boolean): String = when (tag) {
    "BEST_SELLER" -> if (isArabic) "الأكثر مبيعاً" else "Best Seller"
    "NEW_ARRIVAL" -> if (isArabic) "وصل حديثاً" else "New Arrival"
    "RAFIF_PICK" -> if (isArabic) "اختيار رَفِيف" else "RAFIF Pick"
    "DAILY_DEAL" -> if (isArabic) "عرض يومي" else "Daily Deal"
    else -> if (isArabic) "أساسي" else "Essential"
}

@Composable
fun AdminAppScreen(
    isArabic: Boolean,
    reducedMotion: Boolean,
    showRoleSwitcher: Boolean,
    isAdminUser: Boolean,
    isSuperAdmin: Boolean,
    currentAppRole: AppRole,
    currentAdminRole: AdminRole,
    effectivePermissions: Set<AdminPermission> = currentAdminRole.defaultPermissions,
    currentAdminName: String = "",
    currentAdminEmail: String = "",
    products: List<Product>,
    categories: List<Category>,
    banners: List<Banner>,
    orders: List<Order>,
    captains: List<Captain>,
    coupons: List<Coupon>,
    users: List<UserProfile>,
    reviews: List<Review>,
    complaints: List<Complaint>,
    admins: List<AdminMember>,
    inventoryLogs: List<InventoryLog>,
    auditLogs: List<AuditLog>,
    adminNotifications: List<AdminNotification> = emptyList(),
    personalNotifications: List<NotificationItem> = emptyList(),
    systemSettings: SystemSettings,
    onSelectAppRole: (AppRole) -> Unit,
    onSelectAdminRole: (AdminRole) -> Unit,
    onSeedCatalog: () -> Unit,
    onSaveProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onDeleteProducts: (List<String>) -> Unit = { ids -> ids.forEach(onDeleteProduct) },
    onSaveCategory: (Category) -> Unit,
    onDeleteCategory: (String) -> Unit = {},
    onRestoreDefaultCategories: (Boolean) -> Unit = {},
    onSaveCoupon: (Coupon) -> Unit,
    onSaveBanner: (Banner) -> Unit,
    onBroadcastNotification: (String, String, String, String) -> Unit,
    onSendTargetedNotification: (
        audience: NotificationAudience,
        selectedUserIds: List<String>,
        category: String,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onMarkAdminNotifRead: (String) -> Unit = {},
    onMarkAllAdminNotifsRead: () -> Unit = {},
    onMarkPersonalNotifRead: (String) -> Unit = {},
    onUpdateOrder: (order: Order, status: OrderStatus, captainId: String?, captainName: String?) -> Unit,
    onSaveCaptain: (Captain) -> Unit,
    onUpdateUserStatus: (String, String) -> Unit,
    onResolveComplaint: (String, String, String) -> Unit,
    onModerateReview: (String, Boolean) -> Unit,
    onDeleteReview: (String) -> Unit,
    onSaveAdminMember: (String, AdminMember) -> Unit = { _, _ -> },
    onHireUserAsAdmin: (UserProfile, String, AdminRole, Set<AdminPermission>, Boolean) -> Unit = { _, _, _, _, _ -> },
    onHireUserAsCaptain: (UserProfile, String, String, String, Boolean) -> Unit = { _, _, _, _, _ -> },
    onRevokeAdminMember: (String) -> Unit = {},
    onSaveSystemSettings: (SystemSettings) -> Unit,
    onSignOut: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(AdminTab.DASHBOARD) }
    var timeRange by remember { mutableStateOf("MONTH") }
    var orderFilter by remember { mutableStateOf("ALL") }
    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var productSearchQuery by remember { mutableStateOf("") }
    var productSelectMode by remember { mutableStateOf(false) }
    var selectedProductIds by remember { mutableStateOf(setOf<String>()) }
    var showBulkDeleteProductsDialog by remember { mutableStateOf(false) }
    var showCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var categoryToDelete by remember { mutableStateOf<Category?>(null) }
    var showRestoreCategoriesDialog by remember { mutableStateOf(false) }
    var assignOrder by remember { mutableStateOf<Order?>(null) }

    val canManageProducts = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_PRODUCTS)
    val canManageOrders = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_ORDERS)
    val canManageMarketing = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_MARKETING)
    val canManageSupport = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_SUPPORT)
    val canManageFleet = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_FLEET) ||
        effectivePermissions.contains(AdminPermission.MANAGE_ORDERS)
    val canManageSettings = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_SETTINGS)
    val canManageHiring = isSuperAdmin && currentAdminRole == AdminRole.SUPER_ADMIN ||
        effectivePermissions.contains(AdminPermission.MANAGE_HIRING)

    val unreadNotifCount = adminNotifications.count { !it.read } + personalNotifications.count { !it.read }
    val confirmedRevenue = orders.filter { it.parsedStatus == OrderStatus.DELIVERED }.sumOf { it.totalIqd }
    val pendingRevenue = orders.filter {
        it.parsedStatus !in listOf(OrderStatus.DELIVERED, OrderStatus.CANCELLED, OrderStatus.FAILED_DELIVERY)
    }.sumOf { it.totalIqd }
    val deliveryFeesTotal = orders.filter { it.parsedStatus == OrderStatus.DELIVERED }.sumOf { it.deliveryFeeIqd }
    val lowStock = products.count { it.stock <= 10 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(DeepPlum, DeepRaspberry)))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        RafifBrandLockup(variant = LogoVariant.LIGHT, compact = true)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = RosePink, modifier = Modifier.size(16.dp))
                            Text(
                                text = if (isArabic) "تطبيق الإدارة • ${currentAdminRole.labelAr}" else "RAFIF ADMIN • ${currentAdminRole.labelEn}",
                                style = MaterialTheme.typography.labelMedium,
                                color = RosePink
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (isAdminUser || showRoleSwitcher) {
                            IconButton(
                                onClick = { selectedTab = AdminTab.NOTIFICATIONS },
                                modifier = Modifier.testTag("admin_notifications_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifCount > 0) {
                                            Badge(containerColor = HotPink) {
                                                Text("$unreadNotifCount", color = PureWhite)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        Icons.Rounded.Notifications,
                                        contentDescription = if (isArabic) "الإشعارات" else "Notifications",
                                        tint = PureWhite
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isAdminUser) SuccessEmerald else WarningAmber
                        ) {
                            Text(
                                if (isAdminUser) (if (isArabic) "موثّق" else "Verified") else (if (isArabic) "مقيّد" else "Restricted"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        if (!showRoleSwitcher && onSignOut != null) {
                            IconButton(onClick = onSignOut) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out", tint = PureWhite)
                            }
                        }
                    }
                }

                if (showRoleSwitcher) {
                    RafifRoleSwitcher(
                        currentRole = currentAppRole,
                        isArabic = isArabic,
                        onSelectRole = onSelectAppRole
                    )
                }

                LazyRow(
                    modifier = Modifier.testTag("admin_tabs_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(AdminTab.entries) { tab ->
                        val active = tab == selectedTab
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) PureWhite else PureWhite.copy(alpha = 0.14f),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { selectedTab = tab }
                                .testTag("admin_tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = when (tab) {
                                        AdminTab.DASHBOARD -> Icons.Rounded.Dashboard
                                        AdminTab.PRODUCTS -> Icons.Rounded.Inventory2
                                        AdminTab.CATEGORIES -> Icons.Rounded.Category
                                        AdminTab.ORDERS -> Icons.Rounded.ReceiptLong
                                        AdminTab.MARKETING -> Icons.Rounded.Campaign
                                        AdminTab.NOTIFICATIONS -> Icons.Rounded.Notifications
                                        AdminTab.HIRING -> Icons.Rounded.Badge
                                        AdminTab.SUPPORT -> Icons.Rounded.SupportAgent
                                        AdminTab.SETTINGS -> Icons.Rounded.Settings
                                    },
                                    contentDescription = null,
                                    tint = if (active) DeepRaspberry else PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    if (isArabic) tab.labelAr else tab.labelEn,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) DeepPlum else PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!isAdminUser && !showRoleSwitcher) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(shape = RoundedCornerShape(24.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(48.dp))
                        Text(
                            if (isArabic) "بانتظار التوظيف ومنح الصلاحيات" else "Awaiting Staff Hiring & Access",
                            style = MaterialTheme.typography.headlineSmall,
                            color = DeepPlum
                        )
                        if (currentAdminEmail.isNotBlank() || currentAdminName.isNotBlank()) {
                            Surface(shape = RoundedCornerShape(14.dp), color = SoftBlush, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (currentAdminName.isNotBlank()) {
                                        Text(currentAdminName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                    }
                                    if (currentAdminEmail.isNotBlank()) {
                                        Text(currentAdminEmail, style = MaterialTheme.typography.bodySmall, color = DeepRaspberry)
                                    }
                                }
                            }
                        }
                        Text(
                            if (isArabic) "تم تسجيل حسابك في سجل التوظيف بتطبيق الإدارة. يظهر حسابك الآن لمدير المنصة لتفعيل التوظيف وتحديد صلاحياتك."
                            else "Your account is now visible in the Admin Hiring Directory. Management can assign your role and permissions to grant access.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMauve
                        )
                        if (onSignOut != null) {
                            RafifSecondaryButton(
                                text = if (isArabic) "تبديل الحساب" else "Switch Account",
                                icon = Icons.AutoMirrored.Rounded.Logout,
                                onClick = onSignOut,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
            return
        }

        when (selectedTab) {
            AdminTab.DASHBOARD -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (isSuperAdmin) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(AdminRole.entries) { role ->
                                    FilterChip(
                                        selected = currentAdminRole == role,
                                        onClick = { onSelectAdminRole(role) },
                                        label = { Text(if (isArabic) role.labelAr else role.labelEn) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepPlum,
                                            selectedLabelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (canManageProducts) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SoftBlush,
                                border = androidx.compose.foundation.BorderStroke(1.dp, RosePink),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.Category, contentDescription = null, tint = DeepRaspberry, modifier = Modifier.size(28.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (isArabic) "تشكيلة البداية الجاهزة" else "Starter Boutique Collection",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DeepPlum
                                        )
                                        Text(
                                            if (isArabic) "تحميل التشكيلة الكاملة من الأقسام والمنتجات والبنرات والعروض وإعدادات المتجر"
                                            else "Load curated departments, products, banners, coupons & boutique settings",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedMauve
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = DeepRaspberry,
                                        modifier = Modifier
                                            .clickable(onClick = onSeedCatalog)
                                            .testTag("seed_catalog_button")
                                    ) {
                                        Text(
                                            if (isArabic) "تحميل التشكيلة" else "Load Collection",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard(
                                    title = if (isArabic) "المبيعات المؤكدة" else "Confirmed Sales",
                                    value = confirmedRevenue.toInt(),
                                    suffix = if (isArabic) " د.ع" else " IQD",
                                    reducedMotion = reducedMotion,
                                    accent = SuccessEmerald,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    title = if (isArabic) "مبيعات قيد التوصيل" else "Active Orders Value",
                                    value = pendingRevenue.toInt(),
                                    suffix = if (isArabic) " د.ع" else " IQD",
                                    reducedMotion = reducedMotion,
                                    accent = HotPink,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                AdminKpiCard(
                                    title = if (isArabic) "الطلبات" else "Orders",
                                    value = orders.size,
                                    reducedMotion = reducedMotion,
                                    accent = DeepRaspberry,
                                    modifier = Modifier.weight(1f)
                                )
                                AdminKpiCard(
                                    title = if (isArabic) "مخزون منخفض" else "Low Stock",
                                    value = lowStock,
                                    reducedMotion = reducedMotion,
                                    accent = WarningAmber,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = PureWhite,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (isArabic) "التقرير المالي والمبيعات" else "Financial & Sales Analytics", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("TODAY" to (if (isArabic) "اليوم" else "Day"), "WEEK" to (if (isArabic) "أسبوع" else "Wk"), "MONTH" to (if (isArabic) "شهر" else "Mo")).forEach { (k, l) ->
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (timeRange == k) DeepRaspberry else SoftBlush,
                                                modifier = Modifier.clickable { timeRange = k }
                                            ) {
                                                Text(
                                                    l,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (timeRange == k) PureWhite else DeepPlum,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                val bars = when (timeRange) {
                                    "TODAY" -> listOf(0.45f, 0.72f, 0.58f, 0.88f, 0.65f, 0.94f, 0.78f)
                                    "WEEK" -> listOf(0.55f, 0.62f, 0.80f, 0.74f, 0.92f, 0.86f, 0.70f)
                                    else -> listOf(0.42f, 0.60f, 0.52f, 0.78f, 0.85f, 0.96f, 0.88f)
                                }
                                val labels = if (isArabic) listOf("س", "ح", "ن", "ث", "ر", "خ", "ج") else listOf("S", "S", "M", "T", "W", "T", "F")
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                        .padding(top = 8.dp)
                                ) {
                                    val barW = size.width / (bars.size * 1.8f)
                                    val gap = (size.width - barW * bars.size) / (bars.size + 1)
                                    bars.forEachIndexed { i, fraction ->
                                        val x = gap + i * (barW + gap)
                                        val h = size.height * fraction
                                        drawRoundRect(SoftBlush, Offset(x, 0f), Size(barW, size.height), CornerRadius(14f, 14f))
                                        drawRoundRect(Brush.verticalGradient(listOf(HotPink, DeepRaspberry)), Offset(x, size.height - h), Size(barW, h), CornerRadius(14f, 14f))
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    labels.forEach { Text(it, style = MaterialTheme.typography.labelSmall, color = MutedMauve) }
                                }
                                Text(
                                    if (isArabic) "• رسوم التوصيل المحصلة: ${formatIqd(deliveryFeesTotal, true)}"
                                    else "• Collected Delivery Fees: ${formatIqd(deliveryFeesTotal, false)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepRaspberry
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isArabic) "ملخص المنصة المباشر" else "Live Platform Overview", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                                Text(if (isArabic) "• الأقسام: ${categories.size} قسماً • البنرات: ${banners.count { it.active }}" else "• Categories: ${categories.size} • Active Banners: ${banners.count { it.active }}", color = MutedMauve)
                                Text(if (isArabic) "• الكباتن النشطون: ${captains.count { it.online && it.active }} / ${captains.size}" else "• Active Online Captains: ${captains.count { it.online && it.active }} / ${captains.size}", color = MutedMauve)
                                Text(if (isArabic) "• التقييمات: ${reviews.size} • الشكاوى المفتوحة: ${complaints.count { it.status == "OPEN" }}" else "• Reviews: ${reviews.size} • Open Complaints: ${complaints.count { it.status == "OPEN" }}", color = MutedMauve)
                                Text(if (isArabic) "• حسابات الزبائن: ${users.size} • سجل العمليات: ${auditLogs.size}" else "• Registered Customers: ${users.size} • Activity Entries: ${auditLogs.size}", color = MutedMauve)
                            }
                        }
                    }
                }
            }

            AdminTab.PRODUCTS -> {
                val filteredProducts = remember(products, productSearchQuery) {
                    val q = productSearchQuery.trim().lowercase()
                    if (q.isEmpty()) products
                    else products.filter {
                        it.nameAr.lowercase().contains(q) ||
                            it.nameEn.lowercase().contains(q) ||
                            it.categoryId.lowercase().contains(q)
                    }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!canManageProducts) {
                        item { PermissionNoticeCard(isArabic, if (isArabic) "المنتجات والأقسام" else "Products & Categories") }
                    } else {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                RafifPrimaryButton(
                                    text = if (isArabic) "+ إضافة منتج جديد" else "+ Add New Product",
                                    icon = Icons.Rounded.Add,
                                    onClick = { editingProduct = null; showProductDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = productSearchQuery,
                                    onValueChange = { productSearchQuery = it },
                                    placeholder = {
                                        Text(if (isArabic) "بحث عن منتج لحذفه أو تعديله..." else "Search products to edit or delete...")
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null, tint = DeepRaspberry)
                                    },
                                    trailingIcon = {
                                        if (productSearchQuery.isNotEmpty()) {
                                            IconButton(onClick = { productSearchQuery = "" }) {
                                                Icon(Icons.Rounded.Close, contentDescription = if (isArabic) "مسح البحث" else "Clear search")
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("admin_product_search_input")
                                )
                                if (products.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                productSelectMode = !productSelectMode
                                                if (!productSelectMode) selectedProductIds = emptySet()
                                            },
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, if (productSelectMode) DeepRaspberry else SoftBorder),
                                            modifier = Modifier.testTag("toggle_product_select_mode")
                                        ) {
                                            Icon(
                                                imageVector = if (productSelectMode) Icons.Rounded.Close else Icons.Rounded.Checklist,
                                                contentDescription = null,
                                                tint = DeepRaspberry,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (productSelectMode) {
                                                    if (isArabic) "إلغاء التحديد" else "Cancel Select"
                                                } else {
                                                    if (isArabic) "تحديد للحذف" else "Select to Delete"
                                                },
                                                color = DeepRaspberry
                                            )
                                        }
                                        if (productSelectMode) {
                                            TextButton(
                                                onClick = {
                                                    val visibleIds = filteredProducts.map { it.id }.toSet()
                                                    selectedProductIds = if (selectedProductIds.containsAll(visibleIds) && visibleIds.isNotEmpty()) {
                                                        emptySet()
                                                    } else {
                                                        visibleIds
                                                    }
                                                },
                                                modifier = Modifier.testTag("select_all_products_button")
                                            ) {
                                                Text(
                                                    if (isArabic) "تحديد الكل (${filteredProducts.size})" else "Select All (${filteredProducts.size})",
                                                    color = DeepPlum
                                                )
                                            }
                                            Spacer(Modifier.weight(1f))
                                            if (selectedProductIds.isNotEmpty()) {
                                                OutlinedButton(
                                                    onClick = { showBulkDeleteProductsDialog = true },
                                                    shape = RoundedCornerShape(50),
                                                    border = BorderStroke(1.dp, ErrorCrimson),
                                                    modifier = Modifier.testTag("bulk_delete_products_button")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteSweep,
                                                        contentDescription = null,
                                                        tint = ErrorCrimson,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = if (isArabic) "حذف (${selectedProductIds.size})" else "Delete (${selectedProductIds.size})",
                                                        color = ErrorCrimson,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (filteredProducts.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = PureWhite,
                                border = BorderStroke(1.dp, SoftBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isArabic) "لا توجد منتجات حالياً" else "No products found",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedMauve,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredProducts, key = { it.id }) { p ->
                            val isSelected = selectedProductIds.contains(p.id)
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isSelected) ErrorSoft.copy(alpha = 0.65f) else PureWhite,
                                border = BorderStroke(1.dp, if (isSelected) ErrorCrimson else SoftBorder),
                                modifier = Modifier.then(
                                    if (productSelectMode && canManageProducts) {
                                        Modifier.clickable {
                                            selectedProductIds = if (isSelected) selectedProductIds - p.id else selectedProductIds + p.id
                                        }
                                    } else Modifier
                                )
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (productSelectMode && canManageProducts) {
                                        Checkbox(
                                            checked = isSelected,
                                            onCheckedChange = { checked ->
                                                selectedProductIds = if (checked) selectedProductIds + p.id else selectedProductIds - p.id
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = ErrorCrimson),
                                            modifier = Modifier.testTag("select_product_${p.id}")
                                        )
                                    }
                                    RafifImage(p.imageKey, p.nameEn, modifier = Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            if (isArabic) p.nameAr else p.nameEn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = DeepPlum,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${formatIqd(p.priceIqd, isArabic)} • ${if (isArabic) "المخزون:" else "Stock:"} ${p.stock} • ${productTagLabel(p.tag, isArabic)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DeepRaspberry
                                        )
                                    }
                                    if (canManageProducts && !productSelectMode) {
                                        IconButton(
                                            onClick = { editingProduct = p; showProductDialog = true },
                                            modifier = Modifier.testTag("edit_product_${p.id}")
                                        ) {
                                            Icon(Icons.Rounded.Edit, contentDescription = if (isArabic) "تعديل المنتج" else "Edit Product", tint = DeepPlum)
                                        }
                                        IconButton(
                                            onClick = { productToDelete = p },
                                            modifier = Modifier.testTag("delete_product_${p.id}")
                                        ) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = if (isArabic) "حذف المنتج" else "Delete Product", tint = ErrorCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminTab.CATEGORIES -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!canManageProducts) {
                        item { PermissionNoticeCard(isArabic, if (isArabic) "المنتجات والأقسام" else "Products & Categories") }
                    } else {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                RafifPrimaryButton(
                                    text = if (isArabic) "+ إضافة قسم جديد" else "+ Add Category",
                                    icon = Icons.Rounded.Add,
                                    onClick = { editingCategory = null; showCategoryDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                RafifSecondaryButton(
                                    text = if (isArabic) "استعادة الأقسام الافتراضية" else "Restore Default Categories",
                                    icon = Icons.Rounded.Replay,
                                    onClick = { showRestoreCategoriesDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("restore_categories_button")
                                )
                            }
                        }
                    }
                    items(categories, key = { it.id }) { cat ->
                        val parentName = categories.firstOrNull { it.id == cat.parentId }?.let {
                            if (isArabic) it.nameAr else it.nameEn
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = PureWhite,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RafifImage(
                                    imageKey = cat.imageKey,
                                    contentDescription = if (isArabic) cat.nameAr else cat.nameEn,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isArabic) cat.nameAr else cat.nameEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                    Text(
                                        if (parentName != null) "${if (isArabic) "تابع لـ:" else "Parent:"} $parentName"
                                        else (if (isArabic) cat.nameEn else cat.nameAr),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedMauve
                                    )
                                }
                                if (canManageProducts) {
                                    IconButton(onClick = { editingCategory = cat; showCategoryDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Category", tint = DeepPlum)
                                    }
                                    IconButton(
                                        onClick = { categoryToDelete = cat },
                                        modifier = Modifier.testTag("delete_category_${cat.id}")
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Category", tint = ErrorCrimson)
                                    }
                                }
                                Switch(
                                    checked = cat.visible,
                                    enabled = canManageProducts,
                                    onCheckedChange = { onSaveCategory(cat.copy(visible = it)) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                                )
                            }
                        }
                    }
                }
            }

            AdminTab.ORDERS -> {
                val filteredOrders = remember(orders, orderFilter) {
                    if (orderFilter == "ALL") orders else orders.filter { it.status == orderFilter }
                }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!canManageOrders) {
                        item { PermissionNoticeCard(isArabic, if (isArabic) "إدارة الطلبات" else "Orders & Dispatch") }
                    }
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = orderFilter == "ALL",
                                    onClick = { orderFilter = "ALL" },
                                    label = { Text(if (isArabic) "الكل (${orders.size})" else "All (${orders.size})") }
                                )
                            }
                            items(OrderStatus.entries) { st ->
                                FilterChip(
                                    selected = orderFilter == st.name,
                                    onClick = { orderFilter = st.name },
                                    label = { Text(if (isArabic) st.labelAr else st.labelEn) }
                                )
                            }
                        }
                    }
                    if (filteredOrders.isEmpty()) {
                        item {
                            Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    if (isArabic) "لا توجد طلبات مطابقة حالياً" else "No matching orders yet",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedMauve,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }
                    }
                    items(filteredOrders, key = { it.id }) { order ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(order.orderNumber, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                    Text(formatIqd(order.totalIqd, isArabic), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepRaspberry)
                                }
                                Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                                Text("${order.deliveryAddress}${if (order.deliveryZone.isNotBlank()) " (${order.deliveryZone})" else ""}", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                                Text(
                                    if (isArabic) "الحالة: ${order.parsedStatus.labelAr} • الكابتن: ${order.captainName.ifBlank { "غير معيّن" }}"
                                    else "Status: ${order.parsedStatus.labelEn} • Captain: ${order.captainName.ifBlank { "Unassigned" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepPlum
                                )
                                if (order.failureReason.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = ErrorSoft) {
                                        Text(order.failureReason, style = MaterialTheme.typography.labelSmall, color = ErrorCrimson, modifier = Modifier.padding(8.dp))
                                    }
                                }
                                if (canManageOrders) {
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        item {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = DeepRaspberry,
                                                modifier = Modifier.clickable { assignOrder = order }
                                            ) {
                                                Text(
                                                    if (isArabic) "تعيين كابتن" else "Assign Captain",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = PureWhite,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                        items(
                                            listOf(
                                                OrderStatus.UNDER_REVIEW,
                                                OrderStatus.PREPARING,
                                                OrderStatus.READY_FOR_PICKUP,
                                                OrderStatus.DELIVERED,
                                                OrderStatus.CANCELLED
                                            )
                                        ) { st ->
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = SoftBlush,
                                                modifier = Modifier.clickable { onUpdateOrder(order, st, null, null) }
                                            ) {
                                                Text(
                                                    if (isArabic) st.labelAr else st.labelEn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DeepPlum,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AdminTab.MARKETING -> AdminMarketingTab(
                isArabic = isArabic,
                canEdit = canManageMarketing,
                banners = banners,
                coupons = coupons,
                categories = categories,
                onSaveBanner = onSaveBanner,
                onSaveCoupon = onSaveCoupon,
                onBroadcastNotification = onBroadcastNotification
            )

            AdminTab.NOTIFICATIONS -> AdminNotificationsTab(
                isArabic = isArabic,
                canSendAlerts = canManageMarketing,
                adminNotifications = adminNotifications,
                personalNotifications = personalNotifications,
                users = users,
                onMarkAdminNotifRead = onMarkAdminNotifRead,
                onMarkAllAdminNotifsRead = onMarkAllAdminNotifsRead,
                onMarkPersonalNotifRead = onMarkPersonalNotifRead,
                onSendTargetedNotification = onSendTargetedNotification
            )

            AdminTab.HIRING -> AdminHiringAndFleetTab(
                isArabic = isArabic,
                canManageHiring = canManageHiring,
                canManageFleet = canManageFleet,
                users = users,
                captains = captains,
                admins = admins,
                onSaveCaptain = onSaveCaptain,
                onHireUserAsAdmin = onHireUserAsAdmin,
                onHireUserAsCaptain = onHireUserAsCaptain,
                onRevokeAdminMember = onRevokeAdminMember
            )

            AdminTab.SUPPORT -> AdminSupportTab(
                isArabic = isArabic,
                canManage = canManageSupport,
                users = users,
                complaints = complaints,
                reviews = reviews,
                onUpdateUserStatus = onUpdateUserStatus,
                onResolveComplaint = onResolveComplaint,
                onModerateReview = onModerateReview,
                onDeleteReview = onDeleteReview
            )

            AdminTab.SETTINGS -> AdminSettingsLogsTab(
                isArabic = isArabic,
                canManageSystem = canManageSettings,
                settings = systemSettings,
                inventoryLogs = inventoryLogs,
                auditLogs = auditLogs,
                onSaveSettings = onSaveSystemSettings
            )
        }
    }

    if (showProductDialog) {
        val initial = editingProduct
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        var nameAr by remember(initial) { mutableStateOf(initial?.nameAr ?: "") }
        var nameEn by remember(initial) { mutableStateOf(initial?.nameEn ?: "") }
        var descAr by remember(initial) { mutableStateOf(initial?.descriptionAr ?: "تصميم فاخر من رفيف") }
        var priceText by remember(initial) { mutableStateOf(initial?.priceIqd?.toString() ?: "75000") }
        var discountText by remember(initial) { mutableStateOf(initial?.discountPercent?.toString() ?: "0") }
        var stockText by remember(initial) { mutableStateOf(initial?.stock?.toString() ?: "10") }
        var selectedCatId by remember(initial) { mutableStateOf(initial?.categoryId ?: categories.firstOrNull()?.id ?: "cat_women_clothing") }
        var selectedTag by remember(initial) { mutableStateOf(initial?.tag ?: "NEW_ARRIVAL") }
        var imageKey by remember(initial) { mutableStateOf(initial?.imageKey ?: "fashion") }
        var extraGallery by remember(initial) {
            mutableStateOf(initial?.galleryKeys?.filter { it != initial.imageKey }?.take(3) ?: emptyList())
        }

        val galleryLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri ->
            if (uri != null && extraGallery.size < 3) {
                scope.launch {
                    val encoded = encodePickedImageToDataUri(context, uri, maxDimension = 560, maxChars = 160_000)
                    if (encoded != null) {
                        extraGallery = (extraGallery + encoded).take(3)
                    }
                }
            }
        }

        AlertDialog(
            onDismissRequest = { showProductDialog = false },
            title = { Text(if (initial == null) (if (isArabic) "إضافة منتج" else "Add Product") else (if (isArabic) "تعديل منتج" else "Edit Product")) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RafifImagePickerSection(
                        isArabic = isArabic,
                        imageKey = imageKey,
                        titleAr = "الصورة الرئيسية للمنتج",
                        titleEn = "Primary Product Photo",
                        maxDimension = 720,
                        onImageSelected = { imageKey = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isArabic) "صور إضافية للمعرض (${extraGallery.size}/3)" else "Gallery Photos (${extraGallery.size}/3)",
                            style = MaterialTheme.typography.labelMedium,
                            color = DeepPlum
                        )
                        if (extraGallery.size < 3) {
                            TextButton(
                                onClick = {
                                    galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp), tint = DeepRaspberry)
                                Text(if (isArabic) " إضافة صورة" else " Add Photo", color = DeepRaspberry)
                            }
                        }
                    }

                    if (extraGallery.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(extraGallery) { gKey ->
                                Box(modifier = Modifier.size(58.dp)) {
                                    RafifImage(
                                        imageKey = gKey,
                                        contentDescription = "Gallery photo",
                                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                    )
                                    IconButton(
                                        onClick = { extraGallery = extraGallery.filterNot { it == gKey } },
                                        modifier = Modifier.align(Alignment.TopEnd).size(24.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(18.dp).clip(CircleShape).background(PureWhite.copy(alpha = 0.9f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = DeepPlum, modifier = Modifier.size(12.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedTextField(nameAr, { nameAr = it }, label = { Text(if (isArabic) "الاسم بالعربية" else "Arabic Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(nameEn, { nameEn = it }, label = { Text(if (isArabic) "الاسم بالإنجليزية" else "English Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(descAr, { descAr = it }, label = { Text(if (isArabic) "الوصف" else "Description") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(priceText, { priceText = it }, label = { Text(if (isArabic) "السعر" else "Price") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(discountText, { discountText = it }, label = { Text(if (isArabic) "خصم %" else "Disc %") }, modifier = Modifier.weight(0.7f))
                        OutlinedTextField(stockText, { stockText = it }, label = { Text(if (isArabic) "المخزون" else "Stock") }, modifier = Modifier.weight(0.7f))
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("BEST_SELLER", "NEW_ARRIVAL", "RAFIF_PICK", "DAILY_DEAL", "REGULAR")) { t ->
                            FilterChip(selected = selectedTag == t, onClick = { selectedTag = t }, label = { Text(productTagLabel(t, isArabic)) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories.take(10), key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCatId == cat.id,
                                onClick = { selectedCatId = cat.id },
                                label = { Text(if (isArabic) cat.nameAr else cat.nameEn) }
                            )
                        }
                    }
                    if (initial != null && canManageProducts) {
                        OutlinedButton(
                            onClick = {
                                showProductDialog = false
                                productToDelete = initial
                            },
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, ErrorCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dialog_delete_product_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = ErrorCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isArabic) "حذف هذا المنتج نهائياً" else "Delete This Product",
                                color = ErrorCrimson,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val price = priceText.toLongOrNull() ?: 75000L
                    val disc = (discountText.toLongOrNull() ?: 0L).coerceIn(0L, 95L)
                    val orig = if (disc > 0) ((price * 100L) / (100L - disc)) else price
                    val gallery = (listOf(imageKey) + extraGallery).distinct().take(4)
                    val p = (initial ?: Product(
                        descriptionEn = "Luxury RAFIF curated piece"
                    )).copy(
                        nameAr = nameAr.ifBlank { "منتج رفيف" },
                        nameEn = nameEn.ifBlank { "RAFIF Item" },
                        descriptionAr = descAr.ifBlank { "تصميم فاخر من رفيف" },
                        categoryId = selectedCatId,
                        priceIqd = price,
                        originalPriceIqd = orig,
                        discountPercent = disc,
                        stock = stockText.toLongOrNull() ?: 10L,
                        imageKey = imageKey,
                        galleryKeys = gallery,
                        tag = selectedTag
                    )
                    onSaveProduct(p)
                    showProductDialog = false
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showProductDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }

    if (showCategoryDialog) {
        val initCat = editingCategory
        var nameAr by remember(initCat) { mutableStateOf(initCat?.nameAr ?: "") }
        var nameEn by remember(initCat) { mutableStateOf(initCat?.nameEn ?: "") }
        var parentId by remember(initCat) { mutableStateOf(initCat?.parentId ?: "") }
        var catImageKey by remember(initCat) { mutableStateOf(initCat?.imageKey ?: "fashion") }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text(if (initCat == null) (if (isArabic) "قسم رئيسي / فرعي جديد" else "New Category / Subcategory") else (if (isArabic) "تعديل القسم" else "Edit Category")) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RafifImagePickerSection(
                        isArabic = isArabic,
                        imageKey = catImageKey,
                        titleAr = "صورة القسم",
                        titleEn = "Department Photo",
                        maxDimension = 640,
                        onImageSelected = { catImageKey = it }
                    )
                    OutlinedTextField(nameAr, { nameAr = it }, label = { Text(if (isArabic) "اسم القسم بالعربية" else "Arabic Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(nameEn, { nameEn = it }, label = { Text(if (isArabic) "اسم القسم بالإنجليزية" else "English Name") }, modifier = Modifier.fillMaxWidth())
                    Text(if (isArabic) "القسم الأب (اختياري للقسم الفرعي):" else "Parent Category (optional):", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(selected = parentId.isBlank(), onClick = { parentId = "" }, label = { Text(if (isArabic) "رئيسي" else "Root") })
                        }
                        items(categories.filter { it.parentId.isBlank() && it.id != initCat?.id }.take(8), key = { it.id }) { pCat ->
                            FilterChip(selected = parentId == pCat.id, onClick = { parentId = pCat.id }, label = { Text(if (isArabic) pCat.nameAr else pCat.nameEn) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveCategory(
                        (initCat ?: Category(
                            iconKey = "local_mall",
                            sortOrder = (categories.size + 1).toLong()
                        )).copy(
                            nameAr = nameAr.ifBlank { "قسم جديد" },
                            nameEn = nameEn.ifBlank { "New Department" },
                            parentId = parentId,
                            imageKey = catImageKey
                        )
                    )
                    showCategoryDialog = false
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showCategoryDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }

    assignOrder?.let { targetOrder ->
        AlertDialog(
            onDismissRequest = { assignOrder = null },
            title = { Text(if (isArabic) "تعيين كابتن للطلب ${targetOrder.orderNumber}" else "Assign Captain") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    captains.filter { it.active }.forEach { cap ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SoftBlush,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateOrder(targetOrder, OrderStatus.CAPTAIN_ASSIGNED, cap.captainId, cap.name)
                                    assignOrder = null
                                }
                        ) {
                            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cap.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Text(
                                    if (cap.online) (if (isArabic) "متاح" else "Available") else (if (isArabic) "غير متاح" else "Unavailable"),
                                    color = if (cap.online) SuccessEmerald else MutedMauve
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { assignOrder = null }) { Text(if (isArabic) "إغلاق" else "Close") } }
        )
    }

    productToDelete?.let { prod ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text(if (isArabic) "تأكيد حذف المنتج" else "Delete Product") },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RafifImage(
                        imageKey = prod.imageKey,
                        contentDescription = if (isArabic) prod.nameAr else prod.nameEn,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (isArabic) "هل تريدين حذف «${prod.nameAr}» نهائياً؟" else "Permanently delete \"${prod.nameEn}\"?",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DeepPlum
                        )
                        Text(
                            text = if (isArabic) "سيتم إزالة المنتج من المتجر ولا يمكن التراجع عن ذلك." else "This removes the product from the store.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMauve
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProduct(prod.id)
                        selectedProductIds = selectedProductIds - prod.id
                        productToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_product_button")
                ) { Text(if (isArabic) "حذف نهائي" else "Delete", color = ErrorCrimson, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }

    if (showBulkDeleteProductsDialog && selectedProductIds.isNotEmpty()) {
        val count = selectedProductIds.size
        AlertDialog(
            onDismissRequest = { showBulkDeleteProductsDialog = false },
            title = { Text(if (isArabic) "حذف المنتجات المحددة" else "Delete Selected Products") },
            text = {
                Text(
                    if (isArabic) "هل تريدين حذف $count منتجات محددة نهائياً من المتجر؟"
                    else "Permanently delete $count selected products from the store?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProducts(selectedProductIds.toList())
                        selectedProductIds = emptySet()
                        productSelectMode = false
                        showBulkDeleteProductsDialog = false
                    },
                    modifier = Modifier.testTag("confirm_bulk_delete_products_button")
                ) { Text(if (isArabic) "حذف الكل ($count)" else "Delete ($count)", color = ErrorCrimson, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showBulkDeleteProductsDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }

    categoryToDelete?.let { cat ->
        AlertDialog(
            onDismissRequest = { categoryToDelete = null },
            title = { Text(if (isArabic) "حذف القسم" else "Delete Category") },
            text = {
                Text(
                    if (isArabic) "هل تريدين حذف قسم «${cat.nameAr}»؟ يمكنكِ استعادة الأقسام الافتراضية في أي وقت."
                    else "Delete \"${cat.nameEn}\"? You can restore default categories anytime."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory(cat.id)
                        categoryToDelete = null
                    },
                    modifier = Modifier.testTag("confirm_delete_category_button")
                ) { Text(if (isArabic) "حذف" else "Delete", color = ErrorCrimson) }
            },
            dismissButton = {
                TextButton(onClick = { categoryToDelete = null }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }

    if (showRestoreCategoriesDialog) {
        AlertDialog(
            onDismissRequest = { showRestoreCategoriesDialog = false },
            title = { Text(if (isArabic) "استعادة الأقسام الافتراضية" else "Restore Default Categories") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isArabic) "اختاري طريقة استعادة أقسام رَفِيف الافتراضية:"
                        else "Choose how to restore RAFIF's default departments:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepPlum
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftBlush,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onRestoreDefaultCategories(false)
                                showRestoreCategoriesDialog = false
                            }
                            .testTag("restore_keep_custom_button")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                if (isArabic) "استعادة الافتراضي مع الحفاظ على أقسامي" else "Restore Defaults & Keep Added",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DeepRaspberry
                            )
                            Text(
                                if (isArabic) "يعيد جميع الأقسام الأصلية المحذوفة أو المعدّلة دون حذف الأقسام الجديدة التي أضفتِها"
                                else "Restores original departments while keeping any extra ones you created",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedMauve
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ErrorSoft,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onRestoreDefaultCategories(true)
                                showRestoreCategoriesDialog = false
                            }
                            .testTag("restore_full_reset_button")
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                if (isArabic) "إعادة ضبط كاملة للأقسام الافتراضية" else "Full Reset to Defaults Only",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = ErrorCrimson
                            )
                            Text(
                                if (isArabic) "يحذف أي أقسام إضافية ويعيد قائمة الأقسام الأصلية بالكامل كما كانت"
                                else "Removes extra custom categories and resets strictly to default departments",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedMauve
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showRestoreCategoriesDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}

@Composable
fun PermissionNoticeCard(isArabic: Boolean, requiredRole: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = ErrorSoft, modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isArabic) "للقراءة فقط — يتطلب تعديل هذا القسم صلاحية $requiredRole"
            else "Read-only — Editing requires $requiredRole permission",
            style = MaterialTheme.typography.labelMedium,
            color = ErrorCrimson,
            modifier = Modifier.padding(14.dp)
        )
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: Int,
    reducedMotion: Boolean,
    accent: Color,
    suffix: String = "",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = PureWhite,
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(title, style = MaterialTheme.typography.labelSmall, color = MutedMauve)
            AnimatedCounterText(
                targetValue = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = DeepPlum,
                suffix = suffix,
                reducedMotion = reducedMotion
            )
        }
    }
}
