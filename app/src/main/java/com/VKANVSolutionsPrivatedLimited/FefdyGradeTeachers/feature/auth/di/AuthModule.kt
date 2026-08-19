package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.AuthApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideAuthApi(@Named("AppServices") retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)
}
