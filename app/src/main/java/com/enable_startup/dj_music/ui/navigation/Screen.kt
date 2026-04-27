package com.enable_startup.dj_music.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Home: Screen("home")
    data object DjMixer: Screen("dj_mixer")
    data object Setting: Screen("setting")
    data object ScanLibrary : Screen("scan_library")

    data object Library : Screen("library/{featureTitle}") {
        fun createRoute(title: String) = "library/${Uri.encode(title)}"
    }
}
