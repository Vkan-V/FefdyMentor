package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.ui

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.InputMethodManager
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.MainActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : BaseActivity<ActivityLoginBinding>() {

    private val viewModel: LoginViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityLoginBinding =
        ActivityLoginBinding.inflate(layoutInflater)

    // Connectivity restore replays a pending login through this ViewModel.
    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    // A 401 on this screen is the "already logged in elsewhere -> force login?" prompt,
    // not a session takeover, so the force-logout dialog must not appear here.
    override fun handlesForceLogout(): Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        setupInput()
        observeState()
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.loginRoot) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            // Keep form content above the nav bar when the keyboard is closed.
            binding.formScroll.updatePadding(bottom = bars.bottom)
            // Scrolling just the form card inside itself looked wrong — the header stayed
            // put while only the bottom area shifted. Instead, slide the WHOLE screen
            // (image, rings and form together) up by the keyboard's height, like classic
            // pan-mode: the header rises off the top edge and the form comes up with it, so
            // everything moves as one instead of the card scrolling on its own underneath a
            // static header. The area the root vacates at the bottom is exactly what the
            // keyboard covers, so no gap is visible.
            binding.loginRoot.animate()
                .translationY(-ime.bottom.toFloat())
                .setDuration(150)
                .start()
            insets
        }
    }

    private fun setupInput() {
        // Clear a field's error as soon as the user edits it.
        binding.etUsername.doAfterTextChanged { binding.tilUsername.error = null }
        binding.etPassword.doAfterTextChanged { binding.tilPassword.error = null }

        binding.btnLogin.setOnClickListener {
            hideKeyboard()
            viewModel.submit(
                username = binding.etUsername.text?.toString().orEmpty(),
                password = binding.etPassword.text?.toString().orEmpty(),
            )
        }

        binding.tvForgotPassword.setOnClickListener {
            // Flow not specified yet — placeholder per product decision.
            binding.root.showTimedSnackbar(R.string.login_forgot_coming_soon)
        }
    }

    private fun observeState() {
        viewModel.formErrors.observe(this) { errors ->
            binding.tilUsername.error = errors.usernameError?.let { getString(it) }
            binding.tilPassword.error = errors.passwordError?.let { getString(it) }
        }

        viewModel.loginState.observe(this) { state ->
            when (state) {
                is UiState.Idle -> setLoading(false)
                is UiState.Loading -> setLoading(true)
                is UiState.Success -> {
                    setLoading(false)
                    goToHome()
                }
                is UiState.Error -> {
                    setLoading(false)
                    showErrorSnackbar(state)
                    viewModel.onErrorHandled()
                }
            }
        }

        viewModel.forceLoginRequired.observe(this) { event ->
            event.getContentIfNotHandled()?.let { showForceLoginDialog() }
        }
    }

    private fun showErrorSnackbar(error: UiState.Error) {
        val display = errorStateHelper.display(error)
        if (display.action == ErrorAction.RETRY) {
            Snackbar.make(binding.root, display.message, Snackbar.LENGTH_LONG)
                .setAction(display.actionLabel) { viewModel.retryPending() }
                .show()
        } else {
            binding.root.showTimedSnackbar(display.message)
        }
    }

    private fun showForceLoginDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_force_login_title)
            .setMessage(R.string.dialog_force_login_message)
            .setNegativeButton(R.string.dialog_force_login_negative) { d, _ -> d.dismiss() }
            .setPositiveButton(R.string.dialog_force_login_positive) { _, _ ->
                viewModel.confirmForceLogin()
            }
            .show()
    }

    private fun setLoading(loading: Boolean) {
        binding.progressLogin.isVisible = loading
        binding.btnLogin.isEnabled = !loading
        binding.btnLogin.text = if (loading) "" else getString(R.string.login_action)
        binding.tilUsername.isEnabled = !loading
        binding.tilPassword.isEnabled = !loading
    }

    private fun goToHome() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
        )
        finish()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(InputMethodManager::class.java)
        imm?.hideSoftInputFromWindow(binding.root.windowToken, 0)
    }
}
