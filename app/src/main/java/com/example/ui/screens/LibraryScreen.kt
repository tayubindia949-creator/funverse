package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.local.DownloadEntity
import com.example.data.local.WatchHistoryEntity
import com.example.model.Episode
import com.example.model.StoryCategory
import com.example.ui.components.CategoryChipRow
import com.example.ui.components.EpisodePosterCard
import com.example.ui.components.NetworkBanner
import com.example.ui.components.StreamUrlDialog
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted

@Composable
fun LibraryScreen(
    episodes: List<Episode>,
    selectedCategory: StoryCategory,
    favorites: Set<String>,
    watchHistoryMap: Map<String, WatchHistoryEntity>,
    downloads: Map<String, DownloadEntity>,
    langCode: String,
    isOnline: Boolean,
    onSelectCategory: (StoryCategory) -> Unit,
    onEpisodeClick: (Episode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddAndPlayStream: (title: String, url: String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var playableOnly by remember { mutableStateOf(false) }
    var showStreamDialog by remember { mutableStateOf(false) }

    val filteredEpisodes = remember(episodes, selectedCategory, searchQuery, playableOnly, langCode) {
        val q = searchQuery.trim().lowercase()
        episodes.filter { ep ->
            val catMatch = selectedCategory == StoryCategory.ALL ||
                ep.category == selectedCategory ||
                ep.secondaryCategory == selectedCategory
            val readyMatch = !playableOnly || ep.isPlayable
            val queryMatch = q.isEmpty() ||
                ep.title.resolve(langCode).lowercase().contains(q) ||
                ep.seriesTitle.resolve(langCode).lowercase().contains(q) ||
                ep.description.resolve(langCode).lowercase().contains(q)
            catMatch && readyMatch && queryMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
    ) {
        Text(
            text = stringResource(R.string.nav_library),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        NetworkBanner(isOnline = isOnline)

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(stringResource(R.string.search_hint), color = SlateMuted) },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = SkyCyan)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Clear, contentDescription = "Clear", tint = SlateMuted)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CosmicSurface,
                unfocusedContainerColor = CosmicSurface,
                focusedBorderColor = ElectricPurple,
                unfocusedBorderColor = CosmicOutline,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("library_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        CategoryChipRow(
            selected = selectedCategory,
            onSelect = onSelectCategory
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = playableOnly,
                onClick = { playableOnly = !playableOnly },
                modifier = Modifier.testTag("filter_playable_only"),
                label = { Text(stringResource(R.string.filter_ready_only)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = SapphireBlue,
                    selectedLabelColor = Color.White,
                    containerColor = CosmicSurface,
                    labelColor = SlateMuted
                )
            )

            Button(
                onClick = { showStreamDialog = true },
                modifier = Modifier.testTag("open_stream_url_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LiveTv,
                    contentDescription = null,
                    tint = RadiantGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_open_stream_url),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredEpisodes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.VideoLibrary,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.empty_library_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.empty_library_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 900.dp -> 3
                    maxWidth >= 600.dp -> 2
                    else -> 1
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredEpisodes, key = { it.id }) { ep ->
                        EpisodePosterCard(
                            episode = ep,
                            langCode = langCode,
                            isFavorite = favorites.contains(ep.id),
                            history = watchHistoryMap[ep.id],
                            download = downloads[ep.id],
                            onPlayClick = { onEpisodeClick(ep) },
                            onToggleFavorite = { onToggleFavorite(ep.id) }
                        )
                    }
                }
            }
        }
    }

    if (showStreamDialog) {
        StreamUrlDialog(
            onDismiss = { showStreamDialog = false },
            onPlayStream = { title, url ->
                showStreamDialog = false
                onAddAndPlayStream(title, url)
            }
        )
    }
}
