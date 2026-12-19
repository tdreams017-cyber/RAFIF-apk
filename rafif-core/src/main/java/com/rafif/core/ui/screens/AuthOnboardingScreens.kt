package com.rafif.core.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafif.core.R
import com.rafif.core.auth.RafifGoogleSignInButton
import com.rafif.core.data.RafifEntryMode
import com.rafif.core.ui.components.LogoVariant
import com.rafif.core.ui.components.RafifBrandLockup
import com.rafif.core.ui.components.RafifEmblemBadge
import com.rafif.core.ui.components.RafifPrimaryButton
import com.rafif.core.ui.theme.DeepPlum
import com.rafif.core.ui.theme.DeepRaspberry
import com.rafif.core.ui.theme.HotPink
import com.rafif.core.ui.theme.IvoryPink
import com.rafif.core.ui.theme.ManropeFont
import com.rafif.core.ui.theme.MutedMauve
import com.rafif.core.ui.theme.PureWhite
import com.rafif.core.ui.theme.RosePink
import com.rafif.core.ui.theme.SoftBlush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun RafifSplashScreen(onFinished: () -> Unit) {
    val scale = remember { Animatable(0.75f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            alpha.animateTo(1f, animationSpec = tween(700, easing = FastOutSlowInEasing))
        }
        delay(1750)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepPlum, DeepRaspberry, Color(0xFF621133))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(118.dp)
                    .clip(CircleShape)
                    .background(RosePink.copy(alpha = 0.14f))
                    .border(1.5.dp, RosePink.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                RafifEmblemBadge(size = 92.dp, shape = CircleShape)
            }
            RafifBrandLockup(variant = LogoVariant.LIGHT, showTagline = true)
            Text(
                text = "عالمكِ. أناقتكِ.",
                style = MaterialTheme.typography.titleMedium,
                color = RosePink.copy(alpha = 0.9f)
            )
        }
    }
}

private data class OnboardingPage(
    val imageRes: Int,
    val titleAr: String,
    val titleEn: String,
    val bodyAr: String,
    val bodyEn: String
)

@Composable
fun RafifOnboardingScreen(
    isArabic: Boolean,
    onToggleLang: () -> Unit,
    onFinish: () -> Unit
) {
    val pages = remember {
        listOf(
            OnboardingPage(
                imageRes = R.drawable.img_cat_fashion,
                titleAr = "أزياء فاخرة تعبّر عنكِ",
                titleEn = "Luxury Fashion, Tailored For You",
                bodyAr = "اكتشفي أحدث الفساتين والعبايات المصممة بذوق راقٍ وتفاصيل حريرية متقنة.",
                bodyEn = "Explore curated silk abayas, evening gowns, and timeless modest couture."
            ),
            OnboardingPage(
                imageRes = R.drawable.img_cat_beauty,
                titleAr = "عالم الجمال والعطور",
                titleEn = "Signature Beauty & Scents",
                bodyAr = "منتجات أصلية للعناية بالبشرة ومستحضرات التجميل وعطور رفيف الفاخرة.",
                bodyEn = "Authentic skincare, velvet cosmetics, and signature floral fragrances."
            ),
            OnboardingPage(
                imageRes = R.drawable.img_cat_accessories,
                titleAr = "منظومة تسوق وتوصيل متكاملة",
                titleEn = "Seamless Shopping & Delivery",
                bodyAr = "تتبّعي طلبكِ مباشرة من المتجر حتى باب منزلكِ مع كباتن رفيف المعتمدين.",
                bodyEn = "Real-time order tracking from boutique curation straight to your doorstep."
            )
        )
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryPink)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, RosePink),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onToggleLang)
                        .testTag("lang_toggle_onboarding")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = DeepRaspberry, modifier = Modifier.size(18.dp))
                        Text(if (isArabic) "EN" else "عربي", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                    }
                }
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isArabic) "تخطي" else "Skip", color = MutedMauve)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { index ->
                val page = pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                    ) {
                        Box {
                            Image(
                                painter = painterResource(page.imageRes),
                                contentDescription = if (isArabic) page.titleAr else page.titleEn,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Transparent, DeepPlum.copy(alpha = 0.5f))
                                        )
                                    )
                            )
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                    Text(
                        text = if (isArabic) page.titleAr else page.titleEn,
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepPlum,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isArabic) page.bodyAr else page.bodyEn,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedMauve,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // Indicators + Next Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(pages.size) { i ->
                        val active = pagerState.currentPage == i
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) DeepRaspberry else RosePink)
                        )
                    }
                }
                val isLast = pagerState.currentPage == pages.lastIndex
                RafifPrimaryButton(
                    text = if (isLast) {
                        if (isArabic) "ابدئي التسوق الآن" else "Start Exploring"
                    } else {
                        if (isArabic) "التالي" else "Next"
                    },
                    onClick = {
                        if (isLast) onFinish()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_next_button")
                )
            }
        }
    }
}

@Composable
fun RafifAuthScreen(
    isArabic: Boolean,
    entryMode: RafifEntryMode = RafifEntryMode.UNIFIED_ECOSYSTEM,
    onToggleLang: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IvoryPink)
    ) {
        // Editorial background header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(410.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.img_hero_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                DeepPlum.copy(alpha = 0.55f),
                                DeepRaspberry.copy(alpha = 0.45f),
                                IvoryPink
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RafifBrandLockup(variant = LogoVariant.LIGHT, compact = true)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PureWhite.copy(alpha = 0.9f),
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(onClick = onToggleLang)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = DeepRaspberry, modifier = Modifier.size(18.dp))
                        Text(if (isArabic) "EN" else "عربي", style = MaterialTheme.typography.labelMedium, color = DeepPlum)
                    }
                }
            }
        }

        // Auth Card
        Surface(
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = PureWhite,
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RafifEmblemBadge(size = 64.dp, shape = CircleShape)
                Text(
                    text = if (isArabic) "مرحباً بكِ في رَفِيف" else "Welcome to RAFIF",
                    style = MaterialTheme.typography.headlineLarge,
                    color = DeepPlum,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Her World. Her Style.",
                    fontFamily = ManropeFont,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.sp,
                    color = DeepRaspberry,
                    fontSize = 13.sp
                )
                val welcomeCopy = when (entryMode) {
                    RafifEntryMode.CUSTOMER_ONLY -> if (isArabic) {
                        "سجّلي الدخول عبر حساب Google لاستكشاف أحدث الأزياء والعطور الفاخرة وتتبع طلباتكِ بكل سهولة."
                    } else {
                        "Sign in with Google to explore curated luxury fashion, beauty, and seamless order tracking."
                    }
                    RafifEntryMode.ADMIN_ONLY -> if (isArabic) {
                        "سجّلي الدخول بحساب الإدارة المعتمد لإدارة المنتجات، الطلبات، والعروض الحصرية في رَفِيف."
                    } else {
                        "Sign in with an authorized RAFIF management account to oversee collections, orders, and boutique operations."
                    }
                    RafifEntryMode.CAPTAIN_ONLY -> if (isArabic) {
                        "سجّل الدخول بحساب الكابتن المعتمد لاستلام طلبات رَفِيف وتوصيلها بأناقة وفي الموعد."
                    } else {
                        "Sign in with your RAFIF Captain account to accept and deliver orders smoothly."
                    }
                    RafifEntryMode.UNIFIED_ECOSYSTEM -> if (isArabic) {
                        "سجّلي الدخول عبر حساب Google للاستمتاع بتجربة رَفِيف الكاملة للتسوق الفاخر والتوصيل الأنيق."
                    } else {
                        "Sign in with Google to enjoy the complete RAFIF luxury shopping and delivery experience."
                    }
                }
                Text(
                    text = welcomeCopy,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedMauve,
                    textAlign = TextAlign.Center
                )

                AnimatedContent(targetState = errorMessage, label = "auth_err") { err ->
                    if (!err.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SoftBlush,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepRaspberry,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))
                RafifGoogleSignInButton(
                    label = if (isArabic) "المتابعة باستخدام Google" else "Continue with Google",
                    onAuthSuccess = {
                        errorMessage = null
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        errorMessage = msg
                    }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = HotPink, modifier = Modifier.size(16.dp))
                    Text(
                        text = if (isArabic) "حسابكِ محمي وموثّق من رَفِيف" else "Protected & verified by RAFIF",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedMauve
                    )
                }
            }
        }
    }
}
