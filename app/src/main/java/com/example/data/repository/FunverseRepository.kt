package com.example.data.repository

import android.content.Context
import android.os.StatFs
import com.example.R
import com.example.data.catalog.FunverseCatalog
import com.example.data.local.CustomStreamEntity
import com.example.data.local.DownloadEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.FunverseDatabase
import com.example.data.local.WatchHistoryEntity
import com.example.model.Episode
import com.example.model.LocalizedText
import com.example.model.MediaAvailability
import com.example.model.StoryCategory
import com.example.model.StreamProtocol
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

data class StorageInfo(
    val availableBytes: Long,
    val funverseUsedBytes: Long
)

class FunverseRepository(
    private val context: Context,
    private val database: FunverseDatabase = FunverseDatabase.getInstance(context)
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val activeDownloads = ConcurrentHashMap<String, Job>()

    private val offlineDir: File by lazy {
        File(context.filesDir, "offline_videos").apply { mkdirs() }
    }

    val favoritesFlow: Flow<Set<String>> = database.favoriteDao()
        .observeAll()
        .map { list -> list.map { it.episodeId }.toSet() }

    val watchHistoryFlow: Flow<List<WatchHistoryEntity>> = database.watchHistoryDao().observeAll()

    val downloadsFlow: Flow<Map<String, DownloadEntity>> = database.downloadDao()
        .observeAll()
        .map { list -> list.associateBy { it.episodeId } }

    val customStreamsFlow: Flow<List<Episode>> = database.customStreamDao()
        .observeAll()
        .map { entities -> entities.map { it.toEpisode() } }

    val allEpisodesFlow: Flow<List<Episode>> = combine(
        customStreamsFlow,
        downloadsFlow
    ) { customEpisodes, _ ->
        customEpisodes + FunverseCatalog.episodes
    }

    suspend fun toggleFavorite(episodeId: String) {
        val dao = database.favoriteDao()
        if (dao.isFavorite(episodeId)) {
            dao.deleteByEpisodeId(episodeId)
        } else {
            dao.insert(FavoriteEntity(episodeId = episodeId))
        }
    }

    suspend fun getWatchHistory(episodeId: String): WatchHistoryEntity? =
        database.watchHistoryDao().getByEpisodeId(episodeId)

    suspend fun saveWatchProgress(episodeId: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        val completed = positionMs >= (durationMs * 0.92).toLong()
        database.watchHistoryDao().upsert(
            WatchHistoryEntity(
                episodeId = episodeId,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs,
                lastWatchedAt = System.currentTimeMillis(),
                completed = completed
            )
        )
    }

    suspend fun clearWatchHistory() {
        database.watchHistoryDao().clearAll()
    }

    suspend fun addCustomStream(title: String, url: String): Episode {
        val trimmed = url.trim()
        val protocol = detectProtocol(trimmed)
        val cleanTitle = title.ifBlank {
            "Custom ${protocol.name} Stream"
        }
        val id = "custom_${System.currentTimeMillis()}"
        val entity = CustomStreamEntity(
            id = id,
            title = cleanTitle,
            url = trimmed,
            protocol = protocol.name
        )
        database.customStreamDao().upsert(entity)
        return entity.toEpisode()
    }

    suspend fun deleteCustomStream(id: String) {
        database.customStreamDao().deleteById(id)
    }

    fun startDownload(episode: Episode) {
        val url = episode.streamUrl ?: return
        if (!episode.isDownloadable) return
        if (activeDownloads[episode.id]?.isActive == true) return

        val job = scope.launch {
            val dao = database.downloadDao()
            val targetFile = File(offlineDir, "${episode.id}.mp4")
            try {
                dao.upsert(
                    DownloadEntity(
                        episodeId = episode.id,
                        localFilePath = targetFile.absolutePath,
                        fileSizeBytes = 0L,
                        progressPercent = 0,
                        status = "DOWNLOADING"
                    )
                )

                val request = Request.Builder().url(url).build()
                httpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code}")
                    }
                    val body = response.body ?: throw IllegalStateException("Empty response body")
                    val totalBytes = body.contentLength()
                    var downloadedBytes = 0L
                    var lastReportedPct = -1

                    body.byteStream().use { input ->
                        FileOutputStream(targetFile).use { output ->
                            val buffer = ByteArray(16 * 1024)
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                output.write(buffer, 0, read)
                                downloadedBytes += read
                                val pct = if (totalBytes > 0) {
                                    ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 99)
                                } else {
                                    50
                                }
                                if (pct != lastReportedPct && (pct % 5 == 0 || pct == 99)) {
                                    lastReportedPct = pct
                                    dao.upsert(
                                        DownloadEntity(
                                            episodeId = episode.id,
                                            localFilePath = targetFile.absolutePath,
                                            fileSizeBytes = downloadedBytes,
                                            progressPercent = pct,
                                            status = "DOWNLOADING"
                                        )
                                    )
                                }
                            }
                        }
                    }

                    dao.upsert(
                        DownloadEntity(
                            episodeId = episode.id,
                            localFilePath = targetFile.absolutePath,
                            fileSizeBytes = targetFile.length(),
                            progressPercent = 100,
                            status = "COMPLETED"
                        )
                    )
                }
            } catch (_: Exception) {
                targetFile.delete()
                dao.upsert(
                    DownloadEntity(
                        episodeId = episode.id,
                        localFilePath = "",
                        fileSizeBytes = 0L,
                        progressPercent = 0,
                        status = "FAILED"
                    )
                )
            } finally {
                activeDownloads.remove(episode.id)
            }
        }
        activeDownloads[episode.id] = job
    }

    suspend fun deleteDownload(episodeId: String) {
        activeDownloads.remove(episodeId)?.cancel()
        withContext(Dispatchers.IO) {
            val existing = database.downloadDao().getByEpisodeId(episodeId)
            existing?.localFilePath?.takeIf { it.isNotBlank() }?.let { path ->
                File(path).delete()
            }
            database.downloadDao().deleteByEpisodeId(episodeId)
        }
    }

    fun getStorageInfo(): StorageInfo {
        val statFs = StatFs(context.filesDir.absolutePath)
        val available = statFs.availableBytes
        val used = offlineDir.listFiles()?.sumOf { it.length() } ?: 0L
        return StorageInfo(
            availableBytes = available,
            funverseUsedBytes = used
        )
    }

    suspend fun findEpisodeById(id: String): Episode? {
        FunverseCatalog.findById(id)?.let { return it }
        return null
    }

    private fun CustomStreamEntity.toEpisode(): Episode {
        val proto = runCatching { StreamProtocol.valueOf(protocol) }.getOrDefault(StreamProtocol.HTTP_MP4)
        return Episode(
            id = id,
            seriesId = "custom_streams",
            episodeNumber = 1,
            seriesTitle = LocalizedText(
                en = "Custom Network Stream",
                hi = "कस्टम नेटवर्क स्ट्रीम",
                ar = "بث شبكة مخصص"
            ),
            title = LocalizedText(en = title, hi = title, ar = title),
            description = LocalizedText(
                en = "User-added ${proto.name} stream: $url",
                hi = "उपयोगकर्ता द्वारा जोड़ा गया ${proto.name} स्ट्रीम: $url",
                ar = "بث ${proto.name} مضاف من المستخدم: $url"
            ),
            category = StoryCategory.ADVENTURE,
            ageRating = "All Ages",
            durationSeconds = 0,
            thumbnailRes = R.drawable.img_story_luma_starlight,
            availability = MediaAvailability.ONLINE_STREAM,
            protocol = proto,
            streamUrl = url,
            isOriginalFunverse = false
        )
    }

    companion object {
        fun detectProtocol(url: String): StreamProtocol {
            val lower = url.lowercase()
            return when {
                lower.contains(".m3u8") -> StreamProtocol.HLS
                lower.contains(".mpd") -> StreamProtocol.DASH
                else -> StreamProtocol.HTTP_MP4
            }
        }
    }
}
