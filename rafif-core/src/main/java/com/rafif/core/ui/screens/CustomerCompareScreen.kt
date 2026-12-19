package com.rafif.core.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafif.core.data.Product
import com.rafif.core.ui.components.RafifEmptyState
import com.rafif.core.ui.components.RafifImage
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.components.RafifRatingPill
import com.rafif.core.ui.components.formatIqd
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import com.rafif.core.ui.theme.SuccessEmerald

@Composable
fun CustomerCompareScreen(
    isArabic: Boolean,
    comparedProducts: List<Product>,
    onBack: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onRemoveProduct: (String) -> Unit,
    onClearAll: () -> Unit,
    onAddToCart: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
        SimpleSubHeader(
            title = if (isArabic) "مقارنة المنتجات (${comparedProducts.size}/3)" else "Compare Products (${comparedProducts.size}/3)",
            onBack = onBack
        )
        if (comparedProducts.isEmpty()) {
            RafifEmptyState(
                icon = Icons.Rounded.CompareArrows,
                title = if (isArabic) "لا توجد منتجات للمقارنة" else "No products selected",
                message = if (isArabic) "اضغطي على أيقونة المقارنة في أي منتج لمقارنة السعر والتقييم والمقاسات" else "Tap the compare icon on any product to compare specs side-by-side",
                actionLabel = if (isArabic) "العودة للتسوق" else "Back to Shopping",
                onAction = onBack
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (isArabic) "اسحبي أفقياً للمقارنة التفصيلية" else "Scroll horizontally to compare",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedMauve
                        )
                        TextButton(onClick = onClearAll) {
                            Text(if (isArabic) "مسح الكل" else "Clear All", color = DeepRaspberry)
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        comparedProducts.forEach { product ->
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = PureWhite,
                                border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder),
                                shadowElevation = 3.dp,
                                modifier = Modifier.width(210.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box {
                                        RafifImage(
                                            imageKey = product.imageKey,
                                            contentDescription = if (isArabic) product.nameAr else product.nameEn,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { onOpenProduct(product) }
                                        )
                                        IconButton(
                                            onClick = { onRemoveProduct(product.id) },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(PureWhite.copy(alpha = 0.9f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = DeepPlum, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    Text(
                                        text = if (isArabic) product.nameAr else product.nameEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DeepPlum,
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    CompareSpecRow(
                                        label = if (isArabic) "السعر" else "Price",
                                        value = formatIqd(product.priceIqd, isArabic),
                                        highlight = true
                                    )
                                    CompareSpecRow(
                                        label = if (isArabic) "الخصم" else "Discount",
                                        value = if (product.discountPercent > 0) "-${product.discountPercent}%" else "—"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(if (isArabic) "التقييم" else "Rating", style = MaterialTheme.typography.labelSmall, color = MutedMauve)
                                        RafifRatingPill(product.rating, product.reviewCount.toInt())
                                    }
                                    CompareSpecRow(
                                        label = if (isArabic) "المخزون" else "Stock",
                                        value = if (product.stock > 0) "${product.stock}" else (if (isArabic) "نفذ" else "Out")
                                    )
                                    CompareSpecRow(
                                        label = if (isArabic) "المقاسات" else "Sizes",
                                        value = product.sizes.joinToString(", ").ifBlank { "Standard" }
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    RafifPrimaryButton(
                                        text = if (isArabic) "أضيفي للسلة" else "Add to Bag",
                                        icon = Icons.Rounded.AddShoppingCart,
                                        enabled = product.stock > 0,
                                        onClick = { onAddToCart(product) },
                                        height = 48.dp,
                                        modifier = Modifier.fillMaxWidth()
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
private fun CompareSpecRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SoftBlush, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedMauve)
        Text(
            value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = if (highlight) DeepRaspberry else DeepPlum,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
