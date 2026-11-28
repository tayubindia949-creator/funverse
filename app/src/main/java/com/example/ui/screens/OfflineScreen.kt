package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DownloadEntity
import com.example.data.repository.StorageInfo
import com.example.model.Episode
import com.example.model.MediaAvailability
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.formatBytes
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted

@Composable
fun OfflineScreen(
    episodes: List<Episode>,
    downloads: Map<String, DownloadEntity>,
    storageInfo: StorageInfo,
    langCode: String,
    isOnline: Boolean,
    onRefreshStorage: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onStartDownload: (Episode) -> Unit,
    onDeleteDownload: (String) -> Unit
) {
    LaunchedEffect(Unit) {
        onRefreshStorage()
    }

    val bundledEpisodes = remember(episodes) {
        episodes.filter { it.availability == MediaAvailability.BUNDLED_OFFLINE }
    }
    val downloadableEpisodes = remember(episodes) {
        episodes.filter { it.isDownloadable }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.offline_title),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        // Storage Card
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = CosmicSurface,
                border = BorderStroke(1.dp, CosmicOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SapphireBlue.copy(alpha = 0.2f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SdStorage,
                            contentDescription = null,
                            tint = SkyCyan,
                            modifier = Modifier
                                .padding(12.dp)
                                .size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(
                                R.string.offline_storage_available,
                                formatBytes(storageInfo.availableBytes)
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                R.string.offline_storage_used,
                                formatBytes(storageInfo.funverseUsedBytes)
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = RadiantGold
                        )
                    }
                }
            }
        }

        // Bundled Offline Originals
        item {
            Text(
                text = stringResource(R.string.offline_bundled_header),
                style = MaterialTheme.typography.titleLarge,
                color = EmeraldReady,
                fontWeight = FontWeight.SemiBold
            )
        }

        items(bundledEpisodes, key = { "bundled_${it.id}" }) { ep ->
            OfflineEpisodeRow(
                episode = ep,
                download = null,
                langCode = langCode,
                isOnline = isOnline,
                onPlay = { onPlayEpisode(ep) },
                onDownload = {},
                onDelete = {}
            )
        }

        // Downloadable Online Streams
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.offline_downloaded_header),
                style = MaterialTheme.typography.titleLarge,
                color = SkyCyan,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (downloadableEpisodes.isEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.offline_no_downloads),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }
        } else {
            items(downloadableEpisodes, key = { "dl_${it.id}" }) { ep ->
                OfflineEpisodeRow(
                    episode = ep,
                    download = downloads[ep.id],
                    langCode = langCode,
                    isOnline = isOnline,
                    onPlay = { onPlayEpisode(ep) },
                    onDownload = { onStartDownload(ep) },
                    onDelete = { onDeleteDownload(ep.id) }
                )
            }
        }
    }
}

@Composable
private fun OfflineEpisodeRow(
    episode: Episode,
    download: DownloadEntity?,
    langCode: String,
    isOnline: Boolean,
    onPlay: () -> Unit,
    onDownload: () -> Unit,
    onDelete: () -> Unit
) {
    val isBundled = episode.availability == MediaAvailability.BUNDLED_OFFLINE
    val isCompleted = download?.status == "COMPLETED"
    val isDownloading = download?.status == "DOWNLOADING"

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isBundled || isCompleted || isOnline, onClick = onPlay),
        shape = MaterialTheme.shapes.medium,
        color = CosmicSurface,
        border = BorderStroke(1.dp, CosmicOutline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = episode.thumbnailRes),
                    contentDescription = episode.title.resolve(langCode),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(width = 112.dp, height = 66.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    AvailabilityBadge(episode = episode, download = download)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = episode.title.resolve(langCode),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = episode.seriesTitle.resolve(langCode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when {
                    isBundled -> {
                        IconButton(
                            onClick = onPlay,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("offline_play_${episode.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = stringResource(R.string.action_watch_now),
                                tint = EmeraldReady
                            )
                        }
                    }
                    isCompleted -> {
                        Row {
                            IconButton(
                                onClick = onPlay,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.action_watch_now),
                                    tint = SkyCyan
                                )
                            }
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = stringResource(R.string.action_delete_download),
                                    tint = SlateMuted
                                )
                            }
                        }
                    }
                    isDownloading -> {
                        Text(
                            text = "${download?.progressPercent ?: 0}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = RadiantGold
                        )
                    }
                    else -> {
                        OutlinedButton(
                            onClick = onDownload,
                            enabled = isOnline,
                            modifier = Modifier.testTag("download_btn_${episode.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_download))
                        }
                    }
                }
            }

            if (isDownloading && download != null) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (download.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = RadiantGold,
                    trackColor = CosmicOutline
                )
            } else if (isCompleted && download != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldReady,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatBytes(download.fileSizeBytes),
                        style = MaterialTheme.typography.labelSmall,
                        color = SlateMuted
                    )
                }
            }
        }
    }
}
