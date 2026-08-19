package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.TaskApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TaskModule {

    @Provides
    @Singleton
    fun provideTaskApi(@Named("AppServices") retrofit: Retrofit): TaskApi =
        retrofit.create(TaskApi::class.java)
}
