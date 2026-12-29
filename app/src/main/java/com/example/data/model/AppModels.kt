package com.example.data.model

enum class AppLanguage(val code: String, val label: String, val nativeLabel: String, val isRtl: Boolean) {
    ENGLISH("en", "English", "English", false),
    KISWAHILI("sw", "Kiswahili", "Kiswahili", false),
    ARABIC("ar", "Arabic", "العربية", true)
}

enum class ThemeMode(val labelEn: String, val labelSw: String, val labelAr: String) {
    SYSTEM("System", "Mfumo wa Simu", "تلقائي"),
    LIGHT("Light", "Mwanga", "فاتح"),
    DARK("Dark", "Giza", "داكن");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.KISWAHILI -> labelSw
        AppLanguage.ARABIC -> labelAr
    }
}

enum class AnimationQuality(val labelEn: String, val labelSw: String, val labelAr: String) {
    LOW("Low (Battery Saver)", "Chini (Hifadhi Betri)", "منخفض (توفير البطارية)"),
    MEDIUM("Balanced", "Wastani", "متوازن"),
    HIGH("High (Full Particles)", "Juu (Mwangaza Kamili)", "عالي (تأثيرات كاملة)");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.KISWAHILI -> labelSw
        AppLanguage.ARABIC -> labelAr
    }
}

enum class PrayerMethod(
    val id: String,
    val aladhanId: Int,
    val labelEn: String,
    val labelSw: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIsInterval: Boolean = false,
    val ishaIntervalMinutes: Int = 90
) {
    EGYPT(
        "egypt", 5,
        "Egyptian Authority (East Africa / TZ)",
        "Misri / Afrika Mashariki (Tanzania)",
        19.5, 17.5
    ),
    MWL(
        "mwl", 3,
        "Muslim World League",
        "Rabitat al-Alam al-Islami (MWL)",
        18.0, 17.0
    ),
    UMM_AL_QURA(
        "umm_al_qura", 4,
        "Umm al-Qura (Makkah)",
        "Umm al-Qura (Makka)",
        18.5, 0.0, true, 90
    ),
    KARACHI(
        "karachi", 1,
        "Univ. of Islamic Sciences, Karachi",
        "Chuo cha Karachi",
        18.0, 18.0
    ),
    ISNA(
        "isna", 2,
        "ISNA (North America)",
        "ISNA (Amerika)",
        15.0, 15.0
    );

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KISWAHILI) labelSw else labelEn
}

enum class AsrSchool(
    val id: String,
    val aladhanSchool: Int,
    val labelEn: String,
    val labelSw: String,
    val shadowFactor: Int
) {
    SHAFI("shafi", 0, "Shafi'i (East Africa / Standard)", "Shafi'i (Tanzania / Kawaida)", 1),
    HANAFI("hanafi", 1, "Hanafi", "Hanafi", 2);

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KISWAHILI) labelSw else labelEn
}

data class PrayerLocation(
    val id: String,
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double
)

val PRESET_LOCATIONS = listOf(
    PrayerLocation("dar", "Dar es Salaam", "Tanzania", -6.7924, 39.2083, 3.0),
    PrayerLocation("zanzibar", "Zanzibar (Mji Mkongwe)", "Tanzania", -6.1659, 39.2026, 3.0),
    PrayerLocation("pemba", "Pemba (Chake Chake)", "Tanzania", -5.2459, 39.7666, 3.0),
    PrayerLocation("dodoma", "Dodoma", "Tanzania", -6.1630, 35.7516, 3.0),
    PrayerLocation("arusha", "Arusha", "Tanzania", -3.3869, 36.6830, 3.0),
    PrayerLocation("mwanza", "Mwanza", "Tanzania", -2.5164, 32.9175, 3.0),
    PrayerLocation("tanga", "Tanga", "Tanzania", -5.0689, 39.0987, 3.0),
    PrayerLocation("morogoro", "Morogoro", "Tanzania", -6.8278, 37.6591, 3.0),
    PrayerLocation("mbeya", "Mbeya", "Tanzania", -8.9094, 33.4608, 3.0),
    PrayerLocation("bagamoyo", "Bagamoyo", "Tanzania", -6.4422, 38.9042, 3.0),
    PrayerLocation("kilwa", "Kilwa Masoko", "Tanzania", -8.9333, 39.5167, 3.0),
    PrayerLocation("mafia", "Kisiwa cha Mafia", "Tanzania", -7.9167, 39.6667, 3.0),
    PrayerLocation("moshi", "Moshi", "Tanzania", -3.3349, 37.3404, 3.0),
    PrayerLocation("tabora", "Tabora", "Tanzania", -5.0162, 32.8266, 3.0),
    PrayerLocation("kigoma", "Kigoma", "Tanzania", -4.8769, 29.6267, 3.0),
    PrayerLocation("mtwara", "Mtwara", "Tanzania", -10.2676, 40.1836, 3.0),
    PrayerLocation("lindi", "Lindi", "Tanzania", -9.9971, 39.7165, 3.0),
    PrayerLocation("bukoba", "Bukoba", "Tanzania", -1.3316, 31.8122, 3.0),
    PrayerLocation("musoma", "Musoma", "Tanzania", -1.5000, 33.8000, 3.0),
    PrayerLocation("shinyanga", "Shinyanga", "Tanzania", -3.6619, 33.4231, 3.0),
    PrayerLocation("kahama", "Kahama (Shinyanga)", "Tanzania", -3.8375, 32.6000, 3.0),
    PrayerLocation("iringa", "Iringa", "Tanzania", -7.7700, 35.6900, 3.0),
    PrayerLocation("songea", "Songea", "Tanzania", -10.6833, 35.6500, 3.0),
    PrayerLocation("singida", "Singida", "Tanzania", -4.8167, 34.7500, 3.0),
    PrayerLocation("sumbawanga", "Sumbawanga", "Tanzania", -7.9667, 31.6167, 3.0),
    PrayerLocation("babati", "Babati", "Tanzania", -4.2167, 35.7500, 3.0),
    PrayerLocation("kibaha", "Kibaha", "Tanzania", -6.7667, 38.9167, 3.0),
    PrayerLocation("mombasa", "Mombasa", "Kenya", -4.0435, 39.6682, 3.0),
    PrayerLocation("nairobi", "Nairobi", "Kenya", -1.2921, 36.8219, 3.0),
    PrayerLocation("makkah", "Makkah al-Mukarramah", "Saudi Arabia", 21.4225, 39.8262, 3.0),
    PrayerLocation("madinah", "Madinah al-Munawwarah", "Saudi Arabia", 24.4672, 39.6111, 3.0)
)

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameEn: String,
    val monthNameSw: String,
    val monthNameAr: String
) {
    fun format(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> "$day $monthNameEn $year AH"
        AppLanguage.KISWAHILI -> "$day $monthNameSw $year H"
        AppLanguage.ARABIC -> "$day $monthNameAr $year هـ"
    }
}

data class PrayerTimeEntry(
    val id: String,
    val nameEn: String,
    val nameSw: String,
    val nameAr: String,
    val hour: Int,
    val minute: Int,
    val isNext: Boolean = false,
    val isCurrent: Boolean = false,
    val isNotificationPrayer: Boolean = true
) {
    fun formattedTime(): String = String.format("%02d:%02d", hour, minute)
    fun displayName(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> nameEn
        AppLanguage.KISWAHILI -> nameSw
        AppLanguage.ARABIC -> nameAr
    }
}

data class IslamicEventItem(
    val id: String,
    val titleEn: String,
    val titleSw: String,
    val titleAr: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val descriptionEn: String,
    val descriptionSw: String,
    val daysAway: Int,
    val isOptional: Boolean = false,
    val recommendedOccasion: String = "Idi el Fitr",
    val statusNoteEn: String = "Calendar date — confirm BAKWATA / Mufti Zanzibar",
    val statusNoteSw: String = "Tarehe ya Hijria — thibitisha na BAKWATA / Mufti Zanzibar",
    val gregorianDateLabel: String = ""
) {
    fun title(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.KISWAHILI -> titleSw
        AppLanguage.ARABIC -> titleAr
    }
    fun description(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> descriptionEn
        AppLanguage.KISWAHILI -> descriptionSw
        AppLanguage.ARABIC -> descriptionEn
    }
    fun statusNote(lang: AppLanguage) = if (lang == AppLanguage.KISWAHILI) statusNoteSw else statusNoteEn
}

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val meaningSwahili: String,
    val ayahCount: Int,
    val revelationType: String, // "Makki" or "Madani"
    val startJuz: Int,
    val hasOfflineText: Boolean = false
)

data class AyahItem(
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabic: String,
    val english: String,
    val swahili: String
)

enum class DuaSourceType(val labelEn: String, val labelSw: String, val labelAr: String) {
    QURANIC("Quranic Supplication", "Dua ya Qur'ani", "دعاء قرآني"),
    PROPHETIC("Authentic Prophetic Dua", "Dua ya Mtume ﷺ (Sahih)", "دعاء نبوي صحيح"),
    APPROVED("Approved Supplication", "Dua Iliyopendekezwa", "دعاء مأثور")
}

data class DuaItem(
    val id: String,
    val category: String,
    val titleEn: String,
    val titleSw: String,
    val titleAr: String,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val swahili: String,
    val sourceReference: String,
    val explanationEn: String,
    val sourceType: DuaSourceType,
    val explanationSw: String = explanationEn
) {
    fun explanation(lang: AppLanguage): String = if (lang == AppLanguage.KISWAHILI) explanationSw else explanationEn
}

data class HadithItem(
    val id: String,
    val collection: String,
    val book: String,
    val number: String,
    val arabic: String,
    val english: String,
    val swahili: String,
    val authenticity: String,
    val topic: String
)

data class AllahName(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningSw: String,
    val explanationEn: String,
    val explanationSw: String = explanationEn
)

data class SpecialMessage(
    val id: String,
    val category: String,
    val titleEn: String,
    val titleSw: String,
    val arabicAccent: String,
    val messageEn: String,
    val messageSw: String,
    val isScripturalQuote: Boolean = false,
    val referenceNoteEn: String = "Inspirational Islamic reflection",
    val referenceNoteSw: String = "Tafakari na nasaha za Kiislamu"
) {
    fun referenceNote(lang: AppLanguage) = if (lang == AppLanguage.KISWAHILI) referenceNoteSw else referenceNoteEn
}

data class GreetingTemplate(
    val id: String,
    val occasion: String,
    val recipientCategory: String,
    val titleEn: String,
    val titleSw: String,
    val arabicHeadline: String,
    val messageEn: String,
    val messageSw: String,
    val messageAr: String,
    val style: CardBackgroundStyle,
    val animationPreset: GreetingAnimationPreset
)

enum class CardBackgroundStyle(val labelEn: String, val labelSw: String) {
    EMERALD_LANTERNS("Emerald Lanterns", "Taa za Zamaradi"),
    GOLD_DAWN("Golden Dawn", "Alfajiri ya Dhahabu"),
    NIGHT_MOSQUE("Midnight Mosque", "Msikiti Usiku"),
    QURAN_LATTICE("Gold Lattice", "Nakshi za Dhahabu");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KISWAHILI) labelSw else labelEn
}

enum class GreetingAnimationPreset(val labelEn: String, val labelSw: String) {
    LANTERN_GLOW("Swinging Lanterns", "Taa Zinazoyumba"),
    CRESCENT_STARLIGHT("Crescent & Stars", "Mwezi na Nyota"),
    GOLDEN_PARTICLES("Golden Sparkles", "Cheche za Dhahabu"),
    CALM_STILL("Serene Still", "Utulivu Bila Mwendo");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.KISWAHILI) labelSw else labelEn
}

data class HajjStep(
    val stepNumber: Int,
    val type: String, // "Umrah", "Hajj", "Both"
    val rulingBadge: String,
    val rulingBadgeSw: String,
    val titleEn: String,
    val titleSw: String,
    val descriptionEn: String,
    val descriptionSw: String,
    val arabicSupplication: String,
    val transliteration: String,
    val referenceNote: String
)

data class ReciterOption(
    val id: String,
    val nameEn: String,
    val nameSw: String,
    val serverBaseUrl: String
)

val DEFAULT_RECITERS = listOf(
    ReciterOption("afs", "Mishary Rashid Alafasy", "Sheikh Mishary Rashid Alafasy", "https://server8.mp3quran.net/afs/"),
    ReciterOption("husr", "Mahmoud Khalil Al-Husary", "Sheikh Mahmoud Khalil Al-Husary", "https://server13.mp3quran.net/husr/"),
    ReciterOption("basit", "Abdul Basit Abdul Samad", "Sheikh Abdul Basit Abdul Samad", "https://server7.mp3quran.net/basit/"),
    ReciterOption("maher", "Maher Al-Muaiqly", "Sheikh Maher Al-Muaiqly", "https://server12.mp3quran.net/maher/"),
    ReciterOption("s_gmd", "Saad Al-Ghamdi", "Sheikh Saad Al-Ghamdi", "https://server7.mp3quran.net/s_gmd/")
)

data class AudioTrackItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val reciter: String,
    val category: String,
    val streamUrl: String,
    val surahNumber: Int? = null,
    val fallbackUrls: List<String> = emptyList(),
    val licenseNote: String = "Tilawa ya Qur'ani Tukufu (MP3Quran)"
)

enum class PrayerGuideCategory(
    val labelEn: String,
    val labelSw: String,
    val labelAr: String
) {
    ALL("All", "Zote", "الكل"),
    FARADHI("5 Daily Prayers", "Swala 5 za Faradhi", "الصلوات الخمس"),
    CONGREGATION("Jumu'ah & Eid", "Ijumaa na Idd", "الجمعة والعيدين"),
    SUNNAH("Sunnah & Night", "Sunnah na Usiku", "النوافل والقيام"),
    SPECIAL("Janazah, Safar & Eclipse", "Maiti, Safari & Maalum", "الجنازة والسفر والكسوف");

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.KISWAHILI -> labelSw
        AppLanguage.ARABIC -> labelAr
    }
}

enum class PrayerPosture(
    val labelSw: String,
    val labelEn: String
) {
    WUDHU_HANDS("Kuosha Mikono na Uso", "Washing Hands & Face"),
    WUDHU_ARMS_HEAD("Kuosha Mikono & Kichwa", "Washing Arms & Head"),
    WUDHU_FEET("Kuosha Miguu Hadi Vifundoni", "Washing Feet to Ankles"),
    TAKBIR_RAISE("Takbiratul Ihram (Kuinua Mikono)", "Takbiratul Ihram (Raise Hands)"),
    QIYAM_STANDING("Qiyam (Kusimama Wima)", "Qiyam (Standing Upright)"),
    RUKUU_BOW("Rukuu (Kuinama 90°)", "Rukuu (Bowing 90°)"),
    ITIDAL_STAND("I'tidal (Kuinuka kutoka Rukuu)", "I'tidal (Standing from Rukuu)"),
    QUNUT_SUPPLICATION("Qunut (Kuinua Viganja kwa Dua)", "Qunut (Hands Raised in Dua)"),
    SUJUD_PROSTRATE("Sijida (Kusujudu Viungo 7)", "Sujud (Prostrating on 7 Points)"),
    JULOOS_SIT("Kikao / Tahiyatu (Kukaa)", "Sitting / Tashahhud"),
    SALAM_TURN("Salamu (Kulia na Kushoto)", "Salam (Turn Right & Left)")
}

data class PrayerStepDetail(
    val stepNumber: Int,
    val titleEn: String,
    val titleSw: String,
    val descriptionEn: String,
    val descriptionSw: String,
    val arabicDhikr: String,
    val transliteration: String,
    val postures: List<PrayerPosture> = listOf(PrayerPosture.QIYAM_STANDING)
)

data class PrayerHowToGuide(
    val id: String,
    val category: PrayerGuideCategory,
    val titleEn: String,
    val titleSw: String,
    val titleAr: String,
    val rulingEn: String,
    val rulingSw: String,
    val rakaatSummaryEn: String,
    val rakaatSummarySw: String,
    val timeWindowEn: String,
    val timeWindowSw: String,
    val niyyahAr: String,
    val niyyahSw: String,
    val niyyahEn: String,
    val overviewEn: String,
    val overviewSw: String,
    val steps: List<PrayerStepDetail>,
    val specialNotesSw: String,
    val specialNotesEn: String
)
