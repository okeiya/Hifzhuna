package com.hifzhuna.app.data.remote.drive

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hifzhuna.app.data.local.backup.HifzhunaLocalBackupStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

private val Context.syncMetadataDataStore by preferencesDataStore(name = "hifzhuna_sync_metadata")

sealed class HifzhunaSyncState {
    data object Idle : HifzhunaSyncState()

    data class Running(
        val tahap: String,
        val itemSaatIni: Int,
        val totalItem: Int,
        val persen: Int
    ) : HifzhunaSyncState()

    data class Success(
        val waktuSelesai: Long,
        val pesan: String
    ) : HifzhunaSyncState()

    data class Error(
        val pesan: String,
        val butuhLoginUlang: Boolean = false
    ) : HifzhunaSyncState()
}

@Singleton
class HifzhunaSyncCoordinator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authManager: HifzhunaDriveAuthManager,
    private val localBackupStore: HifzhunaLocalBackupStore,
    private val driveRestClient: HifzhunaDriveRestClient
) {
    private companion object {
        const val BACKUP_JSON_FILE_NAME = "hifzhuna_backup_v1.json"
        val KEY_LAST_BACKUP_AT = longPreferencesKey("last_backup_at_millis")
    }

    private val syncMutex = Mutex()

    val lastBackupAtMillis: Flow<Long?> =
        context.syncMetadataDataStore.data.map { prefs -> prefs[KEY_LAST_BACKUP_AT] }

    fun runManualBackup(): Flow<HifzhunaSyncState> = flow {
        if (!syncMutex.tryLock()) {
            emit(HifzhunaSyncState.Error("Proses sinkronisasi lain sedang berjalan."))
            return@flow
        }

        try {
            currentCoroutineContext().ensureActive()
            emit(
                HifzhunaSyncState.Running(
                    tahap = "Memeriksa otorisasi akun Google Drive...",
                    itemSaatIni = 0,
                    totalItem = 1,
                    persen = 0
                )
            )

            val accessToken = when (val authResult = authManager.checkAndGetAccessToken()) {
                is DriveTokenResult.Success -> authResult.accessToken
                is DriveTokenResult.NeedsConsent -> {
                    emit(
                        HifzhunaSyncState.Error(
                            pesan = "Izin Google Drive diperlukan kembali. Silakan tautkan akun.",
                            butuhLoginUlang = true
                        )
                    )
                    return@flow
                }
                is DriveTokenResult.Error -> {
                    emit(
                        HifzhunaSyncState.Error(
                            pesan = authResult.message,
                            butuhLoginUlang = true
                        )
                    )
                    return@flow
                }
            }

            currentCoroutineContext().ensureActive()
            emit(
                HifzhunaSyncState.Running(
                    tahap = "Mengekspor profil, preferensi, bookmark, dan hafalan...",
                    itemSaatIni = 0,
                    totalItem = 1,
                    persen = 10
                )
            )
            val snapshotJson = localBackupStore.exportSnapshotJson()
            val localRecordings = localBackupStore.listRecordingFiles()

            currentCoroutineContext().ensureActive()
            emit(
                HifzhunaSyncState.Running(
                    tahap = "Mengunggah data cadangan ke appDataFolder...",
                    itemSaatIni = 1,
                    totalItem = localRecordings.size + 1,
                    persen = 20
                )
            )
            driveRestClient.upsertBackupSnapshotJson(
                accessToken = accessToken,
                fileName = BACKUP_JSON_FILE_NAME,
                jsonContent = snapshotJson
            )

            currentCoroutineContext().ensureActive()
            val remoteRecordings = driveRestClient.listRecordingFiles(accessToken)
            val remoteByPath = remoteRecordings.associateBy { it.relativePath }

            val recordingsToUpload = localRecordings.filter { local ->
                val remote = remoteByPath[local.relativePath]
                remote == null || remote.sizeBytes != local.sizeBytes
            }

            val totalUpload = recordingsToUpload.size
            recordingsToUpload.forEachIndexed { index, meta ->
                currentCoroutineContext().ensureActive()

                val progressPercent = if (totalUpload == 0) {
                    95
                } else {
                    25 + (((index + 1).toFloat() / totalUpload.toFloat()) * 70f).toInt()
                }.coerceIn(25, 95)

                emit(
                    HifzhunaSyncState.Running(
                        tahap = "Mengunggah rekaman ${meta.fileName}...",
                        itemSaatIni = index + 1,
                        totalItem = totalUpload,
                        persen = progressPercent
                    )
                )

                val localFile = localBackupStore.resolveRecordingFile(meta.relativePath)
                if (localFile != null) {
                    driveRestClient.uploadOrUpdateRecording(
                        accessToken = accessToken,
                        relativePath = meta.relativePath,
                        file = localFile,
                        existingFileId = remoteByPath[meta.relativePath]?.fileId
                    )
                }
            }

            currentCoroutineContext().ensureActive()
            val completedAt = System.currentTimeMillis()
            saveLastBackupTimestamp(completedAt)

            emit(
                HifzhunaSyncState.Success(
                    waktuSelesai = completedAt,
                    pesan = "Cadangan berhasil (${recordingsToUpload.size} file rekaman disinkronkan)."
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (ex: Exception) {
            val needsReauth = isUnauthorizedError(ex)
            emit(
                HifzhunaSyncState.Error(
                    pesan = ex.localizedMessage ?: "Gagal mencadangkan data ke Google Drive.",
                    butuhLoginUlang = needsReauth
                )
            )
        } finally {
            if (syncMutex.isLocked) {
                syncMutex.unlock()
            }
        }
    }.flowOn(Dispatchers.IO)

    fun runManualRestore(): Flow<HifzhunaSyncState> = flow {
        if (!syncMutex.tryLock()) {
            emit(HifzhunaSyncState.Error("Proses sinkronisasi lain sedang berjalan."))
            return@flow
        }

        try {
            currentCoroutineContext().ensureActive()
            emit(
                HifzhunaSyncState.Running(
                    tahap = "Memeriksa otorisasi akun Google Drive...",
                    itemSaatIni = 0,
                    totalItem = 1,
                    persen = 0
                )
            )

            val accessToken = when (val authResult = authManager.checkAndGetAccessToken()) {
                is DriveTokenResult.Success -> authResult.accessToken
                is DriveTokenResult.NeedsConsent -> {
                    emit(
                        HifzhunaSyncState.Error(
                            pesan = "Izin Google Drive diperlukan kembali. Silakan tautkan akun.",
                            butuhLoginUlang = true
                        )
                    )
                    return@flow
                }
                is DriveTokenResult.Error -> {
                    emit(
                        HifzhunaSyncState.Error(
                            pesan = authResult.message,
                            butuhLoginUlang = true
                        )
                    )
                    return@flow
                }
            }

            currentCoroutineContext().ensureActive()
            emit(
                HifzhunaSyncState.Running(
                    tahap = "Mencari file cadangan terbaru di appDataFolder...",
                    itemSaatIni = 0,
                    totalItem = 1,
                    persen = 10
                )
            )

            val latestSnapshotFile = driveRestClient.findLatestBackupSnapshot(
                accessToken = accessToken,
                fileName = BACKUP_JSON_FILE_NAME
            )
            if (latestSnapshotFile == null) {
                emit(
                    HifzhunaSyncState.Error(
                        pesan = "Belum ada data cadangan Hifzhuna di Google Drive.",
                        butuhLoginUlang = false
                    )
                )
                return@flow
            }

            currentCoroutineContext().ensureActive()
            emit(
                HifzhunaSyncState.Running(
                    tahap = "Mengunduh dan memulihkan data Room...",
                    itemSaatIni = 1,
                    totalItem = 1,
                    persen = 25
                )
            )
            val jsonContent = driveRestClient.downloadTextFile(
                accessToken = accessToken,
                fileId = latestSnapshotFile.fileId
            )
            localBackupStore.importSnapshotJson(jsonContent)

            currentCoroutineContext().ensureActive()
            val remoteRecordings = driveRestClient.listRecordingFiles(accessToken)
            val recordingsToDownload = remoteRecordings.filter { remote ->
                val localFile = localBackupStore.resolveRecordingFile(remote.relativePath)
                localFile == null || localFile.length() != remote.sizeBytes
            }

            val totalDownload = recordingsToDownload.size
            recordingsToDownload.forEachIndexed { index, remote ->
                currentCoroutineContext().ensureActive()

                val progressPercent = if (totalDownload == 0) {
                    95
                } else {
                    30 + (((index + 1).toFloat() / totalDownload.toFloat()) * 68f).toInt()
                }.coerceIn(30, 98)

                emit(
                    HifzhunaSyncState.Running(
                        tahap = "Mengunduh rekaman ${remote.fileName}...",
                        itemSaatIni = index + 1,
                        totalItem = totalDownload,
                        persen = progressPercent
                    )
                )

                driveRestClient.openDownloadStream(
                    accessToken = accessToken,
                    fileId = remote.fileId
                ).use { inputStream ->
                    localBackupStore.saveRecordingFromStream(
                        relativePath = remote.relativePath,
                        inputStream = inputStream
                    )
                }
            }

            currentCoroutineContext().ensureActive()
            val completedAt = System.currentTimeMillis()
            emit(
                HifzhunaSyncState.Success(
                    waktuSelesai = completedAt,
                    pesan = "Pemulihan berhasil (${recordingsToDownload.size} file rekaman dipulihkan)."
                )
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (ex: Exception) {
            val needsReauth = isUnauthorizedError(ex)
            emit(
                HifzhunaSyncState.Error(
                    pesan = ex.localizedMessage ?: "Gagal memulihkan data dari Google Drive.",
                    butuhLoginUlang = needsReauth
                )
            )
        } finally {
            if (syncMutex.isLocked) {
                syncMutex.unlock()
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun saveLastBackupTimestamp(timestampMillis: Long) {
        context.syncMetadataDataStore.edit { prefs ->
            prefs[KEY_LAST_BACKUP_AT] = timestampMillis
        }
    }

    private fun isUnauthorizedError(ex: Exception): Boolean {
        val msg = ex.message.orEmpty()
        return ex is IOException && (msg.contains("401") || msg.contains("Unauthorized", ignoreCase = true))
    }
}