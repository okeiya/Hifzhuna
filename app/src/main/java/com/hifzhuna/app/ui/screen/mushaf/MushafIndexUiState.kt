package com.hifzhuna.app.ui.screen.mushaf

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.domain.model.RevelationType

enum class MushafIndexTab(val label: String) {
    SURAH("Surah"),
    JUZ("Juz")
}

@Immutable
data class SurahItem(
    val id: Int,
    val nameLatin: String,
    val nameArabic: String,
    val nameIndonesian: String,
    val revelationType: RevelationType,
    val ayahCount: Int
)

@Immutable
data class JuzItem(
    val juzNumber: Int,
    val startSurahId: Int,
    val startAyahNumber: Int,
    val startSurahName: String,
    val surahRangeLabel: String,
    val ayahCount: Int
)

@Immutable
data class MushafIndexUiState(
    val isLoading: Boolean = false,
    val selectedTab: MushafIndexTab = MushafIndexTab.SURAH,
    val searchQuery: String = "",
    val surahs: List<SurahItem> = emptyList(),
    val juzs: List<JuzItem> = emptyList()
) {
    val filteredSurahs: List<SurahItem>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return surahs
            return surahs.filter { surah ->
                surah.nameLatin.contains(q, ignoreCase = true) ||
                        surah.nameIndonesian.contains(q, ignoreCase = true) ||
                        surah.id.toString() == q ||
                        surah.id.toString().startsWith(q)
            }
        }

    val filteredJuzs: List<JuzItem>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return juzs
            return juzs.filter { juz ->
                val juzTitle = "Juz ${juz.juzNumber}"
                juzTitle.contains(q, ignoreCase = true) ||
                        juz.juzNumber.toString() == q ||
                        juz.startSurahName.contains(q, ignoreCase = true) ||
                        juz.surahRangeLabel.contains(q, ignoreCase = true)
            }
        }
}