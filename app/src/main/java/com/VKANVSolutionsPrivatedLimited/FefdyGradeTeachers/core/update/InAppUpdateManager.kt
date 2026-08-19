package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.update

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.Logger
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Google Play in-app updates — IMMEDIATE only. Every build this app ships is meant to be
 * mandatory, so there is deliberately no flexible/background-download path anywhere: as soon
 * as a newer version is on Play, the user is blocked behind the full-screen native update UI
 * until they update.
 *
 * Callers just call [checkForUpdate] from both onCreate and onResume of whichever screen owns
 * the [ActivityResultLauncher] (currently MainActivity). One method covers both cases Play
 * distinguishes between:
 *  - UPDATE_AVAILABLE: a newer version exists and hasn't been offered yet — start the flow.
 *  - DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS: the user backgrounded the app mid-update (e.g. to
 *    grant a permission Play needs) — the flow has to be re-shown, it does not resume on its
 *    own. This is why onResume must call this too, not just onCreate.
 */
@Singleton
class InAppUpdateManager @Inject constructor(
    @ApplicationContext context: Context,
    private val logger: Logger,
) {

    private val manager: AppUpdateManager = AppUpdateManagerFactory.create(context)

    fun checkForUpdate(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        manager.appUpdateInfo
            .addOnSuccessListener { info -> maybeStartUpdate(info, launcher) }
            .addOnFailureListener { e -> logger.w("In-app update check failed: ${e.message}") }
    }

    private fun maybeStartUpdate(info: AppUpdateInfo, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val availability = info.updateAvailability()
        val isNewUpdate = availability == UpdateAvailability.UPDATE_AVAILABLE &&
            info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
        val isStalledUpdate = availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
        if (!isNewUpdate && !isStalledUpdate) return

        try {
            manager.startUpdateFlowForResult(
                info,
                launcher,
                AppUpdateOptions.newBuilder(AppUpdateType.IMMEDIATE).build(),
            )
        } catch (e: Exception) {
            logger.e("Failed to start in-app update flow", e)
        }
    }
}
