package com.rafif.core.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalMall
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rafif.core.R
import com.rafif.core.data.AppRole
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import com.rafif.core.ui.theme.WarningAmber
import java.text.NumberFormat
import java.util.Locale

fun formatIqd(amount: Long, isArabic: Boolean): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount)
    return if (isArabic) "$formatted د.ع" else "$formatted IQD"
}

fun resolveRafifImage(imageKey: String): Int = when (imageKey.lowercase()) {
    "hero", "banner", "banner_main" -> R.drawable.img_hero_banner
    "fashion", "dresses", "abayas", "clothing", "bridal", "sleepwear", "activewear" -> R.drawable.img_cat_fashion
    "beauty", "perfume", "skincare", "haircare", "cosmetics", "personal_care" -> R.drawable.img_cat_beauty
    "accessories", "bags", "shoes", "jewelry", "watches", "sunglasses", "gifts" -> R.drawable.img_cat_accessories
    "icon", "logo", "rafif" -> R.drawable.img_rafif_icon
    else -> R.drawable.img_hero_banner
}

fun resolveCategoryIcon(iconKey: String): ImageVector = when (iconKey.lowercase()) {
    "checkroom" -> Icons.Rounded.Checkroom
    "auto_awesome" -> Icons.Rounded.AutoAwesome
    "shopping_bag" -> Icons.Rounded.ShoppingBag
    "diamond" -> Icons.Rounded.Diamond
    "watch" -> Icons.Rounded.Watch
    "face" -> Icons.Rounded.Face
    "spa" -> Icons.Rounded.Spa
    "local_florist" -> Icons.Rounded.LocalFlorist
    "fragrance" -> Icons.Rounded.AutoAwesome
    "favorite" -> Icons.Rounded.Favorite
    "nightlight" -> Icons.Rounded.NightlightRound
    "directions_run" -> Icons.Rounded.DirectionsRun
    "bridal" -> Icons.Rounded.Diamond
    "child_care" -> Icons.Rounded.ChildCare
    "card_giftcard" -> Icons.Rounded.CardGiftcard
    "edit" -> Icons.Rounded.Edit
    "headphones" -> Icons.Rounded.Headphones
    "home" -> Icons.Rounded.Home
    "local_mall" -> Icons.Rounded.LocalMall
    "wb_sunny" -> Icons.Rounded.WbSunny
    "backpack" -> Icons.Rounded.Backpack
    else -> Icons.Rounded.LocalMall
}

@Composable
fun RafifImage(
    imageKey: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    when {
        imageKey.startsWith("data:image", ignoreCase = true) -> {
            val decoded = remember(imageKey) {
                try {
                    val payload = imageKey.substringAfter("base64,", "")
                    if (payload.isBlank()) null
                    else {
                        val bytes = Base64.decode(payload, Base64.DEFAULT)
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (decoded != null) {
                Image(
                    bitmap = decoded,
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale
                )
            } else {
                Image(
                    painter = painterResource(id = resolveRafifImage(imageKey)),
                    contentDescription = contentDescription,
                    modifier = modifier,
                    contentScale = contentScale
                )
            }
        }
        imageKey.startsWith("http://", ignoreCase = true) || imageKey.startsWith("https://", ignoreCase = true) -> {
            AsyncImage(
                model = imageKey,
                contentDescription = contentDescription,
                placeholder = painterResource(id = R.drawable.img_hero_banner),
                error = painterResource(id = R.drawable.img_hero_banner),
                modifier = modifier,
                contentScale = contentScale
            )
        }
        else -> {
            Image(
                painter = painterResource(id = resolveRafifImage(imageKey)),
                contentDescription = contentDescription,
                modifier = modifier,
                contentScale = contentScale
            )
        }
    }
}

@Composable
fun RafifPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    height: Dp = 52.dp
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(height),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DeepRaspberry,
            contentColor = PureWhite,
            disabledContainerColor = RosePink,
            disabledContentColor = PureWhite
        ),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RafifSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepRaspberry),
        border = androidx.compose.foundation.BorderStroke(1.2.dp, DeepRaspberry.copy(alpha = 0.5f))
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun RafifDiscountBadge(percent: Int, modifier: Modifier = Modifier) {
    if (percent <= 0) return
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = HotPink
    ) {
        Text(
            text = "-$percent%",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun RafifRatingPill(rating: Double, reviewCount: Int? = null, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = IvoryPink,
        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                Icons.Rounded.Star,
                contentDescription = null,
                tint = WarningAmber,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = String.format(Locale.US, "%.1f", rating),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = DeepPlum
            )
            if (reviewCount != null) {
                Text(
                    text = "($reviewCount)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedMauve
                )
            }
        }
    }
}

@Composable
fun RafifSectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = DeepPlum,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedMauve,
                    maxLines = 1
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = DeepRaspberry
                )
            }
        }
    }
}

/**
 * Compact 3-App Ecosystem Switcher allowing seamless navigation between
 * Customer (الزبونة), Admin (الإدارة), and Captain (الكابتن).
 */
@Composable
fun RafifRoleSwitcher(
    currentRole: AppRole,
    isArabic: Boolean,
    onSelectRole: (AppRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SoftBlush.copy(alpha = 0.8f),
        border = androidx.compose.foundation.BorderStroke(1.dp, RosePink)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AppRole.entries.forEach { role ->
                val selected = role == currentRole
                val bg by animateColorAsState(
                    if (selected) DeepRaspberry else Color.Transparent,
                    tween(220),
                    label = "role_bg"
                )
                val fg by animateColorAsState(
                    if (selected) PureWhite else DeepPlum,
                    tween(220),
                    label = "role_fg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable { onSelectRole(role) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isArabic) role.labelAr else role.labelEn,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun RafifEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(RosePink.copy(alpha = 0.65f), SoftBlush))),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = DeepRaspberry, modifier = Modifier.size(34.dp))
        }
        Text(title, style = MaterialTheme.typography.titleLarge, color = DeepPlum)
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedMauve,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            RafifPrimaryButton(text = actionLabel, onClick = onAction)
        }
    }
}
