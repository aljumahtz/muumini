package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.cloud.AppMonetizationConfig
import com.example.data.content.DuasContent
import com.example.data.content.HadithAndNamesContent
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.content.QuranContent
import com.example.data.local.BookmarkEntity
import com.example.data.local.UserSettings
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.GreetingTemplate
import com.example.data.model.HijriDate
import com.example.data.model.IslamicEventItem
import com.example.data.model.PrayerTimeEntry
import com.example.ui.LiveDataStatus
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.arabicTextStyle
import com.example.utils.CardExporterAndShare
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    settings: UserSettings,
    hijriToday: HijriDate,
    prayers: List<PrayerTimeEntry>,
    nextPrayerCountdown: String,
    upcomingEvents: List<IslamicEventItem>,
    bookmarks: List<BookmarkEntity>,
    liveStatus: LiveDataStatus,
    onNavigate: (String) -> Unit,
    onOpenTemplateInStudio: (GreetingTemplate) -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    appConfig: AppMonetizationConfig? = null,
    isPlusUser: Boolean = false,
    onSponsorClick: () -> Unit = {},
    hasLocationPermission: Boolean = true,
    isFetchingLocation: Boolean = false,
    onRequestOrRefreshLocation: () -> Unit = {}
) {
    val context = LocalContext.current
    val lang = settings.language
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val gregorianLabel = remember(lang) {
        val loc = if (lang == AppLanguage.KISWAHILI) Locale("sw", "TZ") else Locale.getDefault()
        SimpleDateFormat("EEEE, d MMMM yyyy", loc).format(Date())
    }
    val nextPrayer = prayers.firstOrNull { it.isNext }
    val nextEvent = upcomingEvents.firstOrNull()

    val (dailySurah, dailyAyah) = QuranContent.dailyAyahPool[dayOfYear % QuranContent.dailyAyahPool.size]
    val dailyDua = DuasContent.allDuas[dayOfYear % DuasContent.allDuas.size]
    val dailyHadith = HadithAndNamesContent.allHadiths[dayOfYear % HadithAndNamesContent.allHadiths.size]
    val dailyMessage = MessagesAndGuidesContent.specialMessages[dayOfYear % MessagesAndGuidesContent.specialMessages.size]

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Luxury Full-Bleed Architectural Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(246.dp)
            ) {
                DrawableAsyncImage(
                    resId = R.drawable.img_hero_mosque_night_1798196902061,
                    contentDescription = "Msikiti chini ya mwezi mwandamo",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xE804251A), Color(0xAA042B1F), Color(0x33042B1F))
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xCC04251A))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Muumini",
                                style = MaterialTheme.typography.labelLarge,
                                color = LuminousGold
                            )
                            Text(
                                text = tr(lang, "By aljumahtz • Tanzania", "Na aljumahtz • Tanzania", "تطوير aljumahtz"),
                                style = MaterialTheme.typography.labelSmall,
                                color = IvoryText.copy(alpha = 0.72f)
                            )
                        }
                        Row {
                            IconButton(
                                onClick = { onNavigate("notifications") },
                                modifier = Modifier.testTag("home_notifications_button")
                            ) {
                                Icon(
                                    Icons.Rounded.NotificationsActive,
                                    contentDescription = tr(lang, "Notifications", "Arifa", "الإشعارات"),
                                    tint = ChampagneGold
                                )
                            }
                            IconButton(
                                onClick = { onNavigate("settings") },
                                modifier = Modifier.testTag("home_settings_button")
                            ) {
                                Icon(
                                    Icons.Rounded.Settings,
                                    contentDescription = tr(lang, "Settings", "Mipangilio", "الإعدادات"),
                                    tint = ChampagneGold
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "السَّلَامُ عَلَيْكُمْ",
                            style = arabicTextStyle(fontSize = 26.sp, lineHeight = 36.sp),
                            color = LuminousGold
                        )
                        Text(
                            text = tr(
                                lang,
                                "Assalamu Alaikum",
                                "Assalamu Alaikum",
                                "أهلاً بكم في أمنيات إسلامية"
                            ),
                            fontFamily = PlayfairFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = IvoryText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${hijriToday.format(lang)} • $gregorianLabel",
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.88f)
                        )
                        Spacer(Modifier.height(8.dp))
                        val sourceLabel = when {
                            liveStatus.isSyncingPrayerApi -> tr(lang, "Syncing live timetable...", "Inasawazisha ratiba mubashara...", "جاري التحديث...")
                            liveStatus.isLivePrayerApi -> tr(lang, "AlAdhan Live • BAKWATA", "AlAdhan Mubashara • Tanzania", "توقيت مباشر")
                            else -> tr(lang, "Astronomical Offline", "Hesabu ya Kifalaki", "حساب فلكي")
                        }
                        IslamicPillBadge(
                            text = "${settings.location.name}${if (settings.gpsVerified) " • GPS" else ""} • $sourceLabel",
                            containerColor = Color.Black.copy(alpha = 0.38f),
                            contentColor = ChampagneGold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onRequestOrRefreshLocation() }
                                .testTag("home_location_badge")
                        )
                    }
                }
            }
        }

        // Foreground Location Access & Real GPS Sync Card (only shown until GPS is enabled & verified)
        if (!hasLocationPermission || !settings.gpsVerified) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_enable_gps_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isFetchingLocation) {
                                CircularProgressIndicator(
                                    color = DeepIslamicGreen,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    if (hasLocationPermission) Icons.Rounded.GpsFixed else Icons.Rounded.MyLocation,
                                    contentDescription = tr(lang, "Enable GPS", "Ruhusu GPS", "تفعيل الموقع"),
                                    tint = DeepIslamicGreen,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(
                                    lang,
                                    if (!hasLocationPermission) "Allow Real Location (GPS)" else "Update Real GPS Location",
                                    if (!hasLocationPermission) "Ruhusu Mahali Halisi (GPS)" else "Sasisha Mahali Halisi (GPS)",
                                    "تفعيل الموقع الحالي"
                                ),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "For exact prayer times, Qibla, and syncing your location with Muumini Admin when signed in.",
                                    "Kwa nyakati sahihi za Swala, Qibla na kusawazisha eneo lako halisi kwa Admin ukiwa umeingia.",
                                    "لأوقات الصلاة والقبلة ومزامنة الموقع مع الإدارة."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = onRequestOrRefreshLocation,
                            enabled = !isFetchingLocation,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("home_enable_gps_button")
                        ) {
                            Text(
                                tr(
                                    lang,
                                    if (!hasLocationPermission) "Allow" else "Sync",
                                    if (!hasLocationPermission) "Ruhusu" else "Sasisha",
                                    "تفعيل"
                                ),
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }
        }

        // Optional Admin Live Announcement Banner (only when active in Firestore config)
        if (appConfig?.announcementActive == true && appConfig.announcementTitle.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Campaign, null, tint = DeepIslamicGreen, modifier = Modifier.size(26.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(appConfig.announcementTitle, style = MaterialTheme.typography.titleSmall, color = DeepIslamicGreen)
                            Text(appConfig.announcementBody, style = MaterialTheme.typography.bodySmall, color = DeepIslamicGreen.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }

        // 2. Next Prayer Live Countdown Card & Mini Timetable Strip
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onNavigate("prayers") }
                    .testTag("home_prayer_card"),
                colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = tr(lang, "NEXT PRAYER", "SWALA INAYOFUATA", "الصلاة القادمة"),
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold
                            )
                            Text(
                                text = nextPrayer?.let { "${it.displayName(lang)} • ${it.formattedTime()}" } ?: "--:--",
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = IvoryText
                            )
                        }
                        Surface(
                            color = EmeraldPrimary,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, LuminousGold.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Schedule,
                                    contentDescription = tr(lang, "Countdown", "Muda uliobaki", "الوقت المتبقي"),
                                    tint = LuminousGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = nextPrayerCountdown,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ChampagneGold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        prayers.filter { it.isNotificationPrayer }.forEach { entry ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (entry.isNext) LuminousGold.copy(alpha = 0.18f) else Color.Transparent)
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = entry.displayName(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (entry.isNext) LuminousGold else IvoryText.copy(alpha = 0.72f)
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = entry.formattedTime(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (entry.isNext) ChampagneGold else IvoryText
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Upcoming Islamic Occasion Countdown Banner
        if (nextEvent != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onNavigate("calendar") }
                        .testTag("home_occasion_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(DeepIslamicGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.NightlightRound, contentDescription = null, tint = LuminousGold)
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "UPCOMING OCCASION", "TUKIO LIJALO", "المناسبة القادمة"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = nextEvent.title(lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (nextEvent.gregorianDateLabel.isNotBlank()) {
                                    "${nextEvent.gregorianDateLabel} • ${nextEvent.statusNote(lang)}"
                                } else {
                                    nextEvent.statusNote(lang)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${nextEvent.daysAway}",
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = DeepIslamicGreen
                            )
                            Text(
                                text = tr(lang, "days", "siku", "يوم"),
                                style = MaterialTheme.typography.labelSmall,
                                color = DeepIslamicGreen
                            )
                        }
                    }
                }
            }
        }

        // 4. Quick Access Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader(
                    title = tr(lang, "Explore Companion", "Huduma za Kiislamu", "استكشف التطبيق")
                )
                Spacer(Modifier.height(10.dp))
                val actions = listOf(
                    QuickAction(tr(lang, "Greeting Studio", "Studio ya Kadi", "استوديو البطاقات"), Icons.Rounded.AutoAwesome, "studio"),
                    QuickAction(tr(lang, "Holy Quran", "Qur'ani Tukufu", "القرآن الكريم"), Icons.Rounded.MenuBook, "quran"),
                    QuickAction(tr(lang, "Duas & Dhikr", "Dua na Adhkar", "الأدعية والأذكار"), Icons.Rounded.SelfImprovement, "duas"),
                    QuickAction(tr(lang, "Qibla Compass", "Dira ya Qibla", "اتجاه القبلة"), Icons.Rounded.Explore, "qibla"),
                    QuickAction(tr(lang, "Digital Tasbih", "Tasbihi", "التسبيح"), Icons.Rounded.TouchApp, "tasbih"),
                    QuickAction(tr(lang, "Islamic Audio", "Sauti & Qur'ani", "الصوتيات"), Icons.Rounded.Headphones, "audio"),
                    QuickAction(tr(lang, "Zakah TZS", "Zakah (TZS)", "حاسبة الزكاة"), Icons.Rounded.AccountBalanceWallet, "zakah"),
                    QuickAction(tr(lang, "Hajj & Umrah", "Hijja & Umra", "الحج والعمرة"), Icons.Rounded.Mosque, "hajj")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    actions.chunked(4).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { qa ->
                                QuickActionTile(
                                    action = qa,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onNavigate(qa.route) }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onNavigate("prayer_guide") }
                                .testTag("home_prayer_guide_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Mosque, null, tint = DeepIslamicGreen, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        tr(lang, "How to Pray", "Namna ya Kuswali", "صفة الصلاة"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepIslamicGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        tr(lang, "Every prayer step-by-step", "Kila aina ya swala", "كل الصلوات"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepIslamicGreen.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onNavigate("quran_teacher") }
                                .testTag("home_quran_teacher_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.School, null, tint = DeepIslamicGreen, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(8.dp))
                                Column {
                                    Text(
                                        tr(lang, "Quran Teacher", "Mwalimu Qur'ani", "معلم القرآن"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepIslamicGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        tr(lang, "100% Offline Tajweed", "Offline • Tajweed & Hifdh", "تجويد بدون نت"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepIslamicGreen.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Daily Quran Ayah Card
        item {
            DailyContentCard(
                badge = tr(lang, "DAILY AYAH", "AYA YA LEO", "آية اليوم"),
                arabic = dailyAyah.arabic,
                body = if (lang == AppLanguage.KISWAHILI) dailyAyah.swahili else dailyAyah.english,
                reference = "${dailySurah.nameEnglish} ${dailySurah.number}:${dailyAyah.ayahNumber}",
                isBookmarked = bookmarks.any { it.key == "AYAH_${dailySurah.number}_${dailyAyah.ayahNumber}" },
                onBookmark = {
                    onToggleBookmark(
                        "AYAH_${dailySurah.number}_${dailyAyah.ayahNumber}",
                        "AYAH",
                        dailySurah.nameEnglish,
                        dailyAyah.arabic,
                        if (lang == AppLanguage.KISWAHILI) dailyAyah.swahili else dailyAyah.english,
                        "${dailySurah.nameEnglish} ${dailySurah.number}:${dailyAyah.ayahNumber}"
                    )
                },
                onShare = {
                    CardExporterAndShare.shareText(
                        context,
                        tr(lang, "Daily Ayah", "Aya ya Leo", "آية اليوم"),
                        "${dailyAyah.arabic}\n\n${dailyAyah.swahili}\n${dailyAyah.english}\n(${dailySurah.nameEnglish} ${dailySurah.number}:${dailyAyah.ayahNumber})",
                        lang
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // 6. Latest Greeting Templates Carousel
        item {
            Column {
                SectionHeader(
                    title = tr(lang, "Featured Wishes", "Salamu Maarufu", "بطاقات مميزة"),
                    actionLabel = tr(lang, "See all", "Zote", "الكل"),
                    onActionClick = { onNavigate("wishes") },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(MessagesAndGuidesContent.greetingTemplates.take(5)) { tmpl ->
                        TemplateMiniCard(
                            template = tmpl,
                            lang = lang,
                            onClick = { onOpenTemplateInStudio(tmpl) }
                        )
                    }
                }
            }
        }

        // 7. Daily Dua & Hadith & Inspirational Message
        item {
            val sourceTypeLabel = when (lang) {
                AppLanguage.ENGLISH -> dailyDua.sourceType.labelEn
                AppLanguage.KISWAHILI -> dailyDua.sourceType.labelSw
                AppLanguage.ARABIC -> dailyDua.sourceType.labelAr
            }
            DailyContentCard(
                badge = "${tr(lang, "DAILY DUA", "DUA YA LEO", "دعاء اليوم")} • $sourceTypeLabel",
                arabic = dailyDua.arabic,
                body = if (lang == AppLanguage.KISWAHILI) dailyDua.swahili else dailyDua.english,
                reference = dailyDua.sourceReference,
                isBookmarked = bookmarks.any { it.key == "DUA_${dailyDua.id}" },
                onBookmark = {
                    onToggleBookmark(
                        "DUA_${dailyDua.id}", "DUA",
                        if (lang == AppLanguage.KISWAHILI) dailyDua.titleSw else dailyDua.titleEn,
                        dailyDua.arabic,
                        if (lang == AppLanguage.KISWAHILI) dailyDua.swahili else dailyDua.english,
                        dailyDua.sourceReference
                    )
                },
                onShare = {
                    CardExporterAndShare.shareText(
                        context,
                        if (lang == AppLanguage.KISWAHILI) dailyDua.titleSw else dailyDua.titleEn,
                        "${dailyDua.arabic}\n\n${dailyDua.swahili}\n${dailyDua.english}\n(${dailyDua.sourceReference})",
                        lang
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            DailyContentCard(
                badge = "${tr(lang, "DAILY HADITH", "HADITHI YA LEO", "حديث اليوم")} • ${dailyHadith.authenticity}",
                arabic = dailyHadith.arabic,
                body = if (lang == AppLanguage.KISWAHILI) dailyHadith.swahili else dailyHadith.english,
                reference = "${dailyHadith.collection} • ${dailyHadith.number}",
                isBookmarked = bookmarks.any { it.key == "HADITH_${dailyHadith.id}" },
                onBookmark = {
                    onToggleBookmark(
                        "HADITH_${dailyHadith.id}", "HADITH", dailyHadith.collection,
                        dailyHadith.arabic,
                        if (lang == AppLanguage.KISWAHILI) dailyHadith.swahili else dailyHadith.english,
                        "${dailyHadith.collection} ${dailyHadith.number}"
                    )
                },
                onShare = {
                    CardExporterAndShare.shareText(
                        context, dailyHadith.collection,
                        "${dailyHadith.arabic}\n\n${dailyHadith.swahili}\n${dailyHadith.english}\n(${dailyHadith.collection} ${dailyHadith.number})",
                        lang
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            DailyContentCard(
                badge = tr(lang, "DAILY REFLECTION", "TAFAKARI YA LEO", "رسالة اليوم"),
                arabic = dailyMessage.arabicAccent,
                body = if (lang == AppLanguage.KISWAHILI) dailyMessage.messageSw else dailyMessage.messageEn,
                reference = dailyMessage.referenceNote(lang),
                isBookmarked = bookmarks.any { it.key == "MSG_${dailyMessage.id}" },
                onBookmark = {
                    onToggleBookmark(
                        "MSG_${dailyMessage.id}", "MESSAGE",
                        if (lang == AppLanguage.KISWAHILI) dailyMessage.titleSw else dailyMessage.titleEn,
                        dailyMessage.arabicAccent,
                        if (lang == AppLanguage.KISWAHILI) dailyMessage.messageSw else dailyMessage.messageEn,
                        dailyMessage.referenceNote(lang)
                    )
                },
                onShare = {
                    CardExporterAndShare.shareText(
                        context,
                        if (lang == AppLanguage.KISWAHILI) dailyMessage.titleSw else dailyMessage.titleEn,
                        "${dailyMessage.arabicAccent}\n\n${dailyMessage.messageSw}\n${dailyMessage.messageEn}",
                        lang
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("messages") }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(lang, "Messages", "Ujumbe & Nasaha", "الرسائل"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigate("calendar") }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            tr(lang, "Hijri Calendar", "Kalenda ya Hijria", "التقويم"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }

        // 8. Muumini Plus & Halal Sponsor Monetization Card (ad-free when Plus user)
        if (!isPlusUser && (appConfig == null || appConfig.adsEnabled)) {
            item {
                val cfg = appConfig ?: AppMonetizationConfig()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("home_monetization_card"),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IslamicPillBadge(
                                text = tr(lang, "Halal Partner & Plus", "Udhamini wa Halal & Plus", "إعلان حلال")
                            )
                            Text(
                                "TZS ${cfg.plusMonthlyTzs}/mo",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(cfg.sponsorTitle, style = MaterialTheme.typography.titleMedium)
                        Text(
                            cfg.sponsorSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onNavigate("support") },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("home_open_support_btn")
                            ) {
                                Icon(Icons.Rounded.Star, null, tint = LuminousGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(lang, "Muumini Plus", "Jiunge Plus / Sapoti", "ترقية"), color = ChampagneGold)
                            }
                            if (cfg.sponsorTargetUrl.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        onSponsorClick()
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(cfg.sponsorTargetUrl))
                                            )
                                        }
                                    }
                                ) {
                                    Text(cfg.sponsorCtaLabel.ifBlank { tr(lang, "Visit", "Fungua", "فتح") })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class QuickAction(val label: String, val icon: ImageVector, val route: String)

@Composable
private fun QuickActionTile(
    action: QuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("quick_action_${action.route}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = action.label,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = action.label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DailyContentCard(
    badge: String,
    arabic: String,
    body: String,
    reference: String,
    isBookmarked: Boolean,
    onBookmark: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IslamicPillBadge(text = badge, modifier = Modifier.weight(1f, fill = false))
                Row {
                    IconButton(onClick = onBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Hifadhi",
                            tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onShare) {
                        Icon(
                            Icons.Outlined.Share,
                            contentDescription = "Shiriki",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = arabic,
                style = arabicTextStyle(fontSize = 24.sp, lineHeight = 42.sp),
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = reference,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun TemplateMiniCard(
    template: GreetingTemplate,
    lang: AppLanguage,
    onClick: () -> Unit
) {
    val bgRes = when (template.style) {
        CardBackgroundStyle.EMERALD_LANTERNS -> R.drawable.img_greeting_eid_emerald_1798196901307
        CardBackgroundStyle.GOLD_DAWN -> R.drawable.img_greeting_gold_dawn_1798196902943
        CardBackgroundStyle.NIGHT_MOSQUE -> R.drawable.img_hero_mosque_night_1798196902061
        CardBackgroundStyle.QURAN_LATTICE -> R.drawable.img_quran_art_banner_1798196902952
    }
    val isLight = template.style == CardBackgroundStyle.GOLD_DAWN
    Box(
        modifier = Modifier
            .width(172.dp)
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        DrawableAsyncImage(resId = bgRes, contentDescription = template.titleSw, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isLight) listOf(Color(0x22FAF7F0), Color(0xBBFAF4E6))
                        else listOf(Color(0x44031F16), Color(0xD8031811))
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            IslamicPillBadge(
                text = template.occasion,
                containerColor = if (isLight) AntiqueGold.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.4f),
                contentColor = if (isLight) DeepIslamicGreen else ChampagneGold
            )
            Column {
                Text(
                    text = template.arabicHeadline,
                    style = arabicTextStyle(fontSize = 18.sp, lineHeight = 28.sp),
                    color = if (isLight) DeepIslamicGreen else LuminousGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (lang == AppLanguage.KISWAHILI) template.titleSw else template.titleEn,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isLight) DeepIslamicGreen else IvoryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
