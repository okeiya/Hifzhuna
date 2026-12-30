package com.hifzhuna.app.ui.screen.mushaf

import androidx.compose.runtime.Immutable
import com.hifzhuna.app.domain.model.MushafMode
import com.hifzhuna.app.domain.model.RevelationType
import com.hifzhuna.app.domain.usecase.TajwidColorRange
import com.hifzhuna.app.domain.usecase.WordBoundary

@Immutable
data class MushafSurahHeader(
    val id: Int,
    val nameLatin: String,
    val nameArabic: String,
    val nameIndonesian: String,
    val revelationType: RevelationType,
    val ayahCount: Int
)

@Immutable
data class MushafAyahItem(
    val ayahId: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val page: Int,
    val juz: Int,
    val textArabic: String,
    val textIndonesian: String,
    val wordBoundaries: List<WordBoundary>,
    val tajwidSpans: List<TajwidColorRange>,
    val isBookmarked: Boolean = false,
    val isLastRead: Boolean = false,
    val isAudioDownloaded: Boolean = false
)

@Immutable
data class MushafSurahSection(
    val surah: MushafSurahHeader,
    val ayahs: List<MushafAyahItem>
) {
    fun shouldShowBasmalahHeader(basmalahText: String): Boolean {
        // Surah 1 (Al-Fatihah) basmalah merupakan ayat ke-1; Surah 9 (At-Taubah) tanpa basmalah
        return surah.id != 1 && surah.id != 9 && basmalahText.isNotBlank()
    }
}

@Immutable
data class AudioDownloadOffer(
    val surahId: Int,
    val ayahId: Int,
    val ayahNumber: Int,
    val surahNameLatin: String
)

@Immutable
data class MushafReaderUiState(
    val isLoading: Boolean = false,
    val sections: List<MushafSurahSection> = emptyList(),
    val basmalahText: String = "",
    val selectedMode: MushafMode = MushafMode.NORMAL,
    val lastTahfidzMode: MushafMode = MushafMode.TAHFIDZ_1,
    val showTranslationSetting: Boolean = false,
    val arabicFontSizeSp: Float = 26f,
    val translationFontSizeSp: Float = 14f,
    val initialSurahId: Int = 1,
    val initialScrollAyahNumber: Int = 1,
    val hasMoreNextSurahs: Boolean = true,
    val peekedWords: Set<Pair<Int, Int>> = emptySet(),
    val activePlayingAyahId: Int? = null,
    val selectedAyahForMenu: MushafAyahItem? = null,
    val audioDownloadOffer: AudioDownloadOffer? = null
)