package com.hifzhuna.app.ui.screen.tajwid

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.domain.model.TajwidRuleType

@Immutable
data class TajwidMaterialItem(
    val id: Int,
    val category: String,
    val title: String,
    val summary: String,
    val explanation: String,
    val ruleType: TajwidRuleType?,
    val exampleArabic: String,
    val exampleHighlightStart: Int,
    val exampleHighlightEnd: Int,
    val exampleReference: String,
    val exampleNote: String
)

@Immutable
data class TajwidListUiState(
    val isLoading: Boolean = false,
    val materials: List<TajwidMaterialItem> = emptyList()
)

@Immutable
data class TajwidDetailUiState(
    val isLoading: Boolean = false,
    val material: TajwidMaterialItem? = null
)