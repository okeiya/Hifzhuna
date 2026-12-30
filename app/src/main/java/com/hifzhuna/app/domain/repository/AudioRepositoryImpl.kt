package com.hifzhuna.app.data.repository

import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.hifzhuna.app.data.local.db.dao.AudioDao
import com.hifzhuna.app.data.local.db.relation.SurahAudioSummaryTuple
import com.hifzhuna.app.data.local.storage.LocalMediaStorage
import com.hifzhuna.app.domain.repository.AudioRepository
import com.hifzhuna.app.service.worker.AudioDownloadWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioRepositoryImpl @Inject constructor(
    private val workManager: WorkManager,
    private val audioDao: AudioDao,
    private val localMediaStorage: LocalMediaStorage
) : AudioRepository {

    override fun observeSurahAudioSummaries(): Flow<List<SurahAudioSummaryTuple>> =
        audioDao.observeSurahAudioSummaries()

    override fun observeDownloadWork(): Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(AudioDownloadWorker.UNIQUE_WORK_NAME)
            .map { infos -> infos.firstOrNull() }

    override suspend fun isAyahDownloaded(surahId: Int, ayahNumber: Int): Boolean =
        withContext(Dispatchers.IO) {
            localMediaStorage.isAyahAudioReady(surahId, ayahNumber)
        }

    override suspend fun getMissingAyahNumbersInRange(
        surahId: Int,
        startAyah: Int,
        endAyah: Int
    ): List<Int> = withContext(Dispatchers.IO) {
        val missing = mutableListOf<Int>()
        for (ayahNumber in startAyah..endAyah) {
            if (!localMediaStorage.isAyahAudioReady(surahId, ayahNumber)) {
                missing += ayahNumber
            }
        }
        missing
    }

    override fun enqueueAllQuranDownload(replaceExisting: Boolean) {
        val request = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
            .setConstraints(networkConstraints())
            .setInputData(
                workDataOf(AudioDownloadWorker.KEY_SCOPE to AudioDownloadWorker.SCOPE_ALL_QURAN)
            )
            .build()

        workManager.enqueueUniqueWork(
            AudioDownloadWorker.UNIQUE_WORK_NAME,
            if (replaceExisting) ExistingWorkPolicy.REPLACE else ExistingWorkPolicy.KEEP,
            request
        )
    }

    override fun enqueueSurahDownload(surahId: Int) {
        val request = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
            .setConstraints(networkConstraints())
            .setInputData(
                workDataOf(
                    AudioDownloadWorker.KEY_SCOPE to AudioDownloadWorker.SCOPE_SINGLE_SURAH,
                    AudioDownloadWorker.KEY_SURAH_ID to surahId
                )
            )
            .build()

        workManager.enqueueUniqueWork(
            AudioDownloadWorker.UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    override fun enqueueAyahRangeDownload(surahId: Int, startAyah: Int, endAyah: Int) {
        val request = OneTimeWorkRequestBuilder<AudioDownloadWorker>()
            .setConstraints(networkConstraints())
            .setInputData(
                workDataOf(
                    AudioDownloadWorker.KEY_SCOPE to AudioDownloadWorker.SCOPE_AYAH_RANGE,
                    AudioDownloadWorker.KEY_SURAH_ID to surahId,
                    AudioDownloadWorker.KEY_START_AYAH to startAyah,
                    AudioDownloadWorker.KEY_END_AYAH to endAyah
                )
            )
            .build()

        workManager.enqueueUniqueWork(
            AudioDownloadWorker.UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    override fun pauseAllDownloads() {
        workManager.cancelUniqueWork(AudioDownloadWorker.UNIQUE_WORK_NAME)
    }

    override suspend fun deleteSurahCache(surahId: Int) {
        withContext(Dispatchers.IO) {
            workManager.cancelUniqueWork(AudioDownloadWorker.UNIQUE_WORK_NAME)
            localMediaStorage.deleteSurahAudioFiles(surahId)
            audioDao.resetSurahDownloadState(surahId)
        }
    }

    override suspend fun deleteAllCache() {
        withContext(Dispatchers.IO) {
            workManager.cancelUniqueWork(AudioDownloadWorker.UNIQUE_WORK_NAME)
            localMediaStorage.deleteAllAudioFiles()
            audioDao.resetAllDownloadStates()
        }
    }

    private fun networkConstraints(): Constraints =
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
}