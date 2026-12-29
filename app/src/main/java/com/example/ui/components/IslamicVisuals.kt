package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.AudioPlaybackState
import com.example.data.model.AnimationQuality
import com.example.data.model.AppLanguage
import com.example.data.model.CardBackgroundStyle
import com.example.data.model.GreetingAnimationPreset
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.theme.arabicTextStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun tr(lang: AppLanguage, en: String, sw: String, ar: String = en): String = when (lang) {
    AppLanguage.ENGLISH -> en
    AppLanguage.KISWAHILI -> sw
    AppLanguage.ARABIC -> ar
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun IslamicPillBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DrawableAsyncImage(
    resId: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun IslamicGeometricStarOverlay(
    color: Color = LuminousGold.copy(alpha = 0.16f),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = minOf(w, h) * 0.22f
        val centers = listOf(
            Offset(w * 0.12f, h * 0.18f),
            Offset(w * 0.88f, h * 0.82f)
        )
        centers.forEach { c ->
            val path = Path()
            for (i in 0 until 16) {
                val angle = i * PI / 8.0
                val rad = if (i % 2 == 0) r else r * 0.45f
                val x = c.x + (cos(angle) * rad).toFloat()
                val y = c.y + (sin(angle) * rad).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color, style = Stroke(width = 1.6f))
        }
    }
}

@Composable
fun AnimatedGreetingPreviewCard(
    occasion: String,
    title: String,
    arabicPhrase: String,
    message: String,
    recipientName: String,
    senderName: String,
    style: CardBackgroundStyle,
    animationPreset: GreetingAnimationPreset,
    animationQuality: AnimationQuality,
    photoUri: Uri? = null,
    language: AppLanguage = AppLanguage.KISWAHILI,
    modifier: Modifier = Modifier
) {
    val bgRes = when (style) {
        CardBackgroundStyle.EMERALD_LANTERNS -> R.drawable.img_greeting_eid_emerald_1798196901307
        CardBackgroundStyle.GOLD_DAWN -> R.drawable.img_greeting_gold_dawn_1798196902943
        CardBackgroundStyle.NIGHT_MOSQUE -> R.drawable.img_hero_mosque_night_1798196902061
        CardBackgroundStyle.QURAN_LATTICE -> R.drawable.img_quran_art_banner_1798196902952
    }
    val isLight = style == CardBackgroundStyle.GOLD_DAWN
    val goldColor = if (isLight) Color(0xFF7D5F0B) else ChampagneGold
    val bodyColor = if (isLight) Color(0xFF10221C) else IvoryText

    val enableMotion = animationQuality != AnimationQuality.LOW && animationPreset != GreetingAnimationPreset.CALM_STILL
    val transition = rememberInfiniteTransition(label = "greetingAnim")
    val swayAngle by transition.animateFloat(
        initialValue = if (enableMotion) -7f else 0f,
        targetValue = if (enableMotion) 7f else 0f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = FastOutSlowInEasing),
            RepeatMode.Reverse
        ),
        label = "sway"
    )
    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(5500, easing = LinearEasing),
            RepeatMode.Restart
        ),
        label = "particles"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 5f)
            .clip(RoundedCornerShape(24.dp))
            .border(1.5.dp, AntiqueGold.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
    ) {
        DrawableAsyncImage(
            resId = bgRes,
            contentDescription = style.label(language),
            modifier = Modifier.fillMaxSize()
        )
        // Atmospheric gradient scrim for crisp legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isLight) {
                            listOf(Color(0x38FAF7F0), Color(0x66FAF7F0), Color(0x99F3E9D2))
                        } else {
                            listOf(Color(0x55031E15), Color(0x88031E15), Color(0xC8031610))
                        }
                    )
                )
        )

        // Real Animated Custom Canvas Effects (Swinging Lanterns / Twinkling Particles / Crescent)
        if (enableMotion) {
            val particleCount = if (animationQuality == AnimationQuality.HIGH) 20 else 8
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Floating golden starlight particles
                for (i in 0 until particleCount) {
                    val x = ((i * 73 % 100) / 100f) * w
                    val baseOffset = (i * 0.13f + particlePhase) % 1f
                    val y = h * (1f - baseOffset)
                    val twinkle = (sin((particlePhase * 2 * PI + i).toDouble()).toFloat() + 1f) / 2f
                    drawCircle(
                        color = LuminousGold.copy(alpha = 0.18f + twinkle * 0.55f),
                        radius = 2f + (i % 4) * 1.4f,
                        center = Offset(x, y)
                    )
                }

                // Swinging lantern silhouettes at top corners
                if (animationPreset == GreetingAnimationPreset.LANTERN_GLOW) {
                    listOf(w * 0.18f, w * 0.82f).forEachIndexed { idx, cx ->
                        rotate(if (idx == 0) swayAngle else -swayAngle, pivot = Offset(cx, 0f)) {
                            drawLine(
                                color = LuminousGold.copy(alpha = 0.75f),
                                start = Offset(cx, 0f),
                                end = Offset(cx, h * 0.11f),
                                strokeWidth = 2.5f
                            )
                            drawCircle(
                                color = LuminousGold.copy(alpha = 0.25f),
                                radius = 26f,
                                center = Offset(cx, h * 0.135f)
                            )
                            drawCircle(
                                color = ChampagneGold.copy(alpha = 0.9f),
                                radius = 9f,
                                center = Offset(cx, h * 0.135f)
                            )
                        }
                    }
                }
            }
        }

        // Inner thin ornamental gold border
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .border(0.9.dp, goldColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    color = if (isLight) AntiqueGold.copy(alpha = 0.16f) else Color.Black.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.8.dp, goldColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = occasion.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = goldColor,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                if (photoUri != null) {
                    Spacer(Modifier.height(10.dp))
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Personal photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .border(2.dp, goldColor, CircleShape)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = arabicPhrase,
                    style = arabicTextStyle(fontSize = 30.sp, lineHeight = 46.sp),
                    color = goldColor,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = title,
                    fontFamily = PlayfairFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    lineHeight = 28.sp,
                    color = bodyColor,
                    textAlign = TextAlign.Center
                )
                if (recipientName.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = tr(language, "Dear $recipientName,", "Mpendwa $recipientName,", "العزيز $recipientName،"),
                        fontFamily = PlayfairFontFamily,
                        fontSize = 15.sp,
                        color = goldColor,
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = bodyColor.copy(alpha = 0.94f),
                    textAlign = TextAlign.Center,
                    maxLines = 7,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (senderName.isNotBlank()) {
                    Text(
                        text = tr(language, "With prayers, $senderName", "Kwa dua njema, $senderName", "مع الدعاء، $senderName"),
                        fontFamily = PlayfairFontFamily,
                        fontSize = 14.sp,
                        color = goldColor
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    text = "Muumini • aljumahtz",
                    style = MaterialTheme.typography.labelSmall,
                    color = bodyColor.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlaybackState,
    language: AppLanguage = AppLanguage.KISWAHILI,
    onTogglePlay: () -> Unit,
    onClose: () -> Unit,
    onOpenAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = audioState.currentTrack
    AnimatedVisibility(visible = track != null, modifier = modifier) {
        if (track != null) {
            Surface(
                color = DeepIslamicGreen,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clickable(onClick = onOpenAudio)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = ChampagneGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (audioState.isBuffering) {
                                tr(language, "Connecting recitation...", "Inaunganisha tilawa...", "جاري الاتصال...")
                            } else {
                                track.reciter
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = IvoryText.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (audioState.isBuffering) {
                        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                color = LuminousGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        IconButton(onClick = onTogglePlay) {
                            Icon(
                                imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                                tint = LuminousGold
                            )
                        }
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close player",
                            tint = IvoryText.copy(alpha = 0.75f)
                        )
                    }
                }
            }
        }
    }
}
