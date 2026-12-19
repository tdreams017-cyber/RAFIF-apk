package com.rafif.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val RafifLightColorScheme = lightColorScheme(
    primary = DeepRaspberry,
    onPrimary = PureWhite,
    primaryContainer = SoftBlush,
    onPrimaryContainer = DeepPlum,
    secondary = HotPink,
    onSecondary = PureWhite,
    secondaryContainer = RosePink,
    onSecondaryContainer = DeepPlum,
    tertiary = DeepPlum,
    onTertiary = PureWhite,
    tertiaryContainer = SoftBlush,
    onTertiaryContainer = DeepPlum,
    background = IvoryPink,
    onBackground = TextCharcoal,
    surface = PureWhite,
    onSurface = TextCharcoal,
    surfaceVariant = SoftBlush,
    onSurfaceVariant = MutedMauve,
    outline = SoftBorder,
    outlineVariant = RosePink,
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson,
)

private val RafifDarkColorScheme = darkColorScheme(
    primary = HotPink,
    onPrimary = PureWhite,
    primaryContainer = DeepRaspberry,
    onPrimaryContainer = IvoryPink,
    secondary = RosePink,
    onSecondary = DeepPlum,
    secondaryContainer = DarkCard,
    onSecondaryContainer = RosePink,
    tertiary = RoseGold,
    onTertiary = DeepPlum,
    background = DarkSurface,
    onBackground = IvoryPink,
    surface = DarkSurfaceVariant,
    onSurface = IvoryPink,
    surfaceVariant = DarkCard,
    onSurfaceVariant = RosePink,
    outline = DarkOutline,
    outlineVariant = DarkCard,
    error = HotPink,
    onError = PureWhite,
)

val RafifShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RafifTheme(
    darkTheme: Boolean = false,
    isArabic: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RafifDarkColorScheme else RafifLightColorScheme
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = rafifTypography(isArabic = isArabic),
            shapes = RafifShapes,
            content = content
        )
    }
}
