package com.hifzhuna.app.ui.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import com.hifzhuna.app.data.remote.drive.HifzhunaSyncState
import com.hifzhuna.app.domain.repository.AudioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val profileDao: ProfileDao,
    private val audioRepository: AudioRepository
) : ViewModel() {

    val displayState: StateFlow<DisplayPreferencesUiState> =
        profileDao.observeActiveProfile()
            .combine(profileDao.observeAllProfiles()) { active, _ ->
                val pref = active?.preference
                DisplayPreferencesUiState(
                    activeProfileName = active?.profile?.name.orEmpty(),
                    isDarkMode = pref?.isDarkMode ?: false,
                    showTranslation = pref?.showTranslation ?: false,
                    arabicFontSizeSp = pref?.arabicFontSizeSp ?: 26f,
                    translationFontSizeSp = pref?.translationFontSizeSp ?: 14f
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = DisplayPreferencesUiState()
            )

    val offlineAudioState: StateFlow<OfflineAudioUiState> = combine(
        audioRepository.observeSurahAudioSummaries(),
        audioRepository.observeDownloadWork()
    ) { summaries, workInfo ->
        val totalAyahs = summaries.sumOf { it.totalAyahs }.takeIf { it > 0 } ?: 6236
        val downloadedAyahs = summaries.sumOf { it.downloadedAyahs }
        val downloadedBytes = summaries.sumOf { it.downloadedBytes }

        val state = when {
            workInfo?.state == WorkInfo.State.RUNNING || workInfo?.state == WorkInfo.State.ENQUEUED ->
                OfflineAudioState.DOWNLOADING
            workInfo?.state == WorkInfo.State.FAILED ->
                OfflineAudioState.ERROR
            downloadedAyahs >= totalAyahs && totalAyahs > 0 ->
                OfflineAudioState.COMPLETED
            downloadedAyahs > 0 ->
                OfflineAudioState.PAUSED
            else ->
                OfflineAudioState.NOT_DOWNLOADED
        }

        OfflineAudioUiState(
            state = state,
            downloadedAyahCount = downloadedAyahs,
            totalAyahCount = totalAyahs,
            downloadedSizeLabel = formatMegabytes(downloadedBytes),
            totalSizeLabel = "~450 MB",
            errorMessage = if (state == OfflineAudioState.ERROR) {
                "Sebagian unduhan gagal. Periksa koneksi internet lalu lanjutkan."
            } else {
                null
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = OfflineAudioUiState()
    )

    fun setDarkMode(enabled: Boolean) = updatePreference { it.copy(isDarkMode = enabled) }
    fun setShowTranslation(enabled: Boolean) = updatePreference { it.copy(showTranslation = enabled) }
    fun setArabicFontSize(sizeSp: Float) = updatePreference { it.copy(arabicFontSizeSp = sizeSp) }
    fun setTranslationFontSize(sizeSp: Float) = updatePreference { it.copy(translationFontSizeSp = sizeSp) }

    fun startAllAudioDownload() = audioRepository.enqueueAllQuranDownload(replaceExisting = false)
    fun pauseAllAudioDownload() = audioRepository.pauseAllDownloads()
    fun deleteAllOfflineAudio() {
        viewModelScope.launch { audioRepository.deleteAllCache() }
    }

    private fun updatePreference(transform: (ProfilePreferenceEntity) -> ProfilePreferenceEntity) {
        viewModelScope.launch {
            val active = profileDao.getActiveProfile() ?: return@launch
            val current = displayState.value
            val base = ProfilePreferenceEntity(
                profileId = active.id,
                isDarkMode = current.isDarkMode,
                showTranslation = current.showTranslation,
                arabicFontSizeSp = current.arabicFontSizeSp,
                translationFontSizeSp = current.translationFontSizeSp
            )
            profileDao.upsertPreference(transform(base))
        }
    }

    private fun formatMegabytes(bytes: Long): String {
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    companion object {
        fun mergeSettingsUiState(
            display: DisplayPreferencesUiState,
            audio: OfflineAudioUiState,
            sync: HifzhunaSyncUiState
        ): SettingsUiState {
            val (op, progress, msg, err) = when (val s = sync.syncState) {
                is HifzhunaSyncState.Idle -> Quad(
                    DriveSyncOperation.IDLE, null, null, sync.authErrorMessage
                )
                is HifzhunaSyncState.Running -> Quad(
                    DriveSyncOperation.BACKING_UP,
                    (s.persen / 100f).coerceIn(0f, 1f),
                    "${s.tahap} (${s.persen}%)",
                    null
                )
                is HifzhunaSyncState.Success -> Quad(
                    DriveSyncOperation.IDLE, null, s.pesan, null
                )
                is HifzhunaSyncState.Error -> Quad(
                    DriveSyncOperation.IDLE, null, null, s.pesan
                )
            }
            return SettingsUiState(
                driveBackup = DriveBackupUiState(
                    isGoogleAccountLinked = sync.isAccountLinked,
                    linkedAccountEmail = sync.accountEmail,
                    lastBackupLabel = sync.lastBackupLabel,
                    operation = if (sync.isAuthorizing) DriveSyncOperation.LINKING else op,
                    progress = progress,
                    statusMessage = msg,
                    errorMessage = err
                ),
                display = display,
                offlineAudio = audio
            )
        }
    }

    private data class Quad(
        val op: DriveSyncOperation,
        val progress: Float?,
        val msg: String?,
        val err: String?
    )
}