package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.random.Random

private data class CosmicParticle(
    val xRatio: Float,
    val yRatio: Float,
    val radiusDp: Float,
    val speed: Float,
    val swayAmplitudeDp: Float,
    val swayFrequency: Float,
    val phase: Float,
    val baseAlpha: Float,
    val color: Color
)

@Composable
fun CosmicParticlesOverlay(
    modifier: Modifier = Modifier,
    particleCount: Int = 24
) {
    val density = LocalDensity.current

    val particles = remember(particleCount) {
        val random = Random(42)
        val colors = listOf(
            Color(0xFFFFD166), // Celestial Gold
            Color(0xFFFF2A55), // Cosmic Crimson
            Color(0xFFFF85A1), // Soft Starlight Rose
            Color(0xFF70D6FF), // Cyan Nebula
            Color(0xFFFFFFFF)  // Brilliant White
        )
        List(particleCount) { index ->
            CosmicParticle(
                xRatio = random.nextFloat(),
                yRatio = random.nextFloat(),
                radiusDp = random.nextFloat() * 2.2f + 2.0f, // 2.0dp to 4.2dp (crystal clear across all screen DPIs)
                speed = random.nextFloat() * 0.45f + 0.35f,
                swayAmplitudeDp = random.nextFloat() * 12f + 8f,
                swayFrequency = random.nextFloat() * 1.6f + 0.9f,
                phase = random.nextFloat() * (Math.PI.toFloat() * 2f),
                baseAlpha = random.nextFloat() * 0.30f + 0.60f, // 0.60 to 0.90 vibrant opacity
                color = colors[index % colors.size]
            )
        }
    }

    // High performance frame clock animation driver that is completely immune to system animator scale settings
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var previousFrameNanos = 0L
        while (isActive) {
            withFrameNanos { currentFrameNanos ->
                if (previousFrameNanos != 0L) {
                    val deltaSeconds = (currentFrameNanos - previousFrameNanos) / 1_000_000_000f
                    // Clamp delta to prevent erratic jumps on background resume
                    elapsedSeconds += deltaSeconds.coerceIn(0f, 0.08f)
                }
                previousFrameNanos = currentFrameNanos
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        val t = elapsedSeconds

        for (p in particles) {
            val radiusPx = with(density) { p.radiusDp.dp.toPx() }
            val swayAmpPx = with(density) { p.swayAmplitudeDp.dp.toPx() }

            // Continuous upward floating with modulo wrap-around
            val progress = (t * p.speed * 0.085f)
            val currentY = ((p.yRatio - progress) % 1f + 1f) % 1f * height

            // Natural wave swaying
            val sway = kotlin.math.sin((t * p.swayFrequency) + p.phase) * swayAmpPx
            val currentX = ((p.xRatio * width + sway) % width + width) % width

            // Twinkling luminescence
            val twinkle = (kotlin.math.sin(t * 3.2f + p.phase) * 0.25f + 0.75f).coerceIn(0.2f, 1f)
            val effectiveAlpha = (p.baseAlpha * twinkle).coerceIn(0.15f, 1f)

            // Outer celestial glow halo
            drawCircle(
                color = p.color.copy(alpha = effectiveAlpha * 0.35f),
                radius = radiusPx * 2.3f,
                center = Offset(currentX, currentY)
            )

            // Bright core
            drawCircle(
                color = p.color.copy(alpha = effectiveAlpha),
                radius = radiusPx,
                center = Offset(currentX, currentY)
            )
        }
    }
}
