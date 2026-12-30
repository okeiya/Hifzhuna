package com.hifzhuna.app.domain.repository

import com.hifzhuna.app.data.local.db.entity.SurahEntity
import com.hifzhuna.app.data.local.db.relation.AyahWithTajwidAndAudio
import com.hifzhuna.app.data.local.db.relation.HafalanTargetDetail
import com.hifzhuna.app.data.local.db.relation.HafalanTargetWithSurah
import com.hifzhuna.app.domain.model.HafalanStatus
import kotlinx.coroutines.flow.Flow

interface HafalanRepository {
    fun observeTargetsForActiveProfile(): Flow<List<HafalanTargetWithSurah>>
    fun observeTargetDetail(targetId: Long): Flow<HafalanTargetDetail?>
    fun observeAllSurahs(): Flow<List<SurahEntity>>
    suspend fun getAyahsForTarget(surahId: Int, startAyah: Int, endAyah: Int): List<AyahWithTajwidAndAudio>
    suspend fun createTarget(
        surahId: Int,
        startAyah: Int,
        endAyah: Int,
        durationDays: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): Long
    suspend fun deleteTarget(targetId: Long)
    suspend fun submitHafalan(
        targetId: Long,
        audioRelativePath: String?,
        audioDurationMs: Long,
        fluencyScore: Int,
        accuracyScore: Int,
        maddScore: Int,
        tajwidScore: Int,
        resultStatus: HafalanStatus,
        notes: String
    ): Long
}