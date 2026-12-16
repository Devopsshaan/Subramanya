package com.example.data

import com.example.R

object MuruganCatalog {

    val dailyMantra = DevotionalAudioTrack(
        id = "mantra_shadakshara",
        title = "Om Saravana Bhava",
        category = "Murugan Mantras",
        durationLabel = "108 Japa · Sacred Shadakshara",
        chantText = "Om Saravana Bhava. Om Subramanyaya Namah. Vetri Vel Muruganukku Arohara.",
        droneFrequencyHz = 130.81,
        description = "The six-syllabled Shadakshara mantra of Lord Subramanya Swamy, representing the six sacred faces (Shanmukha) that bestow wisdom, courage, and inner clarity.",
        sourceNote = "Traditional Vedic & Kaumaram mantra · Synthesized Tanpura & TTS recitation"
    )

    val arupadaiVeedu: List<TempleAbode> = listOf(
        TempleAbode(
            id = "thiruparankundram",
            orderNumber = 1,
            name = "Thiruparankundram",
            tamilName = "திருப்பரங்குன்றம்",
            location = "Madurai, Tamil Nadu",
            district = "Madurai",
            deityForm = "Subramanya Swamy with Deivanai",
            tagline = "First Abode · Sacred Rock-Cut Cave Temple of the Divine Wedding",
            history = "Celebrated in Sangam Tamil literature including Nakkeerar's Tirumurugatruppadai, Thiruparankundram marks the sacred hill where Lord Murugan wedded Deivanai, daughter of Indra, after vanquishing the asura Surapadman.",
            architecture = "Carved directly into living granite rock during the Pandya era (6th–8th century CE) with subsequent Nayaka pillared mandapams, seven-tiered Rajagopuram, and sanctums for Shiva, Vishnu, Durga, and Vinayaka alongside Murugan.",
            significance = "Represents the element of Earth (Prithvi) and the triumph of dharma culminating in auspicious harmony.",
            majorFestivals = listOf("Panguni Uthiram", "Skanda Sashti", "Vaikasi Visakam", "Karthigai Deepam"),
            travelInfo = "8 km southwest of Madurai Junction and Madurai Airport; frequent city buses and temple shuttle access.",
            latitude = 9.8763,
            longitude = 78.0714,
            officialWebsiteUrl = "https://hrce.tn.gov.in",
            officialBookingUrl = "https://hrce.tn.gov.in",
            bookingDisclosure = "Official archana and darshan tickets are managed exclusively via the Tamil Nadu HR&CE portal.",
            imageRes = R.drawable.img_hero_murugan_temple_1797411539352
        ),
        TempleAbode(
            id = "tiruchendur",
            orderNumber = 2,
            name = "Tiruchendur",
            tamilName = "திருச்செந்தூர்",
            location = "Thoothukudi Coast, Tamil Nadu",
            district = "Thoothukudi",
            deityForm = "Senthil Andavar (Jayanthinathar)",
            tagline = "Second Abode · Seashore Sanctum of Soorasamharam Victory",
            history = "The only Arupadai Veedu situated directly on the Bay of Bengal shore, Tiruchendur is revered as the sacred site where Lord Murugan worshipped Lord Shiva after defeating Surapadman in the cosmic battle of Soorasamharam.",
            architecture = "Features a monumental nine-story 137-foot west-facing Rajagopuram rising above coastal sandstone, the sacred Nazhi Kinaru freshwater spring steps away from the sea, and deep vaulted granite corridors.",
            significance = "Adi Shankaracharya composed the sublime Subramanya Bhujangam here. Represents the element of Water and spiritual victory over ego.",
            majorFestivals = listOf("Skanda Sashti & Soorasamharam", "Masi Magam", "Avani Thiruvizha", "Thaipusam"),
            travelInfo = "Connected by rail to Tiruchendur Station; 40 km from Thoothukudi Airport and 55 km from Tirunelveli.",
            latitude = 8.4961,
            longitude = 78.1297,
            officialWebsiteUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            officialBookingUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            bookingDisclosure = "Opens the official Arulmigu Subramaniya Swamy Temple Tiruchendur HR&CE website for authorized seva info.",
            imageRes = R.drawable.tiruchendur_seashore_gopuram_1797415740113
        ),
        TempleAbode(
            id = "palani",
            orderNumber = 3,
            name = "Palani",
            tamilName = "பழனி",
            location = "Sivagiri Hill, Dindigul, Tamil Nadu",
            district = "Dindigul",
            deityForm = "Dhandayuthapani Swamy",
            tagline = "Third Abode · Hilltop Shrine of Renunciation & Navapashanam",
            history = "Known as Thiru Avinankudi and Sivagiri, Palani is where young Murugan chose the path of ascetic wisdom after the divine mango episode, standing with only a staff (danda) as Dhandayuthapani. Sage Bogar consecrated the sacred Navapashanam murti.",
            architecture = "Perched atop a 150-meter granite hill accessed by 693 stone steps, heritage winch rail, or rope car, crowned by a gleaming golden vimana and Chera-Pandya carved stone mandapams.",
            significance = "Teaches detachment (vairagya) and inner wisdom—'Pazham Nee' (You Yourself are the fruit of wisdom). Famous for Panchamirtham prasadam.",
            majorFestivals = listOf("Thaipusam", "Panguni Uthiram", "Vaikasi Visakam", "Skanda Sashti"),
            travelInfo = "Palani Railway Station is 2 km from hill base; 105 km from Coimbatore Airport and 115 km from Madurai.",
            latitude = 10.4391,
            longitude = 77.5205,
            officialWebsiteUrl = "https://palanimurugan.hrce.tn.gov.in",
            officialBookingUrl = "https://palanimurugan.hrce.tn.gov.in",
            bookingDisclosure = "Authorized darshan, winch, and rope car bookings are handled strictly through the official Palani HR&CE portal.",
            imageRes = R.drawable.img_arupadai_palani_1797411543242
        ),
        TempleAbode(
            id = "swamimalai",
            orderNumber = 4,
            name = "Swamimalai",
            tamilName = "சுவாமிமலை",
            location = "Kumbakonam, Thanjavur, Tamil Nadu",
            district = "Thanjavur",
            deityForm = "Swaminatha Swamy (Guru)",
            tagline = "Fourth Abode · Seat of the Pranava Mantra 'Om'",
            history = "Here, child Murugan assumed the seat of the supreme preceptor (Swaminatha) and expounded the esoteric meaning of the primordial Pranava mantra 'Om' to His own father, Lord Shiva.",
            architecture = "Built upon a 60-foot artificial stone hillock (Kattu Malai) ascended via 60 granite steps named after the 60 Tamil calendar years, reflecting Chola architectural proportions and serene Kaveri delta surroundings.",
            significance = "Honors Murugan as Jnana Pandita—the embodiment of supreme spiritual knowledge and Guru grace.",
            majorFestivals = listOf("Chithirai Tamil New Year", "Skanda Sashti", "Thaipusam", "Karthigai"),
            travelInfo = "7 km west of Kumbakonam along the Kaveri riverbanks; 90 km from Tiruchirappalli International Airport.",
            latitude = 10.9585,
            longitude = 79.3262,
            officialWebsiteUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            officialBookingUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            bookingDisclosure = "Official seva schedules and authorized services are published on the Swamimalai HR&CE portal.",
            imageRes = R.drawable.shanmukha_peacock_sanctum_1797415739243
        ),
        TempleAbode(
            id = "thiruthani",
            orderNumber = 5,
            name = "Thiruthani",
            tamilName = "திருத்தணி",
            location = "Tiruvallur, Tamil Nadu",
            district = "Tiruvallur",
            deityForm = "Subramanya Swamy (Thanigai Velan)",
            tagline = "Fifth Abode · Hill of Peace & Tranquility",
            history = "After the cosmic battle at Tiruchendur, Lord Murugan rested upon Thanigai hill, where His righteous anger subsided into profound peace (thanigai) and where He later united with Valli.",
            architecture = "Crowned by 365 carved granite steps symbolizing the days of the year, encircled by open pillared corridors, silver-plated entrances, and panoramic views of the Eastern Ghats.",
            significance = "Celebrated in Saint Arunagirinathar's Thiruppugazh and Muthuswami Dikshitar's first kriti 'Sri Nathadi Guruguho'.",
            majorFestivals = listOf("Aadi Krithigai", "Padi Thiruvizha (New Year Step Festival)", "Skanda Sashti", "Thaipusam"),
            travelInfo = "85 km west of Chennai on the Chennai–Tirupati highway and rail line; paved ghat road reaches the summit.",
            latitude = 13.1752,
            longitude = 79.6096,
            officialWebsiteUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            officialBookingUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            bookingDisclosure = "Official darshan and puja information is provided directly by the Thiruthani HR&CE administration.",
            imageRes = R.drawable.img_sanctum_vel_darshan_1797411544777
        ),
        TempleAbode(
            id = "pazhamudircholai",
            orderNumber = 6,
            name = "Pazhamudircholai",
            tamilName = "பழமுதிர்சோலை",
            location = "Alagar Hills, Madurai, Tamil Nadu",
            district = "Madurai",
            deityForm = "Solamalai Murugan with Valli & Deivanai",
            tagline = "Sixth Abode · Forest Sanctuary of the Nupura Ganga",
            history = "Nestled in lush forested slopes above Azhagar Kovil, Pazhamudircholai is traditionally associated with the beloved Tamil poet-saint Avvaiyar's encounter with young Murugan beneath a naval (jamun) tree.",
            architecture = "Graceful granite sanctum surrounded by dense woodland groves, cool mountain breezes, and the sacred perennial spring Noopura Gangai (Silambaru) flowing nearby.",
            significance = "Murugan graces devotees here alongside both Valli (Iccha Shakti) and Deivanai (Kriya Shakti), symbolizing the harmony of devotion, wisdom, and action.",
            majorFestivals = listOf("Skanda Sashti", "Panguni Uthiram", "Vaikasi Visakam", "Karthigai Deepam"),
            travelInfo = "25 km northeast of Madurai; temple buses ascend the forested hill road from Azhagar Kovil foothills.",
            latitude = 10.0928,
            longitude = 78.2169,
            officialWebsiteUrl = "https://hrce.tn.gov.in",
            officialBookingUrl = "https://hrce.tn.gov.in",
            bookingDisclosure = "Official pilgrimage and seva details are published through the Tamil Nadu HR&CE department.",
            imageRes = R.drawable.img_devotional_cinema_1797411545272
        )
    )

    // 12 Murugan Temple Darshan Listings — strictly official temple portals & official channels.
    // ZERO YouTube search-query URLs and ZERO fabricated LIVE claims.
    val liveDarshanChannels: List<LiveDarshanChannel> = listOf(
        LiveDarshanChannel(
            id = "stream_palani",
            templeName = "Arulmigu Dhandayuthapani Swamy Temple, Palani",
            category = "Palani",
            location = "Palani, Tamil Nadu",
            description = "Official HR&CE temple portal & authorized festival broadcast schedule for Kala Santhi, Uchikalam, and Sayarakshai.",
            officialWebsiteUrl = "https://palanimurugan.hrce.tn.gov.in",
            officialChannelUrl = "https://palanimurugan.hrce.tn.gov.in",
            embedUrl = "https://palanimurugan.hrce.tn.gov.in",
            recordedArchiveUrl = "https://palanimurugan.hrce.tn.gov.in",
            status = StreamAvailabilityStatus.UPCOMING,
            language = "Tamil",
            dailySchedule = "6:00 AM Viswaroopam · 12:00 PM Uchikalam · 6:00 PM Sayarakshai (IST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_arupadai_palani_1797411543242
        ),
        LiveDarshanChannel(
            id = "stream_tiruchendur",
            templeName = "Arulmigu Subramaniya Swamy Temple, Tiruchendur",
            category = "Tiruchendur",
            location = "Tiruchendur, Tamil Nadu",
            description = "Seashore Arupadai Veedu official HR&CE portal publishing verified Viswaroopam and Skanda Sashti Soorasamharam broadcasts.",
            officialWebsiteUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            officialChannelUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            embedUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            recordedArchiveUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            status = StreamAvailabilityStatus.UPCOMING,
            language = "Tamil",
            dailySchedule = "5:00 AM Viswaroopam · 6:30 PM Deeparadhana (IST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.tiruchendur_seashore_gopuram_1797415740113
        ),
        LiveDarshanChannel(
            id = "stream_thiruparankundram",
            templeName = "Arulmigu Subramaniya Swamy Temple, Thiruparankundram",
            category = "Thiruparankundram",
            location = "Madurai, Tamil Nadu",
            description = "First Arupadai Veedu cave sanctum. Broadcasts occur during major festivals and Karthigai; check official HR&CE announcements.",
            officialWebsiteUrl = "https://hrce.tn.gov.in",
            officialChannelUrl = "https://hrce.tn.gov.in",
            embedUrl = "https://hrce.tn.gov.in",
            recordedArchiveUrl = "https://hrce.tn.gov.in",
            status = StreamAvailabilityStatus.OFFLINE,
            language = "Tamil",
            dailySchedule = "Festival & Karthigai Special Broadcasts (IST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_hero_murugan_temple_1797411539352
        ),
        LiveDarshanChannel(
            id = "stream_swamimalai",
            templeName = "Arulmigu Swaminatha Swamy Temple, Swamimalai",
            category = "Swamimalai",
            location = "Kumbakonam, Tamil Nadu",
            description = "Fourth Arupadai Veedu. Outside festival abhishekam hours, live camera feeds remain offline per temple Agama customs.",
            officialWebsiteUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            officialChannelUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            embedUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            recordedArchiveUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            status = StreamAvailabilityStatus.OFFLINE,
            language = "Tamil",
            dailySchedule = "6:00 AM – 11:30 AM · 4:30 PM – 8:30 PM Temple Hours (IST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.shanmukha_peacock_sanctum_1797415739243
        ),
        LiveDarshanChannel(
            id = "stream_thiruthani",
            templeName = "Arulmigu Subramaniya Swamy Temple, Thiruthani",
            category = "Thiruthani",
            location = "Tiruvallur, Tamil Nadu",
            description = "Fifth Arupadai Veedu hilltop shrine. Official HR&CE portal for Aadi Krithigai and daily puja timings.",
            officialWebsiteUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            officialChannelUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            embedUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            recordedArchiveUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            status = StreamAvailabilityStatus.UPCOMING,
            language = "Tamil / Telugu",
            dailySchedule = "5:45 AM – 9:00 PM Temple Hours · Krithigai Broadcasts",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_sanctum_vel_darshan_1797411544777
        ),
        LiveDarshanChannel(
            id = "stream_pazhamudircholai",
            templeName = "Arulmigu Solaimalai Murugan Temple, Pazhamudircholai",
            category = "Pazhamudircholai",
            location = "Madurai, Tamil Nadu",
            description = "Sixth Arupadai Veedu forest sanctuary. No continuous public sanctum webcam is published; use the official HR&CE directory.",
            officialWebsiteUrl = "https://hrce.tn.gov.in",
            officialChannelUrl = "https://hrce.tn.gov.in",
            embedUrl = "https://hrce.tn.gov.in",
            status = StreamAvailabilityStatus.SOURCE_UNAVAILABLE,
            language = "Tamil",
            dailySchedule = "6:00 AM – 1:00 PM · 4:00 PM – 8:00 PM Darshan Hours (IST)",
            hasRecordings = false,
            thumbnailRes = R.drawable.img_devotional_cinema_1797411545272
        ),
        LiveDarshanChannel(
            id = "stream_kukke",
            templeName = "Kukke Shree Subrahmanya Temple",
            category = "Kukke Subramanya",
            location = "Dakshina Kannada, Karnataka",
            description = "Revered Western Ghats kshetra dedicated to Lord Subrahmanya. Official Karnataka temple portal for schedules and archives.",
            officialWebsiteUrl = "https://kukke.org",
            officialChannelUrl = "https://kukke.org",
            embedUrl = "https://kukke.org",
            recordedArchiveUrl = "https://kukke.org",
            status = StreamAvailabilityStatus.RECORDED,
            language = "Kannada / Tulu",
            dailySchedule = "6:30 AM – 1:30 PM · 3:30 PM – 8:00 PM Temple Hours (IST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.shanmukha_peacock_sanctum_1797415739243
        ),
        LiveDarshanChannel(
            id = "stream_marudhamalai",
            templeName = "Arulmigu Subramaniya Swamy Temple, Marudhamalai",
            category = "Tamil Nadu",
            location = "Coimbatore, Tamil Nadu",
            description = "Revered 'Seventh Abode' hilltop shrine in the Western Ghats, beloved by Coimbatore devotees for Krithigai and Thaipusam.",
            officialWebsiteUrl = "https://marudhamalaimurugan.hrce.tn.gov.in",
            officialChannelUrl = "https://marudhamalaimurugan.hrce.tn.gov.in",
            embedUrl = "https://marudhamalaimurugan.hrce.tn.gov.in",
            status = StreamAvailabilityStatus.OFFLINE,
            language = "Tamil",
            dailySchedule = "6:00 AM – 8:30 PM Temple Hours · Krithigai Special Feeds",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_arupadai_palani_1797411543242
        ),
        LiveDarshanChannel(
            id = "stream_batu_caves",
            templeName = "Sri Subramaniar Swamy Temple, Batu Caves",
            category = "International",
            location = "Selangor, Malaysia",
            description = "Iconic international Murugan pilgrimage landmark renowned for global Thaipusam broadcasts and kavadi processions.",
            officialWebsiteUrl = "https://www.tourism.gov.my",
            officialChannelUrl = "https://www.tourism.gov.my",
            embedUrl = "https://www.tourism.gov.my",
            recordedArchiveUrl = "https://www.tourism.gov.my",
            status = StreamAvailabilityStatus.RECORDED,
            language = "Tamil / English",
            dailySchedule = "Major Festivals & Thaipusam International Broadcasts (MYT)",
            hasRecordings = true,
            thumbnailRes = R.drawable.tiruchendur_seashore_gopuram_1797415740113
        ),
        LiveDarshanChannel(
            id = "stream_nallur",
            templeName = "Nallur Kandaswamy Kovil",
            category = "International",
            location = "Jaffna, Sri Lanka",
            description = "Historic Murugan shrine famed for its 25-day annual Mahotsavam festival, disciplined Agamic worship, and golden chariot procession.",
            officialWebsiteUrl = "https://nallurkanthan.com",
            officialChannelUrl = "https://nallurkanthan.com",
            embedUrl = "https://nallurkanthan.com",
            recordedArchiveUrl = "https://nallurkanthan.com",
            status = StreamAvailabilityStatus.RECORDED,
            language = "Tamil",
            dailySchedule = "Daily 5:00 AM – 6:45 PM · Annual Mahotsavam Broadcasts (SLST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_hero_murugan_temple_1797411539352
        ),
        LiveDarshanChannel(
            id = "stream_sydney",
            templeName = "Sydney Murugan Temple",
            category = "International",
            location = "Mays Hill, Sydney, Australia",
            description = "Saiva Manram's revered Murugan sanctuary serving the Australian Tamil and Hindu community with weekly Abhishekam schedules.",
            officialWebsiteUrl = "https://www.sydneymurugan.org.au",
            officialChannelUrl = "https://www.sydneymurugan.org.au",
            embedUrl = "https://www.sydneymurugan.org.au",
            recordedArchiveUrl = "https://www.sydneymurugan.org.au",
            status = StreamAvailabilityStatus.UPCOMING,
            language = "Tamil / English",
            dailySchedule = "Daily 7:30 AM – 8:30 PM · Friday Abhishekam (AEST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_sanctum_vel_darshan_1797411544777
        ),
        LiveDarshanChannel(
            id = "stream_london_highgate",
            templeName = "Highgate Hill Murugan Temple",
            category = "International",
            location = "Archway, London, United Kingdom",
            description = "Britannia Hindu (Shiva) Temple Trust's beloved Murugan sanctum in London hosting Skanda Sashti, Thaipusam, and daily poojas.",
            officialWebsiteUrl = "https://www.highgatehillmurugan.org",
            officialChannelUrl = "https://www.highgatehillmurugan.org",
            embedUrl = "https://www.highgatehillmurugan.org",
            recordedArchiveUrl = "https://www.highgatehillmurugan.org",
            status = StreamAvailabilityStatus.OFFLINE,
            language = "Tamil / English",
            dailySchedule = "Daily 8:00 AM – 8:30 PM · Festival Webcasts (GMT/BST)",
            hasRecordings = true,
            thumbnailRes = R.drawable.img_devotional_cinema_1797411545272
        )
    )

    // Authentic classical public-domain verses: Kanda Sashti Kavasam, Thiruppugazh,
    // Subramanya Bhujangam (Adi Shankaracharya), and Tirumurugatruppadai (Sangam Poet Nakkeerar).
    val scriptureVerses: List<ScriptureVerse> = listOf(
        ScriptureVerse(
            id = "ksk_1",
            workTitle = "Kanda Sashti Kavasam",
            author = "Devaraya Swamigal (19th Century · Classical Tamil)",
            verseNumber = 1,
            tamilOriginal = "துதிப்போர்க்கு வல்வினைபோம் துன்பம்போம் நெஞ்சில்\nபதிப்போர்க்குச் செல்வம் பலித்துக் கதித்தோங்கும்\nநிஷ்டையும் கைகூடும் நிமலரருள் கந்தர்\nசஷ்டி கவசம் தனை.",
            transliteration = "Thuthipporkku valvinai-pom thunbam-pom nenjil\nPathipporkku selvam paliththu kathiththongum\nNishtaiyum kaikoodum nimalar-arul Kandhar\nSashti Kavasam thanai.",
            pronunciationGuide = "Thu-thip-pork-ku val-vi-nai pom | thun-bam pom nen-jil | pa-thip-pork-ku sel-vam | nish-tai-yum kai-koo-dum",
            commentary = "Opening benediction (Kaappu): Devaraya Swamigal declares that sincere recitation and heartfelt contemplation of Kanda Sashti Kavasam removes deep karmic burdens, eases sorrow, nurtures true abundance, and steadies meditative focus through the pure grace of Lord Skanda.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "For those who praise Lord Murugan with this sacred armor, heavy karmic afflictions and sorrows depart; for those who enshrine it in their hearts, auspicious prosperity blossoms and steadfast meditation is attained by the pure Lord's grace.",
                AppLanguage.TAMIL to "கந்தர் சஷ்டி கவசத்தைத் துதிப்பவர்களின் கொடிய வினைகளும் துன்பங்களும் நீங்கும்; இதனை நெஞ்சில் பதித்துத் தியானிப்பவர்களுக்குச் செல்வமும், நிஷ்டையும் (தியான நிலையும்) இறைவனின் அருளால் கைகூடும்.",
                AppLanguage.TELUGU to "ఈ కంద షష్ఠి కవచాన్ని భక్తితో స్తుతించేవారి కష్టాలు మరియు కర్మబాధలు తొలగిపోతాయి; హృదయంలో నిలుపుకునేవారికి శుభసంపద మరియు నిశ్చల ధ్యానసిద్ధి సుబ్రహ్మణ్య స్వామి అనుగ్రహంతో లభిస్తాయి.",
                AppLanguage.KANNADA to "ಕಂದ ಷಷ್ಠಿ ಕವಚವನ್ನು ಭಕ್ತಿಯಿಂದ ಪಠಿಸುವವರ ದುಃಖ ಮತ್ತು ಕರ್ಮಬಾಧೆಗಳು ದೂರವಾಗುತ್ತವೆ; ಹೃದಯದಲ್ಲಿ ನೆಲೆಗೊಳಿಸುವವರಿಗೆ ಸಂಪತ್ತು ಮತ್ತು ಏಕಾಗ್ರ ಧ್ಯಾನಸಿದ್ಧಿ ಶ್ರೀ ಸುಬ್ರಹ್ಮಣ್ಯರ ಕೃಪೆಯಿಂದ ಲಭಿಸುತ್ತದೆ.",
                AppLanguage.MALAYALAM to "കന്ദ ഷഷ്ഠി കവചം ഭക്തിയോടെ ജപിക്കുന്നവരുടെ ദുഃഖങ്ങളും കർമ്മദോഷങ്ങളും നീങ്ങുന്നു; ഹൃദയത്തിൽ ധ്യാനിക്കുന്നവർക്ക് ഐശ്വര്യവും ഏകാഗ്രമായ നിഷ്ഠയും ഭഗവാന്റെ അനുഗ്രഹത്താൽ കൈവരുന്നു.",
                AppLanguage.HINDI to "कंद षष्ठी कवच का श्रद्धा से स्तवन करने वालों के कठिन कर्म-दोष और दुःख दूर होते हैं; इसे हृदय में धारण करने वालों को भगवान स्कंद की निर्मल कृपा से समृद्धि और स्थिर ध्यान-निष्ठा प्राप्त होती है।"
            )
        ),
        ScriptureVerse(
            id = "ksk_2",
            workTitle = "Kanda Sashti Kavasam",
            author = "Devaraya Swamigal (19th Century · Classical Tamil)",
            verseNumber = 2,
            tamilOriginal = "அமரர் இடர்தீர அமரம் புரிந்த\nகுமரன் அடிநெஞ்சே குறி.",
            transliteration = "Amarar idar-theera amaram purindha\nKumaran adi-nenje kuri.",
            pronunciationGuide = "A-ma-rar i-dar-thee-ra a-ma-ram pu-rin-dha | Ku-ma-ran a-di nen-je ku-ri",
            commentary = "Kural Venba invocation: The poet addresses his own mind ('nenje'), urging it to focus unwaveringly upon the sacred feet of Lord Kumaran, who waged the dharmic battle to relieve the distress of the celestials.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "O my heart, fix your contemplation upon the lotus feet of Lord Kumaran, who fought the righteous battle to dispel the suffering of the devas.",
                AppLanguage.TAMIL to "தேவர்களின் துன்பத்தைத் தீர்ப்பதற்காகப் போர் புரிந்த குமரக்கடவுளின் திருவடிகளை, என் நெஞ்சமே, நீ உறுதியாகத் தியானிப்பாயாக.",
                AppLanguage.TELUGU to "దేవతల కష్టాలను తొలగించడానికి ధర్మయుద్ధం చేసిన కుమారస్వామి పాదపద్మాలను ఓ మనసా, నిరంతరం ధ్యానించుము.",
                AppLanguage.KANNADA to "ದೇವತೆಗಳ ಸಂಕಷ್ಟವನ್ನು ನೀಗಿಸಲು ಯುದ್ಧ ಮಾಡಿದ ಕುಮಾರಸ್ವಾಮಿಯ ಪಾದಕಮಲಗಳನ್ನು ಓ ಮನಸ್ಸೇ, ಸದಾ ಧ್ಯಾನಿಸು.",
                AppLanguage.MALAYALAM to "ദേവന്മാരുടെ ദുരിതമകറ്റാൻ ധർമ്മയുദ്ധം ചെയ്ത കുമാരസ്വാമിയുടെ തൃപ്പാദങ്ങളെ, ഹേ മനസ്സേ, സദാ ധ്യാനിക്കുക.",
                AppLanguage.HINDI to "हे मेरे मन, देवताओं के संकट दूर करने हेतु धर्मयुद्ध करने वाले भगवान कुमार (मुुरुगन) के पावन चरणों का निरंतर ध्यान कर।"
            )
        ),
        ScriptureVerse(
            id = "ksk_3",
            workTitle = "Kanda Sashti Kavasam",
            author = "Devaraya Swamigal (19th Century · Classical Tamil)",
            verseNumber = 3,
            tamilOriginal = "சஷ்டியை நோக்கச் சரவண பவனார்\nசிஷ்டருக்குதவும் செங்கதிர் வேலோன்\nபாதமிரண்டில் பன்மணிச் சதங்கை\nகீதம் பாடக் கிண்கிணி யாட.",
            transliteration = "Sashtiyai nokka Saravana Bhavanaar\nSishtarukku uthavum sengadhir Velon\nPaadham irandil panmani sadhangai\nGeetham paada kinkini aada.",
            pronunciationGuide = "Sash-ti-yai nok-ka Sa-ra-va-na Bha-va-naar | Sish-ta-ruk-ku u-tha-vum sen-ga-dhir Ve-lon",
            commentary = "Beginning of the Nool (main hymn): On observing the sacred sixth lunar day (Sashti), Lord Saravana Bhava—wielder of the radiant crimson-gold Vel—hastens to protect sincere seekers, His gem-studded anklets chiming melodiously.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "As one observes the sacred Sashti vow, Lord Saravana Bhava—bearer of the radiant crimson Vel who aids the righteous—approaches gracefully while the gem-studded anklets on His two feet ring in sweet musical rhythm.",
                AppLanguage.TAMIL to "சஷ்டி விரதம் நோற்கும் அடியார்களுக்கு அருள்புரிய, செங்கதிர் வேலேந்திய சரவணபவனார், தம் இரு திருவடிகளில் அணிந்த நவமணிச் சதங்கைகளும் கிண்கிணிகளும் இனிய கீதம் இசைக்க எழுந்தருளுகிறார்.",
                AppLanguage.TELUGU to "షష్ఠి వ్రతాన్ని ఆచరించే భక్తులను రక్షించడానికి, ప్రకాశవంతమైన వేల్ ఆయుధాన్ని ధరించిన శరవణభవుడు, రత్నఖచిత నూపురాలు మధురంగా మోగుతుండగా అనుగ్రహించడానికి విచ్చేస్తాడు.",
                AppLanguage.KANNADA to "ಷಷ್ಠಿ ವ್ರತವನ್ನು ಆಚರಿಸುವ ಸಜ್ಜನರಿಗೆ ನೆರವಾಗಲು, ತೇಜೋಮಯ ವೇಲ್ ಧರಿಸಿದ ಶರವಣಭವನು, ತನ್ನ ಎರಡು ಪಾದಗಳಲ್ಲಿನ ರತ್ನದ ಗೆಜ್ಜೆಗಳು ಮಧುರ ನಾದಗೈಯುತ್ತಿರಲು ಆಗಮಿಸುತ್ತಾನೆ.",
                AppLanguage.MALAYALAM to "ഷഷ്ഠി വ്രതം അനുഷ്ഠിക്കുന്ന സജ്ജനങ്ങളെ തുണയ്ക്കാൻ, തേജോമയമായ വേൽ ധരിച്ച ശരവണഭവൻ, ഇരുപാദങ്ങളിലും രത്നച്ചിലങ്കകൾ സംഗീതം പൊഴിച്ചുകൊണ്ട് എഴുന്നള്ളുന്നു.",
                AppLanguage.HINDI to "षष्ठी व्रत का पालन करने वाले साधकों की रक्षा हेतु, दीप्त वेल धारण किए भगवान शरवणभव अपने दोनों चरणों के रत्नजड़ित नूपुरों की मधुर ध्वनि के साथ प्रकट होते हैं।"
            )
        ),
        ScriptureVerse(
            id = "ksk_4",
            workTitle = "Kanda Sashti Kavasam",
            author = "Devaraya Swamigal (19th Century · Classical Tamil)",
            verseNumber = 4,
            tamilOriginal = "மையல் நடஞ்செய் மயில்வாகனனார்\nகையில் வேலால் எனைக்காக்க வென்று\nவந்து வரதரும் மயில்வாகனனார்\nகந்தன் சரணம் கவசம் தனை.",
            transliteration = "Maiyal nadanchey mayil-vaagananaar\nKaiyil velaal enai kaakka vendru\nVandhu vara-tharum mayil-vaagananaar\nKandhan saranam kavasam thanai.",
            pronunciationGuide = "Mai-yal na-dan-chey ma-yil vaa-ga-na-naar | kai-yil ve-laal e-nai kaak-ka ven-dru",
            commentary = "Devotional meditation on Lord Murugan mounted upon the graceful dancing peacock (Mayil Vahanam), seeking the protective shield of His luminous Vel in daily spiritual life.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "Mounted upon His gracefully dancing peacock, the boon-bestowing Lord Kandhan comes swiftly to guard the devotee with the sacred Vel in His hand; His refuge is our spiritual armor.",
                AppLanguage.TAMIL to "அழகாக நடனமாடும் மயில் வாகனத்தில் எழுந்தருளும் வரதராகிய கந்தப்பெருமான், தம் திருக்கரத்திலுள்ள வேலால் எம்மைக் காத்தருள வேண்டும் எனச் சரணடைகிறோம்.",
                AppLanguage.TELUGU to "అందంగా నాట్యం చేసే నెమలి వాహనంపై అధిరోహించి, వరాలిచ్చే స్కందుడు తన చేతిలోని పవిత్ర వేల్‌తో నన్ను రక్షించుగాక అని శరణు వేడుతున్నాము.",
                AppLanguage.KANNADA to "ಸುಂದರವಾಗಿ ನರ್ತಿಸುವ ನವಿಲು ವಾಹನದ ಮೇಲೆ ಬರುವ ವರದಾಯಕ ಸ್ಕಂದನು ತನ್ನ ಕೈಯಲ್ಲಿರುವ ವೇಲ್‌ನಿಂದ ನಮ್ಮನ್ನು ರಕ್ಷಿಸಲಿ ಎಂದು ಶರಣಾಗುತ್ತೇವೆ.",
                AppLanguage.MALAYALAM to "മനോഹരമായി നൃത്തം ചെയ്യുന്ന മയിൽ വാഹനത്തിലേറി വരുന്ന വരദായകനായ കന്ദൻ, തൃക്കയ്യിലെ വേലാൽ ഞങ്ങളെ കാത്തുരക്ഷിക്കണമേ എന്ന് ശരണം പ്രാപിക്കുന്നു.",
                AppLanguage.HINDI to "सुंदर नृत्य करने वाले मयूर वाहन पर विराजमान वरदायक भगवान स्कंद अपने हाथ के दिव्य वेल से हमारी रक्षा करें—हम उन्हीं के कवच की शरण लेते हैं।"
            )
        ),
        ScriptureVerse(
            id = "tp_1",
            workTitle = "Thiruppugazh",
            author = "Saint Arunagirinathar (15th Century · Tiruvannamalai)",
            verseNumber = 1,
            tamilOriginal = "முத்தைத்தரு பத்தித் திருநகை\nஅத்திக்கிறை சத்திச் சரவண\nமுத்திக்கொரு வித்துக் குருபர எனவோதும்.",
            transliteration = "Muthaitharu paththi thirunagai\nAththikkirai saththi saravana\nMuththikkoru viththu gurupara ena-vodhum.",
            pronunciationGuide = "Mu-ththai-tha-ru pa-ththi thi-ru-na-gai | A-ththik-ki-rai sa-ththi sa-ra-va-na | Mu-ththik-ko-ru vi-ththu gu-ru-pa-ra",
            commentary = "The celebrated first Thiruppugazh hymn composed at Tiruvannamalai after Lord Murugan Himself gave the opening word 'Muthaitharu' to Saint Arunagirinathar. Praises Murugan as the consort of Deivanai ('Aththi'—raised by Indra's elephant Airavata), wielder of Shakti's Vel, and the supreme seed of liberation ('Muththikkoru viththu').",
            meanings = mapOf(
                AppLanguage.ENGLISH to "O Lord Saravana, consort of Deivanai of pearl-like radiant smile, wielder of the divine Shakti Vel, Supreme Preceptor (Gurupara) who is the very seed of spiritual liberation (mukti)!",
                AppLanguage.TAMIL to "முத்துப் போன்ற அழகிய புன்னகையை உடைய தெய்வானையின் நாயகனே, சக்தி வேல் ஏந்திய சரவணனே, முக்திக்கு ஒப்பற்ற வித்தாகவும் குருபரனாகவும் விளங்குபவனே!",
                AppLanguage.TELUGU to "ముత్యాల వంటి దివ్య మందహాసం గల దేవసేన నాథుడా, శక్తి వేల్ ధరించిన శరవణభవుడా, మోక్షానికి ఏకైక బీజమైన ఓ గురుపరా!",
                AppLanguage.KANNADA to "ಮುತ್ತಿನಂತಹ ಮಂದಹಾಸವುಳ್ಳ ದೇವಸೇನಾ ನಾಥನೇ, ಶಕ್ತಿ ವೇಲ್ ಧರಿಸಿದ ಶರವಣನೇ, ಮೋಕ್ಷಕ್ಕೆ ಮೂಲಬೀಜವಾದ ಪರಮ ಗುರುಪರನೇ!",
                AppLanguage.MALAYALAM to "മുത്തുപോലുള്ള പുഞ്ചിരിയുള്ള ദേവസേനാ നാഥനേ, ശക്തിവേൽ ധരിച്ച ശരവണനേ, മോക്ഷത്തിന് ഏക ബീജമായി വിളങ്ങുന്ന ഗുരുപരനേ!",
                AppLanguage.HINDI to "मोती-सी दिव्य मुस्कान वाली देवसेना के स्वामी, शक्ति-वेल धारण करने वाले शरवणभव, तथा मोक्ष के अद्वितीय बीज रूप परम गुरुवर को प्रणाम!"
            )
        ),
        ScriptureVerse(
            id = "tp_2",
            workTitle = "Thiruppugazh",
            author = "Saint Arunagirinathar (15th Century · Palani)",
            verseNumber = 2,
            tamilOriginal = "ஏறுமயில் ஏறி விளையாடு முகம் ஒன்றே\nஈசருடன் ஞானமொழி பேசு முகம் ஒன்றே\nகூறுமடி யார்கள் வினை தீர்க்கு முகம் ஒன்றே.",
            transliteration = "Erumayil eri vilaiyaadu mugam ondre\nEesarudan jnana-mozhi pesu mugam ondre\nKoorum adiyaargal vinai theerkku mugam ondre.",
            pronunciationGuide = "E-ru-ma-yil e-ri vi-lai-yaa-du mu-gam on-dre | Ee-sa-ru-dan jnaa-na mo-zhi pe-su mu-gam on-dre",
            commentary = "Iconic meditation from Arunagirinathar's Tiruchendur/Shanmukha praise describing the compassionate grace of each of Lord Shanmukha's six luminous faces.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "One sacred face plays joyfully astride the ascending peacock; one face speaks the supreme wisdom of Pranava to Lord Shiva; one face lovingly dissolves the karmic sorrows of calling devotees.",
                AppLanguage.TAMIL to "மயில் மீதேறித் திருவிளையாடல் புரியும் திருமுகம் ஒன்று; ஈசனுடன் ஞானமொழி பேசும் திருமுகம் ஒன்று; போற்றும் அடியார்களின் வினைகளைத் தீர்க்கும் திருமுகம் ஒன்று.",
                AppLanguage.TELUGU to "నెమలి వాహనంపై లీలగా విహరించే ముఖం ఒకటి; ఈశ్వరునితో జ్ఞానోపదేశం చేసే ముఖం ఒకటి; ప్రార్థించే భక్తుల కర్మబాధలను తొలగించే ముఖం ఒకటి.",
                AppLanguage.KANNADA to "ನವಿಲಿನ ಮೇಲೆ ಏರಿ ಲೀಲೆಗೈಯುವ ಮುಖ ಒಂದು; ಈಶ್ವರನೊಂದಿಗೆ ಜ್ఞಾನದ ಮಾತುಗಳನ್ನಾಡುವ ಮುಖ ಒಂದು; ಭಕ್ತರ ಕರ್ಮದುಃಖಗಳನ್ನು ನೀಗಿಸುವ ಮುಖ ಒಂದು.",
                AppLanguage.MALAYALAM to "മയിലിൻമേലേറി ലീലയാടുന്ന തിരുമുഖം ഒന്ന്; ഈശ്വരനോട് ജ്ഞാനമൊഴി സംസാരിക്കുന്ന തിരുമുഖം ഒന്ന്; ഭക്തരുടെ വിനകൾ തീർക്കുന്ന തിരുമുഖം ഒന്ന്.",
                AppLanguage.HINDI to "एक दिव्य मुख मयूर पर आरूढ़ होकर लीला करता है; एक मुख भगवान शिव के साथ ज्ञान-संवाद करता है; और एक मुख पुकारने वाले भक्तों के कर्म-बंधन हरता है।"
            )
        ),
        ScriptureVerse(
            id = "sb_1",
            workTitle = "Subramanya Bhujangam",
            author = "Adi Shankaracharya (8th Century · Tiruchendur)",
            verseNumber = 1,
            tamilOriginal = "சதா பாலரூபாபி விக்நாத்ரி ஹந்த்ரீ\nமஹாதந்தி வக்த்ராபி பஞ்சாஸ்ய மான்யா\nவிதீந்த்ராதி மிருக்யா கணேசாபிதா மே\nவிதத்தாம் ச்ரியம் காபி கல்யாண மூர்த்தி:\n(सदा बालरूपापि विघ्नाद्रिहन्त्री)",
            transliteration = "Sada balarupapi vighnadri-hantri\nMahadanti-vaktrapi panchasya-manya\nVidhindradi-mrigya Ganesabhidha me\nVidhattam shriyam kapi kalyana-murtih.",
            pronunciationGuide = "Sa-daa baa-la-roo-paa-pi vigh-naa-dri han-tree | Ma-haa-dan-ti vak-traa-pi pan-chaa-sya maan-yaa",
            commentary = "Opening Mangala sloka of Adi Shankaracharya's Subramanya Bhujangam composed at Tiruchendur seashore, reverently invoking Lord Ganesha—elder brother of Murugan—before praising Lord Shanmukha.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "May that auspicious form known as Ganesha—ever youthful yet shattering mountain-like obstacles, elephant-faced yet honored even by five-faced Shiva, sought by Brahma and Indra—bestow supreme grace upon me.",
                AppLanguage.TAMIL to "என்றும் பாலவடிவம் கொண்டிருந்தாலும் மலைபோன்ற தடைகளைத் தகர்க்கும் விநாயகப் பெருமானின் மங்கள திருவுருவம், எனக்கு எல்லா நலன்களையும் அருளட்டும்.",
                AppLanguage.TELUGU to "ఎల్లప్పుడూ బాలరూపుడైనప్పటికీ కొండలవంటి విఘ్నాలను హరించే గణేశ మంగళమూర్తి నాకు సకల శుభాలను ప్రసాదించుగాక.",
                AppLanguage.KANNADA to "ಸದಾ ಬಾಲರೂಪನಾಗಿದ್ದರೂ ಪರ್ವತದಂತಹ ವಿಘ್ನಗಳನ್ನು ನಾಶಮಾಡುವ ಶ್ರೀ ಗಣೇಶ ಕಲ್ಯಾಣಮೂರ್ತಿಯು ನನಗೆ ಸಕಲ ಶ್ರೇಯಸ್ಸನ್ನು ನೀಡಲಿ.",
                AppLanguage.MALAYALAM to "എന്നും ബാലരൂപനാണെങ്കിലും പർവ്വതസമാനമായ വിഘ്നങ്ങളെ തകർക്കുന്ന ഗണേശ ഭഗവാൻ എനിക്ക് എല്ലാ മംഗളങ്ങളും അരുളട്ടെ.",
                AppLanguage.HINDI to "सदा बालरूप होते हुए भी पर्वत-समान विघ्नों का नाश करने वाले, ब्रह्मा व इन्द्र द्वारा वंदित मंगलमय श्री गणेश मुझे परम कल्याण प्रदान करें।"
            )
        ),
        ScriptureVerse(
            id = "sb_2",
            workTitle = "Subramanya Bhujangam",
            author = "Adi Shankaracharya (8th Century · Tiruchendur)",
            verseNumber = 2,
            tamilOriginal = "ந ஜானாமி சப்தம் ந ஜானாமி சார்த்தம்\nந ஜானாமி பத்யம் ந ஜானாமி கத்யம்\nசிதேகா ஷடாஸ்யா ஹ்ருதி த்யோததே மே\nமுகாந்நிஸ்ஸரந்தே கிரஸ்சாபி சித்ரம்\n(न जानामि शब्दं न जानामि चार्थम्)",
            transliteration = "Na janami shabdam na janami chartham\nNa janami padyam na janami gadyam\nChideka shadasya hridi dyotate me\nMukhan-nissarante girashchapi chitram.",
            pronunciationGuide = "Na jaa-naa-mi shab-dam na jaa-naa-mi chaar-tham | Chi-de-kaa sha-daa-syaa hri-di dyo-ta-te me",
            commentary = "A timeless expression of humility and bhakti: Adi Shankara sings that poetic mastery flows effortlessly not from ego, but from the six-faced radiance of pure consciousness shining within the heart.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "I know neither learned words nor their meanings, neither verse nor prose; yet because the one six-faced Light of pure consciousness shines within my heart, wondrous words of praise pour forth from my lips.",
                AppLanguage.TAMIL to "சொல்லோ பொருளோ செய்யுளோ உரைநடையோ நான் அறியேன்; ஆனால் என் இதயத்தில் ஆறுமுகப் பேரொளி சுடர்விடுவதால், வியக்கத்தக்க துதிமொழிகள் என் வாயிலிருந்து தாமாகவே வெளிப்படுகின்றன.",
                AppLanguage.TELUGU to "నాకు శబ్దం తెలియదు, అర్థం తెలియదు, పద్యమో గద్యమో తెలియదు; కానీ నా హృదయంలో షణ్ముఖ చైతన్యజ్యోతి ప్రకాశిస్తుండగా అద్భుత స్తోత్రవాక్కులు నా నోటినుండి వెలువడుతున్నాయి.",
                AppLanguage.KANNADA to "ನನಗೆ ಶಬ್ದ ತಿಳಿಯದು, ಅರ್ಥ ತಿಳಿಯದು, ಪದ್ಯವೋ ಗದ್ಯವೋ ತಿಳಿಯದು; ಆದರೆ ನನ್ನ ಹೃದಯದಲ್ಲಿ ಷಣ್ಮುಖ ಚೈತನ್ಯಜ್ಯೋತಿ ಪ್ರಕಾಶಿಸುತ್ತಿರುವುದರಿಂದ ಅದ್ಭುತ ಸ್ತುತಿವಚನಗಳು ತಾನಾಗಿಯೇ ಹೊರಹೊಮ್ಮುತ್ತಿವೆ.",
                AppLanguage.MALAYALAM to "എനിക്ക് ശബ്ദമോ അർത്ഥമോ പദ്യമോ ഗദ്യമോ അറിയില്ല; എന്നാൽ എന്റെ ഹൃദയത്തിൽ ഷണ്മുഖ ചൈതന്യജ്യോതി പ്രകാശിക്കുന്നതിനാൽ അത്ഭുതകരമായ സ്തുതിവചനങ്ങൾ എന്റെ നാവിൽ നിന്ന് പ്രവഹിക്കുന്നു.",
                AppLanguage.HINDI to "मैं न शब्द जानता हूँ, न अर्थ, न पद्य और न गद्य; किंतु मेरे हृदय में षडानन चैतन्य ज्योति के प्रकाशित होने से अद्भुत स्तुति-वाणी स्वतः मुख से प्रवाहित हो रही है।"
            )
        ),
        ScriptureVerse(
            id = "tma_1",
            workTitle = "Tirumurugatruppadai",
            author = "Sangam Poet Nakkeerar (Classical Sangam Literature)",
            verseNumber = 1,
            tamilOriginal = "உலகம் உவப்ப வலன்ஏர்பு திரிதரு\nபலர்புகழ் ஞாயிறு கடற்கண் டாஅங்கு\nஓவற இமைக்கும் சேண்விளங்கு அவிரொளி\nஉறுநர்த் தாங்கிய மதன்உடை நோன்தாள்.",
            transliteration = "Ulagam uvappa valan-erpu thiritharu\nPalar-pugazh njayiru kadarkan daangu\nOvara imaikkum sen-vilangu aviroli\nUrunar thaangiya madhan-udai nonthaal.",
            pronunciationGuide = "U-la-gam u-vap-pa va-lan er-pu thi-ri-tha-ru | Pa-lar pu-gazh njaa-yi-ru ka-dar-kan daan-gu",
            commentary = "Opening lines of the famed Sangam guide-poem Tirumurugatruppadai (first work of Pattuppattu). Nakkeerar compares Lord Murugan's boundless radiance to the rising golden sun emerging from the ocean to gladden the entire world.",
            meanings = mapOf(
                AppLanguage.ENGLISH to "Like the widely praised golden sun rising joyfully from the ocean to gladden the world, Lord Murugan shines with ceaseless, far-reaching brilliance, His compassionate strength sustaining all who seek His refuge.",
                AppLanguage.TAMIL to "உலகம் மகிழும்படி கடலிலிருந்து எழுந்து ஒளிவீசும் பலராலும் போற்றப்படும் சூரியனைப் போல, இடைவிடாது சுடர்விடும் பேரொளியுடைய முருகப்பெருமானின் திருவடிகள் தன்னைச் சரணடைந்தோரைக் காத்தருளும்.",
                AppLanguage.TELUGU to "లోకమంతా ఆనందించేలా సముద్రం నుండి ఉదయించే సూర్యునివలె, నిరంతర దివ్యతేజస్సుతో ప్రకాశించే మురుగన్ స్వామి శరణాగతులను ప్రేమతో ఆదుకుంటాడు.",
                AppLanguage.KANNADA to "ಜಗತ್ತೆಲ್ಲ ಸಂತಸಪಡುವಂತೆ ಸಮುದ್ರದಿಂದ ಉದಯಿಸುವ ಸೂರ್ಯನಂತೆ, ನಿರಂತರ ದಿವ್ಯತೇಜಸ್ಸಿನಿಂದ ಬೆಳಗುವ ಮುರುಗನ್ ಸ್ವಾಮಿ ಶರಣಾದ ಭಕ್ತರನ್ನು ಸದಾ ರಕ್ಷಿಸುತ್ತಾನೆ.",
                AppLanguage.MALAYALAM to "ലോകമെങ്ങും ആനന്ദിക്കുമാറ് കടലിൽ നിന്നുദിക്കുന്ന സൂര്യനെപ്പോലെ, അണയാത്ത തേജസ്സോടെ വിളങ്ങുന്ന മുരുകന്റെ തൃപ്പാദങ്ങൾ ശരണാഗതരെ താങ്ങി രക്ഷിക്കുന്നു.",
                AppLanguage.HINDI to "जैसे समस्त संसार को आनंदित करते हुए सूर्य सागर से उदित होता है, वैसे ही अनवरत दिव्य तेज से प्रकाशित भगवान मुरुगन के चरण शरणागत भक्तों को संबल और रक्षा देते हैं।"
            )
        )
    )

    val devotionalAudioTracks: List<DevotionalAudioTrack> = listOf(
        dailyMantra,
        DevotionalAudioTrack(
            id = "audio_kavasam_recite",
            title = "Kanda Sashti Kavasam — Guided Chanting",
            category = "Kanda Sashti Kavasam",
            durationLabel = "Slow Study · Tanpura C#",
            chantText = "Thuthipporkku valvinai pom, thunbam pom nenjil. Pathipporkku selvam paliththu kathiththongum. Sashtiyai nokka Saravana Bhavanaar, sishtarukku uthavum sengadhir Velon.",
            droneFrequencyHz = 138.59,
            description = "Slow, reverent phonetic recitation paired with a resonant synthesized tanpura drone for memorization and daily study.",
            sourceNote = "Public domain classical text · Original synthesized tanpura + Android TTS"
        ),
        DevotionalAudioTrack(
            id = "audio_thiruppugazh",
            title = "Thiruppugazh — Muthaitharu Invocation",
            category = "Thiruppugazh",
            durationLabel = "Chanda Rhythm · Tanpura D",
            chantText = "Muthaitharu paththi thirunagai, aththikkirai saththi saravana, muththikkoru viththu gurupara ena vodhum.",
            droneFrequencyHz = 146.83,
            description = "Arunagirinathar's opening Tiruvannamalai invocation celebrating Lord Murugan as the supreme Guru.",
            sourceNote = "Public domain classical Tamil hymn · Synthesized ambient drone"
        ),
        DevotionalAudioTrack(
            id = "audio_subramanya_gayatri",
            title = "Subramanya Bhujangam & Gayatri",
            category = "Subramanya Bhujangam",
            durationLabel = "Vedic Meditation · Tanpura C",
            chantText = "Om Tatpurushaya Vidmahe, Mahasenaya Dhimahi, Tanno Shanmukha Prachodayat. Sada balarupapi vighnadri hantri.",
            droneFrequencyHz = 130.81,
            description = "Traditional Subramanya Gayatri paired with Adi Shankaracharya's Tiruchendur invocation.",
            sourceNote = "Traditional Vedic Gayatri & public-domain stotra · Synthesized acoustic drone"
        ),
        DevotionalAudioTrack(
            id = "audio_suprabhatam",
            title = "Dawn Temple Bells & Tanpura Meditation",
            category = "Meditation",
            durationLabel = "Continuous Ambient · 432Hz Inspired",
            chantText = "Om Saravana Bhava. May peace, courage, and wisdom illuminate every heart this morning.",
            droneFrequencyHz = 128.0,
            description = "Pure acoustic harmonic tanpura drone for silent dhyana, evening lamp-lighting, or family prayer.",
            sourceNote = "100% original real-time PCM harmonic synthesis"
        ),
        DevotionalAudioTrack(
            id = "audio_sandhya_aarti",
            title = "Sandhya Deeparadhana — Evening Aarti",
            category = "Aarti",
            durationLabel = "Evening Sanctum Bell & Chant",
            chantText = "Vetri Vel Muruganukku Arohara. Gnanapanditha Swamy Thiruvadigale Saranam. Om Saravana Bhava.",
            droneFrequencyHz = 138.59,
            description = "Evening twilight prayer accompaniment with synthesized bronze bell harmonics for home deepam lighting.",
            sourceNote = "Original synthesized temple bell + devotional invocation"
        )
    )

    // Complete 10-collection Devotional Cinema across all 4 formats (Short, Story, Episode, Documentary).
    // Strictly official temple/heritage portals — ZERO search-query URLs.
    val cinemaCatalog: List<CinemaItem> = listOf(
        CinemaItem(
            id = "vid_vel_birth",
            title = "The Six Sparks of Saravana Poigai",
            category = "Birth of Lord Murugan",
            format = CinemaFormat.EPISODE,
            durationLabel = "12 min · Interactive Storyboard",
            synopsis = "From the third eye of Lord Shiva, six radiant sparks travel on the sacred Ganges to the lotus pond Saravana Poigai, nourished by the six Krittika mothers and united by Goddess Parvati as Shanmukha.",
            chapters = listOf(
                "00:00 · The Cosmic Stillness of Kailasa",
                "03:15 · Six Luminous Sparks Upon the Waters",
                "06:40 · The Krittika Maidens of Saravana Poigai",
                "09:50 · Parvati's Embrace — Birth of Skanda"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "In the serene heights of Mount Kailasa, the devas sought refuge from darkness.",
                    "Six sparks of pure consciousness emerged from Shiva's brow to illuminate the cosmos.",
                    "Resting on crimson lotuses in Saravana Poigai, the six infants smiled upon creation.",
                    "United by Goddess Parvati's tender embrace, Lord Shanmukha arose as wisdom incarnate."
                ),
                AppLanguage.TAMIL to listOf(
                    "கைலாய மலையின் அமைதியில் தேவர்கள் இறைவனைச் சரணடைந்தனர்.",
                    "சிவபெருமானின் நெற்றிக்கண்ணிலிருந்து ஆறு ஜோதிப் பொறிகள் தோன்றின.",
                    "சரவணப் பொய்கையில் தாமரை மலர்களில் ஆறு குழந்தைகளாக முருகன் அவதரித்தார்.",
                    "அன்னை பார்வதி அரவணைக்க ஆறுமுகப் பெருமானாக அருள் பொழிந்தார்."
                ),
                AppLanguage.HINDI to listOf(
                    "कैलाश पर्वत की पावन शांति में देवताओं ने भगवान शिव की शरण ली।",
                    "शिव के तृतीय नेत्र से छह दिव्य ज्योति-कण प्रकट हुए।",
                    "शरवण सरोवर के कमलों पर छह दिव्य शिशुओं ने दर्शन दिए।",
                    "माता पार्वती के वात्सल्य आलिंगन से षडानन भगवान कार्तिकेय प्रकट हुए।"
                )
            ),
            referenceUrl = "https://hrce.tn.gov.in",
            posterRes = R.drawable.shanmukha_peacock_sanctum_1797415739243
        ),
        CinemaItem(
            id = "vid_soorasamharam",
            title = "Soorasamharam: The Vel of Wisdom",
            category = "Soorasamharam",
            format = CinemaFormat.DOCUMENTARY,
            durationLabel = "32 min · Sacred Architecture & Myth",
            synopsis = "Explores the symbolic triumph of Jnana Shakti (the sacred Vel bestowed by Goddess Parvati) over ego and illusion along the Tiruchendur seashore, where the defeated asura is transformed into the peacock vahana and rooster banner.",
            chapters = listOf(
                "00:00 · The Bestowal of the Sakthi Vel",
                "08:20 · Journey to Tiruchendur Coast",
                "17:45 · Transformation of Ego into Devotion",
                "26:10 · Skanda Sashti Living Heritage Today"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Goddess Parvati condensed infinite cosmic energy into the radiant Vel of pure wisdom.",
                    "At Tiruchendur's shore, the Vel did not destroy—it transformed ignorance into humble service.",
                    "Thus the peacock became Murugan's mount, and the rooster adorned His victorious flag."
                ),
                AppLanguage.TAMIL to listOf(
                    "அன்னை பராசக்தி தம் முழு ஞான சக்தியையும் திருவேலாக முருகனுக்கு வழங்கினார்.",
                    "திருச்செந்தூர் கடற்கரையில் ஆணவம் அழிந்து மயிலும் சேவலுமாக அருள் பெற்றது."
                )
            ),
            referenceUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            posterRes = R.drawable.tiruchendur_seashore_gopuram_1797415740113
        ),
        CinemaItem(
            id = "vid_valli_deivanai",
            title = "Valli & Deivanai: Iccha & Kriya Shakti",
            category = "Valli & Deivanai",
            format = CinemaFormat.EPISODE,
            durationLabel = "14 min · Spiritual Symbolism",
            synopsis = "Unfolds the beloved Kurinji forest narrative of Valli and the celestial wedding of Deivanai at Thiruparankundram, illuminating how longing (Iccha) and righteous action (Kriya) unite with wisdom (Jnana).",
            chapters = listOf(
                "00:00 · Thiruparankundram Celestial Union",
                "04:30 · The Millet Fields of Vallimalai",
                "09:15 · Harmony of Devotion, Action & Wisdom"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Deivanai embodies disciplined righteous action, while Valli represents heartfelt, fearless love.",
                    "Between them stands Murugan with His Vel—uniting love, action, and wisdom in the seeker's life."
                ),
                AppLanguage.TAMIL to listOf(
                    "இச்சா சக்தியாக வள்ளியும் கிரியா சக்தியாக தெய்வானையும் ஞான சக்தியாக வேலும் விளங்குகின்றன."
                )
            ),
            referenceUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            posterRes = R.drawable.img_hero_murugan_temple_1797411539352
        ),
        CinemaItem(
            id = "vid_six_abodes",
            title = "Pilgrimage of the Six Arupadai Veedu",
            category = "Six Sacred Abodes",
            format = CinemaFormat.DOCUMENTARY,
            durationLabel = "28 min · Temple Heritage Film",
            synopsis = "A sweeping geographical and architectural journey from Madurai's rock-cut Thiruparankundram cave to Tiruchendur's surf, Palani's hilltop steps, Swamimalai's Kaveri banks, Thiruthani's 365 stairs, and Pazhamudircholai's forest spring.",
            chapters = listOf(
                "00:00 · Nakkeerar's Sangam Map",
                "07:40 · Cave, Seashore & Hilltop Sanctums",
                "18:00 · Kaveri Delta to Eastern Ghats",
                "24:10 · Inner Pilgrimage of the Six Chakras"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Six sacred landscapes of Tamil Nadu hold the living memory of Lord Murugan's grace.",
                    "Each ascent of granite steps mirrors an inward step toward clarity and stillness."
                ),
                AppLanguage.TAMIL to listOf(
                    "தமிழகத்தின் ஆறுபடை வீடுகளும் முருகப்பெருமானின் அருள் வரலாற்றை உயிர்ப்புடன் தாங்கி நிற்கின்றன."
                )
            ),
            referenceUrl = "https://palanimurugan.hrce.tn.gov.in",
            posterRes = R.drawable.img_arupadai_palani_1797411543242
        ),
        CinemaItem(
            id = "vid_arunagirinathar",
            title = "Arunagirinathar & The Rhythm of Thiruppugazh",
            category = "Arunagirinathar",
            format = CinemaFormat.STORY,
            durationLabel = "4 min · Saint Biography",
            synopsis = "How a seeker in despair at Tiruvannamalai was caught in grace by Lord Murugan and inspired to compose over 1,300 intricate musical hymns known as Thiruppugazh across temples throughout South India.",
            chapters = listOf(
                "00:00 · The Tower of Tiruvannamalai",
                "01:30 · The Sacred Word 'Muthaitharu'",
                "02:55 · Pilgrimage Across the Six Abodes"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "At the towering gopuram of Tiruvannamalai, divine compassion turned despair into eternal song.",
                    "Touching the saint's tongue with His Vel, Murugan awakened the unmatched meter of Thiruppugazh."
                ),
                AppLanguage.TAMIL to listOf(
                    "திருவண்ணாமலை கோபுரத்தில் அருணகிரிநாதரை ஆட்கொண்ட முருகன் திருப்புகழ் பாட அருளினார்."
                )
            ),
            referenceUrl = "https://hrce.tn.gov.in",
            posterRes = R.drawable.img_devotional_cinema_1797411545272
        ),
        CinemaItem(
            id = "vid_shiva_parvati",
            title = "Swaminatha: When the Child Taught Lord Shiva",
            category = "Shiva & Parvati",
            format = CinemaFormat.STORY,
            durationLabel = "5 min · Sacred Kailasa & Swamimalai",
            synopsis = "Recounts the tender, profound moment at Swamimalai when Lord Shiva sat humbly as a student to hear His beloved child Murugan unveil the secret meaning of the cosmic Pranava 'Om'.",
            chapters = listOf(
                "00:00 · The Sacred Question of Pranava",
                "02:10 · Shiva's Humility as a Seeker",
                "03:45 · Swaminatha — The Eternal Guru"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Seated upon Shiva's shoulders, young Murugan whispered the boundless truth of Om.",
                    "Even the Supreme Lord bowed to wisdom, teaching humanity the grace of humility."
                ),
                AppLanguage.TAMIL to listOf(
                    "தந்தை சிவபெருமானுக்கே பிரணவப் பொருளை உபதேசித்ததால் சுவாமிநாதன் எனப் போற்றப்பட்டார்."
                )
            ),
            referenceUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            posterRes = R.drawable.img_sanctum_vel_darshan_1797411544777
        ),
        CinemaItem(
            id = "vid_saints_avvaiyar",
            title = "Avvaiyar & The Naval Fruit of Pazhamudircholai",
            category = "Saints & Devotees",
            format = CinemaFormat.STORY,
            durationLabel = "4 min · Classic Tamil Wisdom",
            synopsis = "Under a shaded forest jamun tree, a playful shepherd boy asks the venerable poetess Avvaiyar whether she prefers hot fruit or cold fruit—revealing Himself as Lord Murugan and dissolving scholarly pride.",
            chapters = listOf(
                "00:00 · The Weary Poet in the Forest",
                "01:40 · 'Sutta Pazham' — The Riddle of Humility",
                "03:10 · Grace Beyond Mere Erudition"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Asked whether she wanted hot fruit or cold fruit, the learned poetess smiled in sudden awe.",
                    "True wisdom begins the instant we realize how much remains to be learned."
                ),
                AppLanguage.TAMIL to listOf(
                    "சுட்ட பழம் வேண்டுமா சுடாத பழம் வேண்டுமா என்ற கேள்வியால் ஔவையாரின் செருக்கை நீக்கினார் முருகன்."
                )
            ),
            referenceUrl = "https://hrce.tn.gov.in",
            posterRes = R.drawable.img_hero_murugan_temple_1797411539352
        ),
        CinemaItem(
            id = "vid_temple_history_palani",
            title = "Carved in Granite: Palani & Sage Bogar",
            category = "Temple Histories",
            format = CinemaFormat.DOCUMENTARY,
            durationLabel = "24 min · Architecture & Siddha Heritage",
            synopsis = "Chronicles the sacred heritage of Sivagiri Hill, Pandya-Chera granite craftsmanship, the Siddha tradition of Sage Bogar's Navapashanam consecration, and centuries of Kavadi pilgrimage.",
            chapters = listOf(
                "00:00 · Sivagiri Hill & Idumban's Devotion",
                "08:15 · Siddha Tradition & Navapashanam",
                "16:30 · Stone Steps & Golden Vimana"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Every granite step ascending Palani hill carries centuries of quiet footsteps and whispered prayers.",
                    "Standing with only a staff, Dhandayuthapani reminds pilgrims that detachment is true wealth."
                ),
                AppLanguage.TAMIL to listOf(
                    "பழனி மலையின் ஒவ்வொரு படியும் பல நூற்றாண்டு பக்தர்களின் அன்பையும் சரணாகதியையும் தாங்கி நிற்கிறது."
                )
            ),
            referenceUrl = "https://palanimurugan.hrce.tn.gov.in",
            posterRes = R.drawable.img_arupadai_palani_1797411543242,
            premiumOnly = true
        ),
        CinemaItem(
            id = "vid_festival_thaipusam",
            title = "Thaipusam Around the World",
            category = "Festival Documentaries",
            format = CinemaFormat.DOCUMENTARY,
            durationLabel = "30 min · Global Devotional Culture",
            synopsis = "Celebrates the luminous unity of Thaipusam from Palani and Tiruchendur to Malaysia's Batu Caves, Singapore, Jaffna, Sydney, and London—honoring discipline, community feeding (annadanam), and sacred music.",
            chapters = listOf(
                "00:00 · Dawn Bells on Thai Pusam",
                "10:00 · Kavadi & Vel Processions Across Continents",
                "21:00 · Annadanam & Collective Gratitude"
            ),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "Across oceans and time zones, the cry of 'Vetri Vel Muruganukku Arohara' unites generations.",
                    "Thaipusam transforms personal vows into shared compassion and luminous joy."
                ),
                AppLanguage.TAMIL to listOf(
                    "கடல் கடந்தும் உலகெங்கும் 'வெற்றி வேல் முருகனுக்கு அரோகரா' எனும் பக்தி முழக்கம் ஒலிக்கிறது."
                )
            ),
            referenceUrl = "https://www.tourism.gov.my",
            posterRes = R.drawable.tiruchendur_seashore_gopuram_1797415740113,
            premiumOnly = true
        ),
        CinemaItem(
            id = "vid_short_vel_meaning",
            title = "Why Is the Vel Broad, Deep & Sharp?",
            category = "Children's Stories",
            format = CinemaFormat.SHORT,
            durationLabel = "45 sec · Spiritual Short",
            synopsis = "A concise visual reflection for young learners and families on the geometry of Lord Murugan's Vel: wide for breadth of knowledge, deep for depth of understanding, and sharp for penetrating clarity.",
            chapters = listOf("00:00 · Breadth, Depth & Clarity of Mind"),
            subtitleLines = mapOf(
                AppLanguage.ENGLISH to listOf(
                    "The Vel is wide like expansive wisdom, deep like serene insight, and sharp like focused clarity.",
                    "To honor the Vel is to cultivate a calm, fearless, and discerning mind."
                ),
                AppLanguage.TAMIL to listOf(
                    "வேல் போல் அறிவு அகலமாகவும், ஆழமாகவும், கூர்மையாகவும் இருக்க வேண்டும்."
                )
            ),
            referenceUrl = "https://hrce.tn.gov.in",
            posterRes = R.drawable.shanmukha_peacock_sanctum_1797415739243
        )
    )

    val familyRoutines: List<FamilyJourneyRoutine> = listOf(
        FamilyJourneyRoutine(
            id = "fam_evening_deepam",
            title = "10-Minute Family Sandhya Deepam",
            durationMinutes = 10,
            audienceLabel = "Parents, Elders & Children",
            description = "A calm twilight routine bringing every generation together around the home lamp before dinner.",
            steps = listOf(
                "1. Light one brass oil lamp together and ring the sanctum bell three times.",
                "2. Chant 'Om Saravana Bhava' slowly 9 times in unison.",
                "3. Read one verse of Kanda Sashti Kavasam and share its meaning with children.",
                "4. Share one moment of gratitude from the day."
            ),
            closingMantra = "Vetri Vel Muruganukku Arohara"
        ),
        FamilyJourneyRoutine(
            id = "fam_sunday_story",
            title = "Weekend Arupadai Story Circle",
            durationMinutes = 15,
            audienceLabel = "Children & Grandparents",
            description = "Explore one of the six Arupadai Veedu shrines and watch a 4-minute devotional story together.",
            steps = listOf(
                "1. Open one Arupadai Veedu abode in Explore and locate its temple architecture.",
                "2. Watch a Children's Story or Saint Biography in Devotional Cinema.",
                "3. Ask the Hindu Knowledge Assistant one question chosen by the youngest family member.",
                "4. Offer virtual flowers together in the 3D Virtual Temple."
            ),
            closingMantra = "Om Subramanyaya Namah"
        ),
        FamilyJourneyRoutine(
            id = "fam_sashti_vow",
            title = "Skanda Sashti Household Sadhana",
            durationMinutes = 20,
            audienceLabel = "Six-Day Festival Practice",
            description = "Structured daily rhythm for families observing the sacred six days of Skanda Sashti.",
            steps = listOf(
                "1. Morning dawn recitation of Kanda Sashti Kavasam with Tanpura drone.",
                "2. Complete 108 Japa repetitions (shared across family members or individually).",
                "3. Log one heartfelt family reflection in the Devotional Journal.",
                "4. Check official Tiruchendur / Palani festival schedules for evening darshan."
            ),
            closingMantra = "Vel Vel Muruga · Gnanapanditha Swamy Saranam"
        )
    )

    val templeSevaOptions: List<TempleSevaOption> = listOf(
        TempleSevaOption(
            id = "seva_palani_archana",
            templeId = "palani",
            templeName = "Palani Dhandayuthapani Swamy Temple",
            sevaName = "Panchamirtham Abhishekam / Special Darshan",
            timingNote = "Daily Kala Santhi & Uchikalam slots",
            officialPortalUrl = "https://palanimurugan.hrce.tn.gov.in",
            feeDisclosure = "Official HR&CE tariff applies directly on the temple portal. No commission charged by Murugan Bhakti."
        ),
        TempleSevaOption(
            id = "seva_tiruchendur_archana",
            templeId = "tiruchendur",
            templeName = "Tiruchendur Subramaniya Swamy Temple",
            sevaName = "Viswaroopam / Shanmuga Archana",
            timingNote = "Dawn Viswaroopam & Evening Sayarakshai",
            officialPortalUrl = "https://tiruchendurmurugan.hrce.tn.gov.in",
            feeDisclosure = "Completed exclusively on the official Tiruchendur HR&CE website."
        ),
        TempleSevaOption(
            id = "seva_swamimalai_archana",
            templeId = "swamimalai",
            templeName = "Swamimalai Swaminatha Swamy Temple",
            sevaName = "Swaminatha Archana & Abhishekam",
            timingNote = "Morning & Evening Agamic Puja Hours",
            officialPortalUrl = "https://swamimalaimurugan.hrce.tn.gov.in",
            feeDisclosure = "Direct official Swamimalai HR&CE booking — Murugan Bhakti saves your Sankalpam draft only."
        ),
        TempleSevaOption(
            id = "seva_thiruthani_archana",
            templeId = "thiruthani",
            templeName = "Thiruthani Subramaniya Swamy Temple",
            sevaName = "Thanigai Vel Archana / Krithigai Seva",
            timingNote = "Daily 6:00 AM – 8:30 PM",
            officialPortalUrl = "https://thiruthanimurugan.hrce.tn.gov.in",
            feeDisclosure = "Direct official Thiruthani HR&CE portal — never processed through unauthorized brokers."
        ),
        TempleSevaOption(
            id = "seva_kukke_ashlesha",
            templeId = "kukke",
            templeName = "Kukke Shree Subrahmanya Temple",
            sevaName = "Ashlesha Bali / Sarpa Samskara Seva Inquiry",
            timingNote = "Official Karnataka Muzrai Seva Calendar",
            officialPortalUrl = "https://kukke.org",
            feeDisclosure = "Seva confirmation & payment happen solely on kukke.org."
        )
    )

    // Note: Dates follow regional lunar Panchangam (Vakyam / Thirukanitha) and administrator verification;
    // never hardcoded to brittle single-year Gregorian dates.
    val festivalCalendar: List<FestivalEvent> = listOf(
        FestivalEvent(
            id = "fest_thaipusam",
            name = "Thaipusam",
            tamilMonthAndTithi = "Thai Month · Pusam Nakshatra (Pournami)",
            regionalTradition = "Tamil Nadu, Kerala, Malaysia, Singapore, Global Diaspora",
            significance = "Commemorates the sacred day Goddess Parvati bestowed the luminous Sakthi Vel upon Lord Murugan to protect dharma.",
            observanceTips = "Recite Kanda Sashti Kavasam, light a sesame or ghee lamp at dawn, and offer milk or panchamirtham.",
            calendarNote = "Observed on Pusam star in Tamil month Thai (Jan–Feb). Confirm exact regional date via your local Panchangam."
        ),
        FestivalEvent(
            id = "fest_skanda_sashti",
            name = "Skanda Sashti & Soorasamharam",
            tamilMonthAndTithi = "Aippasi Month · Shukla Paksha Prathama to Sashti",
            regionalTradition = "All Six Arupadai Veedu & Worldwide Murugan Temples",
            significance = "Six-day devotional fast culminating in Soorasamharam (triumph of wisdom over ego) and Thirukalyanam the following day.",
            observanceTips = "Six days of mindful simplicity, daily Kanda Sashti Kavasam recitation, and evening temple lamp darshan.",
            calendarNote = "Occurs in Tamil month Aippasi (Oct–Nov) based on Shukla Sashti tithi."
        ),
        FestivalEvent(
            id = "fest_panguni_uthiram",
            name = "Panguni Uthiram",
            tamilMonthAndTithi = "Panguni Month · Uthiram Nakshatra (Full Moon)",
            regionalTradition = "Palani, Thiruparankundram, South Indian Shaiva & Vaishnava Temples",
            significance = "Celebrates the celestial wedding of Lord Murugan and Deivanai alongside auspicious divine unions across Hindu tradition.",
            observanceTips = "Chant Thiruppugazh wedding hymns and offer fresh jasmine or marigold garlands during home puja.",
            calendarNote = "Observed on Uthiram star in Tamil month Panguni (Mar–Apr)."
        ),
        FestivalEvent(
            id = "fest_vaikasi_visakam",
            name = "Vaikasi Visakam",
            tamilMonthAndTithi = "Vaikasi Month · Visakam Nakshatra",
            regionalTradition = "Tiruchendur, Palani, Thiruparankundram, Swamimalai",
            significance = "Sacred jayanti (birth star festival) celebrating the incarnation of Lord Shanmukha from the six sparks of Shiva.",
            observanceTips = "Meditate on the six-syllable mantra 'Om Saravana Bhava' for 108 repetitions and share cool buttermilk or food with others.",
            calendarNote = "Observed on Visakam star in Tamil month Vaikasi (May–Jun)."
        ),
        FestivalEvent(
            id = "fest_aadi_krithigai",
            name = "Aadi Krithigai",
            tamilMonthAndTithi = "Aadi Month · Krithigai Nakshatra",
            regionalTradition = "Thiruthani & Tamil Nadu Hill Temples",
            significance = "Honors the six Krittika mothers who nurtured infant Murugan and marks the start of Dakshinayana devotional pilgrimages.",
            observanceTips = "Light six brass diyas in honor of the six faces of Lord Murugan and chant Vel Maaral.",
            calendarNote = "Occurs on Krithigai nakshatra during Tamil month Aadi (Jul–Aug)."
        ),
        FestivalEvent(
            id = "fest_karthigai_deepam",
            name = "Karthigai Deepam",
            tamilMonthAndTithi = "Karthigai Month · Krithigai Star & Full Moon",
            regionalTradition = "Tamil Nadu, Kerala, South India",
            significance = "Festival of sacred light honoring Shiva as the infinite column of fire and Lord Murugan as the luminous spark of grace.",
            observanceTips = "Illuminate home thresholds with earthen clay oil lamps at twilight.",
            calendarNote = "Observed in Tamil month Karthigai (Nov–Dec) per regional Panchangam."
        ),
        FestivalEvent(
            id = "fest_mahashivaratri",
            name = "Maha Shivaratri",
            tamilMonthAndTithi = "Magha / Masi · Krishna Chaturdashi",
            regionalTradition = "Pan-Hindu Sacred Vigil",
            significance = "Night of stillness and inner awakening honoring Lord Shiva, the father and spiritual source of Lord Skanda.",
            observanceTips = "Observe peaceful contemplation, Om Namah Shivaya japa, and twilight lamp lighting.",
            calendarNote = "Lunar Krishna Chaturdashi in Feb–Mar; verify local temple timings."
        ),
        FestivalEvent(
            id = "fest_navaratri",
            name = "Sharad Navaratri & Vijayadashami",
            tamilMonthAndTithi = "Ashwin / Purattasi · Nine Sacred Nights",
            regionalTradition = "Pan-Hindu Festival of Divine Shakti",
            significance = "Celebrates Goddess Parvati (Durga, Lakshmi, Saraswati), the mother who bestowed the Sakthi Vel upon Murugan.",
            observanceTips = "Nine evenings of Lalita Sahasranama, devotional music, and learning renewal on Vijayadashami.",
            calendarNote = "Observed in Sep–Oct following Mahalaya Amavasya."
        ),
        FestivalEvent(
            id = "fest_ganesh_chaturthi",
            name = "Vinayaka / Ganesh Chaturthi",
            tamilMonthAndTithi = "Bhadrapada / Avani · Shukla Chaturthi",
            regionalTradition = "Pan-Hindu Festival",
            significance = "Honors Lord Ganesha, elder brother of Lord Murugan and remover of obstacles.",
            observanceTips = "Begin every Murugan prayer with a humble invocation to Sri Maha Ganapati.",
            calendarNote = "Occurs on Shukla Chaturthi in Aug–Sep."
        ),
        FestivalEvent(
            id = "fest_janmashtami",
            name = "Sri Krishna Janmashtami",
            tamilMonthAndTithi = "Shravana / Avani · Krishna Ashtami (Rohini)",
            regionalTradition = "Pan-Hindu Festival",
            significance = "Celebrates the divine advent of Sri Krishna (maternal uncle of Murugan in Tamil devotional lore as Tirumal).",
            observanceTips = "Evening bhajans, lamp lighting, and Bhagavad Gita study.",
            calendarNote = "Observed in Aug–Sep per local Smarta / Vaishnava Panchangam."
        ),
        FestivalEvent(
            id = "fest_diwali",
            name = "Deepavali (Diwali)",
            tamilMonthAndTithi = "Kartika / Aippasi · Naraka Chaturdashi & Amavasya",
            regionalTradition = "Pan-Hindu Festival of Lights",
            significance = "Celebrates the victory of dharma, inner light, and spiritual renewal across India and the global Hindu community.",
            observanceTips = "Dawn sesame oil bath, family lamp lighting, and sharing sweets in gratitude.",
            calendarNote = "Observed in Oct–Nov per regional sunrise/amavasya rules."
        )
    )
}
