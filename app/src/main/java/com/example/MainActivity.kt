package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.cloud.ActivityType
import com.example.cloud.AppMonetizationConfig
import com.example.cloud.CloudUiState
import com.example.cloud.CloudUserSessionViewModel
import com.example.cloud.LocationSource
import com.example.cloud.SupporterTier
import com.example.cloud.attemptAutoSignIn
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import com.example.notifications.ReminderChannels
import com.example.notifications.ReminderScheduler
import com.example.ui.IslamicWishesViewModel
import com.example.ui.StudioDraft
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.components.tr
import com.example.ui.screens.AboutUsScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AudioScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.GreetingStudioScreen
import com.example.ui.screens.HadithLibraryScreen
import com.example.ui.screens.HajjUmrahScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.NamesOfAllahScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PrayerGuideScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaCompassScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.QuranTeacherScreen
import com.example.ui.screens.RamadanCompanionScreen
import com.example.ui.screens.SettingsAndBookmarksScreen
import com.example.ui.screens.SupportAndMonetizationScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.WishesScreen
import com.example.ui.screens.ZakahScreen
import com.example.ui.theme.IslamicWishesTheme
import com.example.utils.DeviceLocationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import java.util.Locale
import kotlin.math.abs

private data class BottomNavDest(
    val route: String,
    val labelEn: String,
    val labelSw: String,
    val labelAr: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Enable full edge-to-edge layout
        enableEdgeToEdge()

        val startDeepLink = intent?.getStringExtra(ReminderChannels.EXTRA_ROUTE)

        setContent {
            IslamicWishesRoot(initialRoute = startDeepLink)
        }
    }
}

@Composable
private fun IslamicWishesRoot(
    initialRoute: String?,
    vm: IslamicWishesViewModel = viewModel()
) {
    val settings by vm.settings.collectAsStateWithLifecycle()
    val bookmarks by vm.bookmarks.collectAsStateWithLifecycle()
    val savedGreetings by vm.savedGreetings.collectAsStateWithLifecycle()
    val tasbihSessions by vm.tasbihSessions.collectAsStateWithLifecycle()
    val customReminders by vm.customReminders.collectAsStateWithLifecycle()
    val notificationLogs by vm.notificationLogs.collectAsStateWithLifecycle()
    val ramadanDays by vm.ramadanDays.collectAsStateWithLifecycle()
    val readingProgress by vm.readingProgress.collectAsStateWithLifecycle()
    val memorizedNames by vm.memorizedNames.collectAsStateWithLifecycle()
    val cachedSurahs by vm.cachedSurahNumbers.collectAsStateWithLifecycle()
    val prayers by vm.prayerTimes.collectAsStateWithLifecycle()
    val countdown by vm.nextPrayerCountdown.collectAsStateWithLifecycle()
    val hijriToday by vm.hijriToday.collectAsStateWithLifecycle()
    val upcomingEvents by vm.upcomingEvents.collectAsStateWithLifecycle()
    val liveStatus by vm.liveDataStatus.collectAsStateWithLifecycle()
    val reciters by vm.reciters.collectAsStateWithLifecycle()
    val citySearchState by vm.citySearchState.collectAsStateWithLifecycle()
    val hadithFeedState by vm.hadithFeedState.collectAsStateWithLifecycle()
    val aiState by vm.aiState.collectAsStateWithLifecycle()
    val surahFetchState by vm.surahFetchState.collectAsStateWithLifecycle()
    val quranOfflineState by vm.quranOfflineState.collectAsStateWithLifecycle()
    val offlineSearchResults by vm.offlineAyahSearchResults.collectAsStateWithLifecycle()
    val studioDraft by vm.studioDraft.collectAsStateWithLifecycle()
    val audioState by vm.audioState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Optional Authentication: guest experience works completely without signing in.
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    // Silent Credential Manager auto sign-in if previously authorized (non-blocking)
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    // Scoped Cloud Session ViewModel ONLY created while currentUser != null (zero unauthenticated queries)
    val cloudVm: CloudUserSessionViewModel? = currentUser?.uid?.let { uid ->
        key(uid) {
            viewModel(
                key = "cloud_session_$uid",
                factory = CloudUserSessionViewModel.factory(context, uid)
            )
        }
    }

    val isAdmin = cloudVm?.let { it.isAdmin.collectAsStateWithLifecycle().value } ?: false
    val adminChecked = cloudVm?.let { it.adminChecked.collectAsStateWithLifecycle().value } ?: true
    val ownProfileState = cloudVm?.let { it.ownProfileState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(null)
    val appConfigState = cloudVm?.let { it.appConfigState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(null)
    val ownPaymentsState = cloudVm?.let { it.ownPaymentsState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(emptyList())
    val allUsersState = cloudVm?.let { it.allUsersState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(emptyList())
    val allActivitiesState = cloudVm?.let { it.allActivitiesState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(emptyList())
    val allPaymentsState = cloudVm?.let { it.allPaymentsState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(emptyList())
    val allAdminsState = cloudVm?.let { it.allAdminsState.collectAsStateWithLifecycle().value }
        ?: CloudUiState.Success(emptyList())
    val cloudFeedback = cloudVm?.let { it.actionFeedback.collectAsStateWithLifecycle().value }

    val ownProfile = (ownProfileState as? CloudUiState.Success)?.data
    val appConfig = (appConfigState as? CloudUiState.Success)?.data ?: AppMonetizationConfig()
    val isPlusUser = ownProfile?.resolvedSupporterTier() == SupporterTier.PLUS

    // Location permission & real GPS tracking state (foreground only, Play Policy compliant)
    var hasLocationPermission by remember {
        mutableStateOf(DeviceLocationHelper.hasLocationPermission(context))
    }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var lastLoggedGpsKey by remember { mutableStateOf<String?>(null) }
    var requestedLocationOnce by remember { mutableStateOf(false) }

    fun fetchAndSyncRealLocation(showUnavailableToast: Boolean = false) {
        if (!DeviceLocationHelper.hasLocationPermission(context)) return
        if (isFetchingLocation) return
        isFetchingLocation = true
        DeviceLocationHelper.fetchRealLocation(
            context = context,
            scope = scope,
            onSuccess = { gpsLoc ->
                isFetchingLocation = false
                vm.setLocation(gpsLoc, "GPS", true)
                val activeCloudVm = cloudVm
                val activeUser = Firebase.auth.currentUser
                if (activeUser != null && activeCloudVm != null) {
                    val locKey = "${activeUser.uid}_${String.format(Locale.US, "%.2f", gpsLoc.latitude)}_${String.format(Locale.US, "%.2f", gpsLoc.longitude)}"
                    val shouldLog = locKey != lastLoggedGpsKey && (
                        lastLoggedGpsKey == null ||
                            abs(gpsLoc.latitude - settings.location.latitude) > 0.005 ||
                            abs(gpsLoc.longitude - settings.location.longitude) > 0.005 ||
                            !settings.gpsVerified
                        )
                    activeCloudVm.syncLocationAndProfile(
                        location = gpsLoc,
                        source = LocationSource.GPS,
                        gpsVerified = true,
                        languageCode = settings.language.code,
                        lastActivityTitle = if (shouldLog) "Mahali Halisi (GPS): ${gpsLoc.name}" else null
                    )
                    if (shouldLog) {
                        lastLoggedGpsKey = locKey
                        activeCloudVm.logUserActivity(
                            type = ActivityType.LOCATION_UPDATE,
                            title = "Mahali Halisi (GPS): ${gpsLoc.name}",
                            details = "Lat ${String.format(Locale.US, "%.5f", gpsLoc.latitude)}, Lon ${String.format(Locale.US, "%.5f", gpsLoc.longitude)} (${gpsLoc.country})",
                            location = gpsLoc
                        )
                    }
                }
            },
            onUnavailable = {
                isFetchingLocation = false
                if (showUnavailableToast) {
                    android.widget.Toast.makeText(
                        context,
                        tr(
                            settings.language,
                            "Please turn on GPS on your device to get your real location.",
                            "Tafadhali washa GPS kwenye simu yako kupata eneo halisi.",
                            "يرجى تفعيل GPS للحصول على الموقع."
                        ),
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    val locationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        hasLocationPermission = granted || DeviceLocationHelper.hasLocationPermission(context)
        if (hasLocationPermission) {
            fetchAndSyncRealLocation(showUnavailableToast = true)
        }
    }

    fun requestOrRefreshLocation() {
        val currentlyGranted = DeviceLocationHelper.hasLocationPermission(context)
        hasLocationPermission = currentlyGranted
        if (currentlyGranted) {
            fetchAndSyncRealLocation(showUnavailableToast = true)
        } else {
            locationPermLauncher.launch(DeviceLocationHelper.LOCATION_PERMISSIONS)
        }
    }

    // Automatically sync user's real location & language when signed in
    LaunchedEffect(
        currentUser?.uid,
        settings.location,
        settings.locationSource,
        settings.gpsVerified,
        settings.language
    ) {
        if (currentUser != null && cloudVm != null) {
            cloudVm.syncLocationAndProfile(
                location = settings.location,
                source = LocationSource.fromWire(settings.locationSource),
                gpsVerified = settings.gpsVerified,
                languageCode = settings.language.code
            )
        }
    }

    // Immediately pull a fresh real GPS fix whenever the user signs in with location enabled
    LaunchedEffect(currentUser?.uid, hasLocationPermission) {
        if (hasLocationPermission && (currentUser != null || !settings.gpsVerified)) {
            fetchAndSyncRealLocation(showUnavailableToast = false)
        }
    }

    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val layoutDir = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route ?: "home"

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            vm.rescheduleAllNotifications()
        }
        // Prompt for foreground location after notification dialog completes so dialogs don't collide
        if (!requestedLocationOnce && !DeviceLocationHelper.hasLocationPermission(context)) {
            requestedLocationOnce = true
            locationPermLauncher.launch(DeviceLocationHelper.LOCATION_PERMISSIONS)
        } else if (DeviceLocationHelper.hasLocationPermission(context)) {
            hasLocationPermission = true
            fetchAndSyncRealLocation(showUnavailableToast = false)
        }
    }

    LaunchedEffect(Unit) {
        val needNotif = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !ReminderScheduler.hasNotificationPermission(context)
        if (needNotif) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!requestedLocationOnce && !DeviceLocationHelper.hasLocationPermission(context)) {
            requestedLocationOnce = true
            locationPermLauncher.launch(DeviceLocationHelper.LOCATION_PERMISSIONS)
        } else if (DeviceLocationHelper.hasLocationPermission(context)) {
            hasLocationPermission = true
            fetchAndSyncRealLocation(showUnavailableToast = false)
        }
    }

    LaunchedEffect(initialRoute) {
        if (!initialRoute.isNullOrBlank() && initialRoute != "home") {
            runCatching { navController.navigate(initialRoute) }
        }
    }

    val topDestinations = listOf(
        BottomNavDest("home", "Home", "Nyumbani", "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home),
        BottomNavDest("wishes", "Wishes", "Salamu", "التهاني", Icons.Rounded.CardGiftcard, Icons.Outlined.CardGiftcard),
        BottomNavDest("quran", "Quran", "Qur'ani", "القرآن", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
        BottomNavDest("duas", "Duas", "Dua", "الأدعية", Icons.Rounded.SelfImprovement, Icons.Outlined.SelfImprovement),
        BottomNavDest("tools", "Tools", "Zana", "الأدوات", Icons.Rounded.GridView, Icons.Outlined.GridView)
    )
    val showBottomBar = currentRoute in topDestinations.map { it.route } || currentRoute in listOf("messages", "audio", "calendar")

    fun go(route: String) {
        navController.navigate(route) {
            if (route in topDestinations.map { it.route }) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            } else {
                launchSingleTop = true
            }
        }
    }

    fun draftFromTemplate(tmpl: com.example.data.model.GreetingTemplate): StudioDraft {
        val isSw = settings.language == AppLanguage.KISWAHILI
        return StudioDraft(
            occasion = tmpl.occasion,
            recipientCategory = tmpl.recipientCategory,
            title = if (isSw) tmpl.titleSw else tmpl.titleEn,
            arabicPhrase = tmpl.arabicHeadline,
            message = if (isSw) tmpl.messageSw else tmpl.messageEn,
            style = tmpl.style,
            animation = tmpl.animationPreset
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        IslamicWishesTheme(darkTheme = isDark) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    Column {
                        if (currentRoute != "audio") {
                            MiniAudioPlayerBar(
                                audioState = audioState,
                                language = settings.language,
                                onTogglePlay = { vm.audioPlayer.togglePlayPause() },
                                onClose = { vm.audioPlayer.stopAndClear() },
                                onOpenAudio = { go("audio") }
                            )
                        }
                        if (showBottomBar) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { go(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.iconSelected else dest.iconUnselected,
                                                contentDescription = dest.labelSw
                                            )
                                        },
                                        label = {
                                            Text(tr(settings.language, dest.labelEn, dest.labelSw, dest.labelAr))
                                        },
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    NavHost(navController = navController, startDestination = "home") {
                        composable("home") {
                            HomeScreen(
                                settings = settings,
                                hijriToday = hijriToday,
                                prayers = prayers,
                                nextPrayerCountdown = countdown,
                                upcomingEvents = upcomingEvents,
                                bookmarks = bookmarks,
                                liveStatus = liveStatus,
                                onNavigate = { go(it) },
                                onOpenTemplateInStudio = { tmpl ->
                                    vm.setStudioDraft(draftFromTemplate(tmpl))
                                    go("studio")
                                },
                                onToggleBookmark = vm::toggleBookmark,
                                appConfig = if (currentUser != null) appConfig else null,
                                isPlusUser = isPlusUser,
                                onSponsorClick = { cloudVm?.recordSponsorClick() },
                                hasLocationPermission = hasLocationPermission,
                                isFetchingLocation = isFetchingLocation,
                                onRequestOrRefreshLocation = { requestOrRefreshLocation() }
                            )
                        }
                        composable("wishes") {
                            WishesScreen(
                                language = settings.language,
                                savedGreetings = savedGreetings,
                                onOpenStudio = { vm.setStudioDraft(null); go("studio") },
                                onSelectTemplate = { tmpl ->
                                    vm.setStudioDraft(draftFromTemplate(tmpl))
                                    go("studio")
                                },
                                onDeleteSaved = vm::deleteGreeting
                            )
                        }
                        composable("studio") {
                            GreetingStudioScreen(
                                settings = settings,
                                draft = studioDraft,
                                aiState = aiState,
                                onBack = { navController.popBackStack() },
                                onGenerateAi = vm::generateAiGreeting,
                                onResetAiState = vm::resetAiState,
                                onSaveGreeting = { entity ->
                                    vm.saveGreeting(entity)
                                    cloudVm?.logUserActivity(
                                        type = ActivityType.GREETING_CARD,
                                        title = "Alihifadhi kadi: ${entity.title}",
                                        details = "${entity.occasion} • ${entity.recipientCategory}",
                                        location = settings.location
                                    )
                                }
                            )
                        }
                        composable("quran") {
                            QuranScreen(
                                settings = settings,
                                bookmarks = bookmarks,
                                readingProgress = readingProgress,
                                cachedSurahs = cachedSurahs,
                                fetchState = surahFetchState,
                                onLoadSurah = vm::loadSurahAyahs,
                                onUpdateProgress = { surahNum, surahName, ayahNum ->
                                    vm.updateReadingProgress(surahNum, surahName, ayahNum)
                                    cloudVm?.logUserActivity(
                                        type = ActivityType.QURAN_READ,
                                        title = "Alisoma $surahName ($surahNum:$ayahNum)",
                                        details = "Maendeleo ya usomaji wa Qur'ani",
                                        location = settings.location
                                    )
                                },
                                onFontSizeChange = vm::setQuranFontSize,
                                onToggleBookmark = vm::toggleBookmark,
                                onPlayAudio = vm::playAudioTrack,
                                onOpenQuranTeacher = { go("quran_teacher") },
                                offlineDownloadState = quranOfflineState,
                                offlineSearchResults = offlineSearchResults,
                                onDownloadFullQuran = vm::downloadFullQuranOffline,
                                onDownloadJuzAmma = vm::downloadJuzAmmaOffline,
                                onDownloadSingleSurah = vm::downloadSingleSurahOffline,
                                onCancelOfflineDownload = vm::cancelQuranOfflineDownload,
                                onSearchOfflineAyahs = vm::searchOfflineAyahs
                            )
                        }
                        composable("duas") {
                            DuasScreen(
                                language = settings.language,
                                bookmarks = bookmarks,
                                onToggleBookmark = vm::toggleBookmark
                            )
                        }
                        composable("messages") {
                            MessagesScreen(
                                language = settings.language,
                                bookmarks = bookmarks,
                                onToggleBookmark = vm::toggleBookmark,
                                onOpenInStudio = { draft -> vm.setStudioDraft(draft); go("studio") }
                            )
                        }
                        composable("audio") {
                            AudioScreen(
                                language = settings.language,
                                audioState = audioState,
                                reciters = reciters,
                                onPlayTrack = vm::playAudioTrack,
                                onSeek = { vm.audioPlayer.seekTo(it) },
                                onToggleRepeat = { vm.audioPlayer.toggleRepeat() },
                                onSetSpeed = { vm.audioPlayer.setSpeed(it) },
                                onSetSleepTimer = { vm.audioPlayer.setSleepTimerMinutes(it) },
                                onDownload = { vm.audioPlayer.downloadTrack(it) },
                                onDeleteDownload = { vm.audioPlayer.deleteDownload(it) }
                            )
                        }
                        composable("calendar") {
                            CalendarScreen(
                                settings = settings,
                                hijriToday = hijriToday,
                                upcomingEvents = upcomingEvents,
                                liveStatus = liveStatus,
                                onAdjustHijriOffset = vm::setHijriOffset,
                                onToggleMawlid = vm::setShowMawlid,
                                onDesignOccasionCard = { draft -> vm.setStudioDraft(draft); go("studio") }
                            )
                        }
                        composable("tools") {
                            ToolsHubScreen(language = settings.language, onNavigate = { go(it) })
                        }
                        composable("prayers") {
                            PrayerTimesScreen(
                                settings = settings,
                                prayers = prayers,
                                nextPrayerCountdown = countdown,
                                liveStatus = liveStatus,
                                citySearchState = citySearchState,
                                onBack = { navController.popBackStack() },
                                onSelectLocation = { loc -> vm.setLocation(loc, "CITY_PRESET", false) },
                                onSelectMethod = vm::setPrayerMethod,
                                onSelectAsrSchool = vm::setAsrSchool,
                                onTogglePrayerNotify = vm::setPrayerNotification,
                                onSearchCity = vm::searchCity,
                                onClearCitySearch = vm::clearCitySearch,
                                onRefreshLive = vm::refreshLivePrayerAndCalendar,
                                onOpenPrayerGuide = { go("prayer_guide") },
                                onToggleAdhanSound = vm::setAdhanSoundEnabled,
                                onToggleAllAdhan = vm::setAllPrayerNotifications,
                                onSendTestAdhan = {
                                    val ok = vm.sendTestNotification()
                                    if (ok) {
                                        cloudVm?.logUserActivity(
                                            type = ActivityType.ADHAN_ALERT,
                                            title = "Alijaribu arifa ya Adhana (${settings.location.name})",
                                            details = "Sauti ya Adhana: ${if (settings.adhanSoundEnabled) "Imewashwa" else "Kimya"}",
                                            location = settings.location
                                        )
                                    }
                                    ok
                                },
                                onOpenNotifications = { go("notifications") },
                                onSelectLocationWithSource = { loc, src, gps ->
                                    vm.setLocation(loc, src, gps)
                                    cloudVm?.logUserActivity(
                                        type = ActivityType.LOCATION_UPDATE,
                                        title = "Alisasisha mahali: ${loc.name}",
                                        details = "$src (${loc.latitude}, ${loc.longitude})",
                                        location = loc
                                    )
                                }
                            )
                        }
                        composable("qibla") {
                            QiblaCompassScreen(
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onSelectLocation = { loc -> vm.setLocation(loc, "CITY_PRESET", false) },
                                onSelectLocationWithSource = { loc, src, gps ->
                                    vm.setLocation(loc, src, gps)
                                    cloudVm?.logUserActivity(
                                        type = ActivityType.LOCATION_UPDATE,
                                        title = "Dira ya Qibla GPS: ${loc.name}",
                                        details = "$src (${loc.latitude}, ${loc.longitude})",
                                        location = loc
                                    )
                                }
                            )
                        }
                        composable("zakah") {
                            ZakahScreen(
                                language = settings.language,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("prayer_guide") {
                            PrayerGuideScreen(
                                language = settings.language,
                                bookmarks = bookmarks,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = vm::toggleBookmark
                            )
                        }
                        composable("quran_teacher") {
                            QuranTeacherScreen(
                                language = settings.language,
                                bookmarks = bookmarks,
                                cachedSurahs = cachedSurahs,
                                surahFetchState = surahFetchState,
                                onLoadCachedSurah = { num -> vm.loadSurahAyahs(num, false) },
                                onToggleBookmark = vm::toggleBookmark,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("tasbih") {
                            TasbihScreen(
                                language = settings.language,
                                sessions = tasbihSessions,
                                onBack = { navController.popBackStack() },
                                onSaveSession = { label, arabic, count, target ->
                                    vm.saveTasbihSession(label, arabic, count, target)
                                    cloudVm?.logUserActivity(
                                        type = ActivityType.TASBIH,
                                        title = "Tasbihi: $label ($count/$target)",
                                        details = arabic,
                                        location = settings.location
                                    )
                                }
                            )
                        }
                        composable("names") {
                            NamesOfAllahScreen(
                                language = settings.language,
                                memorized = memorizedNames,
                                onBack = { navController.popBackStack() },
                                onToggleMemorized = vm::toggleNameMemorized
                            )
                        }
                        composable("hadith") {
                            HadithLibraryScreen(
                                language = settings.language,
                                bookmarks = bookmarks,
                                hadithFeedState = hadithFeedState,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = vm::toggleBookmark,
                                onLoadMoreLiveHadiths = vm::loadMoreLiveHadiths
                            )
                        }
                        composable("ramadan") {
                            RamadanCompanionScreen(
                                language = settings.language,
                                prayers = prayers,
                                ramadanDays = ramadanDays,
                                onBack = { navController.popBackStack() },
                                onUpsertDay = vm::upsertRamadanDay
                            )
                        }
                        composable("hajj") {
                            HajjUmrahScreen(
                                language = settings.language,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("notifications") {
                            NotificationsScreen(
                                settings = settings,
                                customReminders = customReminders,
                                logs = notificationLogs,
                                onBack = { navController.popBackStack() },
                                onTogglePrayer = vm::setPrayerNotification,
                                onAddReminder = vm::addCustomReminder,
                                onToggleReminder = vm::toggleCustomReminder,
                                onDeleteReminder = vm::deleteCustomReminder,
                                onSendTest = vm::sendTestNotification,
                                onClearLogs = vm::clearNotificationLogs,
                                onToggleAdhanSound = vm::setAdhanSoundEnabled,
                                onSetAdhanOffset = vm::setAdhanReminderMinutesBefore,
                                onToggleAllAdhan = vm::setAllPrayerNotifications
                            )
                        }
                        composable("settings") {
                            SettingsAndBookmarksScreen(
                                settings = settings,
                                bookmarks = bookmarks,
                                onBack = { navController.popBackStack() },
                                onLanguageChange = vm::setLanguage,
                                onThemeChange = vm::setThemeMode,
                                onAnimQualityChange = vm::setAnimationQuality,
                                onRemoveBookmark = { key ->
                                    val item = bookmarks.find { it.key == key }
                                    if (item != null) {
                                        vm.toggleBookmark(item.key, item.itemType, item.title, item.arabicText, item.bodyText, item.reference)
                                    }
                                },
                                onOpenAbout = { go("about") },
                                currentUser = currentUser,
                                isAdmin = isAdmin,
                                isPlusUser = isPlusUser,
                                onAuthChanged = { currentUser = Firebase.auth.currentUser },
                                onOpenAdminPanel = { go("admin") },
                                onOpenSupport = { go("support") },
                                hasLocationPermission = hasLocationPermission,
                                isFetchingLocation = isFetchingLocation,
                                onRequestOrRefreshLocation = { requestOrRefreshLocation() }
                            )
                        }
                        composable("support") {
                            SupportAndMonetizationScreen(
                                language = settings.language,
                                currentUser = currentUser,
                                ownProfile = ownProfile,
                                appConfig = appConfig,
                                ownPaymentsState = ownPaymentsState,
                                actionFeedback = cloudFeedback,
                                onClearFeedback = { cloudVm?.clearFeedback() },
                                onSubmitPayment = { plan, amount, channel, ref, phone, note ->
                                    cloudVm?.submitPayment(
                                        planType = plan,
                                        amountTzs = amount,
                                        channel = channel,
                                        transactionRef = ref,
                                        payerPhone = phone,
                                        note = note,
                                        location = settings.location
                                    )
                                },
                                onAuthChanged = { currentUser = Firebase.auth.currentUser },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("admin") {
                            AdminPanelScreen(
                                language = settings.language,
                                currentUser = currentUser,
                                isAdmin = isAdmin,
                                adminChecked = adminChecked,
                                usersState = allUsersState,
                                activitiesState = allActivitiesState,
                                paymentsState = allPaymentsState,
                                adminsState = allAdminsState,
                                appConfigState = appConfigState,
                                actionFeedback = cloudFeedback,
                                onClearFeedback = { cloudVm?.clearFeedback() },
                                onToggleUserStatus = { user -> cloudVm?.toggleUserSuspended(user) },
                                onToggleUserPlus = { user -> cloudVm?.toggleUserPlusTier(user) },
                                onToggleAdminRole = { user, currentlyAdmin ->
                                    cloudVm?.toggleAdminRole(user, currentlyAdmin)
                                },
                                onModerateActivity = { id, status, note ->
                                    cloudVm?.moderateActivity(id, status, note)
                                },
                                onDeleteActivity = { id -> cloudVm?.deleteActivity(id) },
                                onReviewPayment = { payment, approve ->
                                    cloudVm?.reviewPayment(payment, approve)
                                },
                                onSaveAppConfig = { cfg -> cloudVm?.saveAppConfig(cfg) },
                                onAuthChanged = {
                                    currentUser = Firebase.auth.currentUser
                                    cloudVm?.refreshAdminStatus()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("about") {
                            AboutUsScreen(
                                language = settings.language,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
