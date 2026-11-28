package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.DownloadEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WatchHistoryEntity
import com.example.data.network.NetworkMonitor
import com.example.data.repository.FunverseRepository
import com.example.data.repository.StorageInfo
import com.example.model.Episode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FunverseViewModel(application: Application) : AndroidViewModel(application) {

    val repository = FunverseRepository(application)
    private val preferencesRepository = UserPreferencesRepository(application)
    private val networkMonitor = NetworkMonitor(application)

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val episodes: StateFlow<List<Episode>> = repository.allEpisodesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<Set<String>> = repository.favoritesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val watchHistoryList: StateFlow<List<WatchHistoryEntity>> = repository.watchHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val watchHistoryMap: StateFlow<Map<String, WatchHistoryEntity>> = watchHistoryList
        .map { list -> list.associateBy { it.episodeId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val downloads: StateFlow<Map<String, DownloadEntity>> = repository.downloadsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), networkMonitor.isCurrentlyOnline())

    private val _storageInfo = MutableStateFlow(repository.getStorageInfo())
    val storageInfo: StateFlow<StorageInfo> = _storageInfo.asStateFlow()

    fun refreshStorageInfo() {
        _storageInfo.value = repository.getStorageInfo()
    }

    fun toggleFavorite(episodeId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(episodeId)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferencesRepository.setLanguageCode(code)
        }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setAutoPlayNext(enabled)
        }
    }

    fun setDefaultSubtitleLang(lang: String) {
        viewModelScope.launch {
            preferencesRepository.setDefaultSubtitleLang(lang)
        }
    }

    fun setKidsSafeMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setKidsSafeMode(enabled)
        }
    }

    fun startDownload(episode: Episode) {
        repository.startDownload(episode)
        refreshStorageInfo()
    }

    fun deleteDownload(episodeId: String) {
        viewModelScope.launch {
            repository.deleteDownload(episodeId)
            refreshStorageInfo()
        }
    }

    fun clearWatchHistory() {
        viewModelScope.launch {
            repository.clearWatchHistory()
        }
    }

    fun saveWatchProgress(episodeId: String, positionMs: Long, durationMs: Long) {
        viewModelScope.launch {
            repository.saveWatchProgress(episodeId, positionMs, durationMs)
        }
    }

    fun addCustomStream(title: String, url: String, onReady: (Episode) -> Unit) {
        viewModelScope.launch {
            val ep = repository.addCustomStream(title, url)
            onReady(ep)
        }
    }

    fun deleteCustomStream(id: String) {
        viewModelScope.launch {
            repository.deleteCustomStream(id)
        }
    }
}
