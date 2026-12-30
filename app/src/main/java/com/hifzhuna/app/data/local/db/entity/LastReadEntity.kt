package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "last_reads",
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
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = AyahEntity::class,
            parentColumns = ["id"],
            childColumns = ["ayah_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["surah_id"]),
        Index(value = ["ayah_id"])
    ]
)
data class LastReadEntity(
    @PrimaryKey
    @ColumnInfo(name = "profile_id")
    val profileId: Long, // Maksimal 1 baris per profil (tanda baru otomatis menggantikan tanda lama)

    @ColumnInfo(name = "surah_id")
    val surahId: Int,

    @ColumnInfo(name = "ayah_id")
    val ayahId: Int,

    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)