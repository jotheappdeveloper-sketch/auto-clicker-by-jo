package com.jo.autoclicker.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ServiceModule {
    // Service-scoped or service-related dependencies can be provided here.
}
