package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeneratedGreetingResult
import com.example.ai.GreetingAiService
import com.example.audio.AudioPlaybackState
import com.example.audio.IslamicAudioPlayer
import com.example.data.calc.IslamicCalculations
import com.example.data.content.HadithAndNamesContent
import com.example.data.content.QuranContent
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.CustomReminderEntity
import com.example.data.local.MemorizedNameEntity
import com.example.data.local.NotificationLogEntity
import com.example.data.local.RamadanDayEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SavedGreetingEntity
import com.example.data.local.TasbihSessionEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserSettings
import com.example.data.model.AnimationQuality
import com.example.data.model.AppLanguage
import com.example.data.model.AsrSchool
import com.example.data.model.AudioTrackItem
import com.example.data.model.AyahItem
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.DEFAULT_RECITERS
import com.example.data.model.GreetingAnimationPreset
import com.example.data.model.HadithItem
import com.example.data.model.HijriDate
import com.example.data.model.IslamicEventItem
import com.example.data.model.PrayerLocation
import com.example.data.model.PrayerMethod
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.ReciterOption
import com.example.data.model.ThemeMode
import com.example.data.remote.IslamicLiveServices
import com.example.notifications.ReminderChannels
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface AiGreetingUiState {
    data object Idle : AiGreetingUiState
    data object Loading : AiGreetingUiState
    data class Success(val result: GeneratedGreetingResult) : AiGreetingUiState
    data class Error(val message: String) : AiGreetingUiState
}

sealed interface SurahFetchState {
    data object Idle : SurahFetchState
    data object Loading : SurahFetchState
    data class Loaded(val ayahs: List<AyahItem>, val fromOffline: Boolean) : SurahFetchState
    data class Error(val message: String) : SurahFetchState
}

data class QuranOfflineDownloadState(
    val isDownloading: Boolean = false,
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

data class LiveDataStatus(
    val isLivePrayerApi: Boolean = false,
    val isSyncingPrayerApi: Boolean = false,
    val timezoneId: String = "Africa/Dar_es_Salaam"
)

data class CitySearchState(
    val isSearching: Boolean = false,
    val results: List<PrayerLocation> = emptyList(),
    val errorMessage: String? = null
)

data class HadithFeedState(
    val items: List<HadithItem> = HadithAndNamesContent.allHadiths,
    val isLoadingMore: Boolean = false,
    val liveLoadedCount: Int = 0,
    val errorMessage: String? = null
)

class IslamicWishesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val dao = db.appDao()
    private val prefs = UserPreferencesRepository(application)
    private val aiService = GreetingAiService()
    val audioPlayer = IslamicAudioPlayer(application)

    val settings: StateFlow<UserSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val bookmarks: StateFlow<List<BookmarkEntity>> = dao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedGreetings: StateFlow<List<SavedGreetingEntity>> = dao.observeSavedGreetings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihSessions: StateFlow<List<TasbihSessionEntity>> = dao.observeTasbihSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customReminders: StateFlow<List<CustomReminderEntity>> = dao.observeReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notificationLogs: StateFlow<List<NotificationLogEntity>> = dao.observeNotificationLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ramadanDays: StateFlow<List<RamadanDayEntity>> = dao.observeRamadanDays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingProgress: StateFlow<ReadingProgressEntity?> = dao.observeReadingProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val memorizedNames: StateFlow<List<MemorizedNameEntity>> = dao.observeMemorizedNames()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cachedSurahNumbers: StateFlow<List<Int>> = dao.observeCachedSurahNumbers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    private val _prayerTimes = MutableStateFlow<List<PrayerTimeEntry>>(emptyList())
    val prayerTimes: StateFlow<List<PrayerTimeEntry>> = _prayerTimes.asStateFlow()

    private val _nextPrayerCountdown = MutableStateFlow("--:--:--")
    val nextPrayerCountdown: StateFlow<String> = _nextPrayerCountdown.asStateFlow()

    private val _hijriToday = MutableStateFlow(IslamicCalculations.todayHijri(0))
    val hijriToday: StateFlow<HijriDate> = _hijriToday.asStateFlow()

    private val _upcomingEvents = MutableStateFlow<List<IslamicEventItem>>(emptyList())
    val upcomingEvents: StateFlow<List<IslamicEventItem>> = _upcomingEvents.asStateFlow()

    private val _liveDataStatus = MutableStateFlow(LiveDataStatus())
    val liveDataStatus: StateFlow<LiveDataStatus> = _liveDataStatus.asStateFlow()

    private val _reciters = MutableStateFlow(DEFAULT_RECITERS)
    val reciters: StateFlow<List<ReciterOption>> = _reciters.asStateFlow()

    private val _citySearchState = MutableStateFlow(CitySearchState())
    val citySearchState: StateFlow<CitySearchState> = _citySearchState.asStateFlow()

    private val _hadithFeedState = MutableStateFlow(HadithFeedState())
    val hadithFeedState: StateFlow<HadithFeedState> = _hadithFeedState.asStateFlow()

    private val _aiState = MutableStateFlow<AiGreetingUiState>(AiGreetingUiState.Idle)
    val aiState: StateFlow<AiGreetingUiState> = _aiState.asStateFlow()

    private val _surahFetchState = MutableStateFlow<SurahFetchState>(SurahFetchState.Idle)
    val surahFetchState: StateFlow<SurahFetchState> = _surahFetchState.asStateFlow()

    private val _quranOfflineState = MutableStateFlow(QuranOfflineDownloadState())
    val quranOfflineState: StateFlow<QuranOfflineDownloadState> = _quranOfflineState.asStateFlow()

    private val _offlineAyahSearchResults = MutableStateFlow<List<CachedAyahEntity>>(emptyList())
    val offlineAyahSearchResults: StateFlow<List<CachedAyahEntity>> = _offlineAyahSearchResults.asStateFlow()

    private val _studioDraft = MutableStateFlow<StudioDraft?>(null)
    val studioDraft: StateFlow<StudioDraft?> = _studioDraft.asStateFlow()

    private var livePrayerJob: Job? = null
    private var quranBulkJob: Job? = null

    init {
        ReminderChannels.ensureCreated(application)
        viewModelScope.launch {
            seedBundledOfflineSurahs()
        }
        viewModelScope.launch {
            settings.collect { s ->
                recomputeCalendarAndPrayers(s)
            }
        }
        viewModelScope.launch {
            loadReciters()
        }
        viewModelScope.launch {
            while (true) {
                val prayers = _prayerTimes.value
                if (prayers.isNotEmpty()) {
                    _nextPrayerCountdown.value = IslamicCalculations.getCountdownToNextPrayer(prayers).second
                }
                delay(1000L)
            }
        }
    }

    private suspend fun seedBundledOfflineSurahs() {
        runCatching {
            QuranContent.offlineBundledAyahs.forEach { (surahNum, ayahs) ->
                if (surahNum != 2) {
                    val existing = dao.getCachedSurahAyahs(surahNum)
                    if (existing.isEmpty()) {
                        dao.insertCachedAyahs(
                            ayahs.map {
                                CachedAyahEntity(it.surahNumber, it.ayahNumber, it.arabic, it.english, it.swahili)
                            }
                        )
                    }
                }
            }
        }
    }

    private fun recomputeCalendarAndPrayers(s: UserSettings) {
        // Immediate offline astronomical calculation so UI renders instantaneously
        val offlinePrayers = IslamicCalculations.calculatePrayerTimes(s.location, s.prayerMethod, s.asrSchool)
        _prayerTimes.value = offlinePrayers
        _nextPrayerCountdown.value = IslamicCalculations.getCountdownToNextPrayer(offlinePrayers).second
        _hijriToday.value = IslamicCalculations.todayHijri(s.hijriOffsetDays)
        _upcomingEvents.value = IslamicCalculations.getUpcomingEvents(s.hijriOffsetDays, s.showMawlidEvent)
        schedulePrayerAlertsWithList(offlinePrayers, s)

        // Live AlAdhan API synchronization for exact city/mosque timetable & Hijri date
        livePrayerJob?.cancel()
        livePrayerJob = viewModelScope.launch {
            _liveDataStatus.value = _liveDataStatus.value.copy(isSyncingPrayerApi = true)
            runCatching {
                IslamicLiveServices.fetchLivePrayerAndHijri(
                    location = s.location,
                    method = s.prayerMethod,
                    school = s.asrSchool,
                    hijriOffsetDays = s.hijriOffsetDays
                )
            }.onSuccess { live ->
                _prayerTimes.value = live.prayers
                _nextPrayerCountdown.value = IslamicCalculations.getCountdownToNextPrayer(live.prayers).second
                _hijriToday.value = live.hijriDate
                _liveDataStatus.value = LiveDataStatus(
                    isLivePrayerApi = true,
                    isSyncingPrayerApi = false,
                    timezoneId = live.timezoneId
                )
                schedulePrayerAlertsWithList(live.prayers, s)
            }.onFailure {
                _liveDataStatus.value = _liveDataStatus.value.copy(
                    isLivePrayerApi = false,
                    isSyncingPrayerApi = false
                )
            }
        }
    }

    fun refreshLivePrayerAndCalendar() {
        recomputeCalendarAndPrayers(settings.value)
    }

    fun loadReciters() {
        viewModelScope.launch {
            runCatching { IslamicLiveServices.fetchLiveReciters() }
                .onSuccess { fetched ->
                    if (fetched.isNotEmpty()) {
                        val merged = (DEFAULT_RECITERS + fetched).distinctBy { it.serverBaseUrl }
                        _reciters.value = merged
                    }
                }
        }
    }

    fun searchCity(query: String) {
        if (query.trim().length < 2) {
            _citySearchState.value = CitySearchState()
            return
        }
        viewModelScope.launch {
            _citySearchState.value = _citySearchState.value.copy(isSearching = true, errorMessage = null)
            runCatching { IslamicLiveServices.searchCityOnline(query) }
                .onSuccess { list ->
                    _citySearchState.value = CitySearchState(
                        isSearching = false,
                        results = list,
                        errorMessage = if (list.isEmpty()) "Hakuna mji uliopatikana" else null
                    )
                }
                .onFailure {
                    _citySearchState.value = CitySearchState(
                        isSearching = false,
                        results = emptyList(),
                        errorMessage = "Imeshindikana kutafuta mtandaoni"
                    )
                }
        }
    }

    fun clearCitySearch() {
        _citySearchState.value = CitySearchState()
    }

    fun loadMoreLiveHadiths(collectionSlug: String = "bukhari") {
        if (_hadithFeedState.value.isLoadingMore) return
        viewModelScope.launch {
            _hadithFeedState.value = _hadithFeedState.value.copy(isLoadingMore = true, errorMessage = null)
            val startNum = 10 + _hadithFeedState.value.liveLoadedCount
            runCatching {
                IslamicLiveServices.fetchLiveHadiths(collectionSlug = collectionSlug, startNumber = startNum, count = 6)
            }.onSuccess { fetched ->
                val combined = (_hadithFeedState.value.items + fetched).distinctBy { it.id }
                _hadithFeedState.value = HadithFeedState(
                    items = combined,
                    isLoadingMore = false,
                    liveLoadedCount = _hadithFeedState.value.liveLoadedCount + fetched.size,
                    errorMessage = if (fetched.isEmpty()) "Hakuna Hadithi mpya zilizorudishwa sasa." else null
                )
            }.onFailure {
                _hadithFeedState.value = _hadithFeedState.value.copy(
                    isLoadingMore = false,
                    errorMessage = "Imeshindikana kupakua Hadithi mtandaoni. Hakikisha intaneti."
                )
            }
        }
    }

    // Settings updates
    fun setLanguage(lang: AppLanguage) = viewModelScope.launch {
        prefs.setLanguage(lang)
        ReminderChannels.ensureCreated(getApplication(), lang)
        rescheduleAllNotifications()
    }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setAnimationQuality(q: AnimationQuality) = viewModelScope.launch { prefs.setAnimationQuality(q) }
    fun setLocation(
        loc: PrayerLocation,
        source: String = "CITY_PRESET",
        gpsVerified: Boolean = false
    ) = viewModelScope.launch {
        prefs.setLocation(loc, source, gpsVerified)
        rescheduleAllNotifications()
    }
    fun setPrayerMethod(method: PrayerMethod) = viewModelScope.launch {
        prefs.setPrayerMethod(method)
        rescheduleAllNotifications()
    }
    fun setAsrSchool(school: AsrSchool) = viewModelScope.launch {
        prefs.setAsrSchool(school)
        rescheduleAllNotifications()
    }
    fun setHijriOffset(offset: Int) = viewModelScope.launch { prefs.setHijriOffset(offset) }
    fun setShowMawlid(show: Boolean) = viewModelScope.launch { prefs.setShowMawlid(show) }
    fun setQuranFontSize(sp: Float) = viewModelScope.launch { prefs.setQuranFontSize(sp) }
    fun setDailyGoal(goal: Int) = viewModelScope.launch { prefs.setDailyGoal(goal) }

    fun setPrayerNotification(prayerId: String, enabled: Boolean) = viewModelScope.launch {
        prefs.setPrayerNotification(prayerId, enabled)
        rescheduleAllNotifications()
    }

    fun setAllPrayerNotifications(enabled: Boolean) = viewModelScope.launch {
        prefs.setAllPrayerNotifications(enabled)
        rescheduleAllNotifications()
    }

    fun setAdhanSoundEnabled(enabled: Boolean) = viewModelScope.launch {
        prefs.setAdhanSoundEnabled(enabled)
        rescheduleAllNotifications()
    }

    fun setAdhanReminderMinutesBefore(minutes: Int) = viewModelScope.launch {
        prefs.setAdhanReminderMinutesBefore(minutes)
        rescheduleAllNotifications()
    }

    private fun schedulePrayerAlertsWithList(prayers: List<PrayerTimeEntry>, s: UserSettings) {
        val app = getApplication<Application>()
        ReminderScheduler.schedulePrayerAlerts(
            context = app,
            prayers = prayers,
            enabledMap = mapOf(
                "fajr" to s.notifyFajr,
                "dhuhr" to s.notifyDhuhr,
                "asr" to s.notifyAsr,
                "maghrib" to s.notifyMaghrib,
                "isha" to s.notifyIsha
            ),
            cityName = s.location.name,
            language = s.language,
            adhanSoundEnabled = s.adhanSoundEnabled,
            minutesBefore = s.adhanReminderMinutesBefore
        )
    }

    fun rescheduleAllNotifications() {
        val s = settings.value
        val app = getApplication<Application>()
        val currentList = _prayerTimes.value.ifEmpty {
            IslamicCalculations.calculatePrayerTimes(s.location, s.prayerMethod, s.asrSchool)
        }
        schedulePrayerAlertsWithList(currentList, s)
        ReminderScheduler.scheduleBuiltInSpiritualReminders(
            app, s.notifyMorningAdhkar, s.notifyEveningAdhkar, s.notifyFridayKahf, s.language
        )
    }

    fun addCustomReminder(title: String, body: String, hour: Int, minute: Int, category: String, route: String) =
        viewModelScope.launch {
            val defaultBody = if (settings.value.language == AppLanguage.KISWAHILI) {
                "Wakati wa kikumbusho chako cha ibada."
            } else {
                "Time for your Islamic reminder."
            }
            val entity = CustomReminderEntity(
                title = title.trim(),
                body = body.trim().ifBlank { defaultBody },
                hour = hour,
                minute = minute,
                category = category,
                targetRoute = route,
                enabled = true
            )
            val id = dao.insertReminder(entity)
            ReminderScheduler.scheduleCustomReminder(getApplication(), entity.copy(id = id))
        }

    fun toggleCustomReminder(reminder: CustomReminderEntity, enabled: Boolean) = viewModelScope.launch {
        dao.setReminderEnabled(reminder.id, enabled)
        ReminderScheduler.scheduleCustomReminder(getApplication(), reminder.copy(enabled = enabled))
    }

    fun deleteCustomReminder(reminder: CustomReminderEntity) = viewModelScope.launch {
        ReminderScheduler.cancelAlarm(getApplication(), (1000 + reminder.id).toInt())
        dao.deleteReminder(reminder.id)
    }

    fun sendTestNotification(): Boolean {
        val s = settings.value
        val lang = s.language
        val isSw = lang == AppLanguage.KISWAHILI
        val channel = if (s.adhanSoundEnabled) ReminderChannels.PRAYER else ReminderChannels.PRAYER_QUIET
        val posted = ReminderScheduler.postNow(
            context = getApplication(),
            id = 9999,
            title = if (isSw) "Muumini • Jaribio la Adhana" else "Muumini • Adhan Alert Test",
            body = if (isSw) {
                "Arifa halisi za Adhana zinafanya kazi kwa mji wa ${s.location.name}. Utakumbushwa kwa wakati wa Swala."
            } else {
                "Real Adhan notifications are active for ${s.location.name}. Prayer alerts will arrive on schedule."
            },
            channel = channel,
            category = "PRAYER",
            targetRoute = "prayers",
            language = lang
        )
        if (posted && s.adhanSoundEnabled) {
            ReminderScheduler.playAdhanChimePreview(getApplication())
        }
        return posted
    }

    fun clearNotificationLogs() = viewModelScope.launch { dao.clearNotificationLogs() }

    // Bookmarks
    fun toggleBookmark(key: String, type: String, title: String, arabic: String, body: String, reference: String) =
        viewModelScope.launch {
            val exists = bookmarks.value.any { it.key == key }
            if (exists) {
                dao.deleteBookmark(key)
            } else {
                dao.insertBookmark(BookmarkEntity(key, type, title, arabic, body, reference))
            }
        }

    // Greetings
    fun setStudioDraft(draft: StudioDraft?) {
        _studioDraft.value = draft
    }

    fun saveGreeting(entity: SavedGreetingEntity) = viewModelScope.launch {
        dao.insertGreeting(entity)
    }

    fun deleteGreeting(id: Long) = viewModelScope.launch {
        dao.deleteGreeting(id)
    }

    fun generateAiGreeting(
        occasion: String,
        recipient: String,
        recipientName: String,
        senderName: String,
        language: AppLanguage,
        tone: String,
        length: String,
        extraDetails: String
    ) {
        viewModelScope.launch {
            _aiState.value = AiGreetingUiState.Loading
            try {
                val res = aiService.generateGreeting(
                    occasion = occasion,
                    recipient = recipient,
                    recipientName = recipientName,
                    senderName = senderName,
                    language = language,
                    tone = tone,
                    length = length,
                    extraDetails = extraDetails
                )
                _aiState.value = AiGreetingUiState.Success(res)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("IslamicWishesVM", "AI Greeting generation failed", e)
                _aiState.value = AiGreetingUiState.Error(
                    e.localizedMessage ?: "Imeshindikana kutengeneza ujumbe wa AI. Hakikisha intaneti kisha jaribu tena."
                )
            }
        }
    }

    fun resetAiState() {
        _aiState.value = AiGreetingUiState.Idle
    }

    // Quran Reader & Online Full Mushaf Caching
    fun loadSurahAyahs(surahNumber: Int, forceDownload: Boolean = false) {
        viewModelScope.launch {
            if (!forceDownload) {
                val cached = dao.getCachedSurahAyahs(surahNumber)
                if (cached.isNotEmpty()) {
                    _surahFetchState.value = SurahFetchState.Loaded(
                        cached.map { AyahItem(it.surahNumber, it.ayahNumber, it.arabic, it.english, it.swahili) },
                        fromOffline = true
                    )
                    return@launch
                }
                val bundled = QuranContent.offlineBundledAyahs[surahNumber]
                if (bundled != null && surahNumber != 2) {
                    _surahFetchState.value = SurahFetchState.Loaded(bundled, fromOffline = true)
                    return@launch
                }
            }
            _surahFetchState.value = SurahFetchState.Loading
            try {
                val fetched = QuranContent.fetchFullSurahOnline(surahNumber)
                dao.insertCachedAyahs(
                    fetched.map { CachedAyahEntity(it.surahNumber, it.ayahNumber, it.arabic, it.english, it.swahili) }
                )
                _surahFetchState.value = SurahFetchState.Loaded(fetched, fromOffline = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val fallback = QuranContent.offlineBundledAyahs[surahNumber]
                if (fallback != null) {
                    _surahFetchState.value = SurahFetchState.Loaded(fallback, fromOffline = true)
                } else {
                    _surahFetchState.value = SurahFetchState.Error(
                        "Unganisha intaneti mara moja kupakua Sura ya $surahNumber kwa usomaji wa kudumu nje ya mtandao."
                    )
                }
            }
        }
    }

    fun searchOfflineAyahs(query: String) {
        val clean = query.trim()
        if (clean.length < 2) {
            _offlineAyahSearchResults.value = emptyList()
            return
        }
        viewModelScope.launch {
            _offlineAyahSearchResults.value = runCatching {
                dao.searchCachedAyahs(clean)
            }.getOrDefault(emptyList())
        }
    }

    fun downloadSingleSurahOffline(surahNumber: Int) {
        if (_quranOfflineState.value.isDownloading) return
        quranBulkJob?.cancel()
        quranBulkJob = viewModelScope.launch {
            _quranOfflineState.value = QuranOfflineDownloadState(
                isDownloading = true,
                completedSurahs = 0,
                totalSurahs = 1,
                statusMessage = "Inapakua Sura ya $surahNumber..."
            )
            runCatching {
                val fetched = QuranContent.fetchFullSurahOnline(surahNumber)
                dao.insertCachedAyahs(
                    fetched.map { CachedAyahEntity(it.surahNumber, it.ayahNumber, it.arabic, it.english, it.swahili) }
                )
            }.onSuccess {
                _quranOfflineState.value = QuranOfflineDownloadState(
                    isDownloading = false,
                    completedSurahs = 1,
                    totalSurahs = 1,
                    statusMessage = "Sura ya $surahNumber imehifadhiwa nje ya mtandao!"
                )
            }.onFailure { e ->
                if (e is CancellationException) throw e
                _quranOfflineState.value = QuranOfflineDownloadState(
                    isDownloading = false,
                    errorMessage = "Imeshindikana kupakua Sura ya $surahNumber. Hakikisha intaneti."
                )
            }
        }
    }

    fun downloadJuzAmmaOffline() {
        downloadSurahRangeOffline((78..114).toList(), "Juzuu ya 30 (Sura 78–114)")
    }

    fun downloadFullQuranOffline() {
        if (_quranOfflineState.value.isDownloading) return
        quranBulkJob?.cancel()
        quranBulkJob = viewModelScope.launch {
            val cached = cachedSurahNumbers.value.toSet()
            val missing = (1..114).filter { it !in cached }
            if (missing.isEmpty()) {
                _quranOfflineState.value = QuranOfflineDownloadState(
                    isDownloading = false,
                    completedSurahs = 114,
                    totalSurahs = 114,
                    statusMessage = "Qur'ani nzima (Sura 114) tayari iko nje ya mtandao!"
                )
                return@launch
            }
            if (missing.size > 20) {
                _quranOfflineState.value = QuranOfflineDownloadState(
                    isDownloading = true,
                    completedSurahs = 114 - missing.size,
                    totalSurahs = 114,
                    statusMessage = "Inapakua Kiarabu cha Uthmani (Sura 114)..."
                )
                val fullPackResult = runCatching {
                    val arMap = QuranContent.fetchFullEditionQuran("quran-uthmani")
                    _quranOfflineState.value = _quranOfflineState.value.copy(
                        statusMessage = "Inapakua tafsiri ya Kiingereza (Sahih Intl)..."
                    )
                    val enMap = QuranContent.fetchFullEditionQuran("en.sahih")
                    _quranOfflineState.value = _quranOfflineState.value.copy(
                        statusMessage = "Inapakua tafsiri ya Kiswahili (Sheikh Al-Barwani)..."
                    )
                    val swMap = QuranContent.fetchFullEditionQuran("sw.barwani")

                    var savedCount = 0
                    for (surahNum in 1..114) {
                        val arList = arMap[surahNum].orEmpty()
                        if (arList.isEmpty()) continue
                        val enMapByAyah = enMap[surahNum].orEmpty().toMap()
                        val swMapByAyah = swMap[surahNum].orEmpty().toMap()
                        val entities = arList.map { (ayahNum, arText) ->
                            CachedAyahEntity(
                                surahNumber = surahNum,
                                ayahNumber = ayahNum,
                                arabic = arText,
                                english = enMapByAyah[ayahNum].orEmpty(),
                                swahili = swMapByAyah[ayahNum].orEmpty()
                            )
                        }
                        dao.insertCachedAyahs(entities)
                        savedCount++
                        _quranOfflineState.value = QuranOfflineDownloadState(
                            isDownloading = true,
                            completedSurahs = savedCount,
                            totalSurahs = 114,
                            statusMessage = "Inahifadhi Sura $savedCount / 114 nje ya mtandao..."
                        )
                    }
                    savedCount
                }
                if (fullPackResult.isSuccess) {
                    _quranOfflineState.value = QuranOfflineDownloadState(
                        isDownloading = false,
                        completedSurahs = 114,
                        totalSurahs = 114,
                        statusMessage = "Alhamdulillah! Qur'ani nzima (Sura 114) sasa inapatikana nje ya mtandao!"
                    )
                    return@launch
                } else {
                    val err = fullPackResult.exceptionOrNull()
                    if (err is CancellationException) throw err
                }
            }
            downloadSurahRangeInternal(missing, "Qur'ani Kamili")
        }
    }

    private fun downloadSurahRangeOffline(targets: List<Int>, label: String) {
        if (_quranOfflineState.value.isDownloading) return
        quranBulkJob?.cancel()
        quranBulkJob = viewModelScope.launch {
            downloadSurahRangeInternal(targets, label)
        }
    }

    private suspend fun downloadSurahRangeInternal(targets: List<Int>, label: String) {
        val cached = cachedSurahNumbers.value.toSet()
        val missing = targets.filter { it !in cached }
        if (missing.isEmpty()) {
            _quranOfflineState.value = QuranOfflineDownloadState(
                isDownloading = false,
                completedSurahs = targets.size,
                totalSurahs = targets.size,
                statusMessage = "$label tayari imehifadhiwa nje ya mtandao!"
            )
            return
        }
        val total = targets.size
        var done = total - missing.size
        var failed = 0
        _quranOfflineState.value = QuranOfflineDownloadState(
            isDownloading = true,
            completedSurahs = done,
            totalSurahs = total,
            statusMessage = "Inapakua $label ($done/$total)..."
        )
        for (surahNum in missing) {
            runCatching {
                val fetched = QuranContent.fetchFullSurahOnline(surahNum)
                dao.insertCachedAyahs(
                    fetched.map { CachedAyahEntity(it.surahNumber, it.ayahNumber, it.arabic, it.english, it.swahili) }
                )
            }.onSuccess {
                done++
                _quranOfflineState.value = QuranOfflineDownloadState(
                    isDownloading = true,
                    completedSurahs = done,
                    totalSurahs = total,
                    statusMessage = "Imehifadhi Sura $surahNum ($done/$total)..."
                )
            }.onFailure { e ->
                if (e is CancellationException) throw e
                failed++
            }
        }
        _quranOfflineState.value = if (failed == 0) {
            QuranOfflineDownloadState(
                isDownloading = false,
                completedSurahs = done,
                totalSurahs = total,
                statusMessage = "Alhamdulillah! $label imehifadhiwa kikamilifu nje ya mtandao."
            )
        } else {
            QuranOfflineDownloadState(
                isDownloading = false,
                completedSurahs = done,
                totalSurahs = total,
                errorMessage = "Sura $done/$total zimehifadhiwa. $failed zilikwama — jaribu tena ukiwa na mtandao."
            )
        }
    }

    fun cancelQuranOfflineDownload() {
        quranBulkJob?.cancel()
        _quranOfflineState.value = _quranOfflineState.value.copy(
            isDownloading = false,
            statusMessage = "Upakuaji umesitishwa."
        )
    }

    fun clearQuranOfflineMessage() {
        _quranOfflineState.value = _quranOfflineState.value.copy(statusMessage = null, errorMessage = null)
    }

    fun updateReadingProgress(surahNumber: Int, surahName: String, ayahNumber: Int) = viewModelScope.launch {
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val current = readingProgress.value
        val previousToday = if (current?.lastReadDate == todayStr) current.todayAyahsRead else 0
        dao.upsertReadingProgress(
            ReadingProgressEntity(
                id = 1,
                surahNumber = surahNumber,
                surahName = surahName,
                lastAyahNumber = ayahNumber,
                todayAyahsRead = previousToday + 1,
                lastReadDate = todayStr
            )
        )
    }

    // Tasbih
    fun saveTasbihSession(label: String, arabic: String, count: Int, target: Int) = viewModelScope.launch {
        if (count > 0) {
            dao.insertTasbihSession(TasbihSessionEntity(dhikrLabel = label, arabic = arabic, count = count, target = target))
        }
    }

    // Ramadan Tracker
    fun upsertRamadanDay(day: RamadanDayEntity) = viewModelScope.launch {
        dao.upsertRamadanDay(day)
    }

    // 99 Names memorization
    fun toggleNameMemorized(number: Int, current: Boolean) = viewModelScope.launch {
        dao.setNameMemorized(MemorizedNameEntity(number, !current))
    }

    // Audio wrapper
    fun playAudioTrack(track: AudioTrackItem) = audioPlayer.playTrack(track)

    override fun onCleared() {
        super.onCleared()
        audioPlayer.releasePlayer()
    }
}

data class StudioDraft(
    val occasion: String,
    val recipientCategory: String,
    val title: String,
    val arabicPhrase: String,
    val message: String,
    val style: CardBackgroundStyle,
    val animation: GreetingAnimationPreset
)
