package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "funverse_prefs")

data class UserPreferences(
    val languageCode: String = "en",
    val autoPlayNext: Boolean = true,
    val defaultSubtitleLang: String = "en",
    val kidsSafeMode: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val DEFAULT_SUBTITLE_LANG = stringPreferencesKey("default_subtitle_lang")
        val KIDS_SAFE_MODE = booleanPreferencesKey("kids_safe_mode")
    }

    val userPreferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "en",
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            defaultSubtitleLang = prefs[Keys.DEFAULT_SUBTITLE_LANG] ?: "en",
            kidsSafeMode = prefs[Keys.KIDS_SAFE_MODE] ?: true
        )
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    }

    suspend fun setDefaultSubtitleLang(lang: String) {
        context.dataStore.edit { it[Keys.DEFAULT_SUBTITLE_LANG] = lang }
    }

    suspend fun setKidsSafeMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KIDS_SAFE_MODE] = enabled }
    }
}
