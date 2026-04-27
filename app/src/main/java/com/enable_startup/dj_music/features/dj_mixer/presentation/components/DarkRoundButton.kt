package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DarkRoundButton(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    content: DarkRoundButtonContent,
    hasToggleState: Boolean = true,
    isOn: Boolean = true,
    onClick: () -> Unit = {},
) {
    val contentColor = when {
        !hasToggleState -> Color.White
        isOn -> Color.White
        else -> Color(0xFFAAAAAA) // Lighter gray for better clarity
    }

    // Radial gradient centered at top-left → darker toward bottom-right
    val backgroundGradient = Brush.radialGradient(
        colors = listOf(
            Color(0xFF4D4D4D),
            Color(0xFF212121),
        ),
        center = Offset(size.value * 0.35f, size.value * 0.35f),
        radius = size.value * 1.2f,
    )

    // Darker border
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
            .background(brush = backgroundGradient, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
    ) {
        when (content) {
            is DarkRoundButtonContent.Icon -> {
                Icon(
                    painter = painterResource(id = content.resId),
                    contentDescription = content.contentDescription,
                    tint = contentColor,
                    modifier = Modifier.size(size * 0.60f),  // increased for clarity
                )
            }

            is DarkRoundButtonContent.Label -> {
                Text(
                    text = content.text,
                    color = contentColor,
                    fontSize = content.fontSize,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.offset(y = content.offsetY),
                )
            }
        }
    }
}

sealed class DarkRoundButtonContent {
    data class Icon(
        @DrawableRes val resId: Int,
        val contentDescription: String = "",
    ) : DarkRoundButtonContent()

    data class Label(
        val text: String,
        val fontSize: TextUnit = 14.sp,
        val offsetY: Dp = 0.dp,
    ) : DarkRoundButtonContent()
}