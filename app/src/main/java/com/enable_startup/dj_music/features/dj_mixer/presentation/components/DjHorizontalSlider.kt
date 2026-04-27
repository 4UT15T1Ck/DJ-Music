package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DjHorizontalSlider(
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
    knobWidth: Dp = 26.dp,
    knobHeight: Dp = 16.dp,
    tickCount: Int = 16,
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
            .padding(horizontal = 14.dp, vertical = 10.dp)
    } else {
        modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = outerModifier,
    ) {
        HorizontalTrack(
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
                val newFraction = f.coerceIn(0f, 1f)
                onValueChange(minVal + newFraction * (maxVal - minVal))
            },
        )
    }
}

@Composable
private fun HorizontalTrack(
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

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(knobHeight + 24.dp)
                .onSizeChanged { trackSizePx.value = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        val f = change.position.x / trackSizePx.value.width.toFloat()
                        onDragFraction(f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val f = offset.x / trackSizePx.value.width.toFloat()
                        onDragFraction(f)
                    }
                }
                .drawBehind {
                    drawHorizontalSlider(
                        cy = size.height / 2f,
                        trackW = size.width,
                        tw = trackWidth.toPx(),
                        kw = knobWidth.toPx(),
                        kh = knobHeight.toPx(),
                        knobX = fraction * size.width,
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
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}


private fun DrawScope.drawHorizontalSlider(
    cy: Float,
    trackW: Float,
    tw: Float,
    kw: Float,
    kh: Float,
    knobX: Float,
    fraction: Float,
    startFromMiddle: Boolean,
    railColor: Color,
    knobColor: Color,
    negativeColor: Color?,
    tickCount: Int,
) {
    // ── Tick marks: 5 large + 4 small between each ────────────────────
    val railTop = cy - tw / 2f
    val railBottom = cy + tw / 2f
    val tickGap = 5f
    val totalPositions = 20  // 4 large intervals × 5 subdivisions

    for (i in 0..totalPositions) {
        val tickX = i * (trackW / totalPositions)
        val isMajor = i % 5 == 0
        val tickH = if (isMajor) kh * 0.28f else kh * 0.15f
        val tickW = if (isMajor) 2.5f else 1.5f
        val tickColor = if (isMajor) Color(0xFF555555) else Color(0xFF333333)

        // Top ticks
        drawRect(
            color = tickColor,
            topLeft = Offset(tickX - tickW / 2, railTop - tickGap - tickH),
            size = Size(tickW, tickH),
        )
        // Bottom ticks
        drawRect(
            color = tickColor,
            topLeft = Offset(tickX - tickW / 2, railBottom + tickGap),
            size = Size(tickW, tickH),
        )
    }

    // ── Rail border (thin light outline for recessed 3D look) ────────────
    val borderPad = 1.5f
    val railBorderRadius = CornerRadius((tw + borderPad * 2) / 2)
    drawRoundRect(
        color = Color(0xFF555555),
        topLeft = Offset(-borderPad, cy - tw / 2 - borderPad),
        size = Size(trackW + borderPad * 2, tw + borderPad * 2),
        cornerRadius = railBorderRadius,
        style = Stroke(width = 1f),
    )

    // ── Background (unlit) rail ──────────────────────────────────────────
    val trackRadius = CornerRadius(tw / 2)
    drawRoundRect(
        color = Color(0xFF1A1A1A),
        topLeft = Offset(0f, cy - tw / 2),
        size = Size(trackW, tw),
        cornerRadius = trackRadius,
    )

    // ── Colored (lit) portion ────────────────────────────────────────────
    if (startFromMiddle) {
        // Left side: railColor from left end to knob
        if (knobX > 0f) {
            drawRoundRect(
                color = railColor,
                topLeft = Offset(0f, cy - tw / 2),
                size = Size(knobX, tw),
                cornerRadius = trackRadius,
            )
        }
        // Right side: negativeColor (or railColor) from knob to right end
        val rightFillColor = negativeColor ?: railColor
        if (knobX < trackW) {
            drawRoundRect(
                color = rightFillColor,
                topLeft = Offset(knobX, cy - tw / 2),
                size = Size(trackW - knobX, tw),
                cornerRadius = trackRadius,
            )
        }
    } else {
        drawRoundRect(
            color = railColor,
            topLeft = Offset(0f, cy - tw / 2),
            size = Size(knobX, tw),
            cornerRadius = trackRadius,
        )
    }

    // ── Knob thumb ───────────────────────────────────────────────────────
    drawSliderKnob(
        knobLeft = knobX - kw / 2,
        knobTop = cy - kh / 2,
        kw = kw,
        kh = kh,
        knobColor = knobColor,
        isVertical = false,
        knobCenter = knobX,
        cx = cy,
    )
}
