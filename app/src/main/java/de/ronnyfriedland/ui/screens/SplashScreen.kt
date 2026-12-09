package de.ronnyfriedland.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import de.ronnyfriedland.R
import de.ronnyfriedland.ui.theme.Accent
import de.ronnyfriedland.ui.theme.Bg
import de.ronnyfriedland.ui.theme.FitProgressTheme
import de.ronnyfriedland.ui.theme.Muted
import de.ronnyfriedland.ui.theme.Surface2
import de.ronnyfriedland.ui.theme.TextMain
import de.ronnyfriedland.ui.util.localized
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val MetricGreen = Color(0xFF8BC6A0)

/** Animated branded splash screen displayed when the application starts. */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissMillis: Long = 1750L
) {
    val context = LocalContext.current
    val tagline = localized(context, "splash_tagline")
    SplashScreenContent(
        tagline = tagline,
        onFinished = onFinished,
        modifier = modifier,
        autoDismissMillis = autoDismissMillis
    )
}

@Composable
internal fun SplashScreenContent(
    tagline: String,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    autoDismissMillis: Long = 1750L,
    initialSettled: Boolean = false
) {
    var finished by remember { mutableStateOf(false) }
    val complete = {
        if (!finished) {
            finished = true
            onFinished()
        }
    }

    val initialValue = if (initialSettled) 1f else 0f
    val logoScale = remember { Animatable(if (initialSettled) 1f else 0.6f) }
    val logoAlpha = remember { Animatable(initialValue) }
    val glowAlpha = remember { Animatable(initialValue) }
    val ringSweep = remember { Animatable(initialValue) }
    val pulseProgress = remember { Animatable(initialValue) }
    val titleProgress = remember { Animatable(initialValue) }
    val dividerProgress = remember { Animatable(initialValue) }
    val taglineProgress = remember { Animatable(initialValue) }

    if (!initialSettled) {
        LaunchedEffect(Unit) {
            launch {
                logoAlpha.animateTo(1f, tween(durationMillis = 400, easing = FastOutSlowInEasing))
            }
            launch {
                logoScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                glowAlpha.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
            }
            launch {
                ringSweep.animateTo(1f, tween(durationMillis = 800, easing = FastOutSlowInEasing))
                pulseProgress.animateTo(1f, tween(durationMillis = 550, easing = FastOutSlowInEasing))
            }
            launch {
                delay(220.milliseconds)
                titleProgress.animateTo(1f, tween(durationMillis = 480, easing = FastOutSlowInEasing))
            }
            launch {
                delay(400.milliseconds)
                dividerProgress.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            launch {
                delay(520.milliseconds)
                taglineProgress.animateTo(1f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            delay(autoDismissMillis.milliseconds)
            complete()
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Bg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = complete
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(184.dp),
                contentAlignment = Alignment.Center
            ) {
                // Ambient radial emerald glow centered directly behind the emblem
                Canvas(modifier = Modifier.requiredSize(340.dp)) {
                    val glowStrength = 0.24f * glowAlpha.value
                    if (glowStrength > 0f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Accent.copy(alpha = glowStrength),
                                    Accent.copy(alpha = glowStrength * 0.35f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = size.minDimension / 2f
                            ),
                            radius = size.minDimension / 2f,
                            center = center
                        )
                    }
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 4.5.dp.toPx()
                    val baseDiameter = size.minDimension - (strokePx * 4f)
                    val baseRadius = baseDiameter / 2f
                    val arcTopLeft = Offset(
                        x = (size.width - baseDiameter) / 2f,
                        y = (size.height - baseDiameter) / 2f
                    )
                    val arcSize = Size(baseDiameter, baseDiameter)

                    // Subtle background track ring
                    drawCircle(
                        color = Surface2,
                        radius = baseRadius,
                        center = center,
                        style = Stroke(width = strokePx)
                    )

                    // Expanding completion pulse ring
                    val pulse = pulseProgress.value
                    if (pulse > 0f && pulse < 1f) {
                        val pulseRadius = baseRadius * (1f + 0.32f * pulse)
                        val pulseAlpha = (1f - pulse) * 0.55f
                        drawCircle(
                            color = MetricGreen.copy(alpha = pulseAlpha),
                            radius = pulseRadius,
                            center = center,
                            style = Stroke(width = 3.dp.toPx() * (1f - pulse * 0.5f))
                        )
                    }

                    // Sweeping emerald progress arc
                    if (ringSweep.value > 0f) {
                        drawArc(
                            brush = Brush.linearGradient(
                                colors = listOf(MetricGreen, Accent),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height)
                            ),
                            startAngle = -90f,
                            sweepAngle = ringSweep.value * 360f,
                            useCenter = false,
                            topLeft = arcTopLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }

                Image(
                    painter = painterResource(id = R.drawable.ic_fitprogress),
                    contentDescription = "FitProgress",
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            scaleX = logoScale.value
                            scaleY = logoScale.value
                            alpha = logoAlpha.value
                        }
                        .clip(CircleShape)
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextMain)) {
                        append("FIT")
                    }
                    withStyle(SpanStyle(color = MetricGreen)) {
                        append("PROGRESS")
                    }
                },
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 5.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = titleProgress.value
                    translationY = (1f - titleProgress.value) * 24.dp.toPx()
                }
            )

            Spacer(Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .width(76.dp * dividerProgress.value)
                    .height(3.dp)
                    .background(
                        brush = Brush.horizontalGradient(listOf(Accent, MetricGreen)),
                        shape = RoundedCornerShape(50)
                    )
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = tagline,
                color = Muted,
                fontSize = 14.sp,
                letterSpacing = 0.4.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = taglineProgress.value
                    translationY = (1f - taglineProgress.value) * 12.dp.toPx()
                }
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF111513)
@Composable
private fun SplashScreenPreview() {
    FitProgressTheme {
        SplashScreenContent(
            tagline = "Track every rep. Build strength.",
            onFinished = {},
            initialSettled = true
        )
    }
}
