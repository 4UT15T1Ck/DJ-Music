package com.enable_startup.dj_music.features.dj_mixer.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LocalDjScale = compositionLocalOf { 1f }

@Composable
fun Dp.scaled(): Dp = this * LocalDjScale.current

@Composable
fun scaledDp(value: Float): Dp = (value * LocalDjScale.current).dp

@Composable
fun scaledSp(value: Float): TextUnit = (value * LocalDjScale.current).coerceAtLeast(7f).sp
