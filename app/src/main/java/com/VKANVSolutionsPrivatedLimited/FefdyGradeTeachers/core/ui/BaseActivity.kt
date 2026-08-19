package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.RouterActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.connectivity.ConnectivityObserver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.session.SessionManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Base for every activity (the app is Activity-only). Owns two cross-cutting concerns:
 *
 *  1. ViewBinding — inflated once in onCreate and set as the content view. An activity's
 *     binding lives as long as the activity, so there's nothing to null out.
 *
 *  2. Connectivity -> retry — collects the app-scoped [ConnectivityObserver] with
 *     repeatOnLifecycle(STARTED). On a false->true edge it calls retryPending() on the
 *     ViewModels returned by [viewModelsForRetry]. This never touches error UI (the
 *     no-internet UI is derived from UiState by each screen), so there is no coupling
 *     between "show error" and "observe connectivity", and no manual register/unregister.
 *
 * Every screen is edge-to-edge; subclasses apply their own WindowInsets in onCreate.
 * Subclasses must be annotated @AndroidEntryPoint for the injected observer to be provided.
 */
abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {

    @Inject
    lateinit var connectivityObserver: ConnectivityObserver

    @Inject
    lateinit var sessionManager: SessionManager

    protected lateinit var binding: VB

    /** Tracks the previous connectivity value so we fire only on the false->true edge. */
    private var wasOnline: Boolean? = null

    private var forceLogoutDialog: Dialog? = null

    protected abstract fun inflateBinding(): VB

    /** ViewModels whose pending requests should be replayed when connectivity returns. */
    protected open fun viewModelsForRetry(): List<BaseViewModel> = emptyList()

    /**
     * Screens that should NOT react to the app-wide force-logout signal. Only the auth
     * screens override this — everywhere else a 401 must kick the user out.
     */
    protected open fun handlesForceLogout(): Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = inflateBinding()
        setContentView(binding.root)
        observeConnectivity()
        observeForceLogout()
    }

    /**
     * Collected with repeatOnLifecycle(STARTED), so only the visible screen reacts — the user
     * sees exactly one dialog no matter how many activities are stacked.
     */
    private fun observeForceLogout() {
        if (!handlesForceLogout()) return
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                sessionManager.forceLogout.collect { shouldLogout ->
                    if (shouldLogout) showForceLogoutDialog()
                }
            }
        }
    }

    private fun showForceLogoutDialog() {
        if (forceLogoutDialog?.isShowing == true || isFinishing) return
        forceLogoutDialog = MaterialAlertDialogBuilder(this)
            .setMessage(R.string.force_logout_message)
            .setCancelable(false)
            .setPositiveButton(R.string.force_logout_ok) { _, _ -> completeForceLogout() }
            .show()
    }

    private fun completeForceLogout() {
        lifecycleScope.launch {
            sessionManager.clearSession()
            sessionManager.consume()
            startActivity(
                Intent(this@BaseActivity, RouterActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                },
            )
            finish()
        }
    }

    override fun onDestroy() {
        forceLogoutDialog?.dismiss()
        forceLogoutDialog = null
        super.onDestroy()
    }

    private fun observeConnectivity() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                connectivityObserver.isOnline.collect { online ->
                    val previous = wasOnline
                    wasOnline = online
                    if (previous == false && online) {
                        viewModelsForRetry().forEach { it.retryPending() }
                    }
                }
            }
        }
    }
}
