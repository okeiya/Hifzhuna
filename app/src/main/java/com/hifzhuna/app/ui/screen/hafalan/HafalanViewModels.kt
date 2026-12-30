package com.hifzhuna.app.ui.screen.hafalan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.domain.repository.AudioRepository
import com.hifzhuna.app.domain.repository.HafalanRepository
import com.hifzhuna.app.domain.usecase.BuildAyahAnnotatedStringUseCase
import com.hifzhuna.app.domain.usecase.TajwidColorRange
import com.hifzhuna.app.service.audio.HafalanAudioRecorder
import com.hifzhuna.app.service.audio.PlayAudioRequestResult
import com.hifzhuna.app.service.audio.QuranAudioPlayer
import com.hifzhuna.app.service.worker.AudioDownloadWorker
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.ui.components.MissingAudioDialogState
import com.hifzhuna.app.ui.screen.mushaf.MushafAyahItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class HafalanListViewModel @Inject constructor(
    hafalanRepository: HafalanRepository,
    private val audioRepository: AudioRepository,
    private val quranAudioPlayer: QuranAudioPlayer
) : ViewModel() {

    private val loopTargetIdsFlow = MutableStateFlow<Set<Long>>(emptySet())
    private val playingTargetIdFlow = MutableStateFlow<Long?>(null)
    private val missingAudioDialogFlow = MutableStateFlow<MissingAudioDialogState?>(null)

    private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.forLanguageTag("id-ID"))

    val uiState: StateFlow<HafalanListUiState> = combine(
        hafalanRepository.observeTargetsForActiveProfile(),
        playingTargetIdFlow,
        quranAudioPlayer.playbackState,
        loopTargetIdsFlow,
        combine(missingAudioDialogFlow, audioRepository.observeDownloadWork()) { dialog, workInfo ->
            if (dialog != null && workInfo != null && workInfo.state == WorkInfo.State.RUNNING) {
                val done = workInfo.progress.getInt(AudioDownloadWorker.PROGRESS_COMPLETED, 0)
                val total = workInfo.progress.getInt(AudioDownloadWorker.PROGRESS_TOTAL, dialog.missingCount)
                    .coerceAtLeast(1)
                dialog.copy(
                    isDownloading = true,
                    completedCount = done,
                    downloadProgress = done.toFloat() / total.toFloat()
                )
            } else if (dialog != null && dialog.isDownloading && workInfo?.state == WorkInfo.State.SUCCEEDED) {
                null
            } else {
                dialog
            }
        }
    ) { targets, playingTargetId, playback, loopIds, dialog ->
        HafalanListUiState(
            isLoading = false,
            targets = targets.map { rel ->
                val t = rel.target
                val startStr = LocalDate.ofEpochDay(t.startEpochDay).format(dateFormatter)
                val endStr = LocalDate.ofEpochDay(t.targetEndEpochDay).format(dateFormatter)
                HafalanTargetCardItem(
                    id = t.id,
                    surahId = t.surahId,
                    surahName = rel.surah.nameLatin,
                    startAyah = t.startAyah,
                    endAyah = t.endAyah,
                    durationDays = t.durationDays,
                    periodLabel = "$startStr – $endStr",
                    status = t.status,
                    lastScore = t.lastScore
                )
            },
            playingTargetId = playingTargetId,
            isPlayingAudio = playback.isPlaying,
            loopEnabledTargetIds = loopIds,
            missingAudioDialog = dialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HafalanListUiState(isLoading = true)
    )

    fun playTargetAudio(item: HafalanTargetCardItem) {
        viewModelScope.launch {
            val enableLoop = item.id in loopTargetIdsFlow.value
            when (
                val result = quranAudioPlayer.playAyahRange(
                    surahId = item.surahId,
                    startAyah = item.startAyah,
                    endAyah = item.endAyah,
                    enableLoop = enableLoop
                )
            ) {
                PlayAudioRequestResult.Started -> {
                    playingTargetIdFlow.value = item.id
                }
                is PlayAudioRequestResult.MissingOfflineFiles -> {
                    missingAudioDialogFlow.value = MissingAudioDialogState(
                        surahId = item.surahId,
                        surahName = item.surahName,
                        startAyah = item.startAyah,
                        endAyah = item.endAyah,
                        missingCount = result.missingAyahNumbers.size
                    )
                }
            }
        }
    }

    fun stopTargetAudio() {
        viewModelScope.launch {
            quranAudioPlayer.stop()
            playingTargetIdFlow.value = null
        }
    }

    fun toggleLoop(targetId: Long) {
        val nextSet = loopTargetIdsFlow.value.let { current ->
            if (targetId in current) current - targetId else current + targetId
        }
        loopTargetIdsFlow.value = nextSet
        if (playingTargetIdFlow.value == targetId) {
            viewModelScope.launch {
                quranAudioPlayer.setLoopEnabled(targetId in nextSet)
            }
        }
    }

    fun confirmDownloadMissingAudio() {
        val dialog = missingAudioDialogFlow.value ?: return
        missingAudioDialogFlow.value = dialog.copy(isDownloading = true)
        audioRepository.enqueueAyahRangeDownload(
            surahId = dialog.surahId,
            startAyah = dialog.startAyah,
            endAyah = dialog.endAyah
        )
    }

    fun dismissMissingAudioDialog() {
        missingAudioDialogFlow.value = null
    }
}

@HiltViewModel
class TambahTargetViewModel @Inject constructor(
    private val hafalanRepository: HafalanRepository
) : ViewModel() {

    private val formState = MutableStateFlow(TambahTargetUiState())

    val uiState: StateFlow<TambahTargetUiState> = combine(
        hafalanRepository.observeAllSurahs(),
        formState
    ) { surahs, form ->
        val options = surahs.map { TargetSurahOption(it.id, it.nameLatin, it.ayahCount) }
        val selected = form.selectedSurah ?: options.firstOrNull()
        form.copy(
            surahOptions = options,
            selectedSurah = selected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TambahTargetUiState()
    )

    fun selectSurah(option: TargetSurahOption) {
        formState.update {
            it.copy(
                selectedSurah = option,
                startAyahInput = "1",
                endAyahInput = option.ayahCount.toString(),
                validationError = null
            )
        }
    }

    fun onStartAyahChange(value: String) {
        formState.update { it.copy(startAyahInput = value.filter(Char::isDigit), validationError = null) }
    }

    fun onEndAyahChange(value: String) {
        formState.update { it.copy(endAyahInput = value.filter(Char::isDigit), validationError = null) }
    }

    fun onDurationOptionSelect(option: TargetDurationOption) {
        formState.update { it.copy(selectedDurationOption = option, validationError = null) }
    }

    fun onCustomDaysChange(value: String) {
        formState.update { it.copy(customDaysInput = value.filter(Char::isDigit), validationError = null) }
    }

    fun onReminderEnabledChange(enabled: Boolean) {
        formState.update { it.copy(reminderEnabled = enabled) }
    }

    fun onReminderTimeChange(hour: Int, minute: Int) {
        formState.update { it.copy(reminderHour = hour, reminderMinute = minute) }
    }

    fun saveTarget(onSuccess: () -> Unit) {
        val current = uiState.value
        val surah = current.selectedSurah ?: return
        val start = current.startAyahInput.toIntOrNull()
        val end = current.endAyahInput.toIntOrNull()
        val days = current.resolvedDurationDays

        val error = when {
            start == null || end == null -> "Nomor ayat harus diisi dengan angka valid."
            start < 1 || end > surah.ayahCount -> "Rentang ayat harus antara 1 hingga ${surah.ayahCount}."
            start > end -> "Ayat awal tidak boleh lebih besar dari ayat akhir."
            days == null || days < 1 -> "Durasi hari target minimal 1 hari."
            else -> null
        }

        if (error != null) {
            formState.update { it.copy(validationError = error) }
            return
        }

        viewModelScope.launch {
            formState.update { it.copy(isSubmitting = true, validationError = null) }
            hafalanRepository.createTarget(
                surahId = surah.id,
                startAyah = start!!,
                endAyah = end!!,
                durationDays = days!!,
                reminderEnabled = current.reminderEnabled,
                reminderHour = current.reminderHour,
                reminderMinute = current.reminderMinute
            )
            formState.update { it.copy(isSubmitting = false) }
            onSuccess()
        }
    }
}

@HiltViewModel
class HafalanDetailViewModel @Inject constructor(
    private val hafalanRepository: HafalanRepository,
    private val audioRecorder: HafalanAudioRecorder
) : ViewModel() {

    private val targetIdFlow = MutableStateFlow<Long?>(null)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd MMM", Locale.forLanguageTag("id-ID"))
    private val timestampFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HafalanDetailUiState> = targetIdFlow
        .flatMapLatest { tId ->
            if (tId == null) flowOf(null) else hafalanRepository.observeTargetDetail(tId)
        }
        .combine(audioRecorder.playingPath) { detail, playingPath ->
            if (detail == null) {
                HafalanDetailUiState(isLoading = true)
            } else {
                val t = detail.target
                val startStr = LocalDate.ofEpochDay(t.startEpochDay).format(shortDateFormatter)
                val endStr = LocalDate.ofEpochDay(t.targetEndEpochDay).format(shortDateFormatter)
                HafalanDetailUiState(
                    isLoading = false,
                    targetId = t.id,
                    surahId = t.surahId,
                    surahName = detail.surah.nameLatin,
                    startAyah = t.startAyah,
                    endAyah = t.endAyah,
                    durationDays = t.durationDays,
                    periodLabel = "$startStr – $endStr",
                    status = t.status,
                    lastScore = t.lastScore,
                    reminderLabel = if (t.reminderEnabled) {
                        String.format(Locale.US, "Setiap hari pukul %02d:%02d", t.reminderHour, t.reminderMinute)
                    } else {
                        "Pengingat nonaktif"
                    },
                    submissions = detail.submissions
                        .sortedByDescending { it.submittedAt }
                        .map { sub ->
                            val dt = Instant.ofEpochMilli(sub.submittedAt).atZone(ZoneId.systemDefault())
                            val sec = (sub.audioDurationMs / 1000L).coerceAtLeast(0L)
                            HafalanSubmissionHistoryItem(
                                id = sub.id,
                                submittedAtLabel = timestampFormatter.format(dt),
                                totalScore = sub.totalScore,
                                resultStatus = sub.resultStatus,
                                fluencyScore = sub.fluencyScore,
                                accuracyScore = sub.accuracyScore,
                                maddScore = sub.maddScore,
                                tajwidScore = sub.tajwidScore,
                                notes = sub.notes,
                                audioRelativePath = sub.audioRelativePath,
                                audioDurationLabel = String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60)
                            )
                        },
                    playingSubmissionAudioPath = playingPath
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = HafalanDetailUiState(isLoading = true)
        )

    fun loadTarget(targetId: Long) {
        targetIdFlow.value = targetId
    }

    fun toggleSubmissionAudio(path: String) {
        audioRecorder.togglePlayback(path)
    }

    fun deleteTarget(targetId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            audioRecorder.stopPlayback()
            hafalanRepository.deleteTarget(targetId)
            onDeleted()
        }
    }

    override fun onCleared() {
        audioRecorder.stopPlayback()
        super.onCleared()
    }
}

@HiltViewModel
class SetorHafalanViewModel @Inject constructor(
    private val hafalanRepository: HafalanRepository,
    private val profileDao: ProfileDao,
    private val audioRecorder: HafalanAudioRecorder,
    private val annotatedStringUseCase: BuildAyahAnnotatedStringUseCase
) : ViewModel() {

    private val formFlow = MutableStateFlow(SetorHafalanUiState(isLoading = true))

    val uiState: StateFlow<SetorHafalanUiState> = combine(
        formFlow,
        audioRecorder.state,
        audioRecorder.playingPath
    ) { form, rec, playingPath ->
        form.copy(
            isRecording = rec.isRecording,
            recordingElapsedMs = rec.elapsedMs,
            recordedRelativePath = rec.recordedRelativePath,
            recordedDurationMs = rec.recordedDurationMs,
            recorderError = rec.errorMessage,
            isPlayingPreview = playingPath != null && playingPath == rec.recordedRelativePath
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SetorHafalanUiState(isLoading = true)
    )

    fun loadTarget(targetId: Long) {
        audioRecorder.resetSessionState()
        viewModelScope.launch {
            val active = profileDao.getActiveProfile()
            var loaded = false
            hafalanRepository.observeTargetDetail(targetId).collect { detail ->
                if (!loaded && detail != null) {
                    loaded = true
                    val ayahs = hafalanRepository.getAyahsForTarget(
                        surahId = detail.target.surahId,
                        startAyah = detail.target.startAyah,
                        endAyah = detail.target.endAyah
                    )
                    formFlow.update {
                        it.copy(
                            isLoading = false,
                            targetId = targetId,
                            surahName = detail.surah.nameLatin,
                            startAyah = detail.target.startAyah,
                            endAyah = detail.target.endAyah,
                            targetAyahs = ayahs.map { rel ->
                                MushafAyahItem(
                                    ayahId = rel.ayah.id,
                                    surahId = rel.ayah.surahId,
                                    ayahNumber = rel.ayah.ayahNumber,
                                    page = rel.ayah.page,
                                    juz = rel.ayah.juz,
                                    textArabic = rel.ayah.textArabic,
                                    textIndonesian = rel.ayah.textIndonesian,
                                    wordBoundaries = annotatedStringUseCase.parseWordRangesString(rel.ayah.wordRanges),
                                    tajwidSpans = rel.tajwidSpans.map { sp ->
                                        TajwidColorRange(sp.startIndex, sp.endIndex, sp.ruleType)
                                    }
                                )
                            },
                            arabicFontSizeSp = if (active != null) 24f else 24f
                        )
                    }
                }
            }
        }
    }

    fun startRecording() {
        viewModelScope.launch {
            val activeId = profileDao.getActiveProfile()?.id ?: 1L
            audioRecorder.startRecording(activeId)
        }
    }

    fun stopRecording() = audioRecorder.stopRecording()
    fun discardRecording() = audioRecorder.discardRecording()

    fun togglePreviewPlayback() {
        val path = uiState.value.recordedRelativePath ?: return
        audioRecorder.togglePlayback(path)
    }

    fun setFluencyScore(score: Int) = formFlow.update { it.copy(fluencyScore = score) }
    fun setAccuracyScore(score: Int) = formFlow.update { it.copy(accuracyScore = score) }
    fun setMaddScore(score: Int) = formFlow.update { it.copy(maddScore = score) }
    fun setTajwidScore(score: Int) = formFlow.update { it.copy(tajwidScore = score) }
    fun setStatus(status: HafalanStatus) = formFlow.update { it.copy(selectedStatus = status) }
    fun setNotes(notes: String) = formFlow.update { it.copy(notes = notes) }

    fun saveSubmission(onSaved: () -> Unit) {
        val current = uiState.value
        if (current.isSaving || current.isRecording) return
        viewModelScope.launch {
            formFlow.update { it.copy(isSaving = true) }
            audioRecorder.stopPlayback()
            hafalanRepository.submitHafalan(
                targetId = current.targetId,
                audioRelativePath = current.recordedRelativePath,
                audioDurationMs = current.recordedDurationMs,
                fluencyScore = current.fluencyScore,
                accuracyScore = current.accuracyScore,
                maddScore = current.maddScore,
                tajwidScore = current.tajwidScore,
                resultStatus = current.selectedStatus,
                notes = current.notes
            )
            formFlow.update { it.copy(isSaving = false) }
            onSaved()
        }
    }
}