package com.enable_startup.dj_music.features.library.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enable_startup.dj_music.R

private val LibraryBackground = Color(0xFF06010D)
private val SurfaceColor = Color(0xFF1B1821)
private val SurfaceStroke = Color(0xFF2C2835)
private val PrimaryTextColor = Color(0xFFF7F7F9)
private val SecondaryTextColor = Color(0xFF9C97A6)
private val NextButtonColor = Color(0xFF2AA8FF)

@Composable
fun LibraryScreen(
    featureTitle: String,
    onBack: () -> Unit,
    onNext: (List<LibraryTrack>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tracks = remember(featureTitle) { libraryTracks(featureTitle) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    val selectedTracks = tracks.filter { it.id in selectedIds }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(LibraryBackground)
            .systemBarsPadding(),
        containerColor = LibraryBackground,
        bottomBar = {
            if (selectedTracks.isNotEmpty()) {
                LibraryBottomBar(
                    count = selectedTracks.size,
                    onNext = { onNext(selectedTracks) },
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            LibraryTopBar(onBack = onBack)
            Spacer(modifier = Modifier.height(18.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(tracks, key = { it.id }) { track ->
                    val isSelected = track.id in selectedIds
                    LibraryTrackRow(
                        track = track,
                        isSelected = isSelected,
                        onClick = {
                            selectedIds = if (isSelected) {
                                selectedIds - track.id
                            } else {
                                selectedIds + track.id
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryTopBar(
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                tint = PrimaryTextColor,
            )
        }

        Spacer(modifier = Modifier.weight(1.2f))

        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Library",
                color = PrimaryTextColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
            )
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = null,
                tint = PrimaryTextColor,
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = PrimaryTextColor,
                )
            }
            IconButton(onClick = {}, modifier = Modifier.size(40.dp)) {
                Icon(
                    painter = painterResource(id = R.drawable.sort),
                    contentDescription = "Filter",
                    tint = Color.Unspecified,
                )
            }
        }
    }
}

@Composable
private fun LibraryTrackRow(
    track: LibraryTrack,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(SurfaceColor, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = track.icon,
                contentDescription = null,
                tint = SecondaryTextColor,
                modifier = Modifier.size(22.dp),
            )
        }

        Spacer(modifier = Modifier.size(12.dp))

        Column(
            modifier = Modifier.weight(1f),
        ) {
            Text(
                text = track.title,
                color = PrimaryTextColor,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = track.subtitle,
                color = SecondaryTextColor,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.size(12.dp))

        Text(
            text = track.duration,
            color = SecondaryTextColor,
            fontSize = 12.sp,
        )

        Spacer(modifier = Modifier.size(14.dp))

        Icon(
            imageVector = if (isSelected) {
                Icons.Filled.CheckBox
            } else {
                Icons.Outlined.CheckBoxOutlineBlank
            },
            contentDescription = if (isSelected) "Selected" else "Not selected",
            tint = if (isSelected) PrimaryTextColor else SecondaryTextColor,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun LibraryBottomBar(
    count: Int,
    onNext: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .background(SurfaceColor, RoundedCornerShape(16.dp))
            .border(1.dp, SurfaceStroke, RoundedCornerShape(16.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$count files selected",
                color = PrimaryTextColor,
                fontSize = 15.sp,
            )
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NextButtonColor,
                    contentColor = Color.White,
                ),
            ) {
                Text(text = "Next")
            }
        }
    }
}

private fun libraryTracks(featureTitle: String): List<LibraryTrack> {
    val source = when (featureTitle) {
        "My Library" -> "Library"
        "Drum Pad" -> "DrumPad"
        "Audio Mixer" -> "AudioMixer"
        "Sound Merger" -> "SoundMerger"
        "Ringtone Cutter" -> "RingtoneMaker"
        else -> featureTitle.replace(" ", "")
    }

    return listOf(
        LibraryTrack(
            id = "notification",
            title = "Notification_Record-27...18-17",
            subtitle = "Notification - $source",
            duration = "00:06",
            icon = Icons.Outlined.Notifications,
        ),
        LibraryTrack(
            id = "record",
            title = "Record_Record-27.08...18-17",
            subtitle = "Music - Unknown",
            duration = "00:06",
            icon = Icons.Outlined.MusicNote,
        ),
        LibraryTrack(
            id = "ringtone",
            title = "Ringtone_Record-27-08...18-17",
            subtitle = "Ringtone - $source",
            duration = "00:06",
            icon = Icons.Outlined.Phone,
        ),
        LibraryTrack(
            id = "alarm",
            title = "Alarm_Record-27-08...18-17",
            subtitle = "Alarm - $source",
            duration = "00:06",
            icon = Icons.Outlined.Alarm,
        ),
    )
}

data class LibraryTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val duration: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

@Preview(showBackground = true, backgroundColor = 0xFF06010D)
@Composable
private fun LibraryScreenPreview() {
    LibraryScreen(
        featureTitle = "My Library",
        onBack = {},
        onNext = {},
    )
}
