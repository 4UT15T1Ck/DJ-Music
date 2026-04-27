package com.enable_startup.dj_music.features.dj_mixer.presentation

import com.enable_startup.dj_music.features.dj_mixer.presentation.components.WaveformData
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.WaveformMock

import com.enable_startup.dj_music.features.dj_mixer.presentation.components.PadMode
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.defaultPadLabels
import com.enable_startup.dj_music.features.dj_mixer.presentation.components.RepeatMode

data class DjMixerState(
    // ── Left deck ──────────────────────────────────────────────────────────
    val leftTrackName: String = "Music",
    val leftTimer: String = "00:00",
    val leftWaveform: WaveformData = WaveformMock.leftDeck,
    val leftIsPlaying: Boolean = false,
    val leftJogRotation: Float = 0f,
    val leftBpm: Float = 0f,
    val leftTempo: Float = 0f,
    val leftIsSynced: Boolean = false,
    val leftRepeatMode: RepeatMode = RepeatMode.REPEAT_ALL,
    val leftIsShuffleOn: Boolean = false,
    val leftPadMode: PadMode = PadMode.HOT_CUES,
    val leftHotCueSelected: Set<Int> = emptySet(),
    val leftLoopSelected: Int? = null,
    val leftPadLabels: Map<PadMode, List<String>> = defaultPadLabels,
    val leftTimerLabel: String = "2.5s",
    val leftFilter: Float = 0f,
    val leftGain: Float = 0f,
    val leftTreble: Float = 0f,
    val leftMid: Float = 0f,
    val leftBass: Float = 0f,
    val leftFader: Float = 100f,
    val leftVuLevel: Float = 0f,

// ── Right deck ─────────────────────────────────────────────────────────
    val rightTrackName: String = "Music",
    val rightTimer: String = "00:00",
    val rightWaveform: WaveformData = WaveformMock.rightDeck,
    val rightIsPlaying: Boolean = false,
    val rightJogRotation: Float = 0f,
    val rightBpm: Float = 0f,
    val rightTempo: Float = 0f,
    val rightIsSynced: Boolean = false,
    val rightRepeatMode: RepeatMode = RepeatMode.REPEAT_ALL,
    val rightIsShuffleOn: Boolean = false,
    val rightPadMode: PadMode = PadMode.LOOP,
    val rightHotCueSelected: Set<Int> = emptySet(),
    val rightLoopSelected: Int? = null,
    val rightPadLabels: Map<PadMode, List<String>> = defaultPadLabels,
    val rightTimerLabel: String = "2.5s",
    val rightFilter: Float = 0f,
    val rightGain: Float = 0f,
    val rightTreble: Float = 0f,
    val rightMid: Float = 0f,
    val rightBass: Float = 0f,
    val rightFader: Float = 100f,
    val rightVuLevel: Float = 0f,

// ── Mixer ──────────────────────────────────────────────────────────────
    val volume: Float = 0f,
    val crossfader: Float = 0f,   // -50..50
    val isRecording: Boolean = false,
)
