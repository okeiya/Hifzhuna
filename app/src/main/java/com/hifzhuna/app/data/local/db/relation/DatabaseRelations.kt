package com.hifzhuna.app.data.local.db.relation

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Relation
import com.hifzhuna.app.data.local.db.entity.AyahAudioEntity
import com.hifzhuna.app.data.local.db.entity.AyahEntity
import com.hifzhuna.app.data.local.db.entity.HafalanSubmissionEntity
import com.hifzhuna.app.data.local.db.entity.HafalanTargetEntity
import com.hifzhuna.app.data.local.db.entity.ProfileEntity
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import com.hifzhuna.app.data.local.db.entity.SurahEntity
import com.hifzhuna.app.data.local.db.entity.TajwidSpanEntity

data class AyahWithTajwidAndAudio(
    @Embedded val ayah: AyahEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "ayah_id"
    )
    val tajwidSpans: List<TajwidSpanEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "ayah_id"
    )
    val audioDownload: AyahAudioEntity?
)

data class JuzSummaryTuple(
    @ColumnInfo(name = "juz") val juz: Int,
    @ColumnInfo(name = "start_surah_id") val startSurahId: Int,
    @ColumnInfo(name = "start_ayah_number") val startAyahNumber: Int,
    @ColumnInfo(name = "start_surah_name") val startSurahName: String,
    @ColumnInfo(name = "ayah_count") val ayahCount: Int
)

data class SurahAudioSummaryTuple(
    @ColumnInfo(name = "surah_id") val surahId: Int,
    @ColumnInfo(name = "name_latin") val nameLatin: String,
    @ColumnInfo(name = "total_ayahs") val totalAyahs: Int,
    @ColumnInfo(name = "downloaded_ayahs") val downloadedAyahs: Int,
    @ColumnInfo(name = "downloaded_bytes") val downloadedBytes: Long
)

data class ProfileWithPreferences(
    @Embedded val profile: ProfileEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "profile_id"
    )
    val preference: ProfilePreferenceEntity?
)

data class LastReadWithSurahTuple(
    @ColumnInfo(name = "profile_id") val profileId: Long,
    @ColumnInfo(name = "surah_id") val surahId: Int,
    @ColumnInfo(name = "ayah_id") val ayahId: Int,
    @ColumnInfo(name = "ayah_number") val ayahNumber: Int,
    @ColumnInfo(name = "surah_name_latin") val surahNameLatin: String,
    @ColumnInfo(name = "surah_name_arabic") val surahNameArabic: String,
    @ColumnInfo(name = "updated_at") val updatedAt: Long
)

data class BookmarkWithSurahTuple(
    @ColumnInfo(name = "id") val id: Long,
    @ColumnInfo(name = "profile_id") val profileId: Long,
    @ColumnInfo(name = "surah_id") val surahId: Int,
    @ColumnInfo(name = "ayah_id") val ayahId: Int,
    @ColumnInfo(name = "ayah_number") val ayahNumber: Int,
    @ColumnInfo(name = "surah_name_latin") val surahNameLatin: String,
    @ColumnInfo(name = "created_at") val createdAt: Long
)

data class HafalanTargetWithSurah(
    @Embedded val target: HafalanTargetEntity,
    @Relation(
        parentColumn = "surah_id",
        entityColumn = "id"
    )
    val surah: SurahEntity
)

data class HafalanTargetDetail(
    @Embedded val target: HafalanTargetEntity,
    @Relation(
        parentColumn = "surah_id",
        entityColumn = "id"
    )
    val surah: SurahEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "target_id"
    )
    val submissions: List<HafalanSubmissionEntity>
)