package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.content.QuranContent
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.UserSettings
import com.example.data.model.AppLanguage
import com.example.data.model.AudioTrackItem
import com.example.data.model.AyahItem
import com.example.data.model.DEFAULT_RECITERS
import com.example.data.model.SurahInfo
import com.example.ui.QuranOfflineDownloadState
import com.example.ui.SurahFetchState
import com.example.ui.components.DrawableAsyncImage
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.arabicTextStyle
import com.example.utils.CardExporterAndShare
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun QuranScreen(
    settings: UserSettings,
    bookmarks: List<BookmarkEntity>,
    readingProgress: ReadingProgressEntity?,
    cachedSurahs: List<Int>,
    fetchState: SurahFetchState,
    onLoadSurah: (Int, Boolean) -> Unit,
    onUpdateProgress: (Int, String, Int) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    onPlayAudio: (AudioTrackItem) -> Unit,
    onOpenQuranTeacher: () -> Unit = {},
    offlineDownloadState: QuranOfflineDownloadState = QuranOfflineDownloadState(),
    offlineSearchResults: List<CachedAyahEntity> = emptyList(),
    onDownloadFullQuran: () -> Unit = {},
    onDownloadJuzAmma: () -> Unit = {},
    onDownloadSingleSurah: (Int) -> Unit = {},
    onCancelOfflineDownload: () -> Unit = {},
    onSearchOfflineAyahs: (String) -> Unit = {}
) {
    var selectedSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("All") } // All, Offline, Makki, Madani
    val lang = settings.language

    LaunchedEffect(searchQuery) {
        onSearchOfflineAyahs(searchQuery)
    }

    if (selectedSurah != null) {
        BackHandler { selectedSurah = null }
        SurahReaderView(
            surah = selectedSurah!!,
            settings = settings,
            bookmarks = bookmarks,
            fetchState = fetchState,
            onBack = { selectedSurah = null },
            onLoadSurah = onLoadSurah,
            onUpdateProgress = onUpdateProgress,
            onFontSizeChange = onFontSizeChange,
            onToggleBookmark = onToggleBookmark,
            onPlayAudio = onPlayAudio
        )
        return
    }

    val filteredSurahs = remember(searchQuery, filterMode, cachedSurahs) {
        QuranContent.allSurahs.filter { s ->
            val matchFilter = when (filterMode) {
                "Offline" -> s.hasOfflineText || s.number in cachedSurahs
                "Makki" -> s.revelationType == "Makki"
                "Madani" -> s.revelationType == "Madani"
                else -> true
            }
            val q = searchQuery.trim().lowercase()
            val matchSearch = q.isEmpty() ||
                s.nameEnglish.lowercase().contains(q) ||
                s.meaningEnglish.lowercase().contains(q) ||
                s.meaningSwahili.lowercase().contains(q) ||
                s.nameArabic.contains(q) ||
                s.number.toString() == q
            matchFilter && matchSearch
        }
    }

    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val todayRead = if (readingProgress?.lastReadDate == todayStr) readingProgress.todayAyahsRead else 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("quran_screen"),
        contentPadding = PaddingValues(bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
            ) {
                DrawableAsyncImage(
                    resId = R.drawable.img_quran_art_banner_1798196902952,
                    contentDescription = "Qur'ani Tukufu",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0x88031E15), Color(0xE8031B13))))
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "الْقُرْآنُ الْكَرِيمُ",
                        style = arabicTextStyle(fontSize = 26.sp, lineHeight = 36.sp),
                        color = LuminousGold
                    )
                    Column {
                        Text(
                            text = tr(lang, "The Holy Quran", "Qur'ani Tukufu", "القرآن الكريم"),
                            fontFamily = PlayfairFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = IvoryText
                        )
                        Text(
                            text = tr(
                                lang,
                                "114 Surahs • 30 Juz • Uthmani • EN & Kiswahili",
                                "Sura 114 • Juzuu 30 • Kiarabu & Tafsiri ya Kiswahili (Al-Barwani)",
                                "114 سورة • 30 جزءاً"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Reading Goal & Continue Reading Banner
        item {
            val goal = settings.dailyAyahGoal.coerceAtLeast(1)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable {
                        val num = readingProgress?.surahNumber ?: 1
                        selectedSurah = QuranContent.allSurahs.find { it.number == num }
                    },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(lang, "CONTINUE READING", "ENDELEA KUSOMA", "متابعة القراءة"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                            )
                            Text(
                                text = readingProgress?.let { "${it.surahName} • ${tr(lang, "Ayah", "Aya ya", "آية")} ${it.lastAyahNumber}" }
                                    ?: tr(lang, "Al-Fatihah • Start Reading", "Al-Fatihah • Anza Kusoma", "الفاتحة • ابدأ القراءة"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        IslamicPillBadge(
                            text = "$todayRead / $goal ${tr(lang, "ayahs", "aya", "آيات")}",
                            containerColor = DeepIslamicGreen,
                            contentColor = ChampagneGold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { (todayRead.toFloat() / goal).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = AntiqueGold,
                        trackColor = DeepIslamicGreen.copy(alpha = 0.18f)
                    )
                }
            }
        }

        // Offline Full-Quran Vault Card
        item {
            val offlineSurahSet = remember(cachedSurahs) {
                (cachedSurahs + QuranContent.offlineBundledAyahs.keys.filter { it != 2 }).toSet()
            }
            val savedCount = offlineSurahSet.size.coerceIn(0, 114)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("quran_offline_vault_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                if (savedCount >= 114) Icons.Rounded.DownloadDone else Icons.Rounded.OfflinePin,
                                null,
                                tint = DeepIslamicGreen,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = tr(
                                        lang,
                                        "Offline Quran Library",
                                        "Qur'ani Nje ya Mtandao (Offline)",
                                        "القرآن بدون إنترنت"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (savedCount >= 114) {
                                        tr(
                                            lang,
                                            "All 114 Surahs (6,236 Ayahs) saved offline!",
                                            "Sura zote 114 + Kiswahili & Kiingereza ziko tayari offline!",
                                            "114/114 سورة جاهزة بدون نت"
                                        )
                                    } else {
                                        tr(
                                            lang,
                                            "$savedCount / 114 Surahs available offline right now",
                                            "Sura $savedCount / 114 ziko tayari nje ya mtandao sasa",
                                            "$savedCount / 114 سورة متاحة محلياً"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        IslamicPillBadge(text = "$savedCount / 114")
                    }

                    LinearProgressIndicator(
                        progress = {
                            if (offlineDownloadState.isDownloading && offlineDownloadState.totalSurahs > 0) {
                                (offlineDownloadState.completedSurahs.toFloat() / offlineDownloadState.totalSurahs).coerceIn(0f, 1f)
                            } else {
                                (savedCount / 114f).coerceIn(0f, 1f)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = AntiqueGold
                    )

                    offlineDownloadState.statusMessage?.let { msg ->
                        Text(msg, style = MaterialTheme.typography.labelMedium, color = DeepIslamicGreen)
                    }
                    offlineDownloadState.errorMessage?.let { err ->
                        Text(err, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }

                    if (offlineDownloadState.isDownloading) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = DeepIslamicGreen
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${offlineDownloadState.completedSurahs} / ${offlineDownloadState.totalSurahs}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            OutlinedButton(onClick = onCancelOfflineDownload) {
                                Icon(Icons.Rounded.Close, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr(lang, "Cancel", "Sitisha", "إلغاء"))
                            }
                        }
                    } else if (savedCount < 114) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onDownloadFullQuran,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("download_full_quran_button")
                            ) {
                                Icon(Icons.Rounded.CloudDownload, null, tint = LuminousGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    tr(lang, "All 114 Offline", "Pakua Sura Zote 114", "تحميل المصحف كاملاً"),
                                    color = ChampagneGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = onDownloadJuzAmma,
                                modifier = Modifier.testTag("download_juz30_button")
                            ) {
                                Text(tr(lang, "Juz 30", "Juzuu 30", "جزء عم"))
                            }
                        }
                    }
                }
            }
        }

        // Offline Quran Teacher Entry Banner
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable { onOpenQuranTeacher() }
                    .testTag("quran_open_teacher_card"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.School, null, tint = DeepIslamicGreen, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(lang, "Offline Quran Teacher", "Mwalimu wa Qur'ani (Nje ya Mtandao)", "معلم القرآن بدون نت"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepIslamicGreen
                        )
                        Text(
                            text = tr(
                                lang,
                                "28 letters, Harakati, Tajweed, Hifdh coach & Quiz — 100% offline",
                                "Herufi 28, Harakati, Tajweed, Hifdh na Mtihani — bila intaneti",
                                "الحروف والتجويد والحفظ بدون إنترنت"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepIslamicGreen.copy(alpha = 0.85f)
                        )
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = DeepIslamicGreen)
                }
            }
        }

        // Search & Filter Chips
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(tr(lang, "Search Surah or cached Ayah text...", "Tafuta Sura au neno ndani ya Aya offline...", "ابحث عن سورة أو آية..."))
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input")
                )
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Offline", "Makki", "Madani")) { mode ->
                        val label = when {
                            lang != AppLanguage.KISWAHILI -> mode
                            mode == "All" -> "Zote"
                            mode == "Offline" -> "Zilizohifadhiwa (${cachedSurahs.size})"
                            else -> mode
                        }
                        FilterChip(
                            selected = filterMode == mode,
                            onClick = { filterMode = mode },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (searchQuery.trim().length >= 2 && offlineSearchResults.isNotEmpty()) {
            item {
                Text(
                    text = tr(lang, "Offline Ayah Matches (${offlineSearchResults.size})", "Aya Zilizopatikana Nje ya Mtandao (${offlineSearchResults.size})", "نتائج الآيات"),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(offlineSearchResults.take(8), key = { "match_${it.surahNumber}_${it.ayahNumber}" }) { hit ->
                val surahMeta = QuranContent.allSurahs.find { it.number == hit.surahNumber }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { if (surahMeta != null) selectedSurah = surahMeta }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${surahMeta?.nameEnglish ?: "Surah ${hit.surahNumber}"} ${hit.surahNumber}:${hit.ayahNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            color = DeepIslamicGreen
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = hit.arabic,
                            style = arabicTextStyle(fontSize = 18.sp, lineHeight = 30.sp),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val body = if (lang == AppLanguage.KISWAHILI && hit.swahili.isNotBlank()) hit.swahili else hit.english
                        if (body.isNotBlank()) {
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        items(filteredSurahs, key = { it.number }) { surah ->
            val isFullCached = surah.number in cachedSurahs
            val isOffline = surah.hasOfflineText || isFullCached
            SurahRowItem(
                surah = surah,
                isOffline = isOffline,
                isFullCached = isFullCached,
                lang = lang,
                onClick = { selectedSurah = surah },
                onDownloadSurah = { onDownloadSingleSurah(surah.number) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun SurahRowItem(
    surah: SurahInfo,
    isOffline: Boolean,
    isFullCached: Boolean,
    lang: AppLanguage,
    onClick: () -> Unit,
    onDownloadSurah: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("surah_item_${surah.number}"),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${surah.number}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = surah.nameEnglish,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (isOffline) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Rounded.OfflinePin,
                            contentDescription = tr(lang, "Available offline", "Inapatikana nje ya mtandao", "متاح دون إنترنت"),
                            tint = AntiqueGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${if (lang == AppLanguage.KISWAHILI) surah.meaningSwahili else surah.meaningEnglish} • ${surah.ayahCount} ${tr(lang, "ayahs", "aya", "آيات")} • ${tr(lang, "Juz", "Juzuu", "الجزء")} ${surah.startJuz} • ${surah.revelationType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = surah.nameArabic,
                style = arabicTextStyle(fontSize = 22.sp, lineHeight = 32.sp),
                color = MaterialTheme.colorScheme.primary
            )
            if (!isFullCached) {
                IconButton(
                    onClick = onDownloadSurah,
                    modifier = Modifier.testTag("download_surah_${surah.number}")
                ) {
                    Icon(
                        Icons.Rounded.CloudDownload,
                        contentDescription = tr(lang, "Save Surah offline", "Pakua Sura offline", "تحميل السورة"),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun SurahReaderView(
    surah: SurahInfo,
    settings: UserSettings,
    bookmarks: List<BookmarkEntity>,
    fetchState: SurahFetchState,
    onBack: () -> Unit,
    onLoadSurah: (Int, Boolean) -> Unit,
    onUpdateProgress: (Int, String, Int) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    onPlayAudio: (AudioTrackItem) -> Unit
) {
    val context = LocalContext.current
    val lang = settings.language
    var showTranslations by remember { mutableStateOf(true) }
    var hideArabicMode by remember { mutableStateOf(false) }

    LaunchedEffect(surah.number) {
        onLoadSurah(surah.number, false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Header Bar
        Surface(
            color = DeepIslamicGreen,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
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
                    Text(
                        text = "${surah.number}. ${surah.nameEnglish}",
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        text = "${if (lang == AppLanguage.KISWAHILI) surah.meaningSwahili else surah.meaningEnglish} • ${surah.ayahCount} ${tr(lang, "Ayahs", "Aya", "آيات")} • ${surah.revelationType}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold.copy(alpha = 0.85f)
                    )
                }
                IconButton(onClick = { hideArabicMode = !hideArabicMode }) {
                    Icon(
                        if (hideArabicMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        tr(lang, "Memorization hide mode", "Ficha Kiarabu kwa kuhifadhi", "وضع الحفظ"),
                        tint = LuminousGold
                    )
                }
                IconButton(onClick = {
                    val track = MessagesAndGuidesContent.buildTrackForSurah(
                        surah = surah,
                        reciter = DEFAULT_RECITERS.first(),
                        lang = lang
                    )
                    onPlayAudio(track)
                }) {
                    Icon(Icons.Rounded.PlayArrow, tr(lang, "Listen recitation", "Sikiliza tilawa", "استمع"), tint = LuminousGold)
                }
                IconButton(onClick = { onLoadSurah(surah.number, true) }) {
                    Icon(Icons.Rounded.CloudDownload, tr(lang, "Download full Surah offline", "Pakua Sura yote", "تحميل"), tint = ChampagneGold)
                }
            }
        }

        // Reading controls bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = showTranslations,
                onClick = { showTranslations = !showTranslations },
                label = { Text(tr(lang, "EN / SW", "Tafsiri SW/EN", "الترجمة")) }
            )
            Spacer(Modifier.width(12.dp))
            Text("A", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = settings.quranFontSizeSp,
                onValueChange = onFontSizeChange,
                valueRange = 18f..38f,
                modifier = Modifier.weight(1f)
            )
            Text("A+", style = MaterialTheme.typography.titleSmall)
        }

        when (fetchState) {
            is SurahFetchState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(tr(lang, "Downloading verified Uthmani text & translations...", "Inapakua maandishi ya Uthmani na tafsiri ya Kiswahili...", "جاري تحميل السورة..."))
                    }
                }
            }
            is SurahFetchState.Error -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = fetchState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { onLoadSurah(surah.number, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen)
                        ) {
                            Icon(Icons.Rounded.CloudDownload, null)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "Download Surah", "Pakua Sura", "تحميل السورة"))
                        }
                    }
                }
            }
            is SurahFetchState.Loaded -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (surah.number != 1 && surah.number != 9) {
                        item {
                            Text(
                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                style = arabicTextStyle(fontSize = 26.sp, lineHeight = 44.sp),
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IslamicPillBadge(
                                text = if (fetchState.fromOffline) {
                                    tr(lang, "Available Offline • Uthmani", "Inapatikana Nje ya Mtandao", "متاح محلياً")
                                } else {
                                    tr(lang, "Saved Offline • Al Quran Cloud", "Imehifadhiwa Nje ya Mtandao", "تم الحفظ")
                                }
                            )
                            Text(
                                text = tr(lang, "Tanzil / Sahih Intl / Barwani", "Sheikh Al-Barwani / Tanzil", "تفسير السواحيلية"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(fetchState.ayahs, key = { "${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
                        val key = "AYAH_${ayah.surahNumber}_${ayah.ayahNumber}"
                        val isSaved = bookmarks.any { it.key == key }
                        AyahCard(
                            ayah = ayah,
                            surahName = surah.nameEnglish,
                            lang = lang,
                            fontSizeSp = settings.quranFontSizeSp,
                            showTranslations = showTranslations,
                            hideArabicMode = hideArabicMode,
                            isBookmarked = isSaved,
                            onMarkRead = { onUpdateProgress(surah.number, surah.nameEnglish, ayah.ayahNumber) },
                            onBookmark = {
                                onToggleBookmark(
                                    key, "AYAH", surah.nameEnglish, ayah.arabic,
                                    if (lang == AppLanguage.KISWAHILI) ayah.swahili else ayah.english,
                                    "${surah.nameEnglish} ${ayah.surahNumber}:${ayah.ayahNumber}"
                                )
                            },
                            onCopy = {
                                CardExporterAndShare.copyToClipboard(
                                    context,
                                    "Aya",
                                    "${ayah.arabic}\n${ayah.swahili}\n${ayah.english} (${surah.nameEnglish} ${ayah.surahNumber}:${ayah.ayahNumber})"
                                )
                                Toast.makeText(context, tr(lang, "Ayah copied", "Aya imenakiliwa", "تم النسخ"), Toast.LENGTH_SHORT).show()
                            },
                            onShare = {
                                CardExporterAndShare.shareText(
                                    context,
                                    "${surah.nameEnglish} ${ayah.ayahNumber}",
                                    "${ayah.arabic}\n\n${ayah.swahili}\n\n${ayah.english}\n(${surah.nameEnglish} ${ayah.surahNumber}:${ayah.ayahNumber})",
                                    lang
                                )
                            }
                        )
                    }
                }
            }
            SurahFetchState.Idle -> Unit
        }
    }
}

@Composable
private fun AyahCard(
    ayah: AyahItem,
    surahName: String,
    lang: AppLanguage,
    fontSizeSp: Float,
    showTranslations: Boolean,
    hideArabicMode: Boolean,
    isBookmarked: Boolean,
    onMarkRead: () -> Unit,
    onBookmark: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (hideArabicMode) revealed = !revealed
                onMarkRead()
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = "${ayah.ayahNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onBookmark) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            tr(lang, "Bookmark Ayah", "Hifadhi Aya", "حفظ"),
                            tint = if (isBookmarked) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onCopy) {
                        Icon(Icons.Outlined.ContentCopy, tr(lang, "Copy Ayah", "Nakili Aya", "نسخ"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onShare) {
                        Icon(Icons.Outlined.Share, tr(lang, "Share Ayah", "Shiriki Aya", "مشاركة"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (hideArabicMode && !revealed) {
                    tr(lang, "Tap to reveal Ayah for memorization practice", "Gusa hapa kufichua Aya kwa mazoezi ya hifdh", "اضغط لإظهار الآية")
                } else ayah.arabic,
                style = if (hideArabicMode && !revealed) MaterialTheme.typography.bodyMedium
                else arabicTextStyle(fontSize = fontSizeSp.sp, lineHeight = (fontSizeSp * 1.75f).sp),
                color = if (hideArabicMode && !revealed) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.onSurface,
                textAlign = if (hideArabicMode && !revealed) TextAlign.Center else TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            if (showTranslations) {
                if (lang == AppLanguage.KISWAHILI && ayah.swahili.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = ayah.swahili,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = ayah.english,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = ayah.english,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )
                    if (ayah.swahili.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ayah.swahili,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$surahName ${ayah.surahNumber}:${ayah.ayahNumber}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
