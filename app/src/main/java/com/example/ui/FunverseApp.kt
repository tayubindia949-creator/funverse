package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.R
import com.example.model.Episode
import com.example.model.StoryCategory
import com.example.ui.components.PendingAssetDialog
import com.example.ui.player.VideoPlayerScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.OfflineScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CosmicAbyss
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.ElectricPurple
import com.example.ui.theme.ElectricPurpleBright
import com.example.ui.theme.LocalizedFunverseWrapper
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SapphireBlue
import com.example.ui.theme.SlateMuted
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable
sealed interface FunverseRoute {
    @Serializable data object Home : FunverseRoute
    @Serializable data object Library : FunverseRoute
    @Serializable data object Offline : FunverseRoute
    @Serializable data object Favorites : FunverseRoute
    @Serializable data object Settings : FunverseRoute
    @Serializable data class Player(val episodeId: String) : FunverseRoute
}

private data class NavTab(
    val route: FunverseRoute,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

@Composable
fun FunverseApp(
    viewModel: FunverseViewModel = viewModel()
) {
    val preferences by viewModel.preferences.collectAsStateWithLifecycle()
    val episodes by viewModel.episodes.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    val watchHistoryList by viewModel.watchHistoryList.collectAsStateWithLifecycle()
    val watchHistoryMap by viewModel.watchHistoryMap.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val storageInfo by viewModel.storageInfo.collectAsStateWithLifecycle()

    LocalizedFunverseWrapper(languageCode = preferences.languageCode) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = backStackEntry?.destination
        val isPlayerRoute = currentDestination?.hasRoute(FunverseRoute.Player::class) == true

        var libraryCategory by remember { mutableStateOf(StoryCategory.ALL) }
        var pendingEpisode by remember { mutableStateOf<Episode?>(null) }
        var showSplashIntro by remember { mutableStateOf(true) }

        LaunchedEffect(Unit) {
            delay(750L)
            showSplashIntro = false
        }

        val tabs = remember {
            listOf(
                NavTab(FunverseRoute.Home, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
                NavTab(FunverseRoute.Library, R.string.nav_library, Icons.Filled.VideoLibrary, Icons.Outlined.VideoLibrary, "nav_library"),
                NavTab(FunverseRoute.Offline, R.string.nav_offline, Icons.Filled.CloudDownload, Icons.Outlined.CloudDownload, "nav_offline"),
                NavTab(FunverseRoute.Favorites, R.string.nav_favorites, Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
                NavTab(FunverseRoute.Settings, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
            )
        }

        fun openEpisode(ep: Episode) {
            if (ep.isPlayable) {
                navController.navigate(FunverseRoute.Player(ep.id))
            } else {
                pendingEpisode = ep
            }
        }

        fun navigateTab(route: FunverseRoute) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(CosmicVoid)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp && !isPlayerRoute

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = CosmicVoid,
                    contentWindowInsets = if (isPlayerRoute) WindowInsets(0, 0, 0, 0) else WindowInsets.statusBars,
                    bottomBar = {
                        if (!isPlayerRoute && !useNavRail) {
                            NavigationBar(
                                containerColor = CosmicAbyss,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentDestination?.hasRoute(tab.route::class) == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        modifier = Modifier.testTag(tab.tag),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(tab.labelRes),
                                                maxLines = 1
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = RadiantGold,
                                            selectedTextColor = RadiantGold,
                                            indicatorColor = ElectricPurple.copy(alpha = 0.25f),
                                            unselectedIconColor = SlateMuted,
                                            unselectedTextColor = SlateMuted
                                        )
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = CosmicAbyss,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Spacer(modifier = Modifier.height(16.dp))
                                tabs.forEach { tab ->
                                    val selected = currentDestination?.hasRoute(tab.route::class) == true
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTab(tab.route) },
                                        modifier = Modifier.testTag(tab.tag),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = stringResource(tab.labelRes)
                                            )
                                        },
                                        label = { Text(stringResource(tab.labelRes)) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = RadiantGold,
                                            selectedTextColor = RadiantGold,
                                            indicatorColor = ElectricPurple.copy(alpha = 0.25f),
                                            unselectedIconColor = SlateMuted,
                                            unselectedTextColor = SlateMuted
                                        )
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = FunverseRoute.Home,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable<FunverseRoute.Home> {
                                HomeScreen(
                                    episodes = episodes,
                                    favorites = favorites,
                                    watchHistoryList = watchHistoryList,
                                    watchHistoryMap = watchHistoryMap,
                                    downloads = downloads,
                                    preferences = preferences,
                                    isOnline = isOnline,
                                    onEpisodeClick = ::openEpisode,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onCategoryClick = { cat ->
                                        libraryCategory = cat
                                        navigateTab(FunverseRoute.Library)
                                    },
                                    onSeeAllLibrary = {
                                        libraryCategory = StoryCategory.ALL
                                        navigateTab(FunverseRoute.Library)
                                    }
                                )
                            }

                            composable<FunverseRoute.Library> {
                                LibraryScreen(
                                    episodes = episodes,
                                    selectedCategory = libraryCategory,
                                    favorites = favorites,
                                    watchHistoryMap = watchHistoryMap,
                                    downloads = downloads,
                                    langCode = preferences.languageCode,
                                    isOnline = isOnline,
                                    onSelectCategory = { libraryCategory = it },
                                    onEpisodeClick = ::openEpisode,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onAddAndPlayStream = { title, url ->
                                        viewModel.addCustomStream(title, url) { newEp ->
                                            navController.navigate(FunverseRoute.Player(newEp.id))
                                        }
                                    }
                                )
                            }

                            composable<FunverseRoute.Offline> {
                                OfflineScreen(
                                    episodes = episodes,
                                    downloads = downloads,
                                    storageInfo = storageInfo,
                                    langCode = preferences.languageCode,
                                    isOnline = isOnline,
                                    onRefreshStorage = viewModel::refreshStorageInfo,
                                    onPlayEpisode = ::openEpisode,
                                    onStartDownload = viewModel::startDownload,
                                    onDeleteDownload = viewModel::deleteDownload
                                )
                            }

                            composable<FunverseRoute.Favorites> {
                                FavoritesScreen(
                                    episodes = episodes,
                                    favorites = favorites,
                                    watchHistoryList = watchHistoryList,
                                    watchHistoryMap = watchHistoryMap,
                                    downloads = downloads,
                                    langCode = preferences.languageCode,
                                    onEpisodeClick = ::openEpisode,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onClearHistory = viewModel::clearWatchHistory
                                )
                            }

                            composable<FunverseRoute.Settings> {
                                SettingsScreen(
                                    preferences = preferences,
                                    episodes = episodes,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onToggleAutoPlayNext = viewModel::setAutoPlayNext,
                                    onSelectDefaultSubtitle = viewModel::setDefaultSubtitleLang,
                                    onToggleKidsSafeMode = viewModel::setKidsSafeMode
                                )
                            }

                            composable<FunverseRoute.Player> { entry ->
                                val route = entry.toRoute<FunverseRoute.Player>()
                                val ep = episodes.firstOrNull { it.id == route.episodeId }
                                if (ep != null) {
                                    VideoPlayerScreen(
                                        episode = ep,
                                        allEpisodes = episodes,
                                        download = downloads[ep.id],
                                        preferences = preferences,
                                        isOnline = isOnline,
                                        isFavorite = favorites.contains(ep.id),
                                        repository = viewModel.repository,
                                        onBack = { navController.popBackStack() },
                                        onSelectEpisode = { nextId ->
                                            navController.navigate(FunverseRoute.Player(nextId)) {
                                                popUpTo(FunverseRoute.Player(ep.id)) { inclusive = true }
                                            }
                                        },
                                        onToggleFavorite = { viewModel.toggleFavorite(ep.id) },
                                        onGoOffline = {
                                            navController.popBackStack()
                                            navigateTab(FunverseRoute.Offline)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Branded animated Splash Intro Overlay
            AnimatedVisibility(
                visible = showSplashIntro,
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    ElectricPurple.copy(alpha = 0.35f),
                                    SapphireBlue.copy(alpha = 0.15f),
                                    CosmicVoid
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.app_icon_funverse),
                            contentDescription = stringResource(R.string.app_name),
                            modifier = Modifier
                                .size(112.dp)
                                .clip(RoundedCornerShape(28.dp))
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.app_tagline),
                            style = MaterialTheme.typography.titleMedium,
                            color = RadiantGold
                        )
                    }
                }
            }
        }

        pendingEpisode?.let { ep ->
            PendingAssetDialog(
                episode = ep,
                langCode = preferences.languageCode,
                onDismiss = { pendingEpisode = null }
            )
        }
    }
}
