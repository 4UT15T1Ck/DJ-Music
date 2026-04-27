package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
fun DarkPillButton(
    content: DarkPillButtonContent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = Color.White,
    hasToggleState: Boolean = false,
    isActive: Boolean = true,
    width: Dp? = null,
    height: Dp = 36.dp,
    cornerRadius: Dp = 10.dp,
) {
    val contentColor = when {
        !hasToggleState -> activeColor
        isActive -> activeColor
        else -> Color(0xFF555555)
    }

    val shape = RoundedCornerShape(cornerRadius)

    // Top-left lighter, bottom-right darker — matches the gradient in the screenshots
    val backgroundGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF3A3A3A), Color(0xFF141414))
    )
    val borderGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF4A4A4A), Color(0xFF1E1E1E))
    )

    val sizeModifier = if (width != null) {
        Modifier
            .width(width)
            .height(height)
    } else {
        Modifier
            .defaultMinSize(minWidth = 56.dp)
            .height(height)
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .then(sizeModifier)
            // Outer drop shadow for depth
            .drawBehind {
                drawIntoCanvas { canvas ->
                    val paint = Paint().apply {
                        asFrameworkPaint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.TRANSPARENT
                            setShadowLayer(
                                8f, 0f, 4f,
                                android.graphics.Color.argb(160, 0, 0, 0)
                            )
                        }
                    }
                    canvas.drawRoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        radiusX = cornerRadius.toPx(),
                        radiusY = cornerRadius.toPx(),
                        paint = paint,
                    )
                }
            }
            .clip(shape)
            .border(width = 1.dp, brush = borderGradient, shape = shape)
            .background(brush = backgroundGradient)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
    ) {
        when (content) {
            is DarkPillButtonContent.Label -> Text(
                text = content.text,
                color = contentColor,
                fontSize = content.fontSize,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = content.letterSpacing,
            )

            is DarkPillButtonContent.Icon -> Icon(
                painter = painterResource(id = content.resId),
                contentDescription = content.contentDescription,
                tint = contentColor,
                modifier = Modifier.size(height * 0.52f),
            )
        }
    }
}

sealed class DarkPillButtonContent {
    data class Label(
        val text: String,
        val fontSize: TextUnit = 13.sp,
        val letterSpacing: TextUnit = 1.sp,
    ) : DarkPillButtonContent()

    data class Icon(
        @DrawableRes val resId: Int,
        val contentDescription: String = "",
    ) : DarkPillButtonContent()
}