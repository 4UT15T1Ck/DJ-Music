package com.enable_startup.dj_music.features.setting.presentation.components

import androidx.compose.ui.graphics.vector.ImageVector

data class SettingItem(
    val title: String,
    val icon: ImageVector,
    val type: SettingRowType,
    val value: String? = null,
    val toggledDefault: Boolean = false,
)