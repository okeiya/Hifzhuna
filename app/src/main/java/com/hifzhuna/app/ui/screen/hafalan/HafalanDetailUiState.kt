package com.hifzhuna.app.ui.screen.hafalan

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.domain.model.HafalanStatus

@Immutable
data class HafalanSubmissionHistoryItem(
    val id: Long,
    val submittedAtLabel: String,
    val totalScore: Int,
    val resultStatus: HafalanStatus,
    val fluencyScore: Int,
    val accuracyScore: Int,
    val maddScore: Int,
    val tajwidScore: Int,
    val notes: String,
    val audioRelativePath: String?,
    val audioDurationLabel: String
)

@Immutable
data class HafalanDetailUiState(
    val isLoading: Boolean = false,
    val targetId: Long = 0L,
    val surahId: Int = 1,
    val surahName: String = "",
    val startAyah: Int = 1,
    val endAyah: Int = 1,
    val durationDays: Int = 7,
    val periodLabel: String = "",
    val status: HafalanStatus = HafalanStatus.BELUM_DICEK,
    val lastScore: Int? = null,
    val reminderLabel: String = "",
    val submissions: List<HafalanSubmissionHistoryItem> = emptyList(),
    val playingSubmissionAudioPath: String? = null
)