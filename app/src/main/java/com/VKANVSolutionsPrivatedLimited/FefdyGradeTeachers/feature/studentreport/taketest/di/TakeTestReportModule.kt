package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.TakeTestReportApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TakeTestReportModule {

    @Provides
    @Singleton
    fun provideTakeTestReportApi(@Named("AppServices") retrofit: Retrofit): TakeTestReportApi =
        retrofit.create(TakeTestReportApi::class.java)
}
