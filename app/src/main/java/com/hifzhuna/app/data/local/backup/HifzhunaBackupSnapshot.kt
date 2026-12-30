package com.hifzhuna.app.data.local.backup

import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.domain.model.MushafMode
import kotlinx.serialization.Serializable

@Serializable
data class HifzhunaBackupSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtMillis: Long,
    val profiles: List<BackupProfile> = emptyList(),
    val preferences: List<BackupProfilePreference> = emptyList(),
    val lastReads: List<BackupLastRead> = emptyList(),
    val bookmarks: List<BackupBookmark> = emptyList(),
    val hafalanTargets: List<BackupHafalanTarget> = emptyList(),
    val hafalanSubmissions: List<BackupHafalanSubmission> = emptyList(),
    val recordingFiles: List<BackupRecordingMetadata> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class BackupProfile(
    val id: Long,
    val name: String,
    val avatarColorHex: String,
    val isActive: Boolean,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupProfilePreference(
    val profileId: Long,
    val isDarkMode: Boolean,
    val showTranslation: Boolean,
    val arabicFontSizeSp: Float,
    val translationFontSizeSp: Float,
    val lastMushafMode: MushafMode
)

@Serializable
data class BackupLastRead(
    val profileId: Long,
    val surahId: Int,
    val ayahId: Int,
    val ayahNumber: Int,
    val updatedAt: Long
)

@Serializable
data class BackupBookmark(
    val id: Long,
    val profileId: Long,
    val surahId: Int,
    val ayahId: Int,
    val ayahNumber: Int,
    val createdAt: Long
)

@Serializable
data class BackupHafalanTarget(
    val id: Long,
    val profileId: Long,
    val surahId: Int,
    val startAyah: Int,
    val endAyah: Int,
    val durationDays: Int,
    val startEpochDay: Long,
    val targetEndEpochDay: Long,
    val status: HafalanStatus,
    val lastScore: Int?,
    val reminderEnabled: Boolean,
    val reminderHour: Int,
    val reminderMinute: Int,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class BackupHafalanSubmission(
    val id: Long,
    val targetId: Long,
    val profileId: Long,
    val audioRelativePath: String?,
    val audioDurationMs: Long,
    val fluencyScore: Int,
    val accuracyScore: Int,
    val maddScore: Int,
    val tajwidScore: Int,
    val totalScore: Int,
    val resultStatus: HafalanStatus,
    val notes: String,
    val submittedAt: Long
)

@Serializable
data class BackupRecordingMetadata(
    val relativePath: String,
    val fileName: String,
    val sizeBytes: Long,
    val modifiedAt: Long
)