package com.hifzhuna.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.hifzhuna.app.data.local.db.entity.AyahEntity
import com.hifzhuna.app.data.local.db.relation.AyahWithTajwidAndAudio
import kotlinx.coroutines.flow.Flow

@Dao
interface AyahDao {

    @Transaction
    @Query("SELECT * FROM ayahs WHERE surah_id = :surahId ORDER BY ayah_number ASC")
    fun observeAyahsBySurah(surahId: Int): Flow<List<AyahWithTajwidAndAudio>>

    @Transaction
    @Query(
        """
        SELECT * FROM ayahs
        WHERE surah_id = :surahId
          AND ayah_number BETWEEN :startAyah AND :endAyah
        ORDER BY ayah_number ASC
        """
    )
    suspend fun getAyahsInRange(
        surahId: Int,
        startAyah: Int,
        endAyah: Int
    ): List<AyahWithTajwidAndAudio>

    @Query("SELECT * FROM ayahs WHERE id = :ayahId LIMIT 1")
    suspend fun getAyahById(ayahId: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE surah_id = :surahId AND ayah_number = :ayahNumber LIMIT 1")
    suspend fun getAyahBySurahAndNumber(surahId: Int, ayahNumber: Int): AyahEntity?

    @Query("SELECT * FROM ayahs WHERE juz = :juz ORDER BY id ASC LIMIT 1")
    suspend fun getFirstAyahOfJuz(juz: Int): AyahEntity?
}