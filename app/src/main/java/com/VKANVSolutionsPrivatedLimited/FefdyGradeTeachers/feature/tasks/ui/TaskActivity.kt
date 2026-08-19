package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.TextView
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityTaskBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.BottomSheetReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskFilter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskStatus
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.isOverdue
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TaskActivity : BaseActivity<ActivityTaskBinding>() {

    private val viewModel: TaskViewModel by viewModels()
    private val adapter = TaskAdapter(onClick = ::openReportSheet)

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private var reportSheet: BottomSheetDialog? = null
    private var sheetBinding: BottomSheetReportBinding? = null

    override fun inflateBinding(): ActivityTaskBinding =
        ActivityTaskBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.reload() }
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        binding.chipAll.setOnClickListener { viewModel.setFilter(TaskFilter.ALL) }
        binding.chipPending.setOnClickListener { viewModel.setFilter(TaskFilter.PENDING) }
        binding.chipCompleted.setOnClickListener { viewModel.setFilter(TaskFilter.COMPLETED) }
        binding.chipIncompleted.setOnClickListener { viewModel.setFilter(TaskFilter.INCOMPLETE) }

        observe()
    }

    override fun onDestroy() {
        reportSheet?.dismiss()
        reportSheet = null
        sheetBinding = null
        super.onDestroy()
    }

    private fun observe() {
        viewModel.state.observe(this) { render() }
        viewModel.selectedFilter.observe(this) { render() }
        viewModel.reportState.observe(this) { onReportState(it) }
    }

    // ---------------------------------------------------------------- list rendering

    private fun render() {
        when (val state = viewModel.state.value) {
            null, is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success -> {
                if (state.data.isEmpty()) showOverallEmpty()
                else showData(state.data, viewModel.selectedFilter.value ?: TaskFilter.ALL)
            }
        }
    }

    private fun showLoading() {
        binding.progressTask.isVisible = true
        binding.filterScroll.isVisible = false
        binding.rvTasks.isVisible = false
        binding.stateView.isVisible = false
    }

    private fun showOverallEmpty() {
        binding.progressTask.isVisible = false
        binding.filterScroll.isVisible = false
        binding.rvTasks.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.tasks_empty)
        binding.btnRetry.isVisible = false
    }

    private fun showError(error: UiState.Error) {
        binding.progressTask.isVisible = false
        binding.filterScroll.isVisible = false
        binding.rvTasks.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(error)
        binding.tvStateMessage.text = display.message
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showData(master: List<TaskItem>, filter: TaskFilter) {
        binding.progressTask.isVisible = false
        binding.filterScroll.isVisible = true
        renderChips(master, filter)

        val filtered = master.filter { filter.matches(it.status) }
        if (filtered.isEmpty()) {
            binding.rvTasks.isVisible = false
            binding.stateView.isVisible = true
            binding.tvStateMessage.setText(R.string.tasks_empty)
            binding.btnRetry.isVisible = false
        } else {
            binding.stateView.isVisible = false
            binding.rvTasks.isVisible = true
            adapter.submitList(filtered)
        }
    }

    private fun renderChips(master: List<TaskItem>, selected: TaskFilter) {
        val pending = master.count { it.status == TaskStatus.PENDING }
        val completed = master.count { it.status == TaskStatus.COMPLETED }
        val incomplete = master.count { it.status == TaskStatus.INCOMPLETE }

        binding.chipAll.text = chipText(R.string.task_filter_all, master.size)
        binding.chipPending.text = chipText(R.string.task_filter_pending, pending)
        binding.chipCompleted.text = chipText(R.string.task_filter_completed, completed)
        binding.chipIncompleted.text = chipText(R.string.task_filter_incompleted, incomplete)

        styleChip(binding.chipAll, selected == TaskFilter.ALL)
        styleChip(binding.chipPending, selected == TaskFilter.PENDING)
        styleChip(binding.chipCompleted, selected == TaskFilter.COMPLETED)
        styleChip(binding.chipIncompleted, selected == TaskFilter.INCOMPLETE)
    }

    private fun chipText(@StringRes labelRes: Int, count: Int): String =
        getString(R.string.task_filter_format, getString(labelRes), count)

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

    // ---------------------------------------------------------------- report sheet

    private fun openReportSheet(task: TaskItem) {
        val b = BottomSheetReportBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(b.root)
        // A Dialog has its own Window, separate from the Activity's — the manifest's
        // windowSoftInputMode doesn't reach it, so without this the keyboard covers the
        // remarks field instead of the sheet resizing to make room for it.
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        bindSheetHeader(b, task)

        val editable = task.status != TaskStatus.COMPLETED
        b.tilRemarks.isVisible = editable
        b.buttonsGroup.isVisible = editable
        b.tvRemarksReadonly.isVisible = !editable
        b.tvLockMessage.isVisible = !editable

        // An already-Incompleted task can only move to Complete — hide "Save as Incomplete".
        b.btnSaveIncomplete.isVisible = task.status != TaskStatus.INCOMPLETE

        if (editable) {
            b.etRemarks.setText(task.remarks)
            updateSaveButtons(b, task.remarks)
            b.etRemarks.doAfterTextChanged {
                b.tilRemarks.error = null
                updateSaveButtons(b, it?.toString().orEmpty())
            }
            b.btnSaveComplete.setOnClickListener { submitReport(task, TaskStatus.COMPLETED) }
            b.btnSaveIncomplete.setOnClickListener { submitReport(task, TaskStatus.INCOMPLETE) }
            b.btnCancel.setOnClickListener { dialog.dismiss() }
        } else {
            b.tvRemarksReadonly.text = task.remarks
        }

        dialog.setOnDismissListener {
            if (reportSheet === dialog) {
                reportSheet = null
                sheetBinding = null
            }
        }
        reportSheet = dialog
        sheetBinding = b
        dialog.show()
    }

    private fun bindSheetHeader(b: BottomSheetReportBinding, task: TaskItem) {
        val overdue = task.isOverdue()
        val (labelRes, bgRes, textRes) = statusStyle(task.status)
        b.tvSheetStatus.setText(labelRes)
        b.tvSheetStatus.backgroundTintList =
            ColorStateList.valueOf(ContextCompat.getColor(this, bgRes))
        b.tvSheetStatus.setTextColor(ContextCompat.getColor(this, textRes))
        b.tvSheetOverdue.isVisible = overdue
        b.tvSheetTaskNo.text = task.id?.let { getString(R.string.sheet_task_number, it) }.orEmpty()
        b.tvSheetDescription.text = task.description
        b.tvSheetAssigned.text = task.assignedDate
        b.tvSheetDue.text = task.finalDate
        b.tvSheetDue.setTextColor(
            ContextCompat.getColor(
                this,
                if (overdue) R.color.task_due_overdue else R.color.task_value,
            ),
        )
    }

    private fun updateSaveButtons(b: BottomSheetReportBinding, remarks: String) {
        val enabled = remarks.isNotBlank()
        b.btnSaveComplete.isEnabled = enabled
        b.btnSaveIncomplete.isEnabled = enabled
    }

    private fun submitReport(task: TaskItem, newStatus: TaskStatus) {
        val b = sheetBinding ?: return
        val remarks = b.etRemarks.text?.toString()?.trim().orEmpty()
        if (remarks.isBlank()) {
            b.tilRemarks.error = getString(R.string.error_remarks_required)
            return
        }
        viewModel.reportTask(task.id, newStatus, remarks)
    }

    private fun onReportState(state: UiState<TaskItem>) {
        when (state) {
            is UiState.Loading -> setSheetSubmitting(true)
            is UiState.Success -> {
                reportSheet?.dismiss()
                binding.taskRoot.showTimedSnackbar(R.string.report_success)
                viewModel.onReportHandled()
            }
            is UiState.Error -> {
                setSheetSubmitting(false)
                binding.taskRoot.showTimedSnackbar(errorStateHelper.display(state).message)
                viewModel.onReportHandled()
            }
            is UiState.Idle -> setSheetSubmitting(false)
        }
    }

    private fun setSheetSubmitting(submitting: Boolean) {
        val b = sheetBinding ?: return
        b.progressReport.isVisible = submitting
        b.btnCancel.isEnabled = !submitting
        if (submitting) {
            b.btnSaveComplete.isEnabled = false
            b.btnSaveIncomplete.isEnabled = false
        } else {
            updateSaveButtons(b, b.etRemarks.text?.toString().orEmpty())
        }
    }

    private fun statusStyle(status: TaskStatus): Triple<Int, Int, Int> = when (status) {
        TaskStatus.PENDING -> Triple(
            R.string.task_status_pending,
            R.color.task_pending_bg,
            R.color.task_pending_text,
        )
        TaskStatus.COMPLETED -> Triple(
            R.string.task_status_completed,
            R.color.task_completed_bg,
            R.color.task_completed_text,
        )
        TaskStatus.INCOMPLETE -> Triple(
            R.string.task_status_incomplete,
            R.color.task_incomplete_bg,
            R.color.task_incomplete_text,
        )
    }

    private fun applyInsets() {
        val baseBottom = (LIST_BOTTOM_PADDING_DP * resources.displayMetrics.density).toInt()
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.taskRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            binding.rvTasks.updatePadding(bottom = baseBottom + bars.bottom)
            insets
        }
    }

    private companion object {
        const val LIST_BOTTOM_PADDING_DP = 16
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
