package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.local.SavedGreetingEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.GreetingTemplate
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

@Composable
fun WishesScreen(
    language: AppLanguage,
    savedGreetings: List<SavedGreetingEntity>,
    onOpenStudio: () -> Unit,
    onSelectTemplate: (GreetingTemplate) -> Unit,
    onDeleteSaved: (Long) -> Unit
) {
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }
    var occasionFilter by remember { mutableStateOf("All") }

    val occasionFilters = remember {
        listOf("All") + MessagesAndGuidesContent.occasionOptions
    }
    val templates = remember(occasionFilter) {
        if (occasionFilter == "All") MessagesAndGuidesContent.greetingTemplates
        else MessagesAndGuidesContent.greetingTemplates.filter { it.occasion == occasionFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("wishes_screen")
    ) {
        Column(modifier = Modifier.padding(16.dp, 16.dp, 16.dp, 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "التَّهَانِي الإِسْلَامِيَّةُ",
                        style = arabicTextStyle(fontSize = 24.sp, lineHeight = 34.sp),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = tr(language, "Islamic Wishes", "Salamu za Kiislamu", "بطاقات التهنئة"),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Button(
                    onClick = onOpenStudio,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("open_studio_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = LuminousGold)
                    Spacer(Modifier.width(6.dp))
                    Text(tr(language, "Create", "Tengeneza", "تصميم"), color = ChampagneGold)
                }
            }
        }

        TabRow(selectedTabIndex = tabIndex) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text(tr(language, "Templates", "Sampuli za Kadi", "القوالب")) }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text("${tr(language, "Saved", "Zilizohifadhiwa", "المحفوظة")} (${savedGreetings.size})") }
            )
        }

        if (tabIndex == 0) {
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 108.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(occasionFilters) { f ->
                            val label = if (f == "All") tr(language, "All", "Zote", "الكل") else f
                            FilterChip(
                                selected = occasionFilter == f,
                                onClick = { occasionFilter = f },
                                label = { Text(label) }
                            )
                        }
                    }
                }
                items(templates.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { tmpl ->
                            WishesTemplateCard(
                                template = tmpl,
                                lang = language,
                                onClick = { onSelectTemplate(tmpl) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        } else {
            if (savedGreetings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = tr(
                                language,
                                "No saved greeting cards yet.",
                                "Hakuna kadi zilizohifadhiwa bado.",
                                "لا توجد بطاقات محفوظة بعد."
                            ),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onOpenStudio,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = LuminousGold)
                            Spacer(Modifier.width(8.dp))
                            Text(tr(language, "Open Greeting Studio", "Fungua Studio ya Kadi", "افتح الاستوديو"))
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 108.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedGreetings, key = { it.id }) { g ->
                        val bg = CardBackgroundStyle.entries.find { it.name == g.backgroundStyle }
                            ?: CardBackgroundStyle.EMERALD_LANTERNS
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
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        IslamicPillBadge(text = g.occasion)
                                        if (g.isAiGenerated) {
                                            IslamicPillBadge(
                                                text = tr(language, "AI-Assisted", "Ubunifu wa AI", "بمساعدة الذكاء"),
                                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = DeepIslamicGreen
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            val savedOk = CardExporterAndShare.saveGreetingCardToGallery(
                                                context = context,
                                                title = g.title,
                                                arabicPhrase = g.arabicPhrase,
                                                message = g.message,
                                                recipientName = g.recipientName,
                                                senderName = g.senderName,
                                                occasion = g.occasion,
                                                style = bg,
                                                photoPath = g.photoPath,
                                                language = language
                                            )
                                            Toast.makeText(
                                                context,
                                                if (savedOk) tr(language, "Saved PNG to Gallery!", "Picha imehifadhiwa Galari!", "تم الحفظ")
                                                else tr(language, "Could not save PNG", "Imeshindikana kuhifadhi", "فشل الحفظ"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }) {
                                            Icon(Icons.Rounded.Download, tr(language, "Save PNG", "Hifadhi Galari", "حفظ"))
                                        }
                                        IconButton(onClick = {
                                            CardExporterAndShare.exportAndShareGreetingCard(
                                                context = context,
                                                title = g.title,
                                                arabicPhrase = g.arabicPhrase,
                                                message = g.message,
                                                recipientName = g.recipientName,
                                                senderName = g.senderName,
                                                occasion = g.occasion,
                                                style = bg,
                                                photoPath = g.photoPath,
                                                language = language
                                            )
                                        }) {
                                            Icon(Icons.Outlined.Share, tr(language, "Share PNG card", "Shiriki kadi", "مشاركة"))
                                        }
                                        IconButton(onClick = { onDeleteSaved(g.id) }) {
                                            Icon(Icons.Outlined.Delete, tr(language, "Delete greeting", "Futa kadi", "حذف"))
                                        }
                                    }
                                }
                                Text(
                                    text = g.arabicPhrase,
                                    style = arabicTextStyle(fontSize = 22.sp, lineHeight = 36.sp),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(text = g.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = g.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 4,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (g.sourceNote.isNotBlank()) {
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = g.sourceNote,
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
    }
}

@Composable
private fun WishesTemplateCard(
    template: GreetingTemplate,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgRes = when (template.style) {
        CardBackgroundStyle.EMERALD_LANTERNS -> R.drawable.img_greeting_eid_emerald_1798196901307
        CardBackgroundStyle.GOLD_DAWN -> R.drawable.img_greeting_gold_dawn_1798196902943
        CardBackgroundStyle.NIGHT_MOSQUE -> R.drawable.img_hero_mosque_night_1798196902061
        CardBackgroundStyle.QURAN_LATTICE -> R.drawable.img_quran_art_banner_1798196902952
    }
    val isLight = template.style == CardBackgroundStyle.GOLD_DAWN
    Box(
        modifier = modifier
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        DrawableAsyncImage(resId = bgRes, contentDescription = template.titleSw, modifier = Modifier.fillMaxSize())
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isLight) listOf(Color(0x28FAF7F0), Color(0xCCFAF4E6))
                        else listOf(Color(0x44031E15), Color(0xDE031710))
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
                containerColor = if (isLight) AntiqueGold.copy(alpha = 0.2f) else Color.Black.copy(alpha = 0.42f),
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
                    fontFamily = PlayfairFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = if (isLight) DeepIslamicGreen else IvoryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = template.recipientCategory,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLight) DeepIslamicGreen.copy(alpha = 0.75f) else ChampagneGold.copy(alpha = 0.85f)
                )
            }
        }
    }
}
