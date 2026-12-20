package com.rafif.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import com.rafif.core.R
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.RoseGold
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.SoftBorder
import java.text.SimpleDateFormat
import java.util.Locale

data class ForegroundAlertBannerData(
    val id: String,
    val title: String,
    val body: String,
    val category: String = "SYSTEM",
    val isAdminAlert: Boolean = false
)

fun rafifNotifCategoryVisual(category: String, isArabic: Boolean): Pair<ImageVector, String> =
    when (category.uppercase()) {
        "ORDER", "NEW_ORDER" -> Icons.Rounded.ReceiptLong to (if (isArabic) "طلب" else "Order")
        "DELIVERY", "DELIVERY_FAILED" -> Icons.Rounded.LocalShipping to (if (isArabic) "توصيل" else "Delivery")
        "PROMO" -> Icons.Rounded.ConfirmationNumber to (if (isArabic) "عرض خاص" else "Exclusive")
        "STAFF", "CAPTAIN_SIGNUP" -> Icons.Rounded.VerifiedUser to (if (isArabic) "إدارة" else "Team")
        "ALERT", "NEW_COMPLAINT", "LOW_STOCK" -> Icons.Rounded.NotificationsActive to (if (isArabic) "تنبيه" else "Priority")
        else -> Icons.Rounded.AutoAwesome to (if (isArabic) "رَفِيف" else "RAFIF")
    }

fun formatRafifNotifTime(ts: Timestamp?, isArabic: Boolean): String {
    val date = ts?.toDate() ?: return if (isArabic) "الآن" else "Just now"
    val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
    return SimpleDateFormat("hh:mm a • dd MMM", locale).format(date)
}

@Composable
fun RafifForegroundAlertBanner(
    banner: ForegroundAlertBannerData?,
    isArabic: Boolean,
    onTapReadAndOpen: (ForegroundAlertBannerData) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = banner != null,
        enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
        modifier = modifier
    ) {
        if (banner != null) {
            val (catIcon, catLabel) = rafifNotifCategoryVisual(banner.category, isArabic)
            val cleanTitle = if (banner.isAdminAlert) banner.title else sanitizeBrandTextForCustomer(banner.title)
            val cleanBody = if (banner.isAdminAlert) banner.body else sanitizeBrandTextForCustomer(banner.body)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .clickable { onTapReadAndOpen(banner) }
                    .testTag("foreground_notif_banner"),
                shape = RoundedCornerShape(24.dp),
                color = DeepPlum,
                border = BorderStroke(1.dp, RosePink.copy(alpha = 0.5f)),
                shadowElevation = 14.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(DeepPlum, DeepRaspberry.copy(alpha = 0.92f))
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DeepPlum,
                            border = BorderStroke(1.5.dp, RoseGold.copy(alpha = 0.85f)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_rafif_icon),
                                contentDescription = if (isArabic) "شعار رَفِيف" else "RAFIF",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.clip(RoundedCornerShape(14.dp))
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isArabic) "رَفِيف • RAFIF" else "RAFIF",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RosePink
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite.copy(alpha = 0.16f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = catIcon,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Text(
                                            text = catLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                            Text(
                                text = cleanTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cleanBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftBlush,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("dismiss_foreground_banner_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = if (isArabic) "إغلاق" else "Dismiss",
                                    tint = PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RafifLuxuryNotificationCard(
    id: String,
    title: String,
    body: String,
    category: String,
    timestamp: Timestamp?,
    isArabic: Boolean,
    isCustomerAudience: Boolean,
    onReadAndDelete: () -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "notif_item"
) {
    val (catIcon, catLabel) = rafifNotifCategoryVisual(category, isArabic)
    val cleanTitle = if (isCustomerAudience) sanitizeBrandTextForCustomer(title) else title
    val cleanBody = if (isCustomerAudience) sanitizeBrandTextForCustomer(body) else body
    val formattedTime = formatRafifNotifTime(timestamp, isArabic)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PureWhite,
        border = BorderStroke(1.dp, RosePink.copy(alpha = 0.75f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onReadAndDelete)
            .testTag("${testTagPrefix}_$id")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top signature rose-raspberry hairline accent
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(DeepRaspberry, HotPink, RoseGold)
                        )
                    )
            )
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepPlum,
                        border = BorderStroke(1.dp, RoseGold.copy(alpha = 0.65f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_rafif_icon),
                            contentDescription = "RAFIF",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.clip(RoundedCornerShape(14.dp))
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = DeepRaspberry,
                        border = BorderStroke(1.5.dp, PureWhite),
                        modifier = Modifier.size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = catIcon,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = DeepPlum
                            ) {
                                Text(
                                    text = if (isArabic) "رَفِيف • RAFIF" else "RAFIF",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SoftBlush
                            ) {
                                Text(
                                    text = catLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = DeepRaspberry,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedMauve
                        )
                    }

                    Text(
                        text = cleanTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DeepPlum
                    )
                    Text(
                        text = cleanBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedMauve
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = IvoryPink,
                            border = BorderStroke(1.dp, SoftBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = null,
                                    tint = DeepRaspberry,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = if (isArabic) "قراءة وحذف تلقائي" else "Read & Auto-Clear",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = DeepRaspberry
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
