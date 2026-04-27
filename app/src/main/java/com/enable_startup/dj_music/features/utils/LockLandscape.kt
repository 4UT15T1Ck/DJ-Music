package com.enable_startup.dj_music.features.utils

import android.app.Activity
import android.content.pm.ActivityInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

enum class ScreenWindowMode {
    Portrait,
    LandscapeImmersive,
}

@Composable
fun ApplyScreenWindowMode(
    mode: ScreenWindowMode,
) {
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    val originalOrientation = remember(activity) { activity.requestedOrientation }

    DisposableEffect(activity, mode) {
        val window = activity.window
        val controller = WindowInsetsControllerCompat(window, window.decorView)

        // Keep edge-to-edge active for the whole app. Individual screens only
        // decide orientation plus whether system bars are shown or hidden.
        WindowCompat.setDecorFitsSystemWindows(window, false)

        when (mode) {
            ScreenWindowMode.Portrait -> {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                controller.show(WindowInsetsCompat.Type.systemBars())
            }

            ScreenWindowMode.LandscapeImmersive -> {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }

        onDispose {
            activity.requestedOrientation = originalOrientation
            controller.show(WindowInsetsCompat.Type.systemBars())
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }
    }
}
