package game.all.patternlock.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import game.all.patternlock.ui.theme.PlayerColors
import kotlin.random.Random

private data class ConfettiParticle(
    val xRatio: Float,
    var startYRatio: Float,
    val speed: Float,
    val size: Float,
    val color: Color,
    val rotationSpeed: Float
)

@Composable
fun ConfettiEffect(
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember {
        List(70) {
            ConfettiParticle(
                xRatio = Random.nextFloat(),
                startYRatio = -Random.nextFloat() * 0.5f,
                speed = 0.5f + Random.nextFloat() * 0.8f,
                size = 10f + Random.nextFloat() * 15f,
                color = PlayerColors[Random.nextInt(PlayerColors.size)],
                rotationSpeed = Random.nextFloat() * 360f
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(3000, easing = LinearEasing)
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        particles.forEach { p ->
            val currentY = (p.startYRatio + progress.value * p.speed) * height
            val currentX = (p.xRatio + Math.sin((progress.value * 5 + p.xRatio * 10).toDouble()).toFloat() * 0.05f) * width

            drawRect(
                color = p.color,
                topLeft = Offset(currentX, currentY),
                size = Size(p.size, p.size * 0.6f)
            )
        }
    }
}
