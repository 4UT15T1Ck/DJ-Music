package com.enable_startup.dj_music.features.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enable_startup.dj_music.R
import com.enable_startup.dj_music.features.home.presentation.components.DjMixerHeroCard
import com.enable_startup.dj_music.features.home.presentation.components.NeonBorderCard

private val ColorDrumPad = Color(0xFFFF1744) // red-pink
private val ColorRingtoneCutter = Color(0xFFD500F9) // purple
private val ColorAudioMixer = Color(0xFFFF6D00) // orange
private val ColorSoundMerger = Color(0xFFFFEA00) // yellow
private val ColorMyLibrary = Color(0xFFFF4081) // pink
private val ColorSetting = Color(0xFF76FF03) // lime green

@Composable
fun HomeScreen(
    onNavigateToDjMixer: () -> Unit,
    onNavigateToDrumPad: () -> Unit,
    onNavigateToRingtoneCutter: () -> Unit,
    onNavigateToAudioMixer: () -> Unit,
    onNavigateToSoundMerger: () -> Unit,
    onNavigateToMyLibrary: () -> Unit,
    onNavigateToSetting: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        Image(
            painter = painterResource(id = R.drawable.background),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
        )

        // Subtle dark overlay keeps text and controls readable on top of the photo.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f))
         ,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .systemBarsPadding()
                .padding(16.dp),
        ) {
            // ── Top bar ────────────────────────────────────────────────────────
            HomeTopBar()

            Spacer(modifier = Modifier.height(60.dp))

            // ── DJ Mixer hero card (full width) ────────────────────────────────
            DjMixerHeroCard(
                title = "DJ Mixer",
                subtitle = "Mix your music with advanced tools,effects, and sound equalizer.",
                heroImageRes = R.drawable.dj_man, // your PNG asset
                onClick = onNavigateToDjMixer,
            )

            Spacer(modifier = Modifier.height(24.dp))

            HomeGrid(
                onDrumPad = onNavigateToDrumPad,
                onRingtoneCutter = onNavigateToRingtoneCutter,
                onAudioMixer = onNavigateToAudioMixer,
                onSoundMerger = onNavigateToSoundMerger,
                onMyLibrary = onNavigateToMyLibrary,
                onSetting = onNavigateToSetting,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Top bar: "DJ Music" title + avatar icon
// ---------------------------------------------------------------------------
@Composable
private fun HomeTopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "DJ Music",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
        )
        // Hexagon avatar — replace with your actual icon/image
        IconButton(onClick = {}, modifier = Modifier.size(48.dp)) {
            Image(
                painter = painterResource(id = R.drawable.king_icon),
                contentDescription = "Profile",
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun HomeGrid(
    onDrumPad: () -> Unit,
    onRingtoneCutter: () -> Unit,
    onAudioMixer: () -> Unit,
    onSoundMerger: () -> Unit,
    onMyLibrary: () -> Unit,
    onSetting: () -> Unit,
) {
    val items = listOf(
        GridItem("Drum Pad", R.drawable.drum_pad, ColorDrumPad, onDrumPad),
        GridItem(
            "Ringtone Cutter",
            R.drawable.scissor,
            ColorRingtoneCutter,
            onRingtoneCutter
        ),
        GridItem("Audio Mixer", R.drawable.equalizer, ColorAudioMixer, onAudioMixer),
        GridItem("Sound Merger", R.drawable.headphone, ColorSoundMerger, onSoundMerger),
        GridItem("My Library", R.drawable.library, ColorMyLibrary, onMyLibrary),
        GridItem("Setting", R.drawable.setting, ColorSetting, onSetting),
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                rowItems.forEach { item ->
                    NeonBorderCard(
                        title = item.title,
                        iconRes = item.iconRes,
                        borderColor = item.borderColor,
                        onClick = item.onClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(172.dp),
                    )
                }
                // If odd number of items, fill the remaining slot with a Spacer
                if (rowItems.size < 2) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

private data class GridItem(
    val title: String,
    val iconRes: Int,
    val borderColor: Color,
    val onClick: () -> Unit,
)