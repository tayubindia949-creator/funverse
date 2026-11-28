package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserPreferences
import com.example.model.AppLanguage
import com.example.model.Episode
import com.example.ui.components.MediaInventoryDialog
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    episodes: List<Episode>,
    onSelectLanguage: (String) -> Unit,
    onToggleAutoPlayNext: (Boolean) -> Unit,
    onSelectDefaultSubtitle: (String) -> Unit,
    onToggleKidsSafeMode: (Boolean) -> Unit
) {
    var showInventoryDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // App Language Card
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = CosmicSurface,
                border = BorderStroke(1.dp, CosmicOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            tint = SkyCyan
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.settings_language),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    AppLanguage.entries.forEach { lang ->
                        val selected = preferences.languageCode == lang.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLanguage(lang.code) }
                                .padding(vertical = 6.dp)
                                .testTag("lang_option_${lang.code}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectLanguage(lang.code) },
                                colors = RadioButtonDefaults.colors(selectedColor = RadiantGold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lang.nativeLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (selected) RadiantGold else Color.White
                            )
                        }
                    }
                }
            }
        }

        // Playback Preferences Card
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = CosmicSurface,
                border = BorderStroke(1.dp, CosmicOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.settings_playback),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.SkipNext, contentDescription = null, tint = RadiantGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_autoplay_next),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                        Switch(
                            checked = preferences.autoPlayNext,
                            onCheckedChange = onToggleAutoPlayNext,
                            colors = SwitchDefaults.colors(checkedTrackColor = ElectricPurple)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.FamilyRestroom, contentDescription = null, tint = SkyCyan)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.settings_kids_safe),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.settings_kids_safe_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted
                                )
                            }
                        }
                        Switch(
                            checked = preferences.kidsSafeMode,
                            onCheckedChange = onToggleKidsSafeMode,
                            colors = SwitchDefaults.colors(checkedTrackColor = ElectricPurple)
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.ClosedCaption, contentDescription = null, tint = RadiantGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_default_subtitles),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val subOptions = listOf(
                            "off" to stringResource(R.string.player_sub_off),
                            "en" to "English",
                            "hi" to "हिन्दी",
                            "ar" to "العربية"
                        )
                        subOptions.forEach { (code, label) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectDefaultSubtitle(code) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = preferences.defaultSubtitleLang == code,
                                    onClick = { onSelectDefaultSubtitle(code) },
                                    colors = RadioButtonDefaults.colors(selectedColor = RadiantGold)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = label, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Media Asset Status Inspector
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showInventoryDialog = true }
                    .testTag("settings_media_inventory"),
                shape = MaterialTheme.shapes.medium,
                color = CosmicSurface,
                border = BorderStroke(1.dp, CosmicOutline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Inventory2,
                        contentDescription = null,
                        tint = RadiantGold,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_media_inventory),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = stringResource(R.string.settings_media_inventory_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    }
                }
            }
        }

        // About Funverse
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = CosmicSurface,
                border = BorderStroke(1.dp, CosmicOutline)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = SkyCyan
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.settings_about_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.settings_about_body),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    }
                }
            }
        }
    }

    if (showInventoryDialog) {
        MediaInventoryDialog(
            episodes = episodes,
            langCode = preferences.languageCode,
            onDismiss = { showInventoryDialog = false }
        )
    }
}
