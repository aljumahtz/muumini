package com.example.ui.screens

import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.ArabicLetterLesson
import com.example.data.content.QuranContent
import com.example.data.content.QuranTeacherContent
import com.example.data.local.BookmarkEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AyahItem
import com.example.ui.SurahFetchState
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.arabicTextStyle
import java.util.Locale

private enum class HifdhMaskMode(val labelSw: String, val labelEn: String) {
    SHOW_ALL("Onyesha Yote", "Show Full"),
    FIRST_WORDS("Maneno ya Mwanzo", "First Words Hint"),
    HIDE_ARABIC("Ficha Kiarabu", "Recall Test")
}

@Composable
fun QuranTeacherScreen(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    cachedSurahs: List<Int>,
    surahFetchState: SurahFetchState,
    onLoadCachedSurah: (Int) -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var speechSpeed by remember { mutableFloatStateOf(0.85f) }
    var ttsReady by remember { mutableStateOf(false) }
    var arabicVoiceMissing by remember { mutableStateOf(false) }
    var isSpeaking by remember { mutableStateOf(false) }

    val ttsRef = remember { arrayOfNulls<TextToSpeech>(1) }

    DisposableEffect(context) {
        lateinit var tts: TextToSpeech
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val arLocale = Locale.forLanguageTag("ar")
                val res = tts.setLanguage(arLocale)
                val missing = res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED
                arabicVoiceMissing = missing
                if (missing) {
                    tts.language = Locale.getDefault()
                }
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        isSpeaking = true
                    }
                    override fun onDone(utteranceId: String?) {
                        isSpeaking = false
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        isSpeaking = false
                    }
                })
                ttsReady = true
            }
        }
        ttsRef[0] = tts
        onDispose {
            runCatching {
                tts.stop()
                tts.shutdown()
            }
            ttsRef[0] = null
        }
    }

    fun speakOffline(arabicText: String, fallbackPhonics: String = "") {
        val tts = ttsRef[0]
        if (tts == null || !ttsReady) {
            Toast.makeText(
                context,
                tr(language, "Offline voice engine is starting...", "Injini ya sauti inawaka...", "جاري تشغيل الصوت"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        tts.setSpeechRate(speechSpeed)
        val textToSpeak = if (arabicVoiceMissing && fallbackPhonics.isNotBlank()) fallbackPhonics else arabicText
        tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, "qt_${System.currentTimeMillis()}")
    }

    val tabs = listOf(
        tr(language, "Alphabet & Vowels", "Herufi & Irabu", "الحروف والحركات"),
        tr(language, "Tajweed", "Tajweed", "التجويد"),
        tr(language, "Offline Hifdh", "Hifdh Offline", "الحفظ بدون نت"),
        tr(language, "Quiz", "Mtihani", "اختبار")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("quran_teacher_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("quran_teacher_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            tr(language, "Back", "Rudi", "رجوع"),
                            tint = ChampagneGold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr(language, "Offline Quran Teacher", "Mwalimu wa Qur'ani (Offline)", "معلم القرآن بدون نت"),
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryText
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.OfflinePin, null, tint = LuminousGold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = tr(language, "Works 100% without internet", "Inafanya kazi 100% bila intaneti", "يعمل بدون إنترنت"),
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold
                            )
                        }
                    }
                    // Speed toggle button
                    Surface(
                        color = IvoryText.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                speechSpeed = when (speechSpeed) {
                                    0.6f -> 0.85f
                                    0.85f -> 1.0f
                                    else -> 0.6f
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("quran_teacher_speed_button")
                    ) {
                        Text(
                            text = when (speechSpeed) {
                                0.6f -> tr(language, "0.6x Slow", "0.6x Pole", "بطيء")
                                0.85f -> tr(language, "0.85x Clear", "0.85x Kati", "متوسط")
                                else -> tr(language, "1.0x Normal", "1.0x Kawaida", "عادي")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ChampagneGold
                        )
                    }
                }
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DeepIslamicGreen,
                    contentColor = ChampagneGold,
                    edgePadding = 12.dp
                ) {
                    tabs.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(label, color = if (selectedTab == idx) LuminousGold else IvoryText.copy(alpha = 0.78f)) },
                            modifier = Modifier.testTag("quran_teacher_tab_$idx")
                        )
                    }
                }
            }
        }

        if (arabicVoiceMissing) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = tr(
                            language,
                            "Arabic offline voice not installed on device yet (phonics active).",
                            "Sauti ya Kiarabu haijapakuliwa bado kwenye simu (unukuzi unafanya kazi).",
                            "صوت العربية غير مثبت."
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(onClick = {
                        runCatching {
                            context.startActivity(Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA))
                        }
                    }) {
                        Icon(Icons.Rounded.DownloadForOffline, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr(language, "Install Voice", "Pakua Sauti", "تثبيت"), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> AlphabetAndHarakatiTab(
                language = language,
                isSpeaking = isSpeaking,
                onSpeak = ::speakOffline
            )
            1 -> TajweedRulesTab(
                language = language,
                onSpeak = ::speakOffline
            )
            2 -> OfflineHifdhCoachTab(
                language = language,
                bookmarks = bookmarks,
                cachedSurahs = cachedSurahs,
                surahFetchState = surahFetchState,
                onLoadCachedSurah = onLoadCachedSurah,
                onToggleBookmark = onToggleBookmark,
                onSpeak = ::speakOffline
            )
            else -> OfflineQuizTab(language = language)
        }
    }
}

@Composable
private fun AlphabetAndHarakatiTab(
    language: AppLanguage,
    isSpeaking: Boolean,
    onSpeak: (String, String) -> Unit
) {
    var selectedLetter by remember { mutableStateOf(QuranTeacherContent.arabicAlphabet.first()) }
    var selectedHarakah by remember { mutableStateOf(QuranTeacherContent.harakati.first()) }

    val combinedGlyph = remember(selectedLetter, selectedHarakah) {
        if (selectedLetter.number == 1 && selectedHarakah.id != "sukun") {
            "أ${selectedHarakah.symbol}"
        } else {
            "${selectedLetter.letter}${selectedHarakah.symbol}"
        }
    }
    val combinedPhonics = remember(selectedLetter, selectedHarakah) {
        if (selectedHarakah.soundHint.isEmpty()) selectedLetter.phonetic
        else "${selectedLetter.phonetic}${selectedHarakah.soundHint}"
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Selected Letter + Harakah Spotlight Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(DeepIslamicGreen, EmeraldPrimary)))
                    .padding(18.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            IslamicPillBadge(
                                text = "${tr(language, "Letter", "Herufi", "حرف")} ${selectedLetter.number}/28 • ${selectedLetter.nameSw}",
                                containerColor = LuminousGold.copy(alpha = 0.22f),
                                contentColor = ChampagneGold
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "${selectedLetter.nameAr} (${combinedPhonics})",
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${tr(language, "Makhraj", "Makhraj (Mahali)", "المخرج")}: ${if (language == AppLanguage.KISWAHILI) selectedLetter.makhrajSw else selectedLetter.makhrajEn}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(82.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(IvoryText.copy(alpha = 0.14f))
                                .clickable { onSpeak(combinedGlyph, combinedPhonics) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = combinedGlyph,
                                style = arabicTextStyle(fontSize = 44.sp, lineHeight = 54.sp),
                                color = LuminousGold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) selectedLetter.tipSw else selectedLetter.tipEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.92f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = { onSpeak(combinedGlyph, combinedPhonics) },
                        colors = ButtonDefaults.buttonColors(containerColor = LuminousGold, contentColor = DeepIslamicGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isSpeaking) {
                                tr(language, "Speaking...", "Inatamka...", "يتحدث...")
                            } else {
                                tr(language, "Listen Pronunciation (Offline)", "Sikiliza Matamshi (Offline)", "استمع للنطق")
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Harakati (Vowels) Picker
        item {
            Column {
                Text(
                    text = tr(language, "Practice Harakati (Vowels)", "Zoezi la Irabu (Harakati)", "الحركات"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(QuranTeacherContent.harakati) { h ->
                        FilterChip(
                            selected = selectedHarakah.id == h.id,
                            onClick = {
                                selectedHarakah = h
                                val glyph = if (selectedLetter.number == 1 && h.id != "sukun") "أ${h.symbol}" else "${selectedLetter.letter}${h.symbol}"
                                val ph = if (h.soundHint.isEmpty()) selectedLetter.phonetic else "${selectedLetter.phonetic}${h.soundHint}"
                                onSpeak(glyph, ph)
                            },
                            label = { Text(if (language == AppLanguage.KISWAHILI) h.nameSw else h.nameEn) }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (language == AppLanguage.KISWAHILI) selectedHarakah.descSw else selectedHarakah.descEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // 28 Letters Grid (4 columns)
        items(QuranTeacherContent.arabicAlphabet.chunked(4)) { rowLetters ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowLetters.forEach { item: ArabicLetterLesson ->
                    val isSel = selectedLetter.number == item.number
                    Surface(
                        color = if (isSel) DeepIslamicGreen else MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSel) 2.dp else 1.dp,
                            color = if (isSel) LuminousGold else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedLetter = item
                                val glyph = if (item.number == 1 && selectedHarakah.id != "sukun") "أ${selectedHarakah.symbol}" else "${item.letter}${selectedHarakah.symbol}"
                                val ph = if (selectedHarakah.soundHint.isEmpty()) item.phonetic else "${item.phonetic}${selectedHarakah.soundHint}"
                                onSpeak(glyph, ph)
                            }
                            .testTag("letter_tile_${item.number}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = item.letter,
                                style = arabicTextStyle(fontSize = 26.sp, lineHeight = 34.sp),
                                color = if (isSel) LuminousGold else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.nameSw,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSel) IvoryText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TajweedRulesTab(
    language: AppLanguage,
    onSpeak: (String, String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, null, tint = DeepIslamicGreen, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = tr(
                            language,
                            "Learn essential Tajweed rules completely offline with Quranic examples and audio.",
                            "Jifunze kanuni muhimu za Tajweed nje ya mtandao kwa mifano ya Qur'ani na matamshi.",
                            "تعلم أحكام التجويد الأساسية بدون إنترنت."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = DeepIslamicGreen
                    )
                }
            }
        }

        items(QuranTeacherContent.tajweedLessons, key = { it.id }) { rule ->
            Card(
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
                        IslamicPillBadge(
                            text = rule.lettersBadge,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = DeepIslamicGreen
                        )
                        Text(
                            text = rule.titleAr,
                            style = arabicTextStyle(fontSize = 17.sp, lineHeight = 26.sp),
                            color = AntiqueGold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) rule.titleSw else rule.titleEn,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) rule.summarySw else rule.summaryEn,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr(language, "Quranic Example", "Mfano katika Qur'ani", "مثال"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepIslamicGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                                IconButton(
                                    onClick = { onSpeak(rule.exampleAr, rule.exampleTranslit) }
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        tr(language, "Listen", "Sikiliza", "استماع"),
                                        tint = DeepIslamicGreen
                                    )
                                }
                            }
                            Text(
                                text = rule.exampleAr,
                                style = arabicTextStyle(fontSize = 20.sp, lineHeight = 34.sp),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = rule.exampleTranslit,
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.KISWAHILI) rule.exampleNoteSw else rule.exampleNoteEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineHifdhCoachTab(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    cachedSurahs: List<Int>,
    surahFetchState: SurahFetchState,
    onLoadCachedSurah: (Int) -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    onSpeak: (String, String) -> Unit
) {
    val offlineSurahNumbers = remember(cachedSurahs) {
        (QuranContent.offlineBundledAyahs.keys + cachedSurahs).distinct().sorted()
    }
    var selectedSurahNum by remember { mutableIntStateOf(1) }
    var maskMode by remember { mutableStateOf(HifdhMaskMode.SHOW_ALL) }
    var repeatTarget by remember { mutableIntStateOf(3) }
    val repeatProgressMap = remember { mutableStateMapOf<String, Int>() }

    val selectedSurah = remember(selectedSurahNum) {
        QuranContent.allSurahs.firstOrNull { it.number == selectedSurahNum } ?: QuranContent.allSurahs.first()
    }

    LaunchedEffect(selectedSurahNum, cachedSurahs) {
        if (selectedSurahNum in cachedSurahs) {
            onLoadCachedSurah(selectedSurahNum)
        }
    }

    val ayahs: List<AyahItem> = remember(selectedSurahNum, cachedSurahs, surahFetchState) {
        when {
            selectedSurahNum in cachedSurahs && surahFetchState is SurahFetchState.Loaded &&
                surahFetchState.ayahs.firstOrNull()?.surahNumber == selectedSurahNum -> surahFetchState.ayahs
            else -> QuranContent.offlineBundledAyahs[selectedSurahNum].orEmpty()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = tr(language, "Offline Surahs Ready for Memorization", "Sura Zilizopo Offline kwa Hifdh", "السور المحفوظة"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(offlineSurahNumbers) { num ->
                        val info = QuranContent.allSurahs.firstOrNull { it.number == num }
                        val label = info?.let { "${it.number}. ${it.nameEnglish}" } ?: "Sura $num"
                        FilterChip(
                            selected = selectedSurahNum == num,
                            onClick = { selectedSurahNum = num },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        // Controls for Mask Mode & Repeat Count
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${selectedSurah.nameEnglish} (${selectedSurah.nameArabic})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tr(language, "Memorization Visibility", "Njia ya Kujaribu Kumbukumbu", "طريقة الحفظ"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HifdhMaskMode.entries) { m ->
                            FilterChip(
                                selected = maskMode == m,
                                onClick = { maskMode = m },
                                leadingIcon = {
                                    Icon(
                                        if (m == HifdhMaskMode.HIDE_ARABIC) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                        null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(if (language == AppLanguage.KISWAHILI) m.labelSw else m.labelEn) }
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Repeat, null, tint = DeepIslamicGreen, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr(language, "Repeat goal:", "Lengo la kurudia:", "التكرار:"),
                            style = MaterialTheme.typography.labelMedium
                        )
                        listOf(1, 3, 5, 7).forEach { target ->
                            FilterChip(
                                selected = repeatTarget == target,
                                onClick = { repeatTarget = target },
                                label = { Text("${target}x") }
                            )
                        }
                    }
                }
            }
        }

        items(ayahs, key = { "${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
            val key = "HIFDH_${ayah.surahNumber}_${ayah.ayahNumber}"
            val isMastered = bookmarks.any { it.key == key }
            val count = repeatProgressMap[key] ?: 0
            var revealedThis by remember(maskMode, key) { mutableStateOf(false) }

            val displayedArabic = when {
                revealedThis || maskMode == HifdhMaskMode.SHOW_ALL -> ayah.arabic
                maskMode == HifdhMaskMode.FIRST_WORDS -> {
                    val words = ayah.arabic.split(" ")
                    if (words.size <= 2) ayah.arabic
                    else words.take(2).joinToString(" ") + "  •••••"
                }
                else -> "• • • • • • •"
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, if (isMastered) DeepIslamicGreen else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IslamicPillBadge(
                            text = "${tr(language, "Ayah", "Aya", "آية")} ${ayah.ayahNumber} • $count/${repeatTarget}x",
                            containerColor = if (count >= repeatTarget) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = DeepIslamicGreen
                        )
                        Row {
                            IconButton(
                                onClick = {
                                    repeatProgressMap[key] = count + 1
                                    onSpeak(ayah.arabic, ayah.swahili)
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, tr(language, "Recite & Count", "Soma & Hesabu", "قراءة"), tint = DeepIslamicGreen)
                            }
                            IconButton(
                                onClick = {
                                    onToggleBookmark(
                                        key,
                                        "HIFDH",
                                        "${selectedSurah.nameEnglish} : ${ayah.ayahNumber}",
                                        ayah.arabic,
                                        if (language == AppLanguage.KISWAHILI) ayah.swahili else ayah.english,
                                        "${selectedSurah.nameEnglish} ${ayah.surahNumber}:${ayah.ayahNumber}"
                                    )
                                }
                            ) {
                                Icon(
                                    if (isMastered) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    tr(language, "Mark Memorized", "Nimehifadhi", "حفظ"),
                                    tint = if (isMastered) DeepIslamicGreen else AntiqueGold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = displayedArabic,
                        style = arabicTextStyle(fontSize = 24.sp, lineHeight = 40.sp),
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { revealedThis = !revealedThis }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) ayah.swahili else ayah.english,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (maskMode != HifdhMaskMode.SHOW_ALL) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (revealedThis) {
                                tr(language, "Tap Arabic text to hide again", "Gusa maandishi kuficha tena", "اضغط للإخفاء")
                            } else {
                                tr(language, "Tap Arabic text to peek/verify", "Gusa kuangalia Kiarabu kamili", "اضغط للتحقق")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OfflineQuizTab(language: AppLanguage) {
    val questions = QuranTeacherContent.quizQuestions
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (finished) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.School, null, tint = LuminousGold, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tr(language, "Quiz Complete!", "Mtihani Umekamilika!", "انتهى الاختبار!"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "$score / ${questions.size}",
                            style = MaterialTheme.typography.displayMedium,
                            color = LuminousGold,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = tr(
                                language,
                                "Keep practicing Makhraj, Tajweed & Hifdh offline daily.",
                                "Endelea kufanya mazoezi ya Makhraj, Tajweed na Hifdh kila siku.",
                                "استمر في التدريب يوميا."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = IvoryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                currentIndex = 0
                                selectedOption = null
                                score = 0
                                finished = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = LuminousGold, contentColor = DeepIslamicGreen)
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(language, "Try Again", "Jaribu Tena", "إعادة"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            val q = questions[currentIndex]
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IslamicPillBadge(
                        text = "${tr(language, "Question", "Swali", "سؤال")} ${currentIndex + 1}/${questions.size}",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = DeepIslamicGreen
                    )
                    Text(
                        text = "${tr(language, "Score", "Alama", "النتيجة")}: $score",
                        style = MaterialTheme.typography.titleSmall,
                        color = DeepIslamicGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Quiz, null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr(language, "Tajweed & Quran Mastery", "Uelewa wa Tajweed na Qur'ani", "أسئلة قرآنية"),
                                style = MaterialTheme.typography.labelLarge,
                                color = AntiqueGold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = q.arabicSnippet,
                            style = arabicTextStyle(fontSize = 26.sp, lineHeight = 38.sp),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (language == AppLanguage.KISWAHILI) q.questionSw else q.questionEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            val opts = if (language == AppLanguage.KISWAHILI) q.optionsSw else q.optionsEn
            items(opts.indices.toList()) { idx ->
                val isChosen = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val showResult = selectedOption != null
                val borderColor = when {
                    !showResult -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> DeepIslamicGreen
                    isChosen -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val bgColor = when {
                    !showResult -> MaterialTheme.colorScheme.surface
                    isCorrect -> MaterialTheme.colorScheme.primaryContainer
                    isChosen -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                Surface(
                    color = bgColor,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = selectedOption == null) {
                            selectedOption = idx
                            if (idx == q.correctIndex) score++
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(opts[idx], style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        if (showResult && isCorrect) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = DeepIslamicGreen)
                        }
                    }
                }
            }

            if (selectedOption != null) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = if (language == AppLanguage.KISWAHILI) q.explanationSw else q.explanationEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DeepIslamicGreen
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (currentIndex + 1 < questions.size) {
                                        currentIndex++
                                        selectedOption = null
                                    } else {
                                        finished = true
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (currentIndex + 1 < questions.size) {
                                        tr(language, "Next Question", "Swali Linalofuata", "التالي")
                                    } else {
                                        tr(language, "See Result", "Ona Matokeo", "النتيجة")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
