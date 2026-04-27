package com.enable_startup.dj_music.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.navArgument
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.enable_startup.dj_music.features.dj_mixer.presentation.DjMixerScreen
import com.enable_startup.dj_music.features.home.presentation.HomeScreen
import com.enable_startup.dj_music.features.library.presentation.LibraryScreen
import com.enable_startup.dj_music.features.setting.presentation.ScanLibraryScreen
import com.enable_startup.dj_music.features.setting.presentation.SettingScreen
import com.enable_startup.dj_music.features.utils.ApplyScreenWindowMode
import com.enable_startup.dj_music.features.utils.ScreenWindowMode

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val windowMode = when (currentRoute) {
        Screen.DjMixer.route,
        Screen.ScanLibrary.route,
        -> ScreenWindowMode.LandscapeImmersive

        else -> ScreenWindowMode.Portrait
    }

    ApplyScreenWindowMode(windowMode)

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier,
    ) {

        // ── Home ───────────────────────────────────────────────────────────
        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToDjMixer = {
                    navController.navigate(Screen.DjMixer.route)
                },
                onNavigateToDrumPad = {
                    // Drum Pad reuses the Library picker, then its own screen.
                    // For now navigate straight to library with title.
                    navController.navigate(Screen.Library.createRoute("Drum Pad"))
                },
                onNavigateToRingtoneCutter = {
                    navController.navigate(Screen.Library.createRoute("Ringtone Cutter"))
                },
                onNavigateToAudioMixer = {
                    navController.navigate(Screen.Library.createRoute("Audio Mixer"))
                },
                onNavigateToSoundMerger = {
                    navController.navigate(Screen.Library.createRoute("Sound Merger"))
                },
                onNavigateToMyLibrary = {
                    navController.navigate(Screen.Library.createRoute("My Library"))
                },
                onNavigateToSetting = {
                    navController.navigate(Screen.Setting.route)
                },
            )
        }

        // ── DJ Mixer ───────────────────────────────────────────────────────
        composable(route = Screen.DjMixer.route) {
            DjMixerScreen(
                onBack = { navController.popBackStack() },
            )
        }

        // ── Setting ────────────────────────────────────────────────────────
        composable(route = Screen.Setting.route) {
            SettingScreen(
                onBack = { navController.popBackStack() },
                onNavigateToScanLibrary = {
                    navController.navigate(Screen.ScanLibrary.route)
                },
            )
        }

        composable(route = Screen.ScanLibrary.route) {
            ScanLibraryScreen(
                onBack = { navController.popBackStack() },
            )
        }

        // ── Shared Library picker ──────────────────────────────────────────
        composable(
            route = Screen.Library.route,
            arguments = listOf(
                navArgument("featureTitle") {
                    type = NavType.StringType
                }
            ),
        ) { backStackEntry ->
            val featureTitle = backStackEntry.arguments
                ?.getString("featureTitle")
                ?.let(Uri::decode)
                ?: "Library"

            LibraryScreen(
                featureTitle = featureTitle,
                onBack = { navController.popBackStack() },
                onNext = { _ -> },
            )
        }
    }
}
