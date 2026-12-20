package com.rafif.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafif.core.data.AdminMember
import com.rafif.core.data.AdminNotification
import com.rafif.core.data.AdminPermission
import com.rafif.core.data.AdminRole
import com.rafif.core.data.AuditLog
import com.rafif.core.data.Banner
import com.rafif.core.data.Captain
import com.rafif.core.data.Category
import com.rafif.core.data.Complaint
import com.rafif.core.data.Coupon
import com.rafif.core.data.InventoryLog
import com.rafif.core.data.NotificationItem
import com.rafif.core.data.Review
import com.rafif.core.data.SystemSettings
import com.rafif.core.data.UserProfile
import com.rafif.core.viewmodel.NotificationAudience
import com.rafif.core.ui.components.RafifImage
import com.rafif.core.ui.components.RafifImagePickerSection
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.components.RafifSecondaryButton
import com.rafif.core.ui.components.formatIqd
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.ErrorCrimson
import com.rafif.core.ui.theme.ErrorSoft
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import com.rafif.core.ui.theme.SuccessEmerald
import com.rafif.core.ui.theme.SuccessSoft
import com.rafif.core.ui.theme.WarningAmber

@Composable
fun AdminMarketingTab(
    isArabic: Boolean,
    canEdit: Boolean,
    banners: List<Banner>,
    coupons: List<Coupon>,
    categories: List<Category>,
    onSaveBanner: (Banner) -> Unit,
    onSaveCoupon: (Coupon) -> Unit,
    onBroadcastNotification: (titleAr: String, titleEn: String, bodyAr: String, bodyEn: String) -> Unit
) {
    var showBannerDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<Banner?>(null) }
    var showCouponDialog by remember { mutableStateOf(false) }
    var showBroadcastDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!canEdit) {
            item { PermissionNoticeCard(isArabic, if (isArabic) "العروض والتسويق" else "Marketing & Alerts") }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RafifPrimaryButton(
                        text = if (isArabic) "+ بنر إعلاني" else "+ Banner",
                        icon = Icons.Rounded.Add,
                        onClick = { editingBanner = null; showBannerDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                    RafifPrimaryButton(
                        text = if (isArabic) "+ كوبون" else "+ Coupon",
                        icon = Icons.Rounded.Add,
                        onClick = { showCouponDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                RafifSecondaryButton(
                    text = if (isArabic) "إرسال إشعار جماعي للزبونات" else "Broadcast Push Notification",
                    icon = Icons.Rounded.Campaign,
                    onClick = { showBroadcastDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(if (isArabic) "البنرات الإعلانية (${banners.size})" else "Promotional Banners (${banners.size})", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
        }
        items(banners, key = { it.id }) { b ->
            Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RafifImage(
                        imageKey = b.imageKey,
                        contentDescription = if (isArabic) b.titleAr else b.titleEn,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(68.dp, 48.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (isArabic) b.titleAr else b.titleEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                        Text(if (isArabic) b.subtitleAr else b.subtitleEn, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                    }
                    if (canEdit) {
                        IconButton(onClick = { editingBanner = b; showBannerDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit Banner", tint = DeepPlum)
                        }
                    }
                    Switch(
                        checked = b.active,
                        enabled = canEdit,
                        onCheckedChange = { onSaveBanner(b.copy(active = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                    )
                }
            }
        }

        item {
            Text(if (isArabic) "كوبونات الخصم (${coupons.size})" else "Promo Coupons (${coupons.size})", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
        }
        items(coupons, key = { it.id }) { c ->
            Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${c.code} (-${c.discountPercent}%)", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepRaspberry)
                        Text(if (isArabic) c.titleAr else c.titleEn, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                    }
                    Switch(
                        checked = c.active,
                        enabled = canEdit,
                        onCheckedChange = { onSaveCoupon(c.copy(active = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                    )
                }
            }
        }
    }

    if (showBannerDialog) {
        val initBanner = editingBanner
        var titleAr by remember(initBanner) { mutableStateOf(initBanner?.titleAr ?: "") }
        var titleEn by remember(initBanner) { mutableStateOf(initBanner?.titleEn ?: "") }
        var subAr by remember(initBanner) { mutableStateOf(initBanner?.subtitleAr ?: "") }
        var bannerImageKey by remember(initBanner) { mutableStateOf(initBanner?.imageKey ?: "hero") }
        var targetCat by remember(initBanner) { mutableStateOf(initBanner?.targetCategoryId ?: categories.firstOrNull()?.id ?: "") }
        AlertDialog(
            onDismissRequest = { showBannerDialog = false },
            title = { Text(if (initBanner == null) (if (isArabic) "إضافة بنر إعلاني" else "Create Banner") else (if (isArabic) "تعديل البنر الإعلاني" else "Edit Banner")) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RafifImagePickerSection(
                        isArabic = isArabic,
                        imageKey = bannerImageKey,
                        titleAr = "صورة البنر الإعلاني",
                        titleEn = "Banner Photo",
                        maxDimension = 960,
                        onImageSelected = { bannerImageKey = it }
                    )
                    OutlinedTextField(titleAr, { titleAr = it }, label = { Text(if (isArabic) "العنوان بالعربية" else "Title (AR)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(titleEn, { titleEn = it }, label = { Text(if (isArabic) "العنوان بالإنجليزية" else "Title (EN)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(subAr, { subAr = it }, label = { Text(if (isArabic) "النص الفرعي" else "Subtitle") }, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories.take(6), key = { it.id }) { cat ->
                            FilterChip(selected = targetCat == cat.id, onClick = { targetCat = cat.id }, label = { Text(if (isArabic) cat.nameAr else cat.nameEn) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveBanner(
                        (initBanner ?: Banner(
                            subtitleEn = "Shop now with express Iraq delivery",
                            sortOrder = (banners.size + 1).toLong()
                        )).copy(
                            titleAr = titleAr.ifBlank { "عروض رفيف الحصرية" },
                            titleEn = titleEn.ifBlank { "RAFIF Exclusive Deals" },
                            subtitleAr = subAr.ifBlank { "تسوّقي الآن مع توصيل سريع" },
                            imageKey = bannerImageKey,
                            targetCategoryId = targetCat
                        )
                    )
                    showBannerDialog = false
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showBannerDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }

    if (showCouponDialog) {
        var code by remember { mutableStateOf("RAFIF25") }
        var percent by remember { mutableStateOf("25") }
        var titleAr by remember { mutableStateOf("خصم موسمي خاص") }
        AlertDialog(
            onDismissRequest = { showCouponDialog = false },
            title = { Text(if (isArabic) "إنشاء كوبون" else "Create Coupon") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(code, { code = it.uppercase() }, label = { Text(if (isArabic) "الكود" else "Code") })
                    OutlinedTextField(percent, { percent = it }, label = { Text(if (isArabic) "النسبة %" else "Discount %") })
                    OutlinedTextField(titleAr, { titleAr = it }, label = { Text(if (isArabic) "الوصف" else "Title") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveCoupon(
                        Coupon(
                            code = code.ifBlank { "RAFIF10" },
                            titleAr = titleAr,
                            titleEn = "Special Seasonal Offer",
                            discountPercent = (percent.toLongOrNull() ?: 15L).coerceIn(1L, 90L),
                            minOrderIqd = 30000L,
                            active = true
                        )
                    )
                    showCouponDialog = false
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showCouponDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }

    if (showBroadcastDialog) {
        var titleAr by remember { mutableStateOf("وصلت تشكيلة رفيف الجديدة ✨") }
        var bodyAr by remember { mutableStateOf("استمتعي بخصومات تصل إلى 30% لفترة محدودة.") }
        AlertDialog(
            onDismissRequest = { showBroadcastDialog = false },
            title = { Text(if (isArabic) "إرسال إشعار للزبونات" else "Broadcast Notification") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(titleAr, { titleAr = it }, label = { Text(if (isArabic) "عنوان الإشعار" else "Title") })
                    OutlinedTextField(bodyAr, { bodyAr = it }, label = { Text(if (isArabic) "نص الرسالة" else "Message") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onBroadcastNotification(titleAr, titleAr, bodyAr, bodyAr)
                    showBroadcastDialog = false
                }) { Text(if (isArabic) "إرسال" else "Send", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showBroadcastDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }
}

@Composable
fun AdminSupportTab(
    isArabic: Boolean,
    canManage: Boolean,
    users: List<UserProfile>,
    complaints: List<Complaint>,
    reviews: List<Review>,
    onUpdateUserStatus: (String, String) -> Unit,
    onResolveComplaint: (String, String, String) -> Unit,
    onModerateReview: (String, Boolean) -> Unit,
    onDeleteReview: (String) -> Unit
) {
    var subTab by remember { mutableStateOf("USERS") }
    var editingComplaint by remember { mutableStateOf<Complaint?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!canManage) {
            item { PermissionNoticeCard(isArabic, if (isArabic) "الدعم والزبائن" else "Support & Customers") }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = subTab == "USERS", onClick = { subTab = "USERS" }, label = { Text(if (isArabic) "الزبائن (${users.size})" else "Customers (${users.size})") })
                }
                item {
                    FilterChip(selected = subTab == "COMPLAINTS", onClick = { subTab = "COMPLAINTS" }, label = { Text(if (isArabic) "الشكاوى (${complaints.size})" else "Complaints (${complaints.size})") })
                }
                item {
                    FilterChip(selected = subTab == "REVIEWS", onClick = { subTab = "REVIEWS" }, label = { Text(if (isArabic) "التقييمات (${reviews.size})" else "Reviews (${reviews.size})") })
                }
            }
        }

        when (subTab) {
            "USERS" -> items(users, key = { it.id }) { u ->
                val isSuspended = u.accountStatus == "SUSPENDED"
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Text("${u.email} • ${u.loyaltyPoints} pts", style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSuspended) ErrorSoft else SuccessSoft,
                            modifier = Modifier.clickable(enabled = canManage) {
                                onUpdateUserStatus(u.userId.ifBlank { u.id }, if (isSuspended) "ACTIVE" else "SUSPENDED")
                            }
                        ) {
                            Text(
                                if (isSuspended) (if (isArabic) "موقوف" else "Suspended") else (if (isArabic) "نشط" else "Active"),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSuspended) ErrorCrimson else SuccessEmerald,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            "COMPLAINTS" -> items(complaints, key = { it.id }) { cmp ->
                val cmpStatusLabel = when (cmp.status) {
                    "RESOLVED" -> if (isArabic) "تم الحل" else "Resolved"
                    "IN_PROGRESS" -> if (isArabic) "قيد المتابعة" else "In Progress"
                    else -> if (isArabic) "مفتوحة" else "Open"
                }
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(cmp.subject, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Surface(shape = RoundedCornerShape(50), color = if (cmp.status == "RESOLVED") SuccessSoft else SoftBlush) {
                                Text(cmpStatusLabel, style = MaterialTheme.typography.labelSmall, color = if (cmp.status == "RESOLVED") SuccessEmerald else DeepRaspberry, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text("${cmp.userName} • ${cmp.orderNumber}", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                        Text(cmp.details, style = MaterialTheme.typography.bodySmall, color = DeepPlum)
                        if (cmp.resolutionNote.isNotBlank()) {
                            Text("${if (isArabic) "الحل:" else "Resolution:"} ${cmp.resolutionNote}", style = MaterialTheme.typography.labelSmall, color = SuccessEmerald)
                        }
                        if (canManage) {
                            TextButton(onClick = { editingComplaint = cmp }) {
                                Text(if (isArabic) "معالجة الشكوى" else "Resolve Complaint", color = DeepRaspberry)
                            }
                        }
                    }
                }
            }

            "REVIEWS" -> items(reviews, key = { it.id }) { rev ->
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${rev.userName} • ${rev.rating}★", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                        }
                        Switch(
                            checked = rev.approved,
                            enabled = canManage,
                            onCheckedChange = { onModerateReview(rev.id, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                        )
                        if (canManage) {
                            IconButton(onClick = { onDeleteReview(rev.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Review", tint = ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }
    }

    editingComplaint?.let { target ->
        var status by remember(target) { mutableStateOf(target.status) }
        var note by remember(target) { mutableStateOf(target.resolutionNote) }
        AlertDialog(
            onDismissRequest = { editingComplaint = null },
            title = { Text(if (isArabic) "تحديث الشكوى" else "Update Complaint") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("OPEN", "IN_PROGRESS", "RESOLVED")) { st ->
                            val stLabel = when (st) {
                                "RESOLVED" -> if (isArabic) "تم الحل" else "Resolved"
                                "IN_PROGRESS" -> if (isArabic) "قيد المتابعة" else "In Progress"
                                else -> if (isArabic) "مفتوحة" else "Open"
                            }
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(stLabel) })
                        }
                    }
                    OutlinedTextField(note, { note = it }, label = { Text(if (isArabic) "ملاحظة الحل" else "Resolution Note") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onResolveComplaint(target.id, status, note)
                    editingComplaint = null
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { editingComplaint = null }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }
}

private fun adminNotifTypeMeta(type: String, isArabic: Boolean): Pair<ImageVector, String> =
    when (type.uppercase()) {
        "NEW_ORDER" -> Icons.Rounded.ReceiptLong to (if (isArabic) "طلب جديد" else "New Order")
        "CAPTAIN_SIGNUP" -> Icons.Rounded.LocalShipping to (if (isArabic) "كابتن جديد" else "New Captain")
        "DELIVERY_FAILED" -> Icons.Rounded.ReportProblem to (if (isArabic) "تعذّر توصيل" else "Delivery Issue")
        "NEW_COMPLAINT" -> Icons.Rounded.SupportAgent to (if (isArabic) "شكوى زبونة" else "Complaint")
        else -> Icons.Rounded.NotificationsActive to (if (isArabic) "تنبيه إداري" else "Alert")
    }

@Composable
fun AdminNotificationsTab(
    isArabic: Boolean,
    canSendAlerts: Boolean,
    adminNotifications: List<AdminNotification>,
    personalNotifications: List<NotificationItem>,
    users: List<UserProfile>,
    onMarkAdminNotifRead: (String) -> Unit,
    onMarkAllAdminNotifsRead: () -> Unit,
    onMarkPersonalNotifRead: (String) -> Unit,
    onSendTargetedNotification: (
        audience: NotificationAudience,
        selectedUserIds: List<String>,
        category: String,
        titleAr: String,
        titleEn: String,
        bodyAr: String,
        bodyEn: String
    ) -> Unit
) {
    var inboxTab by remember { mutableStateOf("OPERATIONS") }
    var showComposerDialog by remember { mutableStateOf(false) }

    val unreadOps = adminNotifications.count { !it.read }
    val unreadPersonal = personalNotifications.count { !it.read }
    val hasAnyUnread = unreadOps > 0 || unreadPersonal > 0

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = PureWhite,
                border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                if (isArabic) "مركز إشعارات رَفِيف المتكامل" else "RAFIF Integrated Notification Center",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepPlum
                            )
                            Text(
                                if (isArabic) "تنبيهات الطلبات والكباتن والشكاوى مع إرسال إشعارات مستهدفة"
                                else "Live operational alerts and targeted push messaging",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMauve
                            )
                        }
                        if (hasAnyUnread) {
                            TextButton(
                                onClick = onMarkAllAdminNotifsRead,
                                modifier = Modifier.testTag("admin_mark_all_read_button")
                            ) {
                                Icon(Icons.Rounded.DoneAll, contentDescription = null, tint = DeepRaspberry, modifier = Modifier.size(18.dp))
                                Text(if (isArabic) " قراءة الكل" else " Read All", color = DeepRaspberry)
                            }
                        }
                    }
                    if (canSendAlerts) {
                        RafifPrimaryButton(
                            text = if (isArabic) "إرسال إشعار مستهدف للزبائن أو الفريق" else "Send Targeted Notification",
                            icon = Icons.Rounded.Campaign,
                            onClick = { showComposerDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_targeted_notif_button")
                        )
                    } else {
                        PermissionNoticeCard(isArabic, if (isArabic) "العروض والإشعارات" else "Marketing & Alerts")
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = inboxTab == "OPERATIONS",
                        onClick = { inboxTab = "OPERATIONS" },
                        label = {
                            Text(
                                if (isArabic) "تنبيهات المتجر (${adminNotifications.size})"
                                else "Operations (${adminNotifications.size})"
                            )
                        }
                    )
                }
                item {
                    FilterChip(
                        selected = inboxTab == "PERSONAL",
                        onClick = { inboxTab = "PERSONAL" },
                        label = {
                            Text(
                                if (isArabic) "إشعاراتي (${personalNotifications.size})"
                                else "My Alerts (${personalNotifications.size})"
                            )
                        }
                    )
                }
            }
        }

        if (inboxTab == "OPERATIONS") {
            if (adminNotifications.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (isArabic) "لا توجد تنبيهات عمليات جديدة حالياً" else "No operational alerts yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMauve,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(adminNotifications, key = { "adm_${it.id}" }) { n ->
                    val (icon, typeLabel) = adminNotifTypeMeta(n.type, isArabic)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (n.read) PureWhite else SoftBlush,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (n.read) SoftBorder else DeepRaspberry.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!n.read) onMarkAdminNotifRead(n.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (n.read) SoftBlush else DeepRaspberry),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = if (n.read) DeepRaspberry else PureWhite, modifier = Modifier.size(20.dp))
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (isArabic) n.titleAr else n.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepPlum,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(shape = RoundedCornerShape(50), color = PureWhite) {
                                        Text(
                                            typeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepRaspberry,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(if (isArabic) n.bodyAr else n.bodyEn, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                            }
                        }
                    }
                }
            }
        } else {
            if (personalNotifications.isEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (isArabic) "لا توجد إشعارات شخصية حالياً" else "No personal notifications",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMauve,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(personalNotifications, key = { "pers_${it.id}" }) { n ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (n.read) PureWhite else SoftBlush,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!n.read) onMarkPersonalNotifRead(n.id) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (isArabic) n.titleAr else n.titleEn, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Text(if (isArabic) n.bodyAr else n.bodyEn, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                        }
                    }
                }
            }
        }
    }

    if (showComposerDialog) {
        var audience by remember { mutableStateOf(NotificationAudience.ALL) }
        var selectedIds by remember { mutableStateOf(setOf<String>()) }
        var category by remember { mutableStateOf("PROMO") }
        var titleAr by remember { mutableStateOf("وصلت تشكيلة رفيف الجديدة ✨") }
        var titleEn by remember { mutableStateOf("New RAFIF Collection Arrived ✨") }
        var bodyAr by remember { mutableStateOf("تسوّقي الآن واستمتعي بعروضنا الحصرية والتوصيل السريع.") }
        var bodyEn by remember { mutableStateOf("Shop our latest curated pieces with express delivery.") }
        var recipientSearch by remember { mutableStateOf("") }

        val filteredRecipients = remember(users, recipientSearch) {
            val q = recipientSearch.trim().lowercase()
            if (q.isEmpty()) users.take(25)
            else users.filter {
                it.displayName.lowercase().contains(q) || it.email.lowercase().contains(q)
            }.take(25)
        }

        AlertDialog(
            onDismissRequest = { showComposerDialog = false },
            title = { Text(if (isArabic) "إرسال إشعار مستهدف" else "Send Targeted Notification") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(if (isArabic) "الفئة المستهدفة:" else "Target Audience:", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(NotificationAudience.entries) { aud ->
                            FilterChip(
                                selected = audience == aud,
                                onClick = { audience = aud },
                                label = { Text(if (isArabic) aud.labelAr else aud.labelEn) }
                            )
                        }
                    }

                    if (audience == NotificationAudience.SELECTED) {
                        OutlinedTextField(
                            value = recipientSearch,
                            onValueChange = { recipientSearch = it },
                            label = { Text(if (isArabic) "بحث بالاسم أو البريد" else "Search name or email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        filteredRecipients.forEach { u ->
                            val uid = u.userId.ifBlank { u.id }
                            val checked = selectedIds.contains(uid)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedIds = if (checked) selectedIds - uid else selectedIds + uid
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { isChecked ->
                                        selectedIds = if (isChecked) selectedIds + uid else selectedIds - uid
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = DeepRaspberry)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.displayName.ifBlank { u.email }, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                    Text(u.email, style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                                }
                            }
                        }
                    }

                    Text(if (isArabic) "نوع الإشعار:" else "Category:", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val cats = listOf(
                            "PROMO" to (if (isArabic) "عرض خاص" else "Offer"),
                            "ALERT" to (if (isArabic) "تنبيه هام" else "Alert"),
                            "ORDER" to (if (isArabic) "تحديث طلب" else "Order"),
                            "STAFF" to (if (isArabic) "تعميم إداري" else "Team"),
                            "SYSTEM" to (if (isArabic) "عام" else "General")
                        )
                        items(cats) { (code, label) ->
                            FilterChip(
                                selected = category == code,
                                onClick = { category = code },
                                label = { Text(label) }
                            )
                        }
                    }

                    OutlinedTextField(titleAr, { titleAr = it }, label = { Text(if (isArabic) "العنوان بالعربية" else "Title (AR)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(titleEn, { titleEn = it }, label = { Text(if (isArabic) "العنوان بالإنجليزية" else "Title (EN)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bodyAr, { bodyAr = it }, label = { Text(if (isArabic) "الرسالة بالعربية" else "Message (AR)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bodyEn, { bodyEn = it }, label = { Text(if (isArabic) "الرسالة بالإنجليزية" else "Message (EN)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSendTargetedNotification(
                            audience,
                            selectedIds.toList(),
                            category,
                            titleAr,
                            titleEn,
                            bodyAr,
                            bodyEn
                        )
                        showComposerDialog = false
                    }
                ) { Text(if (isArabic) "إرسال الآن" else "Send Now", color = DeepRaspberry) }
            },
            dismissButton = {
                TextButton(onClick = { showComposerDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}

private fun entryAppDisplayLabel(entryApp: String, isArabic: Boolean): String =
    when (entryApp.uppercase()) {
        "ADMIN" -> if (isArabic) "سجّل في تطبيق الإدارة" else "Signed in via Admin App"
        "CAPTAIN" -> if (isArabic) "سجّل في تطبيق الكابتن" else "Signed in via Captain App"
        "UNIFIED" -> if (isArabic) "المنصة الشاملة" else "Unified App"
        else -> if (isArabic) "تطبيق الزبونة" else "Customer App"
    }

@Composable
fun AdminHiringAndFleetTab(
    isArabic: Boolean,
    canManageHiring: Boolean,
    canManageFleet: Boolean,
    users: List<UserProfile>,
    captains: List<Captain>,
    admins: List<AdminMember>,
    onSaveCaptain: (Captain) -> Unit,
    onHireUserAsAdmin: (
        user: UserProfile,
        jobTitle: String,
        presetRole: AdminRole,
        permissions: Set<AdminPermission>,
        active: Boolean
    ) -> Unit,
    onHireUserAsCaptain: (
        user: UserProfile,
        phone: String,
        vehicle: String,
        zone: String,
        active: Boolean
    ) -> Unit,
    onRevokeAdminMember: (String) -> Unit
) {
    var subTab by remember { mutableStateOf("DIRECTORY") }
    var searchQuery by remember { mutableStateOf("") }
    var directoryFilter by remember { mutableStateOf("ALL") }
    var selectedAccountForHiring by remember { mutableStateOf<UserProfile?>(null) }
    var showCaptainDialog by remember { mutableStateOf(false) }

    val adminMap = remember(admins) { admins.associateBy { it.id } }
    val captainMap = remember(captains) { captains.associateBy { it.captainId.ifBlank { it.id } } }

    val filteredUsers = remember(users, searchQuery, directoryFilter, adminMap, captainMap) {
        val q = searchQuery.trim().lowercase()
        users.filter { u ->
            val uid = u.userId.ifBlank { u.id }
            val matchesQuery = q.isEmpty() ||
                u.displayName.lowercase().contains(q) ||
                u.email.lowercase().contains(q) ||
                u.phone.lowercase().contains(q)
            val isAdm = adminMap[uid]?.active == true
            val isCap = captainMap[uid]?.active == true
            val matchesFilter = when (directoryFilter) {
                "ADMIN_APP" -> u.lastEntryApp.equals("ADMIN", ignoreCase = true)
                "CAPTAIN_APP" -> u.lastEntryApp.equals("CAPTAIN", ignoreCase = true)
                "STAFF" -> isAdm
                "CAPTAINS" -> isCap
                "UNASSIGNED" -> !isAdm && !isCap
                else -> true
            }
            matchesQuery && matchesFilter
        }.sortedByDescending {
            val uid = it.userId.ifBlank { it.id }
            when {
                it.lastEntryApp.equals("ADMIN", ignoreCase = true) && adminMap[uid]?.active != true -> 3
                it.lastEntryApp.equals("CAPTAIN", ignoreCase = true) && captainMap[uid]?.active != true -> 2
                adminMap[uid]?.active == true -> 1
                else -> 0
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = subTab == "DIRECTORY",
                        onClick = { subTab = "DIRECTORY" },
                        label = { Text(if (isArabic) "سجل الحسابات للتوظيف (${users.size})" else "Hiring Directory (${users.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = subTab == "STAFF",
                        onClick = { subTab = "STAFF" },
                        label = { Text(if (isArabic) "فريق الإدارة (${admins.size})" else "Management Team (${admins.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = subTab == "CAPTAINS",
                        onClick = { subTab = "CAPTAINS" },
                        label = { Text(if (isArabic) "أسطول الكباتن (${captains.size})" else "Delivery Captains (${captains.size})") }
                    )
                }
            }
        }

        when (subTab) {
            "DIRECTORY" -> {
                if (!canManageHiring && !canManageFleet) {
                    item { PermissionNoticeCard(isArabic, if (isArabic) "التوظيف والصلاحيات" else "Hiring & Team Access") }
                }
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = DeepRaspberry) },
                        label = { Text(if (isArabic) "ابحثي بالاسم أو البريد أو الهاتف للتوظيف" else "Search accounts by name, email, or phone") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hiring_search_input")
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val filters = listOf(
                            "ALL" to (if (isArabic) "جميع الحسابات" else "All Accounts"),
                            "ADMIN_APP" to (if (isArabic) "مسجّلون بالإدارة" else "Admin App Sign-ins"),
                            "CAPTAIN_APP" to (if (isArabic) "مسجّلون بالكابتن" else "Captain App Sign-ins"),
                            "UNASSIGNED" to (if (isArabic) "بانتظار التوظيف" else "Unassigned"),
                            "STAFF" to (if (isArabic) "الموظفون" else "Staff"),
                            "CAPTAINS" to (if (isArabic) "الكباتن" else "Captains")
                        )
                        items(filters) { (key, label) ->
                            FilterChip(
                                selected = directoryFilter == key,
                                onClick = { directoryFilter = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                if (filteredUsers.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                if (isArabic) "لا توجد حسابات مطابقة لنتيجة البحث" else "No matching registered accounts",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedMauve,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredUsers, key = { "dir_${it.userId.ifBlank { it.id }}" }) { account ->
                        val uid = account.userId.ifBlank { account.id }
                        val existingAdmin = adminMap[uid]
                        val existingCaptain = captainMap[uid]
                        val resolvedPerms = AdminRole.resolvePermissions(existingAdmin)
                        val displayName = account.displayName.ifBlank { account.email.substringBefore("@").ifBlank { "عضو" } }
                        val canInteract = canManageHiring || canManageFleet

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = PureWhite,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (account.lastEntryApp.equals("ADMIN", true) && existingAdmin?.active != true) DeepRaspberry.copy(alpha = 0.5f) else SoftBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = canInteract) { selectedAccountForHiring = account }
                                .testTag("hiring_user_card_$uid")
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(if (existingAdmin?.active == true) DeepPlum else SoftBlush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            displayName.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (existingAdmin?.active == true) PureWhite else DeepRaspberry
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(displayName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                        Text(account.email, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                                        if (account.phone.isNotBlank()) {
                                            Text(account.phone, style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                                        }
                                    }
                                    if (canInteract) {
                                        Surface(shape = RoundedCornerShape(10.dp), color = DeepRaspberry) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.PersonAdd, contentDescription = null, tint = PureWhite, modifier = Modifier.size(15.dp))
                                                Text(
                                                    if (existingAdmin?.active == true || existingCaptain?.active == true) {
                                                        if (isArabic) "الصلاحيات" else "Manage"
                                                    } else {
                                                        if (isArabic) "توظيف" else "Hire"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = PureWhite
                                                )
                                            }
                                        }
                                    }
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    item {
                                        Surface(shape = RoundedCornerShape(50), color = SoftBlush) {
                                            Text(
                                                entryAppDisplayLabel(account.lastEntryApp, isArabic),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DeepPlum,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    if (existingAdmin != null && existingAdmin.active) {
                                        val r = AdminRole.fromRaw(existingAdmin.role)
                                        val roleLabel = existingAdmin.jobTitle.ifBlank { if (isArabic) r.labelAr else r.labelEn }
                                        item {
                                            Surface(shape = RoundedCornerShape(50), color = SuccessSoft) {
                                                Text(
                                                    "$roleLabel (${resolvedPerms.size})",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = SuccessEmerald,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (existingCaptain != null && existingCaptain.active) {
                                        item {
                                            Surface(shape = RoundedCornerShape(50), color = SuccessSoft) {
                                                Text(
                                                    if (isArabic) "كابتن توصيل مفعّل" else "Active Captain",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = SuccessEmerald,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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

            "STAFF" -> {
                if (!canManageHiring) {
                    item { PermissionNoticeCard(isArabic, if (isArabic) "التوظيف والصلاحيات" else "Hiring & Team Access") }
                }
                items(admins, key = { "adm_staff_${it.id}" }) { adm ->
                    val roleInfo = AdminRole.fromRaw(adm.role)
                    val perms = AdminRole.resolvePermissions(adm)
                    val linkedUser = users.firstOrNull { (it.userId.ifBlank { it.id }) == adm.id }
                        ?: UserProfile(id = adm.id, userId = adm.id, displayName = adm.name, email = adm.email)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canManageHiring) { selectedAccountForHiring = linkedUser }
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${adm.name} • ${adm.jobTitle.ifBlank { if (isArabic) roleInfo.labelAr else roleInfo.labelEn }}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepPlum
                                    )
                                    Text(adm.email, style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (adm.active) SuccessSoft else ErrorSoft
                                ) {
                                    Text(
                                        if (adm.active) (if (isArabic) "مفعّل" else "Active") else (if (isArabic) "موقوف" else "Paused"),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (adm.active) SuccessEmerald else ErrorCrimson,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(perms.toList()) { perm ->
                                    Surface(shape = RoundedCornerShape(50), color = SoftBlush) {
                                        Text(
                                            if (isArabic) perm.labelAr else perm.labelEn,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DeepRaspberry,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "CAPTAINS" -> {
                if (canManageFleet) {
                    item {
                        RafifPrimaryButton(
                            text = if (isArabic) "+ إضافة أو تفعيل كابتن" else "+ Add / Register Captain",
                            icon = Icons.Rounded.Add,
                            onClick = { showCaptainDialog = true },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    item { PermissionNoticeCard(isArabic, if (isArabic) "إدارة الكباتن" else "Delivery Fleet") }
                }
                items(captains, key = { "cap_${it.id}" }) { cap ->
                    Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.size(46.dp).clip(CircleShape).background(if (cap.online) SuccessSoft else SoftBlush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = if (cap.online) SuccessEmerald else MutedMauve)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cap.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Text("${cap.zone} • ${cap.vehicle}", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                                Text(
                                    "${cap.completedDeliveries} ${if (isArabic) "توصيلة" else "trips"} • ${formatIqd(cap.earningsIqd, isArabic)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepRaspberry
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                                    Text("${cap.rating}", style = MaterialTheme.typography.labelLarge, color = DeepPlum)
                                }
                                Switch(
                                    checked = cap.active,
                                    enabled = canManageFleet,
                                    onCheckedChange = { onSaveCaptain(cap.copy(active = it)) },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = SuccessEmerald)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    selectedAccountForHiring?.let { account ->
        val uid = account.userId.ifBlank { account.id }
        val existingAdmin = adminMap[uid]
        val existingCaptain = captainMap[uid]
        var track by remember(uid) {
            mutableStateOf(
                if (!canManageHiring && canManageFleet) "CAPTAIN"
                else if (account.lastEntryApp.equals("CAPTAIN", true) && existingAdmin == null && canManageFleet) "CAPTAIN"
                else "STAFF"
            )
        }
        var jobTitle by remember(uid) { mutableStateOf(existingAdmin?.jobTitle ?: "") }
        var presetRole by remember(uid) { mutableStateOf(AdminRole.fromRaw(existingAdmin?.role ?: AdminRole.ORDER_MANAGER.name)) }
        var selectedPerms by remember(uid) {
            mutableStateOf(
                if (existingAdmin != null) AdminRole.resolvePermissions(existingAdmin)
                else AdminRole.ORDER_MANAGER.defaultPermissions
            )
        }
        var staffActive by remember(uid) { mutableStateOf(existingAdmin?.active ?: true) }

        var capPhone by remember(uid) { mutableStateOf(existingCaptain?.phone ?: account.phone.ifBlank { "07701234567" }) }
        var capVehicle by remember(uid) { mutableStateOf(existingCaptain?.vehicle ?: "RAFIF Express") }
        var capZone by remember(uid) { mutableStateOf(existingCaptain?.zone ?: "بغداد - الكرخ") }
        var capActive by remember(uid) { mutableStateOf(existingCaptain?.active ?: true) }

        AlertDialog(
            onDismissRequest = { selectedAccountForHiring = null },
            title = {
                Text(
                    if (isArabic) "توظيف وصلاحيات العضو" else "Hire & Set Permissions",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(shape = RoundedCornerShape(14.dp), color = SoftBlush, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                account.displayName.ifBlank { account.email },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DeepPlum
                            )
                            Text(account.email, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                            Text(entryAppDisplayLabel(account.lastEntryApp, isArabic), style = MaterialTheme.typography.labelSmall, color = DeepRaspberry)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (canManageHiring) {
                            FilterChip(
                                selected = track == "STAFF",
                                onClick = { track = "STAFF" },
                                label = { Text(if (isArabic) "موظف إدارة" else "Management Staff") },
                                leadingIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                        if (canManageFleet) {
                            FilterChip(
                                selected = track == "CAPTAIN",
                                onClick = { track = "CAPTAIN" },
                                label = { Text(if (isArabic) "كابتن توصيل" else "Delivery Captain") },
                                leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            )
                        }
                    }

                    if (track == "STAFF") {
                        OutlinedTextField(
                            value = jobTitle,
                            onValueChange = { jobTitle = it },
                            label = { Text(if (isArabic) "المسمى الوظيفي (مثال: مشرف الطلبات)" else "Job Title (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(if (isArabic) "قالب دور سريع:" else "Quick Role Preset:", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(AdminRole.entries) { role ->
                                FilterChip(
                                    selected = presetRole == role,
                                    onClick = {
                                        presetRole = role
                                        if (role != AdminRole.CUSTOM) {
                                            selectedPerms = role.defaultPermissions
                                        }
                                    },
                                    label = { Text(if (isArabic) role.labelAr else role.labelEn) }
                                )
                            }
                        }

                        Text(
                            if (isArabic) "تحديد الصلاحيات بدقة (${selectedPerms.size}/${AdminPermission.entries.size}):"
                            else "Exact Permissions (${selectedPerms.size}/${AdminPermission.entries.size}):",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = DeepPlum
                        )
                        AdminPermission.entries.forEach { perm ->
                            val isGranted = selectedPerms.contains(perm)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isGranted) SoftBlush else PureWhite,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isGranted) DeepRaspberry.copy(alpha = 0.4f) else SoftBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedPerms = if (isGranted) selectedPerms - perm else selectedPerms + perm
                                        presetRole = AdminRole.CUSTOM
                                    }
                                    .testTag("perm_checkbox_${perm.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Checkbox(
                                        checked = isGranted,
                                        onCheckedChange = { checked ->
                                            selectedPerms = if (checked) selectedPerms + perm else selectedPerms - perm
                                            presetRole = AdminRole.CUSTOM
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = DeepRaspberry)
                                    )
                                    Text(
                                        if (isArabic) perm.labelAr else perm.labelEn,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (isGranted) FontWeight.Bold else FontWeight.Normal),
                                        color = DeepPlum
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isArabic) "تفعيل الدخول لتطبيق الإدارة" else "Active Admin Access", style = MaterialTheme.typography.bodySmall, color = DeepPlum)
                            Switch(
                                checked = staffActive,
                                onCheckedChange = { staffActive = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = SuccessEmerald)
                            )
                        }

                        if (existingAdmin != null) {
                            TextButton(
                                onClick = {
                                    onRevokeAdminMember(uid)
                                    selectedAccountForHiring = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("revoke_staff_button")
                            ) {
                                Text(if (isArabic) "سحب الصلاحيات الإدارية بالكامل" else "Revoke Admin Access", color = ErrorCrimson)
                            }
                        }
                    } else {
                        OutlinedTextField(capPhone, { capPhone = it }, label = { Text(if (isArabic) "رقم الهاتف" else "Phone") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(capVehicle, { capVehicle = it }, label = { Text(if (isArabic) "المركبة" else "Vehicle") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(capZone, { capZone = it }, label = { Text(if (isArabic) "منطقة التغطية" else "Delivery Zone") }, modifier = Modifier.fillMaxWidth())
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isArabic) "تفعيل حساب الكابتن" else "Captain Active", style = MaterialTheme.typography.bodySmall, color = DeepPlum)
                            Switch(
                                checked = capActive,
                                onCheckedChange = { capActive = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = SuccessEmerald)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = track == "CAPTAIN" || selectedPerms.isNotEmpty(),
                    onClick = {
                        if (track == "STAFF") {
                            onHireUserAsAdmin(account, jobTitle, presetRole, selectedPerms, staffActive)
                        } else {
                            onHireUserAsCaptain(account, capPhone, capVehicle, capZone, capActive)
                        }
                        selectedAccountForHiring = null
                    },
                    modifier = Modifier.testTag("confirm_hire_staff_button")
                ) {
                    Text(
                        if (track == "STAFF") (if (isArabic) "حفظ التوظيف والصلاحيات" else "Save Permissions")
                        else (if (isArabic) "توظيف كابتن" else "Hire Captain"),
                        color = if (track == "CAPTAIN" || selectedPerms.isNotEmpty()) DeepRaspberry else MutedMauve
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedAccountForHiring = null }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }

    if (showCaptainDialog) {
        var uid by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("07701234567") }
        var vehicle by remember { mutableStateOf("RAFIF Express") }
        var zone by remember { mutableStateOf("بغداد - الكرخ") }
        AlertDialog(
            onDismissRequest = { showCaptainDialog = false },
            title = { Text(if (isArabic) "إضافة كابتن" else "Add Captain") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(uid, { uid = it }, label = { Text(if (isArabic) "معرّف العضو (اختياري)" else "Account Reference (optional)") })
                    OutlinedTextField(name, { name = it }, label = { Text(if (isArabic) "اسم الكابتن" else "Captain Name") })
                    OutlinedTextField(phone, { phone = it }, label = { Text(if (isArabic) "رقم الهاتف" else "Phone") })
                    OutlinedTextField(vehicle, { vehicle = it }, label = { Text(if (isArabic) "المركبة" else "Vehicle") })
                    OutlinedTextField(zone, { zone = it }, label = { Text(if (isArabic) "منطقة التغطية" else "Zone") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveCaptain(
                        Captain(
                            captainId = uid.trim(),
                            name = name.ifBlank { "كابتن رفيف" },
                            phone = phone.ifBlank { "07700000000" },
                            vehicle = vehicle.ifBlank { "RAFIF Express" },
                            zone = zone.ifBlank { "بغداد" },
                            online = true,
                            active = true
                        )
                    )
                    showCaptainDialog = false
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showCaptainDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
        )
    }
}

@Composable
fun AdminSettingsLogsTab(
    isArabic: Boolean,
    canManageSystem: Boolean,
    settings: SystemSettings,
    inventoryLogs: List<InventoryLog>,
    auditLogs: List<AuditLog>,
    onSaveSettings: (SystemSettings) -> Unit
) {
    var subTab by remember { mutableStateOf("SETTINGS") }
    var storeAr by remember(settings) { mutableStateOf(settings.storeNameAr) }
    var phone by remember(settings) { mutableStateOf(settings.supportPhone) }
    var minOrder by remember(settings) { mutableStateOf(settings.minOrderIqd.toString()) }
    var defFee by remember(settings) { mutableStateOf(settings.defaultDeliveryFeeIqd.toString()) }
    var freeThresh by remember(settings) { mutableStateOf(settings.freeDeliveryThresholdIqd.toString()) }
    var expressFee by remember(settings) { mutableStateOf(settings.expressFeeIqd.toString()) }
    var zonesText by remember(settings) { mutableStateOf(settings.deliveryZones.joinToString("\n")) }
    var cancelAr by remember(settings) { mutableStateOf(settings.cancellationPolicyAr) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = subTab == "SETTINGS", onClick = { subTab = "SETTINGS" }, label = { Text(if (isArabic) "إعدادات المتجر" else "Platform Settings") })
                }
                item {
                    FilterChip(selected = subTab == "INVENTORY", onClick = { subTab = "INVENTORY" }, label = { Text(if (isArabic) "حركة المخزون (${inventoryLogs.size})" else "Stock History (${inventoryLogs.size})") })
                }
                item {
                    FilterChip(selected = subTab == "AUDIT", onClick = { subTab = "AUDIT" }, label = { Text(if (isArabic) "سجل النشاط (${auditLogs.size})" else "Activity History (${auditLogs.size})") })
                }
            }
        }

        when (subTab) {
            "SETTINGS" -> item {
                Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!canManageSystem) PermissionNoticeCard(isArabic, if (isArabic) "إعدادات المتجر" else "Store Settings")
                        OutlinedTextField(storeAr, { storeAr = it }, label = { Text(if (isArabic) "اسم المتجر" else "Store Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(phone, { phone = it }, label = { Text(if (isArabic) "هاتف الدعم" else "Support Phone") }, modifier = Modifier.fillMaxWidth())
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(minOrder, { minOrder = it }, label = { Text(if (isArabic) "الحد الأدنى" else "Min Order") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(defFee, { defFee = it }, label = { Text(if (isArabic) "رسوم التوصيل" else "Base Fee") }, modifier = Modifier.weight(1f))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(freeThresh, { freeThresh = it }, label = { Text(if (isArabic) "توصيل مجاني من" else "Free Above") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(expressFee, { expressFee = it }, label = { Text(if (isArabic) "السريع VIP" else "Express Fee") }, modifier = Modifier.weight(1f))
                        }
                        OutlinedTextField(
                            value = zonesText,
                            onValueChange = { zonesText = it },
                            label = { Text(if (isArabic) "نطاقات التوصيل (الاسم:السعر)" else "Delivery Zones (Name:Fee)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(cancelAr, { cancelAr = it }, label = { Text(if (isArabic) "سياسة الإلغاء" else "Cancellation Policy") }, modifier = Modifier.fillMaxWidth())
                        if (canManageSystem) {
                            RafifPrimaryButton(
                                text = if (isArabic) "حفظ الإعدادات" else "Save System Settings",
                                onClick = {
                                    onSaveSettings(
                                        settings.copy(
                                            storeNameAr = storeAr.ifBlank { "رَفِيف" },
                                            supportPhone = phone.ifBlank { "07701234567" },
                                            minOrderIqd = minOrder.toLongOrNull() ?: 15000L,
                                            defaultDeliveryFeeIqd = defFee.toLongOrNull() ?: 5000L,
                                            freeDeliveryThresholdIqd = freeThresh.toLongOrNull() ?: 100000L,
                                            expressFeeIqd = expressFee.toLongOrNull() ?: 8000L,
                                            deliveryZones = zonesText.lines().map { it.trim() }.filter { it.isNotBlank() },
                                            cancellationPolicyAr = cancelAr
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            "INVENTORY" -> items(inventoryLogs, key = { it.id }) { log ->
                Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.productName, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Text("${log.reason} • ${log.actorName}", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                        }
                        Text(
                            "${if (log.change >= 0) "+" else ""}${log.change} (${log.previousStock}→${log.newStock})",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (log.change >= 0) SuccessEmerald else ErrorCrimson
                        )
                    }
                }
            }

            "AUDIT" -> items(auditLogs, key = { it.id }) { aud ->
                val roleInfo = AdminRole.fromRaw(aud.actorRole)
                Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${aud.action} • ${if (isArabic) roleInfo.labelAr else roleInfo.labelEn}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepRaspberry)
                        Text(aud.actorEmail, style = MaterialTheme.typography.labelSmall, color = DeepPlum)
                        if (aud.details.isNotBlank()) Text(aud.details, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                    }
                }
            }
        }
    }
}
