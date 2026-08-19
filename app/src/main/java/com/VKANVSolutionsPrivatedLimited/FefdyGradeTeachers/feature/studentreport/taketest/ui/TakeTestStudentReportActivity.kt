package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.ui

import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showErrorSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityTakeTestStudentReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.StudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.SubChapterStatusReport
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Take Test Report — one student's test mastery through every subchapter of the chosen
 * chapter. Two states are rendered independently: the student list owns the whole screen
 * (spinner / error / content), while the per-student report owns only the card at the
 * bottom, so switching student never tears down the header or the picker.
 */
@AndroidEntryPoint
class TakeTestStudentReportActivity : BaseActivity<ActivityTakeTestStudentReportBinding>() {

    private val viewModel: TakeTestStudentReportViewModel by viewModels()
    private val adapter = TakeTestSubChapterAdapter()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityTakeTestStudentReportBinding =
        ActivityTakeTestStudentReportBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()

        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.loadStudents() }
        binding.fieldStudent.setOnClickListener { onStudentClick() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        binding.rvSubChapters.layoutManager = LinearLayoutManager(this)
        binding.rvSubChapters.adapter = adapter

        observe()
    }

    private fun observe() {
        viewModel.studentsState.observe(this) { onStudentsState(it) }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
        viewModel.selectedStudent.observe(this) { student ->
            if (student == null) {
                binding.tvStudent.setText(R.string.ttr_select_student_hint)
                binding.tvStudent.setTextColor(ContextCompat.getColor(this, R.color.cr_placeholder))
            } else {
                binding.tvStudent.text = student.name
                binding.tvStudent.setTextColor(ContextCompat.getColor(this, R.color.cr_value))
            }
        }
        viewModel.reportState.observe(this) { onReportState(it) }
    }

    // ---------------------------------------------------------------- student list

    private fun onStudentsState(state: UiState<StudentListData>) {
        when (state) {
            is UiState.Idle, is UiState.Loading -> {
                binding.progressStudents.isVisible = true
                binding.swipeRefresh.isVisible = false
                binding.stateView.isVisible = false
            }
            is UiState.Error -> {
                binding.progressStudents.isVisible = false
                binding.swipeRefresh.isVisible = false
                binding.stateView.isVisible = true
                val display = errorStateHelper.display(state)
                binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
                binding.tvStateMessage.text = display.message
            }
            is UiState.Success -> {
                binding.progressStudents.isVisible = false
                if (state.data.students.isEmpty()) {
                    // Nothing to pick means nothing to report on — retry would not help.
                    binding.swipeRefresh.isVisible = false
                    binding.stateView.isVisible = true
                    binding.btnRetry.isVisible = false
                    binding.tvStateMessage.setText(R.string.ttr_no_students)
                } else {
                    binding.stateView.isVisible = false
                    binding.swipeRefresh.isVisible = true
                    binding.tvClassName.text = state.data.className
                    // Already sent as "<Subject> - <Chapter>".
                    binding.tvChapterName.text = state.data.subjectAndChapter
                }
            }
        }
    }

    private fun onStudentClick() {
        val students = viewModel.students()
        if (students.isEmpty()) return
        val popup = ListPopupWindow(this)
        popup.anchorView = binding.fieldStudent
        popup.width = binding.fieldStudent.width
        popup.isModal = true
        popup.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, students.map { it.name }),
        )
        popup.setOnItemClickListener { _, _, position, _ ->
            viewModel.selectStudent(students[position])
            popup.dismiss()
        }
        popup.show()
    }

    // ---------------------------------------------------------------- subchapter rows

    private fun onReportState(state: UiState<List<SubChapterStatusReport>>) {
        val loading = state is UiState.Loading
        binding.progressReport.isVisible = loading
        // The previous student's rows are cleared while the next report loads.
        binding.rvSubChapters.isVisible = state is UiState.Success && state.data.isNotEmpty()

        when (state) {
            is UiState.Idle, is UiState.Loading -> {
                binding.tvReportMessage.isVisible = false
                if (loading) adapter.submitList(emptyList())
            }
            is UiState.Error -> {
                adapter.submitList(emptyList())
                binding.tvReportMessage.isVisible = true
                binding.tvReportMessage.text = errorStateHelper.display(state).message
                binding.ttrRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.retryReport() }
            }
            is UiState.Success -> {
                adapter.submitList(state.data)
                binding.tvReportMessage.isVisible = state.data.isEmpty()
                if (state.data.isEmpty()) {
                    binding.tvReportMessage.setText(R.string.ttr_no_subchapters)
                }
            }
        }
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.ttrRoot) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            binding.contentScroll.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    companion object {
        const val EXTRA_STANDARD_ID = "standard_id"
        const val EXTRA_SUBJECT_ID = "subject_id"
        const val EXTRA_CHAPTER_ID = "chapter_id"
        const val EXTRA_BOOK_TYPE_ID = "book_type_id"

        private const val TOOLBAR_HEIGHT_DP = 64
    }
}
