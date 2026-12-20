package com.rafif.core.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafif.core.data.AppRole
import com.rafif.core.data.Captain
import com.rafif.core.data.Order
import com.rafif.core.data.OrderStatus
import com.rafif.core.ui.components.AnimatedCounterText
import com.rafif.core.ui.components.LogoVariant
import com.rafif.core.ui.components.RafifBrandLockup
import com.rafif.core.ui.components.RafifEmptyState
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.components.RafifRoleSwitcher
import com.rafif.core.ui.components.RafifSecondaryButton
import com.rafif.core.ui.components.formatIqd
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

@Composable
fun CaptainAppScreen(
    isArabic: Boolean,
    reducedMotion: Boolean,
    showRoleSwitcher: Boolean,
    currentAppRole: AppRole,
    captainName: String,
    captainProfile: Captain?,
    isOnline: Boolean,
    orders: List<Order>,
    unreadNotifications: Int = 0,
    onSelectAppRole: (AppRole) -> Unit,
    onToggleOnline: () -> Unit,
    onAcceptOrder: (Order) -> Unit,
    onRejectOrder: (Order) -> Unit,
    onProgressDelivery: (Order, OrderStatus) -> Unit,
    onCompleteDelivery: (Order, String) -> Unit,
    onFailDelivery: (Order, String) -> Unit,
    onOpenSupport: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onSignOut: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var deliveryConfirmOrder by remember { mutableStateOf<Order?>(null) }
    var failReasonOrder by remember { mutableStateOf<Order?>(null) }

    val availableOrders = orders.filter { it.parsedStatus == OrderStatus.READY_FOR_PICKUP && it.captainId.isBlank() }
    val activeOrders = orders.filter {
        it.parsedStatus in listOf(
            OrderStatus.CAPTAIN_ASSIGNED,
            OrderStatus.ON_WAY_TO_PICKUP,
            OrderStatus.ON_WAY_TO_CUSTOMER
        )
    }
    val deliveredOrders = orders.filter { it.parsedStatus == OrderStatus.DELIVERED }
    val totalEarnings = captainProfile?.earningsIqd?.takeIf { it > 0L }?.toInt()
        ?: deliveredOrders.sumOf { it.deliveryFeeIqd }.toInt()

    val statusBg by animateColorAsState(if (isOnline) SuccessEmerald else MutedMauve, label = "cap_bg")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(DeepPlum, Color(0xFF5E1637))))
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
                        Text(
                            if (isArabic) "تطبيق الكابتن • $captainName" else "RAFIF CAPTAIN • $captainName",
                            style = MaterialTheme.typography.labelMedium,
                            color = RosePink
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("captain_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifications > 0) {
                                        Badge(containerColor = HotPink) {
                                            Text("$unreadNotifications", color = PureWhite)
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
                        Surface(shape = RoundedCornerShape(50), color = statusBg) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    if (isOnline) (if (isArabic) "متاح" else "Available") else (if (isArabic) "غير متاح" else "Unavailable"),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Switch(
                                    checked = isOnline,
                                    onCheckedChange = { onToggleOnline() },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = PureWhite,
                                        checkedTrackColor = PureWhite.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier.testTag("captain_online_switch")
                                )
                            }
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
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (captainProfile != null && !captainProfile.active) {
                item {
                    Surface(shape = RoundedCornerShape(16.dp), color = ErrorSoft, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (isArabic) "حساب الكابتن بانتظار التفعيل من قِبل الإدارة لاستلام الطلبات المتاحة"
                            else "Captain profile awaiting Admin activation before claiming open queue orders.",
                            style = MaterialTheme.typography.labelMedium,
                            color = ErrorCrimson,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (isArabic) "أرباح الكابتن" else "Earnings", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                            AnimatedCounterText(
                                targetValue = totalEarnings,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepRaspberry,
                                suffix = if (isArabic) " د.ع" else " IQD",
                                reducedMotion = reducedMotion
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier.weight(0.7f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (isArabic) "مكتملة" else "Trips", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                            AnimatedCounterText(
                                targetValue = (captainProfile?.completedDeliveries?.toInt() ?: deliveredOrders.size),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = DeepPlum,
                                reducedMotion = reducedMotion
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier.weight(0.65f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(if (isArabic) "التقييم" else "Rating", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                                Text("${captainProfile?.rating ?: 4.9}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            }
                        }
                    }
                }
            }

            if (availableOrders.isNotEmpty()) {
                item {
                    Text(
                        if (isArabic) "طلبات متاحة للاستلام (${availableOrders.size})" else "Available for Pickup (${availableOrders.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepRaspberry
                    )
                }
                items(availableOrders, key = { "avail_${it.id}" }) { order ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, RosePink)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(order.orderNumber, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Text(formatIqd(order.totalIqd, isArabic), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepRaspberry)
                            }
                            Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                            RafifPrimaryButton(
                                text = if (isArabic) "قبول واستلام الطلب" else "Accept Delivery",
                                icon = Icons.Rounded.CheckCircle,
                                onClick = { onAcceptOrder(order) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    if (isArabic) "مهامي النشطة (${activeOrders.size})" else "My Active Deliveries (${activeOrders.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = DeepPlum
                )
            }

            if (activeOrders.isEmpty()) {
                item {
                    RafifEmptyState(
                        icon = Icons.Rounded.DeliveryDining,
                        title = if (isOnline) {
                            if (isArabic) "بانتظار مهام توصيل" else "Ready for delivery missions"
                        } else {
                            if (isArabic) "أنت غير متاح حالياً" else "You are currently Unavailable"
                        },
                        message = if (isArabic) "الطلبات المعينة لك أو المتاحة للاستلام ستظهر هنا مباشرة"
                        else "Assigned orders and available pickups appear here live",
                        actionLabel = if (!isOnline) (if (isArabic) "تفعيل حالة التوفر" else "Go Available") else null,
                        onAction = if (!isOnline) onToggleOnline else null
                    )
                }
            } else {
                items(activeOrders, key = { it.id }) { order ->
                    val status = order.parsedStatus
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = PureWhite,
                        shadowElevation = 4.dp,
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, RosePink)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(order.orderNumber, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Surface(shape = RoundedCornerShape(50), color = SoftBlush) {
                                    Text(
                                        if (isArabic) status.labelAr else status.labelEn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepRaspberry,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SoftBlush.copy(alpha = 0.7f))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 22.dp)) {
                                    drawLine(
                                        color = DeepRaspberry,
                                        start = Offset(0f, size.height * 0.7f),
                                        end = Offset(size.width, size.height * 0.3f),
                                        strokeWidth = 7f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
                                    )
                                    drawCircle(DeepPlum, 13f, Offset(0f, size.height * 0.7f))
                                    drawCircle(HotPink, 16f, Offset(size.width * 0.52f, size.height * 0.49f))
                                    drawCircle(SuccessEmerald, 13f, Offset(size.width, size.height * 0.3f))
                                }
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Storefront, contentDescription = null, tint = DeepPlum, modifier = Modifier.size(15.dp))
                                        Text(if (isArabic) "مستودع رفيف" else "RAFIF Boutique", style = MaterialTheme.typography.labelSmall, color = DeepPlum)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(15.dp))
                                        Text(if (isArabic) "الزبونة" else "Customer", style = MaterialTheme.typography.labelSmall, color = SuccessEmerald)
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${order.customerName} • ${order.customerPhone}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Text(order.deliveryAddress, style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                                Text(
                                    "${if (isArabic) "التحصيل عند الاستلام:" else "Collect on Delivery:"} ${formatIqd(order.totalIqd, isArabic)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepRaspberry
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                RafifSecondaryButton(
                                    text = if (isArabic) "اتصال" else "Call",
                                    icon = Icons.Rounded.Phone,
                                    onClick = {
                                        try {
                                            val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.customerPhone}"))
                                            context.startActivity(dial)
                                        } catch (_: Exception) {
                                            Toast.makeText(context, order.customerPhone, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                RafifSecondaryButton(
                                    text = if (isArabic) "ملاحة" else "Navigate",
                                    icon = Icons.Rounded.Navigation,
                                    onClick = {
                                        try {
                                            val mapUri = Uri.parse("geo:0,0?q=${Uri.encode(order.deliveryAddress)}")
                                            context.startActivity(Intent(Intent.ACTION_VIEW, mapUri))
                                        } catch (_: Exception) {
                                            Toast.makeText(context, order.deliveryAddress, Toast.LENGTH_SHORT).show()
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            when (status) {
                                OrderStatus.CAPTAIN_ASSIGNED -> {
                                    RafifPrimaryButton(
                                        text = if (isArabic) "في الطريق للاستلام" else "Head to Pickup",
                                        icon = Icons.Rounded.CheckCircle,
                                        height = 54.dp,
                                        onClick = { onProgressDelivery(order, OrderStatus.ON_WAY_TO_PICKUP) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    TextButton(onClick = { onRejectOrder(order) }, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(16.dp))
                                        Text(if (isArabic) " رفض وإعادة لقائمة الانتظار" else " Reject Assignment", color = ErrorCrimson)
                                    }
                                }
                                OrderStatus.ON_WAY_TO_PICKUP -> {
                                    RafifPrimaryButton(
                                        text = if (isArabic) "تأكيد الاستلام والتوجه للزبونة" else "Confirm Pickup • Start Dropoff",
                                        icon = Icons.Rounded.CheckCircle,
                                        height = 54.dp,
                                        onClick = { onProgressDelivery(order, OrderStatus.ON_WAY_TO_CUSTOMER) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                OrderStatus.ON_WAY_TO_CUSTOMER -> {
                                    RafifPrimaryButton(
                                        text = if (isArabic) "تأكيد التسليم واستلام المبلغ" else "Confirm Delivery & Payment",
                                        icon = Icons.Rounded.CheckCircle,
                                        height = 54.dp,
                                        onClick = { deliveryConfirmOrder = order },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    TextButton(onClick = { failReasonOrder = order }, modifier = Modifier.fillMaxWidth()) {
                                        Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = ErrorCrimson, modifier = Modifier.size(16.dp))
                                        Text(if (isArabic) " الإبلاغ عن تعذّر التوصيل" else " Report Failed Delivery", color = ErrorCrimson)
                                    }
                                }
                                else -> Unit
                            }
                        }
                    }
                }
            }

            if (deliveredOrders.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (isArabic) "سجل التوصيلات (${deliveredOrders.size})" else "Completed History (${deliveredOrders.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepPlum
                    )
                }
                items(deliveredOrders, key = { "done_${it.id}" }) { ord ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(ord.orderNumber, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                                Text(ord.deliveryAddress, style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                            }
                            Surface(shape = RoundedCornerShape(50), color = SuccessSoft) {
                                Text(
                                    if (isArabic) "مكتمل" else "Done",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SuccessEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                RafifSecondaryButton(
                    text = if (isArabic) "التواصل مع الدعم الفني للكباتن" else "Captain Support Desk",
                    icon = Icons.Rounded.SupportAgent,
                    onClick = onOpenSupport,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Verified Cash-on-Delivery Modal
    deliveryConfirmOrder?.let { target ->
        var cashCollected by remember { mutableStateOf(false) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { deliveryConfirmOrder = null },
            title = { Text(if (isArabic) "تأكيد التسليم — ${target.orderNumber}" else "Confirm Delivery — ${target.orderNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (isArabic) "المبلغ المطلوب تحصيله نقداً: ${formatIqd(target.totalIqd, true)}"
                        else "Cash to collect: ${formatIqd(target.totalIqd, false)}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DeepRaspberry
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = cashCollected,
                            onCheckedChange = { cashCollected = it },
                            colors = CheckboxDefaults.colors(checkedColor = DeepRaspberry)
                        )
                        Text(
                            if (isArabic) "تم تسليم الطرد واستلام المبلغ كاملاً" else "Box handed over & full cash collected",
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepPlum
                        )
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(if (isArabic) "ملاحظة التسليم (اختياري)" else "Delivery note (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = cashCollected,
                    onClick = {
                        onCompleteDelivery(target, note.ifBlank { "Payment verified by Captain" })
                        deliveryConfirmOrder = null
                    }
                ) { Text(if (isArabic) "تأكيد التسليم" else "Confirm", color = if (cashCollected) SuccessEmerald else MutedMauve) }
            },
            dismissButton = {
                TextButton(onClick = { deliveryConfirmOrder = null }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }

    // Failed Delivery Modal
    failReasonOrder?.let { target ->
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { failReasonOrder = null },
            title = { Text(if (isArabic) "تعذّر توصيل الطلب" else "Report Delivery Failure") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text(if (isArabic) "سبب تعذّر التوصيل" else "Failure reason") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (reason.isNotBlank()) {
                            onFailDelivery(target, reason)
                            failReasonOrder = null
                        }
                    }
                ) { Text(if (isArabic) "إرسال" else "Submit", color = ErrorCrimson) }
            },
            dismissButton = {
                TextButton(onClick = { failReasonOrder = null }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}
