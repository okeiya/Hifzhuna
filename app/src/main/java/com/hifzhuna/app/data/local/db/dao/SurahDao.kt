package com.hifzhuna.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.hifzhuna.app.data.local.db.entity.SurahEntity
import com.hifzhuna.app.data.local.db.relation.JuzSummaryTuple
import kotlinx.coroutines.flow.Flow

@Dao
interface SurahDao {

    @Query("SELECT * FROM surahs ORDER BY id ASC")
    fun observeAllSurahs(): Flow<List<SurahEntity>>

    @Query(
        """
        SELECT * FROM surahs
        WHERE name_latin LIKE '%' || :query || '%'
           OR name_indonesian LIKE '%' || :query || '%'
           OR CAST(id AS TEXT) = :query
        ORDER BY id ASC
        """
    )
    fun searchSurahs(query: String): Flow<List<SurahEntity>>

    @Query("SELECT * FROM surahs WHERE id = :surahId LIMIT 1")
    suspend fun getSurahById(surahId: Int): SurahEntity?

    @Query("SELECT * FROM surahs WHERE id = :surahId LIMIT 1")
    fun observeSurahById(surahId: Int): Flow<SurahEntity?>

    @Query(
        """
        SELECT a.juz AS juz,
               a.surah_id AS start_surah_id,
               a.ayah_number AS start_ayah_number,
               s.name_latin AS start_surah_name,
               (SELECT COUNT(*) FROM ayahs a2 WHERE a2.juz = a.juz) AS ayah_count
        FROM ayahs a
        INNER JOIN surahs s ON s.id = a.surah_id
        WHERE a.id IN (SELECT MIN(id) FROM ayahs GROUP BY juz)
        ORDER BY a.juz ASC
        """
    )
    fun observeJuzSummaries(): Flow<List<JuzSummaryTuple>>
}