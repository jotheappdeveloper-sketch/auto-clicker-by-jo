package com.jo.autoclicker.di

import android.content.Context
import com.jo.autoclicker.data.local.datastore.GeneralPreferences
import com.jo.autoclicker.data.local.datastore.OverlayPreferences
import com.jo.autoclicker.data.local.datastore.SafetyPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideOverlayPreferences(@ApplicationContext context: Context): OverlayPreferences {
        return OverlayPreferences(context)
    }

    @Provides
    @Singleton
    fun provideGeneralPreferences(@ApplicationContext context: Context): GeneralPreferences {
        return GeneralPreferences(context)
    }

    @Provides
    @Singleton
    fun provideSafetyPreferences(@ApplicationContext context: Context): SafetyPreferences {
        return SafetyPreferences(context)
    }
}
