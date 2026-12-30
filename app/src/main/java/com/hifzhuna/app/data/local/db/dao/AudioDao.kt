package com.hifzhuna.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.hifzhuna.app.data.local.db.entity.AyahAudioEntity
import com.hifzhuna.app.data.local.db.relation.SurahAudioSummaryTuple
import com.hifzhuna.app.domain.model.AudioDownloadStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioDao {

    @Query(
        """
        SELECT d.surah_id AS surah_id,
               s.name_latin AS name_latin,
               COUNT(*) AS total_ayahs,
               SUM(CASE WHEN d.status = 'DOWNLOADED' THEN 1 ELSE 0 END) AS downloaded_ayahs,
               SUM(CASE WHEN d.status = 'DOWNLOADED' THEN d.file_size_bytes ELSE 0 END) AS downloaded_bytes
        FROM ayah_audio_downloads d
        INNER JOIN surahs s ON s.id = d.surah_id
        GROUP BY d.surah_id
        ORDER BY d.surah_id ASC
        """
    )
    fun observeSurahAudioSummaries(): Flow<List<SurahAudioSummaryTuple>>

    @Query("SELECT * FROM ayah_audio_downloads WHERE ayah_id = :ayahId LIMIT 1")
    suspend fun getAudioByAyahId(ayahId: Int): AyahAudioEntity?

    @Query(
        """
        SELECT * FROM ayah_audio_downloads
        WHERE surah_id = :surahId
          AND ayah_number BETWEEN :startAyah AND :endAyah
        ORDER BY ayah_number ASC
        """
    )
    suspend fun getAudioInRange(
        surahId: Int,
        startAyah: Int,
        endAyah: Int
    ): List<AyahAudioEntity>

    @Query(
        """
        SELECT * FROM ayah_audio_downloads
        WHERE surah_id = :surahId
          AND ayah_number BETWEEN :startAyah AND :endAyah
        ORDER BY ayah_number ASC
        """
    )
    fun observeAudioInRange(
        surahId: Int,
        startAyah: Int,
        endAyah: Int
    ): Flow<List<AyahAudioEntity>>

    @Query("SELECT * FROM ayah_audio_downloads WHERE surah_id = :surahId ORDER BY ayah_number ASC")
    suspend fun getAudioBySurah(surahId: Int): List<AyahAudioEntity>

    @Query(
        """
        UPDATE ayah_audio_downloads
        SET status = :status,
            file_size_bytes = :fileSizeBytes,
            downloaded_at = :downloadedAt
        WHERE ayah_id = :ayahId
        """
    )
    suspend fun updateDownloadState(
        ayahId: Int,
        status: AudioDownloadStatus,
        fileSizeBytes: Long,
        downloadedAt: Long?
    )

    @Query(
        """
        UPDATE ayah_audio_downloads
        SET status = 'NOT_DOWNLOADED',
            file_size_bytes = 0,
            downloaded_at = NULL
        WHERE surah_id = :surahId
        """
    )
    suspend fun resetSurahDownloadState(surahId: Int)

    @Query(
        """
        UPDATE ayah_audio_downloads
        SET status = 'NOT_DOWNLOADED',
            file_size_bytes = 0,
            downloaded_at = NULL
        """
    )
    suspend fun resetAllDownloadStates()
}