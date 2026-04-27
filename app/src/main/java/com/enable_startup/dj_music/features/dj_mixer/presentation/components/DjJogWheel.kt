package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.*

@Composable
fun DjJogWheel(
    modifier: Modifier = Modifier,
    rotation: Float,
    onRotationChange: (Float) -> Unit,
    bpm: Float = 0f,
    size: Dp = 220.dp,
) {
    // Visual rotation angle in degrees (wrap to 0-360 for drawing)
    val diskAngle = (rotation * 360f) % 360f

    // Keep refs that the pointerInput coroutine can always read the latest from
    val currentRotation by rememberUpdatedState(rotation)
    val currentOnRotationChange by rememberUpdatedState(onRotationChange)

    Box(
        modifier = modifier
            .size(size)
            .pointerInput(Unit) {
                val centerX = this.size.width  / 2f
                val centerY = this.size.height / 2f

                fun angleOf(offset: Offset): Float {
                    val dx = offset.x - centerX
                    val dy = offset.y - centerY
                    return Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                }

                fun normalizeDelta(delta: Float): Float {
                    var d = delta % 360f
                    if (d >  180f) d -= 360f
                    if (d < -180f) d += 360f
                    return d
                }

                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    var lastAngle = angleOf(down.position)
                    // Snapshot the rotation at drag-start; accumulate locally
                    var accumulated = currentRotation

                    while (true) {
                        val event = awaitPointerEvent()
                        val pointer = event.changes.firstOrNull() ?: break
                        if (pointer.changedToUp()) {
                            pointer.consume()
                            break
                        }
                        if (pointer.positionChange() != Offset.Zero) {
                            pointer.consume()
                            val currAngle = angleOf(pointer.position)
                            val angleDelta = normalizeDelta(currAngle - lastAngle)
                            lastAngle = currAngle
                            // Convert degrees to rotation units (1.0 = 360°)
                            val rotationDelta = angleDelta / 360f
                            accumulated += rotationDelta
                            currentOnRotationChange(accumulated)
                        }
                    }
                }
            }
            .drawBehind {
                drawJogWheel(
                    diskAngle = diskAngle,
                    bpm       = bpm,
                )
            }
    )
}

// ---------------------------------------------------------------------------
// All drawing
// ---------------------------------------------------------------------------
private fun DrawScope.drawJogWheel(
    diskAngle: Float,
    bpm: Float,
) {
    val cx     = size.width  / 2f
    val cy     = size.height / 2f
    val radius = minOf(cx, cy)

    // ── Layer 1: outermost silver/chrome ring ─────────────────────────────
    drawCircle(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0xFF888888),
                Color(0xFF444444),
                Color(0xFF999999),
                Color(0xFF333333),
            ),
            start = Offset(0f, 0f),
            end   = Offset(size.width, size.height),
        ),
        radius = radius,
        center = Offset(cx, cy),
    )

    // ── Layer 2: outer dark groove ring ──────────────────────────────────
    val grooveR = radius * 0.95f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF1A1A1A), Color(0xFF0D0D0D)),
            center = Offset(cx, cy),
            radius = grooveR,
        ),
        radius = radius * 0.94f,
        center = Offset(cx, cy),
    )

    // ── Layer 3: rotating disk body ───────────────────────────────────────
    val diskR = radius * 0.88f
    rotate(degrees = diskAngle, pivot = Offset(cx, cy)) {

        // Main disk gradient (brushed metal look)
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFF2A2A2A),
                    Color(0xFF1A1A1A),
                    Color(0xFF222222),
                    Color(0xFF111111),
                    Color(0xFF2A2A2A),
                ),
                center = Offset(cx, cy),
            ),
            radius = diskR,
            center = Offset(cx, cy),
        )

        // Concentric groove rings on the disk
        val grooveCount = 6
        for (i in 1..grooveCount) {
            val r = diskR * (0.45f + i * 0.09f)
            drawCircle(
                color  = Color(0xFF333333),
                radius = r,
                center = Offset(cx, cy),
                style  = Stroke(width = 1f),
            )
        }

        // Tick marks around the disk edge (rotate with disk)
        val tickCount  = 72   // every 5 degrees
        val outerTickR = diskR
        val innerTickR = diskR * 0.93f
        for (i in 0 until tickCount) {
            val angle = Math.toRadians((i * 360.0 / tickCount))
            val ox = cx + cos(angle).toFloat() * outerTickR
            val oy = cy + sin(angle).toFloat() * outerTickR
            val ix = cx + cos(angle).toFloat() * innerTickR
            val iy = cy + sin(angle).toFloat() * innerTickR
            drawLine(
                color       = if (i % 9 == 0) Color(0xFF666666) else Color(0xFF3A3A3A),
                start       = Offset(ox, oy),
                end         = Offset(ix, iy),
                strokeWidth = if (i % 9 == 0) 2f else 1f,
            )
        }
    }   // end rotate

    // ── Layer 4: static inner platform (does NOT rotate) ──────────────────
    val platformR = radius * 0.48f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF2C2C2C), Color(0xFF141414)),
            center = Offset(cx, cy),
            radius = platformR,
        ),
        radius = platformR,
        center = Offset(cx, cy),
    )

    // ── Layer 5: BPM ring — tiny dashes around the inner circle ───────────
    val bpmRingR    = platformR * 0.95f
    val bpmTickOuter = bpmRingR
    val bpmTickInner = bpmRingR * 0.88f
    val bpmTickCount = 60
    for (i in 0 until bpmTickCount) {
        val angle = Math.toRadians((i * 360.0 / bpmTickCount))
        val ox = cx + cos(angle).toFloat() * bpmTickOuter
        val oy = cy + sin(angle).toFloat() * bpmTickOuter
        val ix = cx + cos(angle).toFloat() * bpmTickInner
        val iy = cy + sin(angle).toFloat() * bpmTickInner
        drawLine(
            color       = Color(0xFF555555),
            start       = Offset(ox, oy),
            end         = Offset(ix, iy),
            strokeWidth = 1.2f,
        )
    }

    // ── Layer 6: BPM value text ────────────────────────────────────────────
    // Drawn via drawContext.canvas so we can use nativeCanvas for text
    val textPaint = android.graphics.Paint().apply {
        isAntiAlias = true
        color       = android.graphics.Color.WHITE
        textAlign   = android.graphics.Paint.Align.CENTER
    }

    // BPM number  (e.g. "0.0")
    val bpmString  = "%.1f".format(bpm)
    val numSize    = platformR * 0.38f
    textPaint.textSize = numSize
    textPaint.typeface = android.graphics.Typeface.DEFAULT_BOLD
    drawContext.canvas.nativeCanvas.drawText(
        bpmString,
        cx,
        cy - platformR * 0.04f,
        textPaint,
    )

    // Separator line (gradient: orange → pink → purple)
    val lineHalf = platformR * 0.32f
    val lineY    = cy + platformR * 0.08f
    drawLine(
        brush       = Brush.horizontalGradient(
            colors  = listOf(Color(0xFFFF6D00), Color(0xFFE91E8C)),
            startX  = cx - lineHalf,
            endX    = cx + lineHalf,
        ),
        start       = Offset(cx - lineHalf, lineY),
        end         = Offset(cx + lineHalf, lineY),
        strokeWidth = 2.5f,
        cap         = StrokeCap.Round,
    )

    // "BPM" label
    val labelSize = platformR * 0.28f
    textPaint.textSize = labelSize
    textPaint.typeface = android.graphics.Typeface.DEFAULT
    textPaint.color    = android.graphics.Color.WHITE
    drawContext.canvas.nativeCanvas.drawText(
        "BPM",
        cx,
        cy + platformR * 0.46f,
        textPaint,
    )

    // ── Layer 7: subtle inner shadow border on platform ───────────────────
    drawCircle(
        color  = Color(0xFF555555),
        radius = platformR,
        center = Offset(cx, cy),
        style  = Stroke(width = 1.5f),
    )
}