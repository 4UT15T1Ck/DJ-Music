package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.*
import kotlin.random.Random


data class WaveformData(
    val samples: List<Float>,
    val playheadFraction: Float = 0f,
    val color: Color = Color(0xFF2979FF),
)

object WaveformMock {
    private fun generate(
        sampleCount: Int = 200,
        color: Color = Color(0xFF2979FF),
        seed: Long = 42L,
    ): WaveformData {
        val rng = Random(seed)
        val samples = List(sampleCount) { i ->
            val pos = i / sampleCount.toFloat()
            // Shape: quiet intro + loud body + quiet outro
            val envelope = when {
                pos < 0.08f -> pos / 0.08f * 0.4f
                pos < 0.15f -> 0.4f + (pos - 0.08f) / 0.07f * 0.5f
                pos < 0.75f -> 0.6f + rng.nextFloat() * 0.4f
                pos < 0.85f -> 0.3f + rng.nextFloat() * 0.3f
                else        -> (1f - pos) / 0.15f * 0.35f
            }
            (envelope * (0.5f + rng.nextFloat() * 0.5f)).coerceIn(0f, 1f)
        }
        return WaveformData(samples = samples, color = color)
    }

    fun empty(color: Color = Color(0xFF2979FF)) =
        WaveformData(samples = emptyList(), color = color)

    // Deck presets
    val leftDeck  get() = generate(color = Color(0xFF2979FF), seed = 11L)
    val rightDeck get() = generate(color = Color(0xFFFF1744), seed = 99L)
}

@Composable
fun DeckWaveform(
    data: WaveformData,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawBehind {
                drawDeckWaveform(data = data)
            }
    )
}

@Composable
fun MergedWaveform(
    leftData: WaveformData,
    rightData: WaveformData,
    modifier: Modifier = Modifier,
    height: Dp = 28.dp,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .drawBehind {
                drawMergedWaveform(leftData = leftData, rightData = rightData)
            }
    )
}

private fun DrawScope.drawDeckWaveform(data: WaveformData) {
    val w = size.width
    val h = size.height
    val cx = h / 2f


    if (data.samples.isEmpty()) {
        // Flat center line for empty / no track
        drawLine(
            color       = data.color.copy(alpha = 0.25f),
            start       = Offset(0f, cx),
            end         = Offset(w, cx),
            strokeWidth = 1f,
        )
    } else {
        val barCount  = data.samples.size
        val barWidth  = (w / barCount).coerceAtLeast(1f)
        val gap       = (barWidth * 0.25f).coerceAtMost(2f)
        val playheadX = w * data.playheadFraction.coerceIn(0f, 1f)

        data.samples.forEachIndexed { i, amp ->
            val x       = i * barWidth
            val barH    = (amp * h * 0.85f).coerceAtLeast(1f)
            val top     = cx - barH / 2f
            val isPast  = x < playheadX

            drawRect(
                color   = if (isPast) data.color else data.color.copy(alpha = 0.35f),
                topLeft = Offset(x + gap / 2f, top),
                size    = Size((barWidth - gap).coerceAtLeast(1f), barH),
            )
        }
    }

    // Tick marks along top
    val tickCount = 16
    for (i in 0..tickCount) {
        val x = w * i / tickCount
        drawLine(
            color       = Color(0xFF333333),
            start       = Offset(x, 0f),
            end         = Offset(x, h * 0.22f),
            strokeWidth = 1f,
        )
    }

    // Red playhead
    val playX = w * data.playheadFraction.coerceIn(0f, 1f)
    drawLine(
        color       = Color(0xFFFF1744),
        start       = Offset(playX, 0f),
        end         = Offset(playX, h),
        strokeWidth = 2f,
    )
}

private fun DrawScope.drawMergedWaveform(
    leftData: WaveformData,
    rightData: WaveformData,
) {
    val w  = size.width
    val h  = size.height
    val midY = h / 2f

    // Left deck — top half (mirrored downward from midY)
    drawWaveformHalf(
        samples    = leftData.samples,
        color      = leftData.color,
        startY     = 0f,
        halfH      = midY,
        playheadFraction = leftData.playheadFraction,
        flipDown   = false,
        totalW     = w,
    )

    // Right deck — bottom half
    drawWaveformHalf(
        samples    = rightData.samples,
        color      = rightData.color,
        startY     = midY,
        halfH      = midY,
        playheadFraction = rightData.playheadFraction,
        flipDown   = true,
        totalW     = w,
    )

    // Center divider
    drawLine(
        color       = Color(0xFF222222),
        start       = Offset(0f, midY),
        end         = Offset(w, midY),
        strokeWidth = 1f,
    )

    // Shared red playhead (use left deck's position for the overview)
    val playX = w * leftData.playheadFraction.coerceIn(0f, 1f)
    drawLine(
        color       = Color(0xFFFF1744),
        start       = Offset(playX, 0f),
        end         = Offset(playX, h),
        strokeWidth = 2f,
    )

    // Tick marks
    val tickCount = 20
    for (i in 0..tickCount) {
        val x = w * i / tickCount
        drawLine(
            color       = Color(0xFF2A2A2A),
            start       = Offset(x, 0f),
            end         = Offset(x, h),
            strokeWidth = 0.8f,
        )
    }
}

private fun DrawScope.drawWaveformHalf(
    samples: List<Float>,
    color: Color,
    startY: Float,
    halfH: Float,
    playheadFraction: Float,
    flipDown: Boolean,
    totalW: Float,
) {
    if (samples.isEmpty()) {
        drawLine(
            color       = color.copy(alpha = 0.2f),
            start       = Offset(0f, startY + halfH / 2f),
            end         = Offset(totalW, startY + halfH / 2f),
            strokeWidth = 1f,
        )
        return
    }

    val barCount = samples.size
    val barWidth = (totalW / barCount).coerceAtLeast(1f)
    val gap      = (barWidth * 0.2f).coerceAtMost(1.5f)
    val playX    = totalW * playheadFraction.coerceIn(0f, 1f)

    samples.forEachIndexed { i, amp ->
        val x    = i * barWidth
        val barH = (amp * halfH * 0.9f).coerceAtLeast(1f)
        val top  = if (flipDown) startY else startY + halfH - barH
        val isPast = x < playX

        drawRect(
            color   = if (isPast) color else color.copy(alpha = 0.3f),
            topLeft = Offset(x + gap / 2f, top),
            size    = Size((barWidth - gap).coerceAtLeast(1f), barH),
        )
    }
}
