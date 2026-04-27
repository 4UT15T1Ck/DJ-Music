package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class PadMode {
    HOT_CUES,   // multi-select
    LOOP,       // single-select max 1
    SAMPLER1,   // fire-and-forget (no selection state)
    SAMPLER2,   // fire-and-forget
}

val defaultPadLabels: Map<PadMode, List<String>> = mapOf(
    PadMode.HOT_CUES to listOf("1", "2", "3", "4", "5", "6", "7", "8"),
    PadMode.LOOP to listOf("1/8", "1/4", "1/2", "1", "2", "4", "8", "16"),
    PadMode.SAMPLER1 to listOf("1", "2", "3", "4", "5", "6", "7", "8"),
    PadMode.SAMPLER2 to listOf("1", "2", "3", "4", "5", "6", "7", "8"),
)

private val padColors = listOf(
    Color(0xFFAA00FF), // 1 purple
    Color(0xFFFF1493), // 2 pink
    Color(0xFF00BCD4), // 3 cyan
    Color(0xFF00E676), // 4 green
    Color(0xFFFFD600), // 5 yellow
    Color(0xFF2979FF), // 6 blue
    Color(0xFFFF1744), // 7 red
    Color(0xFFAA00FF), // 8 purple
)

// Mode tab colors
private val modeColors = mapOf(
    PadMode.HOT_CUES to Color(0xFF00BFA5), // teal
    PadMode.LOOP to Color(0xFFFF6D00), // orange
    PadMode.SAMPLER1 to Color(0xFF2979FF), // blue
    PadMode.SAMPLER2 to Color(0xFF2979FF), // blue
)


@Composable
fun NeonPadButton(
    modifier: Modifier = Modifier,
    label: String,
    borderColor: Color,
    isSelected: Boolean = false,
    onClick: () -> Unit,
    cornerRadius: Dp = 6.dp,
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bgColor = if (isSelected)
        borderColor.copy(alpha = 0.15f)
    else
        Color(0xFF0D0D0D)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                drawIntoCanvas { canvas ->
                    val paint = Paint().apply {
                        asFrameworkPaint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.TRANSPARENT
                            setShadowLayer(
                                if (isSelected) 10f else 6f,
                                0f, 0f,
                                borderColor
                                    .copy(alpha = if (isSelected) 0.8f else 0.5f)
                                    .toArgb()
                            )
                        }
                    }
                    canvas.drawRoundRect(
                        left = 0f, top = 0f,
                        right = size.width, bottom = size.height,
                        radiusX = cornerRadius.toPx(), radiusY = cornerRadius.toPx(),
                        paint = paint,
                    )
                }
            }
            .clip(shape)
            .background(bgColor, shape)
            .border(
                width = if (isSelected) 2.dp else 1.5.dp,
                color = borderColor,
                shape = shape,
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
    ) {
        AutoFitSingleLineText(
            text = label,
            color = Color.White,
            fontWeight = FontWeight.Medium,
            maxFontSize = 11.sp,
            minFontSize = 8.sp,
            modifier = Modifier.fillMaxWidth(0.9f),
        )
    }
}

@Composable
private fun ModeTab(
    label: String,
    color: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)
    val bg = if (isActive) color else Color.Transparent
    val textColor = if (isActive) Color.Black else Color.White

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(shape)
            .background(bg, shape)
            .border(1.dp, color, shape)
            .height(24.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 2.dp),
    ) {
        AutoFitSingleLineText(
            text = label,
            color = textColor,
            fontWeight = FontWeight.Bold,
            maxFontSize = 9.sp,
            minFontSize = 4.sp,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun TimerBadge(
    timerLabel: String,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .border(1.5.dp, Color(0xFF2979FF), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(
            text = timerLabel,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun AutoFitSingleLineText(
    text: String,
    color: Color,
    fontWeight: FontWeight,
    maxFontSize: androidx.compose.ui.unit.TextUnit,
    minFontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val textMeasurer = rememberTextMeasurer()
        val density = LocalDensity.current
        val maxWidthPx = with(density) { maxWidth.roundToPx() }

        var resolvedFontSize = maxFontSize
        var sizeSp = maxFontSize.value
        while (sizeSp >= minFontSize.value) {
            val candidateSize = sizeSp.sp
            val result = textMeasurer.measure(
                text = AnnotatedString(text),
                style = TextStyle(fontSize = candidateSize, fontWeight = fontWeight),
                softWrap = false,
                maxLines = 1,
            )
            if (result.size.width <= maxWidthPx) {
                resolvedFontSize = candidateSize
                break
            }
            sizeSp -= 0.5f
        }

        Text(
            text = text,
            color = color,
            fontSize = resolvedFontSize,
            fontWeight = fontWeight,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
fun PadSection(
    activeMode: PadMode,
    onModeChange: (PadMode) -> Unit,
    hotCueSelected: Set<Int>,
    onHotCueToggle: (Int) -> Unit,
    loopSelected: Int?,
    onLoopSelect: (Int) -> Unit,
    onSamplerClick: (PadMode, Int) -> Unit,
    modifier: Modifier = Modifier,
    padLabels: Map<PadMode, List<String>> = defaultPadLabels,
    timerLabel: String? = "2.5s",
    padHeight: Dp = 34.dp,
) {
    val currentLabels = padLabels[activeMode] ?: List(8) { (it + 1).toString() }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier,
    ) {
        // ── Row 1: timer badge ─────────────────────────────────────────────
        if (timerLabel != null) {
            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                TimerBadge(timerLabel = timerLabel)
            }
        }

        // ── Row 2: mode tabs ───────────────────────────────────────────────
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            PadMode.entries.forEach { mode ->
                ModeTab(
                    label = mode.name.replace("_", " "),
                    color = modeColors[mode] ?: Color.Gray,
                    isActive = mode == activeMode,
                    onClick = { onModeChange(mode) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // ── Rows 3-4: 4×2 pad grid ────────────────────────────────────────
        val rows = listOf(
            0..3,  // pads 1-4
            4..7,  // pads 5-8
        )
        rows.forEach { range ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                range.forEach { idx ->
                    val label = currentLabels.getOrElse(idx) { (idx + 1).toString() }
                    val borderColor = padColors[idx]

                    val isSelected = when (activeMode) {
                        PadMode.HOT_CUES -> idx in hotCueSelected
                        PadMode.LOOP -> idx == loopSelected
                        PadMode.SAMPLER1,
                        PadMode.SAMPLER2 -> false  // no persistent selection
                    }

                    NeonPadButton(
                        label = label,
                        borderColor = borderColor,
                        isSelected = isSelected,
                        onClick = {
                            when (activeMode) {
                                PadMode.HOT_CUES -> onHotCueToggle(idx)
                                PadMode.LOOP -> onLoopSelect(idx)
                                PadMode.SAMPLER1,
                                PadMode.SAMPLER2 -> onSamplerClick(activeMode, idx)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(padHeight),
                    )
                }
            }
        }
    }
}