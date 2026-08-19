package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityChapterReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportStandard
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Chapter Wise Report — the filter form. Four mandatory dropdowns opened in order:
 * Class → Subject → Book Type → Chapter. The first three come from one `report/dropdown`
 * call (subjects/book types are nested), the chapter list is fetched once the first three
 * are set. A field only opens when its parent is chosen, and Search stays disabled until
 * all four are picked, so there is nothing to validate on submit.
 */
@AndroidEntryPoint
class ChapterReportActivity : BaseActivity<ActivityChapterReportBinding>() {

    private val viewModel: ChapterReportViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(): ActivityChapterReportBinding =
        ActivityChapterReportBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()

        binding.ivBack.setOnClickListener { finish() }
        binding.fieldClass.setOnClickListener { onClassClick() }
        binding.fieldSubject.setOnClickListener { onSubjectClick() }
        binding.fieldBookType.setOnClickListener { onBookTypeClick() }
        binding.fieldChapter.setOnClickListener { onChapterClick() }
        binding.btnSearch.setOnClickListener { onSearch() }

        observe()
    }

    private fun observe() {
        viewModel.dropdownState.observe(this) { onDropdownState(it) }
        viewModel.selectedStandard.observe(this) {
            if (it == null) setPlaceholder(binding.tvClass, R.string.cr_select_class)
            else setValue(binding.tvClass, it.name)
        }
        viewModel.selectedSubject.observe(this) {
            if (it == null) setPlaceholder(binding.tvSubject, R.string.cr_select_subject)
            else setValue(binding.tvSubject, it.name)
        }
        viewModel.selectedBookType.observe(this) {
            if (it == null) setPlaceholder(binding.tvBookType, R.string.cr_select_book_type)
            else setValue(binding.tvBookType, it.name)
        }
        viewModel.chapterState.observe(this) { onChapterState(it) }
        viewModel.selectedChapter.observe(this) { renderChapterField() }
        viewModel.canSearch.observe(this) { binding.btnSearch.isEnabled = it }
    }

    // ---------------------------------------------------------------- dropdown state

    private fun onDropdownState(state: UiState<List<ReportStandard>>) {
        val loading = state is UiState.Loading
        binding.progressClass.isVisible = loading
        binding.chevronClass.isVisible = !loading
        if (loading) setPlaceholder(binding.tvClass, R.string.cr_loading)
        else if (viewModel.selectedStandard.value == null) {
            setPlaceholder(binding.tvClass, R.string.cr_select_class)
        }

        if (state is UiState.Error) {
            binding.crRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.reloadDropdown() }
        }
    }

    private fun onChapterState(state: UiState<List<*>>) {
        if (state is UiState.Error) {
            binding.crRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.retryChapters() }
        }
        renderChapterField()
    }

    private fun renderChapterField() {
        val loading = viewModel.chapterState.value is UiState.Loading
        binding.progressChapter.isVisible = loading
        binding.chevronChapter.isVisible = !loading
        val selected = viewModel.selectedChapter.value
        when {
            selected != null -> setValue(binding.tvChapter, selected.name)
            loading -> setPlaceholder(binding.tvChapter, R.string.cr_loading)
            else -> setPlaceholder(binding.tvChapter, R.string.cr_select_chapter)
        }
    }

    // ---------------------------------------------------------------- field taps

    private fun standards(): List<ReportStandard> =
        (viewModel.dropdownState.value as? UiState.Success)?.data.orEmpty()

    private fun onClassClick() {
        val items = standards()
        if (items.isEmpty()) {
            // Nothing to show: retry a failed load, otherwise it is still in flight.
            if (viewModel.dropdownState.value is UiState.Error) viewModel.reloadDropdown()
            return
        }
        showPicker(binding.fieldClass, items.map { it.name }) { viewModel.selectStandard(items[it]) }
    }

    private fun onSubjectClick() {
        // Locked until a class is chosen — the subjects live inside the selected standard.
        val subjects = viewModel.selectedStandard.value?.subjects ?: return
        if (subjects.isEmpty()) {
            toast(R.string.cr_no_subjects)
            return
        }
        showPicker(binding.fieldSubject, subjects.map { it.name }) { viewModel.selectSubject(subjects[it]) }
    }

    private fun onBookTypeClick() {
        val bookTypes = viewModel.selectedSubject.value?.bookTypes ?: return
        if (bookTypes.isEmpty()) {
            toast(R.string.cr_no_book_types)
            return
        }
        showPicker(binding.fieldBookType, bookTypes.map { it.name }) { viewModel.selectBookType(bookTypes[it]) }
    }

    private fun onChapterClick() {
        val state = viewModel.chapterState.value
        if (state is UiState.Error) {
            viewModel.retryChapters()
            return
        }
        val chapters = (state as? UiState.Success)?.data.orEmpty()
        if (chapters.isEmpty()) {
            // Either no book type yet (nothing fetched) or the server returned none.
            if (state is UiState.Success) toast(R.string.cr_no_chapters)
            return
        }
        showPicker(binding.fieldChapter, chapters.map { it.name }) { viewModel.selectChapter(chapters[it]) }
    }

    /** Anchored dropdown, same interaction as the Homework form's fields. */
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

    // ---------------------------------------------------------------- search

    /**
     * Carries the four ids to the Overview screen, which fetches its own summary from them.
     * The button is only enabled once all four are chosen, so the elvis branches here are
     * belt-and-braces rather than a real path.
     */
    private fun onSearch() {
        val standard = viewModel.selectedStandard.value ?: return
        val subject = viewModel.selectedSubject.value ?: return
        val bookType = viewModel.selectedBookType.value ?: return
        val chapter = viewModel.selectedChapter.value ?: return

        startActivity(
            Intent(this, ChapterOverviewActivity::class.java)
                .putExtra(ChapterOverviewActivity.EXTRA_STANDARD_ID, standard.id)
                .putExtra(ChapterOverviewActivity.EXTRA_SUBJECT_ID, subject.id)
                .putExtra(ChapterOverviewActivity.EXTRA_BOOK_TYPE_ID, bookType.id)
                .putExtra(ChapterOverviewActivity.EXTRA_CHAPTER_ID, chapter.id),
        )
    }

    // ---------------------------------------------------------------- helpers

    private fun setPlaceholder(view: TextView, @StringRes textRes: Int) {
        view.setText(textRes)
        view.setTextColor(ContextCompat.getColor(this, R.color.cr_placeholder))
    }

    private fun setValue(view: TextView, text: String) {
        view.text = text
        view.setTextColor(ContextCompat.getColor(this, R.color.cr_value))
    }

    private fun toast(@StringRes messageRes: Int) {
        binding.crRoot.showTimedSnackbar(messageRes)
    }

    private fun applyInsets() {
        val baseBottomMargin = (SEARCH_BOTTOM_MARGIN_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.crRoot) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<android.view.ViewGroup.LayoutParams> {
                height = bars.top + (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
            }
            binding.btnSearch.updateLayoutParams<android.view.ViewGroup.MarginLayoutParams> {
                bottomMargin = baseBottomMargin + bars.bottom
            }
            insets
        }
    }

    private companion object {
        const val SEARCH_BOTTOM_MARGIN_DP = 20
        const val TOOLBAR_HEIGHT_DP = 64
    }
}
