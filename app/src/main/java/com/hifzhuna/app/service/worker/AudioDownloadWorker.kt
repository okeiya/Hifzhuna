package com.hifzhuna.app.service.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.hifzhuna.app.data.local.db.dao.AudioDao
import com.hifzhuna.app.data.local.db.entity.AyahAudioEntity
import com.hifzhuna.app.data.local.storage.LocalMediaStorage
import com.hifzhuna.app.data.remote.audio.MurottalDownloader
import com.hifzhuna.app.domain.model.AudioDownloadStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

@HiltWorker
class AudioDownloadWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val audioDao: AudioDao,
    private val localMediaStorage: LocalMediaStorage,
    private val downloader: MurottalDownloader
) : CoroutineWorker(appContext, workerParams) {

    companion object {
        const val UNIQUE_WORK_NAME = "hifzhuna_audio_download"
        const val KEY_SCOPE = "scope"
        const val KEY_SURAH_ID = "surah_id"
        const val KEY_START_AYAH = "start_ayah"
        const val KEY_END_AYAH = "end_ayah"

        const val SCOPE_ALL_QURAN = "ALL_QURAN"
        const val SCOPE_SINGLE_SURAH = "SINGLE_SURAH"
        const val SCOPE_AYAH_RANGE = "AYAH_RANGE"

        const val PROGRESS_COMPLETED = "progress_completed"
        const val PROGRESS_TOTAL = "progress_total"
        const val PROGRESS_CURRENT_SURAH = "progress_surah"
        const val PROGRESS_CURRENT_AYAH = "progress_ayah"

        private const val CHANNEL_ID = "hifzhuna_audio_download_channel"
        private const val NOTIFICATION_ID = 4102
    }

    override suspend fun doWork(): Result {
        ensureNotificationChannel()

        val scope = inputData.getString(KEY_SCOPE) ?: SCOPE_ALL_QURAN
        val surahId = inputData.getInt(KEY_SURAH_ID, 1)
        val startAyah = inputData.getInt(KEY_START_AYAH, 1)
        val endAyah = inputData.getInt(KEY_END_AYAH, 1)

        val targets = collectTargetQueue(scope, surahId, startAyah, endAyah)
        if (targets.isEmpty()) {
            return Result.success()
        }

        val totalCount = targets.size
        var completedCount = 0

        setForeground(createForegroundInfo(0, totalCount, targets.first().surahId, targets.first().ayahNumber))

        for (item in targets) {
            if (isStopped) {
                return Result.retry()
            }

            // Lewati ayat yang sudah tersedia valid di penyimpanan lokal (mendukung resume)
            if (localMediaStorage.isAyahAudioReady(item.surahId, item.ayahNumber)) {
                val existingSize = localMediaStorage.getAyahAudioFile(item.surahId, item.ayahNumber).length()
                if (item.status != AudioDownloadStatus.DOWNLOADED || item.fileSizeBytes != existingSize) {
                    audioDao.updateDownloadState(
                        ayahId = item.ayahId,
                        status = AudioDownloadStatus.DOWNLOADED,
                        fileSizeBytes = existingSize,
                        downloadedAt = item.downloadedAt ?: System.currentTimeMillis()
                    )
                }
                completedCount++
                reportProgress(completedCount, totalCount, item.surahId, item.ayahNumber)
                continue
            }

            try {
                audioDao.updateDownloadState(
                    ayahId = item.ayahId,
                    status = AudioDownloadStatus.DOWNLOADING,
                    fileSizeBytes = item.fileSizeBytes,
                    downloadedAt = null
                )

                val downloadedBytes = downloader.downloadAyah(item.surahId, item.ayahNumber)
                audioDao.updateDownloadState(
                    ayahId = item.ayahId,
                    status = AudioDownloadStatus.DOWNLOADED,
                    fileSizeBytes = downloadedBytes,
                    downloadedAt = System.currentTimeMillis()
                )

                completedCount++
                reportProgress(completedCount, totalCount, item.surahId, item.ayahNumber)
                setForeground(createForegroundInfo(completedCount, totalCount, item.surahId, item.ayahNumber))
            } catch (ce: CancellationException) {
                // Kembalikan status ayat yang sedang berjalan agar bisa di-resume nanti
                audioDao.updateDownloadState(
                    ayahId = item.ayahId,
                    status = AudioDownloadStatus.NOT_DOWNLOADED,
                    fileSizeBytes = 0L,
                    downloadedAt = null
                )
                throw ce
            } catch (ex: Exception) {
                audioDao.updateDownloadState(
                    ayahId = item.ayahId,
                    status = AudioDownloadStatus.FAILED,
                    fileSizeBytes = 0L,
                    downloadedAt = null
                )
                return if (runAttemptCount < 3) Result.retry() else Result.failure()
            }
        }

        return Result.success(
            workDataOf(
                PROGRESS_COMPLETED to completedCount,
                PROGRESS_TOTAL to totalCount
            )
        )
    }

    private suspend fun collectTargetQueue(
        scope: String,
        surahId: Int,
        startAyah: Int,
        endAyah: Int
    ): List<AyahAudioEntity> = when (scope) {
        SCOPE_SINGLE_SURAH -> audioDao.getAudioBySurah(surahId)
        SCOPE_AYAH_RANGE -> audioDao.getAudioInRange(surahId, startAyah, endAyah)
        else -> {
            val all = ArrayList<AyahAudioEntity>(6236)
            for (s in 1..114) {
                all.addAll(audioDao.getAudioBySurah(s))
            }
            all
        }
    }

    private suspend fun reportProgress(
        completed: Int,
        total: Int,
        surahId: Int,
        ayahNumber: Int
    ) {
        setProgress(
            workDataOf(
                PROGRESS_COMPLETED to completed,
                PROGRESS_TOTAL to total,
                PROGRESS_CURRENT_SURAH to surahId,
                PROGRESS_CURRENT_AYAH to ayahNumber
            )
        )
    }

    private fun createForegroundInfo(
        completed: Int,
        total: Int,
        surahId: Int,
        ayahNumber: Int
    ): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Mengunduh Audio Offline")
            .setContentText("Surah $surahId • Ayat $ayahNumber ($completed / $total)")
            .setProgress(total.coerceAtLeast(1), completed, total <= 0)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Unduhan Audio Offline",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Progres unduhan paket audio murottal per ayat"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }
}