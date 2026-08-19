package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BindingsModule {

    /** BaseViewModel / the mapper depend on the abstraction; ErrorStateHelper implements it. */
    @Binds
    @Singleton
    abstract fun bindErrorMessageResolver(impl: ErrorStateHelper): ErrorMessageResolver
}
