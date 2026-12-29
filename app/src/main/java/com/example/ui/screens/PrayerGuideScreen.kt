package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.content.PrayerGuideContent
import com.example.data.local.BookmarkEntity
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerGuideCategory
import com.example.data.model.PrayerHowToGuide
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.PrayerPostureAnimationCard
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.arabicTextStyle
import com.example.utils.CardExporterAndShare

@Composable
fun PrayerGuideScreen(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    onBack: () -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(PrayerGuideCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedGuide by remember { mutableStateOf<PrayerHowToGuide?>(null) }

    BackHandler {
        if (selectedGuide != null) {
            selectedGuide = null
        } else {
            onBack()
        }
    }

    val filteredGuides = remember(selectedCategory, searchQuery) {
        PrayerGuideContent.allGuides.filter { guide ->
            val catMatch = selectedCategory == PrayerGuideCategory.ALL || guide.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val queryMatch = q.isEmpty() ||
                guide.titleSw.lowercase().contains(q) ||
                guide.titleEn.lowercase().contains(q) ||
                guide.overviewSw.lowercase().contains(q) ||
                guide.rakaatSummarySw.lowercase().contains(q)
            catMatch && queryMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("prayer_guide_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        if (selectedGuide != null) selectedGuide = null else onBack()
                    },
                    modifier = Modifier.testTag("prayer_guide_back_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        tr(language, "Back", "Rudi", "رجوع"),
                        tint = ChampagneGold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedGuide?.let {
                            if (language == AppLanguage.KISWAHILI) it.titleSw else it.titleEn
                        } ?: tr(language, "How to Pray (Every Type)", "Namna ya Kuswali Kila Swala", "صفة كل صلاة"),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        text = if (selectedGuide != null) {
                            if (language == AppLanguage.KISWAHILI) selectedGuide!!.rakaatSummarySw else selectedGuide!!.rakaatSummaryEn
                        } else {
                            tr(language, "Step-by-step guide • 17 Prayer Types", "Hatua kwa hatua • Aina 17 za Swala", "خطوة بخطوة")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousGold
                    )
                }
                selectedGuide?.let { guide ->
                    val bmKey = "PRAYER_GUIDE_${guide.id}"
                    val isBookmarked = bookmarks.any { it.key == bmKey }
                    IconButton(
                        onClick = {
                            onToggleBookmark(
                                bmKey,
                                "PRAYER_GUIDE",
                                if (language == AppLanguage.KISWAHILI) guide.titleSw else guide.titleEn,
                                guide.titleAr,
                                if (language == AppLanguage.KISWAHILI) guide.overviewSw else guide.overviewEn,
                                if (language == AppLanguage.KISWAHILI) guide.rakaatSummarySw else guide.rakaatSummaryEn
                            )
                        },
                        modifier = Modifier.testTag("prayer_guide_bookmark_button")
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            tr(language, "Bookmark", "Hifadhi", "حفظ"),
                            tint = LuminousGold
                        )
                    }
                    IconButton(
                        onClick = {
                            val stepsText = guide.steps.joinToString("\n\n") { step ->
                                val t = if (language == AppLanguage.KISWAHILI) step.titleSw else step.titleEn
                                val d = if (language == AppLanguage.KISWAHILI) step.descriptionSw else step.descriptionEn
                                "${step.stepNumber}. $t\n$d\n${step.arabicDhikr}"
                            }
                            val title = if (language == AppLanguage.KISWAHILI) guide.titleSw else guide.titleEn
                            val summary = if (language == AppLanguage.KISWAHILI) guide.rakaatSummarySw else guide.rakaatSummaryEn
                            val nia = if (language == AppLanguage.KISWAHILI) guide.niyyahSw else guide.niyyahEn
                            CardExporterAndShare.shareText(
                                context,
                                title,
                                "$title (${guide.titleAr})\n$summary\n\nNia: $nia\n\n$stepsText",
                                language
                            )
                        },
                        modifier = Modifier.testTag("prayer_guide_share_button")
                    ) {
                        Icon(
                            Icons.Outlined.Share,
                            tr(language, "Share", "Shiriki", "مشاركة"),
                            tint = ChampagneGold
                        )
                    }
                }
            }
        }

        val detail = selectedGuide
        if (detail == null) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, tr(language, "Clear", "Futa", "مسح"))
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                tr(
                                    language,
                                    "Search prayer (e.g. Fajr, Eid, Janazah, Travel)...",
                                    "Tafuta swala (mfano: Alfajiri, Maiti, Idd, Safari)...",
                                    "ابحث عن الصلاة..."
                                )
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prayer_guide_search_input")
                    )
                }

                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PrayerGuideCategory.entries) { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.label(language)) },
                                modifier = Modifier.testTag("prayer_guide_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                if (filteredGuides.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Rounded.Mosque, null, tint = AntiqueGold, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = tr(
                                        language,
                                        "No matching prayer guide found.",
                                        "Hakuna swala iliyolingana na utafutaji wako.",
                                        "لم يتم العثور على نتائج."
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredGuides, key = { it.id }) { guide ->
                        PrayerGuideSummaryCard(
                            guide = guide,
                            language = language,
                            onClick = { selectedGuide = guide }
                        )
                    }
                }
            }
        } else {
            PrayerGuideDetailBody(guide = detail, language = language)
        }
    }
}

@Composable
private fun PrayerGuideSummaryCard(
    guide: PrayerHowToGuide,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("prayer_guide_card_${guide.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IslamicPillBadge(
                    text = if (language == AppLanguage.KISWAHILI) guide.rulingSw else guide.rulingEn,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = DeepIslamicGreen
                )
                Text(
                    text = guide.titleAr,
                    style = arabicTextStyle(fontSize = 16.sp, lineHeight = 24.sp),
                    color = AntiqueGold
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (language == AppLanguage.KISWAHILI) guide.titleSw else guide.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = if (language == AppLanguage.KISWAHILI) guide.rakaatSummarySw else guide.rakaatSummaryEn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (language == AppLanguage.KISWAHILI) guide.overviewSw else guide.overviewEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Schedule, null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) guide.timeWindowSw else guide.timeWindowEn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${guide.steps.size} ${tr(language, "steps", "hatua", "خطوات")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = DeepIslamicGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = DeepIslamicGreen)
                }
            }
        }
    }
}

@Composable
private fun PrayerGuideDetailBody(
    guide: PrayerHowToGuide,
    language: AppLanguage
) {
    var activeStepIndex by remember(guide.id) { mutableIntStateOf(0) }
    var isAutoPlaying by remember(guide.id) { mutableStateOf(false) }
    var isSoundEnabled by remember { mutableStateOf(true) }
    var soundTriggerNonce by remember(guide.id) { mutableIntStateOf(0) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp, 14.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Overview Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(DeepIslamicGreen, EmeraldPrimary)))
                    .padding(18.dp)
            ) {
                Column {
                    Text(
                        text = guide.titleAr,
                        style = arabicTextStyle(fontSize = 24.sp, lineHeight = 36.sp),
                        color = LuminousGold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) guide.titleSw else guide.titleEn,
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryText,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IslamicPillBadge(
                            text = if (language == AppLanguage.KISWAHILI) guide.rulingSw else guide.rulingEn,
                            containerColor = LuminousGold.copy(alpha = 0.22f),
                            contentColor = ChampagneGold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${tr(language, "Time", "Wakati", "الوقت")}: ${if (language == AppLanguage.KISWAHILI) guide.timeWindowSw else guide.timeWindowEn}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) guide.overviewSw else guide.overviewEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Interactive Step-by-Step Animated Salah Demonstration
        item {
            PrayerPostureAnimationCard(
                steps = guide.steps,
                activeStepIndex = activeStepIndex,
                isAutoPlaying = isAutoPlaying,
                language = language,
                onSelectStepIndex = { idx ->
                    activeStepIndex = idx
                },
                onToggleAutoPlay = {
                    isAutoPlaying = !isAutoPlaying
                },
                isSoundEnabled = isSoundEnabled,
                onToggleSound = {
                    isSoundEnabled = !isSoundEnabled
                },
                soundTriggerNonce = soundTriggerNonce
            )
        }

        // Niyyah (Intention) Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    IslamicPillBadge(
                        text = tr(language, "NIYYAH (INTENTION IN HEART)", "NIA YA SWALA (MOYONI)", "النية"),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = DeepIslamicGreen
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = guide.niyyahAr,
                        style = arabicTextStyle(fontSize = 20.sp, lineHeight = 34.sp),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) guide.niyyahSw else guide.niyyahEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Step-by-Step Cards
        itemsIndexed(guide.steps, key = { _, step -> step.stepNumber }) { idx, step ->
            val isActive = idx == activeStepIndex
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isActive) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) DeepIslamicGreen else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        activeStepIndex = idx
                        isAutoPlaying = false
                        soundTriggerNonce++
                    }
                    .testTag("prayer_step_card_${step.stepNumber}")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isActive) AntiqueGold else DeepIslamicGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${step.stepNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) DeepIslamicGreen else LuminousGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = if (language == AppLanguage.KISWAHILI) step.titleSw else step.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        if (isActive) {
                            IslamicPillBadge(
                                text = tr(language, "Animating", "Inaonyesha", "نشط"),
                                containerColor = DeepIslamicGreen,
                                contentColor = LuminousGold
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) step.descriptionSw else step.descriptionEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = step.arabicDhikr,
                                style = arabicTextStyle(fontSize = 20.sp, lineHeight = 34.sp),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = step.transliteration,
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Special Fiqh / Tanzanian Practice Notes
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = tr(language, "Important Guidance & Local Practice", "Maelezo Muhimu na Fiqh", "ملاحظات فقهية مهمة"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepIslamicGreen
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) guide.specialNotesSw else guide.specialNotesEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
