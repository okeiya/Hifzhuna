package com.hifzhuna.app.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hifzhuna.app.domain.model.TajwidRuleType

@Entity(
    tableName = "tajwid_materials",
    indices = [
        Index(value = ["category", "sort_order"])
    ]
)
data class TajwidMaterialEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Int,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "summary")
    val summary: String,

    @ColumnInfo(name = "explanation")
    val explanation: String,

    @ColumnInfo(name = "rule_type")
    val ruleType: TajwidRuleType?,

    @ColumnInfo(name = "example_arabic")
    val exampleArabic: String,

    @ColumnInfo(name = "example_highlight_start")
    val exampleHighlightStart: Int,

    @ColumnInfo(name = "example_highlight_end")
    val exampleHighlightEnd: Int,

    @ColumnInfo(name = "example_reference")
    val exampleReference: String,

    @ColumnInfo(name = "example_note")
    val exampleNote: String,

    @ColumnInfo(name = "sort_order")
    val sortOrder: Int
)