package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DjVerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    startFromMiddle: Boolean = false,
    railColor: Color = Color(0xFF00BFFF),
    knobColor: Color = Color(0xFF00BFFF),
    negativeColor: Color? = null,
    hasBorder: Boolean = false,
    title: String? = null,
    trackWidth: Dp = 3.dp,
    knobWidth: Dp = 56.dp,
    knobHeight: Dp = 18.dp,
    tickCount: Int = 24,
) {
    val minVal = if (startFromMiddle) -50f else 0f
    val maxVal = if (startFromMiddle) 50f else 100f
    val coercedValue = value.coerceIn(minVal, maxVal)
    val fraction = (coercedValue - minVal) / (maxVal - minVal)

    val panelShape = RoundedCornerShape(6.dp)

    val outerModifier = if (hasBorder) {
        modifier
            .clip(panelShape)
            .background(Color.Black.copy(alpha = 0.3f), panelShape)
            .border(1.dp, Color(0xFF333333), panelShape)
            .padding(horizontal = 10.dp, vertical = 14.dp)
    } else {
        modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = outerModifier,
    ) {
        VerticalTrack(
            fraction = fraction,
            startFromMiddle = startFromMiddle,
            railColor = railColor,
            knobColor = knobColor,
            negativeColor = negativeColor,
            trackWidth = trackWidth,
            knobWidth = knobWidth,
            knobHeight = knobHeight,
            tickCount = tickCount,
            title = title,
            onDragFraction = { f ->
                val newFraction = (1f - f).coerceIn(0f, 1f)
                onValueChange(minVal + newFraction * (maxVal - minVal))
            },
        )
    }
}

@Composable
private fun VerticalTrack(
    fraction: Float,
    startFromMiddle: Boolean,
    railColor: Color,
    knobColor: Color,
    negativeColor: Color?,
    trackWidth: Dp,
    knobWidth: Dp,
    knobHeight: Dp,
    tickCount: Int,
    title: String?,
    onDragFraction: (Float) -> Unit,
) {
    val trackSizePx = remember { mutableStateOf(IntSize.Zero) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(knobWidth + 24.dp)
                .fillMaxHeight()
                .onSizeChanged { trackSizePx.value = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val f = change.position.y / trackSizePx.value.height.toFloat()
                        onDragFraction(f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val f = offset.y / trackSizePx.value.height.toFloat()
                        onDragFraction(f)
                    }
                }
                .drawBehind {
                    drawVerticalSlider(
                        cx = size.width / 2f,
                        trackH = size.height,
                        tw = trackWidth.toPx(),
                        kw = knobWidth.toPx(),
                        kh = knobHeight.toPx(),
                        knobY = (1f - fraction) * size.height,
                        fraction = fraction,
                        startFromMiddle = startFromMiddle,
                        railColor = railColor,
                        knobColor = knobColor,
                        negativeColor = negativeColor,
                        tickCount = tickCount,
                    )
                }
        )

        if (title != null) {
            Text(
                text = title,
                color = Color(0xFF888888),
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .padding(start = 2.dp)
                    .layout { measurable, constraints ->
                        val c = constraints.copy(
                            minWidth = 0, minHeight = 0,
                            maxWidth = constraints.maxHeight,
                            maxHeight = constraints.maxWidth,
                        )
                        val placeable = measurable.measure(c)
                        layout(placeable.height, placeable.width) {
                            placeable.place(
                                x = -(placeable.width / 2 - placeable.height / 2),
                                y = -(placeable.height / 2 - placeable.width / 2),
                            )
                        }
                    }
                    .graphicsLayer { rotationZ = 90f },
            )
        }
    }
}

private fun DrawScope.drawVerticalSlider(
    cx: Float,
    trackH: Float,
    tw: Float,
    kw: Float,
    kh: Float,
    knobY: Float,
    fraction: Float,
    startFromMiddle: Boolean,
    railColor: Color,
    knobColor: Color,
    negativeColor: Color?,
    tickCount: Int,
) {
    // ── Tick marks: 5 large + 4 small between each ────────────────────
    val railLeft = cx - tw / 2f
    val railRight = cx + tw / 2f
    val tickGap = 5f
    val totalPositions = 20  // 4 large intervals × 5 subdivisions

    for (i in 0..totalPositions) {
        val tickY = i * (trackH / totalPositions)
        val isMajor = i % 5 == 0
        val tickW = if (isMajor) kw * 0.28f else kw * 0.15f
        val tickH = if (isMajor) 2.5f else 1.5f
        val tickColor = if (isMajor) Color(0xFF555555) else Color(0xFF333333)

        // Left ticks
        drawRect(
            color = tickColor,
            topLeft = Offset(railLeft - tickGap - tickW, tickY - tickH / 2),
            size = Size(tickW, tickH),
        )
        // Right ticks
        drawRect(
            color = tickColor,
            topLeft = Offset(railRight + tickGap, tickY - tickH / 2),
            size = Size(tickW, tickH),
        )
    }

    // ── Rail border (thin light outline for recessed 3D look) ────────────
    val borderPad = 1.5f
    val railBorderRadius = CornerRadius((tw + borderPad * 2) / 2)
    drawRoundRect(
        color = Color(0xFF555555),
        topLeft = Offset(cx - tw / 2 - borderPad, -borderPad),
        size = Size(tw + borderPad * 2, trackH + borderPad * 2),
        cornerRadius = railBorderRadius,
        style = Stroke(width = 1f),
    )

    // ── Background (unlit) rail ──────────────────────────────────────────
    val trackRadius = CornerRadius(tw / 2)
    drawRoundRect(
        color = Color(0xFF1A1A1A),
        topLeft = Offset(cx - tw / 2, 0f),
        size = Size(tw, trackH),
        cornerRadius = trackRadius,
    )

    // ── Colored (lit) portion ────────────────────────────────────────────
    if (startFromMiddle) {
        val midY = trackH / 2f
        if (fraction >= 0.5f) {
            drawRoundRect(
                color = railColor,
                topLeft = Offset(cx - tw / 2, knobY),
                size = Size(tw, midY - knobY),
                cornerRadius = trackRadius,
            )
        } else {
            val fillColor = negativeColor ?: railColor
            drawRoundRect(
                color = fillColor,
                topLeft = Offset(cx - tw / 2, midY),
                size = Size(tw, knobY - midY),
                cornerRadius = trackRadius,
            )
        }
        // center tick mark
        drawRect(
            color = Color(0xFF555555),
            topLeft = Offset(cx - kw * 0.4f, midY - 1f),
            size = Size(kw * 0.8f, 2f),
        )
    } else {
        drawRoundRect(
            color = railColor,
            topLeft = Offset(cx - tw / 2, knobY),
            size = Size(tw, trackH - knobY),
            cornerRadius = trackRadius,
        )
    }

    // ── Knob thumb ───────────────────────────────────────────────────────
    drawSliderKnob(
        knobLeft = cx - kw / 2,
        knobTop = knobY - kh / 2,
        kw = kw,
        kh = kh,
        knobColor = knobColor,
        isVertical = true,
        knobCenter = knobY,
        cx = cx,
    )
}

internal fun DrawScope.drawSliderKnob(
    knobLeft: Float,
    knobTop: Float,
    kw: Float,
    kh: Float,
    knobColor: Color,
    isVertical: Boolean,
    knobCenter: Float,  // knobY for vertical, knobX for horizontal
    cx: Float,          // centerX for vertical, centerY for horizontal
) {
    val knobR = CornerRadius(3f, 3f)

    // Body — premium metallic gradient (light center, dark edges)
    val bodyBrush = if (isVertical) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF5A5A5A),
                0.12f to Color(0xFF626262),
                0.40f to Color(0xFF6E6E6E),
                0.60f to Color(0xFF585858),
                0.88f to Color(0xFF353535),
                1.00f to Color(0xFF222222),
            ),
            startY = knobTop,
            endY = knobTop + kh,
        )
    } else {
        Brush.horizontalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF5A5A5A),
                0.12f to Color(0xFF626262),
                0.40f to Color(0xFF6E6E6E),
                0.60f to Color(0xFF585858),
                0.88f to Color(0xFF353535),
                1.00f to Color(0xFF222222),
            ),
            startX = knobLeft,
            endX = knobLeft + kw,
        )
    }

    drawRoundRect(
        brush = bodyBrush,
        topLeft = Offset(knobLeft, knobTop),
        size = Size(kw, kh),
        cornerRadius = knobR,
    )

    // Inner highlight border (silver frame effect)
    drawRoundRect(
        color = Color.White.copy(alpha = 0.18f),
        topLeft = Offset(knobLeft + 1.5f, knobTop + 1.5f),
        size = Size(kw - 3f, kh - 3f),
        cornerRadius = CornerRadius(2f, 2f),
        style = Stroke(width = 1f),
    )

    // Colored center stripe
    if (isVertical) {
        val stripeH = maxOf(kh * 0.13f, 2.5f)
        drawRoundRect(
            color = knobColor,
            topLeft = Offset(knobLeft + 4f, knobCenter - stripeH / 2),
            size = Size(kw - 8f, stripeH),
            cornerRadius = CornerRadius(1f, 1f),
        )
    } else {
        val stripeW = maxOf(kw * 0.13f, 2.5f)
        drawRoundRect(
            color = knobColor,
            topLeft = Offset(knobCenter - stripeW / 2, knobTop + 4f),
            size = Size(stripeW, kh - 8f),
            cornerRadius = CornerRadius(1f, 1f),
        )
    }

    // Outer border
    drawRoundRect(
        color = Color(0xFF777777),
        topLeft = Offset(knobLeft, knobTop),
        size = Size(kw, kh),
        cornerRadius = knobR,
        style = Stroke(width = 1.2f),
    )
}
