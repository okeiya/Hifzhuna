package com.hifzhuna.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MainThemeUiState(
    val isLoaded: Boolean = false,
    val isDarkMode: Boolean = false
)

@HiltViewModel
class MainThemeViewModel @Inject constructor(
    profileDao: ProfileDao
) : ViewModel() {

    val themeState: StateFlow<MainThemeUiState> = profileDao.observeActiveProfile()
        .map { active ->
            MainThemeUiState(
                isLoaded = true,
                isDarkMode = active?.preference?.isDarkMode ?: false
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MainThemeUiState()
        )
}