package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.TimetableApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TimetableModule {

    @Provides
    @Singleton
    fun provideTimetableApi(@Named("AppServices") retrofit: Retrofit): TimetableApi =
        retrofit.create(TimetableApi::class.java)
}
