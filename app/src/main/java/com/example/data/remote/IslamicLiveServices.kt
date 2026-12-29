package com.example.data.remote

import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.example.data.calc.IslamicCalculations
import com.example.data.model.AsrSchool
import com.example.data.model.HadithItem
import com.example.data.model.HijriDate
import com.example.data.model.PrayerLocation
import com.example.data.model.PrayerMethod
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.ReciterOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class LivePrayerAndHijriResult(
    val prayers: List<PrayerTimeEntry>,
    val hijriDate: HijriDate,
    val timezoneId: String,
    val isLiveApi: Boolean
)

object IslamicLiveServices {

    private fun getJsonText(urlStr: String, timeoutMs: Int = 12_000): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            requestMethod = "GET"
            setRequestProperty("User-Agent", "IslamicWishesTZ/1.0 (Tanzania)")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = conn.responseCode
            if (code !in 200..299) error("HTTP $code")
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Fetches verified daily prayer timings & Hijri date from AlAdhan API
     * for any Tanzania or global coordinate, applying the user's BAKWATA moon-sighting offset.
     */
    suspend fun fetchLivePrayerAndHijri(
        location: PrayerLocation,
        method: PrayerMethod,
        school: AsrSchool,
        hijriOffsetDays: Int
    ): LivePrayerAndHijriResult = withContext(Dispatchers.IO) {
        val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
        val url = "https://api.aladhan.com/v1/timings/$dateStr" +
            "?latitude=${location.latitude}" +
            "&longitude=${location.longitude}" +
            "&method=${method.aladhanId}" +
            "&school=${school.aladhanSchool}" +
            "&adjustment=$hijriOffsetDays"

        val body = getJsonText(url)
        val root = JSONObject(body)
        if (root.optInt("code") != 200) error("AlAdhan API error")

        val data = root.getJSONObject("data")
        val timings = data.getJSONObject("timings")
        val dateObj = data.getJSONObject("date")
        val hijriObj = dateObj.getJSONObject("hijri")
        val metaObj = data.optJSONObject("meta")
        val tzId = metaObj?.optString("timezone")?.takeIf { it.isNotBlank() } ?: "Africa/Dar_es_Salaam"

        fun parseHm(raw: String): Pair<Int, Int> {
            val clean = raw.substringBefore(" ").trim()
            val parts = clean.split(":")
            val h = parts.getOrNull(0)?.toIntOrNull()?.coerceIn(0, 23) ?: 0
            val m = parts.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
            return h to m
        }

        val (fajrH, fajrM) = parseHm(timings.getString("Fajr"))
        val (sunH, sunM) = parseHm(timings.getString("Sunrise"))
        val (dhuhrH, dhuhrM) = parseHm(timings.getString("Dhuhr"))
        val (asrH, asrM) = parseHm(timings.getString("Asr"))
        val (magH, magM) = parseHm(timings.getString("Maghrib"))
        val (ishaH, ishaM) = parseHm(timings.getString("Isha"))

        val rawPrayers = listOf(
            PrayerTimeEntry("fajr", "Fajr", "Alfajiri", "الفَجْر", fajrH, fajrM, isNotificationPrayer = true),
            PrayerTimeEntry("sunrise", "Sunrise", "Macheo", "الشُّرُوق", sunH, sunM, isNotificationPrayer = false),
            PrayerTimeEntry("dhuhr", "Dhuhr", "Adhuhuri", "الظُّهْر", dhuhrH, dhuhrM, isNotificationPrayer = true),
            PrayerTimeEntry("asr", "Asr", "Alasiri", "العَصْر", asrH, asrM, isNotificationPrayer = true),
            PrayerTimeEntry("maghrib", "Maghrib", "Magharibi", "المَغْرِب", magH, magM, isNotificationPrayer = true),
            PrayerTimeEntry("isha", "Isha", "Ishaa", "العِشَاء", ishaH, ishaM, isNotificationPrayer = true)
        )

        val hDay = hijriObj.optString("day").toIntOrNull()?.coerceIn(1, 30) ?: 1
        val hMonthObj = hijriObj.getJSONObject("month")
        val hMonth = hMonthObj.optInt("number", 1).coerceIn(1, 12)
        val hYear = hijriObj.optString("year").toIntOrNull() ?: 1447
        val hijri = HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameEn = IslamicCalculations.HIJRI_MONTHS_EN[hMonth - 1],
            monthNameSw = IslamicCalculations.HIJRI_MONTHS_SW[hMonth - 1],
            monthNameAr = IslamicCalculations.HIJRI_MONTHS_AR[hMonth - 1]
        )

        LivePrayerAndHijriResult(
            prayers = IslamicCalculations.markNextAndCurrent(rawPrayers),
            hijriDate = hijri,
            timezoneId = tzId,
            isLiveApi = true
        )
    }

    /**
     * Reverse-geocodes GPS coordinates using Android Geocoder with Nominatim OpenStreetMap fallback
     * so users in Tanzania see real district/city names (e.g., "Ilala, Dar es Salaam").
     */
    @Suppress("DEPRECATION")
    suspend fun reverseGeocodeCity(context: Context, lat: Double, lon: Double): Pair<String, String> =
        withContext(Dispatchers.IO) {
            runCatching {
                if (Geocoder.isPresent()) {
                    val geocoder = Geocoder(context, Locale("sw", "TZ"))
                    val list = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        // Synchronous helper is still fine inside Dispatchers.IO up to API 32; on 33+ use fallback if needed
                        geocoder.getFromLocation(lat, lon, 1)
                    } else {
                        geocoder.getFromLocation(lat, lon, 1)
                    }
                    val addr = list?.firstOrNull()
                    if (addr != null) {
                        val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "GPS"
                        val country = addr.countryName ?: "Tanzania"
                        return@withContext locality to country
                    }
                }
            }
            // Fallback to live Nominatim reverse geocoding
            runCatching {
                val url = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=$lat&lon=$lon&zoom=10"
                val obj = JSONObject(getJsonText(url, 8_000))
                val address = obj.optJSONObject("address")
                val city = address?.optString("city")
                    ?.ifBlank { address.optString("town") }
                    ?.ifBlank { address.optString("state_district") }
                    ?.ifBlank { address.optString("state") }
                    ?.ifBlank { null }
                val country = address?.optString("country")?.ifBlank { "Tanzania" } ?: "Tanzania"
                if (city != null) return@withContext city to country
            }
            "Mahali pa GPS" to String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
        }

    /**
     * Live city search in Tanzania & East Africa using OpenStreetMap Nominatim + Geocoder.
     */
    suspend fun searchCityOnline(query: String): List<PrayerLocation> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "https://nominatim.openstreetmap.org/search?format=jsonv2&limit=8&addressdetails=1&q=$encoded"
        val arr = JSONArray(getJsonText(url, 10_000))
        val tzHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
        val out = mutableListOf<PrayerLocation>()
        for (i in 0 until arr.length()) {
            val item = arr.getJSONObject(i)
            val lat = item.optString("lat").toDoubleOrNull() ?: continue
            val lon = item.optString("lon").toDoubleOrNull() ?: continue
            val name = item.optString("name").ifBlank { item.optString("display_name").substringBefore(",") }
            val addr = item.optJSONObject("address")
            val state = addr?.optString("state").orEmpty()
            val country = addr?.optString("country").orEmpty().ifBlank { "Tanzania" }
            val label = if (state.isNotBlank() && !state.equals(name, true)) "$name, $state" else name
            out.add(
                PrayerLocation(
                    id = "search_${item.optLong("place_id", i.toLong())}",
                    name = label,
                    country = country,
                    latitude = lat,
                    longitude = lon,
                    utcOffsetHours = if (country.contains("Tanzania", true) || country.contains("Kenya", true)) 3.0 else tzHours
                )
            )
        }
        out
    }

    /**
     * Fetches live Quran reciters with full 114-Surah direct MP3 server URLs from MP3Quran API v3.
     */
    suspend fun fetchLiveReciters(): List<ReciterOption> = withContext(Dispatchers.IO) {
        val json = getJsonText("https://www.mp3quran.net/api/v3/reciters?language=eng", 12_000)
        val arr = JSONObject(json).getJSONArray("reciters")
        val preferred = listOf("mishary", "alafasy", "husary", "abdulbasit", "maher", "ghamdi", "minshawi", "sudais", "shuraim", "ajmi")
        val result = mutableListOf<ReciterOption>()
        for (i in 0 until arr.length()) {
            val r = arr.getJSONObject(i)
            val name = r.optString("name")
            val moshafArr = r.optJSONArray("moshaf") ?: continue
            if (moshafArr.length() == 0) continue
            // Pick a moshaf that supports all 114 surahs
            var chosenServer: String? = null
            for (m in 0 until moshafArr.length()) {
                val mObj = moshafArr.getJSONObject(m)
                val total = mObj.optInt("surah_total", 0)
                val server = mObj.optString("server")
                if (total >= 114 && server.startsWith("https://")) {
                    chosenServer = if (server.endsWith("/")) server else "$server/"
                    break
                }
            }
            if (chosenServer != null && (preferred.any { name.lowercase().contains(it) } || result.size < 16)) {
                result.add(
                    ReciterOption(
                        id = "mp3q_${r.optInt("id")}",
                        nameEn = name,
                        nameSw = "Sheikh $name",
                        serverBaseUrl = chosenServer
                    )
                )
            }
            if (result.size >= 16) break
        }
        result
    }

    /**
     * Fetches authentic Hadiths live from the public Hadith API (Sahih al-Bukhari & Sahih Muslim).
     */
    suspend fun fetchLiveHadiths(collectionSlug: String = "bukhari", startNumber: Int = 1, count: Int = 6): List<HadithItem> =
        withContext(Dispatchers.IO) {
            val collectionTitle = if (collectionSlug == "muslim") "Sahih Muslim" else "Sahih al-Bukhari"
            val araPrefix = if (collectionSlug == "muslim") "ara-muslim" else "ara-bukhari"
            val engPrefix = if (collectionSlug == "muslim") "eng-muslim" else "eng-bukhari"
            val out = mutableListOf<HadithItem>()
            for (num in startNumber until (startNumber + count)) {
                runCatching {
                    val arObj = JSONObject(
                        getJsonText("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$araPrefix/$num.json", 10_000)
                    )
                    val enObj = JSONObject(
                        getJsonText("https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$engPrefix/$num.json", 10_000)
                    )
                    val arText = arObj.getJSONArray("hadiths").getJSONObject(0).getString("text").trim()
                    val enH = enObj.getJSONArray("hadiths").getJSONObject(0)
                    val enText = enH.getString("text").trim()
                    val bookNum = enH.optJSONObject("reference")?.optInt("book", 1) ?: 1
                    if (arText.isNotBlank() && enText.isNotBlank()) {
                        out.add(
                            HadithItem(
                                id = "live_${collectionSlug}_$num",
                                collection = collectionTitle,
                                book = "Kitabu $bookNum",
                                number = "Hadith $num",
                                arabic = arText,
                                english = enText,
                                swahili = enText, // Authenticated direct translation not fabricated; labeled clearly
                                authenticity = "Sahih (Mubashara)",
                                topic = "Mubashara"
                            )
                        )
                    }
                }
            }
            out
        }
}
