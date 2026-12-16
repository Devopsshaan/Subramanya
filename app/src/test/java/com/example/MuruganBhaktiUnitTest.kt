package com.example

import com.example.data.AppLanguage
import com.example.data.CinemaFormat
import com.example.data.HinduKnowledgeCorpus
import com.example.data.MuruganCatalog
import com.example.data.SandboxBillingGateway
import com.example.data.StreamAvailabilityStatus
import com.example.data.SubscriptionTier
import com.example.viewmodel.DataUiState
import com.example.viewmodel.MuruganViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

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
            assertFalse(
                "Forbidden search query URL found in ${ch.id}",
                ch.officialChannelUrl.contains("results?search_query")
            )
            assertFalse(
                "Forbidden search query URL found in embedUrl of ${ch.id}",
                ch.embedUrl.contains("results?search_query")
            )
        }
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
    fun `hindu knowledge corpus RAG retriever returns relevant verified passages`() {
        val pranavaHits = HinduKnowledgeCorpus.retrieveRelevantPassages("Swamimalai Pranava Om Shiva guru")
        assertTrue(pranavaHits.isNotEmpty())
        assertTrue(pranavaHits.any { it.id == "rag_pranava_swamimalai" })

        val gitaHits = HinduKnowledgeCorpus.retrieveRelevantPassages("Bhagavad Gita Skanda army commander")
        assertTrue(gitaHits.isNotEmpty())
        assertTrue(gitaHits.any { it.id == "rag_bhagavad_gita" })

        val bhujangamHits = HinduKnowledgeCorpus.retrieveRelevantPassages("Adi Shankaracharya Subramanya Bhujangam Tiruchendur")
        assertTrue(bhujangamHits.isNotEmpty())
        assertTrue(bhujangamHits.any { it.id == "rag_bhujangam" })

        val block = HinduKnowledgeCorpus.formatGroundingBlock(pranavaHits)
        assertTrue(block.contains("VERIFIED HINDU KNOWLEDGE CONTEXT"))
    }

    @Test
    fun `sandbox billing gateway transparently discloses non-production billing status`() {
        val gateway = SandboxBillingGateway()
        assertFalse(gateway.isLiveBillingConfigured)
        val result = gateway.requestTierChange(SubscriptionTier.SANDBOX_PREMIUM)
        assertTrue(result.isSandbox)
        assertEquals(SubscriptionTier.SANDBOX_PREMIUM, result.targetTier)
        assertFalse(result.serverReceiptVerified)
        assertTrue(result.summaryMessage.contains("sandbox", ignoreCase = true))
    }

    @Test
    fun `guest mode viewmodel supports japa, privacy toggles, seva drafts, and data clearing without Firestore`() = runTest {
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
        advanceUntilIdle()

        vm.incrementJapa()
        advanceUntilIdle()
        val afterJapa = (vm.profileState.value as DataUiState.Success).data
        assertEquals(1L, afterJapa.japaTodayCount)
        assertEquals(1L, afterJapa.japaCountTotal)

        vm.setLanguage(AppLanguage.TAMIL)
        vm.setPersonalizationEnabled(false)
        vm.setReducedMotionEnabled(true)
        advanceUntilIdle()
        val updatedProfile = (vm.profileState.value as DataUiState.Success).data
        assertEquals(AppLanguage.TAMIL.name, updatedProfile.preferredLanguage)
        assertFalse(updatedProfile.personalizationEnabled)
        assertTrue(updatedProfile.reducedMotionEnabled)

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

        val bookings = (vm.bookingRequestsState.value as DataUiState.Success).data
        assertEquals(1, bookings.size)
        assertEquals("DRAFT_PENDING_PORTAL", bookings.first().status)

        val journal = (vm.journalState.value as DataUiState.Success).data
        assertEquals(1, journal.size)

        vm.deleteAllMyData()
        advanceUntilIdle()

        val clearedProfile = (vm.profileState.value as DataUiState.Success).data
        assertEquals(0L, clearedProfile.japaCountTotal)
        assertTrue((vm.journalState.value as DataUiState.Success).data.isEmpty())
        assertTrue((vm.bookingRequestsState.value as DataUiState.Success).data.isEmpty())
    }

    @Test
    fun `enum deserializers fall back safely on schema drift`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromRaw("UNKNOWN_LANG"))
        assertEquals(AppLanguage.TAMIL, AppLanguage.fromRaw("TAMIL"))
        assertEquals(SubscriptionTier.FREE, SubscriptionTier.fromRaw("LEGACY_TIER"))
        assertEquals(SubscriptionTier.SANDBOX_PREMIUM, SubscriptionTier.fromRaw("SANDBOX_PREMIUM"))
    }
}
