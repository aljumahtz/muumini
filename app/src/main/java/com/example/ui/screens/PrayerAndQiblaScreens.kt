package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.calc.IslamicCalculations
import com.example.data.local.UserSettings
import com.example.data.model.AppLanguage
import com.example.data.model.AsrSchool
import com.example.data.model.PRESET_LOCATIONS
import com.example.data.model.PrayerLocation
import com.example.data.model.PrayerMethod
import com.example.data.model.PrayerTimeEntry
import com.example.data.remote.IslamicLiveServices
import com.example.notifications.ReminderScheduler
import com.example.sensors.QiblaSensorManager
import com.example.ui.CitySearchState
import com.example.ui.LiveDataStatus
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.arabicTextStyle
import com.example.utils.DeviceLocationHelper
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.launch
import java.util.TimeZone
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PrayerTimesScreen(
    settings: UserSettings,
    prayers: List<PrayerTimeEntry>,
    nextPrayerCountdown: String,
    liveStatus: LiveDataStatus,
    citySearchState: CitySearchState,
    onBack: () -> Unit,
    onSelectLocation: (PrayerLocation) -> Unit,
    onSelectMethod: (PrayerMethod) -> Unit,
    onSelectAsrSchool: (AsrSchool) -> Unit,
    onTogglePrayerNotify: (String, Boolean) -> Unit,
    onSearchCity: (String) -> Unit,
    onClearCitySearch: () -> Unit,
    onRefreshLive: () -> Unit,
    onOpenPrayerGuide: () -> Unit = {},
    onToggleAdhanSound: (Boolean) -> Unit = {},
    onToggleAllAdhan: (Boolean) -> Unit = {},
    onSendTestAdhan: () -> Boolean = { false },
    onOpenNotifications: () -> Unit = {},
    onSelectLocationWithSource: ((PrayerLocation, String, Boolean) -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = settings.language
    var cityQuery by remember { mutableStateOf("") }
    var isFetchingGps by remember { mutableStateOf(false) }
    var hasNotifPermission by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }
    val notifPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onToggleAllAdhan(true)
            Toast.makeText(
                context,
                tr(lang, "Adhan notifications enabled!", "Arifa za Adhana zimeruhusiwa!", "تم تفعيل تنبيهات الأذان"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @SuppressLint("MissingPermission")
    fun applyGpsCoords(lat: Double, lon: Double) {
        scope.launch {
            val (cityName, countryName) = IslamicLiveServices.reverseGeocodeCity(context, lat, lon)
            val tzHours = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
            val gpsLoc = PrayerLocation(
                id = "gps_${lat.toInt()}_${lon.toInt()}",
                name = cityName,
                country = countryName,
                latitude = lat,
                longitude = lon,
                utcOffsetHours = tzHours
            )
            if (onSelectLocationWithSource != null) onSelectLocationWithSource(gpsLoc, "GPS", true)
            else onSelectLocation(gpsLoc)
            isFetchingGps = false
            Toast.makeText(
                context,
                tr(lang, "Prayer times updated for $cityName", "Nyakati zimesawazishwa: $cityName", "تم التحديث"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @SuppressLint("MissingPermission")
    fun fetchGpsLocation() {
        isFetchingGps = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    applyGpsCoords(loc.latitude, loc.longitude)
                } else {
                    client.lastLocation.addOnSuccessListener { last ->
                        if (last != null) {
                            applyGpsCoords(last.latitude, last.longitude)
                        } else {
                            isFetchingGps = false
                            Toast.makeText(
                                context,
                                tr(lang, "Turn on GPS or select a Tanzania city below", "Washa GPS au chagua mji wa Tanzania hapo chini", "فعّل GPS"),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }.addOnFailureListener { isFetchingGps = false }
                }
            }
            .addOnFailureListener {
                client.lastLocation.addOnSuccessListener { last ->
                    if (last != null) applyGpsCoords(last.latitude, last.longitude)
                    else isFetchingGps = false
                }.addOnFailureListener { isFetchingGps = false }
            }
    }

    val locPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        if (res[Manifest.permission.ACCESS_FINE_LOCATION] == true || res[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            fetchGpsLocation()
        }
    }

    val notifyMap = mapOf(
        "fajr" to settings.notifyFajr,
        "dhuhr" to settings.notifyDhuhr,
        "asr" to settings.notifyAsr,
        "maghrib" to settings.notifyMaghrib,
        "isha" to settings.notifyIsha
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prayer_times_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(lang, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr(lang, "Prayer Timetable", "Nyakati za Swala", "مواقيت الصلاة"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text("${settings.location.name}, ${settings.location.country}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                }
                IconButton(onClick = onRefreshLive) {
                    Icon(Icons.Rounded.Refresh, tr(lang, "Sync live", "Sasisha", "تحديث"), tint = ChampagneGold)
                }
                IconButton(onClick = {
                    if (DeviceLocationHelper.hasLocationPermission(context)) fetchGpsLocation()
                    else locPermLauncher.launch(DeviceLocationHelper.LOCATION_PERMISSIONS)
                }) {
                    if (isFetchingGps) {
                        CircularProgressIndicator(color = LuminousGold, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Rounded.MyLocation, tr(lang, "Use GPS", "Tumia GPS", "الموقع الحالي"), tint = LuminousGold)
                    }
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val next = prayers.firstOrNull { it.isNext }
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val statusBadge = when {
                            liveStatus.isSyncingPrayerApi -> tr(lang, "Syncing AlAdhan API...", "Inapakia ratiba mubashara...", "جاري التحديث...")
                            liveStatus.isLivePrayerApi -> tr(lang, "AlAdhan Live • ${liveStatus.timezoneId}", "AlAdhan Mubashara • ${liveStatus.timezoneId}", "توقيت مباشر")
                            else -> tr(lang, "Offline Astronomical Calculation", "Hesabu ya Kifalaki Nje ya Mtandao", "حساب فلكي")
                        }
                        IslamicPillBadge(
                            text = statusBadge,
                            containerColor = LuminousGold.copy(alpha = 0.2f),
                            contentColor = ChampagneGold
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = next?.let { "${it.displayName(lang)} • ${it.formattedTime()}" } ?: "--:--",
                            fontFamily = PlayfairFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp,
                            color = IvoryText
                        )
                        Text(
                            text = "${tr(lang, "In", "Baada ya", "بعد")} $nextPrayerCountdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = LuminousGold
                        )
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPrayerGuide() }
                        .testTag("prayers_open_guide_button")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Mosque, null, tint = DeepIslamicGreen, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr(lang, "How to Pray Every Prayer", "Namna ya Kuswali Kila Aina ya Swala", "صفة كل صلاة"),
                                style = MaterialTheme.typography.titleSmall,
                                color = DeepIslamicGreen
                            )
                            Text(
                                tr(lang, "Fard, Jumu'ah, Eid, Janazah, Safar, Tahajjud & more", "Faradhi, Ijumaa, Idd, Maiti, Safari, Witri, Dhuha...", "تعلم خطوة بخطوة"),
                                style = MaterialTheme.typography.bodySmall,
                                color = DeepIslamicGreen.copy(alpha = 0.8f)
                            )
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = DeepIslamicGreen)
                    }
                }
            }

            item {
                val allEnabled = settings.notifyFajr && settings.notifyDhuhr && settings.notifyAsr && settings.notifyMaghrib && settings.notifyIsha
                val exactAllowed = ReminderScheduler.canScheduleExactAlarms(context)
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (hasNotifPermission) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.secondaryContainer
                    ),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("prayers_adhan_notification_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr(lang, "Adhan Reminder Notifications", "Arifa za Kengele ya Adhana", "تنبيهات الأذان"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepIslamicGreen
                                )
                                Text(
                                    text = if (hasNotifPermission) {
                                        if (settings.adhanReminderMinutesBefore > 0) {
                                            tr(
                                                lang,
                                                "Alerts ${settings.adhanReminderMinutesBefore} min before Adhan",
                                                "Arifa dakika ${settings.adhanReminderMinutesBefore} kabla ya Adhana",
                                                "تنبيه قبل الأذان"
                                            )
                                        } else {
                                            tr(lang, "Active for daily Adhan times", "Zimewashwa kwa nyakati za Adhana", "مفعل لأوقات الأذان")
                                        }
                                    } else {
                                        tr(lang, "Permission required for Adhan alerts", "Ruhusu arifa kupata ukumbusho wa Adhana", "مطلوب إذن الإشعارات")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = hasNotifPermission && allEnabled,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleAllAdhan(wantEnable)
                                    }
                                },
                                modifier = Modifier.testTag("prayers_master_adhan_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = DeepIslamicGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    tr(lang, "Adhan Chime Sound", "Piga Sauti ya Adhana", "صوت الأذان"),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Switch(
                                checked = settings.adhanSoundEnabled,
                                onCheckedChange = onToggleAdhanSound,
                                modifier = Modifier.testTag("prayers_adhan_sound_switch")
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Button(
                                    onClick = { notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                    modifier = Modifier.testTag("prayers_allow_notif_btn")
                                ) {
                                    Text(tr(lang, "Allow Adhan", "Ruhusu Adhana", "سماح"), color = IvoryText)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        val sent = onSendTestAdhan()
                                        if (sent) {
                                            Toast.makeText(
                                                context,
                                                tr(lang, "Adhan test notification sent!", "Arifa ya majaribio ya Adhana imetumwa!", "تم الإرسال"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    modifier = Modifier.testTag("prayers_test_adhan_btn")
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, null, tint = DeepIslamicGreen, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr(lang, "Test Adhan", "Jaribu Adhana", "تجربة الأذان"), color = DeepIslamicGreen)
                                }
                            }
                            if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                OutlinedButton(onClick = { ReminderScheduler.openExactAlarmSettings(context) }) {
                                    Text(tr(lang, "Exact Timing", "Saa Kamili", "توقيت دقيق"))
                                }
                            } else {
                                OutlinedButton(onClick = onOpenNotifications) {
                                    Text(tr(lang, "More Options", "Mipangilio Zaidi", "المزيد"))
                                }
                            }
                        }
                    }
                }
            }

            items(prayers, key = { it.id }) { p ->
                val enabled = notifyMap[p.id] == true
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (p.isNext) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (p.isNext) AntiqueGold else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.displayName(lang), style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${p.nameAr} • ${if (lang == AppLanguage.KISWAHILI) p.nameEn else p.nameSw}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = p.formattedTime(),
                            fontFamily = PlayfairFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = if (p.isNext) DeepIslamicGreen else MaterialTheme.colorScheme.primary
                        )
                        if (p.isNotificationPrayer) {
                            Spacer(Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (!enabled && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    onTogglePrayerNotify(p.id, !enabled)
                                },
                                modifier = Modifier.testTag("prayer_bell_${p.id}")
                            ) {
                                Icon(
                                    if (enabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                                    tr(lang, "Toggle Adhan alert", "Washa/Zima arifa ya Adhana", "تنبيه الأذان"),
                                    tint = if (enabled) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Live Online City Search (Tanzania & Worldwide)
            item {
                Text(
                    tr(lang, "Search Any Town or Ward (Live)", "Tafuta Mji au Wilaya Yoyote (Tanzania / Dunia)", "ابحث عن مدينة"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = cityQuery,
                    onValueChange = { cityQuery = it },
                    placeholder = { Text(tr(lang, "e.g., Kariakoo, Dodoma, Unguja...", "mf. Ilala, Kahama, Chake Chake...", "مثال: دار السلام")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (cityQuery.isNotBlank()) {
                                IconButton(onClick = { cityQuery = ""; onClearCitySearch() }) {
                                    Icon(Icons.Rounded.Close, "Futa")
                                }
                            }
                            IconButton(onClick = { onSearchCity(cityQuery) }) {
                                Icon(Icons.Rounded.LocationOn, "Tafuta", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (citySearchState.isSearching) {
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "Searching OpenStreetMap...", "Inatafuta mahali...", "جاري البحث..."), style = MaterialTheme.typography.labelSmall)
                    }
                }
                citySearchState.errorMessage?.let { msg ->
                    Spacer(Modifier.height(4.dp))
                    Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
                if (citySearchState.results.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        citySearchState.results.forEach { loc ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (onSelectLocationWithSource != null) {
                                            onSelectLocationWithSource(loc, "ONLINE_SEARCH", false)
                                        } else {
                                            onSelectLocation(loc)
                                        }
                                        cityQuery = ""
                                        onClearCitySearch()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.LocationOn, null, tint = DeepIslamicGreen, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Column {
                                        Text(loc.name, style = MaterialTheme.typography.titleSmall)
                                        Text("${loc.country} (${String.format("%.2f°, %.2f°", loc.latitude, loc.longitude)})", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    tr(lang, "Tanzania Regions & Global Cities", "Mikoa na Miji ya Tanzania", "المدن الرئيسية"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PRESET_LOCATIONS) { city ->
                        FilterChip(
                            selected = settings.location.id == city.id,
                            onClick = {
                                if (onSelectLocationWithSource != null) {
                                    onSelectLocationWithSource(city, "CITY_PRESET", false)
                                } else {
                                    onSelectLocation(city)
                                }
                            },
                            leadingIcon = { Icon(Icons.Rounded.LocationOn, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(city.name) }
                        )
                    }
                }
            }

            item {
                Text(tr(lang, "Calculation Method", "Mfumo wa Hesabu ya Swala", "طريقة الحساب"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PrayerMethod.entries) { method ->
                        FilterChip(
                            selected = settings.prayerMethod == method,
                            onClick = { onSelectMethod(method) },
                            label = { Text(method.label(lang)) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(tr(lang, "Asr Jurisprudence (Shafi'i Standard in TZ)", "Madhehebu ya Alasiri (Shafi'i ndiyo Kawaida TZ)", "مذهب العصر"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsrSchool.entries.forEach { school ->
                        FilterChip(
                            selected = settings.asrSchool == school,
                            onClick = { onSelectAsrSchool(school) },
                            label = { Text(school.label(lang)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QiblaCompassScreen(
    settings: UserSettings,
    onBack: () -> Unit,
    onSelectLocation: (PrayerLocation) -> Unit,
    onSelectLocationWithSource: ((PrayerLocation, String, Boolean) -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = settings.language
    val sensorMgr = remember { QiblaSensorManager(context) }
    val reading by sensorMgr.reading.collectAsStateWithLifecycle()
    var isRefreshingGps by remember { mutableStateOf(false) }

    LaunchedEffect(settings.location) {
        sensorMgr.updateLocation(settings.location.latitude, settings.location.longitude)
    }

    DisposableEffect(Unit) {
        sensorMgr.start()
        onDispose { sensorMgr.stop() }
    }

    @SuppressLint("MissingPermission")
    fun refreshGps() {
        isRefreshingGps = true
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cts = CancellationTokenSource()
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
            .addOnSuccessListener { loc ->
                if (loc != null) {
                    scope.launch {
                        val (city, country) = IslamicLiveServices.reverseGeocodeCity(context, loc.latitude, loc.longitude)
                        val tz = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 3_600_000.0
                        val gpsLoc = PrayerLocation("gps", city, country, loc.latitude, loc.longitude, tz)
                        if (onSelectLocationWithSource != null) onSelectLocationWithSource(gpsLoc, "GPS", true)
                        else onSelectLocation(gpsLoc)
                        isRefreshingGps = false
                    }
                } else {
                    isRefreshingGps = false
                }
            }
            .addOnFailureListener { isRefreshingGps = false }
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { res ->
        if (res[Manifest.permission.ACCESS_FINE_LOCATION] == true || res[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            refreshGps()
        }
    }

    val qiblaBearing = remember(settings.location) {
        IslamicCalculations.calculateQiblaBearing(settings.location.latitude, settings.location.longitude)
    }
    val distanceKm = remember(settings.location) {
        IslamicCalculations.calculateDistanceToKaabaKm(settings.location.latitude, settings.location.longitude)
    }
    val needleAngle = (qiblaBearing.toFloat() - reading.azimuthDegrees + 360f) % 360f
    val isAligned = needleAngle < 8f || needleAngle > 352f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("qibla_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(lang, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(tr(lang, "Qibla Compass", "Dira ya Qibla (Makkah)", "اتجاه القبلة"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text(
                        "${tr(lang, "True North sensors", "Sensa halisi za simu", "حساسات")} • ${settings.location.name}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
                IconButton(onClick = {
                    if (DeviceLocationHelper.hasLocationPermission(context)) refreshGps()
                    else permLauncher.launch(DeviceLocationHelper.LOCATION_PERMISSIONS)
                }) {
                    if (isRefreshingGps) {
                        CircularProgressIndicator(color = LuminousGold, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Icon(Icons.Rounded.MyLocation, tr(lang, "Update GPS", "Sasisha GPS", "تحديث الموقع"), tint = LuminousGold)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "اتِّجَاهُ القِبْلَة",
                    style = arabicTextStyle(fontSize = 26.sp, lineHeight = 36.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                IslamicPillBadge(
                    text = if (isAligned) tr(lang, "Aligned with Qibla", "Umeelekea Qibla Sawasawa!", "نحو القبلة") else reading.accuracyText(lang),
                    containerColor = if (isAligned) DeepIslamicGreen else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isAligned) LuminousGold else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            // Live Rotating Compass Dial
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = center
                    val r = size.minDimension / 2f - 10f

                    drawCircle(color = DeepIslamicGreen, radius = r)
                    drawCircle(
                        color = if (isAligned) LuminousGold else AntiqueGold.copy(alpha = 0.7f),
                        radius = r,
                        style = Stroke(width = if (isAligned) 8f else 4f)
                    )
                    drawCircle(
                        color = ChampagneGold.copy(alpha = 0.25f),
                        radius = r * 0.84f,
                        style = Stroke(width = 2f)
                    )

                    rotate(-reading.azimuthDegrees, pivot = c) {
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians(deg.toDouble())
                            val inner = if (deg % 90 == 0) r * 0.76f else r * 0.85f
                            val start = Offset(c.x + (sin(rad) * inner).toFloat(), c.y - (cos(rad) * inner).toFloat())
                            val end = Offset(c.x + (sin(rad) * r * 0.94f).toFloat(), c.y - (cos(rad) * r * 0.94f).toFloat())
                            drawLine(
                                color = if (deg == 0) Color(0xFFE57373) else ChampagneGold.copy(alpha = 0.55f),
                                start = start,
                                end = end,
                                strokeWidth = if (deg % 90 == 0) 4f else 2f
                            )
                        }
                    }

                    rotate(needleAngle, pivot = c) {
                        val arrow = Path().apply {
                            moveTo(c.x, c.y - r * 0.72f)
                            lineTo(c.x - 18f, c.y + 18f)
                            lineTo(c.x, c.y + 4f)
                            lineTo(c.x + 18f, c.y + 18f)
                            close()
                        }
                        drawPath(arrow, color = LuminousGold)
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(c.x - 11f, c.y - r * 0.83f),
                            size = androidx.compose.ui.geometry.Size(22f, 22f)
                        )
                        drawRect(
                            color = LuminousGold,
                            topLeft = Offset(c.x - 11f, c.y - r * 0.83f),
                            size = androidx.compose.ui.geometry.Size(22f, 22f),
                            style = Stroke(width = 2f)
                        )
                    }

                    drawCircle(color = LuminousGold, radius = 10f, center = c)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr(lang, "Qibla Bearing", "Mwelekeo Qibla", "الزاوية"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${qiblaBearing.roundToInt()}°", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr(lang, "Heading (True)", "Kuelekea (Kweli)", "الاتجاه"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${reading.azimuthDegrees.roundToInt()}°", style = MaterialTheme.typography.headlineMedium)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(tr(lang, "Distance", "Umbali Kaaba", "المسافة"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${distanceKm.roundToInt()} km", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }

            Text(
                text = if (!reading.sensorAvailable) {
                    tr(
                        lang,
                        "Device magnetometer unavailable. Use the Qibla bearing (${qiblaBearing.roundToInt()}° clockwise from True North).",
                        "Simu haina sensa ya sumaku. Tumia pembe ya Qibla (${qiblaBearing.roundToInt()}° kuanzia Kaskazini ya Kweli).",
                        "الحساس غير متوفر."
                    )
                } else {
                    tr(
                        lang,
                        "Hold your phone flat away from metal objects. Declination corrected (${String.format("%.1f", reading.declinationDeg)}°).",
                        "Shika simu sawasawa mbali na vyuma. Marekebisho ya sumaku (${String.format("%.1f", reading.declinationDeg)}°).",
                        "أمسك الهاتف بشكل أفقي."
                    )
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
