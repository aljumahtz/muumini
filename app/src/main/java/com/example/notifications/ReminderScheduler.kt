package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.calc.IslamicCalculations
import com.example.data.local.AppDatabase
import com.example.data.local.CustomReminderEntity
import com.example.data.local.NotificationLogEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerTimeEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object ReminderChannels {
    const val PRAYER = "channel_prayer_adhan_v2"
    const val PRAYER_QUIET = "channel_prayer_adhan_quiet_v2"
    const val REMINDERS = "channel_islamic_reminders"
    const val OCCASIONS = "channel_islamic_occasions"

    const val EXTRA_TITLE = "extra_notif_title"
    const val EXTRA_BODY = "extra_notif_body"
    const val EXTRA_CHANNEL = "extra_notif_channel"
    const val EXTRA_CATEGORY = "extra_notif_category"
    const val EXTRA_ROUTE = "extra_notif_route"
    const val EXTRA_ID = "extra_notif_id"
    const val EXTRA_HOUR = "extra_notif_hour"
    const val EXTRA_MINUTE = "extra_notif_minute"
    const val EXTRA_DAY_OF_WEEK = "extra_notif_dow"
    const val EXTRA_REPEAT_DAILY = "extra_notif_repeat"

    fun adhanSoundUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.adhan_alert}")

    fun ensureCreated(context: Context, language: AppLanguage = AppLanguage.KISWAHILI) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val isSw = language == AppLanguage.KISWAHILI
            val adhanAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            nm.createNotificationChannels(
                listOf(
                    NotificationChannel(
                        PRAYER,
                        if (isSw) "Adhana na Nyakati za Swala" else "Adhan & Prayer Reminders",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = if (isSw) {
                            "Arifa na sauti ya Adhana kwa Alfajiri, Adhuhuri, Alasiri, Magharibi na Isha."
                        } else {
                            "Daily Adhan alerts with sound for Fajr, Dhuhr, Asr, Maghrib, and Isha."
                        }
                        enableVibration(true)
                        vibrationPattern = longArrayOf(0L, 350L, 180L, 420L)
                        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                        setSound(adhanSoundUri(context), adhanAttrs)
                    },
                    NotificationChannel(
                        PRAYER_QUIET,
                        if (isSw) "Vikumbusho vya Swala (Kimya)" else "Prayer Reminders (Silent)",
                        NotificationManager.IMPORTANCE_HIGH
                    ).apply {
                        description = if (isSw) {
                            "Arifa za nyakati za Swala bila sauti ya Adhana."
                        } else {
                            "Silent visual prayer time reminders without Adhan chime."
                        }
                        setSound(null, null)
                        enableVibration(true)
                        lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                    },
                    NotificationChannel(
                        REMINDERS,
                        if (isSw) "Dua, Qur'ani na Vikumbusho" else "Duas, Quran & Custom Reminders",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = if (isSw) {
                            "Adhkar za asubuhi na jioni, Sura Al-Kahf ya Ijumaa, na vikumbusho binafsi."
                        } else {
                            "Morning/Evening Adhkar, Friday Surah Al-Kahf, and personal reminders."
                        }
                    },
                    NotificationChannel(
                        OCCASIONS,
                        if (isSw) "Sikukuu na Matukio ya Kiislamu" else "Islamic Occasions & Greetings",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = if (isSw) {
                            "Ramadhani, Idi el Fitr, Idi el Adhha, Siku ya Arafah na Ijumaa."
                        } else {
                            "Ramadan, Eid, Day of Arafah, and blessing reminders."
                        }
                    }
                )
            )
        }
    }
}

object ReminderScheduler {
    private const val TAG = "ReminderScheduler"

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(AlarmManager::class.java)?.canScheduleExactAlarms() == true
        } else {
            true
        }
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun scheduleAlarm(
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int,
        title: String,
        body: String,
        channel: String,
        category: String,
        targetRoute: String,
        dayOfWeek: Int? = null,
        repeatDaily: Boolean = true,
        forceFutureRollOver: Boolean = false
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (dayOfWeek != null) {
                set(Calendar.DAY_OF_WEEK, dayOfWeek)
                if (forceFutureRollOver || timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.WEEK_OF_YEAR, 1)
                }
            } else if (forceFutureRollOver || timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(ReminderChannels.EXTRA_ID, requestCode)
            putExtra(ReminderChannels.EXTRA_TITLE, title)
            putExtra(ReminderChannels.EXTRA_BODY, body)
            putExtra(ReminderChannels.EXTRA_CHANNEL, channel)
            putExtra(ReminderChannels.EXTRA_CATEGORY, category)
            putExtra(ReminderChannels.EXTRA_ROUTE, targetRoute)
            putExtra(ReminderChannels.EXTRA_HOUR, hour)
            putExtra(ReminderChannels.EXTRA_MINUTE, minute)
            putExtra(ReminderChannels.EXTRA_DAY_OF_WEEK, dayOfWeek ?: -1)
            putExtra(ReminderChannels.EXTRA_REPEAT_DAILY, repeatDaily)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
            }
        } catch (se: SecurityException) {
            Log.w(TAG, "Exact alarm denied; falling back to inexact alarm", se)
            alarmManager.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
        }
    }

    fun cancelAlarm(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    fun schedulePrayerAlerts(
        context: Context,
        prayers: List<PrayerTimeEntry>,
        enabledMap: Map<String, Boolean>,
        cityName: String,
        language: AppLanguage = AppLanguage.KISWAHILI,
        adhanSoundEnabled: Boolean = true,
        minutesBefore: Int = 0
    ) {
        val codeMap = mapOf("fajr" to 101, "dhuhr" to 102, "asr" to 103, "maghrib" to 104, "isha" to 105)
        val isSw = language == AppLanguage.KISWAHILI
        val safeOffset = minutesBefore.coerceIn(0, 30)
        val channelId = if (adhanSoundEnabled) ReminderChannels.PRAYER else ReminderChannels.PRAYER_QUIET
        prayers.filter { it.isNotificationPrayer }.forEach { prayer ->
            val code = codeMap[prayer.id] ?: return@forEach
            if (enabledMap[prayer.id] == true) {
                val adjCal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, prayer.hour)
                    set(Calendar.MINUTE, prayer.minute)
                    add(Calendar.MINUTE, -safeOffset)
                }
                val alarmHour = adjCal.get(Calendar.HOUR_OF_DAY)
                val alarmMinute = adjCal.get(Calendar.MINUTE)
                val title = when {
                    safeOffset > 0 && isSw -> "Maandalizi ya Adhana ya ${prayer.nameSw} • Dakika $safeOffset kabla"
                    safeOffset > 0 -> "${prayer.nameEn} Adhan in $safeOffset min • ${prayer.formattedTime()}"
                    isSw -> "Adhana ya ${prayer.nameSw} • ${prayer.formattedTime()}"
                    else -> "${prayer.nameEn} Adhan • ${prayer.formattedTime()}"
                }
                val body = when {
                    safeOffset > 0 && isSw -> "Swala ya ${prayer.nameSw} ni saa ${prayer.formattedTime()} mjini $cityName. Tia udhu ujiandae."
                    safeOffset > 0 -> "${prayer.nameEn} prayer is at ${prayer.formattedTime()} in $cityName. Prepare Wudhu."
                    isSw -> "Hayya 'alas-Salah! Muda wa Swala ya ${prayer.nameSw} (${prayer.nameEn}) umeingia mjini $cityName."
                    else -> "Hayya 'alas-Salah! It is time for ${prayer.nameEn} (${prayer.nameSw}) in $cityName."
                }
                scheduleAlarm(
                    context = context,
                    requestCode = code,
                    hour = alarmHour,
                    minute = alarmMinute,
                    title = title,
                    body = body,
                    channel = channelId,
                    category = "PRAYER",
                    targetRoute = "prayers",
                    repeatDaily = true
                )
            } else {
                cancelAlarm(context, code)
            }
        }
    }

    fun scheduleBuiltInSpiritualReminders(
        context: Context,
        morning: Boolean,
        evening: Boolean,
        fridayKahf: Boolean,
        language: AppLanguage = AppLanguage.KISWAHILI
    ) {
        val isSw = language == AppLanguage.KISWAHILI
        if (morning) {
            scheduleAlarm(
                context, 201, 6, 30,
                if (isSw) "Adhkar za Asubuhi" else "Morning Adhkar",
                if (isSw) "Anza siku yako kwa kumkumbuka Allah na kumshukuru." else "Begin your day with remembrance of Allah and gratitude.",
                ReminderChannels.REMINDERS, "ADHKAR", "duas", repeatDaily = true
            )
        } else cancelAlarm(context, 201)

        if (evening) {
            scheduleAlarm(
                context, 202, 17, 45,
                if (isSw) "Adhkar za Jioni" else "Evening Adhkar",
                if (isSw) "Tulia kwa nyiradi za jioni na amani ya moyo." else "Pause for evening supplications and peace of heart.",
                ReminderChannels.REMINDERS, "ADHKAR", "duas", repeatDaily = true
            )
        } else cancelAlarm(context, 202)

        if (fridayKahf) {
            scheduleAlarm(
                context, 203, 9, 0,
                if (isSw) "Ijumaa Kareem • Sura Al-Kahf" else "Jumu'ah Mubarak • Surah Al-Kahf",
                if (isSw) "Mswalie Mtume ﷺ na usome Sura Al-Kahf leo." else "Send blessings upon the Prophet ﷺ and recite Surah Al-Kahf today.",
                ReminderChannels.OCCASIONS, "FRIDAY", "quran",
                dayOfWeek = Calendar.FRIDAY,
                repeatDaily = true
            )
        } else cancelAlarm(context, 203)
    }

    fun scheduleCustomReminder(context: Context, entity: CustomReminderEntity) {
        val code = (1000 + entity.id).toInt()
        if (entity.enabled) {
            scheduleAlarm(
                context, code, entity.hour, entity.minute,
                entity.title, entity.body,
                ReminderChannels.REMINDERS, entity.category, entity.targetRoute,
                repeatDaily = entity.repeatDaily
            )
        } else {
            cancelAlarm(context, code)
        }
    }

    /** Immediately posts a real Android system notification so the user can verify delivery. */
    fun postNow(
        context: Context,
        id: Int,
        title: String,
        body: String,
        channel: String,
        category: String,
        targetRoute: String,
        language: AppLanguage = AppLanguage.KISWAHILI
    ): Boolean {
        ReminderChannels.ensureCreated(context, language)
        if (!hasNotificationPermission(context)) return false

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(ReminderChannels.EXTRA_ROUTE, targetRoute)
        }
        val contentPi = PendingIntent.getActivity(
            context,
            id,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isPrayer = channel == ReminderChannels.PRAYER || channel == ReminderChannels.PRAYER_QUIET
        val builder = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(
                if (isPrayer) NotificationCompat.PRIORITY_HIGH
                else NotificationCompat.PRIORITY_DEFAULT
            )
            .setCategory(
                if (isPrayer) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_REMINDER
            )
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(contentPi)

        if (channel == ReminderChannels.PRAYER) {
            builder.setSound(ReminderChannels.adhanSoundUri(context))
        } else if (channel == ReminderChannels.PRAYER_QUIET) {
            builder.setSilent(true)
        }

        val notification = builder.build()

        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        nm.notify(id, notification)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                AppDatabase.getInstance(context).appDao().insertNotificationLog(
                    NotificationLogEntity(
                        title = title,
                        body = body,
                        category = category,
                        actionRoute = targetRoute
                    )
                )
            } catch (e: Exception) {
                Log.w(TAG, "Could not log notification", e)
            }
        }
        return true
    }

    /** Plays the bundled Adhan chime sound immediately for user confirmation/testing. */
    fun playAdhanChimePreview(context: Context) {
        runCatching {
            val mp = MediaPlayer.create(context.applicationContext, R.raw.adhan_alert) ?: return
            mp.setOnCompletionListener { player ->
                runCatching { player.release() }
            }
            mp.setOnErrorListener { player, _, _ ->
                runCatching { player.release() }
                true
            }
            mp.start()
        }.onFailure { e ->
            Log.w(TAG, "Adhan chime preview failed", e)
        }
    }
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(ReminderChannels.EXTRA_ID, (System.currentTimeMillis() % 10000).toInt())
        val title = intent.getStringExtra(ReminderChannels.EXTRA_TITLE) ?: "Muumini"
        val body = intent.getStringExtra(ReminderChannels.EXTRA_BODY) ?: "Wakati wa kumkumbuka Allah."
        val channel = intent.getStringExtra(ReminderChannels.EXTRA_CHANNEL) ?: ReminderChannels.REMINDERS
        val category = intent.getStringExtra(ReminderChannels.EXTRA_CATEGORY) ?: "REMINDER"
        val route = intent.getStringExtra(ReminderChannels.EXTRA_ROUTE) ?: "home"
        ReminderScheduler.postNow(context, id, title, body, channel, category, route)

        // Automatically schedule next occurrence for recurring daily or weekly alarms
        val repeatDaily = intent.getBooleanExtra(ReminderChannels.EXTRA_REPEAT_DAILY, false)
        val hour = intent.getIntExtra(ReminderChannels.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(ReminderChannels.EXTRA_MINUTE, -1)
        val dow = intent.getIntExtra(ReminderChannels.EXTRA_DAY_OF_WEEK, -1).takeIf { it > 0 }
        if (repeatDaily && hour in 0..23 && minute in 0..59) {
            ReminderScheduler.scheduleAlarm(
                context = context,
                requestCode = id,
                hour = hour,
                minute = minute,
                title = title,
                body = body,
                channel = channel,
                category = category,
                targetRoute = route,
                dayOfWeek = dow,
                repeatDaily = true,
                forceFutureRollOver = true
            )
        }
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesRepository(context).settingsFlow.first()
                val prayers = IslamicCalculations.calculatePrayerTimes(
                    prefs.location,
                    prefs.prayerMethod,
                    prefs.asrSchool
                )
                ReminderScheduler.schedulePrayerAlerts(
                    context,
                    prayers,
                    mapOf(
                        "fajr" to prefs.notifyFajr,
                        "dhuhr" to prefs.notifyDhuhr,
                        "asr" to prefs.notifyAsr,
                        "maghrib" to prefs.notifyMaghrib,
                        "isha" to prefs.notifyIsha
                    ),
                    prefs.location.name,
                    prefs.language,
                    prefs.adhanSoundEnabled,
                    prefs.adhanReminderMinutesBefore
                )
                ReminderScheduler.scheduleBuiltInSpiritualReminders(
                    context,
                    prefs.notifyMorningAdhkar,
                    prefs.notifyEveningAdhkar,
                    prefs.notifyFridayKahf,
                    prefs.language
                )
                val customList = AppDatabase.getInstance(context).appDao().observeReminders().first()
                customList.forEach { ReminderScheduler.scheduleCustomReminder(context, it) }
            } catch (e: Exception) {
                Log.w("BootReschedule", "Failed rescheduling alarms on boot", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
