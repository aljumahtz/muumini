package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.ui.components.IslamicPillBadge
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
fun AboutUsScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val devHandle = "aljumahtz"
    val devPhone = "+255615194859"
    val devEmail = "aljumahtz@gmail.com"
    val devLocation = "Kahama, Shinyanga, Tanzania"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("about_us_screen")
    ) {
        Surface(color = DeepIslamicGreen, shadowElevation = 4.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("about_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr(language, "Back", "Rudi", "رجوع"),
                        tint = ChampagneGold
                    )
                }
                Text(
                    text = tr(language, "About Us & Contact", "Kuhusu Sisi & Mawasiliano", "عن التطبيق والتواصل"),
                    style = MaterialTheme.typography.titleMedium,
                    color = IvoryText
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Brand Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(DeepIslamicGreen, EmeraldPrimary)))
                        .padding(20.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(LuminousGold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mosque,
                                contentDescription = "Muumini",
                                tint = LuminousGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "مُؤْمِنٌ",
                            style = arabicTextStyle(fontSize = 28.sp, lineHeight = 40.sp),
                            color = LuminousGold
                        )
                        Text(
                            text = "Muumini",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tr(
                                language,
                                "Islamic Companion for Tanzania • Ahlus Sunnah wal Jama'ah",
                                "Msaidizi wa Kiislamu Tanzania • Ahlus Sunnah wal Jama'ah",
                                "رفيق المسلم • أهل السنة والجماعة"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = ChampagneGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        IslamicPillBadge(
                            text = tr(
                                language,
                                "Developed by $devHandle • $devLocation",
                                "Imetengenezwa na $devHandle • $devLocation",
                                "تطوير $devHandle • كاهاما، تنزانيا"
                            ),
                            containerColor = LuminousGold.copy(alpha = 0.2f),
                            contentColor = IvoryText
                        )
                    }
                }
            }

            // Ahlus Sunnah wal Jama'ah Statement
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.2.dp, AntiqueGold.copy(alpha = 0.55f)),
                    modifier = Modifier.testTag("about_sunni_methodology_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = DeepIslamicGreen,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr(
                                    language,
                                    "Ahlus Sunnah wal Jama'ah (Sunni)",
                                    "Misingi ya Ahlus Sunnah wal Jama'ah (Sunni)",
                                    "منهج أهل السنة والجماعة"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DeepIslamicGreen
                            )
                        }
                        Text(
                            text = tr(
                                language,
                                "Muumini adheres strictly to the Noble Qur'an and authentic Prophetic Sunnah in accordance with Ahlus Sunnah wal Jama'ah (Sunni) scholarship. Prayer guides, Hadith citations, Duas, Tajweed lessons, and Tanzanian Islamic calendar guidance respect recognized Sunni jurisprudence (Shafi'i widely practiced in Tanzania & East Africa, alongside Hanafi, Maliki, and Hanbali Sunni consensus).",
                                "Programu ya Muumini inafuata kikamilifu Qur'ani Tukufu na Sunnah sahihi za Mtume Muhammad (ﷺ) kwa misingi ya Ahlus Sunnah wal Jama'ah (Sunni). Mafunzo yote ya Swala, Hadithi za Sahih al-Bukhari na Muslim, Dua, Tajweed, na kalenda ya Hijri yanaheshimu madhehebu sahihi ya Sunni (hasa Shafi'i inayotumika sana Tanzania, pamoja na Hanafi, Maliki na Hanbali).",
                                "يلتزم تطبيق مؤمن بالقرآن الكريم والسنة النبوية الصحيحة على منهج أهل السنة والجماعة ومذاهب أهل السنة المعتبرة."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Developer & Contact Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.testTag("about_developer_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = tr(language, "Developer & Contact", "Mtengenezaji & Mawasiliano", "المطور وبيانات التواصل"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepIslamicGreen
                        )

                        AboutInfoRow(
                            icon = Icons.Rounded.Person,
                            label = tr(language, "Developer", "Mtengenezaji", "المطور"),
                            value = devHandle
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        AboutInfoRow(
                            icon = Icons.Rounded.LocationOn,
                            label = tr(language, "Origin / Location", "Mahali / Eneo", "الموقع"),
                            value = devLocation
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Phone + Actions
                        AboutInfoRow(
                            icon = Icons.Rounded.Call,
                            label = tr(language, "Phone / WhatsApp", "Simu / WhatsApp", "الهاتف / واتساب"),
                            value = devPhone,
                            trailingAction = {
                                IconButton(
                                    onClick = {
                                        CardExporterAndShare.copyToClipboard(context, "Phone", devPhone)
                                        Toast.makeText(
                                            context,
                                            tr(language, "Phone number copied", "Namba ya simu imenakiliwa", "تم نسخ الرقم"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.testTag("about_copy_phone_btn")
                                ) {
                                    Icon(
                                        Icons.Outlined.ContentCopy,
                                        tr(language, "Copy phone", "Nakili namba", "نسخ الرقم"),
                                        tint = DeepIslamicGreen
                                    )
                                }
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$devPhone"))
                                    runCatching { context.startActivity(dialIntent) }
                                        .onFailure {
                                            Toast.makeText(context, devPhone, Toast.LENGTH_SHORT).show()
                                        }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepIslamicGreen),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("about_call_btn")
                            ) {
                                Icon(Icons.Rounded.Call, null, tint = LuminousGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr(language, "Call", "Piga Simu", "اتصال"), color = IvoryText)
                            }
                            OutlinedButton(
                                onClick = {
                                    val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/255615194859"))
                                    runCatching { context.startActivity(waIntent) }
                                        .onFailure {
                                            CardExporterAndShare.copyToClipboard(context, "WhatsApp", devPhone)
                                            Toast.makeText(
                                                context,
                                                tr(language, "WhatsApp link unavailable; number copied", "WhatsApp haikufunguka; namba imenakiliwa", "تم نسخ الرقم"),
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("about_whatsapp_btn")
                            ) {
                                Icon(Icons.Rounded.Chat, null, tint = DeepIslamicGreen, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("WhatsApp", color = DeepIslamicGreen)
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                        // Email + Actions
                        AboutInfoRow(
                            icon = Icons.Rounded.Email,
                            label = tr(language, "Email", "Barua Pepe", "البريد الإلكتروني"),
                            value = devEmail,
                            trailingAction = {
                                IconButton(
                                    onClick = {
                                        CardExporterAndShare.copyToClipboard(context, "Email", devEmail)
                                        Toast.makeText(
                                            context,
                                            tr(language, "Email copied", "Barua pepe imenakiliwa", "تم نسخ البريد"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.testTag("about_copy_email_btn")
                                ) {
                                    Icon(
                                        Icons.Outlined.ContentCopy,
                                        tr(language, "Copy email", "Nakili barua pepe", "نسخ البريد"),
                                        tint = DeepIslamicGreen
                                    )
                                }
                            }
                        )

                        Button(
                            onClick = {
                                val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                                    data = Uri.parse("mailto:$devEmail")
                                    putExtra(Intent.EXTRA_SUBJECT, "Muumini App - Feedback / Maoni")
                                }
                                runCatching { context.startActivity(mailIntent) }
                                    .onFailure {
                                        CardExporterAndShare.copyToClipboard(context, "Email", devEmail)
                                        Toast.makeText(
                                            context,
                                            tr(language, "No email app found; email copied", "Hakuna programu ya barua pepe; imenakiliwa", "تم نسخ البريد"),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("about_email_btn")
                        ) {
                            Icon(Icons.Rounded.Email, null, tint = DeepIslamicGreen, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tr(language, "Send Email to aljumahtz", "Tuma Barua Pepe kwa aljumahtz", "إرسال بريد إلكتروني"),
                                color = DeepIslamicGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Sources & Offline Features Card
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.MenuBook, null, tint = DeepIslamicGreen, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tr(language, "Authentic Sources & Technology", "Vyanzo Sahihi na Teknolojia", "المصادر والتقنية"),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = DeepIslamicGreen
                            )
                        }
                        Text(
                            text = tr(
                                language,
                                "• Prayer Times: Live AlAdhan API & GPS (Dar es Salaam, Kahama, Zanzibar, Mwanza, Arusha, Dodoma, Mbeya, Tanga & worldwide)\n• Qur'an & Swahili Tafsir: Al-Quran Cloud & Sheikh Ali Muhsin Al-Barwani translation\n• Hadith: Sahih al-Bukhari & Sahih Muslim Sunni collections\n• Audio: MP3Quran recitations & offline Surah downloads\n• Offline Learning: Built-in Quran Teacher (Arabic alphabet, Tajweed, Hifdh & Quiz) and animated Prayer Guide",
                                "• Nyakati za Swala: AlAdhan API mubashara & GPS (Dar es Salaam, Kahama, Zanzibar, Mwanza, Arusha, Dodoma, Mbeya, Tanga n.k.)\n• Qur'ani & Tafsiri ya Kiswahili: Al-Quran Cloud na tafsiri ya Sheikh Ali Muhsin Al-Barwani\n• Hadithi: Mikusanyo sahihi ya Ahlus Sunnah (Sahih al-Bukhari & Muslim)\n• Sauti: Wasomaji wa MP3Quran na upakuaji wa nje ya mtandao\n• Mafunzo Offline: Mwalimu wa Qur'ani (Herufi, Tajweed, Hifdh & Mtihani) na Mwongozo wenye michoro ya mwendo wa Swala",
                                "• مواقيت الصلاة والقرآن الكريم والأحاديث الصحيحة وتعليم القرآن والتجويد بدون إنترنت"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    trailingAction: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = DeepIslamicGreen, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        trailingAction?.invoke()
    }
}
