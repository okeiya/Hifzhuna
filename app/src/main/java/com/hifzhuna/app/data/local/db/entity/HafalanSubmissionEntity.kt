package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.HafalanStatus

@Entity(
    tableName = "hafalan_submissions",
    foreignKeys = [
        ForeignKey(
            entity = HafalanTargetEntity::class,
            parentColumns = ["id"],
            childColumns = ["target_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["target_id", "submitted_at"]),
        Index(value = ["profile_id"])
    ]
)
data class HafalanSubmissionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "target_id")
    val targetId: Long,

    @ColumnInfo(name = "profile_id")
    val profileId: Long,

    @ColumnInfo(name = "audio_relative_path")
    val audioRelativePath: String?, // Misal: "recordings/{profileId}/setoran_{timestamp}.m4a"

    @ColumnInfo(name = "audio_duration_ms")
    val audioDurationMs: Long = 0L,

    @ColumnInfo(name = "fluency_score")
    val fluencyScore: Int, // 1..3: Kelancaran hafalan

    @ColumnInfo(name = "accuracy_score")
    val accuracyScore: Int, // 1..3: Ketepatan huruf & harokat

    @ColumnInfo(name = "madd_score")
    val maddScore: Int, // 1..3: Ketepatan panjang pendek

    @ColumnInfo(name = "tajwid_score")
    val tajwidScore: Int, // 1..3: Penerapan tajwid

    @ColumnInfo(name = "total_score")
    val totalScore: Int, // 0..100 hasil ((totalPoin - 4) / 8.0) * 100

    @ColumnInfo(name = "result_status")
    val resultStatus: HafalanStatus, // Default UI: ULANGI; opsi: ULANGI, MUROJAAH, LULUS

    @ColumnInfo(name = "notes")
    val notes: String = "",

    @ColumnInfo(name = "submitted_at")
    val submittedAt: Long
)