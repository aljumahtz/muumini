package com.example.data.content

import com.example.data.model.PrayerGuideCategory
import com.example.data.model.PrayerHowToGuide
import com.example.data.model.PrayerPosture
import com.example.data.model.PrayerStepDetail

object PrayerGuideContent {

    private val stepTakbirAndQiyamLoud = PrayerStepDetail(
        stepNumber = 1,
        titleEn = "Takbiratul Ihram & Opening Recitation (Loud)",
        titleSw = "Takbiratul Ihram & Kisomo cha Sauti",
        descriptionEn = "Face the Qibla with Wudhu. Raise hands to ears/shoulders saying 'Allahu Akbar', place right hand over left on chest, recite Al-Fatihah and a Surah aloud (or listen to Imam).",
        descriptionSw = "Elekea Qibla ukiwa na udhu kamili. Inua mikono usawa wa masikio/mabega ukisema 'Allahu Akbar', weka mkono wa kulia juu ya wa kushoto kifuani, soma Al-Fatihah na Sura fupi kwa sauti (au sikiliza Imamu).",
        arabicDhikr = "اللَّهُ أَكْبَرُ • بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...",
        transliteration = "Allahu Akbar. Bismillahir-Rahmanir-Rahim, Alhamdu lillahi Rabbil-'alamin...",
        postures = listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)
    )

    private val stepTakbirAndQiyamSilent = PrayerStepDetail(
        stepNumber = 1,
        titleEn = "Takbiratul Ihram & Silent Qiyam",
        titleSw = "Takbiratul Ihram & Kisomo cha Kimya",
        descriptionEn = "Face the Qibla, raise hands saying 'Allahu Akbar', recite the opening Dua (Wajjahtu/Subhanaka), then silently recite Surah Al-Fatihah followed by another Surah in Rakaa 1 & 2.",
        descriptionSw = "Elekea Qibla, inua mikono na kusema 'Allahu Akbar', soma dua ya ufunguzi, kisha soma Surah Al-Fatihah na Sura nyingine kimoyomoyo katika Rakaa ya 1 na ya 2.",
        arabicDhikr = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ • بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ...",
        transliteration = "Subhanaka Allahumma wa bihamdika... kisha Al-Fatihah na Sura",
        postures = listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)
    )

    private fun stepRukuuAndItidal(num: Int) = PrayerStepDetail(
        stepNumber = num,
        titleEn = "Rukuu (Bowing) & I'tidal (Rising)",
        titleSw = "Rukuu na I'tidal (Kuinuka)",
        descriptionEn = "Say 'Allahu Akbar', bow with back straight and hands on knees saying 'Subhana Rabbiyal 'Adheem' 3x. Rise saying 'Sami'Allahu liman hamidah, Rabbana wa lakal hamd'.",
        descriptionSw = "Sema 'Allahu Akbar', rukuu mgongo ukiwa sawa na mikono magotini ukisema 'Subhana Rabbiyal 'Adheem' mara 3. Inuka wima ukisema 'Sami'Allahu liman hamidah, Rabbana wa lakal hamd'.",
        arabicDhikr = "سُبْحَانَ رَبِّيَ الْعَظِيمِ (٣×) • سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ، رَبَّنَا وَلَكَ الْحَمْدُ",
        transliteration = "Subhana Rabbiyal-'Adheem (3x) • Sami'Allahu liman hamidah, Rabbana wa lakal hamd",
        postures = listOf(PrayerPosture.RUKUU_BOW, PrayerPosture.ITIDAL_STAND)
    )

    private fun stepSujudPair(num: Int) = PrayerStepDetail(
        stepNumber = num,
        titleEn = "Two Sujuds & Sitting Between Them",
        titleSw = "Sijida Mbili na Kikao cha Kati",
        descriptionEn = "Go down saying 'Allahu Akbar' with 7 bones touching the ground (forehead/nose, palms, knees, toes), say 'Subhana Rabbiyal A'la' 3x. Sit saying 'Rabbighfir li', then perform the second Sujud.",
        descriptionSw = "Nenda chini ukisema 'Allahu Akbar' kwa viungo 7 (paji la uso/pua, viganja, magoti, vidole vya miguu), sema 'Subhana Rabbiyal A'la' mara 3. Kaa kati ukisema 'Rabbighfir li', kisha sijida ya pili.",
        arabicDhikr = "سُبْحَانَ رَبِّيَ الْأَعْلَىٰ (٣×) • رَبِّ اغْفِرْ لِي وَارْحَمْنِي",
        transliteration = "Subhana Rabbiyal-A'la (3x) • Rabbighfir li warhamni",
        postures = listOf(PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.JULOOS_SIT, PrayerPosture.SUJUD_PROSTRATE)
    )

    private fun stepFirstTashahhud(num: Int) = PrayerStepDetail(
        stepNumber = num,
        titleEn = "First Tashahhud (After Rakaa 2)",
        titleSw = "Tahiyatu ya Kwanza (Baada ya Rakaa 2)",
        descriptionEn = "After the 2nd Rakaa, sit calmly and recite At-Tahiyyat up to Shahadah, then stand up saying 'Allahu Akbar' for the remaining Rakaa(s) reciting only Al-Fatihah silently.",
        descriptionSw = "Baada ya Rakaa ya 2, kaa kwa utulivu na usome At-Tahiyyatu hadi Shahada, kisha simama ukisema 'Allahu Akbar' kwa Rakaa zinazofuata ukisoma Al-Fatihah pekee kimya.",
        arabicDhikr = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ... أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        transliteration = "At-tahiyyatu lillahi was-salawatu wat-tayyibat... Ash-hadu an la ilaha illallahu wa ash-hadu anna Muhammadan 'abduhu wa rasuluh.",
        postures = listOf(PrayerPosture.JULOOS_SIT, PrayerPosture.QIYAM_STANDING)
    )

    private fun stepFinalTashahhudAndSalam(num: Int) = PrayerStepDetail(
        stepNumber = num,
        titleEn = "Final Tashahhud, Salawat & Salam",
        titleSw = "Tahiyatu ya Mwisho, Swala ya Mtume na Salamu",
        descriptionEn = "In the final sitting, recite At-Tahiyyat, Salawat Ibrahimiyyah, seek refuge from 4 trials, then turn head right and left saying 'Assalamu 'alaykum wa rahmatullah'.",
        descriptionSw = "Katika kikao cha mwisho, soma Tahiyatu kamili, Swala ya Mtume (Salawat Ibrahimiyyah), omba dua kabla ya salamu, kisha geuza kichwa kulia na kushoto ukisema 'Assalamu 'alaykum wa rahmatullah'.",
        arabicDhikr = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ... السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad... Assalamu 'alaykum wa rahmatullah.",
        postures = listOf(PrayerPosture.JULOOS_SIT, PrayerPosture.SALAM_TURN)
    )

    val allGuides: List<PrayerHowToGuide> = listOf(
        PrayerHowToGuide(
            id = "wudhu_prep",
            category = PrayerGuideCategory.ALL,
            titleEn = "Wudhu & Prayer Preparation",
            titleSw = "Maandalizi & Namna ya Kutia Udhu",
            titleAr = "الْوُضُوءُ وَشُرُوطُ الصَّلَاةِ",
            rulingEn = "Essential Condition (Shart)",
            rulingSw = "Sharti la Lazima la Swala",
            rakaatSummaryEn = "Before Every Prayer",
            rakaatSummarySw = "Kabla ya Kila Swala",
            timeWindowEn = "Before entering prayer",
            timeWindowSw = "Kabla ya kuingia kwenye Swala",
            niyyahAr = "نَوَيْتُ الْوُضُوءَ لِرَفْعِ الْحَدَثِ الْأَصْغَرِ فَرْضًا لِلَّهِ تَعَالَى",
            niyyahSw = "Nia moyoni ya kutia udhu ili kuondoa hadathi ndogo na kuswali kwa ajili ya Allah.",
            niyyahEn = "Sincere intention in the heart to perform Wudhu for purification and prayer.",
            overviewEn = "Prayer is valid when one is in ritual purity (Wudhu/Ghusl), covers the Awrah, wears clean clothes on a clean spot, faces Qibla, and prayer time has entered.",
            overviewSw = "Swala husihi kwa kuwa na twahara (Udhu/Josho), kusitiri uchi, nguo na mahali safi, kuelekea Qibla, na kuingia kwa wakati wa Swala.",
            steps = listOf(
                PrayerStepDetail(1, "Intention, Bismillah & Hands", "Nia, Bismillah na Viganja", "Intend Wudhu in heart, say 'Bismillah', wash both hands up to wrists 3x.", "Weka nia moyoni, sema 'Bismillah', osha viganja vyote viwili hadi vifundoni mara 3.", "بِسْمِ اللَّهِ", "Bismillah", listOf(PrayerPosture.WUDHU_HANDS)),
                PrayerStepDetail(2, "Rinse Mouth & Nose", "Kusukutua na Kupandisha Maji Puani", "Rinse mouth (Madhmadha) 3x and gently sniff water into nose and blow out (Istinshaq) 3x.", "Sukutua mdomoni mara 3, na pandisha maji puani kisha uyatoe kwa mkono wa kushoto mara 3.", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Osha mdomo na pua kwa mpangilio (mara 3)", listOf(PrayerPosture.WUDHU_HANDS)),
                PrayerStepDetail(3, "Wash Face & Arms", "Kuosha Uso na Mikono Hadi Viko", "Wash entire face (forehead hairline to chin, ear to ear) 3x, then wash right arm then left arm up to and including elbows 3x.", "Osha uso mzima mara 3, kisha osha mkono wa kulia hadi juu ya kiwiko mara 3, na wa kushoto hivyo hivyo.", "غَسْلُ الْوَجْهِ وَالْيَدَيْنِ", "Hakikisha maji yanafika kwenye viko vyote", listOf(PrayerPosture.WUDHU_ARMS_HEAD)),
                PrayerStepDetail(4, "Wipe Head, Ears & Wash Feet", "Kupaka Kichwa, Masikio na Kuosha Miguu", "Wipe wet hands over head (front to back) and wipe ears once, then wash right foot then left foot including ankles 3x.", "Paka maji kichwani mara 1 na masikioni ndani na nje, kisha osha mguu wa kulia na wa kushoto hadi vifundoni (nyonga ya miguu) mara 3.", "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ", "Ash-hadu an la ilaha illallahu... (Dua baada ya Udhu)", listOf(PrayerPosture.WUDHU_FEET))
            ),
            specialNotesSw = "Kwa mujibu wa Ahlus Sunnah wal Jama'ah (na hasa madhehebu ya Shafi'i nchini Tanzania), tartibu (mpangilio) na kuosha kiasi cha kichwa ni nguzo muhimu ya udhu.",
            specialNotesEn = "According to Ahlus Sunnah wal Jama'ah, maintain proper order and wash elbows and ankles completely."
        ),
        PrayerHowToGuide(
            id = "fajr",
            category = PrayerGuideCategory.FARADHI,
            titleEn = "Fajr Prayer",
            titleSw = "Swala ya Alfajiri",
            titleAr = "صَلَاةُ الْفَجْرِ",
            rulingEn = "Daily Obligatory (Fard Ayn)",
            rulingSw = "Faradhi ya Kila Siku (Fard Ayn)",
            rakaatSummaryEn = "2 Sunnah (before) + 2 Fard (aloud)",
            rakaatSummarySw = "Sunnah 2 kabla + Faradhi 2 (kwa sauti)",
            timeWindowEn = "True dawn until sunrise (Shuruq)",
            timeWindowSw = "Kuanzia kuchomoza alfajiri ya kweli hadi kabla ya jua kuchomoza",
            niyyahAr = "أُصَلِّي فَرْضَ الصُّبْحِ رَكْعَتَيْنِ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia moyoni kuswali Faradhi ya Alfajiri rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend in my heart to pray 2 Rakaa Fard of Fajr for Allah.",
            overviewEn = "Fajr opens the day with 2 Sunnah Rakaa followed by 2 Fard Rakaa recited aloud.",
            overviewSw = "Swala ya Alfajiri ina Rakaa 2 za Faradhi zinazosomwa kwa sauti, zikitanguliwa na Sunnah 2 za Alfajiri zenye fadhila kubwa.",
            steps = listOf(
                stepTakbirAndQiyamLoud,
                stepRukuuAndItidal(2),
                stepSujudPair(3),
                PrayerStepDetail(
                    4,
                    "Second Rakaa & Qunut Supplication",
                    "Rakaa ya Pili & Dua ya Qunut",
                    "Stand for Rakaa 2, recite Al-Fatihah and a Surah aloud, perform Rukuu, rise to I'tidal and raise hands for Dua al-Qunut (widely practiced in Sunni Shafi'i mosques in Tanzania), then perform 2 Sujuds.",
                    "Simama Rakaa ya 2, soma Al-Fatihah na Sura kwa sauti, rukuu, inuka kwenye I'tidal na inua mikono kusoma Dua ya Qunut (desturi ya Sunni Shafi'i Tanzania), kisha fanya sijida mbili.",
                    "اللَّهُمَّ اهْدِنِي فِيمَنْ هَدَيْتَ، وَعَافِنِي فِيمَنْ عَافَيْتَ...",
                    "Allahummah-dini fiman hadayt, wa 'afini fiman 'afayt...",
                    listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.QUNUT_SUPPLICATION, PrayerPosture.SUJUD_PROSTRATE)
                ),
                stepFinalTashahhudAndSalam(5)
            ),
            specialNotesSw = "Kwa Ahlus Sunnah wal Jama'ah Tanzania (Shafi'i / BAKWATA), Qunut husomwa katika Rakaa ya 2 ya Alfajiri baada ya Rukuu; na katika madhehebu ya Hanafi/Hanbali haisomwi ila kwenye Nawazil. Zote ni Sunnah zinazokubalika katika Sunni.",
            specialNotesEn = "In Sunni Shafi'i practice (common in Tanzania), Qunut is recited after Rukuu in Rakaa 2 of Fajr; Hanafi and Hanbali Sunni schools reserve it for emergencies. Both are authentic Sunni positions."
        ),
        PrayerHowToGuide(
            id = "dhuhr",
            category = PrayerGuideCategory.FARADHI,
            titleEn = "Dhuhr Prayer",
            titleSw = "Swala ya Adhuhuri",
            titleAr = "صَلَاةُ الظُّهْرِ",
            rulingEn = "Daily Obligatory (Fard Ayn)",
            rulingSw = "Faradhi ya Kila Siku (Fard Ayn)",
            rakaatSummaryEn = "4 Sunnah before + 4 Fard (silent) + 2 Sunnah after",
            rakaatSummarySw = "Sunnah 4 kabla + Faradhi 4 (kimya) + Sunnah 2 baada",
            timeWindowEn = "After sun passes zenith (Zawal) until Asr",
            timeWindowSw = "Tangu jua linapopinduka katikati hadi kuingia wakati wa Alasiri",
            niyyahAr = "أُصَلِّي فَرْضَ الظُّهْرِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Faradhi ya Adhuhuri rakaa nne kwa ajili ya Allah.",
            niyyahEn = "I intend in my heart to pray 4 Rakaa Fard of Dhuhr for Allah.",
            overviewEn = "Dhuhr consists of 4 silent Fard Rakaa with two Tashahhud sittings (after Rakaa 2 and Rakaa 4).",
            overviewSw = "Adhuhuri ina Rakaa 4 za Faradhi zinazosomwa kimya (bila kutoa sauti), zikiwa na vikao viwili vya Tahiyatu.",
            steps = listOf(
                stepTakbirAndQiyamSilent,
                stepRukuuAndItidal(2),
                stepSujudPair(3),
                stepFirstTashahhud(4),
                PrayerStepDetail(
                    5,
                    "Rakaa 3 & 4 (Al-Fatihah Only)",
                    "Rakaa ya 3 na ya 4 (Al-Fatihah Pekee)",
                    "In Rakaa 3 and 4, recite only Surah Al-Fatihah silently, followed by Rukuu, I'tidal, and two Sujuds in each Rakaa.",
                    "Katika Rakaa ya 3 na ya 4, soma Surah Al-Fatihah pekee kimoyomoyo (bila Sura nyingine), kisha rukuu, inuka na fanya sijida mbili kwa kila rakaa.",
                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...",
                    "Soma Al-Fatihah pekee kimya katika Rakaa ya 3 na ya 4",
                    listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)
                ),
                stepFinalTashahhudAndSalam(6)
            ),
            specialNotesSw = "Siku ya Ijumaa, wanaume wanaolazimika kuswali Ijumaa huswali Swala ya Ijumaa (Rakaa 2 baada ya Khutba) badala ya Adhuhuri.",
            specialNotesEn = "On Fridays, Jumu'ah (2 Rakaa with Khutbah) replaces Dhuhr for those attending Friday congregation."
        ),
        PrayerHowToGuide(
            id = "asr",
            category = PrayerGuideCategory.FARADHI,
            titleEn = "Asr Prayer",
            titleSw = "Swala ya Alasiri",
            titleAr = "صَلَاةُ الْعَصْرِ",
            rulingEn = "Daily Obligatory (Fard Ayn)",
            rulingSw = "Faradhi ya Kila Siku (Fard Ayn)",
            rakaatSummaryEn = "4 Fard (silent) • Optional 4 Sunnah before",
            rakaatSummarySw = "Faradhi 4 (kimya) • Sunnah 4 nyepesi kabla",
            timeWindowEn = "Afternoon shadow length until sunset",
            timeWindowSw = "Kuanzia kivuli kinapolingana na kitu hadi kuzama jua",
            niyyahAr = "أُصَلِّي فَرْضَ الْعَصْرِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Faradhi ya Alasiri rakaa nne kwa ajili ya Allah.",
            niyyahEn = "I intend in my heart to pray 4 Rakaa Fard of Asr for Allah.",
            overviewEn = "Asr is the 'Middle Prayer' (Salat al-Wusta) emphasized in the Quran, consisting of 4 silent Rakaa.",
            overviewSw = "Alasiri ni Swala ya kati iliyotiliwa mkazo katika Qur'ani, yenye Rakaa 4 za Faradhi zinazosomwa kimya.",
            steps = listOf(
                stepTakbirAndQiyamSilent,
                stepRukuuAndItidal(2),
                stepSujudPair(3),
                stepFirstTashahhud(4),
                PrayerStepDetail(5, "Rakaa 3 & 4 (Al-Fatihah Only)", "Rakaa ya 3 na ya 4 (Al-Fatihah Pekee)", "Stand and recite Al-Fatihah silently in Rakaa 3 and 4, completing Rukuu and Sujud in each.", "Katika Rakaa ya 3 na ya 4 soma Al-Fatihah pekee kimya, kisha rukuu na sijida mbili kwa kila rakaa.", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Alhamdu lillahi Rabbil-'alamin...", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)),
                stepFinalTashahhudAndSalam(6)
            ),
            specialNotesSw = "Usicheleweshe Alasiri mpaka jua liwe la manjano kabla ya kuzama. Baada ya kuswali Alasiri, jiepushe kuswali Sunnah za kawaida (Mutlaq) hadi Magharibi.",
            specialNotesEn = "Avoid delaying Asr until the sun turns pale before sunset, and avoid non-causal voluntary prayers after Asr until Maghrib."
        ),
        PrayerHowToGuide(
            id = "maghrib",
            category = PrayerGuideCategory.FARADHI,
            titleEn = "Maghrib Prayer",
            titleSw = "Swala ya Magharibi",
            titleAr = "صَلَاةُ الْمَغْرِبِ",
            rulingEn = "Daily Obligatory (Fard Ayn)",
            rulingSw = "Faradhi ya Kila Siku (Fard Ayn)",
            rakaatSummaryEn = "3 Fard (2 aloud, 1 silent) + 2 Sunnah after",
            rakaatSummarySw = "Faradhi 3 (2 kwa sauti, 1 kimya) + Sunnah 2 baada",
            timeWindowEn = "Immediately after sunset until twilight fades",
            timeWindowSw = "Mara baada ya jua kuzama hadi wekundu wa anga unapotoweka",
            niyyahAr = "أُصَلِّي فَرْضَ الْمَغْرِبِ ثَلَاثَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Faradhi ya Magharibi rakaa tatu kwa ajili ya Allah.",
            niyyahEn = "I intend in my heart to pray 3 Rakaa Fard of Maghrib for Allah.",
            overviewEn = "Maghrib has 3 Fard Rakaa: the first 2 are recited aloud (Al-Fatihah + Surah), sitting for the 1st Tashahhud after Rakaa 2, then the 3rd Rakaa silently (Al-Fatihah only).",
            overviewSw = "Magharibi ina Rakaa 3 za Faradhi: Rakaa 2 za kwanza kwa sauti (Al-Fatihah + Sura), kikao cha Tahiyatu ya kwanza, kisha Rakaa ya 3 kimya (Al-Fatihah pekee).",
            steps = listOf(
                stepTakbirAndQiyamLoud,
                stepRukuuAndItidal(2),
                stepSujudPair(3),
                stepFirstTashahhud(4),
                PrayerStepDetail(5, "Rakaa 3 (Silent Al-Fatihah)", "Rakaa ya 3 (Al-Fatihah Kimya)", "Stand for the 3rd Rakaa, recite Al-Fatihah silently without an extra Surah, perform Rukuu, I'tidal, and two Sujuds.", "Simama kwa Rakaa ya 3, soma Al-Fatihah pekee kimoyomoyo bila Sura nyingine, rukuu, inuka na fanya sijida mbili.", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...", "Alhamdu lillahi Rabbil-'alamin (kimya)", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)),
                stepFinalTashahhudAndSalam(6)
            ),
            specialNotesSw = "Ni Sunnah kuharakisha kuswali Magharibi mara tu wakati wake unapoingia. Baada yake swali Sunnah 2 za Ba'diyyah.",
            specialNotesEn = "It is Sunnah to pray Maghrib promptly at sunset, followed by 2 Sunnah Rakaa."
        ),
        PrayerHowToGuide(
            id = "isha",
            category = PrayerGuideCategory.FARADHI,
            titleEn = "Isha Prayer",
            titleSw = "Swala ya Ishaa",
            titleAr = "صَلَاةُ الْعِشَاءِ",
            rulingEn = "Daily Obligatory (Fard Ayn)",
            rulingSw = "Faradhi ya Kila Siku (Fard Ayn)",
            rakaatSummaryEn = "4 Fard (2 aloud, 2 silent) + 2 Sunnah + Witr",
            rakaatSummarySw = "Faradhi 4 (2 sauti, 2 kimya) + Sunnah 2 + Witri",
            timeWindowEn = "After twilight disappears until midnight/Fajr",
            timeWindowSw = "Baada ya wekundu wa jioni kupotea hadi nusu ya usiku / Alfajiri",
            niyyahAr = "أُصَلِّي فَرْضَ الْعِشَاءِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Faradhi ya Ishaa rakaa nne kwa ajili ya Allah.",
            niyyahEn = "I intend in my heart to pray 4 Rakaa Fard of Isha for Allah.",
            overviewEn = "Isha concludes the daily obligatory prayers with 4 Rakaa (first 2 aloud with a Surah, last 2 silent with Al-Fatihah only).",
            overviewSw = "Ishaa inahitimisha swala tano za faradhi kwa Rakaa 4: mbili za mwanzo kwa sauti, na mbili za mwisho kimya.",
            steps = listOf(
                stepTakbirAndQiyamLoud,
                stepRukuuAndItidal(2),
                stepSujudPair(3),
                stepFirstTashahhud(4),
                PrayerStepDetail(5, "Rakaa 3 & 4 (Silent)", "Rakaa ya 3 na ya 4 (Kimya)", "Recite Al-Fatihah only silently in Rakaa 3 and 4, completing Rukuu, I'tidal, and two Sujuds in each.", "Katika Rakaa ya 3 na ya 4 soma Al-Fatihah pekee kimya, rukuu, inuka na fanya sijida mbili.", "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Alhamdu lillahi Rabbil-'alamin (kimya)", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)),
                stepFinalTashahhudAndSalam(6)
            ),
            specialNotesSw = "Baada ya Ishaa, swali Sunnah 2 za Ba'diyyah, kisha unaweza kuswali Witri (au uache Witri mwisho wa usiku ikiwa unatarajia kuamka kuswali Tahajjud).",
            specialNotesEn = "Follow Isha with 2 Sunnah Rakaa and end your night prayers with Witr."
        ),
        PrayerHowToGuide(
            id = "jumuah",
            category = PrayerGuideCategory.CONGREGATION,
            titleEn = "Jumu'ah (Friday) Prayer",
            titleSw = "Swala ya Ijumaa",
            titleAr = "صَلَاةُ الْجُمُعَةِ",
            rulingEn = "Obligatory Congregation (Fard Ayn on Men)",
            rulingSw = "Faradhi kwa Wanaume Msikitini",
            rakaatSummaryEn = "2 Khutbahs + 2 Rakaa (aloud in Jama'ah)",
            rakaatSummarySw = "Khutba 2 + Rakaa 2 za Faradhi (kwa sauti)",
            timeWindowEn = "Friday Dhuhr time",
            timeWindowSw = "Muda wa Adhuhuri siku ya Ijumaa",
            niyyahAr = "أُصَلِّي فَرْضَ الْجُمُعَةِ رَكْعَتَيْنِ مَأْمُومًا لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Faradhi ya Ijumaa rakaa mbili nyuma ya Imamu kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa Fard of Jumu'ah following the Imam for Allah.",
            overviewEn = "Jumu'ah is prayed in congregation after two Khutbahs (sermons) by the Imam. Listening quietly to the Khutbah is mandatory.",
            overviewSw = "Swala ya Ijumaa huswaliwa kwa jamaa msikitini baada ya Khutba mbili za Imamu. Ni wajibu kusikiliza Khutba kwa utulivu bila kuzungumza.",
            steps = listOf(
                PrayerStepDetail(1, "Ghusl, Clean Attire & Early Arrival", "Josho la Ijumaa, Nguo Safi na Kuwahi", "Take Ghusl (bath), wear clean clothes and scent (men), go early walking calmly, pray 2 Rakaa Tahiyyatul Masjid before sitting.", "Oga josho la Ijumaa, vaa nguo safi, tumia manukato mazuri (kwa wanaume), wahi msikitini na uswali rakaa 2 za Tahiyyatul Masjid kabla ya kukaa.", "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "Kithirisha kumswalia Mtume ﷺ na kusoma Surah Al-Kahf", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.SUJUD_PROSTRATE)),
                PrayerStepDetail(2, "Listen Quietly to Both Khutbahs", "Kusikiliza Khutba Mbili kwa Utulivu", "When the Imam sits on the pulpit and delivers the 2 Khutbahs, remain completely silent and attentive—do not talk or use phone.", "Imamu akianza Khutba mbili, nyamaza kimya na usikilize kwa makini. Usizungumze wala kushika simu.", "آمِينَ", "Itikia 'Amin' kimoyomoyo Imamu anapoomba dua", listOf(PrayerPosture.JULOOS_SIT)),
                PrayerStepDetail(3, "2 Rakaa Behind the Imam", "Rakaa 2 Nyuma ya Imamu", "After Iqamah, make intention and pray 2 Rakaa aloud behind the Imam (Sunnah Surahs: Al-A'la & Al-Ghashiyah, or Al-Jumu'ah & Al-Munafiqun).", "Baada ya Iqama, tia nia na swali Rakaa 2 za wazi nyuma ya Imamu (mara nyingi husomwa Surah Al-A'la na Al-Ghashiyah).", "اللَّهُ أَكْبَرُ", "Fuata harakati za Imamu katika Rukuu, Sijida na Tahiyatu", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Ukikosa Rakaa ya kwanza na ukamdiriki Imamu kwenye Rukuu ya pili, bado umepata Ijumaa (unamalizia rakaa moja baada ya salamu ya Imamu). Ukija baada ya Rukuu ya pili, unaswali Adhuhuri rakaa 4.",
            specialNotesEn = "If you catch Rukuu of the 2nd Rakaa with the Imam, you caught Jumu'ah (add 1 Rakaa after Salam); if later, complete 4 Rakaa as Dhuhr."
        ),
        PrayerHowToGuide(
            id = "eid",
            category = PrayerGuideCategory.CONGREGATION,
            titleEn = "Eid Prayer (Fitr & Adha)",
            titleSw = "Swala ya Idd (Idd el-Fitr & Idd el-Adha)",
            titleAr = "صَلَاةُ الْعِيدَيْنِ",
            rulingEn = "Emphasized Sunnah (Sunnah Muakkadah)",
            rulingSw = "Sunnah Iliyotiliwa Mkazo Sana",
            rakaatSummaryEn = "2 Rakaa aloud (7 + 5 extra Takbirs), no Adhan/Iqamah",
            rakaatSummarySw = "Rakaa 2 (Takbira 7 + 5 za ziada), bila Adhana",
            timeWindowEn = "Morning after sunrise (~15 mins) until before Dhuhr",
            timeWindowSw = "Asubuhi jua likishapanda (dakika 15 baada ya Shuruq) hadi kabla ya Adhuhuri",
            niyyahAr = "أُصَلِّي سُنَّةَ عِيدِ الْفِطْرِ رَكْعَتَيْنِ مَأْمُومًا لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Idd (el-Fitr au el-Adha) rakaa mbili nyuma ya Imamu kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa Sunnah of Eid following the Imam for Allah.",
            overviewEn = "Eid prayer has 2 Rakaa performed in congregation with extra Takbirs before reciting Al-Fatihah, followed by two Khutbahs.",
            overviewSw = "Swala ya Idd ina Rakaa 2 zinazoswaliwa kwa jamaa bila Adhana wala Iqama, zikiwa na Takbira za ziada kabla ya Al-Fatihah, kisha Khutba 2 za Idd.",
            steps = listOf(
                PrayerStepDetail(1, "Takbiratul Ihram + 7 Extra Takbirs (Rakaa 1)", "Takbiratul Ihram + Takbira 7 za Ziada (Rakaa 1)", "Say Takbiratul Ihram, then say 7 extra Takbirs raising hands each time, praising Allah quietly between them ('Subhanallahi wal-hamdulillahi wa la ilaha illallahu wallahu Akbar').", "Sema Takbiratul Ihram, kisha fuata Takbira 7 za ziada ukinyanyua mikono kila Takbira, na ukisema tasbihi fupi katikati yake.", "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَٰهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ", "Subhanallahi wal-hamdulillahi wa la ilaha illallahu wallahu Akbar", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING, PrayerPosture.TAKBIR_RAISE)),
                PrayerStepDetail(2, "Al-Fatihah, Surah, Rukuu & Sujud", "Al-Fatihah, Sura, Rukuu na Sijida", "The Imam recites Al-Fatihah and a Surah aloud, then completes Rukuu, I'tidal, and two Sujuds.", "Imamu atasoma Al-Fatihah na Sura kwa sauti, kisha rukuu, inuka na fanya sijida mbili kama kawaida.", "سَبِّحِ اسْمَ رَبِّكَ الْأَعْلَىٰ", "Sikiliza kisomo cha Imamu kwa utulivu", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)),
                PrayerStepDetail(3, "5 Extra Takbirs (Rakaa 2) & Completion", "Takbira 5 za Ziada (Rakaa ya 2) na Salamu", "After standing for Rakaa 2, say 5 extra Takbirs before Al-Fatihah, listen to recitation, complete Rukuu, Sujud, Tashahhud, and Salam.", "Ukishasimama kwa Rakaa ya 2, sema Takbira 5 za ziada kabla ya Al-Fatihah, kisha kamilisha Rukuu, Sijida, Tahiyatu na Salamu.", "اللَّهُ أَكْبَرُ كَبِيرًا وَالْحَمْدُ لِلَّهِ كَثِيرًا", "Takbira 5 baada ya kuinuka kwenye Rakaa ya 2", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN)),
                PrayerStepDetail(4, "Listen to the Eid Khutbahs", "Kusikiliza Khutba za Idd", "Unlike Jumu'ah, the 2 Eid Khutbahs come AFTER the prayer. Stay seated to listen and share Eid greetings.", "Tofauti na Ijumaa, Khutba za Idd husomwa BAADA ya Swala. Kaa kusikiliza Khutba kisha peana mkono na kupongezana 'Taqabbalallahu minna wa minkum'.", "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ", "Taqabbalallahu minna wa minkum", listOf(PrayerPosture.JULOOS_SIT))
            ),
            specialNotesSw = "Idd el-Fitr: kula tende chache (witri) kabla ya kwenda kuswali na toa Zakatul Fitr kabla ya Swala. Idd el-Adha: Usile kwanza mpaka baada ya Swala ili ule nyama ya Udhhiya ikiwezekana.",
            specialNotesEn = "On Eid al-Fitr eat odd-numbered dates before leaving and ensure Zakat al-Fitr is paid before prayer; on Eid al-Adha fast until after the prayer if offering sacrifice."
        ),
        PrayerHowToGuide(
            id = "janazah",
            category = PrayerGuideCategory.SPECIAL,
            titleEn = "Janazah (Funeral) Prayer",
            titleSw = "Swala ya Maiti (Janaza)",
            titleAr = "صَلَاةُ الْجَنَازَةِ",
            rulingEn = "Communal Obligation (Fard Kifayah)",
            rulingSw = "Faradhi Kifaya (Wajibu wa Jamii)",
            rakaatSummaryEn = "4 Takbirs Standing — NO Rukuu & NO Sujud",
            rakaatSummarySw = "Takbira 4 Umesimama — BILA Rukuu wala Sijida",
            timeWindowEn = "Once the deceased is washed & shrouded",
            timeWindowSw = "Baada ya maiti kuoshwa na kuvikwa sanda",
            niyyahAr = "أُصَلِّي عَلَىٰ هَٰذَا الْمَيِّتِ أَرْبَعَ تَكْبِيرَاتٍ فَرْضَ كِفَايَةٍ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswalia maiti huyu takbira nne faradhi kifaya kwa ajili ya Allah.",
            niyyahEn = "I intend to pray Janazah (4 Takbirs, Fard Kifayah) for Allah.",
            overviewEn = "Janazah is prayed entirely standing in rows facing Qibla with 4 Takbirs and NO bowing (Rukuu) or prostration (Sujud).",
            overviewSw = "Swala ya Maiti huswaliwa ukiwa umesimama mwanzo hadi mwisho kwa Takbira 4, BILA kurukuu wala kusujudu.",
            steps = listOf(
                PrayerStepDetail(1, "1st Takbir: Recite Surah Al-Fatihah", "Takbira ya 1: Soma Surah Al-Fatihah", "Stand facing Qibla, raise hands saying 'Allahu Akbar', place right hand over left, and silently recite Surah Al-Fatihah.", "Simama ukielekea Qibla, inua mikono ukisema 'Allahu Akbar', weka mikono kifuani na usome Surah Al-Fatihah kimoyomoyo.", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ...", "Soma Surah Al-Fatihah kimya baada ya Takbira ya 1", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(2, "2nd Takbir: Salawat on the Prophet ﷺ", "Takbira ya 2: Swala ya Mtume ﷺ", "Say 'Allahu Akbar' (2nd Takbir) and silently recite Salawat Ibrahimiyyah just like in Tashahhud.", "Sema 'Allahu Akbar' (Takbira ya 2) na usome Swala ya Mtume (Salawat Ibrahimiyyah) kimya.", "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَىٰ إِبْرَاهِيمَ...", "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammad...", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(3, "3rd Takbir: Sincere Dua for the Deceased", "Takbira ya 3: Dua kwa Maiti", "Say 'Allahu Akbar' (3rd Takbir) and pray sincerely for the deceased's forgiveness, mercy, and spacious grave (adjusting pronouns for male/female/child).", "Sema 'Allahu Akbar' (Takbira ya 3) na umuombee maiti msamaha, rehema na Pepo (ukitumia -hu kwa mwanaume, -ha kwa mwanamke).", "اللَّهُمَّ اغْفِرْ لَهُ وَارْحَمْهُ وَعَافِهِ وَاعْفُ عَنْهُ وَأَكْرِمْ نُزُلَهُ وَوَسِّعْ مَدْخَلَهُ", "Allahummaghfir lahu warhamhu wa 'afihi wa'fu 'anhu... (kwa mwanamke: laha warhamha...)", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(4, "4th Takbir: Brief Dua & Salam", "Takbira ya 4: Dua Fupi na Salamu", "Say 'Allahu Akbar' (4th Takbir), make a short dua for all living and deceased Muslims, then give Salam standing upright.", "Sema 'Allahu Akbar' (Takbira ya 4), omba dua fupi kwa Waislamu wote, kisha toa Salamu ukiwa umesimama.", "اللَّهُمَّ لَا تَحْرِمْنَا أَجْرَهُ وَلَا تَفْتِنَّا بَعْدَهُ وَاغْفِرْ لَنَا وَلَهُ • السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ", "Allahumma la tahrimna ajrahu wa la taftinna ba'dahu... Assalamu 'alaykum wa rahmatullah", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING))
            ),
            specialNotesSw = "Katika safu za Janaza Tanzania, Imamu husimama usawa wa kichwa kwa maiti mwanaume na usawa wa kiuno kwa maiti mwanamke. Hakuna adhana wala iqama.",
            specialNotesEn = "The Imam stands near the head for a deceased male and near the middle for a deceased female. Form odd-numbered rows when possible."
        ),
        PrayerHowToGuide(
            id = "traveler_qasr",
            category = PrayerGuideCategory.SPECIAL,
            titleEn = "Traveler Prayer (Qasr & Jam'u)",
            titleSw = "Swala ya Msafiri (Qasr & Jam'u)",
            titleAr = "صَلَاةُ الْمُسَافِرِ (الْقَصْرُ وَالْجَمْعُ)",
            rulingEn = "Prophetic Concession (Rukhsah)",
            rulingSw = "Ruhusa ya Kisheria (Rukhsah)",
            rakaatSummaryEn = "Dhuhr/Asr/Isha = 2 Rakaa each; Fajr = 2, Maghrib = 3",
            rakaatSummarySw = "Adhuhuri/Alasiri/Ishaa = Rakaa 2-2; Alfajiri = 2, Magharibi = 3",
            timeWindowEn = "When traveling ~81 km+ outside city boundaries",
            timeWindowSw = "Unaposafiri umbali wa takriban km 81+ nje ya mji wako",
            niyyahAr = "أُصَلِّي فَرْضَ الظُّهْرِ رَكْعَتَيْنِ قَصْرًا مَجْمُوعًا إِلَيْهِ الْعَصْرُ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Adhuhuri rakaa mbili za Qasr (na kuunganisha na Alasiri kama unafanya Jam'u).",
            niyyahEn = "I intend to pray 2 Rakaa Qasr of Dhuhr (combined with Asr if performing Jam'u).",
            overviewEn = "Allah eases travel by allowing 4-Rakaa prayers (Dhuhr, Asr, Isha) to be shortened to 2 Rakaa (Qasr), and allowing Dhuhr+Asr or Maghrib+Isha to be combined (Jam'u Taqdim or Jam'u Ta'khir).",
            overviewSw = "Allah amewarahisishia wasafiri kupunguza swala za rakaa 4 (Adhuhuri, Alasiri, Ishaa) kuwa Rakaa 2 (Qasr), na kuunganisha Adhuhuri + Alasiri au Magharibi + Ishaa.",
            steps = listOf(
                PrayerStepDetail(1, "Know Which Prayers Shorten (Qasr)", "Swala Zinazopunguzwa (Qasr)", "Once you leave your city limits on a permissible journey (~81 km+), pray Dhuhr = 2, Asr = 2, Isha = 2. Fajr stays 2 and Maghrib stays 3.", "Ukishavuka mipaka ya mji wako kwa safari ya halali (takriban km 81+), swali Adhuhuri (2), Alasiri (2), Ishaa (2). Alfajiri (2) na Magharibi (3) hazipunguzwi.", "إِنَّ اللَّهَ يُحِبُّ أَنْ تُؤْتَى رُخَصُهُ", "Hakika Allah anapenda ruhusa Zake zitumiwe", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(2, "Jam'u Taqdim (Combine Early)", "Jam'u Taqdim (Kuunganisha Mwanzo)", "In Dhuhr's time, pray Dhuhr (2 Rakaa) with Iqamah, give Salam, then immediately say Iqamah and pray Asr (2 Rakaa). Same for Maghrib (3) + Isha (2) at Maghrib time.", "Katika muda wa Adhuhuri: swali Adhuhuri (2), toa salamu, kisha kaa Iqama papo hapo swali Alasiri (2). Vivyo hivyo Magharibi (3) + Ishaa (2) katika muda wa Magharibi.", "قَدْ قَامَتِ الصَّلَاةُ", "Hakuna swala ya sunnah baina ya swala mbili zinazounganishwa", listOf(PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN)),
                PrayerStepDetail(3, "Jam'u Ta'khir (Combine Later)", "Jam'u Ta'khir (Kuunganisha Baadaye)", "Before Dhuhr time ends, intend in your heart to delay and pray Dhuhr with Asr when Asr enters. When Asr arrives, pray Dhuhr (2) then Asr (2).", "Kabla muda wa Adhuhuri haujaisha, weka nia moyoni kuchelewesha Adhuhuri ili uiswali pamoja na Alasiri. Muda wa Alasiri ukiingia, swali Adhuhuri (2) kisha Alasiri (2).", "نِيَّةُ الْجَمْعِ", "Muhimu: weka nia ya kuchelewesha kabla ya wakati wa swala ya kwanza kwisha", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Kwa Ahlus Sunnah wal Jama'ah: ukiswali nyuma ya Imamu mkazi (asiye msafiri), ni lazima ukamilishe Rakaa 4 kamili kumfuata Imamu. Kwa Hanafi Qasr ni wajibu safarini, na kwa Shafi'i/Maliki/Hanbali ni ruhusa bora zaidi.",
            specialNotesEn = "Across Sunni schools: if praying behind a resident Imam, complete 4 Rakaa. Otherwise shortening 4-Rakaa prayers to 2 Rakaa during travel is established Sunnah."
        ),
        PrayerHowToGuide(
            id = "tahajjud",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Tahajjud (Night Prayer)",
            titleSw = "Swala ya Tahajjud (Qiyam al-Layl)",
            titleAr = "صَلَاةُ التَّهَجُّدِ وَقِيَامُ اللَّيْلِ",
            rulingEn = "Highly Virtuous Sunnah",
            rulingSw = "Sunnah Bora Zaidi Baada ya Faradhi",
            rakaatSummaryEn = "2 + 2 Rakaa (8 or more), sealed with Witr",
            rakaatSummarySw = "Rakaa 2-2 (kwa seti), kisha hitimisha kwa Witri",
            timeWindowEn = "After Isha (best in last third of night before Fajr)",
            timeWindowSw = "Usiku baada ya kulala, hasa theluthi ya mwisho kabla ya Alfajiri",
            niyyahAr = "أُصَلِّي سُنَّةَ التَّهَجُّدِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Tahajjud rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa Sunnah of Tahajjud for Allah.",
            overviewEn = "Tahajjud is prayed in sets of 2 Rakaa during the quiet hours of the night when Allah descends to answer the calls of those seeking forgiveness and guidance.",
            overviewSw = "Tahajjud huswaliwa kwa rakaa mbili-mbili katika ukimya wa usiku, wakati bora zaidi wa kuomba dua, istighfar na maombi mazito kwa Allah.",
            steps = listOf(
                PrayerStepDetail(1, "Wake, Brush Teeth & Recite Opening", "Amka, Piga Mswaki & Soma Dua", "Wake before Fajr, perform Wudhu calmly, and start with 2 light Rakaa before lengthening your standing and recitation.", "Amka kabla ya Alfajiri, tia udhu kwa utulivu, na anza kwa Rakaa 2 nyepesi kabla ya kurefusha kisomo katika rakaa zinazofuata.", "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "Anza kwa kumtukuza Allah na kuomba msamaha", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(2, "Pray Sets of 2 Rakaa With Long Dua", "Swali Rakaa Mbili-Mbili Kwa Unyenyekevu", "Pray in pairs (2+2+2+2...), lengthening Rukuu and Sujud to pour out your heart in Dua, then conclude with Witr.", "Swali rakaa 2 na kutoa salamu, kisha simama tena 2, ukirefusha sijida kwa dua za moyoni. Malizia kwa Swala ya Witri.", "رَبِّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ", "Rabbighfir li wa tub 'alayya innaka Antat-Tawwabur-Rahim", listOf(PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Kama ulishaswali Witri baada ya Ishaa kisha ukaamka Tahajjud, swali Tahajjud rakaa 2-2 na usirudie Witri tena ('Hakuna Witri mbili katika usiku mmoja').",
            specialNotesEn = "If you already prayed Witr earlier, still pray Tahajjud in pairs of 2 without repeating Witr."
        ),
        PrayerHowToGuide(
            id = "witr",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Witr Prayer",
            titleSw = "Swala ya Witri",
            titleAr = "صَلَاةُ الْوِتْرِ",
            rulingEn = "Emphasized Sunnah (Sunnah Muakkadah)",
            rulingSw = "Sunnah Iliyotiliwa Mkazo Sana",
            rakaatSummaryEn = "1, 3, 5, 7, 9, or 11 Rakaa (odd number)",
            rakaatSummarySw = "Rakaa 1, 3, 5 au zaidi (idadi isiyogawanyika)",
            timeWindowEn = "After Isha until true dawn (Fajr)",
            timeWindowSw = "Baada ya Swala ya Ishaa hadi kabla ya kuingia Alfajiri",
            niyyahAr = "أُصَلِّي سُنَّةَ الْوِتْرِ رَكْعَةً (أَوْ ثَلَاثًا) لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Witri rakaa moja (au tatu) kwa ajili ya Allah.",
            niyyahEn = "I intend to pray Witr prayer (1 or 3 Rakaa) for Allah.",
            overviewEn = "Witr is the odd-numbered prayer that seals the night's worship.",
            overviewSw = "Witri ni swala yenye idadi witri inayofunga ibada za usiku. Inaweza kuswaliwa Rakaa 3 (2 kisha salamu, halafu 1) au Rakaa 1 pekee.",
            steps = listOf(
                PrayerStepDetail(1, "Pray 2 Rakaa First (If Praying 3)", "Swali Rakaa 2 za Mwanzo (Kwa Witri ya 3)", "Recite Al-Fatihah + Surah Al-A'la in Rakaa 1, and Al-Fatihah + Al-Kafirun in Rakaa 2, then give Salam.", "Swali Rakaa 2: Rakaa ya 1 soma Al-Fatihah + Surah Al-A'la, Rakaa ya 2 soma Al-Fatihah + Al-Kafirun, kisha toa salamu.", "سَبِّحِ اسْمَ رَبِّكَ الْأَعْلَىٰ • قُلْ يَا أَيُّهَا الْكَافِرُونَ", "Sunnah kusoma Al-A'la na Al-Kafirun", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)),
                PrayerStepDetail(2, "Final 1 Rakaa + Qunut & Closing Dhikr", "Rakaa 1 ya Mwisho + Qunut & Tasbihi", "Stand for the final 1 Rakaa, recite Al-Fatihah + Al-Ikhlas (and Al-Falaq/An-Nas), make Dua al-Qunut, complete Rukuu/Sujud/Salam, then say 'Subhanal-Malikil-Quddus' 3x.", "Simama Rakaa 1 ya mwisho, soma Al-Fatihah + Al-Ikhlas, soma Qunut (kama ni Ramadhani nusu ya pili au desturi), malizia na sema 'Subhanal-Malikil-Quddus' mara 3.", "سُبْحَانَ الْمَلِكِ الْقُدُّوسِ (٣×)", "Subhanal-Malikil-Quddus (mara 3, ya tatu kwa sauti)", listOf(PrayerPosture.QUNUT_SUPPLICATION, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Katika Ramadhani nusu ya mwisho (kuanzia usiku wa 16), misikiti mingi Tanzania husoma Qunut ya Witri baada ya Rukuu ya Rakaa ya mwisho.",
            specialNotesEn = "During the second half of Ramadan, Qunut is commonly recited in the last Rakaa of Witr."
        ),
        PrayerHowToGuide(
            id = "tarawih",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Tarawih Prayer (Ramadan)",
            titleSw = "Swala ya Tarawih (Ramadhani)",
            titleAr = "صَلَاةُ التَّرَاوِيحِ",
            rulingEn = "Emphasized Ramadan Sunnah",
            rulingSw = "Sunnah Iliyotiliwa Mkazo Ramadhani",
            rakaatSummaryEn = "8 or 20 Rakaa (in sets of 2) + Witr",
            rakaatSummarySw = "Rakaa 8 au 20 (mbili-mbili) + Witri",
            timeWindowEn = "Ramadan nights after Isha + 2 Sunnah",
            timeWindowSw = "Usiku wa Ramadhani baada ya Swala ya Ishaa",
            niyyahAr = "أُصَلِّي سُنَّةَ التَّرَاوِيحِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Tarawih rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa of Tarawih for Allah.",
            overviewEn = "Tarawih is the blessed congregational night prayer of Ramadan, prayed in gentle pairs of 2 Rakaa with brief pauses to rest and remember Allah.",
            overviewSw = "Tarawih ni swala ya usiku katika mwezi mtukufu wa Ramadhani inayofanywa msikitini au nyumbani kwa rakaa mbili-mbili, ikiambatana na mapumziko mafupi na dhikr.",
            steps = listOf(
                PrayerStepDetail(1, "Pray Isha & Its 2 Sunnah First", "Swali Ishaa na Sunnah 2 Kwanza", "Complete the 4 Fard and 2 Sunnah of Isha before joining Tarawih.", "Hakikisha umeswali Faradhi 4 za Ishaa na Sunnah 2 za Ba'diyyah kabla ya kuanza Tarawih.", "اللَّهُ أَكْبَرُ", "Anza Tarawih baada ya Ishaa", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(2, "Sets of 2 Rakaa With Calm Rests", "Rakaa Mbili-Mbili na Mapumziko", "Pray 2 Rakaa aloud (following the Imam or alone), give Salam, rest briefly after every 4 Rakaa making dhikr/Salawat, then finish with Witr.", "Swali rakaa 2-2 ukisikiliza Qur'ani kwa utulivu (8 au 20 kulingana na msikiti), pumzika kidogo kila baada ya rakaa 4 kwa dhikr na salawat, kisha malizia na Witri.", "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنَّا", "Allahumma innaka 'Afuwwun tuhibbul-'afwa fa'fu 'anna", listOf(PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.JULOOS_SIT, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Misikiti nchini Tanzania huswali ama Rakaa 8 au Rakaa 20 na zote ni Sunnah sahihi; muhimu ni utulivu (tuma'ninah) na kusikiliza Qur'ani bila haraka.",
            specialNotesEn = "Both 8 and 20 Rakaa are widely practiced; prioritize calmness and presence of heart over speed."
        ),
        PrayerHowToGuide(
            id = "dhuha",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Salat al-Dhuha (Forenoon Prayer)",
            titleSw = "Swala ya Dhuha (Swala ya Asubuhi)",
            titleAr = "صَلَاةُ الضُّحَىٰ",
            rulingEn = "Recommended Sunnah (Charity for Every Joint)",
            rulingSw = "Sunnah Bora (Sadaqa kwa Kila Kiungo)",
            rakaatSummaryEn = "2, 4, 6, or 8 Rakaa (in pairs of 2)",
            rakaatSummarySw = "Rakaa 2, 4, 6 au 8 (mbili-mbili)",
            timeWindowEn = "15 mins after sunrise until ~15 mins before Dhuhr",
            timeWindowSw = "Dakika 15 baada ya jua kuchomoza hadi dakika 15 kabla ya Adhuhuri",
            niyyahAr = "أُصَلِّي سُنَّةَ الضُّحَىٰ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Dhuha rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa Sunnah of Dhuha for Allah.",
            overviewEn = "The Prophet ﷺ taught that 2 Rakaa of Dhuha fulfill the daily charity owed for every bone and joint in the human body, bringing barakah to one's work and sustenance.",
            overviewSw = "Mtume ﷺ alifundisha kuwa Rakaa 2 za Dhuha zinatosheleza sadaqa ya viungo 360 vya mwili kila siku na huleta baraka katika riziki na kazi za siku.",
            steps = listOf(
                PrayerStepDetail(1, "Wait Until Sun Rises High", "Subiri Jua Lipande", "Wait 15–20 minutes after sunrise (Shuruq); the most rewarding time is mid-morning when the sun gets warm.", "Subiri takriban dakika 15–20 baada ya jua kuchomoza; muda bora zaidi ni asubuhi jua linapochoma.", "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ", "Anza siku kwa kumshukuru Allah", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(2, "Pray 2+ Rakaa Silently", "Swali Rakaa 2 au Zaidi Kimya", "Pray 2 Rakaa (up to 8 in pairs of 2), reciting Al-Fatihah and Surahs like Ash-Shams & Ad-Duha silently, then seek sustenance and forgiveness.", "Swali rakaa 2-2 kimya ukisoma Al-Fatihah na Sura kama Ash-Shams na Ad-Duha, kisha muombe Allah riziki ya halali na maghfira.", "اللَّهُمَّ اغْفِرْ لِي وَتُبْ عَلَيَّ إِنَّكَ أَنْتَ التَّوَّابُ الرَّحِيمُ", "Dua ya Dhuha ya kuomba riziki na msamaha", listOf(PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Unaweza kuiswali ofisini, dukani au nyumbani kwa dakika 5 tu; ni siri kubwa ya utulivu na baraka kazini.",
            specialNotesEn = "Takes only 5 minutes in the morning and brings immense spiritual focus to the workday."
        ),
        PrayerHowToGuide(
            id = "istikhara",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Salat al-Istikhara (Guidance Prayer)",
            titleSw = "Swala ya Istikhara (Kuomba Ushauri wa Allah)",
            titleAr = "صَلَاةُ الِاسْتِخَارَةِ",
            rulingEn = "Recommended Sunnah for Decisions",
            rulingSw = "Sunnah ya Kuomba Kheri Katika Uamuzi",
            rakaatSummaryEn = "2 Sunnah Rakaa + Dua al-Istikhara",
            rakaatSummarySw = "Rakaa 2 za Sunnah + Dua ya Istikhara",
            timeWindowEn = "Any permissible time before deciding",
            timeWindowSw = "Muda wowote usio wa makatazo kabla ya uamuzi",
            niyyahAr = "أُصَلِّي سُنَّةَ الِاسْتِخَارَةِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Istikhara rakaa mbili kuomba kheri kwa Allah.",
            niyyahEn = "I intend to pray 2 Rakaa of Istikhara seeking Allah's guidance.",
            overviewEn = "When facing an important lawful choice (marriage, job, business, travel), pray 2 Rakaa and recite the Prophetic Dua al-Istikhara.",
            overviewSw = "Unapotaka kufanya uamuzi muhimu wa maisha (ndoa, kazi, biashara, safari, masomo), swali Rakaa 2 na usome Dua ya Istikhara kumkabidhi Allah uamuzi huo.",
            steps = listOf(
                PrayerStepDetail(1, "Pray 2 Non-Obligatory Rakaa", "Swali Rakaa 2 za Sunnah", "Perform Wudhu and pray 2 Rakaa of Sunnah with an open, unbiased heart ready to accept whichever path Allah facilitates.", "Tia udhu na swali Rakaa 2 za Sunnah kwa moyo uliotulia tayari kupokea lolote ambalo Allah atalipanga.", "قُلْ يَا أَيُّهَا الْكَافِرُونَ • قُلْ هُوَ اللَّهُ أَحَدٌ", "Ni vyema kusoma Al-Kafirun (1) na Al-Ikhlas (2)", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE)),
                PrayerStepDetail(2, "Recite Dua al-Istikhara & Name Your Matter", "Soma Dua ya Istikhara na Taja Jambo Lako", "After Salam (or before Salam), raise hands, praise Allah and send Salawat, then recite the Dua al-Istikhara and mention your specific decision.", "Baada ya kutoa salamu, inua mikono, mhimidi Allah na mswalie Mtume ﷺ, kisha soma Dua ya Istikhara ukiwaza jambo lako husika.", "اللَّهُمَّ إِنِّي أَسْتَخِيرُكَ بِعِلْمِكَ وَأَسْتَقْدِرُكَ بِقُدْرَتِكَ وَأَسْأَلُكَ مِنْ فَضْلِكَ الْعَظِيمِ...", "Allahumma inni astakhiruka bi-'ilmika wa astaqdiruka biqudratika...", listOf(PrayerPosture.SALAM_TURN, PrayerPosture.QUNUT_SUPPLICATION))
            ),
            specialNotesSw = "Istikhara haitegemei kuona ndoto tu; ishara yake kubwa ni wepesi wa jambo au kufungwa kwa njia na moyo wako kutulia baada ya kushauriana na wenye hekima.",
            specialNotesEn = "Istikhara does not require a dream; Allah answers by making the best path smooth or closing what is harmful."
        ),
        PrayerHowToGuide(
            id = "tawbah_hajah",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Salat al-Tawbah & Hajah",
            titleSw = "Swala ya Toba na Kuomba Haja",
            titleAr = "صَلَاةُ التَّوْبَةِ وَالْحَاجَةِ",
            rulingEn = "Sunnah of Repentance & Need",
            rulingSw = "Sunnah ya Kutubia na Kuomba Hitaji",
            rakaatSummaryEn = "2 Rakaa with sincere humility",
            rakaatSummarySw = "Rakaa 2 kwa Unyenyekevu Kamili",
            timeWindowEn = "Anytime when feeling remorse or deep need",
            timeWindowSw = "Wakati wowote unapohitaji toba au msaada wa Allah",
            niyyahAr = "أُصَلِّي رَكْعَتَيْنِ تَوْبَةً (أَوْ قَضَاءَ حَاجَةٍ) لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali rakaa mbili za Toba (au kuomba haja) kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa of repentance (or need) for Allah.",
            overviewEn = "Whenever one falls into sin or faces distress, making fresh Wudhu, praying 2 focused Rakaa, and asking Allah for forgiveness or relief opens the doors of mercy.",
            overviewSw = "Muumini anapokosea au kukabiliwa na uzito wa maisha, hutia udhu upya, akaswali Rakaa 2 kwa unyenyekevu na kumuomba Allah msamaha au wepesi.",
            steps = listOf(
                PrayerStepDetail(1, "Fresh Wudhu & 2 Humble Rakaa", "Udhu Mpya na Rakaa 2 za Unyenyekevu", "Perform thorough Wudhu, pray 2 Rakaa without rushing, pouring out remorse and hope during Sujud.", "Tia udhu mzuri, swali Rakaa 2 polepole bila haraka, ukiomba msamaha na msaada ndani ya Sijida.", "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ", "Rabbana zalamna anfusana wa in lam taghfir lana...", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.SUJUD_PROSTRATE)),
                PrayerStepDetail(2, "Sincere Istighfar & Resolve", "Istighfar ya Kweli na Azimio Jema", "After Salam, make Sayyidul Istighfar, commit to leaving the sin (and returning anyone's rights if applicable), and trust Allah's mercy.", "Baada ya salamu soma Sayyidul Istighfar, azimia kutorudia kosa, rudisha haki za watu kama zipo, na mtegemee Allah.", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ الَّذِي لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ وَأَتُوبُ إِلَيْهِ", "Astaghfirullaha al-'Adheem alladhi la ilaha illa Huwal-Hayyul-Qayyum wa atubu ilayh", listOf(PrayerPosture.SALAM_TURN, PrayerPosture.QUNUT_SUPPLICATION))
            ),
            specialNotesSw = "Allah ameahidi katika Hadithi sahihi kuwa mja akitia udhu, akaswali rakaa 2 na kuomba msamaha kwa ukweli, Allah humsamehe.",
            specialNotesEn = "Condition of true Tawbah: regret, stopping the sin immediately, resolving never to return, and restoring others' rights."
        ),
        PrayerHowToGuide(
            id = "kusuf",
            category = PrayerGuideCategory.SPECIAL,
            titleEn = "Eclipse Prayer (Kusuf & Khusuf)",
            titleSw = "Swala ya Kupatwa Jua / Mwezi",
            titleAr = "صَلَاةُ الْكُسُوفِ وَالْخُسُوفِ",
            rulingEn = "Emphasized Sunnah During Eclipse",
            rulingSw = "Sunnah Iliyotiliwa Mkazo Wakati wa Kupatwa",
            rakaatSummaryEn = "2 Rakaa (each has 2 Qiyams & 2 Rukuus!)",
            rakaatSummarySw = "Rakaa 2 (Kila Rakaa ina Qiyam 2 & Rukuu 2!)",
            timeWindowEn = "During solar or lunar eclipse until it clears",
            timeWindowSw = "Wakati wa kupatwa jua au mwezi hadi kunapofunguka",
            niyyahAr = "أُصَلِّي سُنَّةَ الْكُسُوفِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya kupatwa jua/mwezi rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa Sunnah of the Eclipse for Allah.",
            overviewEn = "A unique Prophetic prayer with TWO standings and TWO bowings inside EACH Rakaa, reminding believers of Allah's majesty.",
            overviewSw = "Hii ni swala ya kipekee ambapo KILA RAKAA ina visimamo 2 na rukuu 2 ndefu, ikituamsha kumwogopa na kumtukuza Allah.",
            steps = listOf(
                PrayerStepDetail(1, "1st Qiyam, 1st Rukuu, then 2nd Qiyam & 2nd Rukuu", "Qiyam ya 1, Rukuu ya 1, kisha Qiyam ya 2 & Rukuu ya 2", "In Rakaa 1: recite Al-Fatihah + long Surah, make long Rukuu, rise ('Sami'Allahu liman hamidah'), then WITHOUT going to Sujud, recite Al-Fatihah + shorter Surah AGAIN and make a 2nd Rukuu!", "Katika Rakaa ya 1: Soma Al-Fatihah + Sura ndefu, rukuu kwa muda mrefu, inuka, kisha BILA kwenda sijida soma tena Al-Fatihah + Sura, rukuu mara ya pili!", "سُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ وَلَا إِلَٰهَ إِلَّا اللَّهُ وَاللَّهُ أَكْبَرُ", "Kila rakaa ina rukuu 2 kabla ya kwenda sijida 2", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.ITIDAL_STAND, PrayerPosture.RUKUU_BOW)),
                PrayerStepDetail(2, "Two Long Sujuds, Repeat Pattern in Rakaa 2", "Sijida 2 Ndefu, kisha Rudia Rakaa ya 2", "Perform 2 long Sujuds, then repeat the exact 2-Qiyam + 2-Rukuu + 2-Sujud structure in Rakaa 2, followed by Tashahhud, Salam, and a reminder/charity.", "Fanya sijida 2 ndefu, kisha simama Rakaa ya 2 na urudie utaratibu uleule wa Qiyam 2 na Rukuu 2, halafu Tahiyatu, Salamu, Khutba, Dua na Sadaqa.", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "Ongeza istighfar, dhikr na kutoa sadaqa wakati wa kupatwa", listOf(PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.JULOOS_SIT, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Katika mikoa ya Tanzania (mfano Kupatwa Jua kusini mwa Tanzania), misikiti hutangaza 'As-Salatu Jami'ah' (bila adhana) kukusanya waumini kwa Swala ya Kusuf.",
            specialNotesEn = "Called with 'As-Salatu Jami'ah' (no Adhan) in congregation while the eclipse is visible."
        ),
        PrayerHowToGuide(
            id = "istisqa",
            category = PrayerGuideCategory.SPECIAL,
            titleEn = "Rain Prayer (Salat al-Istisqa)",
            titleSw = "Swala ya Kuomba Mvua (Istisqa)",
            titleAr = "صَلَاةُ الِاسْتِسْقَاءِ",
            rulingEn = "Sunnah During Drought",
            rulingSw = "Sunnah Wakati wa Ukame / Uhaba wa Mvua",
            rakaatSummaryEn = "2 Rakaa like Eid (7 + 5 Takbirs) + Khutbah",
            rakaatSummarySw = "Rakaa 2 kama Idd (Takbira 7 + 5) + Khutba ya Dua",
            timeWindowEn = "Open field during morning hours",
            timeWindowSw = "Uwanjani / Msikitini asubuhi wakati wa ukame",
            niyyahAr = "أُصَلِّي سُنَّةَ الِاسْتِسْقَاءِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Istisqa (kuomba mvua) rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa of Istisqa (seeking rain) for Allah.",
            overviewEn = "When drought strikes, the community gathers humbly in simple clothes after fasting, repentance, and charity to beg Allah for beneficial rain.",
            overviewSw = "Mvua zinapochelewa, Waislamu hujitokeza wakiwa na unyenyekevu, toba na sadaqa kuswali Rakaa 2 na kumuomba Allah mvua yenye kheri.",
            steps = listOf(
                PrayerStepDetail(1, "Humility, Repentance & Open Field", "Unyenyekevu, Toba na Kujitokeza", "Go out humbly in simple clothing, with elders and children, having repented and given charity.", "Toka kwa unyenyekevu kwa mavazi ya kawaida, ukiwa na wazee na watoto baada ya kufunga, kutubia na kutoa sadaqa.", "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا...", "Omba msamaha na rehema ya Allah", listOf(PrayerPosture.TAKBIR_RAISE, PrayerPosture.QIYAM_STANDING)),
                PrayerStepDetail(2, "2 Rakaa (7 + 5 Takbirs) & Khutbah", "Rakaa 2 (Takbira 7 + 5) na Khutba ya Dua", "Pray 2 Rakaa aloud with 7 & 5 Takbirs like Eid. In the Khutbah, turn towards Qibla, raise hands high, flip outer cloak/shuka as a sign of hope for change, and plead for gentle rain.", "Swali Rakaa 2 kama za Idd (Takbira 7 na 5). Kwenye Khutba, geukia Qibla, nyanyua mikono juu na geuza shuka/koti kama ishara ya kutumai mabadiliko ya hali.", "اللَّهُمَّ اسْقِنَا غَيْثًا مُغِيثًا مَرِيئًا نَافِعًا غَيْرَ ضَارٍّ عَاجِلًا غَيْرَ آجِلٍ", "Allahummas-qina ghaythan mughithan mari'an nafi'an ghayra darrin 'ajilan ghayra ajil", listOf(PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.QUNUT_SUPPLICATION))
            ),
            specialNotesSw = "Swala hii huswaliwa mara nyingi nchini Tanzania vipindi vya ukame mrefu ili kuomba mvua ya neema isiyoleta mafuriko.",
            specialNotesEn = "Specifically asks Allah for gentle, beneficial rain without harm."
        ),
        PrayerHowToGuide(
            id = "tahiyyat_masjid",
            category = PrayerGuideCategory.SUNNAH,
            titleEn = "Tahiyyatul Masjid & Sunnah of Wudhu",
            titleSw = "Tahiyyatul Masjid & Sunnah ya Udhu",
            titleAr = "تَحِيَّةُ الْمَسْجِدِ وَسُنَّةُ الْوُضُوءِ",
            rulingEn = "Recommended Sunnah",
            rulingSw = "Sunnah Iliyohimizwa",
            rakaatSummaryEn = "2 Rakaa upon entering Masjid or after Wudhu",
            rakaatSummarySw = "Rakaa 2 unapoingia Msikitini au baada ya Udhu",
            timeWindowEn = "Before sitting in the Masjid / right after Wudhu",
            timeWindowSw = "Kabla ya kukaa msikitini / mara baada ya kutia udhu",
            niyyahAr = "أُصَلِّي سُنَّةَ تَحِيَّةِ الْمَسْجِدِ رَكْعَتَيْنِ لِلَّهِ تَعَالَى",
            niyyahSw = "Nanuia kuswali Sunnah ya Tahiyyatul Masjid (au Sunnah ya Udhu) rakaa mbili kwa ajili ya Allah.",
            niyyahEn = "I intend to pray 2 Rakaa of Tahiyyatul Masjid for Allah.",
            overviewEn = "Out of honor for the House of Allah, pray 2 brief Rakaa before sitting down when entering a mosque—even if the Imam is delivering the Friday Khutbah.",
            overviewSw = "Kwa kuheshimu Nyumba ya Allah, unapo-ingia msikitini swali Rakaa 2 nyepesi kabla hujakaa—hata kama Imamu yuko juu ya mimbari akihutubu Ijumaa.",
            steps = listOf(
                PrayerStepDetail(1, "Enter With Right Foot & Pray Before Sitting", "Ingia kwa Mguu wa Kulia & Swali Kabla ya Kukaa", "Say the Masjid entry dua, walk calmly to a spot, and pray 2 brief Rakaa silently before taking your seat.", "Ingia kwa mguu wa kulia ukisema dua ya kuingia msikitini, kisha swali Rakaa 2 nyepesi kimya kabla ya kukaa.", "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ", "Allahummaf-tah li abwaba rahmatik (Dua ya kuingia msikitini)", listOf(PrayerPosture.QIYAM_STANDING, PrayerPosture.RUKUU_BOW, PrayerPosture.SUJUD_PROSTRATE, PrayerPosture.SALAM_TURN))
            ),
            specialNotesSw = "Kama Iqama tayari imekaliwa kwa swala ya Faradhi, unajiunga moja kwa moja na Swala ya Faradhi bila kuswali Tahiyyatul Masjid.",
            specialNotesEn = "If the congregational Fard prayer has started (Iqamah), join the congregation directly."
        )
    )
}
