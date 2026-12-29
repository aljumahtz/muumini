package com.example.data.content

import com.example.data.model.AppLanguage
import com.example.data.model.AudioTrackItem
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.DEFAULT_RECITERS
import com.example.data.model.GreetingAnimationPreset
import com.example.data.model.GreetingTemplate
import com.example.data.model.HajjStep
import com.example.data.model.ReciterOption
import com.example.data.model.SpecialMessage
import com.example.data.model.SurahInfo

object MessagesAndGuidesContent {

    val messageCategories = listOf(
        "All", "Sabr", "Shukr", "Tawakkul", "Forgiveness",
        "Parents", "Marriage", "Charity", "Mercy", "Friday", "Ramadan", "Eid"
    )

    fun messageCategoryLabel(cat: String, lang: AppLanguage): String {
        if (lang != AppLanguage.KISWAHILI) return cat
        return when (cat) {
            "All" -> "Zote"
            "Sabr" -> "Subira"
            "Shukr" -> "Shukrani"
            "Tawakkul" -> "Kumtegemea Allah"
            "Forgiveness" -> "Msamaha"
            "Parents" -> "Wazazi"
            "Marriage" -> "Ndoa"
            "Charity" -> "Sadaqa"
            "Mercy" -> "Huruma"
            "Friday" -> "Ijumaa"
            "Ramadan" -> "Ramadhani"
            "Eid" -> "Idi"
            else -> cat
        }
    }

    val specialMessages: List<SpecialMessage> = listOf(
        SpecialMessage(
            "m1", "Sabr", "Strength Through Patience", "Nguvu ya Subira",
            "بِالصَّبْرِ وَالْيَقِينِ",
            "Every quiet season of patience is cultivating strength you will thank Allah for tomorrow. Trust His timing; no tear shed in sincere prayer is ever lost.",
            "Kila kipindi cha subira kinakujengea nguvu utakazomshukuru Mwenyezi Mungu kesho. Amini muda Wake; hakuna chozi la dua ya dhati linalopotea."
        ),
        SpecialMessage(
            "m2", "Shukr", "Count Quiet Blessings", "Hesabu Neema Zilizofichika",
            "الْحَمْدُ لِلَّهِ دَائِمًا",
            "Before asking for what is next, pause and thank Allah for the answered prayers you are already living today — your breath, your loved ones, and your peace.",
            "Kabla ya kuomba mengine, simama kidogo umshukuru Mwenyezi Mungu kwa dua zilizokwisha jibiwa unazoishi nazo leo — pumzi yako, wapendwa wako na amani yako."
        ),
        SpecialMessage(
            "m3", "Tawakkul", "Tie Your Camel & Trust Allah", "Fanya Juhudi na Mtegemee Allah",
            "تَوَكَّلْ عَلَى اللَّهِ",
            "Tawakkul is not stepping back; it is doing your honest best with a calm heart, knowing the outcome rests in the hands of the Most Wise.",
            "Tawakkul si kukata tamaa; ni kufanya bidii yako kwa moyo tulivu, ukijua matokeo yako mikononi mwa Mwenye Hekima."
        ),
        SpecialMessage(
            "m4", "Friday", "Jumu'ah Mubarak Reflection", "Tafakari ya Ijumaa Kareem",
            "جُمُعَةٌ مُبَارَكَةٌ",
            "May this blessed Friday illuminate your home with peace, answer your silent prayers, forgive your shortcomings, and surround your family with barakah.",
            "Ijumaa hii yenye baraka iangaze nyumba yako kwa amani, ijibu dua zako za moyoni, ikusamehe mapungufu yako na izunguke familia yako kwa baraka."
        ),
        SpecialMessage(
            "m5", "Parents", "Honoring Mother & Father", "Kuwaheshimu Wazazi",
            "بِرُّ الْوَالِدَيْنِ",
            "A soft word, a gentle call, and a sincere prayer for our parents are among the sweetest doors to mercy and barakah in this life.",
            "Neno laini, simu ya upendo, na dua ya dhati kwa wazazi wetu ni miongoni mwa milango mitamu ya rehema na baraka duniani."
        ),
        SpecialMessage(
            "m6", "Marriage", "A Home Built on Mercy", "Nyumba Iliyojengwa kwa Rehema",
            "مَوَدَّةً وَرَحْمَةً",
            "May Allah bless every marriage with affection, gentle speech, mutual forgiveness, and steadfast faith through every season.",
            "Mwenyezi Mungu abariki kila ndoa kwa mapenzi, kauli njema, kusameheana na imani thabiti katika kila hali."
        ),
        SpecialMessage(
            "m7", "Forgiveness", "A Heart Made Light", "Moyo Mwepesi wa Kusamehe",
            "عَفَا اللَّهُ عَنَّا",
            "Letting go of bitterness does not erase the past — it frees your heart to receive Allah's mercy and step lighter into the future.",
            "Kusamehe hakufuti yaliyopita — kunauacha huru moyo wako kupokea rehema za Mwenyezi Mungu na kusonga mbele kwa amani."
        ),
        SpecialMessage(
            "m8", "Charity", "Give With Gentle Hands", "Toa kwa Mikono Mipole",
            "الصَّدَقَةُ نُورٌ",
            "A kind word, shared meal, or quiet donation never diminishes your wealth — it purifies your heart and shades you when you need it most.",
            "Neno zuri, chakula ulichoshiriki au mchango wa siri haupunguzi mali — unatwaharisha moyo na kuwa kivuli chako siku ya mahitaji."
        ),
        SpecialMessage(
            "m9", "Ramadan", "Hearts Renewed in Ramadan", "Nyoyo Zinazohuishwa Ramadhani",
            "رَمَضَانُ كَرِيمٌ",
            "May this Ramadan soften every hardened heart, bring healing to the hurting, unify families, and draw us closer to the Quran every single night.",
            "Ramadhani hii ilainishe kila moyo, ilete uponyaji kwa wenye maumivu, iunganishe familia na itusogeze karibu na Qur'ani kila usiku."
        ),
        SpecialMessage(
            "m10", "Eid", "Joy Shared With All", "Furaha ya Idi Inayoshirikiwa",
            "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ",
            "Eid is sweetest when we remember the lonely, embrace our elders, delight the children, and thank Allah together for His endless grace.",
            "Idi huwa tamu zaidi tunapowakumbuka wakiwa peke yao, kuwakumbatia wazee wetu, kuwafurahisha watoto na kumshukuru Mwenyezi Mungu pamoja."
        ),
        SpecialMessage(
            "m11", "Mercy", "Be Gentle to One Another", "Kuwa Mpole kwa Wengine",
            "ارْحَمُوا تُرْحَمُوا",
            "You never know what quiet burden another soul is carrying. Let your words always leave people lighter, calmer, and closer to hope.",
            "Huwezi kujua mzigo gani moyo wa mwingine unabeba. Acha maneno yako yawape watu wepesi, utulivu na matumaini."
        )
    )

    val occasionOptions = listOf(
        "Idi el Fitr",
        "Idi el Hajj",
        "Ijumaa Kareem",
        "Ramadhani Kareem",
        "Mwaka Mpya wa Kiislamu",
        "Laylatul Qadr",
        "Siku ya Arafah",
        "Hijja Mabruur",
        "Umra Maqbul",
        "Ndoa ya Kiislamu",
        "Aqeeqah / Mtoto",
        "Dua ya Kila Siku",
        "Pole / Shifaa"
    )

    val recipientOptions = listOf(
        "Familia", "Wazazi", "Marafiki", "Mke / Mume", "Watoto", "Walimu / Masheikh", "Jamaa & Jamii"
    )

    val greetingTemplates: List<GreetingTemplate> = listOf(
        GreetingTemplate(
            "t_eid_fitr", "Idi el Fitr", "Familia",
            "Radiant Eid al-Fitr", "Idi el Fitr Njema",
            "عِيدُ الفِطْرِ مُبَارَكٌ",
            "Taqabbal Allahu minna wa minkum! May Allah accept our fasting, prayers, and charity, and fill your home with lasting peace, joy, and abundant barakah.",
            "Taqabbal Allahu minna wa minkum! Mwenyezi Mungu apokee funga zetu, swala na sadaqa zetu, na aijaze nyumba yenu amani, furaha na baraka tele.",
            "تَقَبَّلَ اللَّهُ مِنَّا وَمِنْكُمْ صَالِحَ الأَعْمَالِ، وَكُلُّ عَامٍ وَأَنْتُمْ بِخَيْرٍ وَسَعَادَةٍ.",
            CardBackgroundStyle.EMERALD_LANTERNS, GreetingAnimationPreset.LANTERN_GLOW
        ),
        GreetingTemplate(
            "t_jumuah", "Ijumaa Kareem", "Marafiki",
            "Blessed Friday Wishes", "Ijumaa Kareem",
            "جُمُعَةٌ مُبَارَكَةٌ",
            "Wishing you a peaceful and blessed Jumu'ah. May Allah answer your heartfelt prayers, grant ease in your affairs, and shine light upon your week ahead.",
            "Nakutakia Ijumaa yenye amani na baraka. Mwenyezi Mungu ajibu dua zako, akufanyie wepesi katika riziki na aangaze wiki yako.",
            "جُمُعَةٌ مُبَارَكَةٌ، طَيَّبَ اللَّهُ أَيَّامَكُمْ بِذِكْرِهِ وَبَارَكَ فِي أَرْزَاقِكُمْ.",
            CardBackgroundStyle.GOLD_DAWN, GreetingAnimationPreset.GOLDEN_PARTICLES
        ),
        GreetingTemplate(
            "t_ramadan", "Ramadhani Kareem", "Familia",
            "Serene Ramadan Kareem", "Ramadhani Kareem",
            "رَمَضَانُ كَرِيمٌ",
            "Ramadan Mubarak! May this sacred month bring tranquility to your heart, sweetness to your prayers, and boundless mercy to you and your loved ones.",
            "Ramadhani Kareem! Mwezi huu mtukufu ulete utulivu moyoni mwako, ladha katika swala na Tarawehe zako, na rehema nyingi kwako na wapendwa wako.",
            "رَمَضَانُ مُبَارَكٌ، أَعَادَهُ اللَّهُ عَلَيْنَا وَعَلَيْكُمْ بِالْيُمْنِ وَالْإِيمَانِ وَالسَّلَامَةِ.",
            CardBackgroundStyle.NIGHT_MOSQUE, GreetingAnimationPreset.CRESCENT_STARLIGHT
        ),
        GreetingTemplate(
            "t_eid_adha", "Idi el Hajj", "Jamaa & Jamii",
            "Blessed Eid al-Adha", "Idi el Hajj Njema",
            "عِيدُ الأَضْحَى مُبَارَكٌ",
            "May the spirit of sacrifice, gratitude, and devotion fill our community with warmth. Wishing you and your family a joyous Eid al-Adha!",
            "Moyo wa kujitolea, shukrani na ibada uijaze jamii yetu upendo. Nakutakia wewe na familia yako Idi el Hajj yenye furaha na baraka!",
            "عِيدُ أَضْحَى مُبَارَكٌ، جَعَلَ اللَّهُ أَيَّامَكُمْ فَرَحًا وَبَرَكَةً.",
            CardBackgroundStyle.EMERALD_LANTERNS, GreetingAnimationPreset.CRESCENT_STARLIGHT
        ),
        GreetingTemplate(
            "t_parents", "Dua ya Kila Siku", "Wazazi",
            "Love & Dua for Parents", "Upendo na Dua kwa Wazazi",
            "بَارَكَ اللَّهُ فِيكُمَا",
            "Thank you for your endless prayers, patience, and gentle sacrifices. May Allah grant you strong health, serenity, and endless mercy in both worlds.",
            "Asanteni kwa dua zenu zisizokoma, subira na kujitolea kwenu. Mwenyezi Mungu awape afya njema, utulivu na rehema nyingi duniani na Akhera.",
            "حَفِظَكُمَا اللَّهُ وَأَطَالَ فِي عُمُرِكُمَا بِالصِّحَّةِ وَالْعَافِيَةِ.",
            CardBackgroundStyle.GOLD_DAWN, GreetingAnimationPreset.GOLDEN_PARTICLES
        ),
        GreetingTemplate(
            "t_new_year", "Mwaka Mpya wa Kiislamu", "Marafiki",
            "Peaceful Hijri New Year", "Mwaka Mpya wa Kiislamu",
            "سَنَةٌ هِجْرِيَّةٌ مُبَارَكَةٌ",
            "May this new Hijri year open fresh doors of guidance, wholesome provision, good health, and joyful moments for you and your family.",
            "Mwaka huu mpya wa Hijria ufungue milango mipya ya uongofu, riziki ya halali, afya njema na furaha kwako na familia yako.",
            "كُلُّ عَامٍ وَأَنْتُمْ إِلَى اللَّهِ أَقْرَبُ وَبِخَيْرٍ وَعَافِيَةٍ.",
            CardBackgroundStyle.QURAN_LATTICE, GreetingAnimationPreset.LANTERN_GLOW
        ),
        GreetingTemplate(
            "t_wedding", "Ndoa ya Kiislamu", "Mke / Mume",
            "Barakah on Your Nikah", "Baraka Katika Ndoa Yenu",
            "بَارَكَ اللَّهُ لَكُمَا",
            "BarakAllahu lakuma wa baraka 'alaykuma wa jama'a baynakuma fi khayr. Wishing you a lifelong journey filled with mercy, friendship, and faith.",
            "BarakAllahu lakuma wa baraka 'alaykuma! Mwenyezi Mungu awabariki na awaunganishe katika kheri, upendo, heshima na imani thabiti.",
            "بَارَكَ اللَّهُ لَكُمَا وَبَارَكَ عَلَيْكُمَا وَجَمَعَ بَيْنَكُمَا فِي خَيْرٍ.",
            CardBackgroundStyle.GOLD_DAWN, GreetingAnimationPreset.GOLDEN_PARTICLES
        ),
        GreetingTemplate(
            "t_hajj", "Hijja Mabruur", "Familia",
            "Hajj Mabroor Wishes", "Hongera za Hijja Mabruur",
            "حَجٌّ مَبْرُورٌ وَسَعْيٌ مَشْكُورٌ",
            "May Allah accept your sacred pilgrimage, reward every step of your Sa'i, forgive your sins, and return you safely home with renewed light.",
            "Mwenyezi Mungu apokee Hijja yako, amlipe kila hatua ya Sa'i yako, akusamehe dhambi na akurejeshe salama nyumbani Tanzania.",
            "حَجٌّ مَبْرُورٌ وَسَعْيٌ مَشْكُورٌ وَذَنْبٌ مَغْفُورٌ.",
            CardBackgroundStyle.NIGHT_MOSQUE, GreetingAnimationPreset.CRESCENT_STARLIGHT
        )
    )

    val hajjUmrahSteps: List<HajjStep> = listOf(
        HajjStep(
            1, "Both", "Rukn (Essential)", "Nguzo (Lazima)",
            "Ihram & Intention (Niyyah)", "Ihram na Nia",
            "Before passing the Miqat boundary, perform ghusl, wear clean Ihram garments (men: two unstitched white cloths; women: modest everyday dress), and make the intention for Umrah or Hajj.",
            "Kabla ya kuvuka mpaka wa Miqat, oga ghusl, vaa mavazi ya Ihram (wanaume mashuka mawili meupe yasiyoshonwa; wanawake mavazi ya heshima) na utie nia ya Umra au Hijja.",
            "لَبَّيْكَ اللَّهُمَّ عُمْرَةً / لَبَّيْكَ اللَّهُمَّ حَجًّا",
            "Labbayka Allahumma 'Umratan / Labbayka Allahumma Hajjan.",
            "Nguzo kuu ya Hijja na Umra."
        ),
        HajjStep(
            2, "Both", "Sunnah (Recommended)", "Sunnah",
            "Reciting the Talbiyah", "Kusema Talbiyah",
            "Proclaim the Talbiyah continuously on the way to Makkah until beginning Tawaf (for Umrah) or stoning Jamarat al-Aqabah (for Hajj).",
            "Soma Talbiyah kwa sauti na wingi njiani kuelekea Makka mpaka unapoanza Tawaf (kwa Umra) au kutupa mawe Jamratul Aqabah (kwa Hijja).",
            "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ، لَبَّيْكَ لَا شَرِيكَ لَكَ لَبَّيْكَ",
            "Labbayk Allahumma labbayk, labbayka la sharika laka labbayk.",
            "Sahih al-Bukhari 1549"
        ),
        HajjStep(
            3, "Both", "Rukn (Essential)", "Nguzo (Lazima)",
            "Tawaf Around the Kaaba", "Tawaf Kuzunguka Al-Kaaba",
            "Circle the Kaaba seven times counter-clockwise starting and ending at the Black Stone (Hajar al-Aswad). Afterward, pray two rak'ahs behind Maqam Ibrahim if possible.",
            "Zunguka Al-Kaaba mara saba kuanzia Jiwe Jeusi (Hajar al-Aswad) upande wa kushoto, kisha swali rakaa mbili nyuma ya Maqam Ibrahim ikiwezekana.",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
            "Husomwa kati ya Rukn al-Yamani na Hajar al-Aswad (Abu Dawud 1892)."
        ),
        HajjStep(
            4, "Both", "Rukn (Essential)", "Nguzo (Lazima)",
            "Sa'i Between Safa & Marwah", "Sa'i baina ya Safa na Marwa",
            "Walk seven lengths beginning at Mount Safa and concluding at Mount Marwah, remembering Allah and making sincere supplication.",
            "Tembea mizunguko saba kuanzia mlima Safa na kumalizia Marwa ukimdhukuru Mwenyezi Mungu na kuomba dua kwa wingi.",
            "إِنَّ الصَّفَا وَالْمَرْوَةَ مِن شَعَائِرِ اللَّهِ",
            "Innas-Safa wal-Marwata min sha'a'irillah.",
            "Qur'ani 2:158 — Nguzo katika Umra na Hijja."
        ),
        HajjStep(
            5, "Umrah", "Wajib (Obligatory)", "Wajib",
            "Halq or Taqsir (Exit Umrah)", "Kunyoa au Kupunguza Nywele",
            "Men shave their head (Halq, preferred) or trim evenly (Taqsir). Women trim approximately a fingertip's length from the ends of their hair. This completes Umrah.",
            "Wanaume hunyoa kichwa chote (Halq, bora zaidi) au hupunguza sawa. Wanawake hupunguza kiasi cha ncha ya kidole kutoka ncha za nywele. Hii hukamilisha Umra.",
            "الْحَمْدُ لِلَّهِ الَّذِي بِنِعْمَتِهِ تَتِمُّ الصَّالِحَاتُ",
            "Alhamdu lillahil-ladhi bi ni'matihi tatimmus-salihat.",
            "Zingatia maelekezo ya walimu wa Hijja kuhusu urefu wa kupunguza."
        ),
        HajjStep(
            6, "Hajj", "Rukn (Essential)", "Nguzo Kuu",
            "Standing at Arafah (9th Dhu al-Hijjah)", "Kusimama Arafah (9 Dhul Hijjah)",
            "The pinnacle of Hajj. Pray Dhuhr and Asr combined and devote the afternoon to humble remembrance, repentance, and heartfelt dua until sunset.",
            "Kilele cha Hijja. Swali Adhuhuri na Alasiri kwa pamoja (Jam'u Taqdim) kisha dumu katika dua, toba na istighfar mpaka kuzama jua.",
            "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ",
            "La ilaha illallahu wahdahu la sharika lah, lahul-mulku wa lahul-hamd, wa Huwa 'ala kulli shay'in qadir.",
            "Dua bora siku ya Arafah (Tirmidhi 3585)."
        ),
        HajjStep(
            7, "Hajj", "Wajib (Obligatory)", "Wajib",
            "Night at Muzdalifah", "Kulala Muzdalifah",
            "After sunset on Arafah, travel calmly to Muzdalifah, pray Maghrib and Isha combined, rest overnight, and gather small pebbles for Mina.",
            "Baada ya Magharibi nenda Muzdalifah kwa utulivu, swali Magharibi na Ishaa kwa pamoja, pumzika usiku na okota vijiwe vya Mina.",
            "اللَّهُمَّ بَلِّغْنِي مَقَامًا مَحْمُودًا",
            "Kumbuka Allah katika Mash'ar al-Haram (Qur'ani 2:198).",
            "Wajib; ruhusa zipo kwa wazee na wagonjwa."
        ),
        HajjStep(
            8, "Hajj", "Wajib (Obligatory)", "Wajib",
            "Stoning Jamarat, Sacrifice & Mina", "Kupiga Mawe Mina na Kuchinja",
            "On 10th Dhu al-Hijjah, stone Jamarat al-Aqabah with seven pebbles, offer the Hady sacrifice if applicable, shave/trim hair, perform Tawaf al-Ifadah, and stay the Days of Tashriq in Mina.",
            "Tarehe 10 Dhul Hijjah piga mawe saba Jamratul Aqabah, chinja Hady (kama ni Tamattu/Qiran), nyoa/punguza nywele, fanya Tawaf al-Ifadah na lala Mina siku za Tashriq.",
            "بِسْمِ اللَّهِ، اللَّهُ أَكْبَرُ",
            "Bismillah, Allahu Akbar (kwa kila kijiwe).",
            "Fuata ratiba ya usalama ya msafara wako wa Hijja."
        )
    )

    fun buildTrackForSurah(
        surah: SurahInfo,
        reciter: ReciterOption = DEFAULT_RECITERS.first(),
        lang: AppLanguage = AppLanguage.KISWAHILI
    ): AudioTrackItem {
        val padded = String.format("%03d", surah.number)
        val primaryUrl = "${reciter.serverBaseUrl}$padded.mp3"
        val fallbacks = DEFAULT_RECITERS
            .map { "${it.serverBaseUrl}$padded.mp3" }
            .filter { it != primaryUrl }
        val subtitle = if (lang == AppLanguage.KISWAHILI) {
            "${surah.meaningSwahili} • Aya ${surah.ayahCount}"
        } else {
            "${surah.meaningEnglish} • ${surah.ayahCount} Ayahs"
        }
        val titlePrefix = if (lang == AppLanguage.KISWAHILI) "Sura" else "Surah"
        return AudioTrackItem(
            id = "${reciter.id}_surah_${surah.number}",
            title = "$titlePrefix ${surah.nameEnglish}",
            subtitle = subtitle,
            reciter = if (lang == AppLanguage.KISWAHILI) reciter.nameSw else reciter.nameEn,
            category = if (surah.number >= 78) "Juz Amma" else "Tilawa",
            streamUrl = primaryUrl,
            surahNumber = surah.number,
            fallbackUrls = fallbacks
        )
    }

    fun buildAllSurahTracks(
        reciter: ReciterOption = DEFAULT_RECITERS.first(),
        lang: AppLanguage = AppLanguage.KISWAHILI
    ): List<AudioTrackItem> = QuranContent.allSurahs.map { buildTrackForSurah(it, reciter, lang) }
}
