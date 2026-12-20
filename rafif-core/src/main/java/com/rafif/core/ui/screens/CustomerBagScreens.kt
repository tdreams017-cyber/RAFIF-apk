package com.rafif.core.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafif.core.data.Address
import com.rafif.core.data.CartItem
import com.rafif.core.data.Coupon
import com.rafif.core.data.FavoriteItem
import com.rafif.core.data.Product
import com.rafif.core.data.SystemSettings
import com.rafif.core.ui.components.RafifEmptyState
import com.rafif.core.ui.components.RafifImage
import com.rafif.core.ui.components.RafifPrimaryButton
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

@Composable
fun FavoritesScreen(
    isArabic: Boolean,
    favorites: List<FavoriteItem>,
    allProducts: List<Product>,
    onOpenProduct: (Product) -> Unit,
    onRemoveFavorite: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (isArabic) "المفضلة (${favorites.size})" else "Wishlist (${favorites.size})",
            style = MaterialTheme.typography.headlineMedium,
            color = DeepPlum
        )
        Spacer(Modifier.height(12.dp))
        if (favorites.isEmpty()) {
            RafifEmptyState(
                icon = Icons.Rounded.FavoriteBorder,
                title = if (isArabic) "قائمة المفضلة فارغة" else "Your wishlist is empty",
                message = if (isArabic) "احفظي قطعكِ المفضلة هنا للعودة إليها بسهولة" else "Tap the heart on any item to save it here",
                actionLabel = if (isArabic) "تصفحي المتجر" else "Explore Store",
                onAction = onExplore
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 110.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(favorites, key = { it.productId }) { fav ->
                    val product = allProducts.firstOrNull { it.id == fav.productId } ?: Product(
                        id = fav.productId,
                        nameAr = fav.nameAr,
                        nameEn = fav.nameEn,
                        priceIqd = fav.priceIqd,
                        imageKey = fav.imageKey
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenProduct(product) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RafifImage(
                                imageKey = fav.imageKey,
                                contentDescription = if (isArabic) fav.nameAr else fav.nameEn,
                                modifier = Modifier
                                    .size(78.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    if (isArabic) fav.nameAr else fav.nameEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepPlum,
                                    maxLines = 2
                                )
                                Text(
                                    formatIqd(fav.priceIqd, isArabic),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepRaspberry
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(onClick = { onRemoveFavorite(product) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = MutedMauve)
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = DeepRaspberry,
                                    modifier = Modifier.clickable { onAddToCart(product) }
                                ) {
                                    Text(
                                        if (isArabic) "أضيفي" else "Add",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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

@Composable
fun CartScreen(
    isArabic: Boolean,
    cartItems: List<CartItem>,
    coupons: List<Coupon>,
    selectedCouponCode: String,
    systemSettings: SystemSettings,
    onUpdateQty: (String, Long) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onClearCoupon: () -> Unit,
    onCheckout: () -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    var couponInput by remember(selectedCouponCode) { mutableStateOf(selectedCouponCode) }
    val subtotal = cartItems.sumOf { it.unitPriceIqd * it.quantity }
    val activeCoupon = coupons.firstOrNull {
        it.code.equals(selectedCouponCode, ignoreCase = true) && it.active && subtotal >= it.minOrderIqd
    }
    val discount = if (activeCoupon != null) (subtotal * activeCoupon.discountPercent) / 100L else 0L
    val deliveryFee = if (subtotal >= systemSettings.freeDeliveryThresholdIqd || cartItems.isEmpty()) 0L else systemSettings.defaultDeliveryFeeIqd
    val total = (subtotal + deliveryFee - discount).coerceAtLeast(0L)
    val meetsMinOrder = subtotal >= systemSettings.minOrderIqd

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (isArabic) "حقيبة التسوق (${cartItems.sumOf { it.quantity }})" else "Shopping Bag (${cartItems.sumOf { it.quantity }})",
            style = MaterialTheme.typography.headlineMedium,
            color = DeepPlum
        )
        Spacer(Modifier.height(12.dp))
        if (cartItems.isEmpty()) {
            RafifEmptyState(
                icon = Icons.Rounded.ShoppingBag,
                title = if (isArabic) "سلتكِ فارغة حالياً" else "Your bag is empty",
                message = if (isArabic) "استكشفي أحدث الأزياء والعطور وأضيفي لمستكِ الخاصة" else "Explore our curated fashion & beauty collections",
                actionLabel = if (isArabic) "ابدئي التسوق" else "Start Shopping",
                onAction = onExplore
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(cartItems, key = { it.id }) { item ->
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        shadowElevation = 2.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RafifImage(
                                imageKey = item.imageKey,
                                contentDescription = if (isArabic) item.nameAr else item.nameEn,
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    if (isArabic) item.nameAr else item.nameEn,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepPlum,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${item.selectedSize} • ${item.selectedColor}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedMauve
                                )
                                Text(
                                    formatIqd(item.unitPriceIqd * item.quantity, isArabic),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepRaspberry
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftBlush
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(onClick = { onUpdateQty(item.id, item.quantity + 1L) }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = DeepPlum, modifier = Modifier.size(18.dp))
                                    }
                                    Text("${item.quantity}", style = MaterialTheme.typography.labelLarge, color = DeepPlum)
                                    IconButton(onClick = { onUpdateQty(item.id, item.quantity - 1L) }) {
                                        Icon(
                                            if (item.quantity <= 1L) Icons.Rounded.DeleteOutline else Icons.Rounded.Remove,
                                            contentDescription = "Decrease",
                                            tint = if (item.quantity <= 1L) HotPink else DeepPlum,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = couponInput,
                                onValueChange = { couponInput = it.uppercase() },
                                label = { Text(if (isArabic) "كود الخصم (مثال: RAFIF15)" else "Coupon (e.g. RAFIF15)") },
                                leadingIcon = { Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = DeepRaspberry) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            RafifPrimaryButton(
                                text = if (activeCoupon != null) (if (isArabic) "إزالة" else "Clear") else (if (isArabic) "تطبيق" else "Apply"),
                                onClick = {
                                    if (activeCoupon != null) {
                                        onClearCoupon()
                                        couponInput = ""
                                    } else {
                                        onApplyCoupon(couponInput)
                                    }
                                },
                                height = 52.dp
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, RosePink)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SummaryRow(if (isArabic) "المجموع الفرعي" else "Subtotal", formatIqd(subtotal, isArabic))
                            SummaryRow(
                                if (isArabic) "رسوم التوصيل" else "Delivery",
                                if (deliveryFee == 0L) (if (isArabic) "مجاني 🎉" else "Free 🎉") else formatIqd(deliveryFee, isArabic)
                            )
                            if (discount > 0L) {
                                SummaryRow(
                                    if (isArabic) "خصم الكوبون (${activeCoupon?.code})" else "Discount (${activeCoupon?.code})",
                                    "-${formatIqd(discount, isArabic)}",
                                    valueColor = SuccessEmerald
                                )
                            }
                            if (!meetsMinOrder) {
                                Surface(shape = RoundedCornerShape(12.dp), color = ErrorSoft) {
                                    Text(
                                        text = if (isArabic) "الحد الأدنى للطلب هو ${formatIqd(systemSettings.minOrderIqd, true)}"
                                        else "Minimum order is ${formatIqd(systemSettings.minOrderIqd, false)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ErrorCrimson,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            SummaryRow(
                                if (isArabic) "الإجمالي النهائي" else "Total",
                                formatIqd(total, isArabic),
                                bold = true,
                                valueColor = DeepRaspberry
                            )
                            Spacer(Modifier.height(6.dp))
                            RafifPrimaryButton(
                                text = if (isArabic) "إتمام الطلب • الدفع عند الاستلام" else "Proceed to Checkout • Cash on Delivery",
                                enabled = meetsMinOrder,
                                onClick = onCheckout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_button")
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(82.dp))
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    bold: Boolean = false,
    valueColor: Color = DeepPlum
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = if (bold) DeepPlum else MutedMauve
        )
        Text(
            value,
            style = if (bold) MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@Composable
fun CheckoutScreen(
    isArabic: Boolean,
    cartItems: List<CartItem>,
    addresses: List<Address>,
    defaultName: String,
    defaultPhone: String,
    coupons: List<Coupon>,
    selectedCouponCode: String,
    systemSettings: SystemSettings,
    isPlacingOrder: Boolean,
    onBack: () -> Unit,
    onSaveAddress: (Address) -> Unit,
    onPlaceOrder: (name: String, phone: String, addressText: String, deliveryZone: String, feeIqd: Long, onDone: (String) -> Unit) -> Unit,
    onTrackOrder: () -> Unit,
    onGoHome: () -> Unit
) {
    val zones = remember(systemSettings) { systemSettings.parseZoneFees() }
    var customerName by remember { mutableStateOf(defaultName.ifBlank { "عميلة رفيف" }) }
    var customerPhone by remember { mutableStateOf(defaultPhone.ifBlank { "07701234567" }) }
    var expressDelivery by remember { mutableStateOf(false) }
    var selectedZoneIndex by remember { mutableIntStateOf(0) }
    var selectedAddressIndex by remember { mutableIntStateOf(0) }
    var showAddAddress by remember { mutableStateOf(false) }
    var confirmedOrderNumber by remember { mutableStateOf<String?>(null) }

    val chosenZone = zones.getOrElse(selectedZoneIndex) { zones.first() }
    val subtotal = cartItems.sumOf { it.unitPriceIqd * it.quantity }
    val activeCoupon = coupons.firstOrNull {
        it.code.equals(selectedCouponCode, ignoreCase = true) && it.active && subtotal >= it.minOrderIqd
    }
    val discount = if (activeCoupon != null) (subtotal * activeCoupon.discountPercent) / 100L else 0L
    val deliveryFee = when {
        expressDelivery -> systemSettings.expressFeeIqd
        subtotal >= systemSettings.freeDeliveryThresholdIqd -> 0L
        else -> chosenZone.second
    }
    val total = (subtotal + deliveryFee - discount).coerceAtLeast(0L)

    val addressList = addresses.ifEmpty {
        listOf(
            Address(
                id = "default_mansour",
                label = if (isArabic) "المنزل" else "Home",
                city = if (isArabic) "بغداد" else "Baghdad",
                district = if (isArabic) "المنصور" else "Mansour",
                street = if (isArabic) "شارع 14 رمضان" else "14 Ramadan St",
                phone = customerPhone,
                primaryAddress = true
            )
        )
    }

    if (confirmedOrderNumber != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(IvoryPink)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(visible = true, enter = fadeIn() + scaleIn()) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = PureWhite,
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(CircleShape)
                                .background(SuccessSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(52.dp))
                        }
                        Text(
                            if (isArabic) "تم تأكيد طلبكِ بنجاح!" else "Order Confirmed!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepPlum,
                            textAlign = TextAlign.Center
                        )
                        Surface(shape = RoundedCornerShape(14.dp), color = SoftBlush) {
                            Text(
                                text = confirmedOrderNumber!!,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DeepRaspberry,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                            )
                        }
                        Text(
                            if (isArabic) "تم إرسال الطلب مباشرة إلى بوتيك رَفِيف وجارٍ تجهيزه لتعيين أقرب كابتن."
                            else "Sent directly to RAFIF Boutique & ready for Captain assignment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMauve,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        RafifPrimaryButton(
                            text = if (isArabic) "تتبّع الطلب مباشرة" else "Track Order Live",
                            onClick = onTrackOrder,
                            modifier = Modifier.fillMaxWidth()
                        )
                        RafifSecondaryButton(
                            text = if (isArabic) "العودة للرئيسية" else "Back to Home",
                            onClick = onGoHome,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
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
                Text(
                    if (isArabic) "إتمام الطلب" else "Checkout",
                    style = MaterialTheme.typography.headlineSmall,
                    color = DeepPlum
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .background(SoftBlush)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val step = 36f
                                var x = 0f
                                while (x < size.width) {
                                    drawLine(Color.White.copy(alpha = 0.7f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 2f)
                                    x += step
                                }
                                var y = 0f
                                while (y < size.height) {
                                    drawLine(Color.White.copy(alpha = 0.7f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                                    y += step
                                }
                                drawLine(
                                    color = DeepRaspberry,
                                    start = Offset(size.width * 0.2f, size.height * 0.7f),
                                    end = Offset(size.width * 0.75f, size.height * 0.35f),
                                    strokeWidth = 6f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = DeepRaspberry,
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Icon(
                                    Icons.Rounded.LocationOn,
                                    contentDescription = "Pin",
                                    tint = PureWhite,
                                    modifier = Modifier.padding(10.dp).size(26.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PureWhite.copy(alpha = 0.94f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .clickable { showAddAddress = true }
                            ) {
                                Text(
                                    if (isArabic) "+ عنوان جديد" else "+ New Address",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = DeepRaspberry,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(if (isArabic) "عنوان التوصيل" else "Delivery Address", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                            addressList.forEachIndexed { idx, addr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedAddressIndex = idx }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedAddressIndex == idx,
                                        onClick = { selectedAddressIndex = idx },
                                        colors = RadioButtonDefaults.colors(selectedColor = DeepRaspberry)
                                    )
                                    Column {
                                        Text("${addr.label} • ${addr.city}", style = MaterialTheme.typography.labelLarge, color = DeepPlum)
                                        Text("${addr.district}، ${addr.street}", style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Delivery Zone Selection
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isArabic) "نطاق التوصيل (العراق)" else "Delivery Zone (Iraq)", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(zones) { index, (zoneName, fee) ->
                                FilterChip(
                                    selected = selectedZoneIndex == index,
                                    onClick = { selectedZoneIndex = index },
                                    label = { Text("$zoneName • ${formatIqd(fee, isArabic)}") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepRaspberry,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (isArabic) "بيانات المستلمة" else "Recipient Details", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it },
                            label = { Text(if (isArabic) "الاسم الكامل" else "Full Name") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = customerPhone,
                            onValueChange = { customerPhone = it },
                            label = { Text(if (isArabic) "رقم الهاتف" else "Phone Number") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (isArabic) "طريقة التوصيل" else "Delivery Speed", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (!expressDelivery) SoftBlush else IvoryPink,
                                border = androidx.compose.foundation.BorderStroke(if (!expressDelivery) 1.5.dp else 1.dp, if (!expressDelivery) DeepRaspberry else SoftBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { expressDelivery = false }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = DeepRaspberry)
                                    Text(if (isArabic) "توصيل قياسي" else "Standard", style = MaterialTheme.typography.labelLarge, color = DeepPlum)
                                    Text(
                                        if (subtotal >= systemSettings.freeDeliveryThresholdIqd) (if (isArabic) "مجاني" else "Free")
                                        else formatIqd(chosenZone.second, isArabic),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedMauve
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (expressDelivery) SoftBlush else IvoryPink,
                                border = androidx.compose.foundation.BorderStroke(if (expressDelivery) 1.5.dp else 1.dp, if (expressDelivery) DeepRaspberry else SoftBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { expressDelivery = true }
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = HotPink)
                                    Text(if (isArabic) "سريع VIP" else "Express VIP", style = MaterialTheme.typography.labelLarge, color = DeepPlum)
                                    Text(formatIqd(systemSettings.expressFeeIqd, isArabic), style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SoftBlush),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, tint = DeepRaspberry)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(if (isArabic) "الدفع نقداً عند الاستلام" else "Cash on Delivery", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                            Text(if (isArabic) "ادفعي عند استلام طلبكِ مع فحص المنتج" else "Pay cash when your RAFIF box arrives", style = MaterialTheme.typography.bodySmall, color = MutedMauve)
                        }
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald)
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RosePink)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SummaryRow(if (isArabic) "المجموع الفرعي" else "Subtotal", formatIqd(subtotal, isArabic))
                        SummaryRow(if (isArabic) "التوصيل (${chosenZone.first})" else "Delivery", formatIqd(deliveryFee, isArabic))
                        if (discount > 0) SummaryRow(if (isArabic) "الخصم" else "Discount", "-${formatIqd(discount, isArabic)}", valueColor = SuccessEmerald)
                        SummaryRow(if (isArabic) "المبلغ النهائي" else "Final Total", formatIqd(total, isArabic), bold = true, valueColor = DeepRaspberry)
                        Spacer(Modifier.height(6.dp))
                        val chosenAddr = addressList.getOrElse(selectedAddressIndex) { addressList.first() }
                        RafifPrimaryButton(
                            text = if (isPlacingOrder) {
                                if (isArabic) "جارٍ تأكيد الطلب..." else "Confirming Order..."
                            } else {
                                if (isArabic) "تأكيد وإرسال الطلب" else "Confirm & Place Order"
                            },
                            enabled = !isPlacingOrder && cartItems.isNotEmpty() && subtotal >= systemSettings.minOrderIqd,
                            onClick = {
                                onPlaceOrder(
                                    customerName,
                                    customerPhone,
                                    "${chosenAddr.city}, ${chosenAddr.district}, ${chosenAddr.street}",
                                    chosenZone.first,
                                    deliveryFee
                                ) { number ->
                                    confirmedOrderNumber = number
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("confirm_order_button")
                        )
                    }
                }
            }
        }
    }

    if (showAddAddress) {
        var label by remember { mutableStateOf("") }
        var city by remember { mutableStateOf(if (isArabic) "بغداد" else "Baghdad") }
        var district by remember { mutableStateOf("") }
        var street by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddAddress = false },
            title = { Text(if (isArabic) "إضافة عنوان توصيل" else "Add Delivery Address") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(label, { label = it }, label = { Text(if (isArabic) "التسمية (المنزل / العمل)" else "Label (Home / Work)") })
                    OutlinedTextField(city, { city = it }, label = { Text(if (isArabic) "المدينة" else "City") })
                    OutlinedTextField(district, { district = it }, label = { Text(if (isArabic) "المنطقة" else "District") })
                    OutlinedTextField(street, { street = it }, label = { Text(if (isArabic) "الشارع / أقرب نقطة دالة" else "Street / Landmark") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveAddress(
                            Address(
                                label = label.ifBlank { "Home" },
                                city = city.ifBlank { "Baghdad" },
                                district = district.ifBlank { "Mansour" },
                                street = street.ifBlank { "Main St" },
                                phone = customerPhone
                            )
                        )
                        showAddAddress = false
                    }
                ) { Text(if (isArabic) "حفظ" else "Save", color = DeepRaspberry) }
            },
            dismissButton = {
                TextButton(onClick = { showAddAddress = false }) { Text(if (isArabic) "إلغاء" else "Cancel") }
            }
        )
    }
}
