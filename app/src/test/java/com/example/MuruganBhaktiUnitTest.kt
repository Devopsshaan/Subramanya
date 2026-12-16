package com.example

import com.example.data.AppLanguage
import com.example.data.MuruganCatalog
import com.example.data.StreamAvailabilityStatus
import com.example.data.SubscriptionTier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MuruganBhaktiUnitTest {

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
            assertTrue(abode.history.isNotBlank())
            assertTrue(abode.architecture.isNotBlank())
        }
    }

    @Test
    fun `kavasam and thiruppugazh verses provide authentic tamil text and all 6 language meanings`() {
        assertTrue(MuruganCatalog.scriptureVerses.size >= 6)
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
    fun `live darshan channels include honest status and official urls without fake live streams`() {
        val channels = MuruganCatalog.liveDarshanChannels
        assertTrue(channels.size >= 8)
        assertTrue(channels.any { it.status == StreamAvailabilityStatus.OFFLINE })
        assertTrue(channels.any { it.status == StreamAvailabilityStatus.OFFICIAL_CHANNEL })
        channels.forEach { ch ->
            assertTrue(ch.officialWebsiteUrl.startsWith("https://"))
            assertTrue(ch.officialChannelUrl.startsWith("https://"))
        }
    }

    @Test
    fun `enum deserializers fall back safely on schema drift`() {
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromRaw("UNKNOWN_LANG"))
        assertEquals(AppLanguage.TAMIL, AppLanguage.fromRaw("TAMIL"))
        assertEquals(SubscriptionTier.FREE, SubscriptionTier.fromRaw("LEGACY_TIER"))
        assertEquals(SubscriptionTier.SANDBOX_PREMIUM, SubscriptionTier.fromRaw("SANDBOX_PREMIUM"))
    }
}
