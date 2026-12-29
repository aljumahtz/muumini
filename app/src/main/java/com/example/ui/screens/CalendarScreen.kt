package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.UserSettings
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.GreetingAnimationPreset
import com.example.data.model.HijriDate
import com.example.data.model.IslamicEventItem
import com.example.ui.LiveDataStatus
import com.example.ui.StudioDraft
import com.example.ui.components.IslamicPillBadge
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.arabicTextStyle

@Composable
fun CalendarScreen(
    settings: UserSettings,
    hijriToday: HijriDate,
    upcomingEvents: List<IslamicEventItem>,
    liveStatus: LiveDataStatus,
    onAdjustHijriOffset: (Int) -> Unit,
    onToggleMawlid: (Boolean) -> Unit,
    onDesignOccasionCard: (StudioDraft) -> Unit
) {
    val lang = settings.language

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("calendar_screen"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "التَّقْوِيمُ الهِجْرِيُّ",
                    style = arabicTextStyle(fontSize = 24.sp, lineHeight = 34.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(lang, "Islamic Calendar", "Kalenda ya Kiislamu (Tanzania)", "التقويم الهجري"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Current Hijri Date & Tanzania Moon-Sighting Adjustment Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    IslamicPillBadge(
                        text = if (liveStatus.isLivePrayerApi) {
                            tr(lang, "Tanzania • Live Hijri & BAKWATA Offset", "Tanzania • Tarehe Mubashara (AlAdhan)", "تاريخ مباشر")
                        } else {
                            tr(lang, "Tanzania • Astronomical Calculation", "Tanzania • Hesabu ya Kifalaki", "حساب فلكي")
                        },
                        containerColor = LuminousGold.copy(alpha = 0.2f),
                        contentColor = ChampagneGold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = hijriToday.format(lang),
                        fontFamily = PlayfairFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = IvoryText
                    )
                    Text(
                        text = "${hijriToday.monthNameAr} • ${tr(lang, "Month", "Mwezi wa", "الشهر")} ${hijriToday.month} / 12",
                        style = arabicTextStyle(fontSize = 20.sp, lineHeight = 30.sp),
                        color = LuminousGold
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tr(
                            lang,
                            "Eid and Ramadan dates follow official moon-sighting announcements by BAKWATA and the Office of the Mufti of Zanzibar. Adjust day offset below to match.",
                            "Tarehe za Ramadhani na Sikukuu za Idi zinafuata muandamo wa mwezi unaotangazwa na BAKWATA pamoja na Ofisi ya Mufti wa Zanzibar. Rekebisha tofauti ya siku hapa chini.",
                            "تعتمد الأعياد على رؤية الهلال المحلية."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = IvoryText.copy(alpha = 0.85f)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(lang, "Moon-Sighting Offset", "Marekebisho ya Mwezi (BAKWATA)", "تعديل رؤية الهلال"),
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampagneGold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onAdjustHijriOffset(settings.hijriOffsetDays - 1) }) {
                                Icon(Icons.Rounded.Remove, tr(lang, "Decrease Hijri day", "Punguza siku", "إنقاص"), tint = LuminousGold)
                            }
                            Text(
                                text = "${if (settings.hijriOffsetDays > 0) "+" else ""}${settings.hijriOffsetDays} ${tr(lang, "d", "siku", "ي")}",
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryText
                            )
                            IconButton(onClick = { onAdjustHijriOffset(settings.hijriOffsetDays + 1) }) {
                                Icon(Icons.Rounded.Add, tr(lang, "Increase Hijri day", "Ongeza siku", "زيادة"), tint = LuminousGold)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr(lang, "Show Mawlid an-Nabi", "Onyesha Maulid ya Mtume ﷺ", "إظهار المولد النبوي"),
                            style = MaterialTheme.typography.bodySmall,
                            color = IvoryText.copy(alpha = 0.9f)
                        )
                        Switch(checked = settings.showMawlidEvent, onCheckedChange = onToggleMawlid)
                    }
                }
            }
        }

        item {
            Text(
                text = tr(lang, "Upcoming Islamic Occasions", "Matukio Makuu ya Kiislamu", "المناسبات القادمة"),
                style = MaterialTheme.typography.headlineMedium
            )
        }

        items(upcomingEvents, key = { it.id }) { event ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${event.daysAway}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DeepIslamicGreen
                                )
                                Text(
                                    text = tr(lang, "days", "siku", "يوم"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DeepIslamicGreen
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = event.titleAr,
                                style = arabicTextStyle(fontSize = 18.sp, lineHeight = 26.sp),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(text = event.title(lang), style = MaterialTheme.typography.titleMedium)
                            if (event.gregorianDateLabel.isNotBlank()) {
                                Text(
                                    text = "${tr(lang, "Approx. Date", "Tarehe (Kadirio)", "التاريخ")}: ${event.gregorianDateLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = event.description(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = event.statusNote(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = {
                                val isSw = lang == AppLanguage.KISWAHILI
                                onDesignOccasionCard(
                                    StudioDraft(
                                        occasion = event.recommendedOccasion,
                                        recipientCategory = if (isSw) "Familia" else "Family",
                                        title = if (isSw) event.titleSw else event.titleEn,
                                        arabicPhrase = event.titleAr,
                                        message = if (isSw) {
                                            "Tunakutakia wewe na familia yako baraka, amani na furaha tele katika siku ya ${event.titleSw}."
                                        } else {
                                            "Wishing you and your family blessings, peace, and joy on ${event.titleEn}."
                                        },
                                        style = CardBackgroundStyle.EMERALD_LANTERNS,
                                        animation = GreetingAnimationPreset.CRESCENT_STARLIGHT
                                    )
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr(lang, "Create Wish", "Tengeneza Kadi", "تصميم بطاقة"))
                        }
                    }
                }
            }
        }
    }
}
