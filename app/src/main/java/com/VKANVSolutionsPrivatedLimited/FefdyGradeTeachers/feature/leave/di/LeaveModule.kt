package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.LeaveApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LeaveModule {

    @Provides
    @Singleton
    fun provideLeaveApi(@Named("AppServices") retrofit: Retrofit): LeaveApi =
        retrofit.create(LeaveApi::class.java)
}
