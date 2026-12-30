package com.hifzhuna.app.ui.screen.home

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.domain.model.HafalanStatus

@Immutable
data class HomeProfileItem(
    val id: Long,
    val name: String,
    val avatarColorHex: String,
    val isActive: Boolean
)

@Immutable
data class HomeActiveTargetPreview(
    val targetId: Long,
    val surahName: String,
    val startAyah: Int,
    val endAyah: Int,
    val status: HafalanStatus
)

@Immutable
data class HomeTargetSummary(
    val totalTargets: Int = 0,
    val belumDicekCount: Int = 0,
    val ulangiCount: Int = 0,
    val murojaahCount: Int = 0,
    val lulusCount: Int = 0,
    val averageScore: Int? = null,
    val highlightedTarget: HomeActiveTargetPreview? = null
)

@Immutable
data class HomeLastReadItem(
    val surahId: Int,
    val surahName: String,
    val ayahNumber: Int,
    val updatedAtLabel: String
)

@Immutable
data class HomeBookmarkItem(
    val id: Long,
    val surahId: Int,
    val ayahId: Int,
    val surahName: String,
    val ayahNumber: Int
)

@Immutable
data class HomeUiState(
    val isLoading: Boolean = false,
    val profiles: List<HomeProfileItem> = emptyList(),
    val activeProfileName: String = "",
    val targetSummary: HomeTargetSummary = HomeTargetSummary(),
    val lastRead: HomeLastReadItem? = null,
    val bookmarks: List<HomeBookmarkItem> = emptyList(),
    val isAddProfileDialogVisible: Boolean = false,
    val newProfileNameInput: String = "",
    val addProfileError: String? = null,
    val editingProfile: HomeProfileItem? = null,
    val editProfileNameInput: String = "",
    val editProfileError: String? = null,
    val deletingProfile: HomeProfileItem? = null
)