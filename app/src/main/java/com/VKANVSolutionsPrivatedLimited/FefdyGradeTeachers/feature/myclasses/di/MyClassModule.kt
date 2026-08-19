package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.MyClassApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MyClassModule {

    @Provides
    @Singleton
    fun provideMyClassApi(@Named("AppServices") retrofit: Retrofit): MyClassApi =
        retrofit.create(MyClassApi::class.java)
}
