package com.enable_startup.dj_music.features.dj_mixer.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.enable_startup.dj_music.R
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.CenterMixerPanel
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.DeckPanel
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.LocalDjScale
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.MergedWaveform
import kotlin.math.min

private const val REF_WIDTH = 997f
private const val REF_HEIGHT = 448f

@Composable
fun DjMixerScreen(
    onBack: () -> Unit = {},
    viewModel: DjMixerViewModel = viewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val panelDividerColor = Color(0xFF3A3A3A)
    val panelBgColor = Color.Black.copy(alpha = 0.3f)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // ── Compute a uniform scale factor ──────────────────────────────
        val djScale = min(
            maxWidth.value / REF_WIDTH,
            maxHeight.value / REF_HEIGHT,
        ).coerceAtMost(1f)

        val dividerWidth = (1.5f * djScale).dp
        val centerPanelWidth = (220f * djScale).dp

        CompositionLocalProvider(LocalDjScale provides djScale) {

            Image(
                painter = painterResource(id = R.drawable.dj_background),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Column(
                modifier = Modifier.fillMaxSize(),
            ) {

                // ── Merged waveform overview strip ────────────────────────────
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(panelBgColor),
                ) {
                    MergedWaveform(
                        leftData = state.leftWaveform,
                        rightData = state.rightWaveform,
                        height = (28f * djScale).dp,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Single touch divider between merged waveform strip and panel row.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dividerWidth)
                        .background(panelDividerColor),
                )

                // ── Three panels ──────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                ) {

                    // ── LEFT DECK ─────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(panelBgColor),
                    ) {
                        DeckPanel(
                            isRight = false,
                            modifier = Modifier.fillMaxSize(),

                            // Header
                            trackName = state.leftTrackName,
                            timer = state.leftTimer,

                            // Waveform
                            waveform = state.leftWaveform,

                            // Orb buttons
                            onInClick = { viewModel.onEvent(DjMixerEvent.LeftInClicked) },
                            onOutClick = { viewModel.onEvent(DjMixerEvent.LeftOutClicked) },
                            onReloopClick = { viewModel.onEvent(DjMixerEvent.LeftReloopClicked) },

                            // Jog wheel
                            jogRotation = state.leftJogRotation,
                            onJogRotation = { viewModel.onEvent(DjMixerEvent.LeftJogRotated(it)) },
                            bpm = state.leftBpm,

                            // Pitch bend
                            onPitchMinus = { viewModel.onEvent(DjMixerEvent.LeftPitchMinus) },
                            onPitchPlus = { viewModel.onEvent(DjMixerEvent.LeftPitchPlus) },
                            isSynced = state.leftIsSynced,
                            onSyncToggle = { viewModel.onEvent(DjMixerEvent.LeftSyncToggled) },
                            onPitchToggle = { viewModel.onEvent(DjMixerEvent.LeftPitchToggled) },

                            // Tempo
                            tempo = state.leftTempo,
                            onTempoChange = { viewModel.onEvent(DjMixerEvent.LeftTempoChanged(it)) },

                            // Mode
                            repeatMode = state.leftRepeatMode,
                            onRepeatClick = { viewModel.onEvent(DjMixerEvent.LeftRepeatClicked) },
                            isShuffleOn = state.leftIsShuffleOn,
                            onShuffleToggle = { viewModel.onEvent(DjMixerEvent.LeftShuffleToggled) },

                            // Track
                            onPrevTrack = { viewModel.onEvent(DjMixerEvent.LeftPrevTrack) },
                            onNextTrack = { viewModel.onEvent(DjMixerEvent.LeftNextTrack) },

                            // Play / CUE
                            isPlaying = state.leftIsPlaying,
                            onPlayToggle = { viewModel.onEvent(DjMixerEvent.LeftPlayToggled) },
                            onCueClick = { viewModel.onEvent(DjMixerEvent.LeftCueClicked) },

                            // Pad section
                            padMode = state.leftPadMode,
                            onPadModeChange = { viewModel.onEvent(DjMixerEvent.LeftPadModeChanged(it)) },
                            hotCueSelected = state.leftHotCueSelected,
                            onHotCueToggle = { viewModel.onEvent(DjMixerEvent.LeftHotCueToggled(it)) },
                            loopSelected = state.leftLoopSelected,
                            onLoopSelect = { viewModel.onEvent(DjMixerEvent.LeftLoopSelected(it)) },
                            onSamplerClick = { mode, idx ->
                                viewModel.onEvent(
                                    DjMixerEvent.LeftSamplerClicked(
                                        mode,
                                        idx
                                    )
                                )
                            },
                            padLabels = state.leftPadLabels,
                            timerLabel = state.leftTimerLabel,
                            onBack = onBack,

                            // Extras
                            onResetClick = { viewModel.onEvent(DjMixerEvent.LeftResetClicked) },
                            onFxClick = { viewModel.onEvent(DjMixerEvent.LeftFxClicked) },
                        )
                    }

                    // Single touch divider between left deck and center mixer.
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(dividerWidth)
                            .background(panelDividerColor),
                    )

                    // ── CENTER MIXER ──────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .width(centerPanelWidth)
                            .fillMaxHeight()
                            .background(panelBgColor),
                    ) {
                        CenterMixerPanel(
                            modifier = Modifier.fillMaxSize(),

                            // Filter
                            leftFilter = state.leftFilter,
                            onLeftFilterChange = { viewModel.onEvent(DjMixerEvent.LeftFilterChanged(it)) },
                            rightFilter = state.rightFilter,
                            onRightFilterChange = { viewModel.onEvent(DjMixerEvent.RightFilterChanged(it)) },

                            // Gain
                            leftGain = state.leftGain,
                            onLeftGainChange = { viewModel.onEvent(DjMixerEvent.LeftGainChanged(it)) },
                            rightGain = state.rightGain,
                            onRightGainChange = { viewModel.onEvent(DjMixerEvent.RightGainChanged(it)) },

                            // Treble
                            leftTreble = state.leftTreble,
                            onLeftTrebleChange = { viewModel.onEvent(DjMixerEvent.LeftTrebleChanged(it)) },
                            rightTreble = state.rightTreble,
                            onRightTrebleChange = { viewModel.onEvent(DjMixerEvent.RightTrebleChanged(it)) },

                            // Volume
                            volume = state.volume,
                            onVolumeChange = { viewModel.onEvent(DjMixerEvent.VolumeChanged(it)) },

                            // VU meters
                            leftVuLevel = state.leftVuLevel,
                            rightVuLevel = state.rightVuLevel,

                            // Faders
                            leftFader = state.leftFader,
                            onLeftFaderChange = { viewModel.onEvent(DjMixerEvent.LeftFaderChanged(it)) },
                            rightFader = state.rightFader,
                            onRightFaderChange = { viewModel.onEvent(DjMixerEvent.RightFaderChanged(it)) },

                            // Mid
                            leftMid = state.leftMid,
                            onLeftMidChange = { viewModel.onEvent(DjMixerEvent.LeftMidChanged(it)) },
                            rightMid = state.rightMid,
                            onRightMidChange = { viewModel.onEvent(DjMixerEvent.RightMidChanged(it)) },

                            // Bass
                            leftBass = state.leftBass,
                            onLeftBassChange = { viewModel.onEvent(DjMixerEvent.LeftBassChanged(it)) },
                            rightBass = state.rightBass,
                            onRightBassChange = { viewModel.onEvent(DjMixerEvent.RightBassChanged(it)) },

                            // Source
                            onLeftSourceClick = { viewModel.onEvent(DjMixerEvent.LeftSourceClicked) },
                            onRightSourceClick = { viewModel.onEvent(DjMixerEvent.RightSourceClicked) },

                            // Action bar
                            onEqClick = { viewModel.onEvent(DjMixerEvent.EqClicked) },
                            isRecording = state.isRecording,
                            onRecClick = { viewModel.onEvent(DjMixerEvent.RecToggled) },
                            onHeadphoneClick = { viewModel.onEvent(DjMixerEvent.HeadphoneClicked) },

                            // Crossfader
                            crossfader = state.crossfader,
                            onCrossfaderChange = { viewModel.onEvent(DjMixerEvent.CrossfaderMoved(it)) },
                        )
                    }

                    // Single touch divider between center mixer and right deck.
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(dividerWidth)
                            .background(panelDividerColor),
                    )

                    // ── RIGHT DECK ────────────────────────────────────────────
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(panelBgColor),
                    ) {
                        DeckPanel(
                            isRight = true,
                            modifier = Modifier.fillMaxSize(),

                            // Header
                            trackName = state.rightTrackName,
                            timer = state.rightTimer,

                            // Waveform
                            waveform = state.rightWaveform,

                            // Orb buttons
                            onInClick = { viewModel.onEvent(DjMixerEvent.RightInClicked) },
                            onOutClick = { viewModel.onEvent(DjMixerEvent.RightOutClicked) },
                            onReloopClick = { viewModel.onEvent(DjMixerEvent.RightReloopClicked) },

                            // Jog wheel
                            jogRotation = state.rightJogRotation,
                            onJogRotation = { viewModel.onEvent(DjMixerEvent.RightJogRotated(it)) },
                            bpm = state.rightBpm,

                            // Pitch bend
                            onPitchMinus = { viewModel.onEvent(DjMixerEvent.RightPitchMinus) },
                            onPitchPlus = { viewModel.onEvent(DjMixerEvent.RightPitchPlus) },
                            isSynced = state.rightIsSynced,
                            onSyncToggle = { viewModel.onEvent(DjMixerEvent.RightSyncToggled) },
                            onPitchToggle = { viewModel.onEvent(DjMixerEvent.RightPitchToggled) },

                            // Tempo
                            tempo = state.rightTempo,
                            onTempoChange = { viewModel.onEvent(DjMixerEvent.RightTempoChanged(it)) },

                            // Mode
                            repeatMode = state.rightRepeatMode,
                            onRepeatClick = { viewModel.onEvent(DjMixerEvent.RightRepeatClicked) },
                            isShuffleOn = state.rightIsShuffleOn,
                            onShuffleToggle = { viewModel.onEvent(DjMixerEvent.RightShuffleToggled) },

                            // Track
                            onPrevTrack = { viewModel.onEvent(DjMixerEvent.RightPrevTrack) },
                            onNextTrack = { viewModel.onEvent(DjMixerEvent.RightNextTrack) },

                            // Play / CUE
                            isPlaying = state.rightIsPlaying,
                            onPlayToggle = { viewModel.onEvent(DjMixerEvent.RightPlayToggled) },
                            onCueClick = { viewModel.onEvent(DjMixerEvent.RightCueClicked) },

                            // Pad section
                            padMode = state.rightPadMode,
                            onPadModeChange = { viewModel.onEvent(DjMixerEvent.RightPadModeChanged(it)) },
                            hotCueSelected = state.rightHotCueSelected,
                            onHotCueToggle = { viewModel.onEvent(DjMixerEvent.RightHotCueToggled(it)) },
                            loopSelected = state.rightLoopSelected,
                            onLoopSelect = { viewModel.onEvent(DjMixerEvent.RightLoopSelected(it)) },
                            onSamplerClick = { mode, idx ->
                                viewModel.onEvent(
                                    DjMixerEvent.RightSamplerClicked(
                                        mode,
                                        idx
                                    )
                                )
                            },
                            padLabels = state.rightPadLabels,
                            timerLabel = state.rightTimerLabel,

                            // Extras
                            onResetClick = { viewModel.onEvent(DjMixerEvent.RightResetClicked) },
                            onFxClick = { viewModel.onEvent(DjMixerEvent.RightFxClicked) },
                        )
                    }
                }
            }
        }
    }
}
