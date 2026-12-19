package com.rafif.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import kotlinx.coroutines.delay

/**
 * Tactile spring press scale modifier for luxury 60fps microinteractions.
 */
fun Modifier.rafifPressScale(
    enabled: Boolean = true,
    reducedMotion: Boolean = false,
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick
        )
}

/**
 * Staggered reveal on screen entry. Honors reducedMotion flag.
 */
@Composable
fun RafifReveal(
    delayMillis: Int = 0,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(reducedMotion) }
    LaunchedEffect(reducedMotion) {
        if (reducedMotion) {
            visible = true
        } else {
            if (delayMillis > 0) delay(delayMillis.toLong())
            visible = true
        }
    }
    if (reducedMotion) {
        content()
    } else {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                slideInVertically(tween(380, easing = FastOutSlowInEasing)) { it / 8 }
        ) {
            content()
        }
    }
}

/**
 * Animated integer counter for KPI dashboards, cart badge, and loyalty points.
 */
@Composable
fun AnimatedCounterText(
    targetValue: Int,
    style: TextStyle,
    color: Color,
    prefix: String = "",
    suffix: String = "",
    reducedMotion: Boolean = false,
    formatter: (Int) -> String = { "%,d".format(it) }
) {
    val animated by animateIntAsState(
        targetValue = targetValue,
        animationSpec = if (reducedMotion) tween(0) else tween(600, easing = FastOutSlowInEasing),
        label = "counter"
    )
    Text(
        text = "$prefix${formatter(animated)}$suffix",
        style = style,
        color = color
    )
}

/**
 * Soft blush shimmer skeleton placeholder while Firestore streams load.
 */
@Composable
fun RafifShimmerBox(
    modifier: Modifier = Modifier,
    height: Dp = 140.dp,
    cornerRadius: Dp = 18.dp
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translate by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val brush = Brush.linearGradient(
        colors = listOf(SoftBlush, IvoryPink, RosePink.copy(alpha = 0.65f), SoftBlush),
        start = Offset(translate, 0f),
        end = Offset(translate + 280f, 180f)
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(brush)
    )
}

@Composable
fun RafifSkeletonGrid() {
    androidx.compose.foundation.layout.Column(
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
    ) {
        RafifShimmerBox(height = 170.dp, cornerRadius = 24.dp)
        androidx.compose.foundation.layout.Row(
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)
        ) {
            RafifShimmerBox(modifier = Modifier.weight(1f), height = 210.dp)
            RafifShimmerBox(modifier = Modifier.weight(1f), height = 210.dp)
        }
        Spacer(Modifier.height(4.dp))
        RafifShimmerBox(height = 88.dp, cornerRadius = 18.dp)
    }
}
