package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.local.SavedGreetingEntity
import com.example.data.local.UserSettings
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.GreetingAnimationPreset
import com.example.ui.AiGreetingUiState
import com.example.ui.StudioDraft
import com.example.ui.components.AnimatedGreetingPreviewCard
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.utils.CardExporterAndShare

@Composable
fun GreetingStudioScreen(
    settings: UserSettings,
    draft: StudioDraft?,
    aiState: AiGreetingUiState,
    onBack: () -> Unit,
    onGenerateAi: (
        occasion: String,
        recipient: String,
        recipientName: String,
        senderName: String,
        language: AppLanguage,
        tone: String,
        length: String,
        extraDetails: String
    ) -> Unit,
    onResetAiState: () -> Unit,
    onSaveGreeting: (SavedGreetingEntity) -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val uiLang = settings.language

    var occasion by remember { mutableStateOf(draft?.occasion ?: "Idi el Fitr") }
    var recipientCategory by remember { mutableStateOf(draft?.recipientCategory ?: "Familia") }
    var recipientName by remember { mutableStateOf("") }
    var senderName by remember { mutableStateOf("") }
    var title by remember {
        mutableStateOf(
            draft?.title ?: tr(uiLang, "Eid Mubarak", "Idi el Fitr Njema", "عيد مبارك")
        )
    }
    var arabicPhrase by remember { mutableStateOf(draft?.arabicPhrase ?: "عِيدٌ مُبَارَكٌ") }
    var message by remember {
        mutableStateOf(
            draft?.message ?: tr(
                uiLang,
                "May Allah accept your good deeds, illuminate your home with peace, and bless your family with enduring joy and barakah.",
                "Mwenyezi Mungu akubali ibada na matendo mema, aijaze nyumba yenu amani, na aibariki familia yenu kwa furaha na kheri nyingi.",
                "تقبل الله منا ومنكم صالح الأعمال وأدام عليكم الفرح والبركة."
            )
        )
    }
    var cardLang by remember { mutableStateOf(settings.language) }
    var bgStyle by remember { mutableStateOf(draft?.style ?: CardBackgroundStyle.EMERALD_LANTERNS) }
    var animPreset by remember { mutableStateOf(draft?.animation ?: GreetingAnimationPreset.LANTERN_GLOW) }
    var tone by remember { mutableStateOf("Upole na Upendo") }
    var length by remember { mutableStateOf("Wastani (Sentensi 2-3)") }
    var extraDetails by remember { mutableStateOf("") }
    var isAiGenerated by remember { mutableStateOf(false) }
    var sourceNote by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf<Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        photoUri = uri
    }

    LaunchedEffect(aiState) {
        if (aiState is AiGreetingUiState.Success) {
            title = aiState.result.title
            arabicPhrase = aiState.result.arabicPhrase
            message = aiState.result.message
            isAiGenerated = true
            sourceNote = aiState.result.sourceNote
            onResetAiState()
            Toast.makeText(
                context,
                tr(uiLang, "AI greeting crafted!", "Ujumbe wa kadi umeandaliwa!", "تم إنشاء البطاقة"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val toneOptions = remember(uiLang) {
        if (uiLang == AppLanguage.KISWAHILI) {
            listOf("Upole na Upendo", "Rasmi na Heshima", "Ushairi Mfupi", "Furaha ya Familia")
        } else {
            listOf("Warm & Heartfelt", "Formal & Respectful", "Short & Poetic", "Joyful Family")
        }
    }
    val lengthOptions = remember(uiLang) {
        if (uiLang == AppLanguage.KISWAHILI) {
            listOf("Fupi (Sentensi 1-2)", "Wastani (Sentensi 2-3)", "Ndefu (Ujumbe Kamili)")
        } else {
            listOf("Short (1-2 sentences)", "Medium (2-3 sentences)", "Full Blessing")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("greeting_studio_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, tr(uiLang, "Back", "Rudi", "رجوع"), tint = ChampagneGold)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(uiLang, "Animated Greeting Studio", "Studio ya Kadi za Salamu", "استوديو البطاقات"),
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryText
                    )
                    Text(
                        text = tr(uiLang, "Live animation • AI-assisted • PNG export", "Mwendo mubashara • AI • PNG ya ubora wa juu", "تحريك مباشر • تصدير PNG"),
                        style = MaterialTheme.typography.labelSmall,
                        color = ChampagneGold.copy(alpha = 0.85f)
                    )
                }
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, tr(uiLang, "Add photo", "Ongeza picha", "إضافة صورة"), tint = LuminousGold)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Animated Greeting Card Preview
            item {
                AnimatedGreetingPreviewCard(
                    occasion = occasion,
                    title = title,
                    arabicPhrase = arabicPhrase,
                    message = message,
                    recipientName = recipientName,
                    senderName = senderName,
                    style = bgStyle,
                    animationPreset = animPreset,
                    animationQuality = settings.animationQuality,
                    photoUri = photoUri,
                    language = cardLang
                )
            }

            // Action Buttons: Save Offline, Save PNG to Gallery, Export & Share
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val savedPhotoPath = photoUri?.let {
                                    CardExporterAndShare.copyPhotoToLocalStorage(context, it)
                                } ?: ""
                                onSaveGreeting(
                                    SavedGreetingEntity(
                                        occasion = occasion,
                                        recipientCategory = recipientCategory,
                                        recipientName = recipientName,
                                        senderName = senderName,
                                        title = title,
                                        arabicPhrase = arabicPhrase,
                                        message = message,
                                        languageCode = cardLang.code,
                                        backgroundStyle = bgStyle.name,
                                        animationPreset = animPreset.name,
                                        photoPath = savedPhotoPath,
                                        isAiGenerated = isAiGenerated,
                                        sourceNote = sourceNote
                                    )
                                )
                                Toast.makeText(
                                    context,
                                    tr(uiLang, "Saved offline to Wishes", "Kadi imehifadhiwa kwenye Salamu", "تم الحفظ"),
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_save_button")
                        ) {
                            Icon(Icons.Rounded.BookmarkAdd, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr(uiLang, "Save Card", "Hifadhi Kadi", "حفظ"))
                        }
                        OutlinedButton(
                            onClick = {
                                val ok = CardExporterAndShare.saveGreetingCardToGallery(
                                    context = context,
                                    title = title,
                                    arabicPhrase = arabicPhrase,
                                    message = message,
                                    recipientName = recipientName,
                                    senderName = senderName,
                                    occasion = occasion,
                                    style = bgStyle,
                                    photoUri = photoUri,
                                    language = cardLang
                                )
                                Toast.makeText(
                                    context,
                                    if (ok) tr(uiLang, "Saved PNG to Pictures/Muumini", "PNG imehifadhiwa kwenye Galari!", "تم الحفظ في المعرض")
                                    else tr(uiLang, "Could not save PNG", "Imeshindikana kuhifadhi PNG", "فشل الحفظ"),
                                    Toast.LENGTH_LONG
                                ).show()
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("studio_save_gallery_button")
                        ) {
                            Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(tr(uiLang, "Save Gallery", "Hifadhi Galari", "حفظ صورة"))
                        }
                    }
                    Button(
                        onClick = {
                            runCatching {
                                CardExporterAndShare.exportAndShareGreetingCard(
                                    context = context,
                                    title = title,
                                    arabicPhrase = arabicPhrase,
                                    message = message,
                                    recipientName = recipientName,
                                    senderName = senderName,
                                    occasion = occasion,
                                    style = bgStyle,
                                    photoUri = photoUri,
                                    language = cardLang
                                )
                            }.onFailure {
                                Toast.makeText(context, "${it.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_export_button")
                    ) {
                        Icon(Icons.Rounded.Share, null, tint = LuminousGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr(uiLang, "Export & Share PNG", "Tuma / Shiriki PNG (WhatsApp)", "تصدير ومشاركة PNG"), color = ChampagneGold)
                    }
                }
            }

            // AI-Assisted Greeting Generator Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = DeepIslamicGreen)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr(uiLang, "AI-Assisted Greeting Writer", "Mwandishi wa Salamu wa AI", "كاتب البطاقات الذكي"),
                                style = MaterialTheme.typography.titleMedium,
                                color = DeepIslamicGreen
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tr(
                                uiLang,
                                "Crafts personalized wishes in Kiswahili, English, or Arabic. Never invents Quran verses or Hadith.",
                                "Huandaa salamu za heshima kwa Kiswahili fasaha, Kiingereza, au Kiarabu. Haibuni Aya wala Hadithi.",
                                "يصمم تهاني باللغات السواحيلية والإنجليزية والعربية."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(toneOptions) { t ->
                                FilterChip(selected = tone == t, onClick = { tone = t }, label = { Text(t) })
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(lengthOptions) { len ->
                                FilterChip(selected = length == len, onClick = { length = len }, label = { Text(len) })
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = extraDetails,
                            onValueChange = { extraDetails = it },
                            label = { Text(tr(uiLang, "Optional personal detail (e.g., for parents in Zanzibar)", "Maelezo ya ziada (mf. kwa wazazi Zanzibar)", "تفاصيل إضافية")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        if (aiState is AiGreetingUiState.Error) {
                            Text(
                                text = aiState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        Button(
                            onClick = {
                                onGenerateAi(
                                    occasion, recipientCategory, recipientName, senderName,
                                    cardLang, tone, length, extraDetails
                                )
                            },
                            enabled = aiState !is AiGreetingUiState.Loading,
                            colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("studio_ai_generate_button")
                        ) {
                            if (aiState is AiGreetingUiState.Loading) {
                                CircularProgressIndicator(
                                    color = LuminousGold,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(tr(uiLang, "Crafting personalized wish...", "Inaandaa salamu...", "جاري الكتابة..."), color = ChampagneGold)
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, null, tint = LuminousGold)
                                Spacer(Modifier.width(8.dp))
                                Text(tr(uiLang, "Generate With AI", "Andika kwa AI", "إنشاء بالذكاء الاصطناعي"), color = ChampagneGold)
                            }
                        }
                    }
                }
            }

            // Occasion Selector
            item {
                Text(tr(uiLang, "Occasion", "Tukio / Sikukuu", "المناسبة"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MessagesAndGuidesContent.occasionOptions) { occ ->
                        FilterChip(selected = occasion == occ, onClick = { occasion = occ }, label = { Text(occ) })
                    }
                }
            }

            // Background & Animation Selectors
            item {
                Text(tr(uiLang, "Background Theme", "Mandhari ya Kadi", "الخلفية"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CardBackgroundStyle.entries) { style ->
                        FilterChip(selected = bgStyle == style, onClick = { bgStyle = style }, label = { Text(style.label(uiLang)) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(tr(uiLang, "Motion Effect", "Mwendo wa Picha", "التحريك"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GreetingAnimationPreset.entries) { preset ->
                        FilterChip(selected = animPreset == preset, onClick = { animPreset = preset }, label = { Text(preset.label(uiLang)) })
                    }
                }
            }

            // Language & Recipient Selector
            item {
                Text(tr(uiLang, "Card Language", "Lugha ya Kadi", "لغة البطاقة"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { l ->
                        FilterChip(selected = cardLang == l, onClick = { cardLang = l }, label = { Text(l.nativeLabel) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(tr(uiLang, "Recipient", "Mpokeaji", "المستلم"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MessagesAndGuidesContent.recipientOptions) { rec ->
                        FilterChip(selected = recipientCategory == rec, onClick = { recipientCategory = rec }, label = { Text(rec) })
                    }
                }
            }

            // Text Customization Fields
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it },
                            label = { Text(tr(uiLang, "Recipient Name", "Jina la Mpokeaji", "اسم المستلم")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = senderName,
                            onValueChange = { senderName = it },
                            label = { Text(tr(uiLang, "Sender Name", "Jina la Mtumaji", "اسم المرسل")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = arabicPhrase,
                        onValueChange = { arabicPhrase = it },
                        label = { Text(tr(uiLang, "Arabic Greeting Line", "Mstari wa Kiarabu", "عبارة الترحيب العربية")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(tr(uiLang, "Headline", "Kichwa cha Kadi", "العنوان")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it; isAiGenerated = false },
                        label = { Text(tr(uiLang, "Custom Message", "Ujumbe wa Kadi", "نص الرسالة")) },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (sourceNote.isNotBlank()) {
                        Text(
                            text = sourceNote,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
