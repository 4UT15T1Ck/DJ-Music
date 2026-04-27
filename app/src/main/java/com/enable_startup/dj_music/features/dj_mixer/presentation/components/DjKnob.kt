package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*

@Composable
fun DjKnob(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 100.dp,
    knobFraction: Float = 0.72f,
    @DrawableRes knobImageRes: Int,
    arcColor: Color = Color(0xFF00BFFF),
    title: String? = null,
    arcStrokeWidth: Dp = 2.dp,
) {
    // ── Constants ────────────────────────────────────────────────────────────
    // All angles measured clockwise from 3-o'clock (standard Canvas convention).
    // The dead zone sits at the bottom. Arc start = 120° (= "7-o'clock"),
    // arc end = 60° next turn = 420° → sweep = 300°.
    val SWEEP_DEG   = 300f
    val START_DEG   = 120f   // clockwise from 3-o'clock = bottom-left
    val MAX_DEG     = 150f   // max rotation each side from center

    // fraction 0..1  (0 = leftmost, 0.5 = center, 1 = rightmost)
    val fraction = (value + 100f) / 200f          // -100→0, 0→0.5, 100→1

    // rotation of the entire knob from its neutral (center) position, degrees
    val knobRotation = (fraction - 0.5f) * 2f * MAX_DEG   // -150..+150

    // arrow sits outside knob when knobFraction ≤ 0.90, on the face otherwise
    val arrowOnFace = knobFraction >= 0.8f

    // Keep refs that the pointerInput coroutine can always read the latest from
    val currentValue by rememberUpdatedState(value)
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier,
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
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
                        // Snapshot the value at drag-start; accumulate locally
                        var accumulated = currentValue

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
                                val valueDelta = angleDelta * (200f / 300f)
                                accumulated = (accumulated + valueDelta).coerceIn(-100f, 100f)
                                currentOnValueChange(accumulated)
                            }
                        }
                    }
                }
                .drawWithContent {
                    // 1) Draw background: outer ring + dark knob bed + arc track + active arc
                    drawKnobBackground(
                        fraction       = fraction,
                        arcColor       = arcColor,
                        arcStrokeWidth = arcStrokeWidth.toPx(),
                        knobFraction   = knobFraction,
                        startDeg       = START_DEG,
                        sweepDeg       = SWEEP_DEG,
                    )

                    // 2) Draw the knob image (and any other child composables)
                    drawContent()

                    // 3) Draw the arrow indicator ON TOP of the knob image
                    drawKnobArrow(
                        knobRotation   = knobRotation,
                        arcColor       = arcColor,
                        arcStrokeWidth = arcStrokeWidth.toPx(),
                        knobFraction   = knobFraction,
                        arrowOnFace    = arrowOnFace,
                    )
                },
        ) {
            // ── Knob image (rotates with knob) ────────────────────────────
            Image(
                painter            = painterResource(id = knobImageRes),
                contentDescription = null,
                contentScale       = ContentScale.Fit,
                modifier           = Modifier
                    .size(size * knobFraction)
                    .graphicsLayer { rotationZ = knobRotation },
            )
        }

        // ── Label ─────────────────────────────────────────────────────────
        if (title != null) {
            Text(
                text          = title,
                color         = Color(0xFFAAAAAA),
                fontSize      = 8.sp,
                fontWeight    = FontWeight.Medium,
                letterSpacing = 1.3.sp,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Canvas drawing
// ---------------------------------------------------------------------------
private fun DrawScope.drawKnobBackground(
    fraction: Float,
    arcColor: Color,
    arcStrokeWidth: Float,
    knobFraction: Float,
    startDeg: Float,
    sweepDeg: Float,
) {
    val cx = size.width  / 2f
    val cy = size.height / 2f
    val radius = minOf(cx, cy)

    // ── Outer dark ring ───────────────────────────────────────────────────
    drawCircle(
        brush = Brush.radialGradient(
            colors     = listOf(Color(0xFF3A3A3A), Color(0xFF1A1A1A)),
            center     = Offset(cx, cy),
            radius     = radius,
        ),
        radius = radius,
        center = Offset(cx, cy),
    )

    // ── Dark knob bed (recessed circle behind the knob image) ────────────
    val bedRadius = radius * knobFraction * 0.56f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF101010), Color(0xFF000000)),
            center = Offset(cx, cy - bedRadius * 0.3f),   // offset highlight toward top
            radius = bedRadius,
        ),
        radius = bedRadius,
        center = Offset(cx, cy),
    )

    // ── Inactive arc track ────────────────────────────────────────────────
    val arcInset   = arcStrokeWidth / 2f + 2f
    val arcRect    = androidx.compose.ui.geometry.Rect(
        left   = arcInset,
        top    = arcInset,
        right  = size.width  - arcInset,
        bottom = size.height - arcInset,
    )
    drawArc(
        color       = Color(0xFF333333),
        startAngle  = startDeg,
        sweepAngle  = sweepDeg,
        useCenter   = false,
        topLeft     = Offset(arcRect.left, arcRect.top),
        size        = Size(arcRect.width, arcRect.height),
        style       = Stroke(width = arcStrokeWidth, cap = StrokeCap.Round),
    )

    // ── Active arc (from center/top toward current knob position) ────────
    val centerArcDeg = startDeg + sweepDeg / 2f   // = 270° (top)
    val activeStartDeg: Float
    val activeSweepDeg: Float
    if (fraction <= 0.5f) {
        val knobArcDeg = startDeg + fraction * sweepDeg
        activeStartDeg = knobArcDeg
        activeSweepDeg = centerArcDeg - knobArcDeg
    } else {
        val knobArcDeg = startDeg + fraction * sweepDeg
        activeStartDeg = centerArcDeg
        activeSweepDeg = knobArcDeg - centerArcDeg
    }
    if (activeSweepDeg > 0f) {
        drawArc(
            color      = arcColor,
            startAngle = activeStartDeg,
            sweepAngle = activeSweepDeg,
            useCenter  = false,
            topLeft    = Offset(arcRect.left, arcRect.top),
            size       = Size(arcRect.width, arcRect.height),
            style      = Stroke(width = arcStrokeWidth, cap = StrokeCap.Round),
        )
    }
}

private fun DrawScope.drawKnobArrow(
    knobRotation: Float,
    arcColor: Color,
    arcStrokeWidth: Float,
    knobFraction: Float,
    arrowOnFace: Boolean,
) {
    val cx = size.width  / 2f
    val cy = size.height / 2f
    val radius = minOf(cx, cy)
    val arcInset = arcStrokeWidth / 2f + 2f

    // knobRotation is degrees from center; top = -90° in canvas convention.
    val arrowAngleCanvas = Math.toRadians((knobRotation - 90.0))

    if (arrowOnFace) {
        // Arrow drawn on the knob face, close to edge of knob image
        val arrowR = radius * knobFraction * 0.70f
        drawArrow(
            cx            = cx,
            cy            = cy,
            angleRadians  = arrowAngleCanvas,
            tipRadius     = arrowR,
            color         = arcColor,
            arrowSize     = radius * 0.15f,
        )
    } else {
        // Arrow tip just inside the arc, with a small gap from knob image
        val arcInnerR  = radius - arcInset - arcStrokeWidth
        val arrowR     = arcInnerR - 2f    // tiny gap from the arc track
        drawArrow(
            cx            = cx,
            cy            = cy - 5f, // nudge arrow up slightly to visually center it in the gap
            angleRadians  = arrowAngleCanvas,
            tipRadius     = arrowR,
            color         = arcColor,
            arrowSize     = radius * 0.15f,
        )
    }
}

private fun DrawScope.drawArrow(
    cx: Float,
    cy: Float,
    angleRadians: Double,
    tipRadius: Float,
    color: Color,
    arrowSize: Float,
) {
    val tipX = cx + cos(angleRadians).toFloat() * tipRadius
    val tipY = cy + sin(angleRadians).toFloat() * tipRadius

    // Two base corners, perpendicular to the pointing direction
    val perpAngle = angleRadians + PI / 2
    val baseR     = tipRadius - arrowSize * 1.6f
    val baseCX    = cx + cos(angleRadians).toFloat() * baseR
    val baseCY    = cy + sin(angleRadians).toFloat() * baseR

    val halfBase = arrowSize * 0.55f
    val left  = Offset(
        baseCX + cos(perpAngle).toFloat() * halfBase,
        baseCY + sin(perpAngle).toFloat() * halfBase,
    )
    val right = Offset(
        baseCX - cos(perpAngle).toFloat() * halfBase,
        baseCY - sin(perpAngle).toFloat() * halfBase,
    )

    val path = Path().apply {
        moveTo(tipX, tipY)
        lineTo(left.x,  left.y)
        lineTo(right.x, right.y)
        close()
    }
    drawPath(path = path, color = color)
}