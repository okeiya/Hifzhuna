package com.hifzhuna.app.ui.screen.settings

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.BuildConfig

enum class DriveSyncOperation {
    IDLE,
    LINKING,
    BACKING_UP,
    RESTORING
}

enum class OfflineAudioState {
    NOT_DOWNLOADED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    ERROR
}

@Immutable
data class DriveBackupUiState(
    val isGoogleAccountLinked: Boolean = false,
    val linkedAccountEmail: String? = null,
    val lastBackupLabel: String? = null,
    val operation: DriveSyncOperation = DriveSyncOperation.IDLE,
    val progress: Float? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
) {
    val isBusy: Boolean
        get() = operation != DriveSyncOperation.IDLE
}

@Immutable
data class DisplayPreferencesUiState(
    val activeProfileName: String = "",
    val isDarkMode: Boolean = false,
    val showTranslation: Boolean = false,
    val arabicFontSizeSp: Float = 26f,
    val translationFontSizeSp: Float = 14f
)

@Immutable
data class OfflineAudioUiState(
    val state: OfflineAudioState = OfflineAudioState.NOT_DOWNLOADED,
    val downloadedAyahCount: Int = 0,
    val totalAyahCount: Int = 6236,
    val downloadedSizeLabel: String = "0 MB",
    val totalSizeLabel: String = "0 MB",
    val errorMessage: String? = null
) {
    val progressFraction: Float
        get() = if (totalAyahCount > 0) {
            (downloadedAyahCount.toFloat() / totalAyahCount.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}

@Immutable
data class SettingsUiState(
    val driveBackup: DriveBackupUiState = DriveBackupUiState(),
    val display: DisplayPreferencesUiState = DisplayPreferencesUiState(),
    val offlineAudio: OfflineAudioUiState = OfflineAudioUiState(),
    val appVersion: String = BuildConfig.VERSION_NAME
)