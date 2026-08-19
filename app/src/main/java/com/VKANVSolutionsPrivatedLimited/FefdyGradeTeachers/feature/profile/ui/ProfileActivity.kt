package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.ui

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import coil.load
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.RouterActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showErrorSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityProfileBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model.Profile
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ProfileActivity : BaseActivity<ActivityProfileBinding>() {

    private val viewModel: ProfileViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityProfileBinding =
        ActivityProfileBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.ivCamera.setOnClickListener {
            binding.root.showTimedSnackbar(R.string.profile_photo_coming_soon)
        }
        binding.btnLogout.setOnClickListener { confirmLogout() }
        observeProfile()
        observeLogout()
    }

    private fun observeProfile() {
        viewModel.profileState.observe(this) { state ->
            when (state) {
                is UiState.Idle -> binding.progressProfile.isVisible = false
                is UiState.Loading -> binding.progressProfile.isVisible = true
                is UiState.Success -> {
                    binding.progressProfile.isVisible = false
                    bindProfile(state.data)
                }
                is UiState.Error -> {
                    binding.progressProfile.isVisible = false
                    // No data -> show placeholders; only offer Retry when the error is
                    // actually retryable (network/timeout/server), not for informational
                    // 4xx errors.
                    clearFields()
                    binding.root.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.reloadProfile() }
                    viewModel.onProfileErrorHandled()
                }
            }
        }
    }

    private fun observeLogout() {
        viewModel.logoutState.observe(this) { state ->
            when (state) {
                is UiState.Idle -> setLoggingOut(false)
                is UiState.Loading -> setLoggingOut(true)
                is UiState.Success -> goToLogin()
                is UiState.Error -> {
                    setLoggingOut(false)
                    binding.root.showTimedSnackbar(errorStateHelper.display(state).message)
                    viewModel.onLogoutErrorHandled()
                }
            }
        }
    }

    private fun bindProfile(profile: Profile) {
        setFieldValue(binding.tvName, profile.name)
        setFieldValue(binding.tvPhone, profile.phoneNumber)
        setFieldValue(binding.tvAddress, profile.address)
        binding.ivAvatar.load(profile.profileImageUrl) {
            placeholder(R.drawable.ic_avatar_placeholder)
            error(R.drawable.ic_avatar_placeholder)
            fallback(R.drawable.ic_avatar_placeholder)
        }
    }

    private fun clearFields() {
        setFieldValue(binding.tvName, "")
        setFieldValue(binding.tvPhone, "")
        setFieldValue(binding.tvAddress, "")
    }

    /** Shows the value, or the "please give your information" placeholder in hint color. */
    private fun setFieldValue(field: TextView, value: String) {
        if (value.isBlank()) {
            field.text = getString(R.string.profile_empty_field)
            field.setTextColor(ContextCompat.getColor(this, R.color.profile_hint))
        } else {
            field.text = value
            field.setTextColor(ContextCompat.getColor(this, R.color.profile_value))
        }
    }

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.logout_confirm_title)
            .setMessage(R.string.logout_confirm_message)
            .setNegativeButton(R.string.logout_confirm_cancel) { d, _ -> d.dismiss() }
            .setPositiveButton(R.string.logout_confirm_yes) { _, _ -> viewModel.logout() }
            .show()
    }

    private fun setLoggingOut(loading: Boolean) {
        binding.progressLogout.isVisible = loading
        binding.btnLogout.isEnabled = !loading
        binding.btnLogout.text = if (loading) "" else getString(R.string.profile_logout)
    }

    private fun goToLogin() {
        startActivity(
            Intent(this, RouterActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            },
        )
        finish()
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.profileRoot) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            binding.profileScroll.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    private companion object {
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
