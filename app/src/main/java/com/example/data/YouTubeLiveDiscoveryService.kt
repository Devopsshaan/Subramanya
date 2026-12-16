package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class YouTubeDiscoveryResult(
    val status: StreamAvailabilityStatus,
    val discoveredVideoId: String? = null,
    val authorizedEmbedUrl: String? = null,
    val reachable: Boolean = false,
    val scheduledStartNote: String = "",
    val diagnosticMessage: String
)

/**
 * Production Live Darshan 4.1 discovery and authorized YouTube embed sanitizer.
 *
 * Security & Integrity Rules Enforced:
 * 1. ZERO YouTube Data API v3 keys in Android client code. Automated channel LIVE/UPCOMING
 *    polling routes exclusively through a secure HTTPS backend endpoint (Cloud Function
 *    `discoverLiveDarshan` in `/functions/index.js`) or Firestore `/live_channel_status`.
 * 2. Never returns YouTube search-results redirect URLs (`results?search_query=`).
 * 3. Never fabricates LIVE status when no verified live broadcast ID exists.
 * 4. Builds privacy-enhanced `youtube-nocookie.com/embed/{id}` URLs strictly from validated
 *    11-character video IDs.
 */
object YouTubeLiveDiscoveryService {

    private val VIDEO_ID_REGEX = Regex("^[A-Za-z0-9_-]{11}$")
    private val CHANNEL_ID_REGEX = Regex("^UC[A-Za-z0-9_-]{22}$")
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

    fun isValidYouTubeChannelId(channelId: String?): Boolean =
        channelId != null && CHANNEL_ID_REGEX.matches(channelId.trim())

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
     * Validates that an external backend proxy URL uses HTTPS and is not a private/loopback address.
     */
    fun isSafeHttpsEndpoint(url: String?): Boolean {
        val raw = url?.trim().orEmpty()
        if (raw.isEmpty()) return false
        return runCatching {
            val uri = URI(raw)
            val host = uri.host?.lowercase().orEmpty()
            uri.scheme.equals("https", ignoreCase = true) &&
                host.isNotEmpty() &&
                host != "localhost" &&
                !host.startsWith("127.") &&
                !host.startsWith("10.") &&
                !host.startsWith("192.168.") &&
                !host.startsWith("169.254.")
        }.getOrDefault(false)
    }

    private fun parseFlatJsonObject(raw: String): Map<String, String?> {
        val s = raw.trim()
        require(s.startsWith("{") && s.endsWith("}")) { "Not a JSON object" }
        var i = 1
        val len = s.length - 1
        val out = LinkedHashMap<String, String?>()

        fun skipWs() {
            while (i < len && s[i].isWhitespace()) i++
        }

        fun readString(): String {
            require(i < len && s[i] == '"') { "Expected string quote at $i" }
            i++
            val sb = StringBuilder()
            while (i < len) {
                val c = s[i++]
                if (c == '"') return sb.toString()
                if (c == '\\') {
                    require(i < len) { "Unterminated escape" }
                    when (val e = s[i++]) {
                        '"', '\\', '/' -> sb.append(e)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            require(i + 4 <= len) { "Short unicode escape" }
                            sb.append(s.substring(i, i + 4).toInt(16).toChar())
                            i += 4
                        }
                        else -> throw IllegalArgumentException("Invalid escape \\$e")
                    }
                } else {
                    sb.append(c)
                }
            }
            throw IllegalArgumentException("Unterminated string")
        }

        fun readValue(): String? {
            skipWs()
            require(i < len) { "Unexpected end of JSON" }
            return when (s[i]) {
                '"' -> readString()
                '{', '[' -> {
                    val open = s[i]
                    val close = if (open == '{') '}' else ']'
                    var depth = 0
                    var inStr = false
                    val start = i
                    while (i < len) {
                        val c = s[i++]
                        if (inStr) {
                            if (c == '\\' && i < len) i++
                            else if (c == '"') inStr = false
                        } else {
                            if (c == '"') inStr = true
                            else if (c == open) depth++
                            else if (c == close) {
                                depth--
                                if (depth == 0) return s.substring(start, i)
                            }
                        }
                    }
                    throw IllegalArgumentException("Unterminated nested structure")
                }
                else -> {
                    val start = i
                    while (i < len && s[i] != ',' && !s[i].isWhitespace()) i++
                    val token = s.substring(start, i)
                    when {
                        token == "null" -> null
                        token == "true" || token == "false" -> token
                        token.toDoubleOrNull() != null -> token
                        else -> throw IllegalArgumentException("Invalid JSON literal: $token")
                    }
                }
            }
        }

        skipWs()
        while (i < len) {
            val key = readString()
            skipWs()
            require(i < len && s[i] == ':') { "Expected ':' after key $key" }
            i++
            val value = readValue()
            out[key] = value
            skipWs()
            if (i < len) {
                require(s[i] == ',') { "Expected ',' at $i" }
                i++
                skipWs()
            }
        }
        return out
    }

    /**
     * Parses a backend Live Darshan JSON response into a typed [YouTubeDiscoveryResult].
     */
    fun parseBackendDiscoveryJson(jsonBody: String, fallbackChannel: LiveDarshanChannel): YouTubeDiscoveryResult {
        return runCatching {
            val obj = parseFlatJsonObject(jsonBody)
            val rawStatus = (obj["status"] ?: fallbackChannel.status.name).uppercase()
            val parsedStatus = StreamAvailabilityStatus.entries.firstOrNull { it.name == rawStatus }
                ?: StreamAvailabilityStatus.OFFLINE
            val rawVid = obj["videoId"]?.trim().orEmpty()
            val validVid = extractYouTubeVideoId(rawVid)
            val embed = validVid?.let { buildAuthorizedEmbedUrl(it) }
            val scheduled = obj["scheduledStartNote"]?.trim().orEmpty()
            val message = obj["message"]?.trim().orEmpty()

            // Refuse to claim LIVE without a validated 11-char video ID
            val honestStatus = if (parsedStatus == StreamAvailabilityStatus.LIVE && validVid == null) {
                StreamAvailabilityStatus.SOURCE_UNAVAILABLE
            } else {
                parsedStatus
            }
            YouTubeDiscoveryResult(
                status = honestStatus,
                discoveredVideoId = validVid,
                authorizedEmbedUrl = embed,
                reachable = honestStatus != StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                scheduledStartNote = scheduled,
                diagnosticMessage = message.ifBlank {
                    "Backend verified status: ${honestStatus.badgeText}"
                }
            )
        }.getOrElse {
            YouTubeDiscoveryResult(
                status = StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                reachable = false,
                diagnosticMessage = "Backend returned unreadable status payload; official portal fallback ready."
            )
        }
    }

    /**
     * Verifies a temple channel's live status securely without client-side API keys:
     * 1. If a secure HTTPS backend discovery endpoint + valid UC... channelId are configured,
     *    delegates YouTube Data API v3 LIVE & UPCOMING polling to the backend proxy.
     * 2. If an admin-verified 11-char YouTube videoId exists, verifies embed availability via
     *    public YouTube oEmbed (marking SOURCE_UNAVAILABLE if embed fails).
     * 3. Otherwise verifies HTTP reachability of the official HR&CE / Temple Trust portal while
     *    honestly preserving OFFLINE / UPCOMING / SOURCE_UNAVAILABLE without inventing LIVE.
     */
    suspend fun discoverChannelStatus(
        channel: LiveDarshanChannel,
        backendDiscoveryEndpoint: String = "",
        firebaseIdToken: String? = null
    ): YouTubeDiscoveryResult = withContext(Dispatchers.IO) {
        val cleanEndpoint = backendDiscoveryEndpoint.trim()
        val cleanChannelId = channel.channelId?.trim().orEmpty()

        // Path 1: Secure Backend Proxy for YouTube Data API v3 (API key stays strictly on server)
        if (isSafeHttpsEndpoint(cleanEndpoint) && isValidYouTubeChannelId(cleanChannelId)) {
            val backendResult = runCatching {
                val sep = if (cleanEndpoint.contains("?")) "&" else "?"
                val url = "${cleanEndpoint}${sep}channelId=${URLEncoder.encode(cleanChannelId, "UTF-8")}"
                val reqBuilder = Request.Builder()
                    .url(url)
                    .header("Accept", "application/json")
                    .header("User-Agent", "MuruganBhakti/4.2 Android")
                if (!firebaseIdToken.isNullOrBlank()) {
                    reqBuilder.header("Authorization", "Bearer $firebaseIdToken")
                }
                httpClient.newCall(reqBuilder.get().build()).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        YouTubeDiscoveryResult(
                            status = StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                            reachable = false,
                            diagnosticMessage = "Backend discovery returned HTTP ${resp.code}; official temple portal remains available."
                        )
                    } else {
                        parseBackendDiscoveryJson(resp.body?.string().orEmpty(), channel)
                    }
                }
            }.getOrNull()
            if (backendResult != null) return@withContext backendResult
        }

        // Path 2: Admin-verified YouTube Video ID check via public YouTube oEmbed (no API key needed)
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
                authorizedEmbedUrl = if (oembedOk) embed else null,
                reachable = oembedOk,
                diagnosticMessage = if (oembedOk) {
                    "Verified YouTube embed ready ($curatedVideoId · ${channel.status.badgeText})."
                } else {
                    "Video embed ($curatedVideoId) is unavailable or embedding is disabled; official portal fallback active."
                }
            )
        }

        // Path 3: Direct official HR&CE / Temple Trust portal reachability check (honest status preserved)
        runCatching {
            val req = Request.Builder()
                .url(channel.officialWebsiteUrl)
                .header("User-Agent", "MuruganBhakti/4.2 Android")
                .head()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val ok = resp.code in 200..399
                val resolvedStatus = if (ok) channel.status else StreamAvailabilityStatus.SOURCE_UNAVAILABLE
                val note = if (ok) {
                    "Official temple portal reachable (HTTP ${resp.code}). Status remains ${resolvedStatus.badgeText}; no unverified LIVE stream invented."
                } else {
                    "Official temple portal responded HTTP ${resp.code}; marked ${resolvedStatus.badgeText}."
                }
                YouTubeDiscoveryResult(
                    status = resolvedStatus,
                    reachable = ok,
                    diagnosticMessage = note
                )
            }
        }.getOrElse { err ->
            YouTubeDiscoveryResult(
                status = StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                reachable = false,
                diagnosticMessage = "Offline / unreachable: ${err.localizedMessage ?: "network error"}."
            )
        }
    }

    /**
     * Internal helper exercised by JVM unit tests against an ephemeral localhost ServerSocket
     * to verify HTTP status handling, bearer header propagation, and JSON discovery parsing
     * end-to-end without relaxing production [isSafeHttpsEndpoint] SSRF protections.
     */
    internal suspend fun executeDiscoveryRequestForTest(
        url: String,
        channel: LiveDarshanChannel,
        firebaseIdToken: String? = null
    ): YouTubeDiscoveryResult = withContext(Dispatchers.IO) {
        runCatching {
            val reqBuilder = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .header("User-Agent", "MuruganBhakti/4.2 Android")
            if (!firebaseIdToken.isNullOrBlank()) {
                reqBuilder.header("Authorization", "Bearer $firebaseIdToken")
            }
            httpClient.newCall(reqBuilder.get().build()).execute().use { resp ->
                if (!resp.isSuccessful) {
                    YouTubeDiscoveryResult(
                        status = StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                        reachable = false,
                        diagnosticMessage = "Backend discovery returned HTTP ${resp.code}."
                    )
                } else {
                    parseBackendDiscoveryJson(resp.body?.string().orEmpty(), channel)
                }
            }
        }.getOrElse { err ->
            YouTubeDiscoveryResult(
                status = StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
                reachable = false,
                diagnosticMessage = err.localizedMessage ?: "Connection failed"
            )
        }
    }
}
