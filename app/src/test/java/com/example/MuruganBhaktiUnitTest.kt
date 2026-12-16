package com.example

import com.example.data.AdminContentType
import com.example.data.AdminPublishedContent
import com.example.data.AiKnowledgeSource
import com.example.data.AppLanguage
import com.example.data.CinemaFormat
import com.example.data.HinduKnowledgeCorpus
import com.example.data.MuruganCatalog
import com.example.data.SandboxBillingGateway
import com.example.data.ServerSubscriptionEntitlement
import com.example.data.StreamAvailabilityStatus
import com.example.data.SubscriptionTier
import com.example.data.YouTubeLiveDiscoveryService
import com.example.viewmodel.AiModelRegistry
import com.example.viewmodel.AiUsageTracker
import com.example.viewmodel.DataUiState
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
import java.io.File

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
    fun `youtube live discovery service sanitizes video IDs, builds nocookie embeds, and rejects search URLs`() {
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://www.youtube.com/watch?v=dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://youtu.be/dQw4w9WgXcQ"))
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://www.youtube.com/live/dQw4w9WgXcQ?si=abc"))
        assertEquals("dQw4w9WgXcQ", YouTubeLiveDiscoveryService.extractYouTubeVideoId("dQw4w9WgXcQ"))
        assertNull(YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://www.youtube.com/results?search_query=palani+murugan"))
        assertNull(YouTubeLiveDiscoveryService.extractYouTubeVideoId("https://palanimurugan.hrce.tn.gov.in/"))

        val embed = YouTubeLiveDiscoveryService.buildAuthorizedEmbedUrl("dQw4w9WgXcQ")
        assertNotNull(embed)
        assertTrue(embed!!.startsWith("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))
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
    fun `ai model registry enforces valid ThinkingLevels and rate limiter guards session quotas`() {
        val models = AiModelRegistry.allModels
        assertEquals(3, models.size)
        // gemini-4-hydrogen & gemini-3.8-flash must NOT use ThinkingLevel.MINIMAL
        val pro = AiModelRegistry.SCHOLARLY_PRO
        val flash = AiModelRegistry.BALANCED_FLASH
        val lite = AiModelRegistry.SWIFT_LITE
        assertEquals(ThinkingLevel.LOW, pro.thinkingLevel)
        assertEquals(ThinkingLevel.LOW, flash.thinkingLevel)
        assertEquals(ThinkingLevel.MINIMAL, lite.thinkingLevel)

        var fakeClock = 1_000_000L
        val tracker = AiUsageTracker(maxPerMinute = 2, maxPerSession = 5, clockMs = { fakeClock })
        assertNull(tracker.checkAndRecordRequest(100))
        assertNull(tracker.checkAndRecordRequest(100))
        val rateLimited = tracker.checkAndRecordRequest(100)
        assertNotNull("Expected per-minute rate limit error", rateLimited)

        // Advance past 60s window
        fakeClock += 65_000L
        assertNull(tracker.checkAndRecordRequest(100))
        tracker.recordResponseChars(400)
        val snap = tracker.snapshot(pro.label)
        assertEquals(3, snap.queriesUsed)
        assertTrue(snap.estimatedTokens > 100)
    }

    @Test
    fun `billing gateway provides 5 transparent plans, server-verified restore, cancel, and failure recovery`() {
        val gateway = SandboxBillingGateway()
        assertFalse(gateway.isLiveBillingConfigured)
        assertEquals(5, gateway.availablePlans.size)

        // Paid plan refuses fake payment without Play Billing credentials
        val paidAttempt = gateway.requestTierChange(SubscriptionTier.ANNUAL)
        assertTrue(paidAttempt.isError)
        assertFalse(paidAttempt.serverReceiptVerified)
        assertEquals(SubscriptionTier.FREE, paidAttempt.targetTier)

        // Sandbox preview succeeds honestly
        val sandbox = gateway.requestTierChange(SubscriptionTier.SANDBOX_PREMIUM)
        assertFalse(sandbox.isError)
        assertTrue(sandbox.isSandbox)
        assertEquals(SubscriptionTier.SANDBOX_PREMIUM, sandbox.targetTier)

        // Restore with verified server entitlement restores plan
        val restored = gateway.restorePurchases(
            listOf(
                ServerSubscriptionEntitlement(
                    id = "sub_1",
                    planId = SubscriptionTier.FAMILY.name,
                    status = "ACTIVE",
                    provider = "GOOGLE_PLAY",
                    verifiedServerSide = true
                )
            )
        )
        assertTrue(restored.serverReceiptVerified)
        assertEquals(SubscriptionTier.FAMILY, restored.targetTier)

        // Payment failure recovery leaves user safely on FREE
        val failed = gateway.simulatePaymentFailure(SubscriptionTier.MONTHLY)
        assertTrue(failed.isError)
        assertEquals(SubscriptionTier.FREE, failed.targetTier)

        // Cancel returns FREE
        assertEquals(SubscriptionTier.FREE, gateway.cancelSubscription().targetTier)
    }

    @Test
    fun `temple3d html asset implements Cook-Torrance PBR shaders, procedural normals, twin doors, and strict GLSL ES 1_00`() {
        val candidates = listOf(
            File("src/main/assets/temple3d.html"),
            File("app/src/main/assets/temple3d.html")
        )
        val htmlFile = candidates.firstOrNull { it.exists() }
        assertNotNull("temple3d.html asset must exist", htmlFile)
        val html = htmlFile!!.readText()

        assertTrue("Expected Cook-Torrance GGX shader", html.contains("D_GGX") && html.contains("G_SchlickGGX"))
        assertTrue("Expected procedural normal map generator", html.contains("createProceduralPBRTextures"))
        assertTrue("Expected sculpted lathe geometry", html.contains("addLathe"))
        assertTrue("Expected twin sanctum door animation API", html.contains("toggleDoors"))
        assertTrue("Expected environment switcher API", html.contains("setEnvironment"))
        assertTrue("Expected walk locomotion API", html.contains("stepForward"))
        assertFalse("GLSL ES 1.00 forbids mat3(uModel) constructor", html.contains("mat3(uModel)"))
    }

    @Test
    fun `viewmodel mergedLiveChannels converts verified admin YouTube ID into nocookie embed and blocks search URLs`() {
        val vm = MuruganViewModel(
            repository = null,
            currentUserId = "test_u",
            initialDisplayName = "Devotee",
            isGuestMode = true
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
        val merged = vm.mergedLiveChannels(adminPublished)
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
        vm.toggleTempleAlert("palani_live")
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
        assertTrue(updatedProfile.subscribedAlertTempleIds.contains("palani_live"))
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
}
