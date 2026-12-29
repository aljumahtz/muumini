package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.HadithAndNamesContent
import com.example.data.local.BookmarkEntity
import com.example.data.local.MemorizedNameEntity
import com.example.data.local.TasbihSessionEntity
import com.example.data.model.AppLanguage
import com.example.ui.HadithFeedState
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
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

private data class ToolEntry(val title: String, val subtitle: String, val icon: ImageVector, val route: String)

@Composable
fun ToolsHubScreen(
    language: AppLanguage,
    onNavigate: (String) -> Unit
) {
    val tools = listOf(
        ToolEntry(
            tr(language, "Prayer Times", "Nyakati za Swala", "مواقيت الصلاة"),
            tr(language, "Live AlAdhan API & GPS", "AlAdhan Mubashara & GPS Tanzania", "أوقات الصلاة"),
            Icons.Rounded.Schedule, "prayers"
        ),
        ToolEntry(
            tr(language, "Qibla Compass", "Dira ya Qibla", "اتجاه القبلة"),
            tr(language, "True North device sensor finder", "Sensa halisi za kuelekea Makkah", "اتجاه القبلة"),
            Icons.Rounded.Explore, "qibla"
        ),
        ToolEntry(
            tr(language, "How to Pray", "Namna ya Kuswali", "صفة الصلاة"),
            tr(language, "Step-by-step guide for every prayer", "Hatua kwa hatua kwa kila aina ya swala", "خطوة بخطوة"),
            Icons.Rounded.Mosque, "prayer_guide"
        ),
        ToolEntry(
            tr(language, "Offline Quran Teacher", "Mwalimu wa Qur'ani", "معلم القرآن"),
            tr(language, "Alphabet, Tajweed, Hifdh & Quiz offline", "Herufi, Tajweed, Hifdh na Mtihani offline", "تجويد وحفظ بدون نت"),
            Icons.Rounded.School, "quran_teacher"
        ),
        ToolEntry(
            tr(language, "Zakah Calculator (TZS)", "Hesabu ya Zakah (TZS)", "حاسبة الزكاة"),
            tr(language, "2.5% Nisab in Tanzanian Shillings", "Kiwango cha Nisab kwa Shilingi (TZS)", "حساب النصاب"),
            Icons.Rounded.AccountBalanceWallet, "zakah"
        ),
        ToolEntry(
            tr(language, "Digital Tasbih", "Tasbihi", "التسبيح"),
            tr(language, "Haptic counter & session history", "Kihesabio chenye mtetemo na rekodi", "التسبيح"),
            Icons.Rounded.TouchApp, "tasbih"
        ),
        ToolEntry(
            tr(language, "99 Names of Allah", "Majina 99 ya Allah", "أسماء الله الحسنى"),
            tr(language, "Asma ul Husna with memorization", "Asma ul Husna na maana zake", "أسماء الله"),
            Icons.Rounded.AutoAwesome, "names"
        ),
        ToolEntry(
            tr(language, "Hadith Library", "Maktaba ya Hadithi", "الحديث الشريف"),
            tr(language, "Authentic collections + Live API", "Sahih Bukhari & Muslim + Mubashara", "الأحاديث"),
            Icons.Rounded.MenuBook, "hadith"
        ),
        ToolEntry(
            tr(language, "Special Messages", "Ujumbe & Nasaha", "رسائل إسلامية"),
            tr(language, "Sabr, Shukr, Friday & Eid reflections", "Subira, Shukrani, Ijumaa na Idi", "رسائل"),
            Icons.Rounded.Favorite, "messages"
        ),
        ToolEntry(
            tr(language, "Islamic Audio", "Sauti & Qur'ani", "الصوتيات"),
            tr(language, "114 Surahs & multiple Qaris", "Sura zote 114 na Masheikh mbalimbali", "تلاوات"),
            Icons.Rounded.Headphones, "audio"
        ),
        ToolEntry(
            tr(language, "Hijri Calendar", "Kalenda ya Kiislamu", "التقويم الهجري"),
            tr(language, "BAKWATA & Mufti moon-sighting", "Muandamo wa mwezi Tanzania", "التقويم"),
            Icons.Rounded.CalendarMonth, "calendar"
        ),
        ToolEntry(
            tr(language, "Ramadan Companion", "Mwenzi wa Ramadhani", "رمضان"),
            tr(language, "Fasting tracker, Suhoor & Iftar", "Daku, Futari na rekodi ya saumu", "رمضان"),
            Icons.Rounded.NightlightRound, "ramadan"
        ),
        ToolEntry(
            tr(language, "Hajj & Umrah Guide", "Mwongozo wa Hijja", "الحج والعمرة"),
            tr(language, "Step-by-step rites & supplications", "Hatua kwa hatua za Ibada na Dua", "الحج والعمرة"),
            Icons.Rounded.Mosque, "hajj"
        ),
        ToolEntry(
            tr(language, "Notifications", "Arifa na Vikumbusho", "الإشعارات"),
            tr(language, "Real device prayer & Adhkar alarms", "Kengele halisi za Swala na Adhkar", "التنبيهات"),
            Icons.Rounded.NotificationsActive, "notifications"
        ),
        ToolEntry(
            tr(language, "Settings & Saved", "Mipangilio & Kumbukumbu", "الإعدادات"),
            tr(language, "Language, theme & optional login", "Lugha, mandhari na kuingia (hiari)", "الإعدادات"),
            Icons.Rounded.Settings, "settings"
        ),
        ToolEntry(
            tr(language, "Muumini Plus & Support", "Muumini Plus & Sapoti", "دعم التطبيق"),
            tr(language, "Support, Plus membership & Halal Ads", "M-Pesa, Mixx, Airtel & Uanachama Plus", "الباقات والدعم"),
            Icons.Rounded.Star, "support"
        ),
        ToolEntry(
            tr(language, "Admin Panel", "Jopo la Admin", "لوحة الإدارة"),
            tr(language, "Users, Real GPS, Activities & Revenue", "Watumiaji, GPS Halisi, Shughuli & Mapato", "إدارة التطبيق"),
            Icons.Rounded.AdminPanelSettings, "admin"
        ),
        ToolEntry(
            tr(language, "About Us", "Kuhusu Sisi", "عن التطبيق"),
            tr(language, "aljumahtz • Kahama, Shinyanga • Sunni", "aljumahtz • Kahama, Shinyanga • Sunni", "aljumahtz • أهل السنة"),
            Icons.Rounded.Info, "about"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("tools_hub_screen"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "الأَدَوَاتُ الإِسْلَامِيَّةُ",
                    style = arabicTextStyle(fontSize = 24.sp, lineHeight = 34.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(language, "Islamic Tools", "Zana za Kiislamu", "الأدوات الإسلامية"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = tr(
                        language,
                        "Ahlus Sunnah wal Jama'ah • Tanzania • by aljumahtz",
                        "Ahlus Sunnah wal Jama'ah (Sunni) • Tanzania • aljumahtz",
                        "أهل السنة والجماعة • تطوير aljumahtz"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(tools.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { t ->
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 1.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onNavigate(t.route) }
                            .testTag("tool_card_${t.route}")
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(t.icon, t.title, tint = DeepIslamicGreen, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(t.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                t.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun ZakahScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var nisabStandard by remember { mutableStateOf("SILVER") } // SILVER (595g) or GOLD (85g)
    var silverGramPriceTzs by remember { mutableStateOf("3200") }
    var goldGramPriceTzs by remember { mutableStateOf("230000") }

    var cashAndMobileMoneyTzs by remember { mutableStateOf("") }
    var businessStockTzs by remember { mutableStateOf("") }
    var goldSilverValueTzs by remember { mutableStateOf("") }
    var debtsOwedTzs by remember { mutableStateOf("") }

    fun num(s: String): Double = s.replace(",", "").trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    fun fmtTzs(v: Double): String = "TZS ${NumberFormat.getNumberInstance(Locale.US).format(v.roundToLong())}"

    val nisabThreshold = if (nisabStandard == "GOLD") {
        85.0 * num(goldGramPriceTzs)
    } else {
        595.0 * num(silverGramPriceTzs)
    }
    val grossWealth = num(cashAndMobileMoneyTzs) + num(businessStockTzs) + num(goldSilverValueTzs)
    val netWealth = (grossWealth - num(debtsOwedTzs)).coerceAtLeast(0.0)
    val isWajib = nisabThreshold > 0.0 && netWealth >= nisabThreshold
    val zakahDue = if (isWajib) netWealth * 0.025 else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("zakah_screen")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tr(language, "Zakah Calculator (TZS)", "Hesabu ya Zakah ya Mali (TZS)", "حاسبة الزكاة"),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        tr(language, "2.5% after 1 lunar year (Hawl)", "Kiwango cha 2.5% baada ya Mwaka (Hawl)", "نسبة ٢.٥٪"),
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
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
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        IslamicPillBadge(
                            text = if (isWajib) {
                                tr(language, "Zakah is Wajib (Above Nisab)", "Zakah ni Wajib (Imefikia Nisab)", "تجب الزكاة")
                            } else {
                                tr(language, "Below Nisab Threshold", "Haijafikia Kiwango cha Nisab", "أقل من النصاب")
                            },
                            containerColor = LuminousGold.copy(alpha = 0.22f),
                            contentColor = ChampagneGold
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tr(language, "Estimated Zakah Payable (2.5%)", "Zakah Inayopaswa Kutolewa (2.5%)", "الزكاة المستحقة"),
                            style = MaterialTheme.typography.labelMedium,
                            color = IvoryText.copy(alpha = 0.8f)
                        )
                        Text(
                            text = fmtTzs(zakahDue),
                            fontFamily = PlayfairFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = LuminousGold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${tr(language, "Net Wealth", "Mali Halisi", "صافي المال")}: ${fmtTzs(netWealth)} • ${tr(language, "Nisab", "Kiwango cha Nisab", "النصاب")}: ${fmtTzs(nisabThreshold)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneGold
                        )
                    }
                }
            }

            item {
                Text(tr(language, "Nisab Standard", "Kipimo cha Nisab", "معيار النصاب"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = nisabStandard == "SILVER",
                        onClick = { nisabStandard = "SILVER" },
                        label = { Text(tr(language, "Silver (595g • Shafi'i/Poor-friendly)", "Fedha (Gramu 595 • Tanzania)", "الفضة ٥٩٥غ")) }
                    )
                    FilterChip(
                        selected = nisabStandard == "GOLD",
                        onClick = { nisabStandard = "GOLD" },
                        label = { Text(tr(language, "Gold (85g)", "Dhahabu (Gramu 85)", "الذهب ٨٥غ")) }
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (nisabStandard == "GOLD") {
                    OutlinedTextField(
                        value = goldGramPriceTzs,
                        onValueChange = { goldGramPriceTzs = it },
                        label = { Text(tr(language, "Gold Price per Gram (TZS)", "Bei ya Dhahabu kwa Gramu 1 (TZS)", "سعر غرام الذهب")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    OutlinedTextField(
                        value = silverGramPriceTzs,
                        onValueChange = { silverGramPriceTzs = it },
                        label = { Text(tr(language, "Silver Price per Gram (TZS)", "Bei ya Fedha kwa Gramu 1 (TZS)", "سعر غرام الفضة")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr(language, "Enter Eligible Assets (TZS)", "Weka Thamani ya Mali Zako (TZS)", "الأصول المالية"), style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = cashAndMobileMoneyTzs,
                            onValueChange = { cashAndMobileMoneyTzs = it },
                            label = { Text(tr(language, "Cash, Bank, M-Pesa / Mixx / Airtel Money (TZS)", "Fedha Taslimu, Benki, M-Pesa / Mixx / Airtel Money", "النقد والبنوك")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = businessStockTzs,
                            onValueChange = { businessStockTzs = it },
                            label = { Text(tr(language, "Business Inventory & Goods for Sale (TZS)", "Bidhaa za Biashara / Duka (TZS)", "عروض التجارة")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = goldSilverValueTzs,
                            onValueChange = { goldSilverValueTzs = it },
                            label = { Text(tr(language, "Gold, Silver & Investments (TZS)", "Dhahabu, Fedha na Hisa (TZS)", "الذهب والاستثمارات")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = debtsOwedTzs,
                            onValueChange = { debtsOwedTzs = it },
                            label = { Text(tr(language, "Short-Term Debts Due Now (TZS)", "Madeni ya Muda Mfupi Unayodaiwa (TZS)", "الديون الحالة")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                val summary = if (language == AppLanguage.KISWAHILI) {
                                    "Muhtasari wa Hesabu ya Zakah (Muumini):\n• Mali Halisi: ${fmtTzs(netWealth)}\n• Kiwango cha Nisab: ${fmtTzs(nisabThreshold)}\n• Zakah Inayopaswa (2.5%): ${fmtTzs(zakahDue)}"
                                } else {
                                    "Zakah Calculation Summary (Muumini):\n• Net Wealth: ${fmtTzs(netWealth)}\n• Nisab Threshold: ${fmtTzs(nisabThreshold)}\n• Zakah Due (2.5%): ${fmtTzs(zakahDue)}"
                                }
                                CardExporterAndShare.shareText(context, "Hesabu ya Zakah (TZS)", summary, language)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Outlined.Share, null, tint = LuminousGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(language, "Share Summary", "Shiriki Muhtasari", "مشاركة الملخص"), color = ChampagneGold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TasbihScreen(
    language: AppLanguage,
    sessions: List<TasbihSessionEntity>,
    onBack: () -> Unit,
    onSaveSession: (String, String, Int, Int) -> Unit
) {
    BackHandler(onBack = onBack)
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val presets = remember {
        listOf(
            "SubhanAllah" to "سُبْحَانَ اللَّهِ",
            "Alhamdulillah" to "الْحَمْدُ لِلَّهِ",
            "Allahu Akbar" to "اللَّهُ أَكْبَرُ",
            "Astaghfirullah" to "أَسْتَغْفِرُ اللَّهَ",
            "Salawat" to "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ"
        )
    }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }
    var showResetDialog by remember { mutableStateOf(false) }

    val (label, arabic) = presets[selectedIdx]

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(tr(language, "Save & Reset Tasbih?", "Hifadhi na Anza Upya?", "حفظ وإعادة الضبط؟")) },
            text = {
                Text(
                    tr(
                        language,
                        "Save $count counts of $label to your history and reset the counter to 0.",
                        "Hifadhi idadi ya $count kwa $label kwenye kumbukumbu kisha rudisha 0.",
                        "حفظ $count من $label وإعادة العداد إلى 0."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveSession(label, arabic, count, target)
                    count = 0
                    showResetDialog = false
                    Toast.makeText(context, tr(language, "Session saved", "Imehifadhiwa", "تم الحفظ"), Toast.LENGTH_SHORT).show()
                }) { Text(tr(language, "Save & Reset", "Hifadhi & Rudisha", "حفظ")) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(tr(language, "Cancel", "Ghairi", "إلغاء")) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("tasbih_screen")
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
                Text(
                    tr(language, "Digital Tasbih", "Tasbihi ya Kidijitali", "المسبحة الإلكترونية"),
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { if (count > 0) showResetDialog = true }) {
                    Icon(Icons.Rounded.Refresh, tr(language, "Save and Reset", "Hifadhi na Anza Upya", "إعادة"), tint = LuminousGold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(presets.size) { idx ->
                        FilterChip(
                            selected = selectedIdx == idx,
                            onClick = { selectedIdx = idx; count = 0 },
                            label = { Text(presets[idx].first) }
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(33, 99, 100).forEach { t ->
                        FilterChip(
                            selected = target == t,
                            onClick = { target = t },
                            label = { Text("${tr(language, "Target", "Lengo", "الهدف")} $t") }
                        )
                    }
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = arabic,
                        style = arabicTextStyle(fontSize = 34.sp, lineHeight = 52.sp),
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    val progress = (count.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(230.dp)
                            .clip(CircleShape)
                            .clickable {
                                count += 1
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (count == target) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSaveSession(label, arabic, count, target)
                                    Toast.makeText(
                                        context,
                                        tr(language, "Completed $target $label!", "Umemaliza $target za $label!", "اكتمل $target"),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                            .testTag("tasbih_tap_button")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(color = DeepIslamicGreen)
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.2f),
                                radius = size.minDimension / 2f - 14f,
                                style = Stroke(width = 16f)
                            )
                            drawArc(
                                color = LuminousGold,
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                style = Stroke(width = 16f, cap = StrokeCap.Round),
                                topLeft = androidx.compose.ui.geometry.Offset(14f, 14f),
                                size = androidx.compose.ui.geometry.Size(size.width - 28f, size.height - 28f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$count",
                                fontFamily = PlayfairFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 56.sp,
                                color = ChampagneGold
                            )
                            Text(
                                tr(language, "of $target • Tap", "kati ya $target • Gusa", "من $target"),
                                style = MaterialTheme.typography.labelMedium,
                                color = IvoryText.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
            if (sessions.isNotEmpty()) {
                item {
                    Text(
                        tr(language, "Recent Sessions", "Rekodi za Hivi Karibuni", "السجلات"),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                items(sessions.take(10), key = { it.id }) { s ->
                    val dateStr = remember(s.completedAt) {
                        SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(s.completedAt))
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(s.dhikrLabel, style = MaterialTheme.typography.titleSmall)
                                Text(dateStr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IslamicPillBadge(text = "${s.count} / ${s.target}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NamesOfAllahScreen(
    language: AppLanguage,
    memorized: List<MemorizedNameEntity>,
    onBack: () -> Unit,
    onToggleMemorized: (Int, Boolean) -> Unit
) {
    BackHandler(onBack = onBack)
    var search by remember { mutableStateOf("") }
    val memorizedSet = remember(memorized) { memorized.map { it.nameNumber }.toSet() }
    val filtered = remember(search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) HadithAndNamesContent.all99Names
        else HadithAndNamesContent.all99Names.filter {
            it.transliteration.lowercase().contains(q) ||
                it.meaningEn.lowercase().contains(q) ||
                it.meaningSw.lowercase().contains(q) ||
                it.arabic.contains(q) ||
                it.number.toString() == q
        }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        tr(language, "99 Names of Allah", "Majina 99 ya Mwenyezi Mungu", "أسماء الله الحسنى"),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        "Asma ul Husna • ${memorizedSet.size}/99 ${tr(language, "memorized", "yamehifadhiwa", "محفوظة")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LinearProgressIndicator(
                    progress = { memorizedSet.size / 99f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = AntiqueGold
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(tr(language, "Search name or meaning...", "Tafuta jina au maana...", "ابحث...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(filtered, key = { it.number }) { item ->
                val isMem = item.number in memorizedSet
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isMem) AntiqueGold else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${item.number}", style = MaterialTheme.typography.labelLarge, color = DeepIslamicGreen)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.transliteration, style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (language == AppLanguage.KISWAHILI) item.meaningSw else item.meaningEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                if (language == AppLanguage.KISWAHILI) item.explanationSw else item.explanationEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = item.arabic,
                            style = arabicTextStyle(fontSize = 24.sp, lineHeight = 34.sp),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { onToggleMemorized(item.number, isMem) }) {
                            Icon(
                                if (isMem) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                tr(language, "Mark memorized", "Weka alama umehifadhi", "حفظ"),
                                tint = if (isMem) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HadithLibraryScreen(
    language: AppLanguage,
    bookmarks: List<BookmarkEntity>,
    hadithFeedState: HadithFeedState,
    onBack: () -> Unit,
    onToggleBookmark: (String, String, String, String, String, String) -> Unit,
    onLoadMoreLiveHadiths: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedCollection by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val list = remember(hadithFeedState.items, selectedCollection, search) {
        hadithFeedState.items.filter { h ->
            val colOk = selectedCollection == "All" || h.collection == selectedCollection
            val q = search.trim().lowercase()
            val qOk = q.isEmpty() || h.english.lowercase().contains(q) || h.swahili.lowercase().contains(q) || h.topic.lowercase().contains(q)
            colOk && qOk
        }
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
                Column {
                    Text(tr(language, "Hadith Library", "Maktaba ya Hadithi", "مكتبة الحديث"), style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text(
                        tr(language, "Authentic collections • Live API sync", "Vitabu sahihi vya Sunnah • Pakua mubashara", "أحاديث صحيحة"),
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(tr(language, "Search topic or text...", "Tafuta mada au neno...", "ابحث...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HadithAndNamesContent.collections) { col ->
                        FilterChip(
                            selected = selectedCollection == col,
                            onClick = { selectedCollection = col },
                            label = { Text(HadithAndNamesContent.collectionLabel(col, language)) }
                        )
                    }
                }
            }

            items(list, key = { it.id }) { h ->
                val key = "HADITH_${h.id}"
                val saved = bookmarks.any { it.key == key }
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
                                text = "${h.collection} • ${h.authenticity}",
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Row {
                                IconButton(onClick = {
                                    onToggleBookmark(
                                        key, "HADITH", h.collection, h.arabic,
                                        if (language == AppLanguage.KISWAHILI) h.swahili else h.english,
                                        "${h.collection} ${h.number}"
                                    )
                                }) {
                                    Icon(
                                        if (saved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                        tr(language, "Bookmark Hadith", "Hifadhi Hadithi", "حفظ"),
                                        tint = if (saved) AntiqueGold else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = {
                                    CardExporterAndShare.shareText(
                                        context, h.collection,
                                        "${h.arabic}\n\n${h.swahili}\n${h.english}\n(${h.collection}, ${h.number})",
                                        language
                                    )
                                }) {
                                    Icon(Icons.Outlined.Share, tr(language, "Share Hadith", "Shiriki Hadithi", "مشاركة"))
                                }
                            }
                        }
                        Text(
                            text = h.arabic,
                            style = arabicTextStyle(fontSize = 23.sp, lineHeight = 40.sp),
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        if (language == AppLanguage.KISWAHILI) {
                            Text(h.swahili, style = MaterialTheme.typography.bodyLarge)
                            if (h.english != h.swahili) {
                                Spacer(Modifier.height(4.dp))
                                Text(h.english, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            Text(h.english, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(4.dp))
                            Text(h.swahili, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("${h.book} • ${h.number}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Live Hadith Fetch Buttons (Sahih al-Bukhari & Sahih Muslim)
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            tr(language, "Load Live Authentic Hadiths", "Pakua Hadithi Zaidi Mubashara (API)", "تحميل أحاديث إضافية"),
                            style = MaterialTheme.typography.titleSmall
                        )
                        hadithFeedState.errorMessage?.let { err ->
                            Text(err, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onLoadMoreLiveHadiths("bukhari") },
                                enabled = !hadithFeedState.isLoadingMore,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (hadithFeedState.isLoadingMore) {
                                    CircularProgressIndicator(color = LuminousGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                                } else {
                                    Icon(Icons.Rounded.CloudDownload, null, tint = LuminousGold, modifier = Modifier.size(16.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Text("Bukhari", color = ChampagneGold)
                            }
                            OutlinedButton(
                                onClick = { onLoadMoreLiveHadiths("muslim") },
                                enabled = !hadithFeedState.isLoadingMore,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Muslim")
                            }
                        }
                    }
                }
            }
        }
    }
}
