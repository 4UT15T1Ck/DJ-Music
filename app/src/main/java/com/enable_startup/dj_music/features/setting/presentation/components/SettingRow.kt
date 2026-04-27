package com.enable_startup.dj_music.features.setting.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CardBackground = Color(0xFF131520)
private val IconChipBackground = Color(0xFF0B0D17)
private val SecondaryText = Color(0xFFA3A7B7)
private val AccentBlue = Color(0xFF2DA8FF)
private val ToggleOffThumb = Color(0xFFB7BAC7)
private val ToggleOffTrack = Color(0xFF3A3E4E)

@Composable
fun SettingRow(
    item: SettingItem,
    onClick: () -> Unit,
) {
    var toggled by remember(item.title) { mutableStateOf(item.toggledDefault) }
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CardBackground)
            .clickable(
                enabled = item.type == SettingRowType.Navigate,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .heightIn(min = 68.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(IconChipBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = Color.White,
                modifier = Modifier.size(23.dp),
            )
        }

        Spacer(modifier = Modifier.size(14.dp))

        Text(
            text = item.title,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            ),
            modifier = Modifier.weight(1f),
            maxLines = if (item.type == SettingRowType.Toggle) 2 else 1,
            overflow = TextOverflow.Ellipsis,
        )

        when (item.type) {
            SettingRowType.Toggle -> {
                Switch(
                    checked = toggled,
                    onCheckedChange = { toggled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = AccentBlue,
                        checkedTrackColor = AccentBlue.copy(alpha = 0.45f),
                        uncheckedThumbColor = ToggleOffThumb,
                        uncheckedTrackColor = ToggleOffTrack,
                    ),
                )
            }

            SettingRowType.Value -> {
                Row(
                    modifier = Modifier.weight(0.58f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = item.value.orEmpty(),
                        color = SecondaryText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        ),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                    )
                }
            }

            SettingRowType.Navigate -> {
                IconButton(onClick = onClick, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.75f),
                    )
                }
            }
        }
    }
}
