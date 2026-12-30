package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ayahs",
    foreignKeys = [
        ForeignKey(
            entity = SurahEntity::class,
            parentColumns = ["id"],
            childColumns = ["surah_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(
            value = ["surah_id", "ayah_number"],
            unique = true,
            name = "index_ayahs_surah_id_ayah_number"
        ),
        Index(value = ["juz"], name = "index_ayahs_juz"),
        Index(value = ["page"], name = "index_ayahs_page")
    ]
)
data class AyahEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,

    @ColumnInfo(name = "surah_id")
    val surahId: Int,

    @ColumnInfo(name = "ayah_number")
    val ayahNumber: Int,

    @ColumnInfo(name = "text_arabic")
    val textArabic: String,

    @ColumnInfo(name = "text_indonesian")
    val textIndonesian: String,

    @ColumnInfo(name = "juz")
    val juz: Int,

    @ColumnInfo(name = "hizb_quarter")
    val hizbQuarter: Int,

    @ColumnInfo(name = "page")
    val page: Int,

    @ColumnInfo(name = "word_count")
    val wordCount: Int,

    @ColumnInfo(name = "word_ranges")
    val wordRanges: String
)