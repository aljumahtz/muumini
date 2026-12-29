package com.example.data.calc

import com.example.data.model.AsrSchool
import com.example.data.model.HijriDate
import com.example.data.model.IslamicEventItem
import com.example.data.model.PrayerLocation
import com.example.data.model.PrayerMethod
import com.example.data.model.PrayerTimeEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object IslamicCalculations {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206

    val HIJRI_MONTHS_EN = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
    val HIJRI_MONTHS_SW = listOf(
        "Muharram (Mfunguo Nne)", "Safar (Mfunguo Tano)", "Rabi'ul Awwal (Mfunguo Sita)", "Rabi'ul Thani (Mfunguo Saba)",
        "Jumadal Ula (Mfunguo Nane)", "Jumadal Akhirah (Mfunguo Tisa)", "Rajab", "Sha'ban",
        "Ramadhani", "Shawwal (Mfunguo Mosi)", "Dhul Qa'dah (Mfunguo Pili)", "Dhul Hijjah (Mfunguo Tatu)"
    )
    val HIJRI_MONTHS_AR = listOf(
        "مُحَرَّم", "صَفَر", "رَبِيع الأَوَّل", "رَبِيع الآخِر",
        "جُمَادَى الأُولَى", "جُمَادَى الآخِرَة", "رَجَب", "شَعْبَان",
        "رَمَضَان", "شَوَّال", "ذُو القَعْدَة", "ذُو الحِجَّة"
    )

    /** Real Qibla bearing in degrees clockwise from True North (0..360). */
    fun calculateQiblaBearing(lat: Double, lon: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - lon)
        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    /** Great-circle distance to the Kaaba in kilometers. */
    fun calculateDistanceToKaabaKm(lat: Double, lon: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLon = Math.toRadians(KAABA_LON - lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        return 2 * r * atan2(sqrt(a), sqrt(1 - a))
    }

    /** Tabular Kuwaiti/astronomical Gregorian-to-Hijri converter with BAKWATA/Mufti moon-sighting offset. */
    fun gregorianToHijri(year: Int, month: Int, day: Int, offsetDays: Int = 0): HijriDate {
        val jd = gregorianToJulianDay(year, month, day) + offsetDays
        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        var rem = l - 10631 * n + 354
        val j = ((10985 - rem) / 5316) * ((50 * rem) / 17719) +
            (rem / 5670) * ((43 * rem) / 15238)
        rem = rem - ((30 - j) / 15) * ((17719 * j) / 50) -
            (j / 16) * ((15238 * j) / 43) + 29
        val hMonth = ((24 * rem) / 709).coerceIn(1, 12)
        val hDay = (rem - (709 * hMonth) / 24).coerceIn(1, 30)
        val hYear = 30 * n + j - 30
        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameEn = HIJRI_MONTHS_EN[hMonth - 1],
            monthNameSw = HIJRI_MONTHS_SW[hMonth - 1],
            monthNameAr = HIJRI_MONTHS_AR[hMonth - 1]
        )
    }

    /** Exact Hijri-to-Julian-Day (Kuwaiti algorithm inverse) so event day counts are exact calendar days. */
    fun hijriToJulianDay(hYear: Int, hMonth: Int, hDay: Int): Int {
        return ((11 * hYear + 3) / 30) + 354 * hYear + 30 * hMonth - ((hMonth - 1) / 2) + hDay + 1948440 - 385
    }

    fun julianDayToGregorianDate(jd: Int): Triple<Int, Int, Int> {
        val f = jd + 1401 + (((4 * jd + 274277) / 146097) * 3) / 4 - 38
        val e = 4 * f + 3
        val g = (e % 1461) / 4
        val h = 5 * g + 2
        val day = (h % 153) / 5 + 1
        val month = ((h / 153 + 2) % 12) + 1
        val year = e / 1461 - 4716 + (14 - month) / 12
        return Triple(year, month, day)
    }

    fun todayHijri(offsetDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Africa/Dar_es_Salaam"))
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            offsetDays
        )
    }

    fun gregorianToJulianDay(year: Int, month: Int, day: Int): Int {
        var y = year
        var m = month
        if (m < 3) {
            y -= 1
            m += 12
        }
        val a = y / 100
        val b = 2 - a + a / 4
        return floor(365.25 * (y + 4716)).toInt() +
            floor(30.6001 * (m + 1)).toInt() + day + b - 1524
    }

    /** Automatic Islamic occasion detection with exact Julian-day difference (never a 29.5 approximation). */
    fun getUpcomingEvents(
        offsetDays: Int = 0,
        includeMawlid: Boolean = false,
        baseHijri: HijriDate = todayHijri(offsetDays),
        statusNoteEn: String = "Astronomical Hijri calendar — confirm BAKWATA / Mufti Zanzibar",
        statusNoteSw: String = "Kalenda ya Hijria — thibitisha mwandamo wa BAKWATA / Mufti Zanzibar"
    ): List<IslamicEventItem> {
        val calNow = Calendar.getInstance()
        val todayJd = gregorianToJulianDay(
            calNow.get(Calendar.YEAR),
            calNow.get(Calendar.MONTH) + 1,
            calNow.get(Calendar.DAY_OF_MONTH)
        )

        data class EventDef(
            val id: String,
            val titleEn: String,
            val titleSw: String,
            val titleAr: String,
            val month: Int,
            val day: Int,
            val descEn: String,
            val descSw: String,
            val occasion: String
        )

        val defs = mutableListOf(
            EventDef(
                "ramadan", "Ramadan Mubarak", "Ramadhani Kareem", "رَمَضَان مُبَارَك", 9, 1,
                "The blessed month of fasting, Quran, prayer, and charity.",
                "Mwezi mtukufu wa funga, Qur'ani, Swala za Tarawehe na sadaqa.",
                "Ramadhani Kareem"
            ),
            EventDef(
                "laylat_al_qadr", "Laylat al-Qadr (Night 27)", "Usiku wa Laylatul Qadr", "لَيْلَةُ القَدْر", 9, 27,
                "Seek it in the odd nights of the last ten nights of Ramadan.",
                "Itafute katika usiku wa witri (21, 23, 25, 27, 29) wa kumi la mwisho la Ramadhani.",
                "Laylatul Qadr"
            ),
            EventDef(
                "eid_fitr", "Eid al-Fitr", "Idi el Fitr", "عِيدُ الفِطْر", 10, 1,
                "Festival of breaking the fast celebrating the completion of Ramadan.",
                "Sikukuu ya kumaliza mfungo wa Ramadhani na kutoa Zakatul Fitr.",
                "Idi el Fitr"
            ),
            EventDef(
                "arafah", "Day of Arafah", "Siku ya Arafah", "يَوْمُ عَرَفَة", 12, 9,
                "The pinnacle day of Hajj; fasting is Sunnah for non-pilgrims.",
                "Siku kuu ya Hijja; kufunga ni Sunnah yenye fadhila kubwa kwa wasio Hijjani.",
                "Siku ya Arafah"
            ),
            EventDef(
                "eid_adha", "Eid al-Adha", "Idi el Hajj", "عِيدُ الأَضْحَى", 12, 10,
                "Festival of sacrifice honoring Prophet Ibrahim's devotion.",
                "Sikukuu ya kuchinja (Udh-hiyah) na kumkumbuka Nabii Ibrahim.",
                "Idi el Hajj"
            ),
            EventDef(
                "new_year", "Islamic New Year (1 Muharram)", "Mwaka Mpya wa Kiislamu", "رَأْسُ السَّنَةِ الهِجْرِيَّة", 1, 1,
                "Beginning of a new Hijri year marking the Prophet's Hijrah.",
                "Mwanzo wa mwaka mpya wa Hijria (1 Muharram).",
                "Mwaka Mpya wa Kiislamu"
            ),
            EventDef(
                "ashura", "Day of Ashura", "Siku ya Ashura", "يَوْمُ عَاشُورَاء", 1, 10,
                "10th of Muharram; a day of gratitude and recommended fasting.",
                "Mwezi 10 Muharram; siku ya shukrani na funga ya Sunnah (pamoja na Tasu'a).",
                "Siku ya Ashura"
            )
        )
        if (includeMawlid) {
            defs.add(
                EventDef(
                    "mawlid", "Mawlid an-Nabi (Optional)", "Maulid ya Mtume ﷺ (Mfunguo Sita)", "المَوْلِدُ النَّبَوِي", 3, 12,
                    "Regional observance of the birth of Prophet Muhammad ﷺ in East Africa.",
                    "Kumbukumbu ya kuzaliwa Mtume Muhammad ﷺ (12 Rabi'ul Awwal).",
                    "Maulid ya Mtume"
                )
            )
        }

        val currentHijriJd = hijriToJulianDay(baseHijri.year, baseHijri.month, baseHijri.day)
        val sdf = SimpleDateFormat("d MMM yyyy", Locale("sw", "TZ"))

        return defs.map { def ->
            val targetYear = if (def.month > baseHijri.month || (def.month == baseHijri.month && def.day >= baseHijri.day)) {
                baseHijri.year
            } else {
                baseHijri.year + 1
            }
            val targetHijriJd = hijriToJulianDay(targetYear, def.month, def.day)
            val diff = (targetHijriJd - currentHijriJd).coerceAtLeast(0)
            val approxGCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, diff) }
            val gregStr = sdf.format(approxGCal.time)

            IslamicEventItem(
                id = def.id,
                titleEn = def.titleEn,
                titleSw = def.titleSw,
                titleAr = def.titleAr,
                hijriMonth = def.month,
                hijriDay = def.day,
                descriptionEn = def.descEn,
                descriptionSw = def.descSw,
                daysAway = diff,
                isOptional = def.id == "mawlid",
                recommendedOccasion = def.occasion,
                statusNoteEn = "$statusNoteEn • ~$gregStr",
                statusNoteSw = "$statusNoteSw • ~$gregStr",
                gregorianDateLabel = gregStr
            )
        }.sortedBy { it.daysAway }
    }

    /**
     * Real astronomical solar prayer times calculator (Jean Meeus / PrayTimes).
     * Used offline or while live AlAdhan timings are fetched.
     */
    fun calculatePrayerTimes(
        location: PrayerLocation,
        method: PrayerMethod,
        asrSchool: AsrSchool,
        calendar: Calendar = Calendar.getInstance()
    ): List<PrayerTimeEntry> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val jd = gregorianToJulianDay(year, month, day) - 0.5 - location.longitude / (15.0 * 24.0)

        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dSin(g) + 0.020 * dSin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = dAtan2(dCos(e) * dSin(l), dCos(l)) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = dAsin(dSin(e) * dSin(l))

        val noon = fixHour(12.0 + location.utcOffsetHours - location.longitude / 15.0 - eqT)
        val sunrise = noon - hourAngle(location.latitude, decl, 0.833) / 15.0
        val sunset = noon + hourAngle(location.latitude, decl, 0.833) / 15.0
        val fajr = noon - hourAngle(location.latitude, decl, method.fajrAngle) / 15.0
        val asrAngle = -dArccot(asrSchool.shadowFactor + dTan(kotlin.math.abs(location.latitude - decl)))
        val asr = noon + hourAngle(location.latitude, decl, -asrAngle) / 15.0
        val isha = if (method.ishaIsInterval) {
            sunset + method.ishaIntervalMinutes / 60.0
        } else {
            noon + hourAngle(location.latitude, decl, method.ishaAngle) / 15.0
        }

        val raw = listOf(
            toEntry("fajr", "Fajr", "Alfajiri", "الفَجْر", fajr, true),
            toEntry("sunrise", "Sunrise", "Macheo", "الشُّرُوق", sunrise, false),
            toEntry("dhuhr", "Dhuhr", "Adhuhuri", "الظُّهْر", noon + 2.0 / 60.0, true),
            toEntry("asr", "Asr", "Alasiri", "العَصْر", asr, true),
            toEntry("maghrib", "Maghrib", "Magharibi", "المَغْرِب", sunset, true),
            toEntry("isha", "Isha", "Ishaa", "العِشَاء", isha, true)
        )

        return markNextAndCurrent(raw)
    }

    fun markNextAndCurrent(raw: List<PrayerTimeEntry>): List<PrayerTimeEntry> {
        val now = Calendar.getInstance(TimeZone.getDefault())
        val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val prayerOnly = raw.filter { it.isNotificationPrayer }
        val nextId = prayerOnly.firstOrNull { it.hour * 60 + it.minute > nowMinutes }?.id ?: "fajr"
        val currentIdx = prayerOnly.indexOfLast { it.hour * 60 + it.minute <= nowMinutes }
        val currentId = if (currentIdx >= 0) prayerOnly[currentIdx].id else "isha"

        return raw.map { entry ->
            entry.copy(
                isNext = entry.id == nextId,
                isCurrent = entry.id == currentId
            )
        }
    }

    fun getCountdownToNextPrayer(prayers: List<PrayerTimeEntry>): Pair<PrayerTimeEntry?, String> {
        val next = prayers.firstOrNull { it.isNext } ?: return null to "--:--:--"
        val now = Calendar.getInstance()
        val nowSecs = now.get(Calendar.HOUR_OF_DAY) * 3600 + now.get(Calendar.MINUTE) * 60 + now.get(Calendar.SECOND)
        var targetSecs = next.hour * 3600 + next.minute * 60
        if (targetSecs <= nowSecs) targetSecs += 24 * 3600
        val diff = (targetSecs - nowSecs).coerceAtLeast(0)
        val h = diff / 3600
        val m = (diff % 3600) / 60
        val s = diff % 60
        return next to String.format("%02d:%02d:%02d", h, m, s)
    }

    private fun toEntry(id: String, en: String, sw: String, ar: String, decimalHour: Double, notify: Boolean): PrayerTimeEntry {
        val fixed = fixHour(decimalHour)
        val totalMinutes = (fixed * 60.0).roundToInt() % (24 * 60)
        return PrayerTimeEntry(id, en, sw, ar, totalMinutes / 60, totalMinutes % 60, isNotificationPrayer = notify)
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val num = -dSin(angle) - dSin(lat) * dSin(decl)
        val den = dCos(lat) * dCos(decl)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(ratio))
    }

    private fun dSin(d: Double) = sin(Math.toRadians(d))
    private fun dCos(d: Double) = cos(Math.toRadians(d))
    private fun dTan(d: Double) = tan(Math.toRadians(d))
    private fun dAsin(x: Double) = Math.toDegrees(asin(x.coerceIn(-1.0, 1.0)))
    private fun dAtan2(y: Double, x: Double) = Math.toDegrees(atan2(y, x))
    private fun dArccot(x: Double) = Math.toDegrees(atan(1.0 / x))
    private fun fixAngle(a: Double): Double {
        val res = a - 360.0 * floor(a / 360.0)
        return if (res < 0) res + 360.0 else res
    }
    private fun fixHour(a: Double): Double {
        val res = a - 24.0 * floor(a / 24.0)
        return if (res < 0) res + 24.0 else res
    }
}
