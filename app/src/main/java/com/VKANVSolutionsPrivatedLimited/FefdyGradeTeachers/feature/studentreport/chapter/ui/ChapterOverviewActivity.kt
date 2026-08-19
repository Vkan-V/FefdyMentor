package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.ui

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityChapterOverviewBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ChapterOverview
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Chapter Wise Overview — a read-only summary of one chapter for one class. Everything on
 * screen is rendered from a single `report/overviewed` response; the only interactive
 * control is the bottom button.
 *
 * Percentages come from the API as their own fields, so the bars are set from those and
 * never re-derived from the "24/32 Students" text beside them.
 */
@AndroidEntryPoint
class ChapterOverviewActivity : BaseActivity<ActivityChapterOverviewBinding>() {

    private val viewModel: ChapterOverviewViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityChapterOverviewBinding =
        ActivityChapterOverviewBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()

        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.reload() }
        binding.btnIndividualReport.setOnClickListener { onIndividualReport() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        viewModel.state.observe(this) { render(it) }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
    }

    private fun render(state: UiState<ChapterOverview>) {
        when (state) {
            is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success -> showData(state.data)
        }
    }

    private fun showLoading() {
        binding.progressOverview.isVisible = true
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = false
        binding.btnIndividualReport.isVisible = false
    }

    private fun showError(error: UiState.Error) {
        binding.progressOverview.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        // The button belongs to a summary that failed to load, so it stays hidden.
        binding.btnIndividualReport.isVisible = false
        binding.tvStateMessage.text = errorStateHelper.display(error).message
    }

    private fun showData(overview: ChapterOverview) {
        binding.progressOverview.isVisible = false
        binding.stateView.isVisible = false
        binding.swipeRefresh.isVisible = true
        binding.btnIndividualReport.isVisible = true

        binding.tvClassName.text = overview.standardName
        // Already sent as "<Subject> - <Chapter>"; shown verbatim.
        binding.tvChapterName.text = overview.subjectAndChapter

        // Two-digit padding matches the design ("08"), and only kicks in below 10.
        binding.tvTotalStudents.text = padded(overview.totalStudents)
        binding.tvTotalSubchapters.text = padded(overview.totalSubchapters)

        binding.tvTestAttempted.text = overview.testAttempted.text
        binding.barTest.progress = overview.testAttempted.percentage

        binding.tvClassAverage.text = getString(R.string.co_percent, overview.classAverage)

        binding.tvFlipbook.text = overview.flipbookViewed.text
        binding.barFlipbook.progress = overview.flipbookViewed.percentage

        binding.tvVideo.text = overview.videoWatched.text
        binding.barVideo.progress = overview.videoWatched.percentage
    }

    private fun padded(value: Int): String = if (value < 10) "0$value" else value.toString()

    /**
     * Forwards the filter ids this screen was opened with. Student Report now also needs
     * book type, since report/subChapter is scoped by chapter_id + book_type_id.
     */
    private fun onIndividualReport() {
        startActivity(
            Intent(this, ChapterStudentReportActivity::class.java)
                .putExtra(
                    ChapterStudentReportActivity.EXTRA_STANDARD_ID,
                    intent.getIntExtra(EXTRA_STANDARD_ID, 0),
                )
                .putExtra(
                    ChapterStudentReportActivity.EXTRA_SUBJECT_ID,
                    intent.getIntExtra(EXTRA_SUBJECT_ID, 0),
                )
                .putExtra(
                    ChapterStudentReportActivity.EXTRA_CHAPTER_ID,
                    intent.getIntExtra(EXTRA_CHAPTER_ID, 0),
                )
                .putExtra(
                    ChapterStudentReportActivity.EXTRA_BOOK_TYPE_ID,
                    intent.getIntExtra(EXTRA_BOOK_TYPE_ID, 0),
                ),
        )
    }

    private fun applyInsets() {
        val baseBottomMargin = (BUTTON_BOTTOM_MARGIN_DP * resources.displayMetrics.density).toInt()
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.coRoot) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            binding.btnIndividualReport.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = baseBottomMargin + bars.bottom
            }
            insets
        }
    }

    companion object {
        const val EXTRA_STANDARD_ID = "standard_id"
        const val EXTRA_SUBJECT_ID = "subject_id"
        const val EXTRA_BOOK_TYPE_ID = "book_type_id"
        const val EXTRA_CHAPTER_ID = "chapter_id"

        private const val BUTTON_BOTTOM_MARGIN_DP = 20
        private const val TOOLBAR_HEIGHT_DP = 64
    }
}
