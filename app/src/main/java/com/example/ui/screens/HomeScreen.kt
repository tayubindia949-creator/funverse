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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.example.data.local.UserPreferences
import com.example.data.local.WatchHistoryEntity
import com.example.model.Episode
import com.example.model.StoryCategory
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.CategoryChipRow
import com.example.ui.components.EpisodePosterCard
import com.example.ui.components.FunverseTopBar
import com.example.ui.components.NetworkBanner
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted

@Composable
fun HomeScreen(
    episodes: List<Episode>,
    favorites: Set<String>,
    watchHistoryList: List<WatchHistoryEntity>,
    watchHistoryMap: Map<String, WatchHistoryEntity>,
    downloads: Map<String, DownloadEntity>,
    preferences: UserPreferences,
    isOnline: Boolean,
    onEpisodeClick: (Episode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCategoryClick: (StoryCategory) -> Unit,
    onSeeAllLibrary: () -> Unit
) {
    val langCode = preferences.languageCode

    val featuredEpisodes = remember(episodes) {
        episodes.filter { it.isFeatured }.ifEmpty { episodes.take(4) }
    }
    val continueWatchingEpisodes = remember(episodes, watchHistoryList) {
        watchHistoryList.mapNotNull { h -> episodes.firstOrNull { it.id == h.episodeId && it.isPlayable } }
    }
    val popularEpisodes = remember(episodes, preferences.kidsSafeMode) {
        val base = episodes.filter { it.isPopular || it.isOriginalFunverse }
        if (preferences.kidsSafeMode) {
            base.sortedByDescending { it.category == StoryCategory.EDUCATIONAL || it.category == StoryCategory.FAMILY }
        } else base
    }
    val newEpisodes = remember(episodes) {
        episodes.filter { it.isNew }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            FunverseTopBar(isOnline = isOnline)
            NetworkBanner(isOnline = isOnline)
        }

        // Featured Hero Carousel
        if (featuredEpisodes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_featured),
                    onSeeAll = onSeeAllLibrary
                )
                Spacer(modifier = Modifier.height(10.dp))
                val pagerState = rememberPagerState(pageCount = { featuredEpisodes.size })
                Column {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        pageSpacing = 12.dp
                    ) { page ->
                        val ep = featuredEpisodes[page]
                        FeaturedHeroCard(
                            episode = ep,
                            langCode = langCode,
                            isFavorite = favorites.contains(ep.id),
                            download = downloads[ep.id],
                            onWatchClick = { onEpisodeClick(ep) },
                            onToggleFavorite = { onToggleFavorite(ep.id) }
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(featuredEpisodes.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(if (selected) 20.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) RadiantGold else CosmicOutline)
                            )
                        }
                    }
                }
            }
        }

        // Categories quick explore
        item {
            SectionHeader(title = stringResource(R.string.section_categories), onSeeAll = null)
            Spacer(modifier = Modifier.height(8.dp))
            CategoryChipRow(
                selected = StoryCategory.ALL,
                onSelect = onCategoryClick
            )
        }

        // Continue Watching Rail
        if (continueWatchingEpisodes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_continue_watching),
                    onSeeAll = null
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(continueWatchingEpisodes, key = { "cw_${it.id}" }) { ep ->
                        EpisodePosterCard(
                            episode = ep,
                            langCode = langCode,
                            isFavorite = favorites.contains(ep.id),
                            history = watchHistoryMap[ep.id],
                            download = downloads[ep.id],
                            onPlayClick = { onEpisodeClick(ep) },
                            onToggleFavorite = { onToggleFavorite(ep.id) },
                            modifier = Modifier.width(248.dp),
                            compact = true
                        )
                    }
                }
            }
        }

        // Popular Stories Rail
        item {
            SectionHeader(
                title = stringResource(R.string.section_popular),
                onSeeAll = onSeeAllLibrary
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(popularEpisodes, key = { "pop_${it.id}" }) { ep ->
                    EpisodePosterCard(
                        episode = ep,
                        langCode = langCode,
                        isFavorite = favorites.contains(ep.id),
                        history = watchHistoryMap[ep.id],
                        download = downloads[ep.id],
                        onPlayClick = { onEpisodeClick(ep) },
                        onToggleFavorite = { onToggleFavorite(ep.id) },
                        modifier = Modifier.width(256.dp),
                        compact = false
                    )
                }
            }
        }

        // New Episodes Rail (including upcoming Media Pending items honestly labeled)
        if (newEpisodes.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_new_episodes),
                    onSeeAll = onSeeAllLibrary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(newEpisodes, key = { "new_${it.id}" }) { ep ->
                        EpisodePosterCard(
                            episode = ep,
                            langCode = langCode,
                            isFavorite = favorites.contains(ep.id),
                            history = watchHistoryMap[ep.id],
                            download = downloads[ep.id],
                            onPlayClick = { onEpisodeClick(ep) },
                            onToggleFavorite = { onToggleFavorite(ep.id) },
                            modifier = Modifier.width(256.dp),
                            compact = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    episode: Episode,
    langCode: String,
    isFavorite: Boolean,
    download: DownloadEntity?,
    onWatchClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(236.dp)
            .testTag("featured_card_${episode.id}")
            .clickable(onClick = onWatchClick),
        shape = MaterialTheme.shapes.large,
        color = CosmicSurface,
        border = BorderStroke(1.dp, CosmicOutline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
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
                                CosmicVoid.copy(alpha = 0.15f),
                                CosmicVoid.copy(alpha = 0.65f),
                                CosmicVoid.copy(alpha = 0.96f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvailabilityBadge(episode = episode, download = download)

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = ElectricPurple.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = episode.ageRating,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                Text(
                    text = episode.seriesTitle.resolve(langCode),
                    style = MaterialTheme.typography.labelLarge,
                    color = SkyCyan
                )
                Text(
                    text = episode.title.resolve(langCode),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = episode.description.resolve(langCode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onWatchClick,
                        modifier = Modifier.testTag("hero_watch_${episode.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = RadiantGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_watch_now), color = Color.White)
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CosmicSurface.copy(alpha = 0.8f))
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) RadiantGold else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    onSeeAll: (() -> Unit)?
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text(
                    text = stringResource(R.string.action_view_all),
                    style = MaterialTheme.typography.labelLarge,
                    color = RadiantGold
                )
            }
        }
    }
}
