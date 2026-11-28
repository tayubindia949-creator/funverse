package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DownloadEntity
import com.example.data.local.WatchHistoryEntity
import com.example.model.Episode
import com.example.ui.components.EpisodePosterCard
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted

@Composable
fun FavoritesScreen(
    episodes: List<Episode>,
    favorites: Set<String>,
    watchHistoryList: List<WatchHistoryEntity>,
    watchHistoryMap: Map<String, WatchHistoryEntity>,
    downloads: Map<String, DownloadEntity>,
    langCode: String,
    onEpisodeClick: (Episode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val favoriteEpisodes = remember(episodes, favorites) {
        episodes.filter { favorites.contains(it.id) }
    }
    val historyPairs = remember(episodes, watchHistoryList) {
        watchHistoryList.mapNotNull { h ->
            episodes.firstOrNull { it.id == h.episodeId }?.let { ep -> ep to h }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
    ) {
        Text(
            text = stringResource(R.string.favorites_title),
            style = MaterialTheme.typography.headlineMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CosmicVoid,
            contentColor = RadiantGold,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = RadiantGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(stringResource(R.string.tab_favorites)) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(stringResource(R.string.tab_history)) }
            )
        }

        if (selectedTab == 0) {
            if (favoriteEpisodes.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Filled.FavoriteBorder,
                    title = stringResource(R.string.empty_favorites_title),
                    body = stringResource(R.string.empty_favorites_body)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favoriteEpisodes, key = { it.id }) { ep ->
                        EpisodePosterCard(
                            episode = ep,
                            langCode = langCode,
                            isFavorite = true,
                            history = watchHistoryMap[ep.id],
                            download = downloads[ep.id],
                            onPlayClick = { onEpisodeClick(ep) },
                            onToggleFavorite = { onToggleFavorite(ep.id) }
                        )
                    }
                }
            }
        } else {
            if (historyPairs.isEmpty()) {
                EmptyStateBox(
                    icon = Icons.Filled.History,
                    title = stringResource(R.string.empty_history_title),
                    body = stringResource(R.string.empty_history_body)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = onClearHistory) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = null,
                                    tint = RadiantGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_clear_history), color = RadiantGold)
                            }
                        }
                    }

                    items(historyPairs, key = { it.first.id }) { (ep, hist) ->
                        val progress = if (hist.durationMs > 0) {
                            (hist.positionMs.toFloat() / hist.durationMs.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEpisodeClick(ep) },
                            shape = MaterialTheme.shapes.medium,
                            color = CosmicSurface,
                            border = BorderStroke(1.dp, CosmicOutline)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                        painter = painterResource(id = ep.thumbnailRes),
                                        contentDescription = ep.title.resolve(langCode),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(width = 104.dp, height = 60.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ep.title.resolve(langCode),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${formatTimeMs(hist.positionMs)} / ${formatTimeMs(hist.durationMs)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SkyCyan
                                        )
                                    }
                                    IconButton(onClick = { onEpisodeClick(ep) }) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = stringResource(R.string.action_resume),
                                            tint = ElectricPurple
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(3.dp),
                                    color = RadiantGold,
                                    trackColor = CosmicOutline
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyStateBox(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SlateMuted,
            modifier = Modifier.size(56.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = SlateMuted
        )
    }
}
