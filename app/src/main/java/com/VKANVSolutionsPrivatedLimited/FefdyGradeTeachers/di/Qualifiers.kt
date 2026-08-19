package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di

import javax.inject.Qualifier

/** The IO CoroutineDispatcher — injected (not hardcoded) so it can be swapped in tests. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

/** A long-lived, app-scoped CoroutineScope (SupervisorJob) for app-scoped observers. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
