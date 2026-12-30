package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.TajwidRuleType

@Entity(
    tableName = "tajwid_spans",
    foreignKeys = [
        ForeignKey(
            entity = AyahEntity::class,
            parentColumns = ["id"],
            childColumns = ["ayah_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["ayah_id", "start_index"])
    ]
)
data class TajwidSpanEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,

    @ColumnInfo(name = "ayah_id")
    val ayahId: Int,

    @ColumnInfo(name = "start_index")
    val startIndex: Int, // Inklusif terhadap text_arabic

    @ColumnInfo(name = "end_index")
    val endIndex: Int, // Eksklusif terhadap text_arabic

    @ColumnInfo(name = "rule_type")
    val ruleType: TajwidRuleType
)