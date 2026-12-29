@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.cloud.onGoogleSignInClicked
import com.example.cloud.signOutFromCloud
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomReminderEntity
import com.example.data.local.NotificationLogEntity
import com.example.data.local.RamadanDayEntity
import com.example.data.local.UserSettings
import com.example.data.model.AnimationQuality
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerTimeEntry
import com.example.data.model.ThemeMode
import com.example.notifications.ReminderScheduler
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.arabicTextStyle
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RamadanCompanionScreen(
    language: AppLanguage,
    prayers: List<PrayerTimeEntry>,
    ramadanDays: List<RamadanDayEntity>,
    onBack: () -> Unit,
    onUpsertDay: (RamadanDayEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val dayMap = remember(ramadanDays) { ramadanDays.associateBy { it.dayNumber } }
    val fastedCount = ramadanDays.count { it.fasted }
    val taraweehCount = ramadanDays.count { it.taraweeh }
    val suhoor = prayers.firstOrNull { it.id == "fajr" }?.formattedTime() ?: "--:--"
    val iftar = prayers.firstOrNull { it.id == "maghrib" }?.formattedTime() ?: "--:--"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(language, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Text(tr(language, "Ramadan Companion", "Mwenzi wa Ramadhani", "رفيق رمضان"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "رَمَضَانُ كَرِيمٌ",
                            style = arabicTextStyle(fontSize = 26.sp, lineHeight = 36.sp),
                            color = LuminousGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(tr(language, "Suhoor Ends (Fajr)", "Mwisho wa Daku (Alfajiri)", "نهاية السحور"), style = MaterialTheme.typography.labelSmall, color = IvoryText.copy(alpha = 0.7f))
                                Text(suhoor, style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(tr(language, "Iftar (Maghrib)", "Futari (Magharibi)", "الإفطار"), style = MaterialTheme.typography.labelSmall, color = IvoryText.copy(alpha = 0.7f))
                                Text(iftar, style = MaterialTheme.typography.headlineMedium, color = ChampagneGold)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IslamicPillBadge(text = "${tr(language, "Fasted", "Saumu", "صيام")}: $fastedCount/30", containerColor = LuminousGold.copy(alpha = 0.2f), contentColor = ChampagneGold)
                            IslamicPillBadge(text = "Taraweeh: $taraweehCount/30", containerColor = LuminousGold.copy(alpha = 0.2f), contentColor = ChampagneGold)
                        }
                    }
                }
            }
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(tr(language, "Laylat al-Qadr Reminder", "Ukumbusho wa Laylat al-Qadr", "تذكير ليلة القدر"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr(
                                language,
                                "Seek the Night of Decree in the odd nights (21, 23, 25, 27, 29) of the last ten nights of Ramadan.",
                                "Itafute Laylat al-Qadr katika masiku ya witri (21, 23, 25, 27, 29) ndani ya kumi la mwisho la Ramadhani.",
                                "التمسوا ليلة القدر في العشر الأواخر."
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            items((1..30).toList(), key = { it }) { dayNum ->
                val state = dayMap[dayNum] ?: RamadanDayEntity(dayNum)
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${tr(language, "Day", "Siku", "يوم")} $dayNum", style = MaterialTheme.typography.titleSmall, modifier = Modifier.width(74.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = state.fasted,
                                onCheckedChange = { onUpsertDay(state.copy(fasted = it)) }
                            )
                            Text(tr(language, "Fast", "Nimefunga", "صيام"), style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Checkbox(
                                checked = state.taraweeh,
                                onCheckedChange = { onUpsertDay(state.copy(taraweeh = it)) }
                            )
                            Text("Taraweeh", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HajjUmrahScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var filter by remember { mutableStateOf("All") }
    val steps = remember(filter) {
        if (filter == "All") MessagesAndGuidesContent.hajjUmrahSteps
        else MessagesAndGuidesContent.hajjUmrahSteps.filter { it.type == "Both" || it.type == filter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(language, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Text(tr(language, "Hajj & Umrah Guide", "Mwongozo wa Hijja na Umrah", "دليل الحج والعمرة"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Umrah", "Hajj")) { f ->
                        val label = when {
                            language != AppLanguage.KISWAHILI -> f
                            f == "All" -> "Zote"
                            f == "Hajj" -> "Hijja"
                            else -> f
                        }
                        FilterChip(selected = filter == f, onClick = { filter = f }, label = { Text(label) })
                    }
                }
            }
            items(steps, key = { it.stepNumber }) { step ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            IslamicPillBadge(text = "${tr(language, "Step", "Hatua", "الخطوة")} ${step.stepNumber} • ${step.type}")
                            IslamicPillBadge(
                                text = if (language == AppLanguage.KISWAHILI) step.rulingBadgeSw else step.rulingBadge,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = DeepIslamicGreen
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        if (language == AppLanguage.KISWAHILI) {
                            Text(step.titleSw, style = MaterialTheme.typography.titleLarge)
                            Text(step.titleEn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(step.descriptionSw, style = MaterialTheme.typography.bodyMedium)
                        } else {
                            Text(step.titleEn, style = MaterialTheme.typography.titleLarge)
                            Text(step.titleSw, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(8.dp))
                            Text(step.descriptionEn, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = step.arabicSupplication,
                            style = arabicTextStyle(fontSize = 22.sp, lineHeight = 38.sp),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = step.transliteration,
                            style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(step.referenceNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    settings: UserSettings,
    customReminders: List<CustomReminderEntity>,
    logs: List<NotificationLogEntity>,
    onBack: () -> Unit,
    onTogglePrayer: (String, Boolean) -> Unit,
    onAddReminder: (String, String, Int, Int, String, String) -> Unit,
    onToggleReminder: (CustomReminderEntity, Boolean) -> Unit,
    onDeleteReminder: (CustomReminderEntity) -> Unit,
    onSendTest: () -> Boolean,
    onClearLogs: () -> Unit,
    onToggleAdhanSound: (Boolean) -> Unit = {},
    onSetAdhanOffset: (Int) -> Unit = {},
    onToggleAllAdhan: (Boolean) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = settings.language
    var hasPerm by remember { mutableStateOf(ReminderScheduler.hasNotificationPermission(context)) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPerm = granted
        if (granted) Toast.makeText(context, tr(lang, "Notifications enabled!", "Arifa zimewashwa!", "تم التفعيل"), Toast.LENGTH_SHORT).show()
    }

    var newTitle by remember { mutableStateOf("") }
    var newHour by remember { mutableIntStateOf(20) }
    var newMin by remember { mutableIntStateOf(0) }
    var showTimePicker by remember { mutableStateOf(false) }

    if (showTimePicker) {
        val pickerState = rememberTimePickerState(initialHour = newHour, initialMinute = newMin, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(tr(lang, "Pick Reminder Time", "Chagua Muda wa Kikumbusho", "اختر الوقت")) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(onClick = {
                    newHour = pickerState.hour
                    newMin = pickerState.minute
                    showTimePicker = false
                }) { Text(tr(lang, "Set Time", "Weka Muda", "تأكيد")) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text(tr(lang, "Cancel", "Ghairi", "إلغاء")) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("notifications_screen")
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
                Text(tr(lang, "Notifications & Reminders", "Arifa na Vikumbusho", "التنبيهات والتذكير"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (hasPerm) tr(lang, "Device Notifications Active", "Arifa za Simu Zinafanya Kazi", "التنبيهات مفعلة")
                            else tr(lang, "Notification Permission Needed", "Ruhusa ya Arifa Inahitajika", "مطلوب إذن التنبيهات"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        val exactAllowed = ReminderScheduler.canScheduleExactAlarms(context)
                        Text(
                            text = "${tr(lang, "Exact alarms", "Kengele halisi za saa", "منبه دقيق")}: ${
                                if (exactAllowed) tr(lang, "Allowed", "Zimeruhusiwa", "مسموح")
                                else tr(lang, "Grant for exact timing", "Ruhusu kwa muda kamili", "غير مسموح")
                            } • Android AlarmManager.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!hasPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Button(
                                    onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen)
                                ) {
                                    Text(tr(lang, "Allow", "Ruhusu", "سماح"))
                                }
                            }
                            if (!exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                OutlinedButton(onClick = { ReminderScheduler.openExactAlarmSettings(context) }) {
                                    Text(tr(lang, "Exact Alarms", "Ruhusu Saa Kamili", "منبه دقيق"))
                                }
                            }
                            Button(
                                onClick = {
                                    val sent = onSendTest()
                                    if (sent) {
                                        Toast.makeText(context, tr(lang, "Real test notification sent!", "Arifa ya majaribio imetumwa!", "تم الإرسال"), Toast.LENGTH_SHORT).show()
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier.testTag("send_test_notification_button")
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, null, tint = LuminousGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(lang, "Test Alert", "Jaribu Arifa", "إشعار تجريبي"), color = ChampagneGold)
                            }
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr(lang, "Adhan & Daily Spiritual Alarms", "Arifa za Adhana na Ibada za Kila Siku", "تنبيهات الأذان والذكر"), style = MaterialTheme.typography.titleMedium)
                        val allAdhanEnabled = settings.notifyFajr && settings.notifyDhuhr && settings.notifyAsr && settings.notifyMaghrib && settings.notifyIsha
                        ReminderToggleRow(
                            tr(lang, "All 5 Daily Adhan Alerts", "Adhana Zote 5 za Swala", "تفعيل أذان الصلوات الخمس"),
                            allAdhanEnabled,
                            onToggleAllAdhan
                        )
                        ReminderToggleRow(
                            tr(lang, "Play Adhan Chime Sound", "Piga Sauti ya Adhana", "تشغيل صوت الأذان"),
                            settings.adhanSoundEnabled,
                            onToggleAdhanSound
                        )
                        Text(
                            tr(lang, "Notify Before Adhan", "Kumbusha Kabla ya Adhana", "التنبيه قبل الأذان"),
                            style = MaterialTheme.typography.labelLarge
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val offsets = listOf(0, 5, 10, 15)
                            items(offsets) { mins ->
                                val label = if (mins == 0) {
                                    tr(lang, "At Adhan time", "Wakati wa Adhana", "عند الأذان")
                                } else {
                                    tr(lang, "$mins min early", "Dakika $mins kabla", "قبل $mins د")
                                }
                                FilterChip(
                                    selected = settings.adhanReminderMinutesBefore == mins,
                                    onClick = { onSetAdhanOffset(mins) },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("adhan_offset_chip_$mins")
                                )
                            }
                        }
                        ReminderToggleRow(tr(lang, "Fajr Adhan Alert", "Adhana ya Alfajiri", "أذان الفجر"), settings.notifyFajr) { onTogglePrayer("fajr", it) }
                        ReminderToggleRow(tr(lang, "Dhuhr Adhan Alert", "Adhana ya Adhuhuri", "أذان الظهر"), settings.notifyDhuhr) { onTogglePrayer("dhuhr", it) }
                        ReminderToggleRow(tr(lang, "Asr Adhan Alert", "Adhana ya Alasiri", "أذان العصر"), settings.notifyAsr) { onTogglePrayer("asr", it) }
                        ReminderToggleRow(tr(lang, "Maghrib Adhan Alert", "Adhana ya Magharibi", "أذان المغرب"), settings.notifyMaghrib) { onTogglePrayer("maghrib", it) }
                        ReminderToggleRow(tr(lang, "Isha Adhan Alert", "Adhana ya Ishaa", "أذان العشاء"), settings.notifyIsha) { onTogglePrayer("isha", it) }
                        ReminderToggleRow(tr(lang, "Morning Adhkar (06:30)", "Adhkar za Asubuhi (06:30)", "أذكار الصباح"), settings.notifyMorningAdhkar) { onTogglePrayer("morning", it) }
                        ReminderToggleRow(tr(lang, "Evening Adhkar (17:45)", "Adhkar za Jioni (17:45)", "أذكار المساء"), settings.notifyEveningAdhkar) { onTogglePrayer("evening", it) }
                        ReminderToggleRow(tr(lang, "Friday Surah Al-Kahf (09:00)", "Ijumaa: Sura Al-Kahf (09:00)", "سورة الكهف"), settings.notifyFridayKahf) { onTogglePrayer("friday", it) }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(lang, "Add Custom Reminder", "Ongeza Kikumbusho Binafsi", "إضافة تذكير"), style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text(tr(lang, "Reminder title (e.g., Tahajjud / Mulk)", "Jina la kikumbusho (mf. Kusoma Sura Al-Mulk)", "عنوان التذكير")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { showTimePicker = true }) {
                                Icon(Icons.Rounded.AccessTime, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${tr(lang, "Time", "Saa", "الوقت")}: ${String.format("%02d:%02d", newHour, newMin)}")
                            }
                            Button(
                                onClick = {
                                    if (newTitle.isNotBlank()) {
                                        onAddReminder(
                                            newTitle,
                                            tr(lang, "Scheduled Muumini reminder", "Kikumbusho cha kila siku kutoka Muumini", "تذكير يومي"),
                                            newHour,
                                            newMin,
                                            "CUSTOM",
                                            "home"
                                        )
                                        newTitle = ""
                                        Toast.makeText(context, tr(lang, "Reminder scheduled", "Kikumbusho kimepangwa", "تمت الجدولة"), Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen)
                            ) {
                                Icon(Icons.Rounded.Add, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr(lang, "Schedule", "Panga Saa", "جدولة"))
                            }
                        }
                    }
                }
            }

            items(customReminders, key = { it.id }) { rem ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rem.title, style = MaterialTheme.typography.titleSmall)
                            Text(
                                String.format("%02d:%02d • %s", rem.hour, rem.minute, tr(lang, "Daily", "Kila Siku", "يومياً")),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Switch(checked = rem.enabled, onCheckedChange = { onToggleReminder(rem, it) })
                        IconButton(onClick = { onDeleteReminder(rem) }) {
                            Icon(Icons.Outlined.DeleteOutline, tr(lang, "Delete reminder", "Futa kikumbusho", "حذف"))
                        }
                    }
                }
            }

            if (logs.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr(lang, "Delivery History", "Historia ya Arifa Zilizotumwa", "سجل التنبيهات"), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onClearLogs) { Text(tr(lang, "Clear", "Futa Zote", "مسح")) }
                    }
                }
                items(logs.take(15), key = { it.id }) { log ->
                    val ts = remember(log.sentAt) { SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(log.sentAt)) }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${log.title} • $ts", style = MaterialTheme.typography.labelLarge)
                            Text(log.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
fun SettingsAndBookmarksScreen(
    settings: UserSettings,
    bookmarks: List<BookmarkEntity>,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onAnimQualityChange: (AnimationQuality) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onOpenAbout: () -> Unit = {},
    currentUser: FirebaseUser? = null,
    isAdmin: Boolean = false,
    isPlusUser: Boolean = false,
    onAuthChanged: () -> Unit = {},
    onOpenAdminPanel: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
    hasLocationPermission: Boolean = true,
    isFetchingLocation: Boolean = false,
    onRequestOrRefreshLocation: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val lang = settings.language
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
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
                Text(tr(lang, "Settings & Bookmarks", "Mipangilio na Kumbukumbu", "الإعدادات والمحفوظات"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.VerifiedUser, null, tint = DeepIslamicGreen, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    tr(
                                        lang,
                                        "Account, Sync & Admin (Optional)",
                                        "Akaunti, Usawazishaji & Admin (Hiari)",
                                        "الحساب والإدارة (اختياري)"
                                    ),
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            IslamicPillBadge(
                                text = if (currentUser == null) {
                                    tr(lang, "Guest Mode", "Mgeni • Bila Kuingia", "ضيف")
                                } else {
                                    tr(lang, "Signed In", "Imeunganishwa", "متصل")
                                }
                            )
                        }

                        if (currentUser == null) {
                            Text(
                                tr(
                                    lang,
                                    "You can use all Prayer, Adhan, Quran and Offline Teacher features without signing in. Sign in with Google only if you want cloud sync, Muumini Plus verification, or Admin Panel access.",
                                    "Unaweza kutumia Swala, Adhana, Qur'ani na Mwalimu wa Qur'ani bila kuingia. Ingia kwa Google kwa hiari tu ili kusawazisha eneo lako halisi, kuthibitisha Muumini Plus, au kufungua Admin Panel.",
                                    "يمكنك استخدام التطبيق بالكامل بدون تسجيل دخول."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = {
                                    isSigningIn = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            onAuthChanged()
                                            Toast.makeText(
                                                context,
                                                tr(lang, "Signed in with Google", "Umeingia kwa Google", "تم تسجيل الدخول"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                        },
                                        onAuthCancelled = {
                                            isSigningIn = false
                                        }
                                    )
                                },
                                enabled = !isSigningIn,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_optional_google_signin_btn")
                            ) {
                                Text(
                                    if (isSigningIn) tr(lang, "Signing in...", "Inaingia...", "جاري الدخول...")
                                    else tr(lang, "Optional Google Sign-In", "Ingia kwa Google (Hiari)", "تسجيل الدخول اختيارياً"),
                                    color = ChampagneGold
                                )
                            }
                        } else {
                            Text(
                                text = "${currentUser.displayName ?: "Muumini"} • ${currentUser.email ?: ""}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isPlusUser) IslamicPillBadge(text = "Muumini Plus")
                                if (isAdmin) IslamicPillBadge(text = "Admin")
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutFromCloud(credentialManager, scope) {
                                        onAuthChanged()
                                        Toast.makeText(
                                            context,
                                            tr(lang, "Signed out — Guest mode active", "Umetoka — Hali ya Mgeni inaendelea", "تم الخروج"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(tr(lang, "Sign Out (Continue as Guest)", "Toka (Endelea Bila Kuingia)", "تسجيل الخروج"))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onOpenSupport,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_open_support_btn")
                            ) {
                                Icon(Icons.Rounded.Star, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr(lang, "Plus & Support", "Plus & Sapoti", "الدعم"))
                            }
                            OutlinedButton(
                                onClick = onOpenAdminPanel,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_open_admin_btn")
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr(lang, "Admin Panel", "Admin Panel", "الإدارة"))
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.MyLocation, null, tint = DeepIslamicGreen, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${settings.location.name} • ${if (settings.gpsVerified) tr(lang, "Real GPS", "GPS Halisi", "GPS") else tr(lang, "City Preset", "Mji Uliopo", "مدينة")}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Text(
                                        "Lat ${String.format(Locale.US, "%.4f", settings.location.latitude)}, Lon ${String.format(Locale.US, "%.4f", settings.location.longitude)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = onRequestOrRefreshLocation,
                                    enabled = !isFetchingLocation,
                                    modifier = Modifier.testTag("settings_sync_gps_btn")
                                ) {
                                    Text(
                                        when {
                                            isFetchingLocation -> "..."
                                            !hasLocationPermission -> tr(lang, "Allow GPS", "Ruhusu GPS", "سماح")
                                            else -> tr(lang, "Sync GPS", "Sasisha", "تحديث")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(lang, "App Language (Preserves Saved Data)", "Lugha ya Programu", "لغة التطبيق"), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { l ->
                                FilterChip(
                                    selected = settings.language == l,
                                    onClick = { onLanguageChange(l) },
                                    label = { Text(l.nativeLabel) }
                                )
                            }
                        }
                        Text(tr(lang, "Theme Mode", "Mandhari ya Mwonekano", "المظهر"), style = MaterialTheme.typography.titleSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ThemeMode.entries.forEach { m ->
                                FilterChip(
                                    selected = settings.themeMode == m,
                                    onClick = { onThemeChange(m) },
                                    label = { Text(m.label(lang)) }
                                )
                            }
                        }
                        Text(tr(lang, "Animation Quality (Battery Control)", "Ubora wa Mwendo (Matumizi ya Betri)", "جودة التحريك"), style = MaterialTheme.typography.titleSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(AnimationQuality.entries) { q ->
                                FilterChip(
                                    selected = settings.animationQuality == q,
                                    onClick = { onAnimQualityChange(q) },
                                    label = { Text(q.label(lang)) }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("${tr(lang, "Saved Bookmarks", "Vilivyohifadhiwa (Bookmarks)", "المحفوظات")} (${bookmarks.size})", style = MaterialTheme.typography.titleMedium)
            }
            if (bookmarks.isEmpty()) {
                item {
                    Text(
                        tr(
                            lang,
                            "Bookmark any Ayah, Dua, Hadith, or Message to keep it ready offline here.",
                            "Bonyeza alama ya alamisho kwenye Aya, Dua, Hadithi au Ujumbe wowote ili uhifadhiwe hapa.",
                            "احفظ أي آية أو دعاء للوصول السريع."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(bookmarks, key = { it.key }) { b ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicPillBadge(text = b.itemType)
                                IconButton(onClick = { onRemoveBookmark(b.key) }) {
                                    Icon(Icons.Outlined.DeleteOutline, tr(lang, "Remove bookmark", "Ondoa", "حذف"))
                                }
                            }
                            Text(
                                b.arabicText,
                                style = arabicTextStyle(fontSize = 20.sp, lineHeight = 32.sp),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(b.bodyText, style = MaterialTheme.typography.bodySmall)
                            Text(b.reference, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Muumini", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                        Text(
                            tr(
                                lang,
                                "Ahlus Sunnah wal Jama'ah (Sunni) • Tanzania",
                                "Ahlus Sunnah wal Jama'ah (Sunni) • Tanzania",
                                "أهل السنة والجماعة • تنزانيا"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.9f)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "aljumahtz • Kahama, Shinyanga, Tanzania",
                            style = MaterialTheme.typography.labelLarge,
                            color = LuminousGold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "+255615194859 • aljumahtz@gmail.com",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = onOpenAbout,
                            colors = ButtonDefaults.buttonColors(containerColor = LuminousGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("settings_open_about_btn")
                        ) {
                            Text(
                                tr(lang, "About Us & Contact", "Kuhusu Sisi & Mawasiliano", "عن التطبيق"),
                                color = DeepIslamicGreen
                            )
                        }
                    }
                }
            }
        }
    }
}
