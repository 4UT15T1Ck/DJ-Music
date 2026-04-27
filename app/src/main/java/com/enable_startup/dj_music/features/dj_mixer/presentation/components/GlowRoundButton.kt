package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

sealed class GlowRoundButtonContent {
    data class Icon(
        @DrawableRes val iconOn: Int,
        @DrawableRes val iconOff: Int? = null,
        val contentDesc: String = "",
    ) : GlowRoundButtonContent()

    data class Label(
        val text: String,
        val fontSize: TextUnit = 14.sp,
        val fontWeight: FontWeight = FontWeight.Bold,
    ) : GlowRoundButtonContent()
}

@Composable
fun GlowRoundButton(
    content: GlowRoundButtonContent,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    borderColorStart: Color = Color(0xFF76FF03),
    borderColorEnd: Color = Color(0xFFCCFF00),
    hasToggleState: Boolean = false,
    isOn: Boolean = true,
    onClick: () -> Unit = {},
) {
    val borderAlpha = if (!hasToggleState || isOn) 1f else 0.35f

    val ringBrush = Brush.sweepGradient(
        colors = listOf(
            borderColorStart.copy(alpha = borderAlpha),
            borderColorEnd.copy(alpha = borderAlpha),
            borderColorStart.copy(alpha = borderAlpha),
        )
    )

    // Metallic body: top-left→bottom-right, darker→lighter→darker
    val bodyGradient = Brush.linearGradient(
        colorStops = arrayOf(
            0.00f to Color(0xFF2A2A2A),
            0.25f to Color(0xFF3E3E3E),
            0.50f to Color(0xFF4A4A4A),
            0.75f to Color(0xFF3A3A3A),
            1.00f to Color(0xFF1A1A1A),
        ),
        start = Offset.Zero,
        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY),
    )

    val ringThickness = size * 0.06f   // thinner border
    val innerSize = size - ringThickness * 2

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            // No outer shadow — clean look
            .clip(CircleShape)
            .background(brush = ringBrush, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
    ) {
        // Inner body with metallic gradient + thin inner border
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(innerSize)
                .clip(CircleShape)
                .background(brush = bodyGradient, shape = CircleShape)
                .drawBehind {
                    // Thin inner highlight ring
                    drawCircle(
                        color = Color(0xFF666666),
                        radius = this.size.width / 2f - 0.5f,
                        style = Stroke(width = 1f),
                    )
                }
        ) {
            when (content) {
                is GlowRoundButtonContent.Icon -> {
                    val activeIcon = if (!hasToggleState || isOn)
                        content.iconOn
                    else
                        content.iconOff ?: content.iconOn

                    Icon(
                        painter = painterResource(id = activeIcon),
                        contentDescription = content.contentDesc,
                        tint = Color.White,
                        modifier = Modifier.size(innerSize * 0.40f),
                    )
                }

                is GlowRoundButtonContent.Label -> {
                    Text(
                        text = content.text,
                        color = Color.White,
                        fontSize = content.fontSize,
                        fontWeight = content.fontWeight,
                    )
                }
            }
        }
    }
}