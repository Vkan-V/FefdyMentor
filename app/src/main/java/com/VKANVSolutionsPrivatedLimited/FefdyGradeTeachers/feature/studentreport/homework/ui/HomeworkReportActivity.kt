package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showErrorSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityHomeworkReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HomeworkReportActivity : BaseActivity<ActivityHomeworkReportBinding>() {

    private val viewModel: HomeworkReportViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityHomeworkReportBinding =
        ActivityHomeworkReportBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }

        binding.fieldStandard.setOnClickListener { onStandardClick() }
        binding.fieldSubject.setOnClickListener { onSubjectClick() }
        binding.fieldBookType.setOnClickListener { onBookTypeClick() }
        binding.fieldChapter.setOnClickListener { onChapterClick() }
        binding.btnGetReport.setOnClickListener { onGetReport() }

        viewModel.batchName.observe(this) { binding.tvBatch.text = it }
        viewModel.dropdownState.observe(this) { onDropdownState(it) }
        viewModel.selectedStandard.observe(this) {
            if (it == null) setPlaceholder(binding.tvStandard, R.string.hw_select_standard, peach = true)
            else setValue(binding.tvStandard, it.name, peach = true)
            updateButton()
        }
        viewModel.selectedSubject.observe(this) {
            if (it == null) setPlaceholder(binding.tvSubject, R.string.hw_select_subject)
            else setValue(binding.tvSubject, it.name)
            updateButton()
        }
        viewModel.selectedBookType.observe(this) {
            if (it == null) setPlaceholder(binding.tvBookType, R.string.hw_select_book_type)
            else setValue(binding.tvBookType, it.name)
            updateButton()
        }
        viewModel.chapterState.observe(this) { onChapterState(it) }
        viewModel.selectedChapter.observe(this) {
            renderChapterField()
            updateButton()
        }
    }

    // ---- pickers ----

    private fun onDropdownState(state: UiState<List<HwStandard>>) {
        if (state is UiState.Error) {
            binding.hrRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.reloadDropdown() }
        }
    }

    private fun standards(): List<HwStandard> =
        (viewModel.dropdownState.value as? UiState.Success)?.data.orEmpty()

    private fun onStandardClick() {
        val items = standards()
        if (items.isEmpty()) {
            if (viewModel.dropdownState.value is UiState.Error) viewModel.reloadDropdown()
            return
        }
        showPicker(binding.fieldStandard, items.map { it.name }) { viewModel.selectStandard(items[it]) }
    }

    private fun onSubjectClick() {
        val subjects = viewModel.selectedStandard.value?.subjects ?: return
        if (subjects.isEmpty()) return
        showPicker(binding.fieldSubject, subjects.map { it.name }) { viewModel.selectSubject(subjects[it]) }
    }

    private fun onBookTypeClick() {
        val bookTypes = viewModel.selectedSubject.value?.bookTypes ?: return
        if (bookTypes.isEmpty()) return
        showPicker(binding.fieldBookType, bookTypes.map { it.name }) { viewModel.selectBookType(bookTypes[it]) }
    }

    private fun onChapterClick() {
        val chapters = (viewModel.chapterState.value as? UiState.Success)?.data.orEmpty()
        if (chapters.isEmpty()) return
        showPicker(binding.fieldChapter, chapters.map { it.name }) { viewModel.selectChapter(chapters[it]) }
    }

    private fun showPicker(anchor: View, labels: List<String>, onPick: (Int) -> Unit) {
        val popup = ListPopupWindow(this)
        popup.anchorView = anchor
        popup.width = anchor.width
        popup.isModal = true
        popup.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, labels))
        popup.setOnItemClickListener { _, _, position, _ ->
            onPick(position)
            popup.dismiss()
        }
        popup.show()
    }

    private fun onChapterState(state: UiState<List<*>>) {
        if (state is UiState.Error) {
            binding.hrRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.retryChapters() }
        }
        renderChapterField()
    }

    private fun renderChapterField() {
        val loading = viewModel.chapterState.value is UiState.Loading
        val selected = viewModel.selectedChapter.value
        binding.progressChapter.isVisible = loading
        binding.chevronChapter.isVisible = !loading
        when {
            selected != null -> setValue(binding.tvChapter, selected.name)
            loading -> setPlaceholder(binding.tvChapter, R.string.hw_chapter_loading)
            else -> setPlaceholder(binding.tvChapter, R.string.hw_select_chapter)
        }
    }

    // ---- get report ----

    private fun onGetReport() {
        val std = viewModel.selectedStandard.value
        val sub = viewModel.selectedSubject.value
        val bt = viewModel.selectedBookType.value
        val ch = viewModel.selectedChapter.value
        if (std == null || sub == null || bt == null || ch == null) return

        startActivity(
            Intent(this, HomeworkReportListActivity::class.java)
                .putExtra(HomeworkReportListActivity.EXTRA_STANDARD_ID, std.id)
                .putExtra(HomeworkReportListActivity.EXTRA_SUBJECT_ID, sub.id)
                .putExtra(HomeworkReportListActivity.EXTRA_BOOK_TYPE_ID, bt.id)
                .putExtra(HomeworkReportListActivity.EXTRA_CHAPTER_ID, ch.id),
        )
    }

    private fun updateButton() {
        val enabled = viewModel.canGetReport()
        binding.btnGetReport.isEnabled = enabled
        binding.btnGetReport.alpha = if (enabled) 1f else 0.5f
    }

    // ---- helpers ----

    private fun setValue(tv: TextView, text: String, peach: Boolean = false) {
        tv.text = text
        tv.setTextColor(ContextCompat.getColor(this, if (peach) R.color.hr_peach_value else R.color.hw_value))
    }

    private fun setPlaceholder(tv: TextView, @StringRes res: Int, peach: Boolean = false) {
        tv.setText(res)
        tv.setTextColor(ContextCompat.getColor(this, if (peach) R.color.hr_peach_label else R.color.hw_placeholder))
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.hrRoot) { root, insets ->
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
