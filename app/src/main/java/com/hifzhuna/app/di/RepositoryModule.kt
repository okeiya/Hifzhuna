package com.hifzhuna.app.di

import com.hifzhuna.app.data.repository.HafalanRepositoryImpl
import com.hifzhuna.app.domain.repository.HafalanRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHafalanRepository(
        impl: HafalanRepositoryImpl
    ): HafalanRepository
}