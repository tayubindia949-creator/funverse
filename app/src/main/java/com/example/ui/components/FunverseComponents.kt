package com.example.ui.components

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SentimentVerySatisfied
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DownloadEntity
import com.example.data.local.WatchHistoryEntity
import com.example.model.Episode
import com.example.model.MediaAvailability
import com.example.model.StoryCategory
import com.example.ui.theme.CosmicAbyss
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicSurfaceElevated
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElectricPurpleBright
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WarmGold

@Composable
fun FunverseTopBar(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ElectricPurple, SapphireBlue)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = stringResource(R.string.app_name),
                    tint = RadiantGold,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = RadiantGold
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = if (isOnline) EmeraldReady.copy(alpha = 0.16f) else WarmGold.copy(alpha = 0.18f),
            border = BorderStroke(
                1.dp,
                if (isOnline) EmeraldReady.copy(alpha = 0.5f) else WarmGold.copy(alpha = 0.6f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Filled.Wifi else Icons.Filled.CloudOff,
                    contentDescription = null,
                    tint = if (isOnline) EmeraldReady else RadiantGold,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isOnline) "Online" else "Offline",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOnline) EmeraldReady else RadiantGold
                )
            }
        }
    }
}

@Composable
fun NetworkBanner(
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isOnline) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(14.dp),
            color = WarmGold.copy(alpha = 0.14f),
            border = BorderStroke(1.dp, WarmGold.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudOff,
                    contentDescription = null,
                    tint = RadiantGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.status_offline_banner),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun AvailabilityBadge(
    episode: Episode,
    download: DownloadEntity?,
    modifier: Modifier = Modifier
) {
    val (label, color, icon) = when {
        episode.availability == MediaAvailability.BUNDLED_OFFLINE -> Triple(
            stringResource(R.string.badge_offline_ready),
            EmeraldReady,
            Icons.Filled.CheckCircle
        )
        download?.status == "COMPLETED" -> Triple(
            stringResource(R.string.badge_downloaded),
            SkyCyan,
            Icons.Filled.CloudDone
        )
        episode.availability == MediaAvailability.ONLINE_STREAM -> Triple(
            "${stringResource(R.string.badge_online_stream)} • ${episode.protocol.name}",
            ElectricPurpleBright,
            Icons.Filled.LiveTv
        )
        else -> Triple(
            stringResource(R.string.badge_media_pending),
            RadiantGold,
            Icons.Filled.HourglassTop
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = CosmicVoid.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EpisodePosterCard(
    episode: Episode,
    langCode: String,
    isFavorite: Boolean,
    history: WatchHistoryEntity?,
    download: DownloadEntity?,
    onPlayClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val progress = remember(history) {
        if (history != null && history.durationMs > 0L) {
            (history.positionMs.toFloat() / history.durationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f
    }

    Card(
        modifier = modifier
            .testTag("episode_card_${episode.id}")
            .clickable(onClick = onPlayClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, CosmicOutline.copy(alpha = 0.6f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
            ) {
                Image(
                    painter = painterResource(id = episode.thumbnailRes),
                    contentDescription = episode.title.resolve(langCode),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    CosmicVoid.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                AvailabilityBadge(
                    episode = episode,
                    download = download,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(48.dp)
                        .testTag("fav_btn_${episode.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(CosmicVoid.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) RadiantGold else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Play or Pending indicator bottom right
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp),
                    shape = CircleShape,
                    color = if (episode.isPlayable) ElectricPurple else CosmicSurfaceElevated.copy(alpha = 0.9f)
                ) {
                    Icon(
                        imageVector = if (episode.isPlayable) Icons.Filled.PlayArrow else Icons.Filled.HourglassTop,
                        contentDescription = null,
                        tint = if (episode.isPlayable) Color.White else RadiantGold,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(18.dp)
                    )
                }

                // Duration or Episode pill bottom left
                if (episode.durationSeconds > 0) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(6.dp),
                        color = CosmicVoid.copy(alpha = 0.8f)
                    ) {
                        Text(
                            text = formatDuration(episode.durationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (progress > 0.02f) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(3.dp),
                        color = RadiantGold,
                        trackColor = CosmicOutline
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = episode.seriesTitle.resolve(langCode),
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = episode.title.resolve(langCode),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (compact) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!compact) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = episode.description.resolve(langCode),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChipRow(
    selected: StoryCategory,
    onSelect: (StoryCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(StoryCategory.entries) { category ->
            val isSelected = category == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(category) },
                modifier = Modifier.testTag("category_chip_${category.id}"),
                leadingIcon = {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                label = {
                    Text(
                        text = stringResource(categoryStringRes(category)),
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ElectricPurple,
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = RadiantGold,
                    containerColor = CosmicSurface,
                    labelColor = SlateMuted,
                    iconColor = SkyCyan
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = CosmicOutline,
                    selectedBorderColor = ElectricPurpleBright
                )
            )
        }
    }
}

@Composable
fun PendingAssetDialog(
    episode: Episode,
    langCode: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.HourglassTop,
                contentDescription = null,
                tint = RadiantGold,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.pending_dialog_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = episode.title.resolve(langCode),
                    style = MaterialTheme.typography.titleMedium,
                    color = SkyCyan
                )
                Text(
                    text = stringResource(
                        R.string.pending_dialog_body,
                        episode.expectedAssetName ?: "res/raw/pending_episode.mp4"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("pending_dialog_close"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text(stringResource(R.string.pending_dialog_close))
            }
        }
    )
}

@Composable
fun StreamUrlDialog(
    onDismiss: () -> Unit,
    onPlayStream: (title: String, url: String) -> Unit
) {
    var urlInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val invalidMsg = stringResource(R.string.stream_invalid_url)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        icon = {
            Icon(
                imageVector = Icons.Filled.LiveTv,
                contentDescription = null,
                tint = SkyCyan,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.stream_dialog_title),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = stringResource(R.string.stream_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        errorMsg = null
                    },
                    label = { Text(stringResource(R.string.stream_url_label)) },
                    singleLine = true,
                    isError = errorMsg != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_url_input")
                )
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(stringResource(R.string.stream_title_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_title_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = urlInput.trim()
                    if (trimmed.startsWith("https://", ignoreCase = true) ||
                        trimmed.startsWith("http://", ignoreCase = true)
                    ) {
                        onPlayStream(titleInput.trim(), trimmed)
                    } else {
                        errorMsg = invalidMsg
                    }
                },
                modifier = Modifier.testTag("stream_play_confirm"),
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text(stringResource(R.string.stream_play_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.player_cancel_next))
            }
        }
    )
}

@Composable
fun MediaInventoryDialog(
    episodes: List<Episode>,
    langCode: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CosmicSurface,
        title = {
            Text(
                text = stringResource(R.string.settings_media_inventory),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(episodes, key = { it.id }) { ep ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CosmicAbyss,
                        border = BorderStroke(1.dp, CosmicOutline)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = ep.title.resolve(langCode),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = when (ep.availability) {
                                    MediaAvailability.BUNDLED_OFFLINE -> "Bundled MP4 + Multi-track AAC + EN/HI/AR VTT"
                                    MediaAvailability.ONLINE_STREAM -> "Online ${ep.protocol.name}: ${ep.streamUrl}"
                                    MediaAvailability.MEDIA_PENDING -> "Pending asset: ${ep.expectedAssetName}"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = when (ep.availability) {
                                    MediaAvailability.BUNDLED_OFFLINE -> EmeraldReady
                                    MediaAvailability.ONLINE_STREAM -> SkyCyan
                                    MediaAvailability.MEDIA_PENDING -> RadiantGold
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
            ) {
                Text(stringResource(R.string.pending_dialog_close))
            }
        }
    )
}

fun categoryIcon(category: StoryCategory): ImageVector = when (category) {
    StoryCategory.ALL -> Icons.Filled.AutoAwesome
    StoryCategory.ADVENTURE -> Icons.Filled.Explore
    StoryCategory.COMEDY -> Icons.Filled.SentimentVerySatisfied
    StoryCategory.FANTASY -> Icons.Filled.AutoAwesome
    StoryCategory.MYSTERY -> Icons.Filled.Psychology
    StoryCategory.FAMILY -> Icons.Filled.FamilyRestroom
    StoryCategory.EDUCATIONAL -> Icons.Filled.School
}

fun categoryStringRes(category: StoryCategory): Int = when (category) {
    StoryCategory.ALL -> R.string.cat_all
    StoryCategory.ADVENTURE -> R.string.cat_adventure
    StoryCategory.COMEDY -> R.string.cat_comedy
    StoryCategory.FANTASY -> R.string.cat_fantasy
    StoryCategory.MYSTERY -> R.string.cat_mystery
    StoryCategory.FAMILY -> R.string.cat_family
    StoryCategory.EDUCATIONAL -> R.string.cat_educational
}

fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%d:%02d".format(mins, secs)
}

fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "%02d:%02d".format(mins, secs)
}

fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return "%.1f MB".format(mb)
    val gb = mb / 1024.0
    return "%.2f GB".format(gb)
}
