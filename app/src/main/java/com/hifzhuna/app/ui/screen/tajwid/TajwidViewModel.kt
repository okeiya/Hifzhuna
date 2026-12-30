package com.hifzhuna.app.ui.screen.tajwid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzhuna.app.data.local.db.dao.TajwidDao
import com.hifzhuna.app.data.local.db.entity.TajwidMaterialEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TajwidViewModel @Inject constructor(
    private val tajwidDao: TajwidDao
) : ViewModel() {

    val listUiState: StateFlow<TajwidListUiState> =
        tajwidDao.observeAllMaterials()
            .map { entities ->
                TajwidListUiState(
                    isLoading = false,
                    materials = entities.map { it.toUiItem() }
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = TajwidListUiState(isLoading = true)
            )

    private val _detailUiState = MutableStateFlow(TajwidDetailUiState(isLoading = true))
    val detailUiState: StateFlow<TajwidDetailUiState> = _detailUiState.asStateFlow()

    fun loadMaterialDetail(materialId: Int) {
        viewModelScope.launch {
            _detailUiState.value = TajwidDetailUiState(isLoading = true)
            val entity = tajwidDao.getMaterialById(materialId)
            _detailUiState.value = TajwidDetailUiState(
                isLoading = false,
                material = entity?.toUiItem()
            )
        }
    }

    private fun TajwidMaterialEntity.toUiItem(): TajwidMaterialItem =
        TajwidMaterialItem(
            id = id,
            category = category,
            title = title,
            summary = summary,
            explanation = explanation,
            ruleType = ruleType,
            exampleArabic = exampleArabic,
            exampleHighlightStart = exampleHighlightStart,
            exampleHighlightEnd = exampleHighlightEnd,
            exampleReference = exampleReference,
            exampleNote = exampleNote
        )
}