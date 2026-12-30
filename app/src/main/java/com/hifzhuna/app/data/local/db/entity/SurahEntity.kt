package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.RevelationType

@Entity(
    tableName = "surahs",
    indices = [
        Index(value = ["name_latin"]),
        Index(value = ["juz_start"])
    ]
)
data class SurahEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int, // 1..114

    @ColumnInfo(name = "name_arabic")
    val nameArabic: String,

    @ColumnInfo(name = "name_latin")
    val nameLatin: String,

    @ColumnInfo(name = "name_indonesian")
    val nameIndonesian: String,

    @ColumnInfo(name = "revelation_type")
    val revelationType: RevelationType,

    @ColumnInfo(name = "ayah_count")
    val ayahCount: Int,

    @ColumnInfo(name = "juz_start")
    val juzStart: Int,

    @ColumnInfo(name = "page_start")
    val pageStart: Int
)