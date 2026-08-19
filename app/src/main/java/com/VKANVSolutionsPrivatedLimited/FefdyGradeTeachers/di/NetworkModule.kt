package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.BuildConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.AuthInterceptor
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.CallTraceEventListener
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** A single shared Gson instance (reused by the converter and error parsing). */
    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    /** Body logging only in debug; Authorization header is always redacted. */
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor =
        HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        loggingInterceptor: HttpLoggingInterceptor,
        callTrace: CallTraceEventListener,
    ): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            // Debug only: per-phase trace (DNS/TCP/TLS/request/response) so a stalled call
            // can be pinned to the phase that never finished. The logging interceptor alone
            // prints nothing at all while a call hangs.
            .apply { if (BuildConfig.DEBUG) eventListener(callTrace) }
            .build()

    /**
     * Primary app Retrofit. Qualified so additional Retrofit instances (e.g. a different
     * base URL or auth scheme) can be added later without ambiguity.
     */
    @Provides
    @Singleton
    @Named("AppServices")
    fun provideRetrofit(client: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    // NOTE: feature service interfaces (e.g. AuthApi) are provided in their own feature
    // DI module using this @Named("AppServices") Retrofit. None are added yet — no screen
    // has been built.
}
