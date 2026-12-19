package com.rafif.core.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafif.core.data.Category
import com.rafif.core.data.Product
import com.rafif.core.data.Review
import com.rafif.core.ui.components.RafifDiscountBadge
import com.rafif.core.ui.components.RafifEmptyState
import com.rafif.core.ui.components.RafifImage
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.components.RafifRatingPill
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
import com.rafif.core.ui.theme.SuccessEmerald
import com.rafif.core.ui.theme.SuccessSoft
import com.rafif.core.ui.theme.WarningAmber

@Composable
fun CategoriesScreen(
    isArabic: Boolean,
    categories: List<Category>,
    products: List<Product>,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleCats = categories.filter { it.visible }
    val parentCats = visibleCats.filter { it.parentId.isBlank() }
    val subCatsByParent = visibleCats.filter { it.parentId.isNotBlank() }.groupBy { it.parentId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(IvoryPink)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (isArabic) "جميع الأقسام (${visibleCats.size})" else "All Departments (${visibleCats.size})",
            style = MaterialTheme.typography.headlineMedium,
            color = DeepPlum
        )
        Text(
            text = if (isArabic) "أقسام رئيسية وفرعية تُدار مباشرة من تطبيق الإدارة" else "Main & sub-departments synced live from Admin",
            style = MaterialTheme.typography.bodySmall,
            color = MutedMauve
        )
        Spacer(Modifier.height(14.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            items(parentCats.ifEmpty { visibleCats }, key = { it.id }) { cat ->
                val subs = subCatsByParent[cat.id].orEmpty()
                val subIds = subs.map { it.id }.toSet()
                val count = products.count { it.categoryId == cat.id || subIds.contains(it.categoryId) }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = PureWhite,
                    shadowElevation = 2.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                    modifier = Modifier
                        .height(142.dp)
                        .rafifPressScale { onSelectCategory(cat.id) }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        RafifImage(
                            imageKey = cat.imageKey,
                            contentDescription = if (isArabic) cat.nameAr else cat.nameEn,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(DeepPlum.copy(alpha = 0.25f), DeepPlum.copy(alpha = 0.88f))
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(10.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                resolveCategoryIcon(cat.iconKey),
                                contentDescription = null,
                                tint = DeepRaspberry,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = if (isArabic) cat.nameAr else cat.nameEn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isArabic) {
                                    if (subs.isNotEmpty()) "$count منتجات • ${subs.size} أقسام فرعية" else "$count منتجات"
                                } else {
                                    if (subs.isNotEmpty()) "$count items • ${subs.size} sub" else "$count items"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = RosePink
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AllProductsSearchScreen(
    isArabic: Boolean,
    reducedMotion: Boolean,
    initialCategoryId: String?,
    categories: List<Category>,
    products: List<Product>,
    favoriteIds: Set<String>,
    comparedIds: Set<String>,
    onBack: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onOpenCompare: () -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleFavorite: (Product) -> Unit,
    onToggleCompare: (Product) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategoryId by remember(initialCategoryId) { mutableStateOf(initialCategoryId ?: "") }
    var sortMode by remember { mutableStateOf("POPULAR") }

    val suggestions = remember(isArabic) {
        if (isArabic) listOf("عباية", "عطر", "حقيبة", "فستان", "سيروم", "لؤلؤ")
        else listOf("Abaya", "Perfume", "Bag", "Dress", "Serum", "Pearl")
    }

    val childCategoryIds = remember(categories, selectedCategoryId) {
        if (selectedCategoryId.isBlank()) emptySet()
        else categories.filter { it.parentId == selectedCategoryId }.map { it.id }.toSet()
    }

    val filtered = remember(products, query, selectedCategoryId, childCategoryIds, sortMode) {
        products
            .filter { it.active }
            .filter {
                selectedCategoryId.isBlank() ||
                    it.categoryId == selectedCategoryId ||
                    childCategoryIds.contains(it.categoryId)
            }
            .filter {
                query.isBlank() ||
                    it.nameAr.contains(query, ignoreCase = true) ||
                    it.nameEn.contains(query, ignoreCase = true) ||
                    it.descriptionAr.contains(query, ignoreCase = true)
            }
            .let { list ->
                when (sortMode) {
                    "PRICE_LOW" -> list.sortedBy { it.priceIqd }
                    "PRICE_HIGH" -> list.sortedByDescending { it.priceIqd }
                    "RATING" -> list.sortedByDescending { it.rating }
                    else -> list.sortedByDescending { it.reviewCount }
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
        Surface(color = PureWhite, shadowElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepPlum)
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text(if (isArabic) "بحث ذكي في رفيف..." else "Smart search in RAFIF...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = DeepRaspberry) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("smart_search_input")
                    )
                    if (comparedIds.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepRaspberry,
                            modifier = Modifier.clickable(onClick = onOpenCompare)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.CompareArrows, contentDescription = "Compare", tint = PureWhite, modifier = Modifier.size(16.dp))
                                Text("${comparedIds.size}/3", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(suggestions) { s ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SoftBlush,
                            modifier = Modifier.clickable { query = s }
                        ) {
                            Text(
                                text = s,
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepRaspberry,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Icon(Icons.Rounded.FilterList, contentDescription = null, tint = DeepPlum, modifier = Modifier.size(18.dp))
                    }
                    val sorts = listOf(
                        "POPULAR" to (if (isArabic) "الأكثر طلباً" else "Popular"),
                        "PRICE_LOW" to (if (isArabic) "الأقل سعراً" else "Low Price"),
                        "PRICE_HIGH" to (if (isArabic) "الأعلى سعراً" else "High Price"),
                        "RATING" to (if (isArabic) "الأعلى تقييماً" else "Top Rated")
                    )
                    items(sorts) { (key, label) ->
                        FilterChip(
                            selected = sortMode == key,
                            onClick = { sortMode = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepRaspberry,
                                selectedLabelColor = PureWhite
                            )
                        )
                    }
                }
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategoryId.isBlank(),
                    onClick = { selectedCategoryId = "" },
                    label = { Text(if (isArabic) "الكل" else "All") }
                )
            }
            items(categories.filter { it.visible }, key = { it.id }) { cat ->
                FilterChip(
                    selected = selectedCategoryId == cat.id,
                    onClick = { selectedCategoryId = if (selectedCategoryId == cat.id) "" else cat.id },
                    label = { Text(if (isArabic) cat.nameAr else cat.nameEn) }
                )
            }
        }

        if (filtered.isEmpty()) {
            RafifEmptyState(
                icon = Icons.Rounded.Search,
                title = if (isArabic) "لا توجد نتائج مطابقة" else "No matching products",
                message = if (isArabic) "جرّبي البحث بكلمة أخرى أو تصفح كل الأقسام" else "Try another keyword or clear filters",
                actionLabel = if (isArabic) "إعادة ضبط البحث" else "Reset Filters",
                onAction = {
                    query = ""
                    selectedCategoryId = ""
                }
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 110.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { it.id }) { product ->
                    RafifProductCard(
                        product = product,
                        isFavorite = favoriteIds.contains(product.id),
                        isCompared = comparedIds.contains(product.id),
                        isArabic = isArabic,
                        reducedMotion = reducedMotion,
                        onClick = { onOpenProduct(product) },
                        onAddToCart = { onAddToCart(product) },
                        onToggleFavorite = { onToggleFavorite(product) },
                        onToggleCompare = { onToggleCompare(product) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductDetailScreen(
    product: Product,
    reviews: List<Review>,
    isFavorite: Boolean,
    isCompared: Boolean,
    isArabic: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleCompare: () -> Unit,
    onOpenCompare: () -> Unit,
    onAddToCart: (size: String, color: String, qty: Long) -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit
) {
    val gallery = product.galleryKeys.ifEmpty { listOf(product.imageKey) }
    val pagerState = rememberPagerState(pageCount = { gallery.size })
    var selectedSize by remember { mutableStateOf(product.sizes.firstOrNull() ?: "Standard") }
    var selectedColor by remember { mutableStateOf(product.colors.firstOrNull() ?: "#A71950") }
    var quantity by remember { mutableIntStateOf(1) }
    var showReviewDialog by remember { mutableStateOf(false) }
    val visibleReviews = remember(reviews) { reviews.filter { it.approved } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp)
                ) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        RafifImage(
                            imageKey = gallery[page],
                            contentDescription = if (isArabic) product.nameAr else product.nameEn,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBack) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.92f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = DeepPlum)
                            }
                        }
                        Row {
                            IconButton(onClick = onToggleCompare) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(if (isCompared) DeepRaspberry else PureWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.CompareArrows,
                                        contentDescription = "Compare",
                                        tint = if (isCompared) PureWhite else DeepPlum
                                    )
                                }
                            }
                            IconButton(onClick = onToggleFavorite) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(PureWhite.copy(alpha = 0.92f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (isFavorite) HotPink else DeepPlum
                                    )
                                }
                            }
                        }
                    }
                    if (product.discountPercent > 0) {
                        RafifDiscountBadge(
                            percent = product.discountPercent.toInt(),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(gallery.size) { i ->
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (pagerState.currentPage == i) 20.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (pagerState.currentPage == i) PureWhite else PureWhite.copy(alpha = 0.5f))
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    color = PureWhite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RafifRatingPill(product.rating, visibleReviews.size.coerceAtLeast(product.reviewCount.toInt()))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (isCompared) {
                                    TextButton(onClick = onOpenCompare) {
                                        Text(if (isArabic) "عرض المقارنة" else "View Compare", color = DeepRaspberry)
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (product.stock > 0) SuccessSoft else SoftBlush
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SuccessEmerald, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = if (product.stock > 0) {
                                                if (isArabic) "متوفر (${product.stock})" else "In Stock (${product.stock})"
                                            } else {
                                                if (isArabic) "نفذت الكمية" else "Out of Stock"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SuccessEmerald
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = if (isArabic) product.nameAr else product.nameEn,
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepPlum
                        )

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = formatIqd(product.priceIqd, isArabic),
                                style = MaterialTheme.typography.headlineLarge,
                                color = DeepRaspberry
                            )
                            if (product.originalPriceIqd > product.priceIqd) {
                                Text(
                                    text = formatIqd(product.originalPriceIqd, isArabic),
                                    style = MaterialTheme.typography.titleMedium.copy(textDecoration = TextDecoration.LineThrough),
                                    color = MutedMauve
                                )
                            }
                        }

                        Text(
                            text = if (isArabic) product.descriptionAr else product.descriptionEn,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MutedMauve
                        )

                        if (product.sizes.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isArabic) "المقاس / الحجم" else "Size / Variant", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(product.sizes) { sz ->
                                        val selected = sz == selectedSize
                                        val bg by animateColorAsState(if (selected) DeepRaspberry else SoftBlush, label = "sz_bg")
                                        Box(
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(bg)
                                                .clickable { selectedSize = sz }
                                                .padding(horizontal = 18.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(sz, style = MaterialTheme.typography.labelLarge, color = if (selected) PureWhite else DeepPlum)
                                        }
                                    }
                                }
                            }
                        }

                        if (product.colors.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(if (isArabic) "اللون" else "Color", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    product.colors.forEach { hex ->
                                        val parsed = try {
                                            Color(android.graphics.Color.parseColor(hex))
                                        } catch (_: Exception) {
                                            DeepRaspberry
                                        }
                                        val selected = hex == selectedColor
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = if (selected) 2.5.dp else 1.dp,
                                                    color = if (selected) DeepRaspberry else SoftBorder,
                                                    shape = CircleShape
                                                )
                                                .clickable { selectedColor = hex }
                                                .padding(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                                    .background(parsed)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (isArabic) "الكمية" else "Quantity", style = MaterialTheme.typography.titleMedium, color = DeepPlum)
                            Surface(shape = RoundedCornerShape(14.dp), color = SoftBlush) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { if (quantity > 1) quantity-- }) {
                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = DeepPlum)
                                    }
                                    Text("$quantity", style = MaterialTheme.typography.titleMedium, color = DeepPlum, modifier = Modifier.padding(horizontal = 10.dp))
                                    IconButton(onClick = { if (quantity < product.stock.coerceAtLeast(1L).coerceAtMost(20L)) quantity++ }) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = DeepPlum)
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = IvoryPink,
                            border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = DeepRaspberry)
                                Column {
                                    Text(
                                        if (isArabic) "توصيل سريع لكافة محافظات العراق" else "Fast delivery across all Iraq",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepPlum
                                    )
                                    Text(
                                        if (isArabic) "الدفع نقداً عند الاستلام • تغليف هدايا رفيف الفاخر" else "Cash on Delivery • Luxury RAFIF packaging",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedMauve
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isArabic) "التقييمات والمراجعات (${visibleReviews.size})" else "Reviews (${visibleReviews.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepPlum
                            )
                            TextButton(onClick = { showReviewDialog = true }) {
                                Text(if (isArabic) "+ أضيفي تقييماً" else "+ Write Review", color = DeepRaspberry)
                            }
                        }
                        if (visibleReviews.isEmpty()) {
                            Text(
                                if (isArabic) "كوني أول من يشارك تجربته مع هذا المنتج الفاخر." else "Be the first to review this luxury piece.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedMauve
                            )
                        } else {
                            visibleReviews.forEach { rev ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = IvoryPink,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(rev.userName, style = MaterialTheme.typography.labelLarge, color = DeepPlum)
                                            Row {
                                                repeat(rev.rating.toInt()) {
                                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                        }
                                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium, color = MutedMauve)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = PureWhite,
            shadowElevation = 14.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column {
                    Text(if (isArabic) "الإجمالي" else "Total", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                    Text(formatIqd(product.priceIqd * quantity, isArabic), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = DeepPlum)
                }
                RafifPrimaryButton(
                    text = if (product.stock > 0) (if (isArabic) "إضافة إلى السلة" else "Add to Bag") else (if (isArabic) "غير متوفر" else "Out of Stock"),
                    icon = Icons.Rounded.AddShoppingCart,
                    enabled = product.stock > 0,
                    onClick = { onAddToCart(selectedSize, selectedColor, quantity.toLong()) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_to_cart_detail_button")
                )
            }
        }
    }

    if (showReviewDialog) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text(if (isArabic) "أضيفي تقييمكِ" else "Write a Review") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) WarningAmber else SoftBorder
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text(if (isArabic) "رأيكِ في المنتج" else "Your experience") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (comment.isNotBlank()) {
                            onSubmitReview(rating, comment)
                            showReviewDialog = false
                        }
                    }
                ) { Text(if (isArabic) "إرسال" else "Submit", color = DeepRaspberry) }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text(if (isArabic) "إلغاء" else "Cancel")
                }
            }
        )
    }
}
