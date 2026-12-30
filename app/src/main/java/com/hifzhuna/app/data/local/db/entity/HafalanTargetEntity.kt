package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.HafalanStatus

@Entity(
    tableName = "hafalan_targets",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SurahEntity::class,
            parentColumns = ["id"],
            childColumns = ["surah_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["profile_id", "status"]),
        Index(value = ["surah_id"])
    ]
)
data class HafalanTargetEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "profile_id")
    val profileId: Long,

    @ColumnInfo(name = "surah_id")
    val surahId: Int,

    @ColumnInfo(name = "start_ayah")
    val startAyah: Int,

    @ColumnInfo(name = "end_ayah")
    val endAyah: Int,

    @ColumnInfo(name = "duration_days")
    val durationDays: Int, // 3, 7, 15, 30, atau custom

    @ColumnInfo(name = "start_epoch_day")
    val startEpochDay: Long,

    @ColumnInfo(name = "target_end_epoch_day")
    val targetEndEpochDay: Long,

    @ColumnInfo(name = "status")
    val status: HafalanStatus = HafalanStatus.BELUM_DICEK,

    @ColumnInfo(name = "last_score")
    val lastScore: Int? = null, // 0..100

    @ColumnInfo(name = "reminder_enabled")
    val reminderEnabled: Boolean = true,

    @ColumnInfo(name = "reminder_hour")
    val reminderHour: Int = 5,

    @ColumnInfo(name = "reminder_minute")
    val reminderMinute: Int = 30,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)