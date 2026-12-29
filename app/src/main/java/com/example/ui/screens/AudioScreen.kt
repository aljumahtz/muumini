package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.content.MessagesAndGuidesContent
import com.example.data.model.AppLanguage
import com.example.data.model.AudioTrackItem
import com.example.data.model.DEFAULT_RECITERS
import com.example.data.model.ReciterOption
import com.example.ui.components.tr
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.arabicTextStyle

@Composable
fun AudioScreen(
    language: AppLanguage,
    audioState: AudioPlaybackState,
    reciters: List<ReciterOption>,
    onPlayTrack: (AudioTrackItem) -> Unit,
    onSeek: (Int) -> Unit,
    onToggleRepeat: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetSleepTimer: (Int?) -> Unit,
    onDownload: (AudioTrackItem) -> Unit,
    onDeleteDownload: (String) -> Unit
) {
    var offlineOnly by remember { mutableStateOf(false) }
    var activeSleep by remember { mutableStateOf<Int?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedReciter by remember(reciters) {
        mutableStateOf(reciters.firstOrNull() ?: DEFAULT_RECITERS.first())
    }

    val allSurahTracks = remember(selectedReciter, language) {
        MessagesAndGuidesContent.buildAllSurahTracks(selectedReciter, language)
    }

    val tracks = remember(allSurahTracks, offlineOnly, audioState.downloadedIds, searchQuery) {
        val base = if (offlineOnly) allSurahTracks.filter { it.id in audioState.downloadedIds } else allSurahTracks
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) base
        else base.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                (it.surahNumber?.toString() == q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("audio_screen"),
        contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 108.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "الصَّوْتِيَّاتُ وَالتِّلَاوَةُ",
                    style = arabicTextStyle(fontSize = 24.sp, lineHeight = 34.sp),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tr(language, "Islamic Audio (114 Surahs)", "Sauti na Qur'ani (Sura 114)", "الصوتيات الإسلامية"),
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = tr(
                        language,
                        "Complete 114-Surah recitations from multiple renowned Qaris • Offline download supported",
                        "Tilawa kamili za Sura zote 114 kutoka kwa Masheikh mashuhuri • Pakua kusikiliza bila intaneti",
                        "تلاوات كاملة لجميع السور"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Reciter Selector (Live MP3Quran API v3 + defaults)
        item {
            Text(
                text = tr(language, "Select Qari / Reciter", "Chagua Msomaji (Qari)", "اختر القارئ"),
                style = MaterialTheme.typography.titleSmall
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(reciters, key = { it.id }) { reciter ->
                    FilterChip(
                        selected = selectedReciter.id == reciter.id,
                        onClick = { selectedReciter = reciter },
                        label = { Text(if (language == AppLanguage.KISWAHILI) reciter.nameSw else reciter.nameEn) }
                    )
                }
            }
        }

        // Now Playing Luxury Console
        audioState.currentTrack?.let { current ->
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DeepIslamicGreen),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(LuminousGold.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.GraphicEq, null, tint = LuminousGold)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(current.title, style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                                Text(current.reciter, style = MaterialTheme.typography.bodySmall, color = IvoryText.copy(alpha = 0.8f))
                            }
                            IconButton(onClick = { onPlayTrack(current) }) {
                                if (audioState.isBuffering) {
                                    CircularProgressIndicator(color = LuminousGold, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                                } else {
                                    Icon(
                                        if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        tr(language, "Play/Pause", "Cheza/Simamisha", "تشغيل"),
                                        tint = LuminousGold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        val dur = audioState.durationMs.coerceAtLeast(1)
                        Slider(
                            value = audioState.positionMs.coerceIn(0, dur).toFloat(),
                            onValueChange = { if (audioState.isPrepared) onSeek(it.toInt()) },
                            enabled = audioState.isPrepared && audioState.durationMs > 0,
                            valueRange = 0f..dur.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = LuminousGold,
                                activeTrackColor = LuminousGold,
                                inactiveTrackColor = IvoryText.copy(alpha = 0.2f),
                                disabledThumbColor = LuminousGold.copy(alpha = 0.4f),
                                disabledActiveTrackColor = LuminousGold.copy(alpha = 0.35f)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(formatMs(audioState.positionMs), style = MaterialTheme.typography.labelSmall, color = IvoryText.copy(alpha = 0.8f))
                            Text(formatMs(audioState.durationMs), style = MaterialTheme.typography.labelSmall, color = IvoryText.copy(alpha = 0.8f))
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onToggleRepeat) {
                                Icon(
                                    if (audioState.isRepeat) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                                    tr(language, "Toggle Repeat", "Rudia Sura", "تكرار"),
                                    tint = if (audioState.isRepeat) LuminousGold else IvoryText.copy(alpha = 0.65f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(0.75f, 1.0f, 1.25f).forEach { spd ->
                                    Surface(
                                        color = if (audioState.playbackSpeed == spd) LuminousGold else Color.White.copy(alpha = 0.12f),
                                        shape = RoundedCornerShape(50),
                                        modifier = Modifier.clickable { onSetSpeed(spd) }
                                    ) {
                                        Text(
                                            text = "${spd}x",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (audioState.playbackSpeed == spd) DeepIslamicGreen else IvoryText,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = {
                                val next = when (activeSleep) {
                                    null -> 15
                                    15 -> 30
                                    else -> null
                                }
                                activeSleep = next
                                onSetSleepTimer(next)
                            }) {
                                Icon(
                                    Icons.Rounded.Bedtime,
                                    tr(language, "Sleep Timer", "Muda wa Kuzima", "مؤقت النوم"),
                                    tint = if (activeSleep != null) LuminousGold else IvoryText.copy(alpha = 0.65f)
                                )
                            }
                        }
                        if (activeSleep != null) {
                            Text(
                                text = tr(
                                    language,
                                    "Sleep timer active: stops in $activeSleep min",
                                    "Kipima muda kimewashwa: itazima baada ya dakika $activeSleep",
                                    "سيتوقف بعد $activeSleep دقيقة"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold
                            )
                        }
                    }
                }
            }
        }

        audioState.errorMessage?.let { err ->
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(tr(language, "Search Surah name or number...", "Tafuta jina au namba ya Sura...", "ابحث عن سورة...")) },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !offlineOnly,
                    onClick = { offlineOnly = false },
                    label = { Text(tr(language, "All (114 Surahs)", "Zote (Sura 114)", "الكل")) }
                )
                FilterChip(
                    selected = offlineOnly,
                    onClick = { offlineOnly = true },
                    label = { Text("${tr(language, "Downloaded", "Zilizopakuliwa", "المحملة")} (${audioState.downloadedIds.size})") }
                )
            }
        }

        if (tracks.isEmpty()) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        tr(
                            language,
                            "No matching or downloaded audio yet. Tap the download icon on any Surah for offline listening.",
                            "Hakuna tilawa iliyopakuliwa bado. Bonyeza alama ya kupakua kwenye Sura yoyote kusikiliza bila intaneti.",
                            "لا توجد تلاوات محملة بعد."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        items(tracks, key = { it.id }) { track ->
            val isDownloaded = track.id in audioState.downloadedIds
            val isDownloading = audioState.downloadingTrackId == track.id
            val isCurrent = audioState.currentTrack?.id == track.id
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPlayTrack(track) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DeepIslamicGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (isCurrent && audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            tr(language, "Play track", "Cheza tilawa", "تشغيل"),
                            tint = LuminousGold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(track.title, style = MaterialTheme.typography.titleMedium)
                            if (isDownloaded) {
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Rounded.OfflinePin, "Nje ya mtandao", tint = AntiqueGold, modifier = Modifier.size(16.dp))
                            }
                        }
                        Text(
                            "${track.subtitle} • ${track.reciter}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isDownloading) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        }
                    } else if (isDownloaded) {
                        IconButton(onClick = { onDeleteDownload(track.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, tr(language, "Remove download", "Futa faili", "حذف"))
                        }
                    } else {
                        IconButton(onClick = { onDownload(track) }) {
                            Icon(Icons.Rounded.CloudDownload, tr(language, "Download offline", "Pakua nje ya mtandao", "تحميل"), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

private fun formatMs(ms: Int): String {
    val total = (ms / 1000).coerceAtLeast(0)
    return String.format("%d:%02d", total / 60, total % 60)
}
