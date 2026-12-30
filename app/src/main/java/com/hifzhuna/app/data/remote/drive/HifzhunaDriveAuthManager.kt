package com.hifzhuna.app.data.remote.drive

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.auth.api.identity.AuthorizationClient
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.google.api.services.drive.DriveScopes
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private val Context.driveAuthDataStore by preferencesDataStore(name = "hifzhuna_drive_auth")

data class DriveAuthLinkState(
    val isLinked: Boolean = false,
    val accountEmail: String? = null
)

sealed interface DriveTokenResult {
    data class Success(
        val accessToken: String,
        val accountEmail: String?
    ) : DriveTokenResult

    data class NeedsConsent(
        val pendingIntent: PendingIntent,
        val intentSender: IntentSender
    ) : DriveTokenResult

    data class Error(
        val message: String,
        val cause: Throwable? = null
    ) : DriveTokenResult
}

interface DriveAuthManager {
    val authLinkState: Flow<DriveAuthLinkState>
    suspend fun checkAndGetAccessToken(): DriveTokenResult
    suspend fun handleConsentIntentResult(resultData: Intent?): DriveTokenResult
    suspend fun unlinkAccount()
}

@Singleton
class HifzhunaDriveAuthManager @Inject constructor(
    @ApplicationContext private val context: Context
) : DriveAuthManager {

    private companion object {
        val KEY_IS_LINKED = booleanPreferencesKey("drive_is_linked")
        val KEY_ACCOUNT_EMAIL = stringPreferencesKey("drive_account_email")
        val DRIVE_APP_DATA_SCOPE = Scope(DriveScopes.DRIVE_APPDATA)
    }

    private val authorizationClient: AuthorizationClient
        get() = Identity.getAuthorizationClient(context)

    override val authLinkState: Flow<DriveAuthLinkState> =
        context.driveAuthDataStore.data.map { prefs ->
            DriveAuthLinkState(
                isLinked = prefs[KEY_IS_LINKED] ?: false,
                accountEmail = prefs[KEY_ACCOUNT_EMAIL]
            )
        }

    override suspend fun checkAndGetAccessToken(): DriveTokenResult = withContext(Dispatchers.IO) {
        try {
            val request = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(DRIVE_APP_DATA_SCOPE))
                .build()

            val result = authorizationClient.authorize(request).awaitTask()
            if (result.hasResolution()) {
                val pendingIntent = result.pendingIntent
                    ?: return@withContext DriveTokenResult.Error(
                        message = "Izin akses Google Drive diperlukan, namun PendingIntent tidak tersedia."
                    )
                return@withContext DriveTokenResult.NeedsConsent(
                    pendingIntent = pendingIntent,
                    intentSender = pendingIntent.intentSender
                )
            }

            val token = result.accessToken
            if (token.isNullOrBlank()) {
                return@withContext DriveTokenResult.Error(
                    message = "Access token Google Drive kosong."
                )
            }

            val email = result.toGoogleSignInAccount()?.email
            persistLinkStatus(isLinked = true, email = email)

            DriveTokenResult.Success(
                accessToken = token,
                accountEmail = email
            )
        } catch (ex: ApiException) {
            DriveTokenResult.Error(
                message = "Gagal otorisasi Google Drive (kode ${ex.statusCode}).",
                cause = ex
            )
        } catch (ex: Exception) {
            DriveTokenResult.Error(
                message = ex.localizedMessage ?: "Terjadi kesalahan saat memeriksa akun Google Drive.",
                cause = ex
            )
        }
    }

    override suspend fun handleConsentIntentResult(resultData: Intent?): DriveTokenResult =
        withContext(Dispatchers.IO) {
            if (resultData == null) {
                return@withContext DriveTokenResult.Error("Otorisasi Google Drive dibatalkan.")
            }

            try {
                val authResult = authorizationClient.getAuthorizationResultFromIntent(resultData)
                val token = authResult.accessToken
                if (token.isNullOrBlank()) {
                    return@withContext DriveTokenResult.Error(
                        message = "Izin diberikan, namun access token tidak diterima."
                    )
                }

                val email = authResult.toGoogleSignInAccount()?.email
                persistLinkStatus(isLinked = true, email = email)

                DriveTokenResult.Success(
                    accessToken = token,
                    accountEmail = email
                )
            } catch (ex: ApiException) {
                DriveTokenResult.Error(
                    message = "Persetujuan Google Drive gagal (kode ${ex.statusCode}).",
                    cause = ex
                )
            } catch (ex: Exception) {
                DriveTokenResult.Error(
                    message = ex.localizedMessage ?: "Gagal memproses hasil izin Google Drive.",
                    cause = ex
                )
            }
        }

    override suspend fun unlinkAccount() {
        withContext(Dispatchers.IO) {
            runCatching {
                CredentialManager.create(context)
                    .clearCredentialState(ClearCredentialStateRequest())
            }
            context.driveAuthDataStore.edit { prefs ->
                prefs.remove(KEY_IS_LINKED)
                prefs.remove(KEY_ACCOUNT_EMAIL)
            }
        }
    }

    private suspend fun persistLinkStatus(isLinked: Boolean, email: String?) {
        context.driveAuthDataStore.edit { prefs ->
            prefs[KEY_IS_LINKED] = isLinked
            if (!email.isNullOrBlank()) {
                prefs[KEY_ACCOUNT_EMAIL] = email
            }
        }
    }

    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { result ->
            if (cont.isActive) cont.resume(result)
        }
        addOnFailureListener { exception ->
            if (cont.isActive) cont.resumeWithException(exception)
        }
        addOnCanceledListener {
            if (cont.isActive) cont.cancel()
        }
    }
}