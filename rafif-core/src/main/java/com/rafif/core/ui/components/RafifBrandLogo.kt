package com.rafif.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafif.core.R
import com.rafif.core.ui.theme.AlexandriaFont
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.ManropeFont
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import com.rafif.core.ui.theme.TextCharcoal

enum class LogoVariant { LIGHT, DARK, MONO_DARK, MONO_LIGHT }

/**
 * Custom sculptural R-petal vector monogram for RAFIF | رَفِيف.
 * Usable across packaging, invoices, monochrome stamps, and headers.
 */
@Composable
fun RafifMonogramMark(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    variant: LogoVariant = LogoVariant.DARK
) {
    val strokeBrush = when (variant) {
        LogoVariant.LIGHT -> Brush.linearGradient(listOf(PureWhite, RosePink, HotPink))
        LogoVariant.DARK -> Brush.linearGradient(listOf(DeepRaspberry, HotPink, DeepPlum))
        LogoVariant.MONO_DARK -> Brush.linearGradient(listOf(TextCharcoal, TextCharcoal))
        LogoVariant.MONO_LIGHT -> Brush.linearGradient(listOf(PureWhite, PureWhite))
    }
    val petalFill = when (variant) {
        LogoVariant.LIGHT -> RosePink.copy(alpha = 0.28f)
        LogoVariant.DARK -> HotPink.copy(alpha = 0.16f)
        LogoVariant.MONO_DARK -> Color.Transparent
        LogoVariant.MONO_LIGHT -> Color.Transparent
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.09f

        // Abstract silk petal looping behind the R stem
        val petal = Path().apply {
            moveTo(w * 0.24f, h * 0.80f)
            cubicTo(w * 0.08f, h * 0.56f, w * 0.18f, h * 0.18f, w * 0.52f, h * 0.18f)
            cubicTo(w * 0.84f, h * 0.18f, w * 0.86f, h * 0.52f, w * 0.52f, h * 0.54f)
            cubicTo(w * 0.34f, h * 0.55f, w * 0.28f, h * 0.66f, w * 0.24f, h * 0.80f)
            close()
        }
        drawPath(petal, color = petalFill)

        // Vertical couture stem
        val stem = Path().apply {
            moveTo(w * 0.28f, h * 0.84f)
            cubicTo(w * 0.28f, h * 0.52f, w * 0.28f, h * 0.30f, w * 0.30f, h * 0.18f)
        }
        drawPath(stem, brush = strokeBrush, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Sculptural ribbon bowl of R
        val bowl = Path().apply {
            moveTo(w * 0.22f, h * 0.22f)
            cubicTo(w * 0.52f, h * 0.12f, w * 0.82f, h * 0.18f, w * 0.78f, h * 0.40f)
            cubicTo(w * 0.75f, h * 0.56f, w * 0.50f, h * 0.55f, w * 0.32f, h * 0.52f)
        }
        drawPath(bowl, brush = strokeBrush, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Sweeping floral leg of R
        val leg = Path().apply {
            moveTo(w * 0.48f, h * 0.54f)
            cubicTo(w * 0.66f, h * 0.60f, w * 0.72f, h * 0.78f, w * 0.84f, h * 0.84f)
        }
        drawPath(leg, brush = strokeBrush, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Tiny gem accent dot at upper petal apex
        drawCircle(
            brush = strokeBrush,
            radius = w * 0.048f,
            center = Offset(w * 0.55f, h * 0.36f)
        )
    }
}

/**
 * Generated emblem avatar suitable for splash, app icon previews, and packaging seals.
 */
@Composable
fun RafifEmblemBadge(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp)
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(DeepPlum)
            .border(1.dp, RosePink.copy(alpha = 0.45f), shape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_rafif_icon),
            contentDescription = stringResource(R.string.cd_brand_logo),
            modifier = Modifier.size(size),
            contentScale = ContentScale.Crop
        )
    }
}

/**
 * Combined Arabic + English luxury wordmark lockup.
 */
@Composable
fun RafifBrandLockup(
    modifier: Modifier = Modifier,
    variant: LogoVariant = LogoVariant.DARK,
    showTagline: Boolean = false,
    compact: Boolean = false
) {
    val primaryColor = when (variant) {
        LogoVariant.LIGHT -> PureWhite
        LogoVariant.DARK -> DeepPlum
        LogoVariant.MONO_DARK -> TextCharcoal
        LogoVariant.MONO_LIGHT -> PureWhite
    }
    val accentColor = when (variant) {
        LogoVariant.LIGHT -> RosePink
        LogoVariant.DARK -> DeepRaspberry
        LogoVariant.MONO_DARK -> TextCharcoal.copy(alpha = 0.7f)
        LogoVariant.MONO_LIGHT -> PureWhite.copy(alpha = 0.8f)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp)
    ) {
        RafifMonogramMark(size = if (compact) 32.dp else 44.dp, variant = variant)
        Column(verticalArrangement = Arrangement.Center) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "RAFIF",
                    fontFamily = ManropeFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 17.sp else 22.sp,
                    letterSpacing = if (compact) 2.5.sp else 3.5.sp,
                    color = primaryColor
                )
                Text(
                    text = "|",
                    color = accentColor.copy(alpha = 0.5f),
                    fontSize = if (compact) 14.sp else 18.sp
                )
                Text(
                    text = "رَفِيف",
                    fontFamily = AlexandriaFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 15.sp else 20.sp,
                    color = accentColor
                )
            }
            if (showTagline) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = "Her World. Her Style.",
                    fontFamily = ManropeFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = accentColor.copy(alpha = 0.85f)
                )
            }
        }
    }
}

/**
 * Packaging / Invoice Brand Seal preview card for the Brand Identity Showcase.
 */
@Composable
fun RafifBrandIdentityShowcase(
    isArabic: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (isArabic) "هوية وشعارات رَفِيف" else "RAFIF Signature Identity",
            style = MaterialTheme.typography.titleLarge,
            color = DeepPlum
        )
        // Dark Luxury Packaging Version
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = DeepPlum,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RafifEmblemBadge(size = 64.dp, shape = CircleShape)
                RafifBrandLockup(variant = LogoVariant.LIGHT, showTagline = true)
                Text(
                    text = if (isArabic) "نسخة التغليف الداكنة وأكياس التسوق" else "Dark Packaging & Shopping Bag Seal",
                    style = MaterialTheme.typography.labelSmall,
                    color = RosePink
                )
            }
        }
        // Light & Monochrome Versions
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = PureWhite,
                tonalElevation = 1.dp,
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RafifMonogramMark(size = 38.dp, variant = LogoVariant.DARK)
                    Text("RAFIF", fontFamily = ManropeFont, fontWeight = FontWeight.Bold, letterSpacing = 2.sp, fontSize = 13.sp, color = DeepPlum)
                    Text(if (isArabic) "النسخة الفاتحة" else "Boutique Seal", style = MaterialTheme.typography.labelSmall, color = DeepRaspberry)
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = SoftBlush
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RafifMonogramMark(size = 38.dp, variant = LogoVariant.MONO_DARK)
                    Text("رَفِيف", fontFamily = AlexandriaFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextCharcoal)
                    Text(if (isArabic) "أحادية للفواتير" else "Invoice Mono", style = MaterialTheme.typography.labelSmall, color = TextCharcoal.copy(alpha = 0.7f))
                }
            }
        }
        // Color Palette Row
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            val swatches = listOf(
                "Raspberry" to DeepRaspberry,
                "Hot Pink" to HotPink,
                "Rose" to RosePink,
                "Blush" to SoftBlush,
                "Plum" to DeepPlum
            )
            swatches.forEach { (label, color) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(1.dp, IvoryPink, CircleShape)
                    )
                    Text(label, style = MaterialTheme.typography.labelSmall, color = TextCharcoal, maxLines = 1)
                }
            }
        }
    }
}
