package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enable_startup.dj_music.R

@Composable
fun DeckPanel(
    modifier: Modifier = Modifier,
    isRight: Boolean = false,
    trackName: String = "Music",
    timer: String = "00:00",
    waveform: WaveformData = WaveformMock.empty(),
    onInClick: () -> Unit = {},
    onOutClick: () -> Unit = {},
    onReloopClick: () -> Unit = {},
    jogRotation: Float = 0f,
    onJogRotation: (Float) -> Unit = {},
    bpm: Float = 0f,
    onPitchMinus: () -> Unit = {},
    onPitchPlus: () -> Unit = {},
    isSynced: Boolean = false,
    onSyncToggle: () -> Unit = {},
    onPitchToggle: () -> Unit = {},
    tempo: Float = 0f,
    onTempoChange: (Float) -> Unit = {},
    repeatMode: RepeatMode = RepeatMode.REPEAT_ALL,
    onRepeatClick: () -> Unit = {},
    isShuffleOn: Boolean = false,
    onShuffleToggle: () -> Unit = {},
    onPrevTrack: () -> Unit = {},
    onNextTrack: () -> Unit = {},
    isPlaying: Boolean = false,
    onPlayToggle: () -> Unit = {},
    onCueClick: () -> Unit = {},
    padMode: PadMode = PadMode.HOT_CUES,
    onPadModeChange: (PadMode) -> Unit = {},
    hotCueSelected: Set<Int> = emptySet(),
    onHotCueToggle: (Int) -> Unit = {},
    loopSelected: Int? = null,
    onLoopSelect: (Int) -> Unit = {},
    onSamplerClick: (PadMode, Int) -> Unit = { _, _ -> },
    padLabels: Map<PadMode, List<String>> = defaultPadLabels,
    timerLabel: String = "2.5s",
    onResetClick: () -> Unit = {},
    onFxClick: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    val deckColor = if (isRight) Color(0xFFFF1744) else Color(0xFF00BFFF)

    // ── Read scale factor from CompositionLocal ─────────────────────────
    val s = LocalDjScale.current

    // Base layer: transparent background to define panel bounds
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent),
    ) {

        // LAYER 0 — deck waveform strip with bordered panel style
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height((34f * s).dp)
                .background(Color.Black.copy(alpha = 0.5f)),
        ) {
            DeckWaveform(
                data = waveform,
                modifier = Modifier.fillMaxSize(),
                height = (34f * s).dp,
            )
            Spacer(
                Modifier
                    .align(Alignment.BottomCenter)
                    .height((1.5f * s).dp)
                    .fillMaxWidth()
                    .background(Color(0xFF3A3A3A)))
        }

        // LAYER 1 — Jog wheel: horizontally centered, vertically centered
        DjJogWheel(
            rotation = jogRotation,
            onRotationChange = onJogRotation,
            bpm = bpm,
            size = (200f * s).dp,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-20f * s).dp),
        )

        // LAYER 2 — Top row: IN/OUT/RELOOP (left) and +/- (right)
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(top = (36f * s).dp, start = (4f * s).dp, end = (4f * s).dp),
        ) {
            if (!isRight) {
                InOutReloopSection(
                    onInClick = onInClick,
                    onOutClick = onOutClick,
                    onReloopClick = onReloopClick,
                    scale = s,
                )
                PitchBendButtons(
                    onPitchMinus = onPitchMinus,
                    onPitchPlus = onPitchPlus,
                    scale = s,
                )
            } else {
                PitchBendButtons(
                    onPitchMinus = onPitchMinus,
                    onPitchPlus = onPitchPlus,
                    scale = s,
                )
                InOutReloopSection(
                    onInClick = onInClick,
                    onOutClick = onOutClick,
                    onReloopClick = onReloopClick,
                    scale = s,
                )
            }
        }

        // LAYER 3 — Controls: two columns, spaced to left and right edges
        //           Layout mirrors for right deck
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = (112f * s).dp, // clear header + top action row
                    bottom = (4f * s).dp,
                    start = (8f * s).dp,
                    end = (8f * s).dp,
                ),
        ) {
            if (!isRight) {
                LeftControlColumn(
                    repeatMode = repeatMode,
                    onRepeatClick = onRepeatClick,
                    isShuffleOn = isShuffleOn,
                    onShuffleToggle = onShuffleToggle,
                    onPrevTrack = onPrevTrack,
                    onNextTrack = onNextTrack,
                    onCueClick = onCueClick,
                    isPlaying = isPlaying,
                    onPlayToggle = onPlayToggle,
                    scale = s,
                )
                Spacer(Modifier.weight(1f)) // let jog wheel breathe
                RightControlColumn(
                    deckColor = deckColor,
                    isSynced = isSynced,
                    onSyncToggle = onSyncToggle,
                    onPitchToggle = onPitchToggle,
                    tempo = tempo,
                    onTempoChange = onTempoChange,
                    onResetClick = onResetClick,
                    onFxClick = onFxClick,
                    scale = s,
                )
            } else {
                // Mirror: right column first, then left column
                RightControlColumn(
                    deckColor = deckColor,
                    isSynced = isSynced,
                    onSyncToggle = onSyncToggle,
                    onPitchToggle = onPitchToggle,
                    tempo = tempo,
                    onTempoChange = onTempoChange,
                    onResetClick = onResetClick,
                    onFxClick = onFxClick,
                    scale = s,
                )
                Spacer(Modifier.weight(1f))
                LeftControlColumn(
                    repeatMode = repeatMode,
                    onRepeatClick = onRepeatClick,
                    isShuffleOn = isShuffleOn,
                    onShuffleToggle = onShuffleToggle,
                    onPrevTrack = onPrevTrack,
                    onNextTrack = onNextTrack,
                    onCueClick = onCueClick,
                    isPlaying = isPlaying,
                    onPlayToggle = onPlayToggle,
                    scale = s,
                )
            }
        }

        // LAYER 4 — Pad grid + timer: horizontally centered, pinned bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.55f)      // center portion, let columns breathe
                .padding(bottom = (4f * s).dp),
        ) {
            PadSection(
                activeMode = padMode,
                onModeChange = onPadModeChange,
                hotCueSelected = hotCueSelected,
                onHotCueToggle = onHotCueToggle,
                loopSelected = loopSelected,
                onLoopSelect = onLoopSelect,
                onSamplerClick = onSamplerClick,
                padLabels = padLabels,
                timerLabel = timerLabel,
                padHeight = (36f * s).dp,
            )
        }

        // LAYER 5 — Back button + header: top of left deck only
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = (10f * s).dp, vertical = (4f * s).dp)
                .align(Alignment.TopCenter),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isRight) {
                    DarkPillButton(
                        content = DarkPillButtonContent.Icon(
                            resId = R.drawable.back_arrow,
                            contentDescription = "Back",
                        ),
                        onClick = onBack,
                        hasToggleState = false,
                        width = (36f * s).dp,
                        height = (28f * s).dp,
                    )
                    Spacer(Modifier.width((6f * s).dp))
                }
                Text(
                    text = trackName,
                    color = deckColor,
                    fontSize = (13f * s).coerceAtLeast(8f).sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = timer,
                color = deckColor,
                fontSize = (13f * s).coerceAtLeast(8f).sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

// Left control column
// Order top → bottom:
//   IN / OUT / RELOOP/EXIT labels + orbs
//   MODE label + repeat + shuffle
//   TRACK label + prev + next
//   CUE button
//   Play button
@Composable
private fun LeftControlColumn(
    repeatMode: RepeatMode,
    onRepeatClick: () -> Unit,
    isShuffleOn: Boolean,
    onShuffleToggle: () -> Unit,
    onPrevTrack: () -> Unit,
    onNextTrack: () -> Unit,
    onCueClick: () -> Unit,
    isPlaying: Boolean,
    onPlayToggle: () -> Unit,
    scale: Float,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((10f * scale).dp),
        modifier = Modifier.wrapContentWidth(),
    ) {
        // MODE
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("MODE", color = Color(0xFF888888), fontSize = (9f * scale).coerceAtLeast(7f).sp)
            Spacer(Modifier.height((4f * scale).dp))
            Row(horizontalArrangement = Arrangement.spacedBy((8f * scale).dp)) {
                DarkRoundButton(
                    size = (38f * scale).dp,
                    content = DarkRoundButtonContent.Icon(repeatMode.iconRes),
                    hasToggleState = true,
                    isOn = repeatMode.isOn,
                    onClick = onRepeatClick,
                )
                DarkRoundButton(
                    size = (38f * scale).dp,
                    content = DarkRoundButtonContent.Icon(R.drawable.shuffle),
                    hasToggleState = true,
                    isOn = isShuffleOn,
                    onClick = onShuffleToggle,
                )
            }
        }

        Spacer(Modifier.height((8f * scale).dp))

        // TRACK
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TRACK", color = Color(0xFF888888), fontSize = (9f * scale).coerceAtLeast(7f).sp)
            Spacer(Modifier.height((4f * scale).dp))
            Row(horizontalArrangement = Arrangement.spacedBy((8f * scale).dp)) {
                GlowRoundButton(
                    content = GlowRoundButtonContent.Icon(R.drawable.previous),
                    borderColorStart = Color(0xFFE91E8C),
                    borderColorEnd = Color(0xFF5599FF),
                    hasToggleState = false,
                    size = (40f * scale).dp,
                    onClick = onPrevTrack,
                )
                GlowRoundButton(
                    content = GlowRoundButtonContent.Icon(R.drawable.next),
                    borderColorStart = Color(0xFFE91E8C),
                    borderColorEnd = Color(0xFF5599FF),
                    hasToggleState = false,
                    size = (40f * scale).dp,
                    onClick = onNextTrack,
                )
            }
        }
        Spacer(Modifier.height((8f * scale).dp))

        // CUE
        GlowRoundButton(
            content = GlowRoundButtonContent.Label("CUE", fontSize = (14f * scale).coerceAtLeast(8f).sp),
            borderColorStart = Color(0xFFFF6D00),
            borderColorEnd = Color(0xFFFFAA00),
            hasToggleState = false,
            size = (52f * scale).dp,
            onClick = onCueClick,
        )

        // Play / Pause
        GlowRoundButton(
            content = GlowRoundButtonContent.Icon(
                iconOn = R.drawable.play,
                iconOff = R.drawable.pause,
            ),
            borderColorStart = Color(0xFF76FF03),
            borderColorEnd = Color(0xFFCCFF00),
            hasToggleState = true,
            isOn = isPlaying,
            size = (52f * scale).dp,
            onClick = onPlayToggle,
        )
    }
}

// Right control column
// Order top → bottom:
//   PITCH BEND label + minus/plus buttons
//   SYNC / PITCH buttons
//   TEMPO slider (vertical, fills remaining space)
//   RESET button
//   FX button
@Composable
private fun RightControlColumn(
    deckColor: Color,
    isSynced: Boolean,
    onSyncToggle: () -> Unit,
    onPitchToggle: () -> Unit,
    tempo: Float,
    onTempoChange: (Float) -> Unit,
    onResetClick: () -> Unit,
    onFxClick: () -> Unit,
    scale: Float,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((4f * scale).dp),
        modifier = Modifier.wrapContentWidth(),
    ) {
        // SYNC / PITCH
        Row(horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)) {
            DarkRoundButton(
                size = (30f * scale).dp,
                content = DarkRoundButtonContent.Label("SYNC", fontSize = (7f * scale).coerceAtLeast(5f).sp),
                hasToggleState = true,
                isOn = isSynced,
                onClick = onSyncToggle,
            )
            DarkRoundButton(
                size = (30f * scale).dp,
                content = DarkRoundButtonContent.Label("PITCH", fontSize = (7f * scale).coerceAtLeast(5f).sp),
                hasToggleState = false,
                onClick = onPitchToggle,
            )
        }

        // TEMPO slider — grows to fill available vertical space
        DjVerticalSlider(
            value = tempo,
            onValueChange = onTempoChange,
            startFromMiddle = true,
            railColor = deckColor,
            knobColor = deckColor,
            knobWidth = (34f * scale).dp,
            knobHeight = (18f * scale).dp,
            hasBorder = true,
            title = "TEMPO",
            modifier = Modifier
                .width((54f * scale).dp)
                .weight(1f),
        )

        // RESET
        DarkPillButton(
            content = DarkPillButtonContent.Label("RESET", fontSize = (11f * scale).coerceAtLeast(7f).sp),
            activeColor = deckColor,
            hasToggleState = false,
            onClick = onResetClick,
            width = (64f * scale).dp,
            height = (28f * scale).dp,
        )

        // FX
        DarkPillButton(
            content = DarkPillButtonContent.Label("FX", fontSize = (11f * scale).coerceAtLeast(7f).sp),
            hasToggleState = false,
            onClick = onFxClick,
            width = (64f * scale).dp,
            height = (28f * scale).dp,
        )
    }
}

@Composable
private fun InOutReloopSection(
    onInClick: () -> Unit,
    onOutClick: () -> Unit,
    onReloopClick: () -> Unit,
    scale: Float,
) {
    Column(horizontalAlignment = Alignment.Start) {
        Row(horizontalArrangement = Arrangement.spacedBy((12f * scale).dp)) {
            Text("IN", color = Color(0xFF888888), fontSize = (9f * scale).coerceAtLeast(7f).sp)
            Text("OUT", color = Color(0xFF888888), fontSize = (9f * scale).coerceAtLeast(7f).sp)
            Text("RELOOP/EXIT", color = Color(0xFF888888), fontSize = (9f * scale).coerceAtLeast(7f).sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy((6f * scale).dp)) {
            OrbButton(
                colors = listOf(Color(0xFFFFF3A7), Color(0xFFFFFF00), Color(0xFFFF6302)),
                size = (32f * scale).dp,
                contentRatio = 0.9f,
                onClick = onInClick
            )
            OrbButton(
                colors = listOf(Color(0xFFFFF3A7), Color(0xFFFFFF00), Color(0xFFFF6302)),
                contentRatio = 0.9f,
                size = (32f * scale).dp,
                onClick = onOutClick
            )
            OrbButton(
                colors = listOf(Color(0xFF94FF98), Color(0xFF00D50A)),
                size = (32f * scale).dp,
                contentRatio = 0.45f,
                onClick = onReloopClick,
            )
        }
    }
}

@Composable
private fun PitchBendButtons(
    onPitchMinus: () -> Unit,
    onPitchPlus: () -> Unit,
    scale: Float,
) {
    val pillShape = RoundedCornerShape((24f * scale).dp)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("PITCH BEND", color = Color(0xFF888888), fontSize = (9f * scale).coerceAtLeast(7f).sp)
        // Pill container around both buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy((6f * scale).dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .background(Color(0xFF0E0E0E).copy(alpha = 0.5f), pillShape)
                .border((1f * scale).dp, Color(0xFF2A2A2A), pillShape)
                .padding(horizontal = (6f * scale).dp, vertical = (4f * scale).dp),
        ) {
            DarkRoundButton(
                size = (36f * scale).dp,
                content = DarkRoundButtonContent.Label("−", fontSize = (20f * scale).coerceAtLeast(12f).sp, offsetY = (-3f * scale).dp),
                hasToggleState = false,
                onClick = onPitchMinus,
            )
            DarkRoundButton(
                size = (36f * scale).dp,
                content = DarkRoundButtonContent.Label("+", fontSize = (20f * scale).coerceAtLeast(12f).sp, offsetY = (-3f * scale).dp),
                hasToggleState = false,
                onClick = onPitchPlus,
            )
        }
    }
}
