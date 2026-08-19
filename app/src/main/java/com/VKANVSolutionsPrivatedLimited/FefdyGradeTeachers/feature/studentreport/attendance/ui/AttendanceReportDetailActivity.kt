package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityAttendanceReportDetailBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model.AttendanceReport
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AttendanceReportDetailActivity : BaseActivity<ActivityAttendanceReportDetailBinding>() {

    private val viewModel: AttendanceReportDetailViewModel by viewModels()
    private val adapter = AttendanceReportAdapter()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityAttendanceReportDetailBinding =
        ActivityAttendanceReportDetailBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.rvRows.layoutManager = LinearLayoutManager(this)
        binding.rvRows.adapter = adapter

        viewModel.state.observe(this) { render(it) }
    }

    private fun render(state: UiState<AttendanceReport>) {
        when (state) {
            is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success ->
                if (state.data.rows.isEmpty()) showEmpty() else showData(state.data)
        }
    }

    private fun showLoading() {
        binding.progress.isVisible = true
        binding.stateView.isVisible = false
        setTableVisible(false)
    }

    private fun showError(state: UiState.Error) {
        binding.progress.isVisible = false
        setTableVisible(false)
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(state)
        binding.tvStateMessage.text = display.message
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showEmpty() {
        binding.progress.isVisible = false
        setTableVisible(false)
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.ar_empty)
        binding.btnRetry.isVisible = false
    }

    private fun showData(report: AttendanceReport) {
        binding.progress.isVisible = false
        binding.stateView.isVisible = false
        setTableVisible(true)
        binding.tvTotalDays.text = getString(R.string.ar_total_days, report.totalWorkingDays)
        adapter.submitList(report.rows)
    }

    private fun setTableVisible(visible: Boolean) {
        binding.tvTotalDays.isVisible = visible
        binding.tableHeader.isVisible = visible
        binding.rvRows.isVisible = visible
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.arDetailRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }
    }

    companion object {
        const val EXTRA_MONTH = "month"
    }
}
