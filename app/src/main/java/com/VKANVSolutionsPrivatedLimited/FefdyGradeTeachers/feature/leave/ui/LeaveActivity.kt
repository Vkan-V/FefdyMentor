package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityLeaveBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveFilter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveItem
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LeaveActivity : BaseActivity<ActivityLeaveBinding>() {

    private val viewModel: LeaveViewModel by viewModels()
    private val adapter = LeaveAdapter()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private val newRequestLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) viewModel.refresh()
    }

    override fun inflateBinding(): ActivityLeaveBinding =
        ActivityLeaveBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.rvLeave.layoutManager = LinearLayoutManager(this)
        binding.rvLeave.adapter = adapter

        binding.chipAll.setOnClickListener { viewModel.setFilter(LeaveFilter.ALL) }
        binding.chipPending.setOnClickListener { viewModel.setFilter(LeaveFilter.PENDING) }
        binding.chipApproved.setOnClickListener { viewModel.setFilter(LeaveFilter.APPROVED) }
        binding.chipRejected.setOnClickListener { viewModel.setFilter(LeaveFilter.REJECTED) }

        binding.fabAdd.setOnClickListener {
            newRequestLauncher.launch(Intent(this, NewLeaveRequestActivity::class.java))
        }

        viewModel.state.observe(this) { render() }
        viewModel.selectedFilter.observe(this) { render() }
    }

    private fun render() {
        when (val state = viewModel.state.value) {
            null, is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success -> {
                if (state.data.isEmpty()) showEmpty(filtersVisible = false)
                else showData(state.data, viewModel.selectedFilter.value ?: LeaveFilter.ALL)
            }
        }
    }

    private fun showLoading() {
        binding.progressLeave.isVisible = true
        binding.filterScroll.isVisible = false
        binding.rvLeave.isVisible = false
        binding.stateView.isVisible = false
    }

    private fun showError(error: UiState.Error) {
        binding.progressLeave.isVisible = false
        binding.filterScroll.isVisible = false
        binding.rvLeave.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(error)
        binding.tvStateMessage.text = display.message
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showEmpty(filtersVisible: Boolean) {
        binding.progressLeave.isVisible = false
        binding.filterScroll.isVisible = filtersVisible
        binding.rvLeave.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.leave_empty)
        binding.btnRetry.isVisible = false
    }

    private fun showData(all: List<LeaveItem>, filter: LeaveFilter) {
        binding.progressLeave.isVisible = false
        binding.filterScroll.isVisible = true
        styleChips(filter)

        val filtered = all.filter { filter.matches(it.status) }
        if (filtered.isEmpty()) {
            binding.rvLeave.isVisible = false
            binding.stateView.isVisible = true
            binding.tvStateMessage.setText(R.string.leave_empty)
            binding.btnRetry.isVisible = false
        } else {
            binding.stateView.isVisible = false
            binding.rvLeave.isVisible = true
            adapter.submitList(filtered)
        }
    }

    private fun styleChips(selected: LeaveFilter) {
        binding.chipAll.setText(R.string.leave_filter_all)
        binding.chipPending.setText(R.string.leave_filter_pending)
        binding.chipApproved.setText(R.string.leave_filter_approved)
        binding.chipRejected.setText(R.string.leave_filter_rejected)
        styleChip(binding.chipAll, selected == LeaveFilter.ALL)
        styleChip(binding.chipPending, selected == LeaveFilter.PENDING)
        styleChip(binding.chipApproved, selected == LeaveFilter.APPROVED)
        styleChip(binding.chipRejected, selected == LeaveFilter.REJECTED)
    }

    private fun styleChip(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(
            if (selected) R.drawable.bg_filter_chip_selected else R.drawable.bg_filter_chip_unselected,
        )
        chip.setTextColor(
            ContextCompat.getColor(
                this,
                if (selected) R.color.filter_chip_sel_text else R.color.filter_chip_unsel_text,
            ),
        )
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.leaveRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            root.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    private companion object {
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
