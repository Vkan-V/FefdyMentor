package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import coil.load
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityHomeworkFilesReviewBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemReviewImageBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReviewDetails
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudentStatus
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeworkFilesReviewActivity : BaseActivity<ActivityHomeworkFilesReviewBinding>() {

    private val viewModel: HomeworkFilesReviewViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityHomeworkFilesReviewBinding =
        ActivityHomeworkFilesReviewBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.btnComplete.setOnClickListener { viewModel.markComplete() }
        binding.btnIncomplete.setOnClickListener { viewModel.markIncomplete() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        bindStaticHeader()

        viewModel.state.observe(this) { render(it) }
        viewModel.submitState.observe(this) { onSubmitState(it) }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
    }

    /** Name / subject / book type / chapter come from the calling screen, not the details API. */
    private fun bindStaticHeader() {
        val name = intent.getStringExtra(EXTRA_STUDENT_NAME).orEmpty()
        binding.tvName.text = getString(R.string.fr_uploaded_files, name)
        binding.tvBookType.text = intent.getStringExtra(EXTRA_BOOK_TYPE).orEmpty()
        binding.tvSubject.text = intent.getStringExtra(EXTRA_SUBJECT).orEmpty()
        binding.tvChapter.text = intent.getStringExtra(EXTRA_CHAPTER).orEmpty()
    }

    private fun render(state: UiState<HomeworkReviewDetails>) {
        when (state) {
            is UiState.Idle, is UiState.Loading -> {
                binding.progress.isVisible = true
                binding.swipeRefresh.isVisible = false
                binding.stateView.isVisible = false
            }
            is UiState.Error -> {
                binding.progress.isVisible = false
                binding.swipeRefresh.isVisible = false
                binding.stateView.isVisible = true
                val display = errorStateHelper.display(state)
                binding.tvStateMessage.text = display.message
                binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
            }
            is UiState.Success -> {
                binding.progress.isVisible = false
                binding.stateView.isVisible = false
                binding.swipeRefresh.isVisible = true
                bindDetails(state.data)
            }
        }
    }

    private fun bindDetails(details: HomeworkReviewDetails) {
        binding.tvSubmittedOn.text = getString(R.string.fr_submitted_on, details.submittedOn)

        val statusColor = ContextCompat.getColor(this, colorOf(details.status))
        binding.tvStatus.setText(labelOf(details.status))
        binding.tvStatus.setTextColor(statusColor)
        binding.badgeDot.backgroundTintList =
            android.content.res.ColorStateList.valueOf(statusColor)
        // Card border follows the same status colour as the badge, so the two never disagree.
        binding.cardRoot.setBackgroundResource(cardBackgroundOf(details.status))
        // Already Completed is a final state — there's nothing left for the teacher to mark.
        binding.buttonsRow.isVisible = details.status != HomeworkStudentStatus.COMPLETED

        // Rebuild the image list.
        binding.imageContainer.removeAllViews()
        binding.tvNoFiles.isVisible = details.imageUrls.isEmpty()
        details.imageUrls.forEach { url ->
            val itemBinding = ItemReviewImageBinding.inflate(layoutInflater, binding.imageContainer, false)
            itemBinding.ivFile.load(url) {
                listener(
                    onSuccess = { _, _ -> itemBinding.imageProgress.isVisible = false },
                    onError = { _, _ -> itemBinding.imageProgress.isVisible = false },
                )
            }
            binding.imageContainer.addView(itemBinding.root)
        }
    }

    private fun onSubmitState(state: UiState<String>) {
        val loading = state is UiState.Loading
        binding.progressSubmit.isVisible = loading
        binding.btnComplete.text = if (loading) "" else getString(R.string.fr_complete)
        binding.btnComplete.isEnabled = !loading
        binding.btnIncomplete.isEnabled = !loading

        when (state) {
            is UiState.Success -> {
                Toast.makeText(this, state.data, Toast.LENGTH_SHORT).show()
                viewModel.onSubmitHandled()
                setResult(Activity.RESULT_OK)
                finish()
            }
            is UiState.Error -> {
                binding.frRoot.showTimedSnackbar(errorStateHelper.display(state).message)
                viewModel.onSubmitHandled()
            }
            else -> Unit
        }
    }

    @StringRes
    private fun labelOf(status: HomeworkStudentStatus): Int = when (status) {
        HomeworkStudentStatus.PENDING -> R.string.hd_status_pending
        HomeworkStudentStatus.SUBMITTED -> R.string.hd_status_submitted
        HomeworkStudentStatus.COMPLETED -> R.string.hd_status_completed
        HomeworkStudentStatus.OVERDUE -> R.string.hd_status_overdue
        HomeworkStudentStatus.REJECTED -> R.string.hd_status_rejected
    }

    @ColorRes
    private fun colorOf(status: HomeworkStudentStatus): Int = when (status) {
        HomeworkStudentStatus.PENDING -> R.color.hd_pending
        HomeworkStudentStatus.SUBMITTED -> R.color.hd_submitted
        HomeworkStudentStatus.COMPLETED -> R.color.hd_completed
        HomeworkStudentStatus.OVERDUE -> R.color.hd_overdue
        HomeworkStudentStatus.REJECTED -> R.color.hd_rejected
    }

    /** Card border colour mirrors the status badge, same 0-4 mapping as the student list. */
    @DrawableRes
    private fun cardBackgroundOf(status: HomeworkStudentStatus): Int = when (status) {
        HomeworkStudentStatus.PENDING -> R.drawable.bg_fr_card_pending
        HomeworkStudentStatus.SUBMITTED -> R.drawable.bg_fr_card_submitted
        HomeworkStudentStatus.COMPLETED -> R.drawable.bg_fr_card_completed
        HomeworkStudentStatus.OVERDUE -> R.drawable.bg_fr_card_overdue
        HomeworkStudentStatus.REJECTED -> R.drawable.bg_fr_card_rejected
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.frRoot) { root, insets ->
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
        const val EXTRA_STUDENT_ID = "student_id"
        const val EXTRA_STUDENT_NAME = "student_name"
        const val EXTRA_SUBJECT = "subject"
        const val EXTRA_BOOK_TYPE = "book_type"
        const val EXTRA_CHAPTER = "chapter"
        private const val TOOLBAR_HEIGHT_DP = 56
    }
}
