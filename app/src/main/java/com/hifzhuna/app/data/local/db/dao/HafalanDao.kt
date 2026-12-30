package com.hifzhuna.app.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.hifzhuna.app.data.local.db.entity.HafalanSubmissionEntity
import com.hifzhuna.app.data.local.db.entity.HafalanTargetEntity
import com.hifzhuna.app.data.local.db.relation.HafalanTargetDetail
import com.hifzhuna.app.data.local.db.relation.HafalanTargetWithSurah
import com.hifzhuna.app.domain.model.HafalanStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface HafalanDao {

    @Transaction
    @Query(
        """
        SELECT * FROM hafalan_targets
        WHERE profile_id = :profileId
        ORDER BY updated_at DESC
        """
    )
    fun observeTargetsByProfile(profileId: Long): Flow<List<HafalanTargetWithSurah>>

    @Transaction
    @Query("SELECT * FROM hafalan_targets WHERE id = :targetId LIMIT 1")
    fun observeTargetDetail(targetId: Long): Flow<HafalanTargetDetail?>

    @Transaction
    @Query("SELECT * FROM hafalan_targets WHERE id = :targetId LIMIT 1")
    suspend fun getTargetWithSurah(targetId: Long): HafalanTargetWithSurah?

    @Query("SELECT * FROM hafalan_targets WHERE reminder_enabled = 1")
    suspend fun getAllReminderEnabledTargets(): List<HafalanTargetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTarget(target: HafalanTargetEntity): Long

    @Update
    suspend fun updateTarget(target: HafalanTargetEntity)

    @Query("DELETE FROM hafalan_targets WHERE id = :targetId")
    suspend fun deleteTargetById(targetId: Long)

    @Query(
        """
        UPDATE hafalan_targets
        SET status = :status,
            last_score = :lastScore,
            updated_at = :updatedAt
        WHERE id = :targetId
        """
    )
    suspend fun updateTargetResult(
        targetId: Long,
        status: HafalanStatus,
        lastScore: Int,
        updatedAt: Long
    )

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: HafalanSubmissionEntity): Long

    @Query(
        """
        SELECT * FROM hafalan_submissions
        WHERE target_id = :targetId
        ORDER BY submitted_at DESC
        """
    )
    fun observeSubmissionsByTarget(targetId: Long): Flow<List<HafalanSubmissionEntity>>

    @Transaction
    suspend fun recordSubmissionAndUpdateTarget(submission: HafalanSubmissionEntity): Long {
        val submissionId = insertSubmission(submission)
        updateTargetResult(
            targetId = submission.targetId,
            status = submission.resultStatus,
            lastScore = submission.totalScore,
            updatedAt = submission.submittedAt
        )
        return submissionId
    }

    // Keperluan Backup & Restore Google Drive
    @Query("SELECT * FROM hafalan_targets")
    suspend fun getAllTargetsSnapshot(): List<HafalanTargetEntity>

    @Query("SELECT * FROM hafalan_submissions")
    suspend fun getAllSubmissionsSnapshot(): List<HafalanSubmissionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTargets(items: List<HafalanTargetEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmissions(items: List<HafalanSubmissionEntity>)
}