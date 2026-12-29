package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.local.BookmarkEntity
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.GreetingAnimationPreset
import com.example.ui.StudioDraft
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.arabicTextStyle
import com.example.utils.CardExporterAndShare

@Composable
fun MessagesScreen(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    onOpenInStudio: (StudioDraft) -> Unit
) {
    val context = LocalContext.current
    var category by remember { mutableStateOf("All") }

    val itemsList = remember(category) {
        if (category == "All") MessagesAndGuidesContent.specialMessages
        else MessagesAndGuidesContent.specialMessages.filter { it.category == category }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "رَسَائِلُ وَتَأَمُّلَاتٌ",
                    style = arabicTextStyle(fontSize = 24.sp, lineHeight = 34.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(language, "Special Messages", "Ujumbe & Nasaha Maalum", "رسائل إسلامية"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = tr(
                        language,
                        "Inspirational reflections (distinct from Quran & Hadith)",
                        "Tafakari na nasaha za Kiislamu za kutia moyo (tofauti na Aya/Hadithi)",
                        "خواطر ورسائل إيمانية ملهمة"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(MessagesAndGuidesContent.messageCategories) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(MessagesAndGuidesContent.messageCategoryLabel(cat, language)) }
                    )
                }
            }
        }

        items(itemsList, key = { it.id }) { msg ->
            val key = "MSG_${msg.id}"
            val saved = bookmarks.any { it.key == key }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IslamicPillBadge(text = MessagesAndGuidesContent.messageCategoryLabel(msg.category, language))
                        Row {
                            IconButton(onClick = {
                                onToggleBookmark(
                                    key, "MESSAGE",
                                    if (language == AppLanguage.KISWAHILI) msg.titleSw else msg.titleEn,
                                    msg.arabicAccent,
                                    if (language == AppLanguage.KISWAHILI) msg.messageSw else msg.messageEn,
                                    msg.referenceNote(language)
                                )
                            }) {
                                Icon(
                                    if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    tr(language, "Bookmark message", "Hifadhi ujumbe", "حفظ"),
                                    tint = if (saved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                CardExporterAndShare.shareText(
                                    context,
                                    if (language == AppLanguage.KISWAHILI) msg.titleSw else msg.titleEn,
                                    "${msg.arabicAccent}\n\n${msg.messageSw}\n\n${msg.messageEn}",
                                    language
                                )
                            }) {
                                Icon(Icons.Outlined.Share, tr(language, "Share message", "Shiriki ujumbe", "مشاركة"))
                            }
                        }
                    }
                    Text(
                        text = msg.arabicAccent,
                        style = arabicTextStyle(fontSize = 24.sp, lineHeight = 38.sp),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) msg.titleSw else msg.titleEn,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (language == AppLanguage.KISWAHILI) msg.messageSw else msg.messageEn,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg.referenceNote(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val isSw = language == AppLanguage.KISWAHILI
                                onOpenInStudio(
                                    StudioDraft(
                                        occasion = if (msg.category == "Friday") "Ijumaa Kareem" else "Dua ya Kila Siku",
                                        recipientCategory = if (isSw) "Familia" else "Family",
                                        title = if (isSw) msg.titleSw else msg.titleEn,
                                        arabicPhrase = msg.arabicAccent,
                                        message = if (isSw) msg.messageSw else msg.messageEn,
                                        style = CardBackgroundStyle.GOLD_DAWN,
                                        animation = GreetingAnimationPreset.GOLDEN_PARTICLES
                                    )
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.width(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(language, "Design Card", "Tengeneza Kadi", "تصميم بطاقة"))
                        }
                    }
                }
            }
        }
    }
}
