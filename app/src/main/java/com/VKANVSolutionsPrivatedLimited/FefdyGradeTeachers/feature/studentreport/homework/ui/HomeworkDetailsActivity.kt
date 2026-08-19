package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityHomeworkDetailsBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeworkDetailsActivity : BaseActivity<ActivityHomeworkDetailsBinding>() {

    private val viewModel: HomeworkDetailsViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private val adapter by lazy {
        HomeworkStudentAdapter(onViewFile = { onViewFile(it) })
    }

    private val homeworkId: Int by lazy { intent.getIntExtra(EXTRA_HOMEWORK_ID, 0) }
    private val subject: String by lazy { intent.getStringExtra(EXTRA_SUBJECT).orEmpty() }
    private val bookType: String by lazy { intent.getStringExtra(EXTRA_BOOK_TYPE).orEmpty() }
    private val chapter: String by lazy { intent.getStringExtra(EXTRA_CHAPTER).orEmpty() }

    // A successful review (Complete/Incomplete) returns RESULT_OK -> refresh the status list.
    private val reviewLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) viewModel.refresh()
    }

    override fun inflateBinding(): ActivityHomeworkDetailsBinding =
        ActivityHomeworkDetailsBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.rvStudents.layoutManager = LinearLayoutManager(this)
        binding.rvStudents.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        viewModel.state.observe(this) { render(it) }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
    }

    private fun render(state: UiState<List<HomeworkStudent>>) {
        when (state) {
            is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success ->
                if (state.data.isEmpty()) showEmpty() else showData(state.data)
        }
    }

    private fun showLoading() {
        binding.progress.isVisible = true
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = false
    }

    private fun showError(state: UiState.Error) {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(state)
        binding.tvStateMessage.text = display.message
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showEmpty() {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.hd_empty)
        binding.btnRetry.isVisible = false
    }

    private fun showData(students: List<HomeworkStudent>) {
        binding.progress.isVisible = false
        binding.stateView.isVisible = false
        binding.swipeRefresh.isVisible = true
        adapter.submitList(students)
    }

    private fun onViewFile(student: HomeworkStudent) {
        reviewLauncher.launch(
            Intent(this, HomeworkFilesReviewActivity::class.java)
                .putExtra(HomeworkFilesReviewActivity.EXTRA_HOMEWORK_ID, homeworkId)
                .putExtra(HomeworkFilesReviewActivity.EXTRA_STUDENT_ID, student.id)
                .putExtra(HomeworkFilesReviewActivity.EXTRA_STUDENT_NAME, student.name)
                .putExtra(HomeworkFilesReviewActivity.EXTRA_SUBJECT, subject)
                .putExtra(HomeworkFilesReviewActivity.EXTRA_BOOK_TYPE, bookType)
                .putExtra(HomeworkFilesReviewActivity.EXTRA_CHAPTER, chapter),
        )
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.hdRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            root.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    companion object {
        const val EXTRA_HOMEWORK_ID = "homework_id"
        const val EXTRA_SUBJECT = "subject"
        const val EXTRA_BOOK_TYPE = "book_type"
        const val EXTRA_CHAPTER = "chapter"
        private const val TOOLBAR_HEIGHT_DP = 56
    }
}
