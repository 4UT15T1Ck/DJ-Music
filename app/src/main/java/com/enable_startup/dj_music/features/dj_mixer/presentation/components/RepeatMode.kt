package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import com.enable_startup.dj_music.R

enum class RepeatMode(
    val iconRes: Int,
    val isOn: Boolean,
) {
    REPEAT_ALL(
        iconRes = R.drawable.refresh,
        isOn = true,
    ),
    ORDER(
        iconRes = R.drawable.double_arrow,
        isOn = true,
    ),
    SINGLE_PLAY(
        iconRes = R.drawable.repeat_once,
        isOn = false,
    ),
    REPEAT_CURRENT(
        iconRes = R.drawable.repeat_once,
        isOn = true,
    );

    fun next(): RepeatMode = when (this) {
        REPEAT_ALL -> ORDER
        ORDER -> SINGLE_PLAY
        SINGLE_PLAY -> REPEAT_CURRENT
        REPEAT_CURRENT -> REPEAT_ALL
    }
}
