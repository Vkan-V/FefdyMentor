package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.ChapterReportApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ChapterReportModule {

    @Provides
    @Singleton
    fun provideChapterReportApi(@Named("AppServices") retrofit: Retrofit): ChapterReportApi =
        retrofit.create(ChapterReportApi::class.java)
}
