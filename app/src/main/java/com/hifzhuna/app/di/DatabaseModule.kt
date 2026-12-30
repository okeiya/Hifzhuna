package com.hifzhuna.app.di

import android.content.Context
import com.hifzhuna.app.data.local.db.AppDatabase
import com.hifzhuna.app.data.local.db.dao.AudioDao
import com.hifzhuna.app.data.local.db.dao.AyahDao
import com.hifzhuna.app.data.local.db.dao.HafalanDao
import com.hifzhuna.app.data.local.db.dao.ProfileDao
import com.hifzhuna.app.data.local.db.dao.SurahDao
import com.hifzhuna.app.data.local.db.dao.TajwidDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase = AppDatabase.build(context)

    @Provides
    fun provideSurahDao(db: AppDatabase): SurahDao = db.surahDao()

    @Provides
    fun provideAyahDao(db: AppDatabase): AyahDao = db.ayahDao()

    @Provides
    fun provideTajwidDao(db: AppDatabase): TajwidDao = db.tajwidDao()

    @Provides
    fun provideAudioDao(db: AppDatabase): AudioDao = db.audioDao()

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideHafalanDao(db: AppDatabase): HafalanDao = db.hafalanDao()
}