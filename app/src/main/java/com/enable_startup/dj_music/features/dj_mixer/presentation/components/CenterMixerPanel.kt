package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enable_startup.dj_music.R

private val BlueColor = Color(0xFF00BFFF)
private val RightDeckColor = Color(0xFFFF1744)

@Composable
fun CenterMixerPanel(
    modifier: Modifier = Modifier,

    // FILTER knobs (left=blue, right=pink)
    leftFilter: Float = 0f,
    onLeftFilterChange: (Float) -> Unit = {},
    rightFilter: Float = 0f,
    onRightFilterChange: (Float) -> Unit = {},

    // GAIN knobs
    leftGain: Float = 0f,
    onLeftGainChange: (Float) -> Unit = {},
    rightGain: Float = 0f,
    onRightGainChange: (Float) -> Unit = {},

    // TREBLE knobs
    leftTreble: Float = 0f,
    onLeftTrebleChange: (Float) -> Unit = {},
    rightTreble: Float = 0f,
    onRightTrebleChange: (Float) -> Unit = {},

    // VOLUME (master)
    volume: Float = 0f,
    onVolumeChange: (Float) -> Unit = {},

    // VU meter levels
    leftVuLevel: Float = 0f,
    rightVuLevel: Float = 0f,

    // Channel faders
    leftFader: Float = 100f,
    onLeftFaderChange: (Float) -> Unit = {},
    rightFader: Float = 100f,
    onRightFaderChange: (Float) -> Unit = {},

    // MID knobs
    leftMid: Float = 0f,
    onLeftMidChange: (Float) -> Unit = {},
    rightMid: Float = 0f,
    onRightMidChange: (Float) -> Unit = {},

    // BASS knobs
    leftBass: Float = 0f,
    onLeftBassChange: (Float) -> Unit = {},
    rightBass: Float = 0f,
    onRightBassChange: (Float) -> Unit = {},

    // Source buttons
    onLeftSourceClick: () -> Unit = {},
    onRightSourceClick: () -> Unit = {},

    // Action bar
    onEqClick: () -> Unit = {},
    isRecording: Boolean = false,
    onRecClick: () -> Unit = {},
    onHeadphoneClick: () -> Unit = {},

    // Crossfader  -50..50 (0 = center)
    crossfader: Float = 0f,
    onCrossfaderChange: (Float) -> Unit = {},

    ) {

    // ── Read scale factor from CompositionLocal ─────────────────────────
    val s = LocalDjScale.current

    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(Color.Transparent),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = (6f * s).dp, vertical = (6f * s).dp),
        ) {
        // 1) Top component: 4 equal-size knobs in one row
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = (8f * s).dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width((52f * s).dp),
            ) {
                DjKnob(
                    value = leftFilter,
                    onValueChange = onLeftFilterChange,
                    size = (50f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = BlueColor,
                    title = "FILTER",
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width((52f * s).dp),
            ) {
                DjKnob(
                    value = leftGain,
                    onValueChange = onLeftGainChange,
                    size = (50f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = BlueColor,
                    title = "GAIN",
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width((52f * s).dp),
            ) {
                DjKnob(
                    value = rightGain,
                    onValueChange = onRightGainChange,
                    size = (50f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = RightDeckColor,
                    title = "GAIN",
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.width((52f * s).dp),
            ) {
                DjKnob(
                    value = rightFilter,
                    onValueChange = onRightFilterChange,
                    size = (50f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = RightDeckColor,
                    title = "FILTER",
                )
            }
        }

        // 2) Middle component: 3 columns
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = (8f * s).dp),
        ) {
            // Left column: EQ knobs + bass
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.fillMaxHeight(),
            ) {
                DjKnob(
                    value = leftTreble,
                    onValueChange = onLeftTrebleChange,
                    size = (44f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = BlueColor,
                    title = "TREBLE",
                )
                DjKnob(
                    value = leftMid,
                    onValueChange = onLeftMidChange,
                    size = (44f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = BlueColor,
                    title = "MID",
                )
                DjKnob(
                    value = leftBass,
                    onValueChange = onLeftBassChange,
                    size = (44f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = BlueColor,
                    title = "BASS",
                )
                SourceButton(color = BlueColor, onClick = onLeftSourceClick, scale = s)
            }

            // Middle column: VU + volume (top), thin channel faders (bottom)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                Row(
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    VuMeter(
                        value = leftVuLevel,
                        height = (66f * s).dp,
                        width = (10f * s).dp,
                    )

                    Box(
                        modifier = Modifier
                            .wrapContentHeight(Alignment.Top),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        DjKnob(
                            value = volume,
                            onValueChange = onVolumeChange,
                            size = (68f * s).dp,
                            knobFraction = 0.8f,
                            knobImageRes = R.drawable.dark_knob,
                            arcColor = BlueColor,
                            title = "VOLUME",
                            arcStrokeWidth = (3f * s).dp,
                        )
                    }

                    VuMeter(
                        value = rightVuLevel,
                        height = (66f * s).dp,
                        width = (10f * s).dp,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy((10f * s).dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = (8f * s).dp)
                        .height((190f * s).dp),
                ) {
                    DjVerticalSlider(
                        value = leftFader,
                        onValueChange = onLeftFaderChange,
                        startFromMiddle = false,
                        railColor = BlueColor,
                        knobColor = BlueColor,
                        hasBorder = false,
                        trackWidth = (2f * s).dp,
                        knobWidth = (32f * s).dp,
                        knobHeight = (18f * s).dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                    DjVerticalSlider(
                        value = rightFader,
                        onValueChange = onRightFaderChange,
                        startFromMiddle = false,
                        railColor = RightDeckColor,
                        knobColor = RightDeckColor,
                        hasBorder = false,
                        trackWidth = (2f * s).dp,
                        knobWidth = (32f * s).dp,
                        knobHeight = (18f * s).dp,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
            }

            // Right column: EQ knobs + bass
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.fillMaxHeight(),
            ) {
                DjKnob(
                    value = rightTreble,
                    onValueChange = onRightTrebleChange,
                    size = (44f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = RightDeckColor,
                    title = "TREBLE",
                )
                DjKnob(
                    value = rightMid,
                    onValueChange = onRightMidChange,
                    size = (44f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = RightDeckColor,
                    title = "MID",
                )
                DjKnob(
                    value = rightBass,
                    onValueChange = onRightBassChange,
                    size = (44f * s).dp,
                    knobFraction = 0.6f,
                    knobImageRes = R.drawable.knob,
                    arcColor = RightDeckColor,
                    title = "BASS",
                )
                SourceButton(color = RightDeckColor, onClick = onRightSourceClick, scale = s)
            }
        }

        // 3) Bottom component: action buttons row + crossfader row
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy((4f * s).dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy((6f * s).dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                DarkPillButton(
                    content = DarkPillButtonContent.Icon(R.drawable.tune, "EQ"),
                    onClick = onEqClick,
                    hasToggleState = false,
                    modifier = Modifier.weight(1f),
                    height = (30f * s).dp,
                )
                DarkPillButton(
                    content = DarkPillButtonContent.Label(
                        "REC",
                        fontSize = (11f * s).coerceAtLeast(7f).sp,
                        letterSpacing = (0.5f * s).sp
                    ),
                    activeColor = if (isRecording) Color(0xFFFF1744) else Color.White,
                    hasToggleState = true,
                    isActive = isRecording,
                    onClick = onRecClick,
                    modifier = Modifier.weight(1f),
                    height = (30f * s).dp,
                )
                DarkPillButton(
                    content = DarkPillButtonContent.Icon(R.drawable.bolt, "Headphone"),
                    onClick = onHeadphoneClick,
                    hasToggleState = false,
                    modifier = Modifier.weight(1f),
                    height = (30f * s).dp,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy((4f * s).dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = (6f * s).dp, vertical = (4f * s).dp),
            ) {
                Text("< A", color = Color.White, fontSize = (18f * s).coerceAtLeast(10f).sp, fontWeight = FontWeight.Bold)
                DjHorizontalSlider(
                    value = crossfader,
                    onValueChange = onCrossfaderChange,
                    startFromMiddle = true,
                    railColor = BlueColor,
                    knobColor = Color.White,
                    negativeColor = RightDeckColor,
                    hasBorder = false,
                    knobWidth = (16f * s).dp,
                    knobHeight = (26f * s).dp,
                    modifier = Modifier
                        .weight(1f)
                        .height((30f * s).dp),
                )
                Text("B >", color = Color.White, fontSize = (18f * s).coerceAtLeast(10f).sp, fontWeight = FontWeight.Bold)
        }
    }
}
    }
}


@Composable
private fun SourceButton(
    color: Color,
    onClick: () -> Unit,
    scale: Float,
) {
    val shape = RoundedCornerShape((8f * scale).dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = (48f * scale).dp, height = (36f * scale).dp)
            .background(Color(0xFF0D0D0D), shape)
            .border((1.5f * scale).dp, color, shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
    ) {
        Icon(
            painter = painterResource(id = R.drawable.music_note),
            contentDescription = "Source",
            tint = color,
            modifier = Modifier.size((24f * scale).dp),
        )
    }
}
