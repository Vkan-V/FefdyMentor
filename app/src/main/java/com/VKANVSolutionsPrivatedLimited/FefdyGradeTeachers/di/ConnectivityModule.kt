package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di

import android.content.Context
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.connectivity.ConnectivityObserver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.connectivity.NetworkConnectivityObserver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ConnectivityModule {

    @Provides
    @Singleton
    fun provideConnectivityObserver(
        @ApplicationContext context: Context,
        @ApplicationScope appScope: CoroutineScope,
    ): ConnectivityObserver = NetworkConnectivityObserver(context, appScope)
}
