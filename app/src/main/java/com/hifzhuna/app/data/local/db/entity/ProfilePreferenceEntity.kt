package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.MushafMode

@Entity(
    tableName = "profile_preferences",
    foreignKeys = [
        ForeignKey(
            entity = ProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ProfilePreferenceEntity(
    @PrimaryKey
    @ColumnInfo(name = "profile_id")
    val profileId: Long,

    @ColumnInfo(name = "is_dark_mode")
    val isDarkMode: Boolean = false,

    @ColumnInfo(name = "show_translation")
    val showTranslation: Boolean = false,

    @ColumnInfo(name = "arabic_font_size_sp")
    val arabicFontSizeSp: Float = 26f,

    @ColumnInfo(name = "translation_font_size_sp")
    val translationFontSizeSp: Float = 14f,

    @ColumnInfo(name = "last_mushaf_mode")
    val lastMushafMode: MushafMode = MushafMode.NORMAL
)