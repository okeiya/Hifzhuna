package com.hifzhuna.app.domain.repository

import androidx.work.WorkInfo
import com.hifzhuna.app.data.local.db.relation.SurahAudioSummaryTuple
import kotlinx.coroutines.flow.Flow

interface AudioRepository {
    fun observeSurahAudioSummaries(): Flow<List<SurahAudioSummaryTuple>>
    fun observeDownloadWork(): Flow<WorkInfo?>
    suspend fun isAyahDownloaded(surahId: Int, ayahNumber: Int): Boolean
    suspend fun getMissingAyahNumbersInRange(surahId: Int, startAyah: Int, endAyah: Int): List<Int>
    fun enqueueAllQuranDownload(replaceExisting: Boolean = false)
    fun enqueueSurahDownload(surahId: Int)
    fun enqueueAyahRangeDownload(surahId: Int, startAyah: Int, endAyah: Int)
    fun pauseAllDownloads()
    suspend fun deleteSurahCache(surahId: Int)
    suspend fun deleteAllCache()
}