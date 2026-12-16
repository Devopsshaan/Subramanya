package com.example

import com.example.billing.EntitlementResolver
import com.example.billing.PlayBillingProductIds
import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AiKnowledgeSource
import com.example.data.AppLanguage
import com.example.data.CinemaFormat
import com.example.data.HinduKnowledgeCorpus
import com.example.data.LiveChannelStatusRecord
import com.example.data.MuruganCatalog
import com.example.data.SandboxBillingGateway
import com.example.data.ServerSubscriptionEntitlement
import com.example.data.StreamAvailabilityStatus
import com.example.data.SubscriptionTier
import com.example.data.YouTubeLiveDiscoveryService
import com.example.viewmodel.AiModelRegistry
import com.example.viewmodel.AiStudyMode
import com.example.viewmodel.AiUsageTracker
import com.example.viewmodel.DataUiState
import com.example.viewmodel.HinduAiAssistantViewModel
import com.example.viewmodel.MuruganViewModel
import com.google.firebase.ai.type.ThinkingLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

@OptIn(ExperimentalCoroutinesApi::class)
class MuruganBhaktiUnitTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun resolveAssetFile(relativePath: String): File {
        val candidates = listOf(
            File("src/main/assets/$relativePath"),
            File("app/src/main/assets/$relativePath")
        )
        return candidates.firstOrNull { it.exists() }
            ?: throw AssertionError("Expected Android asset at $relativePath")
    }

    @Test
    fun `arupadai veedu catalog contains all six sacred abodes in canonical order`() {
        val abodes = MuruganCatalog.arupadaiVeedu
        assertEquals(6, abodes.size)
        assertEquals(listOf(1, 2, 3, 4, 5, 6), abodes.map { it.orderNumber })
        val names = abodes.map { it.name }
        assertTrue(names.contains("Thiruparankundram"))
        assertTrue(names.contains("Tiruchendur"))
        assertTrue(names.contains("Palani"))
        assertTrue(names.contains("Swamimalai"))
        assertTrue(names.contains("Thiruthani"))
        assertTrue(names.contains("Pazhamudircholai"))
        abodes.forEach { abode ->
            assertTrue(abode.officialWebsiteUrl.startsWith("https://"))
            assertTrue(abode.officialBookingUrl.startsWith("https://"))
            assertTrue(abode.history.isNotBlank())
            assertTrue(abode.architecture.isNotBlank())
        }
    }

    @Test
    fun `scripture catalog includes all four classical works with translations across all 6 languages`() {
        val works = MuruganCatalog.scriptureVerses.map { it.workTitle }.toSet()
        assertTrue(works.contains("Kanda Sashti Kavasam"))
        assertTrue(works.contains("Thiruppugazh"))
        assertTrue(works.contains("Subramanya Bhujangam"))
        assertTrue(works.contains("Tirumurugatruppadai"))
        assertTrue(MuruganCatalog.scriptureVerses.size >= 9)
        MuruganCatalog.scriptureVerses.forEach { verse ->
            assertTrue(verse.tamilOriginal.isNotBlank())
            assertTrue(verse.transliteration.isNotBlank())
            AppLanguage.entries.forEach { lang ->
                val meaning = verse.meanings[lang]
                assertFalse("Missing $lang meaning for ${verse.id}", meaning.isNullOrBlank())
            }
        }
    }

    @Test
    fun `live darshan catalog covers 12 Murugan temples with zero search-query URLs and zero fabricated LIVE streams`() {
        val channels = MuruganCatalog.liveDarshanChannels
        assertEquals(12, channels.size)
        assertTrue(
            "Static catalog must never fabricate LIVE status without verified live telemetry",
            channels.none { it.status == StreamAvailabilityStatus.LIVE }
        )
        channels.forEach { ch ->
            assertTrue(ch.officialWebsiteUrl.startsWith("https://"))
            assertTrue(ch.officialChannelUrl.startsWith("https://"))
            assertFalse("Forbidden search query URL in ${ch.id}", ch.officialChannelUrl.contains("results?search_query"))
            assertFalse("Forbidden search query URL in embedUrl of ${ch.id}", ch.embedUrl.contains("results?search_query"))
        }
    }

    @Test
    fun `youtube live discovery service sanitizes IDs, validates channel IDs, enforces HTTPS, and parses secure backend JSON`() {
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://www.youtube.com/live/dQw4w9WgXcQ?si=abc"))
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("dQw4w9WgXcQ"))
        assertNull(YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://www.youtube.com/results?search_query=palani+murugan"))
        assertNull(YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://palanimurugan.hrce.tn.gov.in/"))

        assertTrue(YouTubeLiveDiscoveryService.isValidYouTubeChannelId("UC1234567890abcdefghijkl"))
        assertFalse(YouTubeLiveDiscoveryService.isValidYouTubeChannelId("PL1234567890abcdefghij"))
        assertFalse(YouTubeLiveDiscoveryService.isValidYouTubeChannelId("short"))

        assertTrue(YouTubeLiveDiscoveryService.isSafeHttpsEndpoint("https://us-central1-app.cloudfunctions.net/discoverLiveDarshan"))
        assertFalse(YouTubeLiveDiscoveryService.isSafeHttpsEndpoint("http://insecure.example.com/api"))
        assertFalse(YouTubeLiveDiscoveryService.isSafeHttpsEndpoint("https://localhost/api"))

        val embed = YouTubeLiveDiscoveryService.buildAuthorizedEmbedUrl("dQw4w9WgXcQ")
        assertNotNull(embed)
        assertTrue(embed!!.startsWith("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))

        val fallback = MuruganCatalog.liveDarshanChannels.first()

        // Backend discovery parser: LIVE with videoId
        val liveRes = YouTubeLiveDiscoveryService.parseBackendDiscoveryJson(
            """{"status":"LIVE","videoId":"dQw4w9WgXcQ","message":"Palani Evening Deeparadhana"}""",
            fallbackChannel = fallback
        )
        assertEquals(StreamAvailabilityStatus.LIVE, liveRes.status)
        assertEquals("dQw4w9WgXcQ", liveRes.discoveredVideoId)
        assertTrue(liveRes.reachable)

        // Backend discovery parser: refuses fabricated LIVE without videoId
        val brokenLive = YouTubeLiveDiscoveryService.parseBackendDiscoveryJson(
            """{"status":"LIVE","videoId":"","message":"Broken"}""",
            fallbackChannel = fallback
        )
        assertEquals(StreamAvailabilityStatus.SOURCE_UNAVAILABLE, brokenLive.status)
        assertNull(brokenLive.discoveredVideoId)

        // Backend discovery parser: UPCOMING and OFFLINE
        val upcomingRes = YouTubeLiveDiscoveryService.parseBackendDiscoveryJson(
            """{"status":"UPCOMING","videoId":"dQw4w9WgXcQ","scheduledStartNote":"2026-11-15T12:30:00Z","message":"Upcoming Skanda Sashti"}""",
            fallbackChannel = fallback
        )
        assertEquals(StreamAvailabilityStatus.UPCOMING, upcomingRes.status)
        assertTrue(upcomingRes.diagnosticMessage.contains("Upcoming"))

        val offlineRes = YouTubeLiveDiscoveryService.parseBackendDiscoveryJson(
            """{"status":"OFFLINE","message":"No live broadcast active"}""",
            fallbackChannel = fallback
        )
        assertEquals(StreamAvailabilityStatus.OFFLINE, offlineRes.status)
    }

    @Test
    fun `devotional cinema catalog spans all 10 collections and all 4 formats without search-query URLs`() {
        val cinema = MuruganCatalog.cinemaCatalog
        val categories = cinema.map { it.category }.toSet()
        val formats = cinema.map { it.format }.toSet()
        assertTrue("Expected at least 10 cinema collections, got ${categories.size}", categories.size >= 10)
        assertEquals(CinemaFormat.entries.toSet(), formats)
        cinema.forEach { item ->
            assertTrue(item.referenceUrl.startsWith("https://"))
            assertFalse(item.referenceUrl.contains("results?search_query"))
            assertTrue(item.chapters.isNotEmpty())
        }
    }

    @Test
    fun `hindu knowledge corpus v4 has 16 verified passages and merges admin-curated RAG sources`() {
        assertEquals(16, HinduKnowledgeCorpus.passages.size)

        val shivaHits = HinduKnowledgeCorpus.retrieveRelevantPassages("Shiva Purana Kumara Khanda Tarakasura")
        assertTrue(shivaHits.any { it.id == "rag_shiva_purana_kumara" })

        val kukkeHits = HinduKnowledgeCorpus.retrieveRelevantPassages("Kukke Subramanya Vasuki Marudhamalai")
        assertTrue(kukkeHits.any { it.id == "rag_kukke_marudhamalai" })

        val dynamicSource = AiKnowledgeSource(
            id = "custom_1",
            scripture = "Thiruchendur Sthala Purana",
            tradition = "Kaumaram",
            topic = "Nazhi Kinaru Sacred Spring",
            primarySummary = "Nazhi Kinaru is the freshwater spring near the seashore created by Lord Murugan's Vel.",
            traditionalCommentary = "Pilgrims bathe here before entering the main Tiruchendur sanctum.",
            keywords = listOf("nazhi", "kinaru", "spring", "tiruchendur")
        )
        val mergedHits = HinduKnowledgeCorpus.retrieveRelevantPassages(
            query = "What is Nazhi Kinaru sacred spring?",
            extraSources = listOf(dynamicSource)
        )
        assertTrue(mergedHits.any { it.id == "admin_custom_1" })
        val block = HinduKnowledgeCorpus.formatGroundingBlock(mergedHits)
        assertTrue(block.contains("VERIFIED HINDU KNOWLEDGE CONTEXT"))
    }

    @Test
    fun `ai model registry enforces official Firebase AI Logic models, ThinkingLevels, rate limits, and cost telemetry`() {
        val models = AiModelRegistry.allModels
        assertEquals(3, models.size)
        val pro = AiModelRegistry.SCHOLARLY_PRO
        val flash = AiModelRegistry.BALANCED_FLASH
        val lite = AiModelRegistry.SWIFT_LITE

        assertTrue(AiModelRegistry.isOfficiallySupported(pro.modelId))
        assertTrue(AiModelRegistry.isOfficiallySupported(flash.modelId))
        assertTrue(AiModelRegistry.isOfficiallySupported(lite.modelId))
        assertFalse(AiModelRegistry.isOfficiallySupported("gemini-1.5-pro"))
        assertFalse(AiModelRegistry.isOfficiallySupported("gemini-2.0-flash"))
        assertFalse(AiModelRegistry.isOfficiallySupported("gemini-2.5-flash"))

        assertEquals(ThinkingLevel.LOW, pro.thinkingLevel)
        assertEquals(ThinkingLevel.LOW, flash.thinkingLevel)
        assertEquals(ThinkingLevel.MINIMAL, lite.thinkingLevel)

        var fakeClock = 1_000_000L
        val tracker = AiUsageTracker(maxPerMinute = 2, maxPerSession = 5, clockMs = { fakeClock })
        assertNull(tracker.checkAndRecordRequest(100))
        assertNull(tracker.checkAndRecordRequest(100))
        val rateLimited = tracker.checkAndRecordRequest(100)
        assertNotNull("Expected per-minute rate limit error", rateLimited)

        fakeClock += 65_000L
        assertNull(tracker.checkAndRecordRequest(100))
        val (tokens, costMicrosUsd) = tracker.recordResponseChars(400, flash)
        assertTrue(tokens > 0)
        assertTrue(costMicrosUsd > 0)

        val snap = tracker.snapshot(flash)
        assertEquals(3, snap.queriesUsed)
        assertEquals(flash.modelId, snap.activeModelId)
        assertTrue(snap.estimatedTokens > 100)
        assertTrue(snap.estimatedCostMicrosUsd > 0)
        assertTrue(snap.estimatedCostDisplay.startsWith("$"))
    }

    @Test
    fun `zero-trust entitlement resolver never trusts client profile for paid tiers and handles active, grace, cancelled, expired, and sandbox states`() {
        val now = 1_750_000_000_000L

        // Client profile tampered to claim ANNUAL without server entitlement -> MUST resolve to FREE
        val forgedClient = EntitlementResolver.resolve(
            serverEntitlements = emptyList(),
            clientProfileTierRaw = SubscriptionTier.ANNUAL.name,
            nowMillis = now
        )
        assertEquals(SubscriptionTier.FREE, forgedClient.effectiveTier)
        assertFalse(forgedClient.isProductionVerified)

        // Unverified server doc (verifiedServerSide = false) -> MUST resolve to FREE
        val unverifiedServer = EntitlementResolver.resolve(
            serverEntitlements = listOf(
                ServerSubscriptionEntitlement(
                    id = "fake",
                    planId = "FAMILY",
                    status = "ACTIVE",
                    verifiedServerSide = false,
                    expiresAtMillis = now + 86_400_000L
                )
            ),
            clientProfileTierRaw = "FREE",
            nowMillis = now
        )
        assertEquals(SubscriptionTier.FREE, unverifiedServer.effectiveTier)

        // Verified ACTIVE Google Play subscription
        val active = EntitlementResolver.resolve(
            serverEntitlements = listOf(
                ServerSubscriptionEntitlement(
                    id = PlayBillingProductIds.ANNUAL_SUB,
                    planId = "ANNUAL",
                    productId = PlayBillingProductIds.ANNUAL_SUB,
                    status = "ACTIVE",
                    provider = "GOOGLE_PLAY",
                    verifiedServerSide = true,
                    expiresAtMillis = now + 86_400_000L
                )
            ),
            clientProfileTierRaw = "FREE",
            nowMillis = now
        )
        assertEquals(SubscriptionTier.ANNUAL, active.effectiveTier)
        assertTrue(active.isProductionVerified)
        assertEquals(PlayBillingProductIds.ANNUAL_SUB, active.activeProductId)

        // Verified GRACE_PERIOD retains access with warning badge
        val grace = EntitlementResolver.resolve(
            serverEntitlements = listOf(
                ServerSubscriptionEntitlement(
                    id = PlayBillingProductIds.MONTHLY_SUB,
                    planId = "MONTHLY",
                    productId = PlayBillingProductIds.MONTHLY_SUB,
                    status = "GRACE_PERIOD",
                    provider = "GOOGLE_PLAY",
                    verifiedServerSide = true,
                    expiresAtMillis = now + 43_200_000L
                )
            ),
            clientProfileTierRaw = "FREE",
            nowMillis = now
        )
        assertEquals(SubscriptionTier.MONTHLY, grace.effectiveTier)
        assertTrue(grace.isProductionVerified)
        assertTrue(grace.statusBadge.contains("Grace Period"))

        // Cancelled but not yet expired retains access until expiry
        val cancelledUntilExpiry = EntitlementResolver.resolve(
            serverEntitlements = listOf(
                ServerSubscriptionEntitlement(
                    id = PlayBillingProductIds.FAMILY_SUB,
                    planId = "FAMILY",
                    productId = PlayBillingProductIds.FAMILY_SUB,
                    status = "CANCELLED_UNTIL_EXPIRY",
                    provider = "GOOGLE_PLAY",
                    verifiedServerSide = true,
                    autoRenewing = false,
                    expiresAtMillis = now + 86_400_000L
                )
            ),
            clientProfileTierRaw = "FREE",
            nowMillis = now
        )
        assertEquals(SubscriptionTier.FAMILY, cancelledUntilExpiry.effectiveTier)
        assertTrue(cancelledUntilExpiry.statusBadge.contains("Cancelled"))

        // Past expiry -> MUST downgrade to FREE
        val expired = EntitlementResolver.resolve(
            serverEntitlements = listOf(
                ServerSubscriptionEntitlement(
                    id = PlayBillingProductIds.MONTHLY_SUB,
                    planId = "MONTHLY",
                    status = "ACTIVE",
                    verifiedServerSide = true,
                    expiresAtMillis = now - 10_000L
                )
            ),
            clientProfileTierRaw = "FREE",
            nowMillis = now
        )
        assertEquals(SubscriptionTier.FREE, expired.effectiveTier)
        assertFalse(expired.isProductionVerified)

        // Sandbox preview is explicitly isolated from production
        val sandbox = EntitlementResolver.resolve(
            serverEntitlements = emptyList(),
            clientProfileTierRaw = SubscriptionTier.SANDBOX_PREMIUM.name,
            nowMillis = now
        )
        assertEquals(SubscriptionTier.SANDBOX_PREMIUM, sandbox.effectiveTier)
        assertTrue(sandbox.isSandboxPreview)
        assertFalse(sandbox.isProductionVerified)
    }

    @Test
    fun `billing gateway exposes canonical Google Play product SKUs and safe sandbox recovery`() {
        val gateway = SandboxBillingGateway()
        assertFalse(gateway.isLiveBillingConfigured)
        assertEquals(5, gateway.availablePlans.size)

        val paidPlans = gateway.availablePlans.filter { it.requiresPlayBilling }
        assertEquals(4, paidPlans.size)
        assertTrue(paidPlans.any { it.productId == PlayBillingProductIds.MONTHLY_SUB })
        assertTrue(paidPlans.any { it.productId == PlayBillingProductIds.ANNUAL_SUB })
        assertTrue(paidPlans.any { it.productId == PlayBillingProductIds.FAMILY_SUB })
        assertTrue(paidPlans.any { it.productId == PlayBillingProductIds.LEARNING_PASS_INAPP })

        val paidAttempt = gateway.requestTierChange(SubscriptionTier.ANNUAL)
        assertTrue(paidAttempt.isError)
        assertFalse(paidAttempt.serverReceiptVerified)
        assertEquals(SubscriptionTier.FREE, paidAttempt.targetTier)

        val restored = gateway.restorePurchases(
            listOf(
                ServerSubscriptionEntitlement(
                    id = PlayBillingProductIds.FAMILY_SUB,
                    planId = SubscriptionTier.FAMILY.name,
                    productId = PlayBillingProductIds.FAMILY_SUB,
                    status = "ACTIVE",
                    provider = "GOOGLE_PLAY",
                    verifiedServerSide = true,
                    expiresAtMillis = System.currentTimeMillis() + 86_400_000L
                )
            )
        )
        assertTrue(restored.serverReceiptVerified)
        assertEquals(SubscriptionTier.FAMILY, restored.targetTier)

        val failed = gateway.simulatePaymentFailure(SubscriptionTier.MONTHLY)
        assertTrue(failed.isError)
        assertEquals(SubscriptionTier.FREE, failed.targetTier)
        assertEquals(SubscriptionTier.FREE, gateway.cancelSubscription().targetTier)
    }

    @Test
    fun `J3 all 7 bundled v4_2 temple GLB binaries are spec-compliant glTF 2_0 assets with embedded PBR textures and CC0 manifest`() {
        val expectedGlbs = listOf(
            "models/sanctum_vel_murti.glb",
            "models/rajagopuram.glb",
            "models/temple_doors_bell.glb",
            "models/brass_kuthuvilakku.glb",
            "models/carved_pillar.glb",
            "models/garland_mandapam_arch.glb",
            "models/temple_banyan_lotus_pond.glb"
        )
        var totalBytes = 0L
        expectedGlbs.forEach { relPath ->
            val file = resolveAssetFile(relPath)
            val bytes = file.readBytes()
            totalBytes += bytes.size
            assertTrue("$relPath too small (${bytes.size} bytes)", bytes.size > 40_000)

            val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            val magic = buf.int
            val version = buf.int
            val totalLen = buf.int
            assertEquals("Invalid glTF magic in $relPath", 0x46546C67, magic)
            assertEquals("Expected glTF version 2 in $relPath", 2, version)
            assertEquals("GLB header length mismatch in $relPath", bytes.size, totalLen)

            val jsonChunkLen = buf.int
            val jsonChunkType = buf.int
            assertEquals("First chunk must be JSON in $relPath", 0x4E4F534A, jsonChunkType)
            val jsonText = String(bytes, 20, jsonChunkLen, Charsets.UTF_8)
            assertTrue("Missing meshes in $relPath", jsonText.contains("\"meshes\""))
            assertTrue("Missing PBR materials in $relPath", jsonText.contains("\"pbrMetallicRoughness\""))
            assertTrue("Missing embedded PNG textures in $relPath", jsonText.contains("\"image/png\""))
            if (relPath.endsWith("sanctum_vel_murti.glb")) {
                assertTrue("Expected MayuraVahanaAura node in sanctum GLB", jsonText.contains("MayuraVahanaAura"))
            }
        }
        assertTrue("Expected > 3 MB of real bundled v4.2 GLB assets, got $totalBytes", totalBytes > 3_000_000L)

        val manifestFile = resolveAssetFile("models/manifest.json")
        val manifest = manifestFile.readText()
        assertTrue(manifest.contains("sanctum_vel_murti.glb"))
        assertTrue(manifest.contains("rajagopuram.glb"))
        assertTrue(manifest.contains("garland_mandapam_arch.glb"))
        assertTrue(manifest.contains("temple_banyan_lotus_pond.glb"))
        assertTrue(manifest.contains("CC0-Compatible"))
        assertTrue(manifest.contains("authenticityDisclosure"))
        assertTrue(manifest.contains("34726"))
        assertTrue(manifest.contains("4.2"))
    }

    @Test
    fun `J3 temple3d v4_2 html renderer supports WebGL2 fallback, 7 GLB streaming, 5 sacred environments, 3 deity modes, volumetric light, and object inspection`() {
        val html = resolveAssetFile("temple3d.html").readText()

        assertTrue("Expected WebGL2 + WebGL1 fallback initialization", html.contains("getContext('webgl2'") && html.contains("getContext('webgl'"))
        assertTrue("Expected binary GLB 2.0 parser", html.contains("parseAndUploadGLB"))
        assertTrue("Expected progressive asset streamer", html.contains("streamAssets"))
        assertTrue("Expected all 7 GLB models referenced", html.contains("garland_mandapam_arch.glb") && html.contains("temple_banyan_lotus_pond.glb"))
        assertTrue("Expected GPU quality tier API", html.contains("setQuality"))
        assertTrue("Expected Cook-Torrance GGX shader", html.contains("D_GGX") && html.contains("G_SchlickGGX"))
        assertTrue("Expected AndroidTempleBridge progress & inspection hooks", html.contains("AndroidTempleBridge") && html.contains("onObjectInspected"))
        assertTrue("Expected twin sanctum door animation API", html.contains("toggleDoors"))
        assertTrue("Expected 5 sacred environment themes", html.contains("PALANI") && html.contains("TIRUCHENDUR") && html.contains("THIRUPARANKUNDRAM") && html.contains("PAZHAMUDIRCHOLAI"))
        assertTrue("Expected 3 deity display modes", html.contains("setDeityMode") && html.contains("SHANMUKHA") && html.contains("MAYURA"))
        assertTrue("Expected cinematic gate entrance dolly", html.contains("enterFromGate"))
        assertTrue("Expected object inspection API", html.contains("inspectObject"))
        assertTrue("Expected volumetric sunlight shafts, clouds, and soaring birds", html.contains("rayProg") && html.contains("cloudMask") && html.contains("meshBirdWing"))
        assertTrue("Expected walk locomotion API", html.contains("stepForward"))
        assertFalse("GLSL ES 1.00 forbids mat3(uModel) constructor", html.contains("mat3(uModel)"))
        assertFalse("GLSL ES 1.00 without OES_standard_derivatives forbids dFdx", html.contains("dFdx("))
    }

    @Test
    fun `viewmodel mergedLiveChannels applies verified server statuses and converts valid admin YouTube IDs while blocking search URLs`() {
        val vm = MuruganViewModel(
            repository = null,
            currentUserId = "test_u",
            initialDisplayName = "Devotee",
            isGuestMode = true
        )
        val serverStatuses = listOf(
            LiveChannelStatusRecord(
                id = "stream_palani",
                templeName = "Palani Dhandayuthapani Swamy Temple",
                youtubeChannelId = "UC1234567890abcdefghijkl",
                verifiedVideoId = "dQw4w9WgXcQ",
                status = "LIVE",
                scheduledStartNote = "Evening Sayarakshai Deeparadhana Live"
            ),
            LiveChannelStatusRecord(
                id = "stream_tiruchendur",
                templeName = "Tiruchendur",
                verifiedVideoId = "",
                status = "LIVE" // Invalid LIVE without videoId must downgrade honestly
            )
        )
        val adminPublished = listOf(
            AdminPublishedContent(
                id = "yt_1",
                contentType = AdminContentType.LIVE_STREAM.name,
                title = "Palani Festival Stream",
                subtitle = "Palani Hills",
                description = "Verified official broadcast",
                category = "Palani",
                language = AppLanguage.TAMIL.name,
                mediaUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                status = "LIVE",
                visibility = "PUBLIC",
                approvalStatus = "APPROVED"
            ),
            AdminPublishedContent(
                id = "bad_search",
                contentType = AdminContentType.LIVE_STREAM.name,
                title = "Bad Search Link",
                mediaUrl = "https://www.youtube.com/results?search_query=murugan",
                status = "LIVE",
                visibility = "PUBLIC",
                approvalStatus = "APPROVED"
            )
        )
        val merged = vm.mergedLiveChannels(adminPublished, serverStatuses)

        val palani = merged.first { it.id == "stream_palani" }
        assertEquals(StreamAvailabilityStatus.LIVE, palani.status)
        assertEquals("dQw4w9WgXcQ", palani.videoId)
        assertTrue(palani.embedUrl.startsWith("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))

        val tiruchendur = merged.first { it.id == "stream_tiruchendur" }
        assertEquals(StreamAvailabilityStatus.SOURCE_UNAVAILABLE, tiruchendur.status)

        val ytChan = merged.first { it.id == "admin_yt_1" }
        assertEquals("dQw4w9WgXcQ", ytChan.videoId)
        assertTrue(ytChan.embedUrl.startsWith("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))

        val sanitizedChan = merged.first { it.id == "admin_bad_search" }
        assertFalse(sanitizedChan.embedUrl.contains("results?search_query"))
        assertEquals("https://hrce.tn.gov.in", sanitizedChan.officialWebsiteUrl)
    }

    @Test
    fun `guest mode viewmodel supports japa, temple alerts, support tickets, privacy toggles, seva drafts, and full reset`() = runTest {
        val vm = MuruganViewModel(
            repository = null,
            currentUserId = "guest_test",
            initialDisplayName = "Guest Devotee",
            isGuestMode = true,
            billingGateway = SandboxBillingGateway()
        )
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.profileState.collect() }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.journalState.collect() }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.bookingRequestsState.collect() }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.userSupportTickets.collect() }
        advanceUntilIdle()

        vm.incrementJapa()
        vm.toggleTempleAlert("stream_palani")
        vm.setLanguage(AppLanguage.TAMIL)
        vm.setPersonalizationEnabled(false)
        vm.setReducedMotionEnabled(true)
        vm.submitSupportTicket("Temple Info", "Aadi Krithigai", "Confirm Thiruthani evening abhishekam hours.")
        vm.createBookingRequest(
            templeId = "palani",
            templeName = "Palani Dhandayuthapani Swamy Temple",
            sevaName = "Panchamirtham Abhishekam",
            devoteeName = "Arunachalam",
            gotra = "Kashyapa",
            nakshatra = "Visakham",
            preferredDate = "2026-06-01",
            officialPortalUrl = "https://palanimurugan.hrce.tn.gov.in/"
        )
        vm.addJournalEntry("Skanda Sashti", "Completed dawn Kavasam chanting", "Vel Vel")
        advanceUntilIdle()

        val updatedProfile = (vm.profileState.value as DataUiState.Success).data
        assertEquals(1L, updatedProfile.japaTodayCount)
        assertEquals(AppLanguage.TAMIL.name, updatedProfile.preferredLanguage)
        assertTrue(updatedProfile.subscribedAlertTempleIds.contains("stream_palani"))
        assertFalse(updatedProfile.personalizationEnabled)
        assertTrue(updatedProfile.reducedMotionEnabled)
        assertEquals(1, vm.userSupportTickets.value.size)
        assertEquals(1, (vm.bookingRequestsState.value as DataUiState.Success).data.size)
        assertEquals(1, (vm.journalState.value as DataUiState.Success).data.size)

        vm.deleteAllMyData()
        advanceUntilIdle()

        val clearedProfile = (vm.profileState.value as DataUiState.Success).data
        assertEquals(0L, clearedProfile.japaCountTotal)
        assertTrue(vm.userSupportTickets.value.isEmpty())
        assertTrue((vm.journalState.value as DataUiState.Success).data.isEmpty())
        assertTrue((vm.bookingRequestsState.value as DataUiState.Success).data.isEmpty())
    }

    @Test
    fun `enum deserializers fall back safely on schema drift`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromRaw("UNKNOWN_LANG"))
        assertEquals(AppLanguage.TAMIL, AppLanguage.fromRaw("TAMIL"))
        assertEquals(SubscriptionTier.FREE, SubscriptionTier.fromRaw("LEGACY_TIER"))
        assertEquals(SubscriptionTier.ANNUAL, SubscriptionTier.fromRaw("ANNUAL"))
        assertEquals(SubscriptionTier.FAMILY, SubscriptionTier.fromRaw("FAMILY"))
    }

    @Test
    fun `J4 local HTTP ServerSocket verifies Live Darshan discovery bearer auth, LIVE, RECORDED, VERIFICATION_REQUIRED, and HTTP 503 fallback`() = runTest {
        val fallbackChannel = MuruganCatalog.liveDarshanChannels.first()

        suspend fun runAgainstLocalHttp(
            statusCode: Int,
            jsonBody: String,
            token: String? = "test_firebase_jwt_123"
        ): Pair<String, com.example.data.YouTubeDiscoveryResult> {
            val capturedAuth = AtomicReference("")
            val server = ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))
            val port = server.localPort
            val worker = thread(start = true) {
                server.use { ss ->
                    ss.soTimeout = 5_000
                    ss.accept().use { sock ->
                        val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
                        var line = reader.readLine()
                        while (!line.isNullOrEmpty()) {
                            if (line.startsWith("Authorization:", ignoreCase = true)) {
                                capturedAuth.set(line.substringAfter(":").trim())
                            }
                            line = reader.readLine()
                        }
                        val bodyBytes = jsonBody.toByteArray(Charsets.UTF_8)
                        val response = buildString {
                            append("HTTP/1.1 $statusCode OK\r\n")
                            append("Content-Type: application/json\r\n")
                            append("Content-Length: ${bodyBytes.size}\r\n")
                            append("Connection: close\r\n\r\n")
                        }
                        sock.getOutputStream().write(response.toByteArray(Charsets.UTF_8))
                        sock.getOutputStream().write(bodyBytes)
                        sock.getOutputStream().flush()
                    }
                }
            }
            val result = YouTubeLiveDiscoveryService.executeDiscoveryRequestForTest(
                url = "http://127.0.0.1:$port/discoverLiveDarshan?channelId=UC1234567890abcdefghijkl",
                channel = fallbackChannel,
                firebaseIdToken = token
            )
            worker.join(3_000)
            return capturedAuth.get() to result
        }

        // 1) LIVE with Bearer token propagation
        val (authHeader, liveResult) = runAgainstLocalHttp(
            200,
            """{"status":"LIVE","videoId":"dQw4w9WgXcQ","message":"Palani Evening Deeparadhana Live"}"""
        )
        assertEquals("Bearer test_firebase_jwt_123", authHeader)
        assertEquals(StreamAvailabilityStatus.LIVE, liveResult.status)
        assertEquals("dQw4w9WgXcQ", liveResult.discoveredVideoId)
        assertTrue(liveResult.authorizedEmbedUrl!!.contains("youtube-nocookie.com/embed/dQw4w9WgXcQ"))

        // 2) RECORDED archive strictly preserved (never promoted to LIVE)
        val (_, recordedResult) = runAgainstLocalHttp(
            200,
            """{"status":"RECORDED","videoId":"dQw4w9WgXcQ","message":"Recorded archive video"}"""
        )
        assertEquals(StreamAvailabilityStatus.RECORDED, recordedResult.status)
        assertEquals("dQw4w9WgXcQ", recordedResult.discoveredVideoId)

        // 3) VERIFICATION_REQUIRED preserved honestly
        val (_, verifyReqResult) = runAgainstLocalHttp(
            200,
            """{"status":"VERIFICATION_REQUIRED","videoId":"","message":"Pending HR&CE verification"}"""
        )
        assertEquals(StreamAvailabilityStatus.VERIFICATION_REQUIRED, verifyReqResult.status)

        // 4) Backend HTTP 503 safely degrades to SOURCE_UNAVAILABLE
        val (_, errorResult) = runAgainstLocalHttp(503, """{"error":"Upstream unavailable"}""")
        assertEquals(StreamAvailabilityStatus.SOURCE_UNAVAILABLE, errorResult.status)
        assertFalse(errorResult.reachable)
    }

    @Test
    fun `J5 AI LRU cache key normalizes queries, tracks cacheHits, and toggles continuous voice auto-speak`() {
        val aiVm = HinduAiAssistantViewModel()
        assertFalse(aiVm.voiceAutoSpeak.value)
        aiVm.toggleVoiceAutoSpeak()
        assertTrue(aiVm.voiceAutoSpeak.value)
        aiVm.toggleVoiceAutoSpeak()
        assertFalse(aiVm.voiceAutoSpeak.value)

        val key1 = aiVm.buildResponseCacheKey(
            AiStudyMode.ASK,
            AppLanguage.TAMIL,
            AiModelRegistry.SCHOLARLY_PRO.modelId,
            "  What is   Kanda Sashti Kavasam? "
        )
        val key2 = aiVm.buildResponseCacheKey(
            AiStudyMode.ASK,
            AppLanguage.TAMIL,
            AiModelRegistry.SCHOLARLY_PRO.modelId,
            "what is kanda sashti kavasam?"
        )
        assertEquals("Normalized queries must share the same cache key", key1, key2)

        val tracker = AiUsageTracker()
        tracker.recordCacheHit()
        tracker.recordCacheHit()
        assertEquals(2, tracker.snapshot(AiModelRegistry.SCHOLARLY_PRO).cacheHits)
    }

    @Test
    fun `J9 family routines, temple seva catalog, and festival calendar are populated and respectful`() {
        assertTrue("Expected at least 3 family devotional routines", MuruganCatalog.familyRoutines.size >= 3)
        MuruganCatalog.familyRoutines.forEach { routine ->
            assertTrue(routine.title.isNotBlank())
            assertTrue(routine.steps.isNotEmpty())
        }
        assertTrue("Expected temple seva catalog entries", MuruganCatalog.templeSevaOptions.isNotEmpty())
        MuruganCatalog.templeSevaOptions.forEach { seva ->
            assertTrue(seva.officialPortalUrl.startsWith("https://"))
        }
        assertTrue("Expected festival calendar entries", MuruganCatalog.festivalCalendar.size >= 5)
        MuruganCatalog.festivalCalendar.forEach { fest ->
            assertTrue(fest.name.isNotBlank())
            assertTrue(fest.significance.isNotBlank())
        }
    }

    @Test
    fun `J10 entitlement resolver denies PAUSED and REFUNDED Google Play states`() {
        val now = 1_750_000_000_000L
        listOf("PAUSED", "REFUNDED", "REVOKED", "ON_HOLD").forEach { inactiveStatus ->
            val resolved = EntitlementResolver.resolve(
                serverEntitlements = listOf(
                    ServerSubscriptionEntitlement(
                        id = PlayBillingProductIds.ANNUAL_SUB,
                        planId = "ANNUAL",
                        productId = PlayBillingProductIds.ANNUAL_SUB,
                        status = inactiveStatus,
                        provider = "GOOGLE_PLAY",
                        verifiedServerSide = true,
                        expiresAtMillis = now + 86_400_000L
                    )
                ),
                clientProfileTierRaw = "FREE",
                nowMillis = now
            )
            assertEquals("Status $inactiveStatus must NOT grant active paid access", SubscriptionTier.FREE, resolved.effectiveTier)
            assertFalse(resolved.isProductionVerified)
        }
    }
}
