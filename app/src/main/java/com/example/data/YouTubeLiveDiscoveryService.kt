package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class YouTubeDiscoveryResult(
    val status: StreamAvailabilityStatus,
    val discoveredVideoId: String? = null,
    val authorizedEmbedUrl: String? = null,
    val reachable: Boolean = false,
    val diagnosticMessage: String
)

/**
 * Production Live Darshan discovery and authorized YouTube embed sanitizer.
 *
 * Rules enforced:
 * - Never returns YouTube search-results redirect URLs.
 * - Never fabricates LIVE status when no YouTube Data API v3 key or verified broadcast ID exists.
 * - Builds privacy-enhanced youtube-nocookie.com embeds strictly from verified 11-character video IDs.
 */
object YouTubeLiveDiscoveryService {

    private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val WATCH_PARAM_REGEX = Regex("[?&]v=([A-Za-z0-9_-]{11})")
    private val SHORT_OR_PATH_REGEX = Regex(
        "(?:youtu\\.be/|youtube\\.com/(?:embed|live|shorts)/|youtube-nocookie\\.com/embed/)([A-Za-z0-9_-]{11})"
    )

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(7, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    /**
     * Safely extracts a canonical 11-character YouTube video ID from a URL or bare ID.
     * Returns null for search URLs, non-YouTube URLs, or malformed strings.
     */
    fun extractYouTubeVideoId(urlOrId: String?): String? {
        val raw = urlOrId?.trim().orEmpty()
        if (raw.isEmpty()) return null
        if (raw.contains("results?search_query", ignoreCase = true)) return null
        if (VIDEO_ID_REGEX.matches(raw)) return raw
        WATCH_PARAM_REGEX.find(raw)?.groupValues?.getOrNull(1)?.let { return it }
        SHORT_OR_PATH_REGEX.find(raw)?.groupValues?.getOrNull(1)?.let { return it }
        return null
    }

    /**
     * Builds a privacy-enhanced authorized YouTube embed URL from a validated 11-char video ID.
     */
    fun buildAuthorizedEmbedUrl(videoId: String): String? {
        val clean = extractYouTubeVideoId(videoId) ?: return null
        return "https://www.youtube-nocookie.com/embed/$clean?rel=0&modestbranding=1&playsinline=1"
    }

    /**
     * Verifies a temple channel's live status honestly:
     * 1. If a YouTube Data API v3 key & official channelId are provided, queries YouTube Live Search API.
     * 2. If an admin-curated YouTube videoId is present, verifies via official YouTube oEmbed endpoint.
     * 3. Otherwise verifies HTTP reachability of the official HR&CE / Temple Trust portal without faking LIVE.
     */
    suspend fun discoverChannelStatus(
        channel: LiveDarshanChannel,
        youtubeDataApiKey: String = ""
    ): YouTubeDiscoveryResult = withContext(Dispatchers.IO) {
        val cleanKey = youtubeDataApiKey.trim()
        val cleanChannelId = channel.channelId?.trim().orEmpty()

        // Path 1: Official YouTube Data API v3 live broadcast discovery (when backend/API key configured)
        if (cleanKey.isNotEmpty() && cleanChannelId.startsWith("UC")) {
            val apiResult = runCatching {
                val url = "https://www.googleapis.com/youtube/v3/search" +
                    "?part=snippet&channelId=${URLEncoder.encode(cleanChannelId, "UTF-8")}" +
                    "&eventType=live&type=video&maxResults=1&key=${URLEncoder.encode(cleanKey, "UTF-8")}"
                val req = Request.Builder().url(url).get().build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        return@use YouTubeDiscoveryResult(
                            status = channel.status,
                            reachable = false,
                            diagnosticMessage = "YouTube Live API returned HTTP ${resp.code}; using verified portal status."
                        )
                    }
                    val body = resp.body?.string().orEmpty()
                    val items = JSONObject(body).optJSONArray("items")
                    if (items != null && items.length() > 0) {
                        val first = items.getJSONObject(0)
                        val liveVideoId = first.optJSONObject("id")?.optString("videoId").orEmpty()
                        val embed = buildAuthorizedEmbedUrl(liveVideoId)
                        if (embed != null) {
                            return@use YouTubeDiscoveryResult(
                                status = StreamAvailabilityStatus.LIVE,
                                discoveredVideoId = liveVideoId,
                                authorizedEmbedUrl = embed,
                                reachable = true,
                                diagnosticMessage = "LIVE YouTube broadcast verified via YouTube Data API v3."
                            )
                        }
                    }
                    YouTubeDiscoveryResult(
                        status = StreamAvailabilityStatus.OFFLINE,
                        reachable = true,
                        diagnosticMessage = "Official channel checked: no active live broadcast right now."
                    )
                }
            }.getOrNull()
            if (apiResult != null) return@withContext apiResult
        }

        // Path 2: Admin-verified YouTube Video ID check via public YouTube oEmbed
        val curatedVideoId = extractYouTubeVideoId(channel.videoId)
            ?: extractYouTubeVideoId(channel.embedUrl)
        if (curatedVideoId != null) {
            val embed = buildAuthorizedEmbedUrl(curatedVideoId)
            val oembedOk = runCatching {
                val watchUrl = "https://www.youtube.com/watch?v=$curatedVideoId"
                val oembedUrl = "https://www.youtube.com/oembed?url=${URLEncoder.encode(watchUrl, "UTF-8")}&format=json"
                httpClient.newCall(Request.Builder().url(oembedUrl).get().build()).execute().use { it.isSuccessful }
            }.getOrDefault(false)
            return@withContext YouTubeDiscoveryResult(
                status = if (oembedOk) channel.status else StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                discoveredVideoId = curatedVideoId,
                authorizedEmbedUrl = embed,
                reachable = oembedOk,
                diagnosticMessage = if (oembedOk) {
                    "Verified YouTube embed ready ($curatedVideoId · ${channel.status.badgeText})."
                } else {
                    "Video embed ($curatedVideoId) unavailable right now; official temple portal remains accessible."
                }
            )
        }

        // Path 3: Direct official HR&CE / Temple Trust portal reachability check (honest status preserved)
        val portalResult = runCatching {
            val req = Request.Builder()
                .url(channel.officialWebsiteUrl)
                .header("User-Agent", "MuruganBhakti/4.0 Android")
                .head()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val ok = resp.code in 200..399
                val note = if (ok) {
                    "Official temple portal reachable (HTTP ${resp.code}). No unverified live stream invented; status remains ${channel.status.badgeText}."
                } else {
                    "Official temple portal responded HTTP ${resp.code}; try opening in external browser."
                }
                YouTubeDiscoveryResult(
                    status = channel.status,
                    reachable = ok,
                    diagnosticMessage = note
                )
            }
        }.getOrElse { err ->
            YouTubeDiscoveryResult(
                status = channel.status,
                reachable = false,
                diagnosticMessage = "Could not reach official portal: ${err.localizedMessage ?: "network error"}."
            )
        }
        portalResult
    }
}
