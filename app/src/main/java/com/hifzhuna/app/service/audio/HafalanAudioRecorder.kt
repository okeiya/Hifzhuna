package com.hifzhuna.app.service.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class RecorderUiState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val recordedRelativePath: String? = null,
    val recordedDurationMs: Long = 0L,
    val errorMessage: String? = null
)

@Singleton
class HafalanAudioRecorder @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow(RecorderUiState())
    val state: StateFlow<RecorderUiState> = _state.asStateFlow()

    private var mediaRecorder: MediaRecorder? = null
    private var currentOutputFile: File? = null
    private var currentRelativePath: String? = null
    private var startTimeMs: Long = 0L
    private var timerJob: Job? = null

    private var previewPlayer: MediaPlayer? = null
    private val _playingPath = MutableStateFlow<String?>(null)
    val playingPath: StateFlow<String?> = _playingPath.asStateFlow()

    fun startRecording(profileId: Long) {
        if (_state.value.isRecording) return
        stopPlayback()

        val dir = File(context.filesDir, "recordings/$profileId").apply { mkdirs() }
        val fileName = "setoran_${System.currentTimeMillis()}.m4a"
        val outFile = File(dir, fileName)
        val relPath = "recordings/$profileId/$fileName"

        val recorder = createMediaRecorder()
        try {
            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44_100)
                setAudioEncodingBitRate(96_000)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }

            mediaRecorder = recorder
            currentOutputFile = outFile
            currentRelativePath = relPath
            startTimeMs = System.currentTimeMillis()

            _state.value = RecorderUiState(
                isRecording = true,
                elapsedMs = 0L,
                recordedRelativePath = null,
                recordedDurationMs = 0L,
                errorMessage = null
            )

            timerJob?.cancel()
            timerJob = scope.launch {
                while (isActive && _state.value.isRecording) {
                    _state.update {
                        it.copy(elapsedMs = System.currentTimeMillis() - startTimeMs)
                    }
                    delay(200L)
                }
            }
        } catch (ex: Exception) {
            runCatching { recorder.release() }
            if (outFile.exists()) outFile.delete()
            mediaRecorder = null
            currentOutputFile = null
            currentRelativePath = null
            _state.update {
                it.copy(
                    isRecording = false,
                    errorMessage = "Gagal memulai perekaman audio: ${ex.localizedMessage ?: "Izin mikrofon diperlukan"}"
                )
            }
        }
    }

    fun stopRecording() {
        val recorder = mediaRecorder ?: return
        timerJob?.cancel()
        timerJob = null

        val duration = (System.currentTimeMillis() - startTimeMs).coerceAtLeast(0L)
        val file = currentOutputFile
        val relPath = currentRelativePath

        var savedSuccess = false
        try {
            recorder.stop()
            savedSuccess = file != null && file.exists() && file.length() > 0L
        } catch (_: RuntimeException) {
            if (file != null && file.exists()) file.delete()
        } finally {
            runCatching { recorder.release() }
            mediaRecorder = null
            currentOutputFile = null
            currentRelativePath = null
        }

        _state.value = if (savedSuccess) {
            RecorderUiState(
                isRecording = false,
                elapsedMs = duration,
                recordedRelativePath = relPath,
                recordedDurationMs = duration,
                errorMessage = null
            )
        } else {
            RecorderUiState(
                isRecording = false,
                elapsedMs = 0L,
                recordedRelativePath = null,
                recordedDurationMs = 0L,
                errorMessage = "Rekaman terlalu singkat atau gagal disimpan."
            )
        }
    }

    fun discardRecording() {
        if (_state.value.isRecording) {
            stopRecording()
        }
        val rel = _state.value.recordedRelativePath
        if (!rel.isNullOrBlank()) {
            val file = File(context.filesDir, rel)
            if (file.exists()) file.delete()
        }
        _state.value = RecorderUiState()
    }

    fun togglePlayback(relativePath: String) {
        if (_playingPath.value == relativePath) {
            stopPlayback()
            return
        }
        stopPlayback()
        val file = File(context.filesDir, relativePath)
        if (!file.exists()) return

        try {
            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stopPlayback()
                }
                prepare()
                start()
            }
            previewPlayer = player
            _playingPath.value = relativePath
        } catch (_: Exception) {
            stopPlayback()
        }
    }

    fun stopPlayback() {
        runCatching {
            previewPlayer?.stop()
            previewPlayer?.release()
        }
        previewPlayer = null
        _playingPath.value = null
    }

    fun resetSessionState() {
        if (_state.value.isRecording) {
            stopRecording()
        }
        stopPlayback()
        _state.value = RecorderUiState()
    }

    @Suppress("DEPRECATION")
    private fun createMediaRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }
}