package com.hifzhuna.app.data.local.db

import androidx.room.TypeConverter
import com.hifzhuna.app.domain.model.AudioDownloadStatus
import com.hifzhuna.app.domain.model.HafalanStatus
import com.hifzhuna.app.domain.model.MushafMode
import com.hifzhuna.app.domain.model.RevelationType
import com.hifzhuna.app.domain.model.TajwidRuleType

class HifzhunaTypeConverters {

    @TypeConverter
    fun fromRevelationType(value: RevelationType): String = value.name

    @TypeConverter
    fun toRevelationType(value: String): RevelationType =
        RevelationType.valueOf(value)

    @TypeConverter
    fun fromTajwidRuleType(value: TajwidRuleType?): String? = value?.name

    @TypeConverter
    fun toTajwidRuleType(value: String?): TajwidRuleType? =
        value?.let { TajwidRuleType.valueOf(it) }

    @TypeConverter
    fun fromMushafMode(value: MushafMode): String = value.name

    @TypeConverter
    fun toMushafMode(value: String): MushafMode =
        MushafMode.valueOf(value)

    @TypeConverter
    fun fromAudioDownloadStatus(value: AudioDownloadStatus): String = value.name

    @TypeConverter
    fun toAudioDownloadStatus(value: String): AudioDownloadStatus =
        AudioDownloadStatus.valueOf(value)

    @TypeConverter
    fun fromHafalanStatus(value: HafalanStatus): String = value.name

    @TypeConverter
    fun toHafalanStatus(value: String): HafalanStatus =
        HafalanStatus.valueOf(value)
}