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
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafif.core.data.AdminMember
import com.rafif.core.data.AdminRole
import com.rafif.core.data.AuditLog
import com.rafif.core.data.Banner
import com.rafif.core.data.Captain
import com.rafif.core.data.Category
import com.rafif.core.data.Complaint
import com.rafif.core.data.Coupon
import com.rafif.core.data.InventoryLog
import com.rafif.core.data.Review
import com.rafif.core.data.SystemSettings
import com.rafif.core.data.UserProfile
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
            item { PermissionNoticeCard(isArabic, "Marketing / Admin") }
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
            item { PermissionNoticeCard(isArabic, "Support Manager / Admin") }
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

@Composable
fun AdminFleetRbacTab(
    isArabic: Boolean,
    canManageRbac: Boolean,
    canManageFleet: Boolean,
    captains: List<Captain>,
    admins: List<AdminMember>,
    onSaveCaptain: (Captain) -> Unit,
    onSaveAdminMember: (String, AdminMember) -> Unit
) {
    var showCaptainDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (canManageFleet) {
            item {
                RafifPrimaryButton(
                    text = if (isArabic) "+ إضافة أو تفعيل كابتن" else "+ Add / Register Captain",
                    icon = Icons.Rounded.Add,
                    onClick = { showCaptainDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            Text(if (isArabic) "أسطول التوصيل (${captains.size})" else "Delivery Captains (${captains.size})", style = MaterialTheme.typography.titleLarge, color = DeepPlum)
        }
        items(captains, key = { it.id }) { cap ->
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

        if (canManageRbac) {
            item {
                Text(if (isArabic) "فريق الإدارة والصلاحيات" else "Management Team & Access", style = MaterialTheme.typography.titleLarge, color = DeepPlum)
            }
            item {
                RafifSecondaryButton(
                    text = if (isArabic) "+ تعيين صلاحية عضو جديد" else "+ Assign Team Role",
                    icon = Icons.Rounded.Add,
                    onClick = { showAdminDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(admins, key = { it.id }) { adm ->
                val roleInfo = AdminRole.fromRaw(adm.role)
                Surface(shape = RoundedCornerShape(16.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${adm.name} • ${if (isArabic) roleInfo.labelAr else roleInfo.labelEn}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Text("${adm.email} • #${adm.id.take(8)}", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                        }
                        Switch(
                            checked = adm.active,
                            onCheckedChange = { onSaveAdminMember(adm.id, adm.copy(active = it)) },
                            colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                        )
                    }
                }
            }
        }
    }

    if (showCaptainDialog) {
        var uid by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("07701234567") }
        var vehicle by remember { mutableStateOf("Kia Picanto Pink") }
        var zone by remember { mutableStateOf("بغداد - الكرخ") }
        AlertDialog(
            onDismissRequest = { showCaptainDialog = false },
            title = { Text(if (isArabic) "إضافة كابتن" else "Add Captain") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(uid, { uid = it }, label = { Text(if (isArabic) "معرّف العضو (اختياري)" else "Member Reference (optional)") })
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

    if (showAdminDialog) {
        var uid by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var role by remember { mutableStateOf(AdminRole.ORDER_MANAGER) }
        AlertDialog(
            onDismissRequest = { showAdminDialog = false },
            title = { Text(if (isArabic) "تعيين مشرف جديد" else "Assign Admin Member") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(uid, { uid = it }, label = { Text(if (isArabic) "معرّف العضو" else "Member Reference") })
                    OutlinedTextField(email, { email = it }, label = { Text(if (isArabic) "البريد الإلكتروني" else "Email") })
                    OutlinedTextField(name, { name = it }, label = { Text(if (isArabic) "الاسم" else "Name") })
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AdminRole.entries) { r ->
                            FilterChip(selected = role == r, onClick = { role = r }, label = { Text(if (isArabic) r.labelAr else r.labelEn) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (uid.isNotBlank() && email.isNotBlank()) {
                        onSaveAdminMember(
                            uid.trim(),
                            AdminMember(
                                email = email.trim(),
                                name = name.ifBlank { email.substringBefore("@") },
                                role = role.name,
                                active = true
                            )
                        )
                        showAdminDialog = false
                    }
                }) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = { TextButton(onClick = { showAdminDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") } }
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
                        if (!canManageSystem) PermissionNoticeCard(isArabic, "General Manager / Admin")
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
