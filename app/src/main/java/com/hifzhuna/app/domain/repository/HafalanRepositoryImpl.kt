package com.hifzhuna.app.data.repository

import com.hifzhuna.app.core.common.HafalanScoreCalculator
import com.hifzhuna.app.data.local.db.dao.AyahDao
import com.hifzhuna.app.data.local.db.dao.HafalanDao
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.dao.SurahDao
import com.hifzhuna.app.data.local.db.entity.HafalanSubmissionEntity
import com.hifzhuna.app.data.local.db.entity.HafalanTargetEntity
import com.hifzhuna.app.data.local.db.entity.SurahEntity
import com.hifzhuna.app.data.local.db.relation.AyahWithTajwidAndAudio
import com.hifzhuna.app.data.local.db.relation.HafalanTargetDetail
import com.hifzhuna.app.data.local.db.relation.HafalanTargetWithSurah
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.domain.repository.HafalanRepository
import com.hifzhuna.app.service.notification.HafalanAlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HafalanRepositoryImpl @Inject constructor(
    private val hafalanDao: HafalanDao,
    private val profileDao: ProfileDao,
    private val surahDao: SurahDao,
    private val ayahDao: AyahDao,
    private val alarmScheduler: HafalanAlarmScheduler
) : HafalanRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeTargetsForActiveProfile(): Flow<List<HafalanTargetWithSurah>> =
        profileDao.observeActiveProfile().flatMapLatest { active ->
            if (active == null) {
                flowOf(emptyList())
            } else {
                hafalanDao.observeTargetsByProfile(active.profile.id)
            }
        }

    override fun observeTargetDetail(targetId: Long): Flow<HafalanTargetDetail?> =
        hafalanDao.observeTargetDetail(targetId)

    override fun observeAllSurahs(): Flow<List<SurahEntity>> =
        surahDao.observeAllSurahs()

    override suspend fun getAyahsForTarget(
        surahId: Int,
        startAyah: Int,
        endAyah: Int
    ): List<AyahWithTajwidAndAudio> = withContext(Dispatchers.IO) {
        ayahDao.getAyahsInRange(surahId, startAyah, endAyah)
    }

    override suspend fun createTarget(
        surahId: Int,
        startAyah: Int,
        endAyah: Int,
        durationDays: Int,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ): Long = withContext(Dispatchers.IO) {
        val activeProfile = profileDao.getActiveProfile()
            ?: throw IllegalStateException("Profil aktif tidak ditemukan.")

        val nowMs = System.currentTimeMillis()
        val todayEpochDay = LocalDate.now().toEpochDay()
        val endEpochDay = todayEpochDay + durationDays.coerceAtLeast(1).toLong()

        val targetId = hafalanDao.insertTarget(
            HafalanTargetEntity(
                profileId = activeProfile.id,
                surahId = surahId,
                startAyah = startAyah,
                endAyah = endAyah,
                durationDays = durationDays,
                startEpochDay = todayEpochDay,
                targetEndEpochDay = endEpochDay,
                status = HafalanStatus.BELUM_DICEK,
                lastScore = null,
                reminderEnabled = reminderEnabled,
                reminderHour = reminderHour,
                reminderMinute = reminderMinute,
                createdAt = nowMs,
                updatedAt = nowMs
            )
        )

        if (reminderEnabled) {
            alarmScheduler.scheduleDailyReminder(
                targetId = targetId,
                hour = reminderHour,
                minute = reminderMinute
            )
        }
        targetId
    }

    override suspend fun deleteTarget(targetId: Long) {
        withContext(Dispatchers.IO) {
            alarmScheduler.cancelReminder(targetId)
            hafalanDao.deleteTargetById(targetId)
        }
    }

    override suspend fun submitHafalan(
        targetId: Long,
        audioRelativePath: String?,
        audioDurationMs: Long,
        fluencyScore: Int,
        accuracyScore: Int,
        maddScore: Int,
        tajwidScore: Int,
        resultStatus: HafalanStatus,
        notes: String
    ): Long = withContext(Dispatchers.IO) {
        val activeProfile = profileDao.getActiveProfile()
            ?: throw IllegalStateException("Profil aktif tidak ditemukan.")

        val totalScore = HafalanScoreCalculator.calculate(
            fluencyScore = fluencyScore,
            accuracyScore = accuracyScore,
            maddScore = maddScore,
            tajwidScore = tajwidScore
        )
        val nowMs = System.currentTimeMillis()

        hafalanDao.recordSubmissionAndUpdateTarget(
            HafalanSubmissionEntity(
                targetId = targetId,
                profileId = activeProfile.id,
                audioRelativePath = audioRelativePath,
                audioDurationMs = audioDurationMs,
                fluencyScore = fluencyScore,
                accuracyScore = accuracyScore,
                maddScore = maddScore,
                tajwidScore = tajwidScore,
                totalScore = totalScore,
                resultStatus = resultStatus,
                notes = notes.trim(),
                submittedAt = nowMs
            )
        )
    }
}