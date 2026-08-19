package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers

import android.app.Application
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.Logger
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application entry point. Hilt's dependency graph is rooted here.
 *
 * Nothing screen-specific lives here — only app-scoped, one-time setup.
 */
@HiltAndroidApp
class App : Application() {

    @Inject
    lateinit var logger: Logger

    override fun onCreate() {
        super.onCreate()
        // Logger self-installs its debug tree only in debug builds; no-op in release.
        logger.install()
    }
}
