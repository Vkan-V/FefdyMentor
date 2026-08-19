package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.ui

import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityNotificationBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.domain.model.NotificationItem
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class NotificationActivity : BaseActivity<ActivityNotificationBinding>() {

    private val viewModel: NotificationViewModel by viewModels()
    private val adapter = NotificationAdapter()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityNotificationBinding =
        ActivityNotificationBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.reload() }
        binding.rvNotifications.layoutManager = LinearLayoutManager(this)
        binding.rvNotifications.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }
        observeState()
    }

    private fun observeState() {
        viewModel.state.observe(this) { state ->
            when (state) {
                is UiState.Idle, is UiState.Loading -> showLoading()
                is UiState.Success -> {
                    if (state.data.isEmpty()) showEmpty() else showList(state.data)
                }
                is UiState.Error -> showError(state)
            }
        }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
    }

    private fun showLoading() {
        binding.progressNotif.isVisible = true
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = false
    }

    private fun showList(items: List<NotificationItem>) {
        binding.progressNotif.isVisible = false
        binding.stateView.isVisible = false
        binding.swipeRefresh.isVisible = true
        adapter.submitList(items)
    }

    private fun showEmpty() {
        binding.progressNotif.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.notif_empty_message)
        binding.btnRetry.isVisible = false
    }

    private fun showError(error: UiState.Error) {
        binding.progressNotif.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(error)
        binding.tvStateMessage.text = display.message
        // Retry only when the error is actually retryable; informational 4xx errors get no
        // action button (reload() would just replay the same non-retryable request).
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun applyInsets() {
        val baseBottom = (LIST_BOTTOM_PADDING_DP * resources.displayMetrics.density).toInt()
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.notifRoot) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // The toolbar grows into the status bar area so its white background covers it,
            // instead of the root's screen_bg showing through; the list scrolls above the
            // nav bar.
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            binding.rvNotifications.updatePadding(bottom = baseBottom + bars.bottom)
            insets
        }
    }

    private companion object {
        const val LIST_BOTTOM_PADDING_DP = 16
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
