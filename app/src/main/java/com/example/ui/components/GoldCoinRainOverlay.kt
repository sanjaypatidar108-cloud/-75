package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class GoldCoinParticle(
    val xFraction: Float,
    val startYFraction: Float,
    val speed: Float,
    val radiusDp: Float,
    val spinSpeed: Float,
    val phase: Float,
    val swayAmplitude: Float
)

/**
 * Optional 3D Metallic Gold Coin Rain Overlay.
 * Uses pure Compose Canvas with 3D foreshortened coin flip shading and zero touch interception.
 */
@Composable
fun GoldCoinRainOverlay(
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val particles = remember {
        val rng = Random(2026108)
        List(22) {
            GoldCoinParticle(
                xFraction = rng.nextFloat(),
                startYFraction = rng.nextFloat(),
                speed = 0.14f + rng.nextFloat() * 0.22f,
                radiusDp = 7f + rng.nextFloat() * 7f,
                spinSpeed = 2.5f + rng.nextFloat() * 3.5f,
                phase = rng.nextFloat() * 6.28f,
                swayAmplitude = 10f + rng.nextFloat() * 18f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "gold_coin_rain")
    val tick by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "coin_tick"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        particles.forEach { p ->
            val progressY = (p.startYFraction + tick * p.speed * 3.5f) % 1.15f - 0.08f
            val cy = progressY * h
            val angle = tick * 6.28318f * p.spinSpeed + p.phase
            val cx = p.xFraction * w + sin(angle * 0.6f) * p.swayAmplitude
            val r = p.radiusDp * density

            // 3D horizontal coin flip factor
            val flipScale = abs(cos(angle)).coerceAtLeast(0.16f)
            val coinWidth = r * 2f * flipScale
            val coinHeight = r * 2f

            rotate(degrees = sin(angle * 0.4f) * 18f, pivot = Offset(cx, cy)) {
                // Coin rim edge for 3D thickness
                drawOval(
                    color = Color(0xFF8C6200).copy(alpha = 0.65f),
                    topLeft = Offset(cx - coinWidth / 2f + 2f, cy - coinHeight / 2f + 2f),
                    size = Size(coinWidth, coinHeight)
                )
                // Metallic gold face gradient
                drawOval(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFFF3B0).copy(alpha = 0.85f),
                            Color(0xFFD4AF37).copy(alpha = 0.82f),
                            Color(0xFFA67C00).copy(alpha = 0.78f)
                        ),
                        start = Offset(cx - coinWidth / 2f, cy - coinHeight / 2f),
                        end = Offset(cx + coinWidth / 2f, cy + coinHeight / 2f)
                    ),
                    topLeft = Offset(cx - coinWidth / 2f, cy - coinHeight / 2f),
                    size = Size(coinWidth, coinHeight)
                )
                // Inner embossed ring
                drawOval(
                    color = Color(0xFFFFE999).copy(alpha = 0.75f),
                    topLeft = Offset(cx - coinWidth * 0.36f, cy - coinHeight * 0.36f),
                    size = Size(coinWidth * 0.72f, coinHeight * 0.72f),
                    style = Stroke(width = 1.2f * density)
                )
            }
        }
    }
}
