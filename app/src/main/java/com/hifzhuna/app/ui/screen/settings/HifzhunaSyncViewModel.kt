package com.hifzhuna.app.ui.screen.settings

import android.content.Intent
import android.content.IntentSender
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hifzhuna.app.data.remote.drive.DriveTokenResult
import com.hifzhuna.app.data.remote.drive.HifzhunaDriveAuthManager
import com.hifzhuna.app.data.remote.drive.HifzhunaSyncCoordinator
import com.hifzhuna.app.data.remote.drive.HifzhunaSyncState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@Immutable
data class HifzhunaSyncUiState(
    val isAccountLinked: Boolean = false,
    val accountEmail: String? = null,
    val lastBackupAtMillis: Long? = null,
    val lastBackupLabel: String? = null,
    val syncState: HifzhunaSyncState = HifzhunaSyncState.Idle,
    val isAuthorizing: Boolean = false,
    val authErrorMessage: String? = null,
    val pendingConsentIntentSender: IntentSender? = null
)

@HiltViewModel
class HifzhunaSyncViewModel @Inject constructor(
    private val authManager: HifzhunaDriveAuthManager,
    private val syncCoordinator: HifzhunaSyncCoordinator
) : ViewModel() {

    private val syncStateFlow = MutableStateFlow<HifzhunaSyncState>(HifzhunaSyncState.Idle)
    private val authUiFlow = MutableStateFlow(AuthInteractionState())
    private var activeSyncJob: Job? = null

    private val dateFormatter = DateTimeFormatter.ofPattern(
        "dd MMM yyyy, HH:mm",
        Locale.forLanguageTag("id-ID")
    )

    val uiState: StateFlow<HifzhunaSyncUiState> = combine(
        authManager.authLinkState,
        syncCoordinator.lastBackupAtMillis,
        syncStateFlow,
        authUiFlow
    ) { linkState, lastBackupMillis, syncState, authUi ->
        HifzhunaSyncUiState(
            isAccountLinked = linkState.isLinked,
            accountEmail = linkState.accountEmail,
            lastBackupAtMillis = lastBackupMillis,
            lastBackupLabel = lastBackupMillis?.let(::formatTimestamp),
            syncState = syncState,
            isAuthorizing = authUi.isAuthorizing,
            authErrorMessage = authUi.errorMessage,
            pendingConsentIntentSender = authUi.pendingConsentIntentSender
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HifzhunaSyncUiState()
    )

    fun linkGoogleDrive() {
        if (authUiFlow.value.isAuthorizing || syncStateFlow.value is HifzhunaSyncState.Running) {
            return
        }
        viewModelScope.launch {
            authUiFlow.update {
                it.copy(isAuthorizing = true, errorMessage = null, pendingConsentIntentSender = null)
            }
            when (val result = authManager.checkAndGetAccessToken()) {
                is DriveTokenResult.Success -> {
                    authUiFlow.update {
                        it.copy(isAuthorizing = false, errorMessage = null)
                    }
                    syncStateFlow.value = HifzhunaSyncState.Idle
                }
                is DriveTokenResult.NeedsConsent -> {
                    authUiFlow.update {
                        it.copy(
                            isAuthorizing = false,
                            pendingConsentIntentSender = result.intentSender
                        )
                    }
                }
                is DriveTokenResult.Error -> {
                    authUiFlow.update {
                        it.copy(
                            isAuthorizing = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun handleAuthResult(resultData: Intent?) {
        viewModelScope.launch {
            authUiFlow.update { it.copy(isAuthorizing = true, errorMessage = null) }
            when (val result = authManager.handleConsentIntentResult(resultData)) {
                is DriveTokenResult.Success -> {
                    authUiFlow.update { it.copy(isAuthorizing = false, errorMessage = null) }
                    syncStateFlow.value = HifzhunaSyncState.Idle
                }
                is DriveTokenResult.NeedsConsent -> {
                    authUiFlow.update {
                        it.copy(
                            isAuthorizing = false,
                            pendingConsentIntentSender = result.intentSender
                        )
                    }
                }
                is DriveTokenResult.Error -> {
                    authUiFlow.update {
                        it.copy(
                            isAuthorizing = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun consumeConsentIntentSender() {
        authUiFlow.update { it.copy(pendingConsentIntentSender = null) }
    }

    fun unlinkAccount() {
        cancelSync()
        viewModelScope.launch {
            authManager.unlinkAccount()
            authUiFlow.value = AuthInteractionState()
            syncStateFlow.value = HifzhunaSyncState.Idle
        }
    }

    fun triggerManualBackup() {
        if (activeSyncJob?.isActive == true) return
        authUiFlow.update { it.copy(errorMessage = null) }
        activeSyncJob = viewModelScope.launch {
            syncCoordinator.runManualBackup().collect { state ->
                syncStateFlow.value = state
            }
        }
    }

    fun triggerManualRestore() {
        if (activeSyncJob?.isActive == true) return
        authUiFlow.update { it.copy(errorMessage = null) }
        activeSyncJob = viewModelScope.launch {
            syncCoordinator.runManualRestore().collect { state ->
                syncStateFlow.value = state
            }
        }
    }

    fun cancelSync() {
        activeSyncJob?.cancel()
        activeSyncJob = null
        if (syncStateFlow.value is HifzhunaSyncState.Running) {
            syncStateFlow.value = HifzhunaSyncState.Idle
        }
    }

    private fun formatTimestamp(millis: Long): String {
        val zoned = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
        return dateFormatter.format(zoned)
    }

    private data class AuthInteractionState(
        val isAuthorizing: Boolean = false,
        val errorMessage: String? = null,
        val pendingConsentIntentSender: IntentSender? = null
    )
}