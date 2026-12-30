package com.hifzhuna.app.ui.screen.hafalan

import androidx.compose.runtime.Immutable

enum class TargetDurationOption(val label: String, val days: Int?) {
    DAYS_3("3 Hari", 3),
    DAYS_7("7 Hari", 7),
    DAYS_15("15 Hari", 15),
    DAYS_30("30 Hari", 30),
    CUSTOM("Custom", null)
}

@Immutable
data class TargetSurahOption(
    val id: Int,
    val nameLatin: String,
    val ayahCount: Int
)

@Immutable
data class TambahTargetUiState(
    val surahOptions: List<TargetSurahOption> = emptyList(),
    val selectedSurah: TargetSurahOption? = null,
    val startAyahInput: String = "1",
    val endAyahInput: String = "7",
    val selectedDurationOption: TargetDurationOption = TargetDurationOption.DAYS_7,
    val customDaysInput: String = "10",
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 5,
    val reminderMinute: Int = 30,
    val isSubmitting: Boolean = false,
    val validationError: String? = null
) {
    val resolvedDurationDays: Int?
        get() = selectedDurationOption.days ?: customDaysInput.toIntOrNull()?.takeIf { it > 0 }
}