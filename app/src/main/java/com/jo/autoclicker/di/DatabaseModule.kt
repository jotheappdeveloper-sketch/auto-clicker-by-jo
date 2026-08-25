package com.jo.autoclicker.di

import android.content.Context
import com.jo.autoclicker.data.local.db.AppDatabase
import com.jo.autoclicker.data.local.db.dao.ClickTargetDao
import com.jo.autoclicker.data.local.db.dao.ProfileDao
import com.jo.autoclicker.data.local.db.dao.SwipeTargetDao
import com.jo.autoclicker.data.local.db.dao.VolumeLockConfigDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCoroutineScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob())
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
        scope: CoroutineScope
    ): AppDatabase {
        return AppDatabase.getInstance(context, scope)
    }

    @Provides
    fun provideProfileDao(db: AppDatabase): ProfileDao = db.profileDao()

    @Provides
    fun provideClickTargetDao(db: AppDatabase): ClickTargetDao = db.clickTargetDao()

    @Provides
    fun provideSwipeTargetDao(db: AppDatabase): SwipeTargetDao = db.swipeTargetDao()

    @Provides
    fun provideVolumeLockConfigDao(db: AppDatabase): VolumeLockConfigDao = db.volumeLockConfigDao()
}
