package com.hifzhuna.app.service.audio

import android.content.Context
import android.net.Uri
import androidx.core.os.bundleOf
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.hifzhuna.app.data.local.db.dao.AudioDao
import com.hifzhuna.app.data.local.storage.LocalMediaStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class QuranPlaybackState(
    val isPlaying: Boolean = false,
    val isLoopEnabled: Boolean = false,
    val isRangeMode: Boolean = false,
    val currentAyahId: Int? = null,
    val currentSurahId: Int? = null,
    val currentAyahNumber: Int? = null,
    val rangeStartAyah: Int? = null,
    val rangeEndAyah: Int? = null,
    val errorMessage: String? = null
)

sealed interface PlayAudioRequestResult {
    data object Started : PlayAudioRequestResult
    data class MissingOfflineFiles(
        val surahId: Int,
        val startAyah: Int,
        val endAyah: Int,
        val missingAyahNumbers: List<Int>
    ) : PlayAudioRequestResult
}

@Singleton
class QuranAudioPlayer @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioDao: AudioDao,
    private val localMediaStorage: LocalMediaStorage
) {
    companion object {
        private const val EXTRA_AYAH_ID = "extra_ayah_id"
        private const val EXTRA_SURAH_ID = "extra_surah_id"
        private const val EXTRA_AYAH_NUMBER = "extra_ayah_number"
    }

    private val _playbackState = MutableStateFlow(QuranPlaybackState())
    val playbackState: StateFlow<QuranPlaybackState> = _playbackState.asStateFlow()

    private var exoPlayer: ExoPlayer? = null

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val extras = mediaItem?.mediaMetadata?.extras
            val ayahId = extras?.getInt(EXTRA_AYAH_ID)
            val surahId = extras?.getInt(EXTRA_SURAH_ID)
            val ayahNumber = extras?.getInt(EXTRA_AYAH_NUMBER)
            _playbackState.update {
                it.copy(
                    currentAyahId = ayahId,
                    currentSurahId = surahId,
                    currentAyahNumber = ayahNumber,
                    errorMessage = null
                )
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED) {
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        currentAyahId = null,
                        currentAyahNumber = null
                    )
                }
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackState.update {
                it.copy(
                    isPlaying = false,
                    errorMessage = "Gagal memutar audio lokal."
                )
            }
        }
    }

    private fun getOrCreatePlayer(): ExoPlayer {
        val existing = exoPlayer
        if (existing != null) return existing

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        return ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                addListener(playerListener)
                exoPlayer = this
            }
    }

    suspend fun playSingleAyah(
        surahId: Int,
        ayahNumber: Int
    ): PlayAudioRequestResult {
        val isReady = withContext(Dispatchers.IO) {
            localMediaStorage.isAyahAudioReady(surahId, ayahNumber)
        }
        if (!isReady) {
            return PlayAudioRequestResult.MissingOfflineFiles(
                surahId = surahId,
                startAyah = ayahNumber,
                endAyah = ayahNumber,
                missingAyahNumbers = listOf(ayahNumber)
            )
        }

        val audioRecord = withContext(Dispatchers.IO) {
            audioDao.getAudioInRange(surahId, ayahNumber, ayahNumber).firstOrNull()
        }
        val ayahId = audioRecord?.ayahId ?: 0
        val file = localMediaStorage.getAyahAudioFile(surahId, ayahNumber)
        val item = buildMediaItem(ayahId, surahId, ayahNumber, Uri.fromFile(file))

        withContext(Dispatchers.Main.immediate) {
            val player = getOrCreatePlayer()
            player.repeatMode = Player.REPEAT_MODE_OFF
            player.setMediaItem(item)
            player.prepare()
            player.play()
            _playbackState.value = QuranPlaybackState(
                isPlaying = true,
                isLoopEnabled = false,
                isRangeMode = false,
                currentAyahId = ayahId,
                currentSurahId = surahId,
                currentAyahNumber = ayahNumber,
                rangeStartAyah = ayahNumber,
                rangeEndAyah = ayahNumber
            )
        }
        return PlayAudioRequestResult.Started
    }

    suspend fun playAyahRange(
        surahId: Int,
        startAyah: Int,
        endAyah: Int,
        enableLoop: Boolean
    ): PlayAudioRequestResult {
        val records = withContext(Dispatchers.IO) {
            audioDao.getAudioInRange(surahId, startAyah, endAyah)
        }

        val missingAyahs = withContext(Dispatchers.IO) {
            (startAyah..endAyah).filter { num ->
                !localMediaStorage.isAyahAudioReady(surahId, num)
            }
        }
        if (missingAyahs.isNotEmpty() || records.isEmpty()) {
            return PlayAudioRequestResult.MissingOfflineFiles(
                surahId = surahId,
                startAyah = startAyah,
                endAyah = endAyah,
                missingAyahNumbers = missingAyahs.ifEmpty { (startAyah..endAyah).toList() }
            )
        }

        val mediaItems = records.map { record ->
            val file = localMediaStorage.getAyahAudioFile(record.surahId, record.ayahNumber)
            buildMediaItem(
                ayahId = record.ayahId,
                surahId = record.surahId,
                ayahNumber = record.ayahNumber,
                uri = Uri.fromFile(file)
            )
        }

        val firstRecord = records.first()
        withContext(Dispatchers.Main.immediate) {
            val player = getOrCreatePlayer()
            player.repeatMode = if (enableLoop) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
            player.setMediaItems(mediaItems, true)
            player.prepare()
            player.play()
            _playbackState.value = QuranPlaybackState(
                isPlaying = true,
                isLoopEnabled = enableLoop,
                isRangeMode = true,
                currentAyahId = firstRecord.ayahId,
                currentSurahId = surahId,
                currentAyahNumber = firstRecord.ayahNumber,
                rangeStartAyah = startAyah,
                rangeEndAyah = endAyah
            )
        }
        return PlayAudioRequestResult.Started
    }

    suspend fun setLoopEnabled(enabled: Boolean) {
        withContext(Dispatchers.Main.immediate) {
            exoPlayer?.repeatMode = if (enabled) Player.REPEAT_MODE_ALL else Player.REPEAT_MODE_OFF
            _playbackState.update { it.copy(isLoopEnabled = enabled) }
        }
    }

    suspend fun toggleLoop(): Boolean {
        val nextValue = !_playbackState.value.isLoopEnabled
        setLoopEnabled(nextValue)
        return nextValue
    }

    suspend fun pause() {
        withContext(Dispatchers.Main.immediate) {
            exoPlayer?.pause()
        }
    }

    suspend fun resume() {
        withContext(Dispatchers.Main.immediate) {
            exoPlayer?.play()
        }
    }

    suspend fun stop() {
        withContext(Dispatchers.Main.immediate) {
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
            _playbackState.value = QuranPlaybackState(isLoopEnabled = _playbackState.value.isLoopEnabled)
        }
    }

    suspend fun release() {
        withContext(Dispatchers.Main.immediate) {
            exoPlayer?.removeListener(playerListener)
            exoPlayer?.release()
            exoPlayer = null
            _playbackState.value = QuranPlaybackState()
        }
    }

    private fun buildMediaItem(
        ayahId: Int,
        surahId: Int,
        ayahNumber: Int,
        uri: Uri
    ): MediaItem {
        val metadata = MediaMetadata.Builder()
            .setTitle("Surah $surahId • Ayat $ayahNumber")
            .setExtras(
                bundleOf(
                    EXTRA_AYAH_ID to ayahId,
                    EXTRA_SURAH_ID to surahId,
                    EXTRA_AYAH_NUMBER to ayahNumber
                )
            )
            .build()

        return MediaItem.Builder()
            .setMediaId("ayah_${surahId}_$ayahNumber")
            .setUri(uri)
            .setMediaMetadata(metadata)
            .build()
    }
}