package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerPosture
import com.example.data.model.PrayerStepDetail
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.DeepIslamicGreen
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.LuminousGold
import kotlinx.coroutines.delay

private data class PosturePose(
    val footX: Float, val footY: Float,
    val kneeX: Float, val kneeY: Float,
    val hipX: Float, val hipY: Float,
    val shoulderX: Float, val shoulderY: Float,
    val headX: Float, val headY: Float,
    val elbowX: Float, val elbowY: Float,
    val handX: Float, val handY: Float
)

private fun poseFor(posture: PrayerPosture): PosturePose = when (posture) {
    PrayerPosture.TAKBIR_RAISE -> PosturePose(
        footX = 0.44f, footY = 0.84f,
        kneeX = 0.45f, kneeY = 0.68f,
        hipX = 0.44f, hipY = 0.52f,
        shoulderX = 0.44f, shoulderY = 0.28f,
        headX = 0.44f, headY = 0.17f,
        elbowX = 0.51f, elbowY = 0.34f,
        handX = 0.48f, handY = 0.20f
    )
    PrayerPosture.QIYAM_STANDING, PrayerPosture.ITIDAL_STAND -> PosturePose(
        footX = 0.44f, footY = 0.84f,
        kneeX = 0.45f, kneeY = 0.68f,
        hipX = 0.44f, hipY = 0.52f,
        shoulderX = 0.44f, shoulderY = 0.28f,
        headX = 0.44f, headY = 0.17f,
        elbowX = 0.47f, elbowY = 0.39f,
        handX = 0.51f, handY = 0.38f
    )
    PrayerPosture.QUNUT_SUPPLICATION -> PosturePose(
        footX = 0.44f, footY = 0.84f,
        kneeX = 0.45f, kneeY = 0.68f,
        hipX = 0.44f, hipY = 0.52f,
        shoulderX = 0.44f, shoulderY = 0.28f,
        headX = 0.44f, headY = 0.17f,
        elbowX = 0.49f, elbowY = 0.38f,
        handX = 0.56f, handY = 0.31f
    )
    PrayerPosture.RUKUU_BOW -> PosturePose(
        footX = 0.36f, footY = 0.84f,
        kneeX = 0.38f, kneeY = 0.68f,
        hipX = 0.35f, hipY = 0.51f,
        shoulderX = 0.54f, shoulderY = 0.50f,
        headX = 0.62f, headY = 0.50f,
        elbowX = 0.47f, elbowY = 0.60f,
        handX = 0.40f, handY = 0.68f
    )
    PrayerPosture.SUJUD_PROSTRATE -> PosturePose(
        footX = 0.25f, footY = 0.84f,
        kneeX = 0.38f, kneeY = 0.83f,
        hipX = 0.34f, hipY = 0.58f,
        shoulderX = 0.53f, shoulderY = 0.72f,
        headX = 0.62f, headY = 0.79f,
        elbowX = 0.55f, elbowY = 0.77f,
        handX = 0.58f, handY = 0.84f
    )
    PrayerPosture.JULOOS_SIT, PrayerPosture.SALAM_TURN -> PosturePose(
        footX = 0.31f, footY = 0.83f,
        kneeX = 0.48f, kneeY = 0.83f,
        hipX = 0.34f, hipY = 0.73f,
        shoulderX = 0.36f, shoulderY = 0.50f,
        headX = 0.37f, headY = 0.38f,
        elbowX = 0.41f, elbowY = 0.64f,
        handX = 0.49f, handY = 0.74f
    )
    PrayerPosture.WUDHU_HANDS -> PosturePose(
        footX = 0.44f, footY = 0.84f,
        kneeX = 0.45f, kneeY = 0.68f,
        hipX = 0.44f, hipY = 0.52f,
        shoulderX = 0.45f, shoulderY = 0.29f,
        headX = 0.47f, headY = 0.18f,
        elbowX = 0.51f, elbowY = 0.38f,
        handX = 0.57f, handY = 0.28f
    )
    PrayerPosture.WUDHU_ARMS_HEAD -> PosturePose(
        footX = 0.44f, footY = 0.84f,
        kneeX = 0.45f, kneeY = 0.68f,
        hipX = 0.44f, hipY = 0.52f,
        shoulderX = 0.44f, shoulderY = 0.28f,
        headX = 0.45f, headY = 0.17f,
        elbowX = 0.50f, elbowY = 0.24f,
        handX = 0.46f, handY = 0.11f
    )
    PrayerPosture.WUDHU_FEET -> PosturePose(
        footX = 0.48f, footY = 0.79f,
        kneeX = 0.47f, kneeY = 0.66f,
        hipX = 0.40f, hipY = 0.54f,
        shoulderX = 0.46f, shoulderY = 0.34f,
        headX = 0.49f, headY = 0.24f,
        elbowX = 0.49f, elbowY = 0.55f,
        handX = 0.50f, handY = 0.76f
    )
}

@Composable
fun PrayerPostureAnimationCard(
    steps: List<PrayerStepDetail>,
    activeStepIndex: Int,
    isAutoPlaying: Boolean,
    language: AppLanguage,
    onSelectStepIndex: (Int) -> Unit,
    onToggleAutoPlay: () -> Unit,
    modifier: Modifier = Modifier,
    isSoundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    soundTriggerNonce: Int = 0
) {
    if (steps.isEmpty()) return
    val context = LocalContext.current
    val soundController = remember(context) { PrayerAnimationSoundController(context) }
    val isSpeaking by soundController.isSpeaking.collectAsStateWithLifecycle()

    DisposableEffect(soundController) {
        onDispose {
            soundController.release()
        }
    }

    val safeStepIdx = activeStepIndex.coerceIn(0, steps.lastIndex)
    val currentStep = steps[safeStepIdx]
    val postures = currentStep.postures.ifEmpty { listOf(PrayerPosture.QIYAM_STANDING) }
    var subPostureIdx by remember(safeStepIdx, currentStep.stepNumber) { mutableIntStateOf(0) }
    var localTrigger by remember { mutableIntStateOf(0) }

    // Cycle sub-postures within the current step; if auto-playing, advance to next step too.
    LaunchedEffect(safeStepIdx, isAutoPlaying, postures, isSoundEnabled) {
        subPostureIdx = 0
        if (isAutoPlaying) {
            while (true) {
                delay(if (isSoundEnabled) 2600L else 1850L)
                if (isSoundEnabled) {
                    var waited = 0L
                    while (soundController.isSpeaking.value && waited < 2400L) {
                        delay(150L)
                        waited += 150L
                    }
                }
                if (subPostureIdx + 1 < postures.size) {
                    subPostureIdx++
                } else {
                    val nextStep = if (safeStepIdx + 1 < steps.size) safeStepIdx + 1 else 0
                    onSelectStepIndex(nextStep)
                    break
                }
            }
        } else if (postures.size > 1) {
            while (true) {
                delay(2100L)
                subPostureIdx = (subPostureIdx + 1) % postures.size
            }
        }
    }

    val activePosture = postures[subPostureIdx.coerceIn(0, postures.lastIndex)]

    LaunchedEffect(isSoundEnabled) {
        if (!isSoundEnabled) {
            soundController.stop()
        }
    }

    // Play voice & acoustic transition cue during active step-by-step playback
    LaunchedEffect(isAutoPlaying, safeStepIdx, subPostureIdx, isSoundEnabled) {
        if (isAutoPlaying && isSoundEnabled) {
            soundController.announceStepAndPosture(
                step = currentStep,
                posture = activePosture,
                subPostureIdx = subPostureIdx,
                language = language,
                includeStepTitle = subPostureIdx == 0
            )
        }
    }

    // Play immediate audio cue when user taps Prev/Next, a step card, or turns Sound ON while paused
    LaunchedEffect(localTrigger, soundTriggerNonce) {
        if (!isAutoPlaying && isSoundEnabled && (localTrigger > 0 || soundTriggerNonce > 0)) {
            soundController.announceStepAndPosture(
                step = currentStep,
                posture = activePosture,
                subPostureIdx = 0,
                language = language,
                includeStepTitle = true
            )
        }
    }

    val target = poseFor(activePosture)

    val animSpec = tween<Float>(durationMillis = 650, easing = FastOutSlowInEasing)
    val footX by animateFloatAsState(target.footX, animSpec, label = "footX")
    val footY by animateFloatAsState(target.footY, animSpec, label = "footY")
    val kneeX by animateFloatAsState(target.kneeX, animSpec, label = "kneeX")
    val kneeY by animateFloatAsState(target.kneeY, animSpec, label = "kneeY")
    val hipX by animateFloatAsState(target.hipX, animSpec, label = "hipX")
    val hipY by animateFloatAsState(target.hipY, animSpec, label = "hipY")
    val shoulderX by animateFloatAsState(target.shoulderX, animSpec, label = "shoulderX")
    val shoulderY by animateFloatAsState(target.shoulderY, animSpec, label = "shoulderY")
    val headX by animateFloatAsState(target.headX, animSpec, label = "headX")
    val headY by animateFloatAsState(target.headY, animSpec, label = "headY")
    val elbowX by animateFloatAsState(target.elbowX, animSpec, label = "elbowX")
    val elbowY by animateFloatAsState(target.elbowY, animSpec, label = "elbowY")
    val handX by animateFloatAsState(target.handX, animSpec, label = "handX")
    val handY by animateFloatAsState(target.handY, animSpec, label = "handY")

    val infiniteTransition = rememberInfiniteTransition(label = "salah_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "pulse"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, AntiqueGold.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_posture_animation_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    IslamicPillBadge(
                        text = "${tr(language, "STEP", "HATUA", "الخطوة")} ${currentStep.stepNumber}/${steps.size} • ${
                            if (language == AppLanguage.KISWAHILI) activePosture.labelSw else activePosture.labelEn
                        }",
                        containerColor = DeepIslamicGreen,
                        contentColor = LuminousGold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSoundEnabled) DeepIslamicGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = {
                            if (!isSoundEnabled) {
                                localTrigger++
                            }
                            onToggleSound()
                        },
                        modifier = Modifier.testTag("anim_sound_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isSoundEnabled) {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            },
                            contentDescription = if (isSoundEnabled) {
                                tr(language, "Mute prayer sound", "Zima sauti ya mwongozo", "كتم الصوت")
                            } else {
                                tr(language, "Enable prayer sound", "Washa sauti ya mwongozo", "تشغيل الصوت")
                            },
                            tint = if (isSoundEnabled) DeepIslamicGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xFF072B20), Color(0xFF0D3D2E))))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val matY = h * 0.85f

                    // Subtle Qibla Mihrab arch on the right
                    val mihrabX = w * 0.85f
                    val mihrabPath = Path().apply {
                        moveTo(mihrabX - w * 0.08f, matY)
                        lineTo(mihrabX - w * 0.08f, h * 0.28f)
                        quadraticTo(mihrabX, h * 0.08f, mihrabX + w * 0.08f, h * 0.28f)
                        lineTo(mihrabX + w * 0.08f, matY)
                    }
                    drawPath(
                        path = mihrabPath,
                        color = LuminousGold.copy(alpha = 0.22f + pulse * 0.1f),
                        style = Stroke(width = 3f)
                    )

                    // Sajjada (Prayer Mat)
                    drawRoundRect(
                        color = Color(0xFF145A43),
                        topLeft = Offset(w * 0.14f, matY - 5f),
                        size = Size(w * 0.64f, 11f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = LuminousGold.copy(alpha = 0.85f),
                        topLeft = Offset(w * 0.16f, matY - 2f),
                        size = Size(w * 0.60f, 4f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )

                    val pFoot = Offset(w * footX, h * footY)
                    val pKnee = Offset(w * kneeX, h * kneeY)
                    val pHip = Offset(w * hipX, h * hipY)
                    val pShoulder = Offset(w * shoulderX, h * shoulderY)
                    val pHead = Offset(w * headX, h * headY)
                    val pElbow = Offset(w * elbowX, h * elbowY)
                    val pHand = Offset(w * handX, h * handY)

                    // Modest thobe silhouette fill between shoulder-hip-knee
                    val robePath = Path().apply {
                        moveTo(pShoulder.x - w * 0.025f, pShoulder.y)
                        lineTo(pShoulder.x + w * 0.025f, pShoulder.y)
                        lineTo(pKnee.x + w * 0.028f, pKnee.y)
                        lineTo(pFoot.x - w * 0.025f, pFoot.y)
                        lineTo(pHip.x - w * 0.03f, pHip.y)
                        close()
                    }
                    drawPath(robePath, color = Color(0xFFECF6F1).copy(alpha = 0.22f))

                    // Lower limbs (legs)
                    val limbStroke = h * 0.055f
                    drawLine(IvoryText, pFoot, pKnee, strokeWidth = limbStroke, cap = StrokeCap.Round)
                    drawLine(IvoryText, pKnee, pHip, strokeWidth = limbStroke * 1.1f, cap = StrokeCap.Round)

                    // Torso & Neck
                    drawLine(Color(0xFFF6EFE0), pHip, pShoulder, strokeWidth = limbStroke * 1.35f, cap = StrokeCap.Round)
                    drawLine(IvoryText, pShoulder, pHead, strokeWidth = limbStroke * 0.7f, cap = StrokeCap.Round)

                    // Head & Kufiyah cap
                    val headR = h * 0.072f
                    drawCircle(color = Color(0xFFF6EFE0), radius = headR, center = pHead)
                    drawArc(
                        color = LuminousGold,
                        startAngle = 195f,
                        sweepAngle = 150f,
                        useCenter = true,
                        topLeft = Offset(pHead.x - headR * 0.95f, pHead.y - headR * 1.02f),
                        size = Size(headR * 1.9f, headR * 1.25f)
                    )

                    // Arm + Hand
                    drawLine(ChampagneGold, pShoulder, pElbow, strokeWidth = limbStroke * 0.8f, cap = StrokeCap.Round)
                    drawLine(ChampagneGold, pElbow, pHand, strokeWidth = limbStroke * 0.75f, cap = StrokeCap.Round)
                    drawCircle(color = LuminousGold, radius = limbStroke * 0.45f, center = pHand)

                    // Special visual aids per posture
                    if (activePosture == PrayerPosture.SUJUD_PROSTRATE) {
                        // Highlight 7 contact points gently
                        listOf(pFoot, pKnee, pHand, Offset(pHead.x + headR * 0.4f, matY)).forEach { pt ->
                            drawCircle(
                                color = LuminousGold.copy(alpha = 0.38f + pulse * 0.35f),
                                radius = h * 0.032f,
                                center = pt
                            )
                        }
                    } else if (activePosture == PrayerPosture.SALAM_TURN) {
                        // Head-turn arcs right & left
                        drawArc(
                            color = LuminousGold.copy(alpha = 0.45f + pulse * 0.45f),
                            startAngle = 210f,
                            sweepAngle = 120f,
                            useCenter = false,
                            topLeft = Offset(pHead.x - headR * 1.7f, pHead.y - headR * 1.7f),
                            size = Size(headR * 3.4f, headR * 3.4f),
                            style = Stroke(width = 4f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    } else if (
                        activePosture == PrayerPosture.WUDHU_HANDS ||
                        activePosture == PrayerPosture.WUDHU_ARMS_HEAD ||
                        activePosture == PrayerPosture.WUDHU_FEET
                    ) {
                        // Clean water droplets ripple
                        val dropBase = pHand
                        for (i in 0..2) {
                            drawCircle(
                                color = Color(0xFF7FD8FF).copy(alpha = 0.75f - i * 0.18f),
                                radius = 4f + pulse * 3f,
                                center = Offset(dropBase.x + i * 10f, dropBase.y + ((pulse * 22f) + i * 9f))
                            )
                        }
                    }
                }

                // Sound status indicator in top-left of animation canvas
                if (isSoundEnabled && (isAutoPlaying || isSpeaking)) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.35f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = LuminousGold.copy(alpha = 0.7f + pulse * 0.3f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = tr(language, "Sound", "Sauti", "صوت"),
                                style = MaterialTheme.typography.labelSmall,
                                color = LuminousGold
                            )
                        }
                    }
                }

                // Qibla label inside canvas corner
                Text(
                    text = tr(language, "Qibla →", "Qibla →", "← القبلة"),
                    style = MaterialTheme.typography.labelSmall,
                    color = LuminousGold.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = if (language == AppLanguage.KISWAHILI) currentStep.titleSw else currentStep.titleEn,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = {
                            val prev = if (safeStepIdx > 0) safeStepIdx - 1 else steps.lastIndex
                            localTrigger++
                            onSelectStepIndex(prev)
                        },
                        modifier = Modifier.testTag("anim_prev_step_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.NavigateBefore,
                            tr(language, "Previous Step", "Hatua Iliyopita", "السابق"),
                            tint = DeepIslamicGreen
                        )
                    }
                }

                Button(
                    onClick = {
                        if (isAutoPlaying) {
                            soundController.stop()
                        }
                        onToggleAutoPlay()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isAutoPlaying) AntiqueGold else DeepIslamicGreen
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("anim_play_pause_btn")
                ) {
                    Icon(
                        if (isAutoPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null,
                        tint = if (isAutoPlaying) DeepIslamicGreen else LuminousGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isAutoPlaying) {
                            tr(language, "Pause Demo", "Simamisha", "إيقاف")
                        } else {
                            tr(language, "Play Step-by-Step", "Cheza Hatua Kwa Hatua", "تشغيل العرض")
                        },
                        color = if (isAutoPlaying) DeepIslamicGreen else IvoryText,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    IconButton(
                        onClick = {
                            val next = if (safeStepIdx + 1 < steps.size) safeStepIdx + 1 else 0
                            localTrigger++
                            onSelectStepIndex(next)
                        },
                        modifier = Modifier.testTag("anim_next_step_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.NavigateNext,
                            tr(language, "Next Step", "Hatua Inayofuata", "التالي"),
                            tint = DeepIslamicGreen
                        )
                    }
                }
            }
        }
    }
}
