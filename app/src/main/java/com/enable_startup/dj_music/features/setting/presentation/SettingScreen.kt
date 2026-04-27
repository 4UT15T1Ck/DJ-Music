package com.enable_startup.dj_music.features.setting.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enable_startup.dj_music.R
import com.enable_startup.dj_music.features.setting.presentation.components.SettingItem
import com.enable_startup.dj_music.features.setting.presentation.components.SettingRow
import com.enable_startup.dj_music.features.setting.presentation.components.SettingRowType

private val ScreenBackgroundTop = Color(0xFF070C22)
private val ScreenBackgroundBottom = Color(0xFF030614)

private data class SettingSection(
    val title: String,
    val items: List<SettingItem>,
)

@Composable
fun SettingScreen(
    onBack: () -> Unit,
    onNavigateToScanLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sections = remember {
        listOf(
            SettingSection(
                title = "General",
                items = listOf(
                    SettingItem(
                        title = "Scan Library",
                        icon = Icons.AutoMirrored.Filled.List,
                        type = SettingRowType.Navigate,
                    ),
                ),
            ),
            SettingSection(
                title = "Record",
                items = listOf(
                    SettingItem(
                        title = "View the Recording after it's completed",
                        icon = Icons.Filled.RadioButtonChecked,
                        type = SettingRowType.Toggle,
                        toggledDefault = false,
                    ),
                    SettingItem(
                        title = "Record Format",
                        icon = Icons.Filled.Videocam,
                        type = SettingRowType.Value,
                        value = "MP3",
                    ),
                    SettingItem(
                        title = "Record Type",
                        icon = Icons.Filled.Mic,
                        type = SettingRowType.Value,
                        value = "Internal Audio",
                    ),
                    SettingItem(
                        title = "Record Path",
                        icon = Icons.Filled.FolderOpen,
                        type = SettingRowType.Value,
                        value = "/storage/emulated/.../DJMusicGrid",
                    ),
                ),
            ),
            SettingSection(
                title = "Audio",
                items = listOf(
                    SettingItem(
                        title = "Use Notification Bar to Play Music",
                        icon = Icons.Filled.MusicNote,
                        type = SettingRowType.Toggle,
                        toggledDefault = true,
                    ),
                ),
            ),
            SettingSection(
                title = "Others",
                items = listOf(
                    SettingItem(
                        title = "Use English Language",
                        icon = Icons.Filled.Language,
                        type = SettingRowType.Toggle,
                        toggledDefault = false,
                    ),
                    SettingItem(
                        title = "Hide Update Reminder",
                        icon = Icons.Filled.NotificationsOff,
                        type = SettingRowType.Toggle,
                        toggledDefault = false,
                    ),
                    SettingItem(
                        title = "Check for Update",
                        icon = Icons.Filled.SystemUpdate,
                        type = SettingRowType.Navigate,
                    ),
                    SettingItem(
                        title = "Feedback",
                        icon = Icons.Filled.Feedback,
                        type = SettingRowType.Navigate,
                    ),
                    SettingItem(
                        title = "Rate Us",
                        icon = Icons.Filled.Star,
                        type = SettingRowType.Navigate,
                    ),
                    SettingItem(
                        title = "Share App",
                        icon = Icons.Filled.Share,
                        type = SettingRowType.Navigate,
                    ),
                    SettingItem(
                        title = "Terms of Service",
                        icon = Icons.Filled.Gavel,
                        type = SettingRowType.Navigate,
                    ),
                    SettingItem(
                        title = "Privacy Policy",
                        icon = Icons.Filled.Security,
                        type = SettingRowType.Navigate,
                    ),
                ),
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(ScreenBackgroundTop, ScreenBackgroundBottom),
                ),
            )
            .systemBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            SettingTopBar(onBack = onBack)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 24.dp),
            ) {
                items(sections) { section ->
                    SettingSectionBlock(
                        section = section,
                        onScanLibraryClick = onNavigateToScanLibrary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingTopBar(
    onBack: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 8.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(40.dp),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }

        Text(
            text = "Setting",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 28.sp,
            ),
            modifier = Modifier.align(Alignment.Center),
        )

        Image(
            painter = painterResource(id = R.drawable.king_icon),
            contentDescription = "Profile",
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(42.dp),
        )
    }
}

@Composable
private fun SettingSectionBlock(
    section: SettingSection,
    onScanLibraryClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = section.title,
            color = Color.White.copy(alpha = 0.78f),
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 24.sp,
            ),
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            section.items.forEach { item ->
                SettingRow(
                    item = item,
                    onClick = {
                        if (item.title == "Scan Library") {
                            onScanLibraryClick()
                        }
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF04071B)
@Composable
private fun SettingScreenPreview() {
    SettingScreen(
        onBack = {},
        onNavigateToScanLibrary = {},
    )
}




