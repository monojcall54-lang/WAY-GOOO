package com.example.ui.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.auth.SessionState
import com.example.ui.components.WayGoooEmblem
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.TealLuminous
import com.example.ui.theme.TealMeridian
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    sessionState: SessionState,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
) {
    val logoScale = remember { Animatable(0.72f) }
    var showWordmark by remember { mutableStateOf(false) }
    var showTagline by remember { mutableStateOf(false) }
    var minimumDurationElapsed by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_ribbon_motion")
    val ribbonShift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ribbon_shift",
    )

    LaunchedEffect(Unit) {
        logoScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            ),
        )
        showWordmark = true
        delay(180L)
        showTagline = true
        delay(1150L)
        minimumDurationElapsed = true
    }

    LaunchedEffect(minimumDurationElapsed, sessionState) {
        if (!minimumDurationElapsed) return@LaunchedEffect
        when (sessionState) {
            SessionState.Loading -> Unit
            SessionState.Unauthenticated -> onNavigateToLogin()
            is SessionState.Authenticated -> onNavigateToHome()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DeepObsidian, MidnightIndigo, Color(0xFF101D3D)),
                ),
            )
            .testTag("splash_screen"),
    ) {
        // Atmospheric highway ribbon & meridian arcs
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SaffronVermilion.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.22f),
                    radius = w * 0.68f,
                ),
                radius = w * 0.68f,
                center = Offset(w * 0.82f, h * 0.22f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(TealMeridian.copy(alpha = 0.20f), Color.Transparent),
                    center = Offset(w * 0.16f, h * 0.78f),
                    radius = w * 0.72f,
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.16f, h * 0.78f),
            )

            // Sweeping motion ribbons at the bottom third
            val baseY = h * 0.76f
            val saffronRibbon = Path().apply {
                moveTo(-w * 0.1f, baseY + h * 0.12f)
                cubicTo(
                    w * 0.25f,
                    baseY - h * 0.04f,
                    w * 0.65f,
                    baseY + h * 0.08f,
                    w * 1.1f,
                    baseY - h * 0.08f,
                )
            }
            drawPath(
                path = saffronRibbon,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        SaffronVermilion.copy(alpha = 0.55f),
                        Color.Transparent,
                    ),
                    startX = (ribbonShift - 0.4f) * w * 1.4f,
                    endX = (ribbonShift + 0.5f) * w * 1.4f,
                ),
                style = Stroke(width = 6f, cap = StrokeCap.Round),
            )

            val tealRibbon = Path().apply {
                moveTo(-w * 0.1f, baseY + h * 0.17f)
                cubicTo(
                    w * 0.30f,
                    baseY + h * 0.02f,
                    w * 0.70f,
                    baseY + h * 0.12f,
                    w * 1.1f,
                    baseY - h * 0.02f,
                )
            }
            drawPath(
                path = tealRibbon,
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        TealLuminous.copy(alpha = 0.50f),
                        Color.Transparent,
                    ),
                    startX = (ribbonShift - 0.25f) * w * 1.4f,
                    endX = (ribbonShift + 0.65f) * w * 1.4f,
                ),
                style = Stroke(width = 4f, cap = StrokeCap.Round),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 32.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Subtle India platform pill at top
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.08f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(TealLuminous),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.brand_country_badge),
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.8.sp),
                        color = Color.White.copy(alpha = 0.86f),
                    )
                }
            }

            // Centerpiece brand mark + wordmark + tagline
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    modifier = Modifier.scale(logoScale.value),
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    shadowElevation = 18.dp,
                ) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        WayGoooEmblem(
                            size = 88.dp,
                            containerColor = MidnightIndigo,
                            cornerRadius = 22.dp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                AnimatedVisibility(
                    visible = showWordmark,
                    enter = fadeIn(tween(320, easing = FastOutSlowInEasing)) +
                        slideInVertically(tween(320)) { it / 3 },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "WAY ",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp,
                            letterSpacing = 2.4.sp,
                            color = Color.White,
                        )
                        Text(
                            text = "GOOO",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 38.sp,
                            letterSpacing = 2.4.sp,
                            color = SaffronVermilion,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedVisibility(
                    visible = showTagline,
                    enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 2 },
                ) {
                    Text(
                        text = stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.labelLarge.copy(
                            letterSpacing = 3.sp,
                            fontSize = 13.sp,
                        ),
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }
            }

            // Minimal progress footer
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth(),
            ) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .width(120.dp)
                        .height(3.dp)
                        .clip(CircleShape),
                    color = SaffronVermilion,
                    trackColor = Color.White.copy(alpha = 0.14f),
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.splash_initializing),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.62f),
                )
            }
        }
    }
}
