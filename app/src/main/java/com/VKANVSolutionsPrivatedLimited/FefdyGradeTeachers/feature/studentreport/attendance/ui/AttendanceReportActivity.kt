package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityAttendanceReportBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AttendanceReportActivity : BaseActivity<ActivityAttendanceReportBinding>() {

    private val viewModel: AttendanceReportViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityAttendanceReportBinding =
        ActivityAttendanceReportBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }

        setupMonthDropdown()
        binding.btnViewDetails.setOnClickListener { openDetails() }
        binding.btnGetPdf.setOnClickListener { viewModel.getPdf() }

        viewModel.batchName.observe(this) {
            binding.tvBatch.text = getString(R.string.ar_batch_format, it)
        }
        viewModel.className.observe(this) {
            binding.tvClass.text = getString(R.string.ar_class_format, it)
        }
        viewModel.selectedMonth.observe(this) { month ->
            if (binding.actvMonth.text.toString() != month) binding.actvMonth.setText(month, false)
            updateButtonsEnabled()
        }
        viewModel.pdfState.observe(this) { onPdfState(it) }
    }

    private fun setupMonthDropdown() {
        binding.actvMonth.isSaveEnabled = false // VM drives the selection; avoids stale restore
        binding.actvMonth.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, viewModel.months),
        )
        binding.actvMonth.setOnItemClickListener { _, _, position, _ ->
            viewModel.setMonth(viewModel.months[position])
        }
    }

    private fun openDetails() {
        val month = viewModel.selectedMonth.value ?: return
        startActivity(
            Intent(this, AttendanceReportDetailActivity::class.java)
                .putExtra(AttendanceReportDetailActivity.EXTRA_MONTH, month),
        )
    }

    private fun onPdfState(state: UiState<String>) {
        val loading = state is UiState.Loading
        binding.progressPdf.isVisible = loading
        binding.btnGetPdf.text = if (loading) "" else getString(R.string.ar_get_pdf)
        updateButtonsEnabled()

        when (state) {
            is UiState.Success -> {
                openPdf(state.data)
                viewModel.onPdfHandled()
            }
            is UiState.Error -> {
                binding.arRoot.showTimedSnackbar(errorStateHelper.display(state).message)
                viewModel.onPdfHandled()
            }
            else -> Unit
        }
    }

    private fun openPdf(url: String) {
        if (url.isBlank()) {
            binding.arRoot.showTimedSnackbar(R.string.ar_no_pdf)
            return
        }
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            binding.arRoot.showTimedSnackbar(R.string.ar_pdf_open_failed)
        }
    }

    private fun updateButtonsEnabled() {
        val enabled = viewModel.selectedMonth.value != null && viewModel.pdfState.value !is UiState.Loading
        binding.btnViewDetails.isEnabled = enabled
        binding.btnGetPdf.isEnabled = enabled
        binding.btnViewDetails.alpha = if (enabled) 1f else 0.5f
        binding.btnGetPdf.alpha = if (enabled) 1f else 0.5f
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.arRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // The toolbar itself grows into the status bar area so its white background
            // (bg_cr_toolbar) covers it, instead of the root's screen_bg showing through.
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
