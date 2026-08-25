package com.jo.autoclicker.di

import com.jo.autoclicker.data.repository.PreferencesRepositoryImpl
import com.jo.autoclicker.data.repository.ProfileRepositoryImpl
import com.jo.autoclicker.data.repository.VolumeLockRepositoryImpl
import com.jo.autoclicker.domain.repository.PreferencesRepository
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.repository.VolumeLockRepository
import com.jo.autoclicker.util.DataExporter
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        impl: ProfileRepositoryImpl
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindVolumeLockRepository(
        impl: VolumeLockRepositoryImpl
    ): VolumeLockRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(
        impl: PreferencesRepositoryImpl
    ): PreferencesRepository

    companion object {
        @Provides
        @Singleton
        fun provideDataExporter(): DataExporter {
            return DataExporter()
        }
    }
}
