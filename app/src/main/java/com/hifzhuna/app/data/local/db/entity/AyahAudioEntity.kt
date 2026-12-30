package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.AudioDownloadStatus

@Entity(
    tableName = "ayah_audio_downloads",
    foreignKeys = [
        ForeignKey(
            entity = AyahEntity::class,
            parentColumns = ["id"],
            childColumns = ["ayah_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(
            value = ["surah_id", "ayah_number"],
            name = "index_ayah_audio_downloads_surah_id_ayah_number"
        ),
        Index(value = ["status"], name = "index_ayah_audio_downloads_status")
    ]
)
data class AyahAudioEntity(
    @PrimaryKey
    @ColumnInfo(name = "ayah_id")
    val ayahId: Int,

    @ColumnInfo(name = "surah_id")
    val surahId: Int,

    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,

    @ColumnInfo(name = "relative_path")
    val relativePath: String,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long = 0L,

    @ColumnInfo(name = "status")
    val status: AudioDownloadStatus = AudioDownloadStatus.NOT_DOWNLOADED,

    @ColumnInfo(name = "downloaded_at")
    val downloadedAt: Long? = null
)