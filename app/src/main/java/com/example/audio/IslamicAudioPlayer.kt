package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.data.model.AudioTrackItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AudioPlaybackState(
    val currentTrack: AudioTrackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isPrepared: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val isRepeat: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null,
    val downloadingTrackId: String? = null,
    val downloadedIds: Set<String> = emptySet()
)

class IslamicAudioPlayer(private val context: Context) {
    private val TAG = "IslamicAudioPlayer"
    private val cacheDir = File(context.filesDir, "quran_audio").apply { mkdirs() }
    private val scope = CoroutineScope(Dispatchers.Main)
    private var mediaPlayer: MediaPlayer? = null
    private var isPrepared: Boolean = false
    private var isPreparing: Boolean = false
    private var hasError: Boolean = false
    private var usingLocalFile: File? = null
    private var candidateUrls: List<String> = emptyList()
    private var candidateIndex: Int = 0
    private var progressJob: Job? = null
    private var sleepJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState(downloadedIds = scanDownloaded()))
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private fun localFile(trackId: String): File = File(cacheDir, "$trackId.mp3")

    private fun scanDownloaded(): Set<String> =
        cacheDir.listFiles()?.mapNotNull {
            if (it.extension == "mp3" && it.length() > 10_000) it.nameWithoutExtension else null
        }?.toSet() ?: emptySet()

    private fun buildCandidateUrls(track: AudioTrackItem): List<String> {
        val list = mutableListOf<String>()
        if (track.streamUrl.isNotBlank()) list += track.streamUrl
        list += track.fallbackUrls
        val num = track.surahNumber
        if (num != null) {
            list += String.format("https://server8.mp3quran.net/afs/%03d.mp3", num)
            list += String.format("https://server13.mp3quran.net/husr/%03d.mp3", num)
        }
        return list.distinct()
    }

    fun playTrack(track: AudioTrackItem) {
        val current = _state.value.currentTrack
        // If same track is already prepared and healthy, toggle play/pause.
        if (current?.id == track.id && mediaPlayer != null && isPrepared && !hasError) {
            togglePlayPause()
            return
        }
        // If same track is actively preparing, ignore duplicate tap to prevent state errors.
        if (current?.id == track.id && isPreparing && !hasError) {
            return
        }
        candidateUrls = buildCandidateUrls(track)
        candidateIndex = 0
        startInternal(track, overrideUrl = null)
    }

    private fun startInternal(track: AudioTrackItem, overrideUrl: String?) {
        releasePlayer()

        val offlineFile = localFile(track.id)
        val useOffline = overrideUrl == null && offlineFile.exists() && offlineFile.length() > 10_000
        usingLocalFile = if (useOffline) offlineFile else null
        val targetUrl = overrideUrl ?: candidateUrls.getOrElse(candidateIndex) { track.streamUrl }
        val sourceDesc = if (useOffline) "offline" else "stream"

        hasError = false
        isPrepared = false
        isPreparing = true

        _state.value = _state.value.copy(
            currentTrack = track,
            isPlaying = false,
            isBuffering = true,
            isPrepared = false,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null
        )

        try {
            val mp = MediaPlayer()
            mediaPlayer = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.isLooping = _state.value.isRepeat

            if (useOffline) {
                mp.setDataSource(offlineFile.absolutePath)
            } else {
                mp.setDataSource(context, Uri.parse(targetUrl))
            }

            mp.setOnPreparedListener { player ->
                if (player !== mediaPlayer) return@setOnPreparedListener
                isPreparing = false
                isPrepared = true
                hasError = false
                val duration = runCatching { player.duration.coerceAtLeast(0) }.getOrDefault(0)
                val started = runCatching {
                    player.start()
                    true
                }.getOrDefault(false)
                if (started) {
                    val speed = _state.value.playbackSpeed
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && speed != 1.0f) {
                        runCatching {
                            player.playbackParams = player.playbackParams.setSpeed(speed)
                        }
                    }
                    _state.value = _state.value.copy(
                        isPlaying = true,
                        isBuffering = false,
                        isPrepared = true,
                        durationMs = duration,
                        errorMessage = null
                    )
                    startProgressPolling()
                } else {
                    handlePlaybackError(
                        player,
                        "Imeshindikana kuanza sauti ($sourceDesc). Tafadhali jaribu tena."
                    )
                }
            }

            mp.setOnCompletionListener { player ->
                if (player !== mediaPlayer || !isPrepared || hasError) return@setOnCompletionListener
                if (!_state.value.isRepeat) {
                    progressJob?.cancel()
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        positionMs = _state.value.durationMs
                    )
                }
            }

            mp.setOnErrorListener { player, what, extra ->
                if (player !== mediaPlayer) return@setOnErrorListener true
                Log.e(TAG, "MediaPlayer error what=$what extra=$extra source=$sourceDesc url=$targetUrl")
                if (!useOffline && candidateIndex + 1 < candidateUrls.size) {
                    candidateIndex += 1
                    val nextMirror = candidateUrls[candidateIndex]
                    Log.i(TAG, "Retrying playback using fallback mirror ($candidateIndex): $nextMirror")
                    startInternal(track, overrideUrl = nextMirror)
                    return@setOnErrorListener true
                }
                val message = when {
                    useOffline -> "Faili iliyohifadhiwa haikuweza kucheza na imeondolewa. Bonyeza tena kusikiliza."
                    what == MediaPlayer.MEDIA_ERROR_SERVER_DIED -> "Seva ya sauti imekata mawasiliano. Bonyeza cheza tena."
                    else -> "Imeshindikana kuunganisha tilawa. Hakikisha una intaneti au pakua sura."
                }
                handlePlaybackError(player, message)
                true
            }

            mp.prepareAsync()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize playback for ${track.title}", e)
            if (!useOffline && candidateIndex + 1 < candidateUrls.size) {
                candidateIndex += 1
                startInternal(track, overrideUrl = candidateUrls[candidateIndex])
                return
            }
            releasePlayer()
            hasError = true
            _state.value = _state.value.copy(
                isPlaying = false,
                isBuffering = false,
                isPrepared = false,
                errorMessage = "Imeshindikana kupakia sauti: ${e.localizedMessage ?: "Hakikisha intaneti"}"
            )
        }
    }

    private fun handlePlaybackError(player: MediaPlayer, message: String) {
        usingLocalFile?.let { file ->
            if (file.exists()) {
                runCatching { file.delete() }
            }
        }
        usingLocalFile = null
        hasError = true
        isPrepared = false
        isPreparing = false
        progressJob?.cancel()
        if (player === mediaPlayer) {
            runCatching { player.release() }
            mediaPlayer = null
        }
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            isPrepared = false,
            positionMs = 0,
            durationMs = 0,
            downloadedIds = scanDownloaded(),
            errorMessage = message
        )
    }

    fun togglePlayPause() {
        val current = _state.value.currentTrack ?: return
        val mp = mediaPlayer
        if (mp == null || hasError) {
            playTrack(current)
            return
        }
        if (!isPrepared || isPreparing) {
            return
        }
        val playing = runCatching { mp.isPlaying }.getOrDefault(false)
        if (playing) {
            runCatching { mp.pause() }
            progressJob?.cancel()
            _state.value = _state.value.copy(isPlaying = false)
        } else {
            val started = runCatching {
                mp.start()
                true
            }.getOrDefault(false)
            if (started) {
                _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
                startProgressPolling()
            } else {
                handlePlaybackError(mp, "Sauti imesimama ghafla. Bonyeza cheza tena.")
            }
        }
    }

    fun seekTo(ms: Int) {
        val mp = mediaPlayer ?: return
        if (!isPrepared || isPreparing || hasError) {
            return
        }
        val target = ms.coerceIn(0, _state.value.durationMs.coerceAtLeast(0))
        val ok = runCatching {
            mp.seekTo(target)
            true
        }.getOrDefault(false)
        if (ok) {
            _state.value = _state.value.copy(positionMs = target)
        }
    }

    fun toggleRepeat() {
        val next = !_state.value.isRepeat
        if (isPrepared && !hasError) {
            runCatching { mediaPlayer?.isLooping = next }
        }
        _state.value = _state.value.copy(isRepeat = next)
    }

    fun setSpeed(speed: Float) {
        _state.value = _state.value.copy(playbackSpeed = speed)
        val mp = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && isPrepared && !hasError) {
            runCatching { mp.playbackParams = mp.playbackParams.setSpeed(speed) }
        }
    }

    fun setSleepTimerMinutes(minutes: Int?) {
        sleepJob?.cancel()
        if (minutes == null || minutes <= 0) return
        sleepJob = scope.launch {
            delay(minutes * 60_000L)
            val mp = mediaPlayer
            if (mp != null && isPrepared && !hasError) {
                runCatching { if (mp.isPlaying) mp.pause() }
            }
            progressJob?.cancel()
            _state.value = _state.value.copy(isPlaying = false)
        }
    }

    fun downloadTrack(track: AudioTrackItem) {
        if (_state.value.downloadingTrackId != null) return
        _state.value = _state.value.copy(downloadingTrackId = track.id, errorMessage = null)
        val urls = buildCandidateUrls(track)
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                var lastErr: Throwable? = null
                for (url in urls) {
                    val attempt = runCatching {
                        val dest = localFile(track.id)
                        val tmp = File(cacheDir, "${track.id}.tmp")
                        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                            connectTimeout = 15_000
                            readTimeout = 45_000
                            instanceFollowRedirects = true
                            setRequestProperty("User-Agent", "IslamicWishesTZ/1.0 (Android)")
                        }
                        try {
                            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
                            conn.inputStream.use { input ->
                                tmp.outputStream().use { output -> input.copyTo(output) }
                            }
                            if (tmp.length() < 10_000) {
                                tmp.delete()
                                error("Faili la sauti halijakamilika")
                            }
                            if (!tmp.renameTo(dest)) {
                                tmp.copyTo(dest, overwrite = true)
                                tmp.delete()
                            }
                        } finally {
                            conn.disconnect()
                        }
                    }
                    if (attempt.isSuccess) return@withContext Result.success(Unit)
                    lastErr = attempt.exceptionOrNull()
                }
                Result.failure(lastErr ?: IllegalStateException("Imeshindikana kupakua sauti"))
            }
            if (result.isSuccess) {
                _state.value = _state.value.copy(
                    downloadingTrackId = null,
                    downloadedIds = scanDownloaded()
                )
            } else {
                _state.value = _state.value.copy(
                    downloadingTrackId = null,
                    errorMessage = "Upakuaji umeshindikana: ${result.exceptionOrNull()?.localizedMessage ?: "Hakikisha intaneti"}"
                )
            }
        }
    }

    fun deleteDownload(trackId: String) {
        localFile(trackId).delete()
        _state.value = _state.value.copy(downloadedIds = scanDownloaded())
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (_state.value.isPlaying && isPrepared && !hasError) {
                val mp = mediaPlayer ?: break
                val pos = runCatching { mp.currentPosition }.getOrNull()
                val dur = runCatching { mp.duration.coerceAtLeast(0) }.getOrNull()
                if (pos != null && dur != null) {
                    _state.value = _state.value.copy(
                        positionMs = pos.coerceAtLeast(0),
                        durationMs = dur
                    )
                }
                delay(500L)
            }
        }
    }

    fun releasePlayer() {
        progressJob?.cancel()
        val mp = mediaPlayer
        mediaPlayer = null
        val wasPrepared = isPrepared
        isPrepared = false
        isPreparing = false
        hasError = false
        usingLocalFile = null
        if (mp != null) {
            if (wasPrepared) {
                runCatching { if (mp.isPlaying) mp.stop() }
            }
            runCatching { mp.reset() }
            runCatching { mp.release() }
        }
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            isPrepared = false
        )
    }

    fun stopAndClear() {
        sleepJob?.cancel()
        releasePlayer()
        _state.value = _state.value.copy(
            currentTrack = null,
            positionMs = 0,
            durationMs = 0,
            errorMessage = null
        )
    }
}
