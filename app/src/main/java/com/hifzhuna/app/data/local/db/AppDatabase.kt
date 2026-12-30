package com.hifzhuna.app.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hifzhuna.app.data.local.db.dao.AudioDao
import com.hifzhuna.app.data.local.db.dao.AyahDao
import com.hifzhuna.app.data.local.db.dao.HafalanDao
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.dao.SurahDao
import com.hifzhuna.app.data.local.db.dao.TajwidDao
import com.hifzhuna.app.data.local.db.entity.AyahAudioEntity
import com.hifzhuna.app.data.local.db.entity.AyahEntity
import com.hifzhuna.app.data.local.db.entity.BookmarkEntity
import com.hifzhuna.app.data.local.db.entity.HafalanSubmissionEntity
import com.hifzhuna.app.data.local.db.entity.HafalanTargetEntity
import com.hifzhuna.app.data.local.db.entity.LastReadEntity
import com.hifzhuna.app.data.local.db.entity.ProfileEntity
import com.hifzhuna.app.data.local.db.entity.ProfilePreferenceEntity
import com.hifzhuna.app.data.local.db.entity.SurahEntity
import com.hifzhuna.app.data.local.db.entity.TajwidMaterialEntity
import com.hifzhuna.app.data.local.db.entity.TajwidSpanEntity
import com.hifzhuna.app.domain.model.MushafMode

@Database(
    entities = [
        SurahEntity::class,
        AyahEntity::class,
        TajwidSpanEntity::class,
        TajwidMaterialEntity::class,
        AyahAudioEntity::class,
        ProfileEntity::class,
        ProfilePreferenceEntity::class,
        LastReadEntity::class,
        BookmarkEntity::class,
        HafalanTargetEntity::class,
        HafalanSubmissionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(HifzhunaTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun surahDao(): SurahDao
    abstract fun ayahDao(): AyahDao
    abstract fun tajwidDao(): TajwidDao
    abstract fun audioDao(): AudioDao
    abstract fun profileDao(): ProfileDao
    abstract fun hafalanDao(): HafalanDao

    companion object {
        const val DATABASE_NAME = "hifzhuna_local.db"
        private const val ASSET_DATABASE_PATH = "databases/hifzhuna.db"

        fun build(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .createFromAsset(ASSET_DATABASE_PATH)
                .addCallback(object : Callback() {
                    override fun onOpen(db: SupportSQLiteDatabase) {
                        super.onOpen(db)
                        db.execSQL("PRAGMA foreign_keys = ON;")
                        ensureDefaultProfileSeeded(db)
                    }
                })
                .build()
        }

        private fun ensureDefaultProfileSeeded(db: SupportSQLiteDatabase) {
            db.query("SELECT COUNT(*) FROM profiles").use { cursor ->
                if (cursor.moveToFirst() && cursor.getInt(0) == 0) {
                    val now = System.currentTimeMillis()
                    db.beginTransaction()
                    try {
                        db.execSQL(
                            """
                            INSERT INTO profiles (id, name, avatar_color_hex, is_active, created_at, updated_at)
                            VALUES (1, 'Hafizh Utama', '#0D9488', 1, ?, ?)
                            """.trimIndent(),
                            arrayOf<Any>(now, now)
                        )
                        db.execSQL(
                            """
                            INSERT INTO profile_preferences (
                                profile_id, is_dark_mode, show_translation,
                                arabic_font_size_sp, translation_font_size_sp, last_mushaf_mode
                            ) VALUES (1, 0, 0, 26.0, 14.0, ?)
                            """.trimIndent(),
                            arrayOf<Any>(MushafMode.NORMAL.name)
                        )
                        db.setTransactionSuccessful()
                    } finally {
                        db.endTransaction()
                    }
                }
            }
        }
    }
}