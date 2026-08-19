package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.HomeworkApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HomeworkModule {

    @Provides
    @Singleton
    fun provideHomeworkApi(@Named("AppServices") retrofit: Retrofit): HomeworkApi =
        retrofit.create(HomeworkApi::class.java)
}
