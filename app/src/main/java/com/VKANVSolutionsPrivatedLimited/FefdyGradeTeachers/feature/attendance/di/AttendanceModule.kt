package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.AttendanceApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AttendanceModule {

    @Provides
    @Singleton
    fun provideAttendanceApi(@Named("AppServices") retrofit: Retrofit): AttendanceApi =
        retrofit.create(AttendanceApi::class.java)
}
