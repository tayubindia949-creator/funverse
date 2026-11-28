package com.example.data.catalog

import com.example.R
import com.example.model.Episode
import com.example.model.LocalizedText
import com.example.model.MediaAvailability
import com.example.model.StoryCategory
import com.example.model.StreamProtocol
import com.example.model.SubtitleSpec

object FunverseCatalog {

    val episodes: List<Episode> = listOf(
        // 1. BUNDLED ORIGINAL 1: Luma & The Starlight Seeds (Ep 1)
        Episode(
            id = "ep_luma_1",
            seriesId = "series_luma",
            episodeNumber = 1,
            seriesTitle = LocalizedText(
                en = "Luma & The Starlight Seeds",
                hi = "लूमा और तारा-बीज",
                ar = "لوما وبذور النجوم"
            ),
            title = LocalizedText(
                en = "Ep 1: Awakening the Sky Islands",
                hi = "एपिसोड 1: आकाश द्वीपों का जागरण",
                ar = "الحلقة 1: يقظة جزر السماء"
            ),
            description = LocalizedText(
                en = "Luma the luminous fox-sprite discovers a glowing star-seed drifting over the cosmic sky islands and awakens its musical light.",
                hi = "चमकती लोमड़ी-परी लूमा को आकाश द्वीपों के ऊपर तैरता हुआ एक तारा-बीज मिलता है जिसकी मधुर रोशनी पूरे ब्रह्मांड को जगाती है।",
                ar = "تكتشف لوما، الثعلب المضيء الصغير، بذرة نجمية متوهجة تطفو فوق جزر السماء الكونية وتوقظ نورها الموسيقي."
            ),
            category = StoryCategory.FANTASY,
            secondaryCategory = StoryCategory.FAMILY,
            ageRating = "All Ages",
            durationSeconds = 15,
            thumbnailRes = R.drawable.img_story_luma_starlight,
            availability = MediaAvailability.BUNDLED_OFFLINE,
            protocol = StreamProtocol.BUNDLED_MP4,
            bundledVideoRes = R.raw.ep_luma_starlight,
            subtitles = listOf(
                SubtitleSpec("en", "English", R.raw.sub_luma_en),
                SubtitleSpec("hi", "हिन्दी (Hindi)", R.raw.sub_luma_hi),
                SubtitleSpec("ar", "العربية (Arabic)", R.raw.sub_luma_ar)
            ),
            isFeatured = true,
            isPopular = true,
            isNew = true,
            isOriginalFunverse = true,
            nextEpisodeId = "ep_pip_1"
        ),

        // 2. BUNDLED ORIGINAL 2: Pip's Clockwork Cove (Ep 1)
        Episode(
            id = "ep_pip_1",
            seriesId = "series_pip",
            episodeNumber = 1,
            seriesTitle = LocalizedText(
                en = "Pip's Clockwork Cove",
                hi = "पिप की क्लॉकवर्क खाड़ी",
                ar = "خليج بيب الميكانيكي"
            ),
            title = LocalizedText(
                en = "Ep 1: The Star-Compass Signal",
                hi = "एपिसोड 1: सितारा-कम्पास का संकेत",
                ar = "الحلقة 1: إشارة بوصلة النجوم"
            ),
            description = LocalizedText(
                en = "Young river-otter inventor Pip calibrates a golden star-compass atop a floating clockwork lighthouse to unlock a secret sky-bridge.",
                hi = "नन्हा आविष्कारक ऊदबिलाव पिप तैरते क्लॉकवर्क प्रकाशस्तंभ पर अपने सुनहरे सितारा-कम्पास से गुप्त आकाश-पुल का रास्ता खोजता है।",
                ar = "يقوم المخترع الصغير بيب بضبط بوصلة النجوم الذهبية فوق منارة التروس الطائرة لفتح جسر سماوي سري."
            ),
            category = StoryCategory.ADVENTURE,
            secondaryCategory = StoryCategory.MYSTERY,
            ageRating = "All Ages",
            durationSeconds = 15,
            thumbnailRes = R.drawable.img_story_pip_clockwork,
            availability = MediaAvailability.BUNDLED_OFFLINE,
            protocol = StreamProtocol.BUNDLED_MP4,
            bundledVideoRes = R.raw.ep_pip_clockwork,
            subtitles = listOf(
                SubtitleSpec("en", "English", R.raw.sub_pip_en),
                SubtitleSpec("hi", "हिन्दी (Hindi)", R.raw.sub_pip_hi),
                SubtitleSpec("ar", "العربية (Arabic)", R.raw.sub_pip_ar)
            ),
            isFeatured = true,
            isPopular = true,
            isNew = true,
            isOriginalFunverse = true,
            nextEpisodeId = "ep_boba_1"
        ),

        // 3. BUNDLED ORIGINAL 3: Boba Bear's Cloud Bakery (Ep 1)
        Episode(
            id = "ep_boba_1",
            seriesId = "series_boba",
            episodeNumber = 1,
            seriesTitle = LocalizedText(
                en = "Boba Bear's Cloud Bakery",
                hi = "बोबा भालू की क्लाउड बेकरी",
                ar = "مخبز الدب بوبا السحابي"
            ),
            title = LocalizedText(
                en = "Ep 1: Moonbeam Croissant Rush",
                hi = "एपिसोड 1: मूनबीम क्रोइसैन की दौड़",
                ar = "الحلقة 1: سباق كرواسان ضوء القمر"
            ),
            description = LocalizedText(
                en = "Chef Boba Bear whips up glowing crescent pastries in a floating airship bakery while mischievous sugar-stars float across the deck.",
                hi = "शेफ बोबा भालू अपने तैरते हवाई-जहाज बेकरी में चमकते हुए सुनहरे क्रोइसैन पकाता है और आसमान के दोस्तों के साथ खुशियाँ बांटता है।",
                ar = "يخبز الشيف الدب بوبا فطائر الهلال المتوهجة داخل منطاد المخبز الطائر وسط نجوم السكر المتلألئة."
            ),
            category = StoryCategory.COMEDY,
            secondaryCategory = StoryCategory.FAMILY,
            ageRating = "All Ages",
            durationSeconds = 15,
            thumbnailRes = R.drawable.img_story_boba_clouds,
            availability = MediaAvailability.BUNDLED_OFFLINE,
            protocol = StreamProtocol.BUNDLED_MP4,
            bundledVideoRes = R.raw.ep_boba_bakery,
            subtitles = listOf(
                SubtitleSpec("en", "English", R.raw.sub_boba_en),
                SubtitleSpec("hi", "हिन्दी (Hindi)", R.raw.sub_boba_hi),
                SubtitleSpec("ar", "العربية (Arabic)", R.raw.sub_boba_ar)
            ),
            isFeatured = true,
            isPopular = true,
            isNew = false,
            isOriginalFunverse = true,
            nextEpisodeId = "ep_kiko_1"
        ),

        // 4. BUNDLED ORIGINAL 4: Kiko & The Coral Choir (Ep 1)
        Episode(
            id = "ep_kiko_1",
            seriesId = "series_kiko",
            episodeNumber = 1,
            seriesTitle = LocalizedText(
                en = "Kiko & The Coral Choir",
                hi = "किको और मूंगा गायक-दल",
                ar = "كيكو وجوقة المرجان"
            ),
            title = LocalizedText(
                en = "Ep 1: Mystery of Melody Trench",
                hi = "एपिसोड 1: मेलोडी ट्रेंच का रहस्य",
                ar = "الحلقة 1: لغز خندق الألحان"
            ),
            description = LocalizedText(
                en = "Curious sea-turtle explorer Kiko pilots a bubble-glass submarine to decode how musical coral arches sing in underwater canyons.",
                hi = "जिज्ञासु समुद्री कछुआ किको अपनी बुलबुला पनडुब्बी में गहराई तक जाकर चमकते मूंगा मेहराबों के संगीतमय विज्ञान को समझता है।",
                ar = "يغوص المستكشف السلحفاة كيكو بغواصته الزجاجية ليكتشف كيف تعزف أقواس المرجان المضيئة ألحان المحيط."
            ),
            category = StoryCategory.EDUCATIONAL,
            secondaryCategory = StoryCategory.MYSTERY,
            ageRating = "All Ages",
            durationSeconds = 15,
            thumbnailRes = R.drawable.img_story_kiko_ocean,
            availability = MediaAvailability.BUNDLED_OFFLINE,
            protocol = StreamProtocol.BUNDLED_MP4,
            bundledVideoRes = R.raw.ep_kiko_coral,
            subtitles = listOf(
                SubtitleSpec("en", "English", R.raw.sub_kiko_en),
                SubtitleSpec("hi", "हिन्दी (Hindi)", R.raw.sub_kiko_hi),
                SubtitleSpec("ar", "العربية (Arabic)", R.raw.sub_kiko_ar)
            ),
            isFeatured = true,
            isPopular = false,
            isNew = true,
            isOriginalFunverse = true,
            nextEpisodeId = "ep_luma_1"
        ),

        // 5–8: HONEST PLACEHOLDERS FOR UPCOMING EPISODES (MEDIA NOT YET PRODUCED/BUNDLED)
        Episode(
            id = "ep_luma_2",
            seriesId = "series_luma",
            episodeNumber = 2,
            seriesTitle = LocalizedText(
                en = "Luma & The Starlight Seeds",
                hi = "लूमा और तारा-बीज",
                ar = "لوما وبذور النجوم"
            ),
            title = LocalizedText(
                en = "Ep 2: The Whispering Comet (Coming Soon)",
                hi = "एपिसोड 2: फुसफुसाता धूमकेतु (जल्द आ रहा है)",
                ar = "الحلقة 2: المذنب الهامس (قريباً)"
            ),
            description = LocalizedText(
                en = "Upcoming episode: Luma follows a trail of singing comet dust across the Aurora Ridge. Video and voice track pending production.",
                hi = "आगामी एपिसोड: लूमा ऑरोरा रिज के पार गाते हुए धूमकेतु की धूल का पीछा करती है। वीडियो और ऑडियो निर्माण लंबित है।",
                ar = "حلقة قادمة: تتبع لوما أثر غبار المذنب المغني عبر سلسلة الشفق. ملف الفيديو والصوت قيد الإنتاج."
            ),
            category = StoryCategory.FANTASY,
            secondaryCategory = StoryCategory.ADVENTURE,
            ageRating = "All Ages",
            durationSeconds = 0,
            thumbnailRes = R.drawable.img_story_luma_starlight,
            availability = MediaAvailability.MEDIA_PENDING,
            protocol = StreamProtocol.NONE,
            expectedAssetName = "res/raw/ep_luma_comet.mp4 + voice/music tracks",
            isNew = true,
            isOriginalFunverse = true
        ),
        Episode(
            id = "ep_pip_2",
            seriesId = "series_pip",
            episodeNumber = 2,
            seriesTitle = LocalizedText(
                en = "Pip's Clockwork Cove",
                hi = "पिप की क्लॉकवर्क खाड़ी",
                ar = "خليج بيب الميكانيكي"
            ),
            title = LocalizedText(
                en = "Ep 2: Secret of the Brass Tide (Coming Soon)",
                hi = "एपिसोड 2: पीतल की लहर का रहस्य (जल्द आ रहा है)",
                ar = "الحلقة 2: سر المد النحاسي (قريباً)"
            ),
            description = LocalizedText(
                en = "Upcoming episode: Pip repairs the sunken tide-clock beneath the cove. Production video asset has not yet been bundled.",
                hi = "आगामी एपिसोड: पिप खाड़ी के नीचे डूबी ज्वार-घड़ी की मरम्मत करता है। वीडियो एसेट अभी बंडल नहीं किया गया है।",
                ar = "حلقة قادمة: يصلح بيب ساعة المد الغارقة تحت الخليج. لم يتم إرفاق ملف الفيديو بعد."
            ),
            category = StoryCategory.MYSTERY,
            secondaryCategory = StoryCategory.ADVENTURE,
            ageRating = "All Ages",
            durationSeconds = 0,
            thumbnailRes = R.drawable.img_story_pip_clockwork,
            availability = MediaAvailability.MEDIA_PENDING,
            protocol = StreamProtocol.NONE,
            expectedAssetName = "res/raw/ep_pip_brass_tide.mp4 + voice/music tracks",
            isOriginalFunverse = true
        ),
        Episode(
            id = "ep_boba_2",
            seriesId = "series_boba",
            episodeNumber = 2,
            seriesTitle = LocalizedText(
                en = "Boba Bear's Cloud Bakery",
                hi = "बोबा भालू की क्लाउड बेकरी",
                ar = "مخبز الدب بوبا السحابي"
            ),
            title = LocalizedText(
                en = "Ep 2: The Great Marshmallow Storm (Coming Soon)",
                hi = "एपिसोड 2: मार्शमैलो का महा-तूफ़ान (जल्द आ रहा है)",
                ar = "الحلقة 2: عاصفة المارشميلو الكبرى (قريباً)"
            ),
            description = LocalizedText(
                en = "Upcoming episode: Boba Bear's cloud-whisk goes into turbo spin! Video and audio asset awaiting studio render.",
                hi = "आगामी एपिसोड: बोबा भालू का बादल-फेंटने वाला यंत्र टर्बो गति में आ जाता है! वीडियो और ऑडियो निर्माण लंबित है।",
                ar = "حلقة قادمة: تدخل خفاقة السحاب في سرعة فائقة! ملفات الفيديو والصوت بانتظار الإنتاج."
            ),
            category = StoryCategory.COMEDY,
            secondaryCategory = StoryCategory.FAMILY,
            ageRating = "All Ages",
            durationSeconds = 0,
            thumbnailRes = R.drawable.img_story_boba_clouds,
            availability = MediaAvailability.MEDIA_PENDING,
            protocol = StreamProtocol.NONE,
            expectedAssetName = "res/raw/ep_boba_storm.mp4 + voice/music tracks",
            isOriginalFunverse = true
        ),
        Episode(
            id = "ep_kiko_2",
            seriesId = "series_kiko",
            episodeNumber = 2,
            seriesTitle = LocalizedText(
                en = "Kiko & The Coral Choir",
                hi = "किको और मूंगा गायक-दल",
                ar = "كيكو وجوقة المرجان"
            ),
            title = LocalizedText(
                en = "Ep 2: Echoing Shells Lab (Coming Soon)",
                hi = "एपिसोड 2: गूंजती सीपियों की प्रयोगशाला (जल्द आ रहा है)",
                ar = "الحلقة 2: مختبر الأصداف الصدّاحة (قريباً)"
            ),
            description = LocalizedText(
                en = "Upcoming episode: Kiko explores sound waves and echolocation with friendly dolphins. Video asset pending creation.",
                hi = "आगामी एपिसोड: किको डॉल्फ़िन दोस्तों के साथ ध्वनि तरंगों और इकोलोकेशन की खोज करता है। वीडियो एसेट लंबित है।",
                ar = "حلقة قادمة: يستكشف كيكو الموجات الصوتية وتحديد الموقع بالصدى مع الدلافين. ملف الفيديو قيد الانتظار."
            ),
            category = StoryCategory.EDUCATIONAL,
            secondaryCategory = StoryCategory.FAMILY,
            ageRating = "All Ages",
            durationSeconds = 0,
            thumbnailRes = R.drawable.img_story_kiko_ocean,
            availability = MediaAvailability.MEDIA_PENDING,
            protocol = StreamProtocol.NONE,
            expectedAssetName = "res/raw/ep_kiko_echoes.mp4 + voice/music tracks",
            isOriginalFunverse = true
        ),

        // 9–11: ONLINE STREAMING PROTOCOL SHOWCASES (Hosted MP4, HLS .m3u8, DASH .mpd)
        Episode(
            id = "stream_mp4_demo",
            seriesId = "protocol_demos",
            episodeNumber = 1,
            seriesTitle = LocalizedText(
                en = "Online Streaming Protocol",
                hi = "ऑनलाइन स्ट्रीमिंग प्रोटोकॉल",
                ar = "بروتوكول البث عبر الإنترنت"
            ),
            title = LocalizedText(
                en = "Hosted MP4 Stream (Online / Downloadable)",
                hi = "होस्टेड MP4 स्ट्रीम (ऑनलाइन / डाउनलोड योग्य)",
                ar = "بث MP4 مستضاف (عبر الإنترنت / قابل للتنزيل)"
            ),
            description = LocalizedText(
                en = "Open-source Media3 test MP4 stream demonstrating progressive HTTP video + audio playback and offline file download caching.",
                hi = "Media3 द्वारा होस्टेड MP4 वीडियो और ऑडियो स्ट्रीमिंग तथा ऑफ़लाइन डाउनलोड कैशिंग का प्रदर्शन।",
                ar = "بث MP4 مفتوح المصدر لاختبار تشغيل الفيديو والصوت المتزامن والتنزيل للمشاهدة دون إنترنت."
            ),
            category = StoryCategory.ADVENTURE,
            ageRating = "All Ages",
            durationSeconds = 60,
            thumbnailRes = R.drawable.img_story_pip_clockwork,
            availability = MediaAvailability.ONLINE_STREAM,
            protocol = StreamProtocol.HTTP_MP4,
            streamUrl = "https://storage.googleapis.com/exoplayer-test-media-0/BigBuckBunny_320x180.mp4",
            isPopular = false,
            isNew = false,
            isOriginalFunverse = false,
            nextEpisodeId = "stream_hls_demo"
        ),
        Episode(
            id = "stream_hls_demo",
            seriesId = "protocol_demos",
            episodeNumber = 2,
            seriesTitle = LocalizedText(
                en = "Online Streaming Protocol",
                hi = "ऑनलाइन स्ट्रीमिंग प्रोटोकॉल",
                ar = "بروتوكول البث عبر الإنترنت"
            ),
            title = LocalizedText(
                en = "Adaptive HLS Stream (.m3u8)",
                hi = "अनुकूली HLS स्ट्रीम (.m3u8)",
                ar = "بث HLS التكيفي (.m3u8)"
            ),
            description = LocalizedText(
                en = "Adaptive HTTP Live Streaming (.m3u8) test feed with synchronized audio and multi-bitrate switching via Media3 HlsMediaSource.",
                hi = "Media3 HlsMediaSource के माध्यम से सिंक्रोनाइज़्ड ऑडियो और मल्टी-बिटरेट स्विचिंग के साथ अनुकूली HLS (.m3u8) स्ट्रीम।",
                ar = "بث HLS تكيفي (.m3u8) مع صوت متزامن وتبديل تلقائي للجودة عبر Media3."
            ),
            category = StoryCategory.EDUCATIONAL,
            ageRating = "All Ages",
            durationSeconds = 180,
            thumbnailRes = R.drawable.img_story_luma_starlight,
            availability = MediaAvailability.ONLINE_STREAM,
            protocol = StreamProtocol.HLS,
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8",
            isPopular = false,
            isNew = false,
            isOriginalFunverse = false,
            nextEpisodeId = "stream_dash_demo"
        ),
        Episode(
            id = "stream_dash_demo",
            seriesId = "protocol_demos",
            episodeNumber = 3,
            seriesTitle = LocalizedText(
                en = "Online Streaming Protocol",
                hi = "ऑनलाइन स्ट्रीमिंग प्रोटोकॉल",
                ar = "بروتوكول البث عبر الإنترنت"
            ),
            title = LocalizedText(
                en = "Adaptive DASH Stream (.mpd)",
                hi = "अनुकूली DASH स्ट्रीम (.mpd)",
                ar = "بث DASH التكيفي (.mpd)"
            ),
            description = LocalizedText(
                en = "MPEG-DASH (.mpd) adaptive test stream powered by Media3 DashMediaSource with synchronized video and audio tracks.",
                hi = "Media3 DashMediaSource द्वारा संचालित सिंक्रोनाइज़्ड वीडियो और ऑडियो ट्रैक के साथ MPEG-DASH (.mpd) स्ट्रीम।",
                ar = "بث MPEG-DASH (.mpd) تكيفي مدعوم بمحرك Media3 مع مسارات فيديو وصوت متزامنة."
            ),
            category = StoryCategory.MYSTERY,
            ageRating = "All Ages",
            durationSeconds = 60,
            thumbnailRes = R.drawable.img_story_kiko_ocean,
            availability = MediaAvailability.ONLINE_STREAM,
            protocol = StreamProtocol.DASH,
            streamUrl = "https://storage.googleapis.com/wvmedia/clear/h264/tears/tears.mpd",
            isPopular = false,
            isNew = false,
            isOriginalFunverse = false,
            nextEpisodeId = "ep_luma_1"
        )
    )

    fun findById(id: String): Episode? = episodes.firstOrNull { it.id == id }
}
