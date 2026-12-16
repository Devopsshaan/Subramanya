package com.example.data

data class KnowledgePassage(
    val id: String,
    val scripture: String,
    val tradition: String,
    val topic: String,
    val keywords: List<String>,
    val primarySummary: String,
    val traditionalCommentary: String
)

/**
 * Verified on-device Hindu Knowledge RAG corpus used to ground Firebase AI Logic prompts
 * in authentic primary texts and living traditions without fabricating verse numbers.
 */
object HinduKnowledgeCorpus {

    val passages: List<KnowledgePassage> = listOf(
        KnowledgePassage(
            id = "rag_skanda_birth",
            scripture = "Skanda Purana (Sambhava Kanda) & Kalidasa's Kumarasambhavam",
            tradition = "Puranic & Kaumaram",
            topic = "Birth of Lord Murugan (Shanmukha / Kartikeya)",
            keywords = listOf("birth", "saravana", "shanmukha", "kartikeya", "krittika", "sparks", "shiva", "parvati", "skanda", "origin", "murugan"),
            primarySummary = "Six luminous sparks of consciousness emanated from Lord Shiva's third eye, carried by Agni and Vayu to the Ganga and resting upon six lotuses in Saravana Poigai. Nurtured by the six Krittika maidens, the six infants were united by Goddess Parvati's embrace into six-faced Shanmukha (Skanda).",
            traditionalCommentary = "Kaumaram philosophy interprets the six faces as Jnana (wisdom), Vairagya (detachment), Bala (strength), Kirti (fame), Sri (auspiciousness), and Aishvarya (sovereignty)—guiding seekers across all directions."
        ),
        KnowledgePassage(
            id = "rag_vel_symbolism",
            scripture = "Skanda Purana, Kanda Puranam (Kachiyappa Sivacharyar), & Vel Virutham",
            tradition = "Tamil Kaumaram & Shaiva Siddhanta",
            topic = "Symbolism of the Sakthi Vel",
            keywords = listOf("vel", "spear", "sakthi", "parvati", "thaipusam", "wisdom", "jnana", "soorasamharam", "surapadman", "ego"),
            primarySummary = "Goddess Parvati bestowed the radiant Sakthi Vel upon Lord Murugan to vanquish the asura Surapadman. In Kanda Puranam, the Vel cleaved Surapadman's illusion and transformed him into the peacock (Mayil) vahana and rooster (Seval) banner.",
            traditionalCommentary = "Traditional Tamil teachers explain the Vel's three geometric dimensions: broad (breadth of knowledge), deep (depth of spiritual insight), and sharp (penetrating clarity that cuts through anava/ego)."
        ),
        KnowledgePassage(
            id = "rag_arupadai_veedu",
            scripture = "Tirumurugatruppadai (Sangam Poet Nakkeerar)",
            tradition = "Sangam Tamil & Kaumaram",
            topic = "The Six Sacred Abodes (Arupadai Veedu)",
            keywords = listOf("arupadai", "veedu", "six", "abodes", "palani", "tiruchendur", "thiruparankundram", "swamimalai", "thiruthani", "pazhamudircholai", "nakkeerar", "pilgrimage"),
            primarySummary = "Nakkeerar's classic Sangam poem Tirumurugatruppadai guides devotees to six sacred sites of Lord Murugan: Thiruparankundram, Tiruchendur (Thiru Seeralaivai), Palani (Thiru Avinankudi), Swamimalai (Thiru Eragam), Thiruthani (Kundruthoradal), and Pazhamudircholai.",
            traditionalCommentary = "In subtle yoga and Tamil bhakti commentary, the six abodes are also contemplated as mirroring the six inner chakras along the spiritual ascent toward self-realization."
        ),
        KnowledgePassage(
            id = "rag_kavasam",
            scripture = "Kanda Sashti Kavasam (Devaraya Swamigal, 19th Century)",
            tradition = "Tamil Kaumaram Bhakti",
            topic = "Kanda Sashti Kavasam — Meaning & Practice",
            keywords = listOf("kavasam", "kanda", "sashti", "devaraya", "armor", "chant", "protection", "recite", "fasting"),
            primarySummary = "Composed at Chennimalai by Devaraya Swamigal, Kanda Sashti Kavasam is a protective Tamil hymn (kavasam = spiritual armor) invoking Lord Murugan's radiant Vel to guard every part of the body and steady the mind in devotion.",
            traditionalCommentary = "Devotees recite it daily and especially during the six-day Skanda Sashti fast in the Tamil month of Aippasi, cultivating fearlessness, discipline, and surrender."
        ),
        KnowledgePassage(
            id = "rag_thiruppugazh",
            scripture = "Thiruppugazh (Saint Arunagirinathar, 15th Century)",
            tradition = "Tamil Bhakti & Carnatic Chanda",
            topic = "Thiruppugazh & Saint Arunagirinathar",
            keywords = listOf("thiruppugazh", "arunagirinathar", "muthaitharu", "tiruvannamalai", "rhythm", "chanda", "hymn", "song", "guru"),
            primarySummary = "Saved by Lord Murugan's grace at Tiruvannamalai, Saint Arunagirinathar composed over 1,300 surviving Thiruppugazh hymns set to intricate rhythmic meters (chanda), beginning with 'Muthaitharu paththi thirunagai'.",
            traditionalCommentary = "Thiruppugazh blends musical mastery with ethical humility, teaching that selfless devotion and remembrance of the Guru's feet transcend worldly attachment."
        ),
        KnowledgePassage(
            id = "rag_bhujangam",
            scripture = "Subramanya Bhujangam (Attributed to Adi Shankaracharya)",
            tradition = "Advaita Vedanta & Kaumaram",
            topic = "Subramanya Bhujangam composed at Tiruchendur",
            keywords = listOf("bhujangam", "shankara", "shankaracharya", "tiruchendur", "sanskrit", "stotra", "advaita", "vibhuti"),
            primarySummary = "Composed in the undulating Bhujangaprayata meter at the seashore shrine of Tiruchendur, Subramanya Bhujangam praises Lord Subramanya as both the compassionate personal deity and the non-dual Supreme Reality.",
            traditionalCommentary = "The opening verse humbly states 'Sada balarupapi vighnadri hantri'—though ever youthful in form, Lord Guha effortlessly shatters mountain-like obstacles for sincere seekers."
        ),
        KnowledgePassage(
            id = "rag_pranava_swamimalai",
            scripture = "Skanda Purana & Swamimalai Sthala Purana",
            tradition = "Kaumaram & Shaiva",
            topic = "Murugan as Swaminatha (Expounder of Om)",
            keywords = listOf("om", "pranava", "swamimalai", "swaminatha", "guru", "shiva", "brahma", "mantra", "jnana"),
            primarySummary = "At Swamimalai, young Murugan—addressed affectionately as Swaminatha ('Lord of His own Lord')—expounded the inner meaning of the primordial Pranava mantra 'Om' to Lord Shiva, who listened humbly as a disciple.",
            traditionalCommentary = "This episode symbolizes that spiritual wisdom does not depend on age or status; genuine humility opens the heart to supreme knowledge."
        ),
        KnowledgePassage(
            id = "rag_bhagavad_gita",
            scripture = "Bhagavad Gita (Mahabharata, Bhishma Parva)",
            tradition = "Vedanta & Pan-Hindu Scripture",
            topic = "Karma Yoga, Bhakti Yoga, Jnana Yoga & Skanda Reference",
            keywords = listOf("gita", "bhagavad", "krishna", "arjuna", "dharma", "karma", "yoga", "bhakti", "senaninam", "skanda"),
            primarySummary = "In the Bhagavad Gita's Vibhuti Yoga (Chapter 10), Sri Krishna declares 'Senaninam aham Skandah'—'Among commanders of celestial forces, I am Skanda.' Across its eighteen chapters, the Gita harmonizes selfless action (Karma Yoga), loving devotion (Bhakti Yoga), and wisdom (Jnana Yoga).",
            traditionalCommentary = "Acharyas across Advaita, Vishishtadvaita, and Dvaita traditions emphasize performing one's duty (svadharma) without selfish anxiety for fruits while resting the mind in the Divine."
        ),
        KnowledgePassage(
            id = "rag_ramayana_mahabharata",
            scripture = "Valmiki Ramayana & Vyasa Mahabharata",
            tradition = "Itihasa (Sacred Epics)",
            topic = "Dharma, Courage, & Devotion in the Itihasas",
            keywords = listOf("ramayana", "mahabharata", "rama", "sita", "hanuman", "vyasa", "valmiki", "itihasa", "epic", "dharma"),
            primarySummary = "The Ramayana and Mahabharata illustrate lived dharma through human relationships, ethical dilemmas, loyalty, and surrender. Valmiki's Bala Kanda also recounts the sacred birth of Kartikeya (Kumara) via Sage Vishwamitra.",
            traditionalCommentary = "Classical commentators treat the Itihasas as 'fifth Veda'—making subtle Upanishadic truths accessible through narrative, family values, and moral reflection."
        ),
        KnowledgePassage(
            id = "rag_festivals_panchangam",
            scripture = "Agamic Temple Calendar & Regional Panchangam Traditions",
            tradition = "South Indian & Pan-Hindu Observances",
            topic = "Thaipusam, Skanda Sashti, Vaikasi Visakam, Panguni Uthiram, Karthigai",
            keywords = listOf("festival", "thaipusam", "sashti", "vaikasi", "visakam", "panguni", "uthiram", "karthigai", "aadi", "krithigai", "panchangam", "fast", "vrat"),
            primarySummary = "Major Murugan observances follow lunar tithis and nakshatras: Thaipusam (Thai Pusam), Panguni Uthiram, Vaikasi Visakam (Murugan Jayanti), Aadi Krithigai, Skanda Sashti (Aippasi Shukla Sashti), and Karthigai Deepam.",
            traditionalCommentary = "Exact Gregorian dates vary slightly between Vakyam and Thirukanitha Panchangams and across global time zones; devotees should confirm local temple schedules."
        ),
        KnowledgePassage(
            id = "rag_shadakshara_japa",
            scripture = "Kaumaram Agamas & Upanishadic Mantra Tradition",
            tradition = "Daily Sadhana & Meditation",
            topic = "Om Saravana Bhava (Shadakshara) & 108 Japa",
            keywords = listOf("japa", "108", "mantra", "saravana", "bhava", "meditation", "sadhana", "puja", "aarti", "lamp", "diya"),
            primarySummary = "The six-syllabled Shadakshara mantra 'Sa-Ra-Va-Na-Bha-Va' invokes the six-fold grace of Lord Murugan. Repeating a mantra 108 times with steady breath and devotion anchors attention during daily puja or sandhya lamp-lighting.",
            traditionalCommentary = "Across Hindu contemplative traditions, japa begins audibly (vaikhari), softens to a whisper (upamshu), and matures into quiet mental remembrance (manasika)."
        ),
        KnowledgePassage(
            id = "rag_valli_deivanai",
            scripture = "Kanda Puranam & Tamil Kurinji Tinai Tradition",
            tradition = "Tamil Kaumaram Symbolism",
            topic = "Valli and Deivanai — Iccha Shakti & Kriya Shakti",
            keywords = listOf("valli", "deivanai", "devasena", "iccha", "kriya", "jnana", "consorts", "wedding", "thirukalyanam", "kurinji"),
            primarySummary = "Lord Murugan is traditionally depicted between Valli (raised among the forest Kuravar community) and Deivanai (celestial daughter of Indra). Together with Murugan's Vel, they embody the threefold divine powers.",
            traditionalCommentary = "Shaiva Siddhanta interprets Valli as Iccha Shakti (power of heartfelt longing and devotion), Deivanai as Kriya Shakti (power of righteous action), and the Vel as Jnana Shakti (power of pure wisdom)."
        )
    )

    fun retrieveRelevantPassages(query: String, maxResults: Int = 3): List<KnowledgePassage> {
        val tokens = query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 }
            .toSet()

        if (tokens.isEmpty()) {
            return passages.take(maxResults)
        }

        val scored = passages.map { passage ->
            var score = 0
            for (token in tokens) {
                if (passage.keywords.any { kw -> kw.contains(token) || token.contains(kw) }) {
                    score += 4
                }
                if (passage.topic.lowercase().contains(token)) score += 3
                if (passage.scripture.lowercase().contains(token)) score += 2
                if (passage.primarySummary.lowercase().contains(token)) score += 1
            }
            passage to score
        }

        val matches = scored
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(maxResults)
            .map { it.first }

        return if (matches.isNotEmpty()) matches else passages.take(2)
    }

    fun formatGroundingBlock(passages: List<KnowledgePassage>): String {
        if (passages.isEmpty()) return ""
        return buildString {
            appendLine("=== VERIFIED HINDU KNOWLEDGE CONTEXT (Use for grounding; never fabricate verse numbers) ===")
            passages.forEachIndexed { index, item ->
                appendLine("[${index + 1}] Source: ${item.scripture} (${item.tradition})")
                appendLine("Topic: ${item.topic}")
                appendLine("Primary Summary: ${item.primarySummary}")
                appendLine("Traditional Commentary: ${item.traditionalCommentary}")
                appendLine()
            }
            appendLine("=== END CONTEXT ===")
        }
    }
}
