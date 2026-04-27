package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun VuMeter(
    value: Float,
    modifier: Modifier = Modifier,
    width: Dp = 14.dp,
    height: Dp = 120.dp,
    gap: Dp = 2.dp,
    cornerRadius: Dp = 0.dp,
) {
    val clamped = value.coerceIn(0f, 1f)
    // How many segments (from the bottom) are lit
    val litCount = (clamped * 10f).toInt().coerceIn(0, 10)

    // Colors from bottom (green) to top (red) — 10 entries
    val activeColors = listOf(
        Color(0xFF00C800), // 1 - bottom bright green
        Color(0xFF14C000),
        Color(0xFF4CAF00),
        Color(0xFF6EA000),
        Color(0xFF8C9000),
        Color(0xFFAA7800),
        Color(0xFFBB5500),
        Color(0xFFCC3300),
        Color(0xFFCC1500),
        Color(0xFFDD0000), // 10 - top bright red
    )

    val dimColors = listOf(
        Color(0xFF003200),
        Color(0xFF023000),
        Color(0xFF102800),
        Color(0xFF182000),
        Color(0xFF221C00),
        Color(0xFF2A1400),
        Color(0xFF2C0C00),
        Color(0xFF2E0600),
        Color(0xFF2E0200),
        Color(0xFF300000),
    )

    val shape = RoundedCornerShape(cornerRadius)

    Column(
        verticalArrangement = Arrangement.spacedBy(gap),
        modifier = modifier
            .width(width)
            .height(height),
    ) {
        // Draw top → bottom (index 0 = top = red, index 9 = bottom = green)
        for (i in 9 downTo 0) {
            // segment index from bottom: bottomIndex 0 = segment i=9
            val bottomIndex = 9 - i  // 0..9 from bottom
            val isLit = bottomIndex < litCount

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        color = if (isLit) activeColors[i] else dimColors[i],
                        shape = shape,
                    )
            )
        }
    }
}