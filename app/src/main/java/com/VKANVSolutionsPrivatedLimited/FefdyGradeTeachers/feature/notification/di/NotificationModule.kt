package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.NotificationApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule {

    @Provides
    @Singleton
    fun provideNotificationApi(@Named("AppServices") retrofit: Retrofit): NotificationApi =
        retrofit.create(NotificationApi::class.java)
}
