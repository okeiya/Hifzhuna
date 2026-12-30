package com.hifzhuna.app.ui.screen.hafalan

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.core.common.HafalanScoreCalculator
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.ui.screen.mushaf.MushafAyahItem

@Immutable
data class SetorHafalanUiState(
    val isLoading: Boolean = false,
    val targetId: Long = 0L,
    val surahName: String = "",
    val startAyah: Int = 1,
    val endAyah: Int = 1,
    val targetAyahs: List<MushafAyahItem> = emptyList(),
    val arabicFontSizeSp: Float = 24f,
    // Rekaman audio paralel (.m4a)
    val isRecording: Boolean = false,
    val recordingElapsedMs: Long = 0L,
    val recordedRelativePath: String? = null,
    val recordedDurationMs: Long = 0L,
    val isPlayingPreview: Boolean = false,
    val recorderError: String? = null,
    // 4 kriteria skor (1..3)
    val fluencyScore: Int = 2,
    val accuracyScore: Int = 2,
    val maddScore: Int = 2,
    val tajwidScore: Int = 2,
    // Status default ULANGI sesuai spesifikasi
    val selectedStatus: HafalanStatus = HafalanStatus.ULANGI,
    val notes: String = "",
    val isSaving: Boolean = false
) {
    val computedTotalScore: Int
        get() = HafalanScoreCalculator.calculate(
            fluencyScore = fluencyScore,
            accuracyScore = accuracyScore,
            maddScore = maddScore,
            tajwidScore = tajwidScore
        )
}