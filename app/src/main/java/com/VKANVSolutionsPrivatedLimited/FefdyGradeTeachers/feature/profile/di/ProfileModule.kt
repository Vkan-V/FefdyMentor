package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.ProfileApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProfileModule {

    @Provides
    @Singleton
    fun provideProfileApi(@Named("AppServices") retrofit: Retrofit): ProfileApi =
        retrofit.create(ProfileApi::class.java)
}
