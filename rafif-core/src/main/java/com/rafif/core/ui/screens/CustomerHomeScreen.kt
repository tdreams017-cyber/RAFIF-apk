package com.rafif.core.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafif.core.data.AppRole
import com.rafif.core.data.Banner
import com.rafif.core.data.Category
import com.rafif.core.data.Coupon
import com.rafif.core.data.Product
import com.rafif.core.ui.components.LogoVariant
import com.rafif.core.ui.components.RafifBrandLockup
import com.rafif.core.ui.components.RafifDiscountBadge
import com.rafif.core.ui.components.RafifImage
import com.rafif.core.ui.components.RafifRatingPill
import com.rafif.core.ui.components.RafifReveal
import com.rafif.core.ui.components.RafifRoleSwitcher
import com.rafif.core.ui.components.RafifSectionHeader
import com.rafif.core.ui.components.formatIqd
import com.rafif.core.ui.components.rafifPressScale
import com.rafif.core.ui.components.resolveCategoryIcon
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder

@Composable
fun CustomerHomeScreen(
    isArabic: Boolean,
    reducedMotion: Boolean,
    showRoleSwitcher: Boolean,
    currentRole: AppRole,
    banners: List<Banner>,
    categories: List<Category>,
    products: List<Product>,
    coupons: List<Coupon>,
    favoriteIds: Set<String>,
    comparedIds: Set<String>,
    recentlyViewed: List<Product>,
    unreadNotifications: Int,
    onSelectRole: (AppRole) -> Unit,
    onToggleLang: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenCategory: (String) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenAllProducts: () -> Unit,
    onOpenOffers: () -> Unit,
    onOpenCompare: () -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (Product) -> Unit,
    onApplyCoupon: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBanners = banners.filter { it.active }.ifEmpty { banners }
    val bestSellers = products.filter { it.tag == "BEST_SELLER" && it.active }.ifEmpty { products.take(4) }
    val newArrivals = products.filter { it.tag == "NEW_ARRIVAL" && it.active }.ifEmpty { products.reversed().take(4) }
    val rafifPicks = products.filter { it.tag == "RAFIF_PICK" && it.active }.ifEmpty { products.take(4) }
    val dailyDeals = products.filter { it.tag == "DAILY_DEAL" && it.active }.ifEmpty { products.filter { it.discountPercent >= 15 } }
    val recommendedForYou = remember(products, favoriteIds, recentlyViewed) {
        val affinityCategories = (recentlyViewed.map { it.categoryId } +
            products.filter { favoriteIds.contains(it.id) }.map { it.categoryId }).toSet()
        val matched = if (affinityCategories.isNotEmpty()) {
            products.filter { it.active && affinityCategories.contains(it.categoryId) }
        } else {
            emptyList()
        }
        (matched + products.filter { it.active }.sortedByDescending { it.rating }).distinctBy { it.id }.take(6)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Branded Top Bar + Optional Role Switcher + Search
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(PureWhite, SoftBlush.copy(alpha = 0.45f), IvoryPink))
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RafifBrandLockup(variant = LogoVariant.DARK, compact = true, showTagline = true)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (comparedIds.isNotEmpty()) {
                            IconButton(onClick = onOpenCompare, modifier = Modifier.testTag("home_compare_button")) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = DeepRaspberry) {
                                            Text("${comparedIds.size}", color = PureWhite)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.CompareArrows, contentDescription = "Compare", tint = DeepPlum)
                                }
                            }
                        }
                        IconButton(onClick = onToggleLang, modifier = Modifier.testTag("lang_toggle_home")) {
                            Icon(Icons.Rounded.Language, contentDescription = "Language", tint = DeepPlum)
                        }
                        IconButton(onClick = onOpenNotifications, modifier = Modifier.testTag("notifications_button")) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifications > 0) {
                                        Badge(containerColor = HotPink) {
                                            Text("$unreadNotifications", color = PureWhite)
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Notifications, contentDescription = "Notifications", tint = DeepPlum)
                            }
                        }
                    }
                }

                if (showRoleSwitcher) {
                    RafifRoleSwitcher(
                        currentRole = currentRole,
                        isArabic = isArabic,
                        onSelectRole = onSelectRole
                    )
                }

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = DeepRaspberry)
                        Text(
                            text = if (isArabic) "ابحثي عن فستان، عطر، حقيبة أو ماركة..." else "Search dresses, perfumes, bags...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedMauve,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Hero Banner Carousel
        item {
            RafifReveal(reducedMotion = reducedMotion) {
                val pagerState = rememberPagerState(pageCount = { activeBanners.size.coerceAtLeast(1) })
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp
                    ) { index ->
                        val banner = activeBanners[index]
                        val pageOffset = (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(198.dp)
                                .rafifPressScale(reducedMotion = reducedMotion) {
                                    if (banner.targetCategoryId.isNotBlank()) onOpenCategory(banner.targetCategoryId)
                                    else onOpenAllProducts()
                                }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                RafifImage(
                                    imageKey = banner.imageKey,
                                    contentDescription = if (isArabic) banner.titleAr else banner.titleEn,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer {
                                            if (!reducedMotion) {
                                                translationX = pageOffset * 40f
                                                scaleX = 1.08f
                                                scaleY = 1.08f
                                            }
                                        }
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    DeepPlum.copy(alpha = 0.85f),
                                                    DeepRaspberry.copy(alpha = 0.50f),
                                                    Color.Transparent
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(22.dp)
                                        .fillMaxWidth(0.75f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(50), color = HotPink) {
                                        Text(
                                            text = if (isArabic) "عرض حصري" else "EXCLUSIVE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = if (isArabic) banner.titleAr else banner.titleEn,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = PureWhite,
                                        maxLines = 2
                                    )
                                    Text(
                                        text = if (isArabic) banner.subtitleAr else banner.subtitleEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftBlush,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(activeBanners.size) { i ->
                            val selected = pagerState.currentPage == i
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (selected) 22.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) DeepRaspberry else RosePink)
                            )
                        }
                    }
                }
            }
        }

        // 3. Exclusive Coupon Strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(coupons.filter { it.active }) { coupon ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DeepPlum,
                        modifier = Modifier.rafifPressScale(reducedMotion = reducedMotion) {
                            onApplyCoupon(coupon.code)
                        }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.ConfirmationNumber, contentDescription = null, tint = RosePink, modifier = Modifier.size(18.dp))
                            Column {
                                Text(
                                    text = "${coupon.code} • -${coupon.discountPercent}%",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = PureWhite
                                )
                                Text(
                                    text = if (isArabic) coupon.titleAr else coupon.titleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RosePink
                                )
                            }
                        }
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SoftBlush,
                        border = androidx.compose.foundation.BorderStroke(1.dp, HotPink.copy(alpha = 0.4f)),
                        modifier = Modifier.rafifPressScale(reducedMotion = reducedMotion, onClick = onOpenOffers)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isArabic) "كل العروض ←" else "All Offers →",
                                style = MaterialTheme.typography.labelLarge,
                                color = DeepRaspberry
                            )
                        }
                    }
                }
            }
        }

        // 4. Circular Categories Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                RafifSectionHeader(
                    title = if (isArabic) "تسوقي حسب القسم" else "Shop by Category",
                    subtitle = if (isArabic) "${categories.size} قسماً نسائياً متكاملاً" else "${categories.size} curated departments",
                    actionLabel = if (isArabic) "عرض الكل" else "See All",
                    onAction = onOpenCategories,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categories.filter { it.visible }.take(12), key = { it.id }) { cat ->
                        Column(
                            modifier = Modifier
                                .width(76.dp)
                                .clickable { onOpenCategory(cat.id) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite)
                                    .border(1.5.dp, RosePink, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(SoftBlush),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = resolveCategoryIcon(cat.iconKey),
                                        contentDescription = if (isArabic) cat.nameAr else cat.nameEn,
                                        tint = DeepRaspberry,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isArabic) cat.nameAr else cat.nameEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepPlum,
                                maxLines = 2,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Recommended for You (Personalized)
        item {
            ProductHorizontalSection(
                title = if (isArabic) "مختارات خصيصاً لكِ" else "Recommended for You",
                subtitle = if (isArabic) "بناءً على ذوقكِ وتصفحكِ" else "Tailored to your style & browsing",
                products = recommendedForYou,
                favoriteIds = favoriteIds,
                comparedIds = comparedIds,
                isArabic = isArabic,
                reducedMotion = reducedMotion,
                onSeeAll = onOpenAllProducts,
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 6. Best Sellers
        item {
            ProductHorizontalSection(
                title = if (isArabic) "الأكثر مبيعاً" else "Best Sellers",
                subtitle = if (isArabic) "اختيارات زبونات رفيف المفضلة" else "Most loved by RAFIF women",
                products = bestSellers,
                favoriteIds = favoriteIds,
                comparedIds = comparedIds,
                isArabic = isArabic,
                reducedMotion = reducedMotion,
                onSeeAll = onOpenAllProducts,
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 7. Rafif Picks
        item {
            ProductHorizontalSection(
                title = if (isArabic) "اختيارات رَفِيف" else "RAFIF Picks",
                subtitle = if (isArabic) "قطع فاخرة مختارة بعناية" else "Handpicked luxury signatures",
                products = rafifPicks,
                favoriteIds = favoriteIds,
                comparedIds = comparedIds,
                isArabic = isArabic,
                reducedMotion = reducedMotion,
                onSeeAll = onOpenAllProducts,
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 8. New Arrivals
        item {
            ProductHorizontalSection(
                title = if (isArabic) "وصل حديثاً" else "New Arrivals",
                subtitle = if (isArabic) "أحدث صيحات الموسم" else "Fresh seasonal drops",
                products = newArrivals,
                favoriteIds = favoriteIds,
                comparedIds = comparedIds,
                isArabic = isArabic,
                reducedMotion = reducedMotion,
                onSeeAll = onOpenAllProducts,
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 9. Daily Deals
        item {
            ProductHorizontalSection(
                title = if (isArabic) "العروض اليومية" else "Daily Deals",
                subtitle = if (isArabic) "تخفيضات لفترة محدودة" else "Limited-time savings",
                products = dailyDeals,
                favoriteIds = favoriteIds,
                comparedIds = comparedIds,
                isArabic = isArabic,
                reducedMotion = reducedMotion,
                onSeeAll = onOpenOffers,
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
                onToggleCompare = onToggleCompare
            )
        }

        // 10. Recently Viewed
        if (recentlyViewed.isNotEmpty()) {
            item {
                ProductHorizontalSection(
                    title = if (isArabic) "شاهدتِها مؤخراً" else "Recently Viewed",
                    subtitle = null,
                    products = recentlyViewed,
                    favoriteIds = favoriteIds,
                    comparedIds = comparedIds,
                    isArabic = isArabic,
                    reducedMotion = reducedMotion,
                    onSeeAll = onOpenAllProducts,
                    onOpenProduct = onOpenProduct,
                    onAddToCart = onAddToCart,
                    onToggleFavorite = onToggleFavorite,
                    onToggleCompare = onToggleCompare
                )
            }
        }
    }
}

@Composable
private fun ProductHorizontalSection(
    title: String,
    subtitle: String?,
    products: List<Product>,
    favoriteIds: Set<String>,
    comparedIds: Set<String>,
    isArabic: Boolean,
    reducedMotion: Boolean,
    onSeeAll: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (Product) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        RafifSectionHeader(
            title = title,
            subtitle = subtitle,
            actionLabel = if (isArabic) "الكل" else "All",
            onAction = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(products, key = { it.id }) { product ->
                RafifProductCard(
                    product = product,
                    isFavorite = favoriteIds.contains(product.id),
                    isCompared = comparedIds.contains(product.id),
                    isArabic = isArabic,
                    reducedMotion = reducedMotion,
                    onClick = { onOpenProduct(product) },
                    onAddToCart = { onAddToCart(product) },
                    onToggleFavorite = { onToggleFavorite(product) },
                    onToggleCompare = { onToggleCompare(product) },
                    modifier = Modifier.width(178.dp)
                )
            }
        }
    }
}

@Composable
fun RafifProductCard(
    product: Product,
    isFavorite: Boolean,
    isArabic: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    isCompared: Boolean = false,
    onToggleCompare: (() -> Unit)? = null
) {
    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite && !reducedMotion) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "heart_scale"
    )

    Surface(
        modifier = modifier
            .rafifPressScale(reducedMotion = reducedMotion, onClick = onClick)
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        shadowElevation = 3.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder.copy(alpha = 0.7f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(SoftBlush)
            ) {
                RafifImage(
                    imageKey = product.imageKey,
                    contentDescription = if (isArabic) product.nameAr else product.nameEn,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (product.discountPercent > 0) {
                    RafifDiscountBadge(
                        percent = product.discountPercent.toInt(),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .graphicsLayer {
                            scaleX = heartScale
                            scaleY = heartScale
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.92f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) HotPink else DeepPlum,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                if (onToggleCompare != null) {
                    IconButton(
                        onClick = onToggleCompare,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(if (isCompared) DeepRaspberry else PureWhite.copy(alpha = 0.90f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CompareArrows,
                                contentDescription = "Compare",
                                tint = if (isCompared) PureWhite else DeepPlum,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                RafifRatingPill(
                    rating = product.rating,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (isArabic) product.nameAr else product.nameEn,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = DeepPlum,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = formatIqd(product.priceIqd, isArabic),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                            color = DeepRaspberry,
                            maxLines = 1
                        )
                        if (product.originalPriceIqd > product.priceIqd) {
                            Text(
                                text = formatIqd(product.originalPriceIqd, isArabic),
                                style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                                color = MutedMauve,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(onClick = onAddToCart) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(DeepRaspberry),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.AddShoppingCart,
                                contentDescription = "Add to bag",
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
