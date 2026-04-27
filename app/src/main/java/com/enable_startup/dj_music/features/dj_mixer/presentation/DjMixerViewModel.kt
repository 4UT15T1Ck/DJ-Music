package com.enable_startup.dj_music.features.dj_mixer.presentation

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class DjMixerViewModel : ViewModel() {

    private val _state = MutableStateFlow(DjMixerState())
    val state: StateFlow<DjMixerState> = _state.asStateFlow()

    fun onEvent(event: DjMixerEvent) {
        _state.update { s ->
            when (event) {
                // ── Left deck ──────────────────────────────────────────────
                is DjMixerEvent.LeftPlayToggled -> s.copy(leftIsPlaying = !s.leftIsPlaying)
                is DjMixerEvent.LeftJogRotated -> s.copy(leftJogRotation = event.rotation)
                is DjMixerEvent.LeftTempoChanged -> s.copy(leftTempo = event.value)
                is DjMixerEvent.LeftSyncToggled -> s.copy(leftIsSynced = !s.leftIsSynced)
                is DjMixerEvent.LeftShuffleToggled -> s.copy(leftIsShuffleOn = !s.leftIsShuffleOn)
                is DjMixerEvent.LeftRepeatClicked -> s.copy(leftRepeatMode = s.leftRepeatMode.next())
                is DjMixerEvent.LeftPadModeChanged -> s.copy(leftPadMode = event.mode)
                is DjMixerEvent.LeftHotCueToggled -> s.copy(
                    leftHotCueSelected = s.leftHotCueSelected.toMutableSet().apply {
                        if (contains(event.index)) remove(event.index) else add(event.index)
                    }
                )

                is DjMixerEvent.LeftLoopSelected -> s.copy(
                    leftLoopSelected = if (s.leftLoopSelected == event.index) null else event.index
                )

                is DjMixerEvent.LeftFilterChanged -> s.copy(leftFilter = event.value)
                is DjMixerEvent.LeftGainChanged -> s.copy(leftGain = event.value)
                is DjMixerEvent.LeftTrebleChanged -> s.copy(leftTreble = event.value)
                is DjMixerEvent.LeftMidChanged -> s.copy(leftMid = event.value)
                is DjMixerEvent.LeftBassChanged -> s.copy(leftBass = event.value)
                is DjMixerEvent.LeftFaderChanged -> s.copy(leftFader = event.value)

                // ── Right deck ─────────────────────────────────────────────
                is DjMixerEvent.RightPlayToggled -> s.copy(rightIsPlaying = !s.rightIsPlaying)
                is DjMixerEvent.RightJogRotated -> s.copy(rightJogRotation = event.rotation)
                is DjMixerEvent.RightTempoChanged -> s.copy(rightTempo = event.value)
                is DjMixerEvent.RightSyncToggled -> s.copy(rightIsSynced = !s.rightIsSynced)
                is DjMixerEvent.RightShuffleToggled -> s.copy(rightIsShuffleOn = !s.rightIsShuffleOn)
                is DjMixerEvent.RightRepeatClicked -> s.copy(rightRepeatMode = s.rightRepeatMode.next())
                is DjMixerEvent.RightPadModeChanged -> s.copy(rightPadMode = event.mode)
                is DjMixerEvent.RightHotCueToggled -> s.copy(
                    rightHotCueSelected = s.rightHotCueSelected.toMutableSet().apply {
                        if (contains(event.index)) remove(event.index) else add(event.index)
                    }
                )

                is DjMixerEvent.RightLoopSelected -> s.copy(
                    rightLoopSelected = if (s.rightLoopSelected == event.index) null else event.index
                )

                is DjMixerEvent.RightFilterChanged -> s.copy(rightFilter = event.value)
                is DjMixerEvent.RightGainChanged -> s.copy(rightGain = event.value)
                is DjMixerEvent.RightTrebleChanged -> s.copy(rightTreble = event.value)
                is DjMixerEvent.RightMidChanged -> s.copy(rightMid = event.value)
                is DjMixerEvent.RightBassChanged -> s.copy(rightBass = event.value)
                is DjMixerEvent.RightFaderChanged -> s.copy(rightFader = event.value)

                // ── Mixer ──────────────────────────────────────────────────
                is DjMixerEvent.VolumeChanged -> s.copy(volume = event.value)
                is DjMixerEvent.CrossfaderMoved -> s.copy(crossfader = event.value)
                is DjMixerEvent.RecToggled -> s.copy(isRecording = !s.isRecording)

                // Fire-and-forget events — no state change needed
                else -> s
            }
        }
    }
}
