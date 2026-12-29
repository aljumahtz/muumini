package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.DuasContent
import com.example.data.local.BookmarkEntity
import com.example.data.model.AppLanguage
import com.example.data.model.DuaSourceType
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.arabicTextStyle
import com.example.utils.CardExporterAndShare

@Composable
fun DuasScreen(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val filtered = remember(selectedCategory, searchQuery) {
        DuasContent.allDuas.filter { d ->
            val catOk = selectedCategory == "All" || d.category == selectedCategory
            val q = searchQuery.trim().lowercase()
            val qOk = q.isEmpty() ||
                d.titleEn.lowercase().contains(q) ||
                d.titleSw.lowercase().contains(q) ||
                d.english.lowercase().contains(q) ||
                d.swahili.lowercase().contains(q) ||
                d.arabic.contains(q)
            catOk && qOk
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("duas_screen"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "الأَدْعِيَةُ وَالأَذْكَارُ",
                    style = arabicTextStyle(fontSize = 26.sp, lineHeight = 36.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(language, "Duas & Adhkar", "Dua na Adhkar", "الأدعية والأذكار"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = tr(
                        language,
                        "Verified Quranic & Authentic Prophetic supplications with sources",
                        "Dua za Qur'ani na Sunnah sahihi zenye marejeo na maelezo",
                        "أدعية قرآنية ونبوية صحيحة مع المصادر"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(tr(language, "Search Duas...", "Tafuta Dua...", "ابحث عن دعاء...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(DuasContent.categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(DuasContent.categoryLabel(cat, language)) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { dua ->
            val key = "DUA_${dua.id}"
            val saved = bookmarks.any { it.key == key }
            val badgeBg = when (dua.sourceType) {
                DuaSourceType.QURANIC -> MaterialTheme.colorScheme.primaryContainer
                DuaSourceType.PROPHETIC -> MaterialTheme.colorScheme.secondaryContainer
                DuaSourceType.APPROVED -> MaterialTheme.colorScheme.tertiaryContainer
            }
            val badgeFg = when (dua.sourceType) {
                DuaSourceType.QURANIC -> DeepIslamicGreen
                DuaSourceType.PROPHETIC -> MaterialTheme.colorScheme.onSecondaryContainer
                DuaSourceType.APPROVED -> MaterialTheme.colorScheme.onTertiaryContainer
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IslamicPillBadge(
                            text = when (language) {
                                AppLanguage.ENGLISH -> dua.sourceType.labelEn
                                AppLanguage.KISWAHILI -> dua.sourceType.labelSw
                                AppLanguage.ARABIC -> dua.sourceType.labelAr
                            },
                            containerColor = badgeBg,
                            contentColor = badgeFg,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Row {
                            IconButton(onClick = {
                                onToggleBookmark(
                                    key, "DUA",
                                    if (language == AppLanguage.KISWAHILI) dua.titleSw else dua.titleEn,
                                    dua.arabic,
                                    if (language == AppLanguage.KISWAHILI) dua.swahili else dua.english,
                                    dua.sourceReference
                                )
                            }) {
                                Icon(
                                    if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                    tr(language, "Bookmark Dua", "Hifadhi Dua", "حفظ"),
                                    tint = if (saved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                CardExporterAndShare.copyToClipboard(
                                    context, dua.titleSw,
                                    "${dua.arabic}\n\n${dua.transliteration}\n\n${dua.swahili}\n${dua.english}\n(${dua.sourceReference})"
                                )
                                Toast.makeText(context, tr(language, "Dua copied", "Dua imenakiliwa", "تم النسخ"), Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Outlined.ContentCopy, tr(language, "Copy Dua", "Nakili Dua", "نسخ"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                CardExporterAndShare.shareText(
                                    context,
                                    if (language == AppLanguage.KISWAHILI) dua.titleSw else dua.titleEn,
                                    "${dua.arabic}\n\n${dua.transliteration}\n\n${dua.swahili}\n${dua.english}\n(${dua.sourceReference})",
                                    language
                                )
                            }) {
                                Icon(Icons.Outlined.Share, tr(language, "Share Dua", "Shiriki Dua", "مشاركة"), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Text(
                        text = when (language) {
                            AppLanguage.ENGLISH -> dua.titleEn
                            AppLanguage.KISWAHILI -> dua.titleSw
                            AppLanguage.ARABIC -> dua.titleAr
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = dua.arabic,
                        style = arabicTextStyle(fontSize = 24.sp, lineHeight = 42.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = dua.transliteration,
                        style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                    if (language == AppLanguage.KISWAHILI) {
                        Text(
                            text = dua.swahili,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dua.english,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = dua.english,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dua.swahili,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "${dua.sourceReference} • ${dua.explanation(language)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
