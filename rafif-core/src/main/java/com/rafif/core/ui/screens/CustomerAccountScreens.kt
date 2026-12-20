package com.rafif.core.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafif.core.R
import com.rafif.core.data.Address
import com.rafif.core.data.AppRole
import com.rafif.core.data.Coupon
import com.rafif.core.data.NotificationItem
import com.rafif.core.data.Order
import com.rafif.core.data.OrderStatus
import com.rafif.core.data.SupportMessage
import com.rafif.core.data.SystemSettings
import com.rafif.core.data.UserProfile
import com.rafif.core.ui.components.AnimatedCounterText
import com.rafif.core.ui.components.RafifBrandIdentityShowcase
import com.rafif.core.ui.components.RafifEmblemBadge
import com.rafif.core.ui.components.RafifEmptyState
import com.rafif.core.ui.components.RafifLuxuryNotificationCard
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.components.RafifRoleSwitcher
import com.rafif.core.ui.components.RafifSecondaryButton
import com.rafif.core.ui.components.formatIqd
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.ErrorCrimson
import com.rafif.core.ui.theme.ErrorSoft
import com.rafif.core.ui.theme.RoseGold
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import com.rafif.core.ui.theme.SuccessEmerald
import com.rafif.core.ui.theme.SuccessSoft

@Composable
fun CustomerProfileScreen(
    isArabic: Boolean,
    reducedMotion: Boolean,
    showRoleSwitcher: Boolean,
    currentRole: AppRole,
    profile: UserProfile?,
    fallbackName: String,
    fallbackEmail: String,
    orderCount: Int,
    onSelectRole: (AppRole) -> Unit,
    onOpenOrders: () -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenBrandKit: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = DeepPlum,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(DeepPlum, DeepRaspberry)))
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            RafifEmblemBadge(size = 62.dp, shape = CircleShape)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    profile?.displayName?.ifBlank { fallbackName } ?: fallbackName,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PureWhite
                                )
                                Text(
                                    profile?.email?.ifBlank { fallbackEmail } ?: fallbackEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RosePink
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PureWhite.copy(alpha = 0.14f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(if (isArabic) "نقاط المكافآت" else "Loyalty Points", style = MaterialTheme.typography.labelSmall, color = RosePink)
                                    AnimatedCounterText(
                                        targetValue = (profile?.loyaltyPoints ?: 120L).toInt(),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        reducedMotion = reducedMotion,
                                        suffix = if (isArabic) " نقطة" else " pts"
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = PureWhite.copy(alpha = 0.14f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(if (isArabic) "إجمالي الطلبات" else "Orders", style = MaterialTheme.typography.labelSmall, color = RosePink)
                                    AnimatedCounterText(
                                        targetValue = orderCount,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        reducedMotion = reducedMotion
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showRoleSwitcher) {
            item {
                RafifRoleSwitcher(
                    currentRole = currentRole,
                    isArabic = isArabic,
                    onSelectRole = onSelectRole
                )
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
            ) {
                Column {
                    ProfileRow(Icons.Rounded.ReceiptLong, if (isArabic) "طلباتي وتتبع التوصيل" else "Orders & Live Tracking", onOpenOrders)
                    ProfileRow(Icons.Rounded.LocationOn, if (isArabic) "عناوين التوصيل المحفوظة" else "Saved Delivery Addresses", onOpenAddresses)
                    ProfileRow(Icons.Rounded.ConfirmationNumber, if (isArabic) "العروض والكوبونات" else "Offers & Coupons", onOpenOffers)
                    ProfileRow(Icons.AutoMirrored.Rounded.Chat, if (isArabic) "المحادثة مع خدمة العملاء" else "Customer Support Chat", onOpenSupport)
                    ProfileRow(Icons.Rounded.Notifications, if (isArabic) "الإشعارات" else "Notifications", onOpenNotifications)
                    ProfileRow(Icons.Rounded.Palette, if (isArabic) "قصة رَفِيف وهويتنا" else "RAFIF Story & Identity", onOpenBrandKit)
                    ProfileRow(Icons.Rounded.Security, if (isArabic) "إعدادات الحساب والخصوصية" else "Account & Privacy Settings", onOpenSettings)
                }
            }
        }

        item {
            RafifSecondaryButton(
                text = if (isArabic) "تسجيل الخروج" else "Sign Out",
                icon = Icons.AutoMirrored.Rounded.Logout,
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(SoftBlush),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = DeepRaspberry, modifier = Modifier.size(20.dp))
        }
        Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = DeepPlum, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RosePink, modifier = Modifier.size(16.dp))
    }
}

@Composable
fun OrdersTrackingScreen(
    isArabic: Boolean,
    orders: List<Order>,
    onBack: () -> Unit,
    onCancelOrder: (Order) -> Unit,
    onReorder: (Order) -> Unit,
    onReportProblem: (orderNumber: String, subject: String, details: String) -> Unit
) {
    val activeSteps = listOf(
        OrderStatus.RECEIVED,
        OrderStatus.PREPARING,
        OrderStatus.CAPTAIN_ASSIGNED,
        OrderStatus.ON_WAY_TO_CUSTOMER,
        OrderStatus.DELIVERED
    )
    var reportOrder by remember { mutableStateOf<Order?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "طلباتي وتتبع التوصيل" else "Orders & Live Tracking", onBack)
        if (orders.isEmpty()) {
            RafifEmptyState(
                icon = Icons.Rounded.LocalShipping,
                title = if (isArabic) "لا توجد طلبات بعد" else "No orders yet",
                message = if (isArabic) "عند إتمام أول طلب سيظهر هنا مع تتبع مباشر" else "Place an order to track it live here"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(orders, key = { it.id }) { order ->
                    val status = order.parsedStatus
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        shadowElevation = 2.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(order.orderNumber, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = when (status) {
                                        OrderStatus.DELIVERED -> SuccessSoft
                                        OrderStatus.CANCELLED, OrderStatus.FAILED_DELIVERY -> ErrorSoft
                                        else -> SoftBlush
                                    }
                                ) {
                                    Text(
                                        if (isArabic) status.labelAr else status.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = when (status) {
                                            OrderStatus.DELIVERED -> SuccessEmerald
                                            OrderStatus.CANCELLED, OrderStatus.FAILED_DELIVERY -> ErrorCrimson
                                            else -> DeepRaspberry
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            Text(
                                order.deliveryAddress,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedMauve
                            )
                            Text(
                                "${formatIqd(order.totalIqd, isArabic)} • ${order.itemCount} ${if (isArabic) "منتجات" else "items"} • ${if (isArabic) "الدفع عند الاستلام" else "Cash on Delivery"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepRaspberry
                            )

                            if (status == OrderStatus.FAILED_DELIVERY && order.failureReason.isNotBlank()) {
                                Surface(shape = RoundedCornerShape(10.dp), color = ErrorSoft) {
                                    Text(
                                        "${if (isArabic) "سبب تعذّر التوصيل:" else "Failure reason:"} ${order.failureReason}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ErrorCrimson,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            if (status != OrderStatus.CANCELLED && status != OrderStatus.FAILED_DELIVERY) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(IvoryPink)
                                ) {
                                    val progress = ((status.stepIndex + 1).toFloat() / 8f).coerceIn(0.15f, 1f)
                                    Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 20.dp)) {
                                        val end = Offset(size.width, size.height / 2)
                                        val start = Offset(0f, size.height / 2)
                                        val cur = Offset(size.width * progress, size.height / 2)
                                        drawLine(SoftBorder, start, end, strokeWidth = 8f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                                        drawLine(DeepRaspberry, start, cur, strokeWidth = 8f)
                                        drawCircle(DeepPlum, 10f, start)
                                        drawCircle(DeepRaspberry, 13f, cur)
                                        drawCircle(SuccessEmerald, 10f, end)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    activeSteps.forEach { step ->
                                        val reached = status.stepIndex >= step.stepIndex
                                        val tint by animateColorAsState(if (reached) DeepRaspberry else SoftBorder, label = "step_c")
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            if (order.captainName.isNotBlank()) {
                                Text(
                                    if (isArabic) "الكابتن: ${order.captainName}" else "Captain: ${order.captainName}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = DeepPlum
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (order.itemsSummary.isNotEmpty()) {
                                    TextButton(onClick = { onReorder(order) }) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(16.dp), tint = DeepRaspberry)
                                        Text(if (isArabic) " إعادة الطلب" else " Re-order", color = DeepRaspberry)
                                    }
                                }
                                TextButton(onClick = { reportOrder = order }) {
                                    Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(16.dp), tint = MutedMauve)
                                    Text(if (isArabic) " إبلاغ عن مشكلة" else " Report Issue", color = MutedMauve)
                                }
                                if (status in listOf(OrderStatus.RECEIVED, OrderStatus.UNDER_REVIEW, OrderStatus.PREPARING)) {
                                    TextButton(onClick = { onCancelOrder(order) }) {
                                        Text(if (isArabic) "إلغاء الطلب" else "Cancel", color = ErrorCrimson)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reportOrder?.let { target ->
        var subject by remember { mutableStateOf(if (isArabic) "مشكلة في الطلب ${target.orderNumber}" else "Issue with ${target.orderNumber}") }
        var details by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reportOrder = null },
            title = { Text(if (isArabic) "إبلاغ عن مشكلة" else "Report Order Issue") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(subject, { subject = it }, label = { Text(if (isArabic) "الموضوع" else "Subject") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(details, { details = it }, label = { Text(if (isArabic) "التفاصيل" else "Details") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (details.isNotBlank()) {
                            onReportProblem(target.orderNumber, subject, details)
                            reportOrder = null
                        }
                    }
                ) { Text(if (isArabic) "إرسال" else "Submit", color = DeepRaspberry) }
            },
            dismissButton = {
                TextButton(onClick = { reportOrder = null }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}

@Composable
fun AddressBookScreen(
    isArabic: Boolean,
    addresses: List<Address>,
    defaultPhone: String,
    onBack: () -> Unit,
    onSaveAddress: (Address) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onSetPrimary: (Address) -> Unit
) {
    var editingAddress by remember { mutableStateOf<Address?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "عناوين التوصيل المحفوظة" else "Saved Delivery Addresses", onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                RafifPrimaryButton(
                    text = if (isArabic) "+ إضافة عنوان جديد" else "+ Add New Address",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        editingAddress = null
                        showDialog = true
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (addresses.isEmpty()) {
                item {
                    RafifEmptyState(
                        icon = Icons.Rounded.LocationOn,
                        title = if (isArabic) "لا توجد عناوين محفوظة" else "No saved addresses",
                        message = if (isArabic) "أضيفي عنوان منزلكِ أو عملكِ لتوصيل أسرع" else "Add your home or work address for faster checkout"
                    )
                }
            } else {
                items(addresses, key = { it.id }) { addr ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(if (addr.primaryAddress) 1.5.dp else 1.dp, if (addr.primaryAddress) DeepRaspberry else SoftBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${addr.label} • ${addr.city}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                    if (addr.primaryAddress) {
                                        Surface(shape = RoundedCornerShape(50), color = SoftBlush) {
                                            Text(
                                                if (isArabic) "رئيسي" else "Primary",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = DeepRaspberry,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Row {
                                    IconButton(onClick = { editingAddress = addr; showDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = DeepPlum)
                                    }
                                    IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = ErrorCrimson)
                                    }
                                }
                            }
                            Text("${addr.district}، ${addr.street} (${addr.landmark})", style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                            Text(addr.phone, style = MaterialTheme.typography.labelSmall, color = DeepRaspberry)
                            if (!addr.primaryAddress) {
                                TextButton(onClick = { onSetPrimary(addr) }) {
                                    Text(if (isArabic) "تعيين كعنوان رئيسي" else "Set as Primary", color = DeepRaspberry)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val init = editingAddress
        var label by remember(init) { mutableStateOf(init?.label ?: "") }
        var city by remember(init) { mutableStateOf(init?.city ?: if (isArabic) "بغداد" else "Baghdad") }
        var district by remember(init) { mutableStateOf(init?.district ?: "") }
        var street by remember(init) { mutableStateOf(init?.street ?: "") }
        var landmark by remember(init) { mutableStateOf(init?.landmark ?: "") }
        var phone by remember(init) { mutableStateOf(init?.phone ?: defaultPhone.ifBlank { "07701234567" }) }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (init == null) (if (isArabic) "عنوان جديد" else "New Address") else (if (isArabic) "تعديل العنوان" else "Edit Address")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(label, { label = it }, label = { Text(if (isArabic) "التسمية" else "Label") })
                    OutlinedTextField(city, { city = it }, label = { Text(if (isArabic) "المدينة" else "City") })
                    OutlinedTextField(district, { district = it }, label = { Text(if (isArabic) "المنطقة" else "District") })
                    OutlinedTextField(street, { street = it }, label = { Text(if (isArabic) "الشارع" else "Street") })
                    OutlinedTextField(landmark, { landmark = it }, label = { Text(if (isArabic) "أقرب نقطة دالة" else "Landmark") })
                    OutlinedTextField(phone, { phone = it }, label = { Text(if (isArabic) "رقم الهاتف" else "Phone") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveAddress(
                            (init ?: Address()).copy(
                                label = label.ifBlank { "Home" },
                                city = city.ifBlank { "Baghdad" },
                                district = district.ifBlank { "Mansour" },
                                street = street.ifBlank { "Main St" },
                                landmark = landmark,
                                phone = phone.ifBlank { "07701234567" },
                                primaryAddress = init?.primaryAddress ?: addresses.isEmpty()
                            )
                        )
                        showDialog = false
                    }
                ) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}

@Composable
fun OffersScreen(
    isArabic: Boolean,
    coupons: List<Coupon>,
    onBack: () -> Unit,
    onApplyCoupon: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "العروض والكوبونات" else "Offers & Coupons", onBack)
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(coupons.filter { it.active }, key = { it.id }) { c ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = DeepPlum,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onApplyCoupon(c.code) }
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DeepRaspberry),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("-${c.discountPercent}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(c.code, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = PureWhite)
                            Text(if (isArabic) c.titleAr else c.titleEn, style = MaterialTheme.typography.bodySmall, color = RosePink)
                            Text(
                                if (isArabic) "الحد الأدنى: ${formatIqd(c.minOrderIqd, true)}" else "Min order: ${formatIqd(c.minOrderIqd, false)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = RosePink.copy(alpha = 0.8f)
                            )
                        }
                        Surface(shape = RoundedCornerShape(50), color = PureWhite) {
                            Text(
                                if (isArabic) "تطبيق" else "Use",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepRaspberry,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    isArabic: Boolean,
    notifications: List<NotificationItem>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "إشعارات رَفِيف" else "RAFIF Notifications", onBack)
        if (notifications.isEmpty()) {
            RafifEmptyState(
                icon = Icons.Rounded.Notifications,
                title = if (isArabic) "لا توجد إشعارات جديدة" else "All caught up",
                message = if (isArabic) "سنخبركِ هنا فور تحديث حالة طلباتكِ أو إطلاق عروض رَفِيف الحصرية" else "Order updates and exclusive RAFIF offers will appear here"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = DeepPlum,
                        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.55f)),
                        shadowElevation = 6.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(DeepPlum, DeepRaspberry)
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = DeepPlum,
                                    border = BorderStroke(1.5.dp, RoseGold),
                                    modifier = Modifier.size(46.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_rafif_icon),
                                        contentDescription = "RAFIF",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.clip(RoundedCornerShape(14.dp))
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = if (isArabic) "رَفِيف • ${notifications.size} إشعار نشط" else "RAFIF • ${notifications.size} Active",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite
                                    )
                                    Text(
                                        text = if (isArabic) "انقري على أي إشعار لقراءته وحذفه تلقائياً" else "Tap any alert to read & auto-clear",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftBlush
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite,
                                    modifier = Modifier
                                        .clickable(onClick = onMarkAllRead)
                                        .testTag("mark_all_read_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteSweep,
                                            contentDescription = null,
                                            tint = DeepRaspberry,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isArabic) "حذف الكل" else "Clear All",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = DeepRaspberry
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                items(notifications, key = { it.id }) { n ->
                    RafifLuxuryNotificationCard(
                        id = n.id,
                        title = if (isArabic) n.titleAr else n.titleEn,
                        body = if (isArabic) n.bodyAr else n.bodyEn,
                        category = n.category,
                        timestamp = n.createdAt,
                        isArabic = isArabic,
                        isCustomerAudience = true,
                        onReadAndDelete = { onMarkRead(n.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SupportChatScreen(
    isArabic: Boolean,
    messages: List<SupportMessage>,
    onBack: () -> Unit,
    onSend: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "خدمة عملاء رَفِيف" else "RAFIF Support Chat", onBack)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Surface(shape = RoundedCornerShape(18.dp), color = SoftBlush) {
                    Text(
                        if (isArabic) "أهلاً بكِ في رَفِيف! فريقنا جاهز لمساعدتكِ في اختيار المقاسات، تتبع الطلبات، أو أي استفسار."
                        else "Welcome to RAFIF Concierge! How can we assist with sizing, orders, or styling today?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepPlum,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
            items(messages, key = { it.id }) { m ->
                val isCustomer = m.sender == "CUSTOMER"
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = if (isCustomer) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isCustomer) DeepRaspberry else PureWhite,
                        border = if (isCustomer) null else androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        Text(
                            m.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isCustomer) PureWhite else DeepPlum,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
        Surface(color = PureWhite, shadowElevation = 8.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isArabic) "اكتبي رسالتكِ..." else "Type your message...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSend(draft)
                            draft = ""
                        }
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DeepRaspberry),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = PureWhite, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun BrandKitScreen(isArabic: Boolean, onBack: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "قصة رَفِيف وهويتنا" else "RAFIF Story & Identity", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { RafifBrandIdentityShowcase(isArabic = isArabic) }
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isArabic) "حِرفية التغليف والفخامة" else "Boutique Craftsmanship", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                        Text(
                            if (isArabic) "كل قطعة من رَفِيف تصل بتغليف وردي فاخر ولمسة عطرية خاصة، لتعيشي تجربة استلام لا تُنسى."
                            else "Every RAFIF piece arrives in signature rose-plum luxury packaging with curated care for an unforgettable unboxing moment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMauve
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacySettingsScreen(
    isArabic: Boolean,
    reducedMotion: Boolean,
    systemAlertsEnabled: Boolean = true,
    profile: UserProfile?,
    systemSettings: SystemSettings,
    onBack: () -> Unit,
    onToggleLang: () -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleSystemAlerts: (Boolean) -> Unit = {},
    onUpdateProfile: (String, String) -> Unit,
    onDeleteAccount: () -> Unit
) {
    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }
    var phone by remember(profile?.phone) { mutableStateOf(profile?.phone ?: "") }
    var confirmDelete by remember { mutableStateOf(false) }
    var policyModal by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(IvoryPink)) {
        SimpleSubHeader(if (isArabic) "إعدادات الحساب والخصوصية" else "Account & Privacy Settings", onBack)
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isArabic) "تعديل البيانات" else "Edit Profile", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                        OutlinedTextField(name, { name = it }, label = { Text(if (isArabic) "الاسم" else "Name") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(phone, { phone = it }, label = { Text(if (isArabic) "رقم الهاتف" else "Phone") }, modifier = Modifier.fillMaxWidth())
                        RafifSecondaryButton(
                            text = if (isArabic) "حفظ التغييرات" else "Save Changes",
                            onClick = { onUpdateProfile(name, phone) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Language, contentDescription = null, tint = DeepRaspberry)
                                Text(if (isArabic) "اللغة العربية" else "Arabic Language", color = DeepPlum)
                            }
                            Switch(
                                checked = isArabic,
                                onCheckedChange = { onToggleLang() },
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = DeepRaspberry)
                                Text(if (isArabic) "تنبيهات الإشعارات الفورية" else "Push Notifications", color = DeepPlum)
                            }
                            Switch(
                                checked = systemAlertsEnabled,
                                onCheckedChange = onToggleSystemAlerts,
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry),
                                modifier = Modifier.testTag("system_alerts_switch")
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Stars, contentDescription = null, tint = DeepRaspberry)
                                Text(if (isArabic) "تقليل الحركة" else "Calm Animations", color = DeepPlum)
                            }
                            Switch(
                                checked = reducedMotion,
                                onCheckedChange = onToggleReducedMotion,
                                colors = SwitchDefaults.colors(checkedThumbColor = PureWhite, checkedTrackColor = DeepRaspberry)
                            )
                        }
                    }
                }
            }
            item {
                Surface(shape = RoundedCornerShape(20.dp), color = PureWhite, border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)) {
                    Column {
                        ProfileRow(
                            Icons.Rounded.Policy,
                            if (isArabic) "سياسة الخصوصية" else "Privacy Policy"
                        ) {
                            policyModal = (if (isArabic) "سياسة الخصوصية" else "Privacy Policy") to
                                (if (isArabic) systemSettings.privacyPolicyAr else systemSettings.privacyPolicyEn)
                        }
                        ProfileRow(
                            Icons.Rounded.ReceiptLong,
                            if (isArabic) "الشروط والأحكام" else "Terms & Conditions"
                        ) {
                            policyModal = (if (isArabic) "الشروط والأحكام" else "Terms & Conditions") to
                                (if (isArabic) systemSettings.termsAr else systemSettings.termsEn)
                        }
                        ProfileRow(
                            Icons.Rounded.LocalShipping,
                            if (isArabic) "سياسة الإلغاء والاسترجاع" else "Cancellation & Return Policy"
                        ) {
                            policyModal = (if (isArabic) "سياسة الإلغاء" else "Cancellation Policy") to
                                (if (isArabic) systemSettings.cancellationPolicyAr else systemSettings.cancellationPolicyEn)
                        }
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ErrorSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { confirmDelete = true }
                ) {
                    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = ErrorCrimson)
                        Text(if (isArabic) "حذف الحساب نهائياً" else "Delete Account Permanently", color = ErrorCrimson, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                }
            }
        }
    }

    policyModal?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { policyModal = null },
            title = { Text(title) },
            text = { Text(body, style = MaterialTheme.typography.bodyMedium, color = MutedMauve) },
            confirmButton = {
                TextButton(onClick = { policyModal = null }) {
                    Text(if (isArabic) "إغلاق" else "Close", color = DeepRaspberry)
                }
            }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (isArabic) "تأكيد حذف الحساب" else "Confirm Account Deletion") },
            text = { Text(if (isArabic) "سيتم حذف بيانات ملفكِ الشخصي نهائياً." else "Your profile data will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDeleteAccount() }) {
                    Text(if (isArabic) "حذف" else "Delete", color = ErrorCrimson)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}

@Composable
fun SimpleSubHeader(title: String, onBack: () -> Unit) {
    Surface(color = PureWhite, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepPlum)
            }
            Text(title, style = MaterialTheme.typography.headlineSmall, color = DeepPlum)
        }
    }
}
