package com.example.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.AppLanguage
import com.example.data.model.PrayerPosture
import com.example.data.model.PrayerStepDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates gentle acoustic posture-transition chimes via AudioTrack AND speaks
 * step/dhikr guidance via Android TextToSpeech with smart locale fallbacks.
 */
class PrayerAnimationSoundController(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    @Volatile
    private var ttsReady = false

    @Volatile
    private var released = false

    private var pendingUtterance: Pair<String, Locale>? = null

    private var tts: TextToSpeech? = null

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                if (released) return@TextToSpeech
                if (status == TextToSpeech.SUCCESS) {
                    ttsReady = true
                    tts?.setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    tts?.setSpeechRate(0.92f)
                    tts?.setPitch(1.0f)
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            _isSpeaking.value = true
                        }

                        override fun onDone(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            _isSpeaking.value = false
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            _isSpeaking.value = false
                        }
                    })
                    pendingUtterance?.let { (text, locale) ->
                        pendingUtterance = null
                        speakInternal(text, locale)
                    }
                }
            }
        }
    }

    fun announceStepAndPosture(
        step: PrayerStepDetail,
        posture: PrayerPosture,
        subPostureIdx: Int,
        language: AppLanguage,
        includeStepTitle: Boolean
    ) {
        if (released) return
        playPostureTransitionChime(posture)

        val (phrase, locale) = buildSpokenPhraseAndLocale(
            step = step,
            posture = posture,
            subPostureIdx = subPostureIdx,
            language = language,
            includeStepTitle = includeStepTitle
        )
        if (phrase.isBlank()) return

        if (ttsReady) {
            speakInternal(phrase, locale)
        } else {
            pendingUtterance = phrase to locale
        }
    }

    private fun speakInternal(text: String, locale: Locale) {
        if (released) return
        val engine = tts ?: return
        runCatching {
            val availability = engine.isLanguageAvailable(locale)
            if (availability >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = locale
            } else {
                val usAvail = engine.isLanguageAvailable(Locale.US)
                if (usAvail >= TextToSpeech.LANG_AVAILABLE) {
                    engine.language = Locale.US
                }
            }
            val utteranceId = "prayer_step_${System.currentTimeMillis()}"
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    private fun buildSpokenPhraseAndLocale(
        step: PrayerStepDetail,
        posture: PrayerPosture,
        subPostureIdx: Int,
        language: AppLanguage,
        includeStepTitle: Boolean
    ): Pair<String, Locale> {
        val engine = tts
        val arLocale = Locale("ar")
        val swLocale = Locale("sw")
        val hasArabicVoice = engine?.let { it.isLanguageAvailable(arLocale) >= TextToSpeech.LANG_AVAILABLE } == true
        val hasSwahiliVoice = engine?.let { it.isLanguageAvailable(swLocale) >= TextToSpeech.LANG_AVAILABLE } == true

        if (language == AppLanguage.ARABIC && hasArabicVoice) {
            val arCue = when {
                subPostureIdx == 0 && includeStepTitle -> step.arabicDhikr
                posture == PrayerPosture.TAKBIR_RAISE -> "الله أكبر"
                posture == PrayerPosture.RUKUU_BOW -> "سبحان ربي العظيم"
                posture == PrayerPosture.ITIDAL_STAND -> "سمع الله لمن حمده، ربنا ولك الحمد"
                posture == PrayerPosture.SUJUD_PROSTRATE -> "سبحان ربي الأعلى"
                posture == PrayerPosture.JULOOS_SIT -> "رب اغفر لي"
                posture == PrayerPosture.SALAM_TURN -> "السلام عليكم ورحمة الله"
                else -> step.arabicDhikr
            }
            return arCue.replace("•", "، ") to arLocale
        }

        val cleanedTranslit = step.transliteration
            .replace("•", ", ")
            .replace("...", "")
            .replace("(3x)", if (language == AppLanguage.KISWAHILI && hasSwahiliVoice) "mara tatu" else "three times")
            .replace("(٣×)", "three times")
            .trim()

        val posturePhrase = when (posture) {
            PrayerPosture.TAKBIR_RAISE -> "Allahu Akbar"
            PrayerPosture.RUKUU_BOW -> "Subhana Rabbiyal Adheem"
            PrayerPosture.ITIDAL_STAND -> "Sami'Allahu liman hamidah, Rabbana wa lakal hamd"
            PrayerPosture.SUJUD_PROSTRATE -> "Subhana Rabbiyal A'la"
            PrayerPosture.JULOOS_SIT -> {
                val lowerTitle = step.titleEn.lowercase()
                if (lowerTitle.contains("tashahhud") || lowerTitle.contains("salam")) {
                    "At-tahiyyatu lillahi was-salawatu wat-tayyibat"
                } else {
                    "Rabbighfir li warhamni"
                }
            }
            PrayerPosture.SALAM_TURN -> "Assalamu alaykum wa rahmatullah"
            PrayerPosture.QUNUT_SUPPLICATION -> "Allahummahdini fiman hadayt"
            else -> cleanedTranslit
        }

        return if (language == AppLanguage.KISWAHILI && hasSwahiliVoice) {
            val spoken = if (includeStepTitle && subPostureIdx == 0) {
                "Hatua ya ${step.stepNumber}, ${step.titleSw}. $cleanedTranslit"
            } else {
                posturePhrase
            }
            spoken to swLocale
        } else {
            val spoken = if (includeStepTitle && subPostureIdx == 0) {
                "Step ${step.stepNumber}, ${step.titleEn}. $cleanedTranslit"
            } else {
                posturePhrase
            }
            spoken to Locale.US
        }
    }

    /**
     * Synthesizes a soft, warm harmonic tone cue in memory (PCM 16-bit mono)
     * so every posture transition produces crisp sound without external audio files.
     */
    fun playPostureTransitionChime(posture: PrayerPosture) {
        if (released) return
        val baseFreq = when (posture) {
            PrayerPosture.TAKBIR_RAISE -> 523.25 // C5
            PrayerPosture.QIYAM_STANDING -> 493.88 // B4
            PrayerPosture.RUKUU_BOW -> 392.00 // G4
            PrayerPosture.ITIDAL_STAND -> 440.00 // A4
            PrayerPosture.QUNUT_SUPPLICATION -> 587.33 // D5
            PrayerPosture.SUJUD_PROSTRATE -> 329.63 // E4
            PrayerPosture.JULOOS_SIT -> 349.23 // F4
            PrayerPosture.SALAM_TURN -> 659.25 // E5
            PrayerPosture.WUDHU_HANDS,
            PrayerPosture.WUDHU_ARMS_HEAD,
            PrayerPosture.WUDHU_FEET -> 466.16 // Bb4
        }

        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationSec = 0.28
                val numSamples = (sampleRate * durationSec).toInt()
                val pcm = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val attack = (t / 0.015).coerceAtMost(1.0)
                    val decay = exp(-t * 10.5)
                    val fundamental = sin(2.0 * PI * baseFreq * t)
                    val warmOctave = 0.32 * sin(2.0 * PI * (baseFreq * 2.0) * t) * exp(-t * 16.0)
                    val sample = (fundamental + warmOctave) * attack * decay * 0.26
                    pcm[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }

                val bufferBytes = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                delay(320L)
                runCatching { track.stop() }
                runCatching { track.release() }
            }
        }
    }

    fun stop() {
        pendingUtterance = null
        _isSpeaking.value = false
        runCatching { tts?.stop() }
    }

    fun release() {
        released = true
        pendingUtterance = null
        _isSpeaking.value = false
        scope.cancel()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
