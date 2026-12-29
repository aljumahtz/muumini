package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AnimationQuality
import com.example.data.model.AppLanguage
import com.example.data.model.AsrSchool
import com.example.data.model.PRESET_LOCATIONS
import com.example.data.model.PrayerLocation
import com.example.data.model.PrayerMethod
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "islamic_wishes_prefs")

data class UserSettings(
    val language: AppLanguage = AppLanguage.KISWAHILI,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val animationQuality: AnimationQuality = AnimationQuality.HIGH,
    val location: PrayerLocation = PRESET_LOCATIONS.first(),
    val prayerMethod: PrayerMethod = PrayerMethod.EGYPT,
    val asrSchool: AsrSchool = AsrSchool.SHAFI,
    val hijriOffsetDays: Int = 0,
    val regionalAuthority: String = "BAKWATA & Ofisi ya Mufti Zanzibar",
    val showMawlidEvent: Boolean = true,
    val quranFontSizeSp: Float = 26f,
    val dailyAyahGoal: Int = 20,
    val notifyFajr: Boolean = true,
    val notifyDhuhr: Boolean = true,
    val notifyAsr: Boolean = true,
    val notifyMaghrib: Boolean = true,
    val notifyIsha: Boolean = true,
    val notifyMorningAdhkar: Boolean = true,
    val notifyEveningAdhkar: Boolean = true,
    val notifyFridayKahf: Boolean = true,
    val adhanSoundEnabled: Boolean = true,
    val adhanReminderMinutesBefore: Int = 0,
    val locationSource: String = "CITY_PRESET",
    val gpsVerified: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ANIM_QUALITY = stringPreferencesKey("animation_quality")
        val LOCATION_ID = stringPreferencesKey("location_id")
        val LOCATION_NAME = stringPreferencesKey("location_name")
        val LOCATION_COUNTRY = stringPreferencesKey("location_country")
        val LOCATION_LAT = doublePreferencesKey("location_lat")
        val LOCATION_LON = doublePreferencesKey("location_lon")
        val LOCATION_TZ = doublePreferencesKey("location_tz")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method")
        val ASR_SCHOOL = stringPreferencesKey("asr_school")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val AUTHORITY = stringPreferencesKey("regional_authority")
        val SHOW_MAWLID = booleanPreferencesKey("show_mawlid")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val NOTIFY_FAJR = booleanPreferencesKey("notify_fajr")
        val NOTIFY_DHUHR = booleanPreferencesKey("notify_dhuhr")
        val NOTIFY_ASR = booleanPreferencesKey("notify_asr")
        val NOTIFY_MAGHRIB = booleanPreferencesKey("notify_maghrib")
        val NOTIFY_ISHA = booleanPreferencesKey("notify_isha")
        val NOTIFY_MORNING = booleanPreferencesKey("notify_morning")
        val NOTIFY_EVENING = booleanPreferencesKey("notify_evening")
        val NOTIFY_FRIDAY = booleanPreferencesKey("notify_friday")
        val ADHAN_SOUND_ENABLED = booleanPreferencesKey("adhan_sound_enabled")
        val ADHAN_REMINDER_MINUTES = intPreferencesKey("adhan_reminder_minutes_before")
        val LOCATION_SOURCE = stringPreferencesKey("location_source")
        val GPS_VERIFIED = booleanPreferencesKey("gps_verified")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { p ->
        val defaultLoc = PRESET_LOCATIONS.first()
        val locId = p[Keys.LOCATION_ID] ?: defaultLoc.id
        val preset = PRESET_LOCATIONS.find { it.id == locId }
        val location = preset ?: PrayerLocation(
            id = locId,
            name = p[Keys.LOCATION_NAME] ?: defaultLoc.name,
            country = p[Keys.LOCATION_COUNTRY] ?: defaultLoc.country,
            latitude = p[Keys.LOCATION_LAT] ?: defaultLoc.latitude,
            longitude = p[Keys.LOCATION_LON] ?: defaultLoc.longitude,
            utcOffsetHours = p[Keys.LOCATION_TZ] ?: defaultLoc.utcOffsetHours
        )
        UserSettings(
            language = AppLanguage.entries.find { it.code == p[Keys.LANGUAGE] } ?: AppLanguage.KISWAHILI,
            themeMode = ThemeMode.entries.find { it.name == p[Keys.THEME_MODE] } ?: ThemeMode.SYSTEM,
            animationQuality = AnimationQuality.entries.find { it.name == p[Keys.ANIM_QUALITY] } ?: AnimationQuality.HIGH,
            location = location,
            prayerMethod = PrayerMethod.entries.find { it.id == p[Keys.PRAYER_METHOD] } ?: PrayerMethod.EGYPT,
            asrSchool = AsrSchool.entries.find { it.id == p[Keys.ASR_SCHOOL] } ?: AsrSchool.SHAFI,
            hijriOffsetDays = p[Keys.HIJRI_OFFSET] ?: 0,
            regionalAuthority = p[Keys.AUTHORITY] ?: "BAKWATA & Ofisi ya Mufti Zanzibar",
            showMawlidEvent = p[Keys.SHOW_MAWLID] ?: true,
            quranFontSizeSp = p[Keys.QURAN_FONT_SIZE] ?: 26f,
            dailyAyahGoal = p[Keys.DAILY_GOAL] ?: 20,
            notifyFajr = p[Keys.NOTIFY_FAJR] ?: true,
            notifyDhuhr = p[Keys.NOTIFY_DHUHR] ?: true,
            notifyAsr = p[Keys.NOTIFY_ASR] ?: true,
            notifyMaghrib = p[Keys.NOTIFY_MAGHRIB] ?: true,
            notifyIsha = p[Keys.NOTIFY_ISHA] ?: true,
            notifyMorningAdhkar = p[Keys.NOTIFY_MORNING] ?: true,
            notifyEveningAdhkar = p[Keys.NOTIFY_EVENING] ?: true,
            notifyFridayKahf = p[Keys.NOTIFY_FRIDAY] ?: true,
            adhanSoundEnabled = p[Keys.ADHAN_SOUND_ENABLED] ?: true,
            adhanReminderMinutesBefore = (p[Keys.ADHAN_REMINDER_MINUTES] ?: 0).coerceIn(0, 30),
            locationSource = p[Keys.LOCATION_SOURCE] ?: "CITY_PRESET",
            gpsVerified = p[Keys.GPS_VERIFIED] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAnimationQuality(quality: AnimationQuality) {
        context.dataStore.edit { it[Keys.ANIM_QUALITY] = quality.name }
    }

    suspend fun setLocation(
        loc: PrayerLocation,
        source: String = "CITY_PRESET",
        gpsVerified: Boolean = false
    ) {
        context.dataStore.edit {
            it[Keys.LOCATION_ID] = loc.id
            it[Keys.LOCATION_NAME] = loc.name
            it[Keys.LOCATION_COUNTRY] = loc.country
            it[Keys.LOCATION_LAT] = loc.latitude
            it[Keys.LOCATION_LON] = loc.longitude
            it[Keys.LOCATION_TZ] = loc.utcOffsetHours
            it[Keys.LOCATION_SOURCE] = source
            it[Keys.GPS_VERIFIED] = gpsVerified
        }
    }

    suspend fun setPrayerMethod(method: PrayerMethod) {
        context.dataStore.edit { it[Keys.PRAYER_METHOD] = method.id }
    }

    suspend fun setAsrSchool(school: AsrSchool) {
        context.dataStore.edit { it[Keys.ASR_SCHOOL] = school.id }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setShowMawlid(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_MAWLID] = show }
    }

    suspend fun setQuranFontSize(sp: Float) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SIZE] = sp.coerceIn(18f, 40f) }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL] = goal.coerceIn(5, 200) }
    }

    suspend fun setPrayerNotification(prayerId: String, enabled: Boolean) {
        context.dataStore.edit {
            when (prayerId) {
                "fajr" -> it[Keys.NOTIFY_FAJR] = enabled
                "dhuhr" -> it[Keys.NOTIFY_DHUHR] = enabled
                "asr" -> it[Keys.NOTIFY_ASR] = enabled
                "maghrib" -> it[Keys.NOTIFY_MAGHRIB] = enabled
                "isha" -> it[Keys.NOTIFY_ISHA] = enabled
                "morning" -> it[Keys.NOTIFY_MORNING] = enabled
                "evening" -> it[Keys.NOTIFY_EVENING] = enabled
                "friday" -> it[Keys.NOTIFY_FRIDAY] = enabled
            }
        }
    }

    suspend fun setAllPrayerNotifications(enabled: Boolean) {
        context.dataStore.edit {
            it[Keys.NOTIFY_FAJR] = enabled
            it[Keys.NOTIFY_DHUHR] = enabled
            it[Keys.NOTIFY_ASR] = enabled
            it[Keys.NOTIFY_MAGHRIB] = enabled
            it[Keys.NOTIFY_ISHA] = enabled
        }
    }

    suspend fun setAdhanSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ADHAN_SOUND_ENABLED] = enabled }
    }

    suspend fun setAdhanReminderMinutesBefore(minutes: Int) {
        context.dataStore.edit { it[Keys.ADHAN_REMINDER_MINUTES] = minutes.coerceIn(0, 30) }
    }
}
