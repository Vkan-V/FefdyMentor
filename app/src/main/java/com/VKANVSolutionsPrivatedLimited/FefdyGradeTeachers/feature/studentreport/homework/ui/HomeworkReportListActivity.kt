package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityHomeworkReportListBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.DialogImagePreviewBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.AttachmentType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReportItem
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeworkReportListActivity : BaseActivity<ActivityHomeworkReportListBinding>() {

    private val viewModel: HomeworkReportListViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private val adapter by lazy {
        HomeworkReportAdapter(
            onAttachment = ::openAttachment,
            onViewAll = { openDetails(it) },
        )
    }

    override fun inflateBinding(): ActivityHomeworkReportListBinding =
        ActivityHomeworkReportListBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.rvHomework.layoutManager = LinearLayoutManager(this)
        binding.rvHomework.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        viewModel.state.observe(this) { render(it) }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
    }

    private fun render(state: UiState<List<HomeworkReportItem>>) {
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
        // Informational errors (e.g. a 400 "no homework assigned yet") aren't retryable —
        // only offer Retry when the underlying error actually is.
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showEmpty() {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.hr_empty)
        binding.btnRetry.isVisible = false
    }

    private fun showData(items: List<HomeworkReportItem>) {
        binding.progress.isVisible = false
        binding.stateView.isVisible = false
        binding.swipeRefresh.isVisible = true
        adapter.submitList(items)
    }

    /** PDF opens in an external viewer; an image is previewed in a popup. */
    private fun openAttachment(item: HomeworkReportItem) {
        if (item.fileUrl.isBlank()) return
        if (item.attachment == AttachmentType.PDF) openPdf(item.fileUrl) else showImagePreview(item.fileUrl)
    }

    private fun openPdf(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            binding.hrListRoot.showTimedSnackbar(R.string.ar_pdf_open_failed)
        }
    }

    private fun showImagePreview(url: String) {
        val dialogBinding = DialogImagePreviewBinding.inflate(layoutInflater)
        val dialog = Dialog(this)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.ivPreview.load(url) {
            listener(
                onSuccess = { _, _ -> dialogBinding.previewProgress.isVisible = false },
                onError = { _, _ -> dialogBinding.previewProgress.isVisible = false },
            )
        }
        dialogBinding.ivClosePreview.setOnClickListener { dialog.dismiss() }
        dialog.show()
        // Dialog windows default to WRAP_CONTENT width, which collapses this popup into a
        // narrow, off-center strip instead of a centered card spanning the screen width.
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setGravity(Gravity.CENTER)
    }

    private fun openDetails(item: HomeworkReportItem) {
        startActivity(
            Intent(this, HomeworkDetailsActivity::class.java)
                .putExtra(HomeworkDetailsActivity.EXTRA_HOMEWORK_ID, item.id)
                .putExtra(HomeworkDetailsActivity.EXTRA_SUBJECT, item.subject)
                .putExtra(HomeworkDetailsActivity.EXTRA_BOOK_TYPE, item.bookType)
                .putExtra(HomeworkDetailsActivity.EXTRA_CHAPTER, item.chapter),
        )
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.hrListRoot) { root, insets ->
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
        const val EXTRA_STANDARD_ID = "standard_id"
        const val EXTRA_SUBJECT_ID = "subject_id"
        const val EXTRA_BOOK_TYPE_ID = "book_type_id"
        const val EXTRA_CHAPTER_ID = "chapter_id"
        private const val TOOLBAR_HEIGHT_DP = 56
    }
}
