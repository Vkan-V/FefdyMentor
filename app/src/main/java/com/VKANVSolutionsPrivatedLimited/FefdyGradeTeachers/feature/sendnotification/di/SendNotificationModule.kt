package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.SendNotificationApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SendNotificationModule {

    @Provides
    @Singleton
    fun provideSendNotificationApi(@Named("AppServices") retrofit: Retrofit): SendNotificationApi =
        retrofit.create(SendNotificationApi::class.java)
}
