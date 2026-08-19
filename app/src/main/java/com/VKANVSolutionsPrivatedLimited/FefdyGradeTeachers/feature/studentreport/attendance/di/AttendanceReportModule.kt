package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.AttendanceReportApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AttendanceReportModule {

    @Provides
    @Singleton
    fun provideAttendanceReportApi(@Named("AppServices") retrofit: Retrofit): AttendanceReportApi =
        retrofit.create(AttendanceReportApi::class.java)
}
