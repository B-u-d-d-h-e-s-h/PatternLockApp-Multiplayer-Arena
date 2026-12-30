package game.all.patternlock.ui.components

import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import game.all.patternlock.audio.SoundManager
import game.all.patternlock.logic.PatternUtils
import game.all.patternlock.ui.theme.ErrorRed
import game.all.patternlock.ui.theme.SuccessGreen
import kotlinx.coroutines.delay

enum class PatternCanvasMode {
    PREVIEW,     // Slowly drawing target pattern automatically
    USER_INPUT,  // User dragging finger to draw pattern
    SUCCESS,     // Glowing green match state
    FAIL         // Red error state
}

@Composable
fun PatternCanvas(
    mode: PatternCanvasMode,
    targetPattern: List<Int>,
    themeColor: Color,
    previewSpeedMs: Long = 600L,
    showNumbers: Boolean = false,
    onPreviewComplete: () -> Unit = {},
    onPatternDrawn: (List<Int>) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vibrator = remember { context.getSystemService(Vibrator::class.java) }

    // User drawn pattern sequence
    val userPattern = remember { mutableStateListOf<Int>() }
    var currentTouchPoint by remember { mutableStateOf<Offset?>(null) }

    // Animated Preview State
    val visiblePatternDots = remember { mutableStateListOf<Int>() }
    var previewLineEnd by remember { mutableStateOf<Offset?>(null) }
    val lineProgress = remember { Animatable(0f) }

    // Shake animation for fail state
    val shakeOffset = remember { Animatable(0f) }

    fun triggerVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(30, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(30)
            }
        } catch (_: Exception) {}
    }

    // Reset user pattern state whenever target pattern changes or mode switches to USER_INPUT
    LaunchedEffect(targetPattern, mode) {
        if (mode == PatternCanvasMode.USER_INPUT) {
            userPattern.clear()
            currentTouchPoint = null
        } else if (mode == PatternCanvasMode.PREVIEW) {
            userPattern.clear()
            visiblePatternDots.clear()
            previewLineEnd = null

            // Animate target pattern step-by-step
            if (targetPattern.isNotEmpty()) {
                visiblePatternDots.add(targetPattern.first())
                triggerVibration()
                SoundManager.playPreviewBeep(0)

                for (i in 0 until targetPattern.size - 1) {
                    val toDot = targetPattern[i + 1]

                    lineProgress.snapTo(0f)
                    lineProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = previewSpeedMs.toInt(),
                            easing = LinearEasing
                        )
                    )

                    visiblePatternDots.add(toDot)
                    triggerVibration()
                    SoundManager.playPreviewBeep(i + 1)
                    delay(100L)
                }
                delay(300L)
                onPreviewComplete()
            }
        } else if (mode == PatternCanvasMode.FAIL) {
            // Trigger fail shake animation
            shakeOffset.snapTo(0f)
            repeat(3) {
                shakeOffset.animateTo(20f, tween(50))
                shakeOffset.animateTo(-20f, tween(50))
            }
            shakeOffset.animateTo(0f, tween(50))
        }
    }

    val currentColor = when (mode) {
        PatternCanvasMode.SUCCESS -> SuccessGreen
        PatternCanvasMode.FAIL -> ErrorRed
        else -> themeColor
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(16.dp)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(mode) {
                    if (mode != PatternCanvasMode.USER_INPUT) return@pointerInput

                    detectDragGestures(
                        onDragStart = { offset ->
                            userPattern.clear()
                            currentTouchPoint = offset
                            val gridPositions = getGridPositions(size.width.toFloat(), size.height.toFloat())
                            val touchedDot = getTouchedDot(offset, gridPositions)
                            if (touchedDot != null) {
                                userPattern.add(touchedDot)
                                triggerVibration()
                                SoundManager.playDotBeep(touchedDot)
                            }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            val touchPos = change.position
                            currentTouchPoint = touchPos
                            val gridPositions = getGridPositions(size.width.toFloat(), size.height.toFloat())
                            val touchedDot = getTouchedDot(touchPos, gridPositions)

                            if (touchedDot != null && touchedDot !in userPattern) {
                                if (userPattern.isNotEmpty()) {
                                    val lastDot = userPattern.last()
                                    val inter = PatternUtils.getIntermediateDot(lastDot, touchedDot)
                                    if (inter != null && inter !in userPattern) {
                                        userPattern.add(inter)
                                        SoundManager.playDotBeep(inter)
                                    }
                                }
                                userPattern.add(touchedDot)
                                triggerVibration()
                                SoundManager.playDotBeep(touchedDot)
                            }
                        },
                        onDragEnd = {
                            currentTouchPoint = null
                            if (userPattern.isNotEmpty()) {
                                onPatternDrawn(userPattern.toList())
                            }
                        },
                        onDragCancel = {
                            currentTouchPoint = null
                            userPattern.clear()
                        }
                    )
                }
        ) {
            val gridPositions = getGridPositions(size.width, size.height)
            val dotRadius = size.width * 0.05f
            val touchRadius = size.width * 0.12f

            val activePattern = when (mode) {
                PatternCanvasMode.PREVIEW -> visiblePatternDots
                else -> userPattern
            }

            // Draw connecting lines between active pattern dots
            if (activePattern.size > 1) {
                val path = Path().apply {
                    val startPos = gridPositions[activePattern[0]]
                    moveTo(startPos.x, startPos.y)
                    for (i in 1 until activePattern.size) {
                        val pos = gridPositions[activePattern[i]]
                        lineTo(pos.x, pos.y)
                    }
                }

                // Draw outer glowing stroke line
                drawPath(
                    path = path,
                    color = currentColor.copy(alpha = 0.4f),
                    style = Stroke(
                        width = dotRadius * 1.6f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )

                // Draw solid inner core line
                drawPath(
                    path = path,
                    color = currentColor,
                    style = Stroke(
                        width = dotRadius * 0.6f,
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }

            // Draw line to current preview progress or drag touch point
            if (mode == PatternCanvasMode.PREVIEW && activePattern.isNotEmpty() && activePattern.size < targetPattern.size) {
                val fromPos = gridPositions[activePattern.last()]
                val targetNextDot = targetPattern[activePattern.size]
                val toPos = gridPositions[targetNextDot]

                val currentLineEnd = Offset(
                    x = fromPos.x + (toPos.x - fromPos.x) * lineProgress.value,
                    y = fromPos.y + (toPos.y - fromPos.y) * lineProgress.value
                )

                drawLine(
                    color = currentColor.copy(alpha = 0.5f),
                    start = fromPos,
                    end = currentLineEnd,
                    strokeWidth = dotRadius * 1.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = currentColor,
                    start = fromPos,
                    end = currentLineEnd,
                    strokeWidth = dotRadius * 0.5f,
                    cap = StrokeCap.Round
                )
            } else if (mode == PatternCanvasMode.USER_INPUT && activePattern.isNotEmpty() && currentTouchPoint != null) {
                val fromPos = gridPositions[activePattern.last()]
                val toPos = currentTouchPoint!!

                drawLine(
                    color = currentColor.copy(alpha = 0.4f),
                    start = fromPos,
                    end = toPos,
                    strokeWidth = dotRadius * 1.2f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = currentColor,
                    start = fromPos,
                    end = toPos,
                    strokeWidth = dotRadius * 0.5f,
                    cap = StrokeCap.Round
                )
            }

            // Draw the 9 Dots
            gridPositions.forEachIndexed { index, pos ->
                val isSelected = index in activePattern

                if (isSelected) {
                    // Outer glow ring
                    drawCircle(
                        color = currentColor.copy(alpha = 0.25f),
                        radius = touchRadius,
                        center = pos
                    )
                    // Inner ring line
                    drawCircle(
                        color = currentColor,
                        radius = touchRadius * 0.7f,
                        center = pos,
                        style = Stroke(width = dotRadius * 0.3f)
                    )
                    // Core dot
                    drawCircle(
                        color = currentColor,
                        radius = dotRadius * 0.7f,
                        center = pos
                    )
                } else {
                    // Inactive default dot
                    drawCircle(
                        color = Color.White.copy(alpha = 0.15f),
                        radius = dotRadius * 0.9f,
                        center = pos
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.6f),
                        radius = dotRadius * 0.35f,
                        center = pos
                    )
                }
            }
        }
    }
}

private fun getGridPositions(width: Float, height: Float): List<Offset> {
    val paddingX = width * 0.18f
    val paddingY = height * 0.18f
    val stepX = (width - 2 * paddingX) / 2f
    val stepY = (height - 2 * paddingY) / 2f

    val list = ArrayList<Offset>(9)
    for (row in 0..2) {
        for (col in 0..2) {
            list.add(
                Offset(
                    x = paddingX + col * stepX,
                    y = paddingY + row * stepY
                )
            )
        }
    }
    return list
}

private fun getTouchedDot(touch: Offset, gridPositions: List<Offset>): Int? {
    val touchRadiusThreshold = 90f
    for (i in gridPositions.indices) {
        val pos = gridPositions[i]
        val distSquare = (touch.x - pos.x) * (touch.x - pos.x) + (touch.y - pos.y) * (touch.y - pos.y)
        if (distSquare <= touchRadiusThreshold * touchRadiusThreshold) {
            return i
        }
    }
    return null
}
