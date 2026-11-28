package com.example

import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.FunverseCatalog
import com.example.data.local.FunverseDatabase
import com.example.data.repository.FunverseRepository
import com.example.model.MediaAvailability
import com.example.model.StreamProtocol
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: FunverseDatabase
    private lateinit var repository: FunverseRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, FunverseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = FunverseRepository(context, db)
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `app name and multilingual strings resolve for English Hindi and Arabic`() {
        assertEquals("FUNVERSE", context.getString(R.string.app_name))

        val hiConfig = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("hi"))
        }
        val hiContext = context.createConfigurationContext(hiConfig)
        assertEquals("सभी के लिए मनोरंजन", hiContext.getString(R.string.app_tagline))

        val arConfig = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag("ar"))
        }
        val arContext = context.createConfigurationContext(arConfig)
        assertEquals("ترفيه للجميع", arContext.getString(R.string.app_tagline))
    }

    @Test
    fun `catalog contains real bundled episodes with raw MP4 and VTT assets and honest pending placeholders`() {
        val bundled = FunverseCatalog.episodes.filter {
            it.availability == MediaAvailability.BUNDLED_OFFLINE
        }
        assertEquals(4, bundled.size)
        bundled.forEach { ep ->
            assertTrue(ep.isPlayable)
            assertNotNull(ep.bundledVideoRes)
            // Verify raw resource actually opens and has non-zero bytes
            context.resources.openRawResource(ep.bundledVideoRes!!).use { stream ->
                assertTrue("Expected non-empty MP4 for ${ep.id}", stream.available() > 100_000)
            }
            assertEquals(3, ep.subtitles.size)
            ep.subtitles.forEach { sub ->
                context.resources.openRawResource(sub.rawResId).use { vtt ->
                    val text = vtt.bufferedReader().readText()
                    assertTrue(text.startsWith("WEBVTT"))
                }
            }
        }

        val pending = FunverseCatalog.episodes.filter {
            it.availability == MediaAvailability.MEDIA_PENDING
        }
        assertEquals(4, pending.size)
        pending.forEach { ep ->
            assertFalse(ep.isPlayable)
            assertNotNull(ep.expectedAssetName)
        }
    }

    @Test
    fun `room favorites watch history and custom stream protocol detection work`() = runTest {
        repository.toggleFavorite("ep_luma_1")
        assertTrue(repository.favoritesFlow.first().contains("ep_luma_1"))
        repository.toggleFavorite("ep_luma_1")
        assertFalse(repository.favoritesFlow.first().contains("ep_luma_1"))

        repository.saveWatchProgress("ep_pip_1", positionMs = 6000L, durationMs = 15000L)
        val saved = repository.getWatchHistory("ep_pip_1")
        assertNotNull(saved)
        assertEquals(6000L, saved!!.positionMs)
        assertFalse(saved.completed)

        assertEquals(StreamProtocol.HLS, FunverseRepository.detectProtocol("https://example.com/live/master.m3u8"))
        assertEquals(StreamProtocol.DASH, FunverseRepository.detectProtocol("https://example.com/vod/manifest.mpd"))
        assertEquals(StreamProtocol.HTTP_MP4, FunverseRepository.detectProtocol("https://example.com/video.mp4"))

        val custom = repository.addCustomStream("Sky Stream", "https://example.com/sky.m3u8")
        assertEquals(StreamProtocol.HLS, custom.protocol)
        assertTrue(custom.isPlayable)
    }

    @Test
    fun `media3 exoplayer builds media item for bundled mp4 and webvtt subtitles`() {
        val ep = FunverseCatalog.findById("ep_luma_1")!!
        val player = ExoPlayer.Builder(context).build()
        try {
            val rawUri = Uri.parse("android.resource://${context.packageName}/${ep.bundledVideoRes}")
            val subConfigs = ep.subtitles.map { sub ->
                MediaItem.SubtitleConfiguration.Builder(
                    Uri.parse("android.resource://${context.packageName}/${sub.rawResId}")
                )
                    .setMimeType(MimeTypes.TEXT_VTT)
                    .setLanguage(sub.languageCode)
                    .setLabel(sub.label)
                    .setSelectionFlags(if (sub.languageCode == "en") C.SELECTION_FLAG_DEFAULT else 0)
                    .build()
            }
            val item = MediaItem.Builder()
                .setUri(rawUri)
                .setMimeType(MimeTypes.VIDEO_MP4)
                .setSubtitleConfigurations(subConfigs)
                .build()

            player.setMediaItem(item)
            player.prepare()
            assertEquals(1, player.mediaItemCount)
            assertEquals(3, player.currentMediaItem?.localConfiguration?.subtitleConfigurations?.size)
        } finally {
            player.release()
        }
    }
}
