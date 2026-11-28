package com.example.model

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

enum class AppLanguage(val code: String, val nativeLabel: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी"),
    ARABIC("ar", "العربية");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class StoryCategory(val id: String) {
    ALL("all"),
    ADVENTURE("adventure"),
    COMEDY("comedy"),
    FANTASY("fantasy"),
    MYSTERY("mystery"),
    FAMILY("family"),
    EDUCATIONAL("educational")
}

enum class MediaAvailability {
    BUNDLED_OFFLINE,
    ONLINE_STREAM,
    MEDIA_PENDING
}

enum class StreamProtocol {
    BUNDLED_MP4,
    HTTP_MP4,
    HLS,
    DASH,
    NONE
}

data class LocalizedText(
    val en: String,
    val hi: String,
    val ar: String
) {
    fun resolve(langCode: String): String = when (langCode) {
        "hi" -> hi
        "ar" -> ar
        else -> en
    }
}

data class SubtitleSpec(
    val languageCode: String,
    val label: String,
    @RawRes val rawResId: Int
)

data class Episode(
    val id: String,
    val seriesId: String,
    val episodeNumber: Int,
    val title: LocalizedText,
    val seriesTitle: LocalizedText,
    val description: LocalizedText,
    val category: StoryCategory,
    val secondaryCategory: StoryCategory? = null,
    val ageRating: String,
    val durationSeconds: Int,
    @DrawableRes val thumbnailRes: Int,
    val availability: MediaAvailability,
    val protocol: StreamProtocol,
    @RawRes val bundledVideoRes: Int? = null,
    val streamUrl: String? = null,
    val subtitles: List<SubtitleSpec> = emptyList(),
    val expectedAssetName: String? = null,
    val isFeatured: Boolean = false,
    val isPopular: Boolean = false,
    val isNew: Boolean = false,
    val isOriginalFunverse: Boolean = true,
    val nextEpisodeId: String? = null
) {
    val isPlayable: Boolean
        get() = availability != MediaAvailability.MEDIA_PENDING &&
            (bundledVideoRes != null || !streamUrl.isNullOrBlank())

    val isDownloadable: Boolean
        get() = availability == MediaAvailability.ONLINE_STREAM &&
            protocol == StreamProtocol.HTTP_MP4 &&
            !streamUrl.isNullOrBlank()
}
