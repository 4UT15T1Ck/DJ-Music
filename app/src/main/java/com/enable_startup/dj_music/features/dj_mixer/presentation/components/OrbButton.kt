package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun OrbButton(
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    contentRatio: Float = 0.65f,
) {
    val clampedRatio = contentRatio.coerceIn(0.2f, 1.0f)
    val mainColor = colors.firstOrNull() ?: Color.White

    val borderGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF3A3A3A),
            Color(0xFF0E0E0E),
        )
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(
                width = 3.dp,
                brush = borderGradient,
                shape = CircleShape,
            )
            .background(Color(0xFF444444))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
    ) {
        // Inner orb
        Box(
            modifier = Modifier
                .size(size * clampedRatio)
                .clip(CircleShape)
                // Radial gradient centered at top-left → darkens toward bottom-right
                .background(
                    brush = if (colors.size > 1) {
                        // User provided custom multi-color gradient (softer stops)
                        Brush.radialGradient(
                            colors = colors,
                            center = Offset(
                                size.value * clampedRatio * 0.35f,
                                size.value * clampedRatio * 0.35f,
                            ),
                            radius = size.value * clampedRatio * 1.2f,
                        )
                    } else {
                        // Auto-generate softer gradient from single color
                        Brush.radialGradient(
                            colorStops = arrayOf(
                                0.0f to lighten(mainColor, 0.3f),
                                0.5f to mainColor,
                                1.0f to darken(mainColor, 0.3f),
                            ),
                            center = Offset(
                                size.value * clampedRatio * 0.35f,
                                size.value * clampedRatio * 0.35f,
                            ),
                            radius = size.value * clampedRatio * 1.2f,
                        )
                    },
                    shape = CircleShape,
                )
        )
    }
}

internal fun lighten(color: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = color.red + (1f - color.red) * f,
        green = color.green + (1f - color.green) * f,
        blue = color.blue + (1f - color.blue) * f,
        alpha = color.alpha,
    )
}

internal fun darken(color: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = color.red * (1f - f),
        green = color.green * (1f - f),
        blue = color.blue * (1f - f),
        alpha = color.alpha,
    )
}