package com.hifzhuna.app.ui.screen.hafalan

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.ui.components.MissingAudioDialogState

@Immutable
data class HafalanTargetCardItem(
    val id: Long,
    val surahId: Int,
    val surahName: String,
    val startAyah: Int,
    val endAyah: Int,
    val durationDays: Int,
    val periodLabel: String,
    val status: HafalanStatus,
    val lastScore: Int?
)

@Immutable
data class HafalanListUiState(
    val isLoading: Boolean = false,
    val targets: List<HafalanTargetCardItem> = emptyList(),
    val playingTargetId: Long? = null,
    val isPlayingAudio: Boolean = false,
    val loopEnabledTargetIds: Set<Long> = emptySet(),
    val missingAudioDialog: MissingAudioDialogState? = null
)