package com.hifzhuna.app.ui.screen.mushaf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzhuna.app.data.local.db.dao.SurahDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MushafIndexViewModel @Inject constructor(
    surahDao: SurahDao
) : ViewModel() {

    private val selectedTabFlow = MutableStateFlow(MushafIndexTab.SURAH)
    private val searchQueryFlow = MutableStateFlow("")

    val uiState: StateFlow<MushafIndexUiState> = combine(
        surahDao.observeAllSurahs(),
        surahDao.observeJuzSummaries(),
        selectedTabFlow,
        searchQueryFlow
    ) { surahs, juzs, tab, query ->
        MushafIndexUiState(
            isLoading = false,
            selectedTab = tab,
            searchQuery = query,
            surahs = surahs.map {
                SurahItem(
                    id = it.id,
                    nameLatin = it.nameLatin,
                    nameArabic = it.nameArabic,
                    nameIndonesian = it.nameIndonesian,
                    revelationType = it.revelationType,
                    ayahCount = it.ayahCount
                )
            },
            juzs = juzs.map {
                JuzItem(
                    juzNumber = it.juz,
                    startSurahId = it.startSurahId,
                    startAyahNumber = it.startAyahNumber,
                    startSurahName = it.startSurahName,
                    surahRangeLabel = "Mulai ${it.startSurahName} Ayat ${it.startAyahNumber}",
                    ayahCount = it.ayahCount
                )
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MushafIndexUiState(isLoading = true)
    )

    fun selectTab(tab: MushafIndexTab) {
        selectedTabFlow.value = tab
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }
}