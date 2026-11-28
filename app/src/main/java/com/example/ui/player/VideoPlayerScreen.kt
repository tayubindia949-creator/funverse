package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.ClosedCaptionOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackGroup
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.DownloadEntity
import com.example.data.local.UserPreferences
import com.example.data.repository.FunverseRepository
import com.example.model.Episode
import com.example.model.MediaAvailability
import com.example.model.StreamProtocol
import com.example.ui.components.AvailabilityBadge
import com.example.ui.components.EpisodePosterCard
import com.example.ui.components.formatTimeMs
import com.example.ui.theme.CosmicAbyss
import com.example.ui.theme.CosmicOutline
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElectricPurpleBright
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SkyCyan
import com.example.ui.theme.SlateMuted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private data class SelectableTrack(
    val group: TrackGroup,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isSelected: Boolean
)

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    episode: Episode,
    allEpisodes: List<Episode>,
    download: DownloadEntity?,
    preferences: UserPreferences,
    isOnline: Boolean,
    isFavorite: Boolean,
    repository: FunverseRepository,
    onBack: () -> Unit,
    onSelectEpisode: (String) -> Unit,
    onToggleFavorite: () -> Unit,
    onGoOffline: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val langCode = preferences.languageCode

    var isFullscreen by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isSeeking by remember { mutableStateOf(false) }
    var sliderPosMs by remember { mutableFloatStateOf(0f) }

    var volume by remember { mutableFloatStateOf(1f) }
    var isMuted by remember { mutableStateOf(false) }
    var showVolumeSlider by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }

    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showAudioDialog by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }

    var textTracks by remember { mutableStateOf<List<SelectableTrack>>(emptyList()) }
    var audioTracks by remember { mutableStateOf<List<SelectableTrack>>(emptyList()) }
    var defaultSubtitleApplied by remember(episode.id) { mutableStateOf(false) }

    // Auto-next countdown state
    val nextEpisode = remember(episode, allEpisodes) {
        episode.nextEpisodeId?.let { nextId ->
            allEpisodes.firstOrNull { it.id == nextId && it.isPlayable }
        } ?: allEpisodes.firstOrNull { it.id != episode.id && it.isPlayable && it.isOriginalFunverse }
    }
    var showAutoNextOverlay by remember(episode.id) { mutableStateOf(false) }
    var autoNextSeconds by remember(episode.id) { mutableIntStateOf(5) }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build()
    }

    // Handle hardware back button cleanly
    BackHandler {
        if (isFullscreen) {
            isFullscreen = false
        } else {
            onBack()
        }
    }

    // Manage fullscreen orientation and system bars
    DisposableEffect(isFullscreen, activity) {
        if (activity != null) {
            val window = activity.window
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            if (activity != null && isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                val controller = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun buildMediaItem(ep: Episode, dl: DownloadEntity?): MediaItem? {
        val localFile = dl?.takeIf { it.status == "COMPLETED" }?.localFilePath?.let { File(it) }
        val baseBuilder = MediaItem.Builder()

        when {
            localFile != null && localFile.exists() -> {
                baseBuilder.setUri(Uri.fromFile(localFile))
                    .setMimeType(MimeTypes.VIDEO_MP4)
            }
            ep.bundledVideoRes != null -> {
                val rawUri = Uri.parse("android.resource://${context.packageName}/${ep.bundledVideoRes}")
                baseBuilder.setUri(rawUri)
                    .setMimeType(MimeTypes.VIDEO_MP4)
            }
            !ep.streamUrl.isNullOrBlank() -> {
                baseBuilder.setUri(ep.streamUrl)
                when (ep.protocol) {
                    StreamProtocol.HLS -> baseBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
                    StreamProtocol.DASH -> baseBuilder.setMimeType(MimeTypes.APPLICATION_MPD)
                    StreamProtocol.HTTP_MP4 -> baseBuilder.setMimeType(MimeTypes.VIDEO_MP4)
                    else -> Unit
                }
            }
            else -> return null
        }

        if (ep.subtitles.isNotEmpty()) {
            val subConfigs = ep.subtitles.map { sub ->
                val subUri = Uri.parse("android.resource://${context.packageName}/${sub.rawResId}")
                MediaItem.SubtitleConfiguration.Builder(subUri)
                    .setMimeType(MimeTypes.TEXT_VTT)
                    .setLanguage(sub.languageCode)
                    .setLabel(sub.label)
                    .setSelectionFlags(
                        if (sub.languageCode == preferences.defaultSubtitleLang) C.SELECTION_FLAG_DEFAULT else 0
                    )
                    .build()
            }
            baseBuilder.setSubtitleConfigurations(subConfigs)
        }

        return baseBuilder.build()
    }

    fun refreshTracks(tracks: Tracks) {
        val tList = mutableListOf<SelectableTrack>()
        val aList = mutableListOf<SelectableTrack>()

        tracks.groups.forEach { group ->
            when (group.type) {
                C.TRACK_TYPE_TEXT -> {
                    for (i in 0 until group.length) {
                        if (group.isTrackSupported(i)) {
                            val fmt = group.getTrackFormat(i)
                            val lang = fmt.language
                            val label = fmt.label ?: lang?.uppercase() ?: "Subtitle ${tList.size + 1}"
                            tList.add(
                                SelectableTrack(
                                    group = group.mediaTrackGroup,
                                    trackIndex = i,
                                    label = label,
                                    language = lang,
                                    isSelected = group.isTrackSelected(i)
                                )
                            )
                        }
                    }
                }
                C.TRACK_TYPE_AUDIO -> {
                    for (i in 0 until group.length) {
                        if (group.isTrackSupported(i)) {
                            val fmt = group.getTrackFormat(i)
                            val lang = fmt.language
                            val fallbackName = when {
                                lang == "eng" -> "Story Mix (Voice & Music)"
                                lang == "zxx" -> "Instrumental Score"
                                !fmt.label.isNullOrBlank() -> fmt.label!!
                                !lang.isNullOrBlank() -> "Audio ($lang)"
                                else -> "Audio Track ${aList.size + 1}"
                            }
                            aList.add(
                                SelectableTrack(
                                    group = group.mediaTrackGroup,
                                    trackIndex = i,
                                    label = fmt.label ?: fallbackName,
                                    language = lang,
                                    isSelected = group.isTrackSelected(i)
                                )
                            )
                        }
                    }
                }
            }
        }
        textTracks = tList
        audioTracks = aList
    }

    // Prepare media item & restore saved watch position
    LaunchedEffect(episode.id, download?.status) {
        playbackError = null
        isBuffering = true
        showAutoNextOverlay = false
        defaultSubtitleApplied = false

        val isOfflineOnlyStream = episode.availability == MediaAvailability.ONLINE_STREAM &&
            download?.status != "COMPLETED" &&
            !isOnline

        if (isOfflineOnlyStream) {
            isBuffering = false
            playbackError = context.getString(R.string.player_error_offline)
            return@LaunchedEffect
        }

        val mediaItem = buildMediaItem(episode, download)
        if (mediaItem == null) {
            isBuffering = false
            playbackError = context.getString(R.string.player_error_title)
            return@LaunchedEffect
        }

        val history = repository.getWatchHistory(episode.id)
        val resumePos = if (history != null && !history.completed && history.positionMs > 1500L) {
            history.positionMs
        } else 0L

        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        if (resumePos > 0L) {
            exoPlayer.seekTo(resumePos)
        }
        exoPlayer.playWhenReady = true
    }

    // Attach Player.Listener
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
                if (playbackState == Player.STATE_ENDED) {
                    coroutineScope.launch {
                        repository.saveWatchProgress(
                            episode.id,
                            exoPlayer.duration.coerceAtLeast(0L),
                            exoPlayer.duration.coerceAtLeast(0L)
                        )
                    }
                    if (preferences.autoPlayNext && nextEpisode != null) {
                        autoNextSeconds = 5
                        showAutoNextOverlay = true
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                refreshTracks(tracks)
                if (!defaultSubtitleApplied) {
                    defaultSubtitleApplied = true
                    val prefLang = preferences.defaultSubtitleLang
                    if (prefLang == "off") {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                            .build()
                    } else {
                        val match = textTracks.firstOrNull { it.language == prefLang }
                        if (match != null) {
                            exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                .buildUpon()
                                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                .setOverrideForType(TrackSelectionOverride(match.group, match.trackIndex))
                                .build()
                        }
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playbackError = if (!isOnline && episode.availability == MediaAvailability.ONLINE_STREAM) {
                    context.getString(R.string.player_error_offline)
                } else {
                    error.localizedMessage ?: context.getString(R.string.player_error_title)
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Lifecycle pause/resume and release on dispose
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                val pos = exoPlayer.currentPosition
                val dur = exoPlayer.duration
                if (dur > 0) {
                    coroutineScope.launch {
                        repository.saveWatchProgress(episode.id, pos, dur)
                    }
                }
                exoPlayer.pause()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            val pos = exoPlayer.currentPosition
            val dur = exoPlayer.duration
            if (dur > 0) {
                coroutineScope.launch {
                    repository.saveWatchProgress(episode.id, pos, dur)
                }
            }
            exoPlayer.release()
        }
    }

    // Poll playback position & persist progress periodically
    LaunchedEffect(exoPlayer, episode.id) {
        var tick = 0
        while (true) {
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = dur
            if (!isSeeking) {
                currentPosMs = pos
                sliderPosMs = pos.toFloat()
            }
            tick++
            if (tick % 4 == 0 && exoPlayer.isPlaying && dur > 0L) {
                repository.saveWatchProgress(episode.id, pos, dur)
            }
            delay(500L)
        }
    }

    // Auto-hide controls while playing
    LaunchedEffect(showControls, isPlaying) {
        if (showControls && isPlaying) {
            delay(4000L)
            showControls = false
            showVolumeSlider = false
        }
    }

    // Auto-next countdown timer
    LaunchedEffect(showAutoNextOverlay) {
        if (showAutoNextOverlay && nextEpisode != null) {
            while (autoNextSeconds > 0 && showAutoNextOverlay) {
                delay(1000L)
                autoNextSeconds -= 1
            }
            if (showAutoNextOverlay) {
                showAutoNextOverlay = false
                onSelectEpisode(nextEpisode.id)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CosmicVoid)
            .then(if (!isFullscreen) Modifier.statusBarsPadding() else Modifier)
    ) {
        // Video Surface Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isFullscreen) Modifier.fillMaxSize()
                    else Modifier.aspectRatio(16f / 9f)
                )
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    showControls = !showControls
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Buffering indicator
            if (isBuffering && playbackError == null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = RadiantGold,
                        trackColor = ElectricPurple.copy(alpha = 0.25f)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.player_loading),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }

            // Network / Playback error overlay
            if (playbackError != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CosmicVoid.copy(alpha = 0.9f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = stringResource(R.string.player_error_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = playbackError!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    playbackError = null
                                    isBuffering = true
                                    buildMediaItem(episode, download)?.let {
                                        exoPlayer.setMediaItem(it)
                                        exoPlayer.prepare()
                                        exoPlayer.playWhenReady = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.player_retry))
                            }
                            OutlinedButton(onClick = onGoOffline) {
                                Text(stringResource(R.string.player_go_offline), color = RadiantGold)
                            }
                        }
                    }
                }
            }

            // Cinema Controls Overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = showControls && playbackError == null && !showAutoNextOverlay,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    CosmicVoid.copy(alpha = 0.8f),
                                    Color.Black.copy(alpha = 0.25f),
                                    CosmicVoid.copy(alpha = 0.9f)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    // Top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            IconButton(
                                onClick = {
                                    if (isFullscreen) isFullscreen = false else onBack()
                                },
                                modifier = Modifier.testTag("player_back_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.player_back),
                                    tint = Color.White
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = episode.title.resolve(langCode),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = episode.seriesTitle.resolve(langCode),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showSubtitleDialog = true },
                                modifier = Modifier.testTag("player_subtitles_btn")
                            ) {
                                val subActive = textTracks.any { it.isSelected }
                                Icon(
                                    imageVector = if (subActive) Icons.Filled.ClosedCaption else Icons.Filled.ClosedCaptionOff,
                                    contentDescription = stringResource(R.string.player_subtitles),
                                    tint = if (subActive) RadiantGold else Color.White
                                )
                            }
                            IconButton(
                                onClick = { showAudioDialog = true },
                                modifier = Modifier.testTag("player_audio_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AudioFile,
                                    contentDescription = stringResource(R.string.player_audio_tracks),
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = { showSpeedDialog = true },
                                modifier = Modifier.testTag("player_speed_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Speed,
                                    contentDescription = stringResource(R.string.player_speed),
                                    tint = if (playbackSpeed != 1f) RadiantGold else Color.White
                                )
                            }
                            IconButton(
                                onClick = { isFullscreen = !isFullscreen },
                                modifier = Modifier.testTag("player_fullscreen_btn")
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                                    contentDescription = stringResource(
                                        if (isFullscreen) R.string.player_exit_fullscreen else R.string.player_fullscreen
                                    ),
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Center playback transport buttons
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_rewind_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Replay10,
                                contentDescription = stringResource(R.string.player_rewind_10),
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = ElectricPurple,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .testTag("player_play_pause_btn")
                                .clickable {
                                    if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                            exoPlayer.seekTo(0L)
                                        }
                                        exoPlayer.play()
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(R.string.player_play_pause),
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val target = exoPlayer.currentPosition + 10_000L
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                exoPlayer.seekTo(if (maxDur > 0L) target.coerceAtMost(maxDur) else target)
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_forward_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forward10,
                                contentDescription = stringResource(R.string.player_forward_10),
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    // Bottom seek bar + time + volume
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        if (showVolumeSlider) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.player_volume),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RadiantGold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = if (isMuted) 0f else volume,
                                    onValueChange = { v ->
                                        volume = v
                                        isMuted = v == 0f
                                        exoPlayer.volume = v
                                    },
                                    valueRange = 0f..1f,
                                    modifier = Modifier.weight(1f),
                                    colors = SliderDefaults.colors(
                                        thumbColor = RadiantGold,
                                        activeTrackColor = RadiantGold
                                    )
                                )
                            }
                        }

                        Slider(
                            value = sliderPosMs.coerceIn(0f, durationMs.coerceAtLeast(1L).toFloat()),
                            onValueChange = { newVal ->
                                isSeeking = true
                                sliderPosMs = newVal
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(sliderPosMs.toLong())
                                currentPosMs = sliderPosMs.toLong()
                                isSeeking = false
                            },
                            valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .testTag("player_seek_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = RadiantGold,
                                activeTrackColor = ElectricPurpleBright,
                                inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatTimeMs(if (isSeeking) sliderPosMs.toLong() else currentPosMs)} / ${formatTimeMs(durationMs)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (showVolumeSlider) {
                                            isMuted = !isMuted
                                            exoPlayer.volume = if (isMuted) 0f else volume
                                        } else {
                                            showVolumeSlider = true
                                        }
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isMuted || volume == 0f)
                                            Icons.AutoMirrored.Filled.VolumeOff
                                        else
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = stringResource(R.string.player_volume),
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                if (nextEpisode != null) {
                                    TextButton(
                                        onClick = { onSelectEpisode(nextEpisode.id) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SkipNext,
                                            contentDescription = null,
                                            tint = RadiantGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = stringResource(R.string.player_play_next_now),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RadiantGold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Auto-Next Episode Countdown Overlay
            if (showAutoNextOverlay && nextEpisode != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(CosmicVoid.copy(alpha = 0.88f))
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = CosmicSurface,
                        border = BorderStroke(1.dp, ElectricPurpleBright.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.player_next_episode_in, autoNextSeconds),
                                style = MaterialTheme.typography.labelLarge,
                                color = RadiantGold
                            )
                            Text(
                                text = nextEpisode.title.resolve(langCode),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedButton(onClick = { showAutoNextOverlay = false }) {
                                    Text(stringResource(R.string.player_cancel_next))
                                }
                                Button(
                                    onClick = {
                                        showAutoNextOverlay = false
                                        onSelectEpisode(nextEpisode.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricPurple)
                                ) {
                                    Text(stringResource(R.string.player_play_next_now))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Portrait Episode Metadata + Queue below the player
        if (!isFullscreen) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            AvailabilityBadge(episode = episode, download = download)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = episode.seriesTitle.resolve(langCode),
                                style = MaterialTheme.typography.labelLarge,
                                color = SkyCyan
                            )
                            Text(
                                text = episode.title.resolve(langCode),
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("player_favorite_btn")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) RadiantGold else SlateMuted
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = episode.description.resolve(langCode),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Quick Track & Subtitle Pills
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showSubtitleDialog = true },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, CosmicOutline)
                        ) {
                            Icon(Icons.Filled.ClosedCaption, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.player_subtitles))
                        }
                        OutlinedButton(
                            onClick = { showAudioDialog = true },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, CosmicOutline)
                        ) {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.player_audio_tracks))
                        }
                    }
                }

                // Up Next Queue
                val queueEpisodes = allEpisodes.filter { it.id != episode.id && it.isPlayable }
                if (queueEpisodes.isNotEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.section_popular),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    items(queueEpisodes, key = { it.id }) { qEp ->
                        EpisodePosterCard(
                            episode = qEp,
                            langCode = langCode,
                            isFavorite = false,
                            history = null,
                            download = null,
                            onPlayClick = { onSelectEpisode(qEp.id) },
                            onToggleFavorite = {},
                            compact = true
                        )
                    }
                }
            }
        }
    }

    // Subtitle Selection Dialog
    if (showSubtitleDialog) {
        val anySelected = textTracks.any { it.isSelected }
        AlertDialog(
            onDismissRequest = { showSubtitleDialog = false },
            containerColor = CosmicSurface,
            title = { Text(stringResource(R.string.player_subtitles)) },
            text = {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                    .buildUpon()
                                    .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                                    .build()
                                showSubtitleDialog = false
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = !anySelected, onClick = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.player_sub_off))
                    }
                    textTracks.forEach { track ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                        .buildUpon()
                                        .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                                        .setOverrideForType(TrackSelectionOverride(track.group, track.trackIndex))
                                        .build()
                                    showSubtitleDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = track.isSelected, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(track.label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSubtitleDialog = false }) {
                    Text(stringResource(R.string.pending_dialog_close))
                }
            }
        )
    }

    // Audio Track Selection Dialog
    if (showAudioDialog) {
        AlertDialog(
            onDismissRequest = { showAudioDialog = false },
            containerColor = CosmicSurface,
            title = { Text(stringResource(R.string.player_audio_tracks)) },
            text = {
                Column {
                    if (audioTracks.isEmpty()) {
                        Text(
                            text = stringResource(R.string.player_no_audio_tracks),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    } else {
                        audioTracks.forEach { track ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                                            .buildUpon()
                                            .setOverrideForType(TrackSelectionOverride(track.group, track.trackIndex))
                                            .build()
                                        showAudioDialog = false
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = track.isSelected, onClick = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(track.label)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAudioDialog = false }) {
                    Text(stringResource(R.string.pending_dialog_close))
                }
            }
        )
    }

    // Playback Speed Dialog
    if (showSpeedDialog) {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f)
        AlertDialog(
            onDismissRequest = { showSpeedDialog = false },
            containerColor = CosmicSurface,
            title = { Text(stringResource(R.string.player_speed)) },
            text = {
                Column {
                    speeds.forEach { spd ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playbackSpeed = spd
                                    exoPlayer.setPlaybackSpeed(spd)
                                    showSpeedDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = playbackSpeed == spd, onClick = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${spd}x")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpeedDialog = false }) {
                    Text(stringResource(R.string.pending_dialog_close))
                }
            }
        )
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
