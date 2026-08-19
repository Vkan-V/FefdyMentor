package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.HomeworkReportApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HomeworkReportModule {

    @Provides
    @Singleton
    fun provideHomeworkReportApi(@Named("AppServices") retrofit: Retrofit): HomeworkReportApi =
        retrofit.create(HomeworkReportApi::class.java)
}
