package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ListPopupWindow
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.viewModels
import coil.load
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.MainActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseFragment
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showErrorSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.FragmentHomeworkBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class HomeworkFragment : BaseFragment<FragmentHomeworkBinding>() {

    private val viewModel: HomeworkViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private var displayedMonth: YearMonth = YearMonth.now()
    private var isAssigning = false

    private val pickImage = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                requireContext().contentResolver
                    .takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.setImage(uri)
        }
    }

    override fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentHomeworkBinding = FragmentHomeworkBinding.inflate(inflater, container, false)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyInsets()

        binding.ivBack.setOnClickListener { (activity as? MainActivity)?.goToHomeTab() }

        binding.fieldStandard.setOnClickListener { onStandardClick() }
        binding.fieldSubject.setOnClickListener { onSubjectClick() }
        binding.fieldBookType.setOnClickListener { onBookTypeClick() }
        binding.fieldChapter.setOnClickListener { onChapterClick() }

        binding.attachEmpty.setOnClickListener { pickImage.launch(IMAGE_TYPES) }
        binding.ivRemoveImage.setOnClickListener { viewModel.clearImage() }

        binding.fieldDate.setOnClickListener { toggleCalendar() }
        binding.calendarInclude.btnPrevMonth.setOnClickListener { changeMonth(-1) }
        binding.calendarInclude.btnNextMonth.setOnClickListener { changeMonth(1) }

        binding.etMessage.doAfterTextChanged {
            viewModel.setDescription(it?.toString().orEmpty())
            binding.tvMessageCounter.text = getString(R.string.hw_counter, it?.length ?: 0, MESSAGE_MAX)
        }
        binding.tvMessageCounter.text = getString(R.string.hw_counter, 0, MESSAGE_MAX)

        binding.switchMandatory.setOnCheckedChangeListener { _, checked -> viewModel.setMandatory(checked) }
        binding.btnAssign.setOnClickListener { viewModel.assign() }

        binding.swipeRefresh.setColorSchemeResources(R.color.login_button_start)
        binding.swipeRefresh.setOnRefreshListener { viewModel.reloadDropdown() }

        observe()
    }

    private fun observe() {
        viewModel.dropdownState.observe(viewLifecycleOwner) { onDropdownState(it) }
        viewModel.selectedStandard.observe(viewLifecycleOwner) {
            if (it == null) setPlaceholder(binding.tvStandard, R.string.hw_select_standard)
            else setValue(binding.tvStandard, it.name)
        }
        viewModel.selectedSubject.observe(viewLifecycleOwner) {
            if (it == null) setPlaceholder(binding.tvSubject, R.string.hw_select_subject)
            else setValue(binding.tvSubject, it.name)
        }
        viewModel.selectedBookType.observe(viewLifecycleOwner) {
            if (it == null) setPlaceholder(binding.tvBookType, R.string.hw_select_book_type)
            else setValue(binding.tvBookType, it.name)
        }
        viewModel.chapterState.observe(viewLifecycleOwner) { onChapterState(it) }
        viewModel.selectedChapter.observe(viewLifecycleOwner) { renderChapterField() }
        viewModel.imageUri.observe(viewLifecycleOwner) { renderAttachment(it) }
        viewModel.submissionDate.observe(viewLifecycleOwner) { renderDate(it) }
        viewModel.mandatory.observe(viewLifecycleOwner) {
            if (binding.switchMandatory.isChecked != it) binding.switchMandatory.isChecked = it
        }
        viewModel.validation.observe(viewLifecycleOwner) { renderValidation(it) }
        viewModel.submitState.observe(viewLifecycleOwner) { onSubmitState(it) }
    }

    // ---- dropdown / pickers ----

    private fun onDropdownState(state: UiState<List<HwStandard>>) {
        binding.swipeRefresh.isRefreshing = state is UiState.Loading
        if (state is UiState.Error) {
            binding.hwRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.reloadDropdown() }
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
        val popup = ListPopupWindow(requireContext())
        popup.anchorView = anchor
        popup.width = anchor.width
        popup.isModal = true
        popup.setAdapter(ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, labels))
        popup.setOnItemClickListener { _, _, position, _ ->
            onPick(position)
            popup.dismiss()
        }
        popup.show()
    }

    // ---- chapter field ----

    private fun onChapterState(state: UiState<List<*>>) {
        if (state is UiState.Error) {
            binding.hwRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.retryChapters() }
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

    // ---- attachment ----

    private fun renderAttachment(uri: Uri?) {
        if (uri == null) {
            binding.attachEmpty.isVisible = true
            binding.attachedCard.isVisible = false
            return
        }
        binding.attachEmpty.isVisible = false
        binding.attachedCard.isVisible = true
        binding.ivThumb.setPadding(0, 0, 0, 0)
        binding.ivThumb.load(uri) {
            crossfade(true)
            error(R.drawable.ic_file)
        }
        val (name, size) = queryNameSize(uri)
        binding.tvAttachedName.text = name
        binding.tvAttachedSize.text = size
    }

    // ---- submission date + inline calendar ----

    private fun renderDate(date: LocalDate?) {
        if (date == null) {
            setPlaceholder(binding.tvDate, R.string.hw_select_date)
        } else {
            setValue(binding.tvDate, date.format(DATE_DISPLAY))
        }
        if (binding.calendarInclude.hwCalendar.isVisible) renderCalendar()
    }

    private fun toggleCalendar() {
        val show = !binding.calendarInclude.hwCalendar.isVisible
        binding.calendarInclude.hwCalendar.isVisible = show
        if (show) {
            displayedMonth = viewModel.submissionDate.value?.let { YearMonth.from(it) } ?: YearMonth.now()
            renderCalendar()
        }
    }

    private fun changeMonth(delta: Long) {
        val target = displayedMonth.plusMonths(delta)
        if (target.isBefore(YearMonth.now())) return // no fully-past months
        displayedMonth = target
        renderCalendar()
    }

    private fun renderCalendar() {
        val cal = binding.calendarInclude
        cal.tvCalMonth.text = displayedMonth.format(MONTH_TITLE)

        val prevEnabled = displayedMonth.isAfter(YearMonth.now())
        cal.btnPrevMonth.isEnabled = prevEnabled
        cal.btnPrevMonth.setTextColor(
            color(if (prevEnabled) R.color.cal_nav_icon else R.color.cal_nav_icon_disabled),
        )

        val today = LocalDate.now()
        val selected = viewModel.submissionDate.value
        val daysInMonth = displayedMonth.lengthOfMonth()
        // Sunday-first grid: Sunday -> 0 … Saturday -> 6.
        val leading = displayedMonth.atDay(1).dayOfWeek.value % 7
        val totalCells = leading + daysInMonth
        val rows = (totalCells + 6) / 7

        cal.calGrid.removeAllViews()
        var dayCounter = 1
        for (row in 0 until rows) {
            val week = LinearLayout(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                )
                orientation = LinearLayout.HORIZONTAL
            }
            for (col in 0 until 7) {
                val cellIndex = row * 7 + col
                val cell = makeCell()
                if (cellIndex >= leading && dayCounter <= daysInMonth) {
                    val date = displayedMonth.atDay(dayCounter)
                    bindDayCell(cell, date, today, selected)
                    dayCounter++
                }
                week.addView(cell)
            }
            cal.calGrid.addView(week)
        }
    }

    private fun makeCell(): TextView = TextView(requireContext()).apply {
        layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f)
        gravity = Gravity.CENTER
        textSize = 16f
    }

    private fun bindDayCell(cell: TextView, date: LocalDate, today: LocalDate, selected: LocalDate?) {
        cell.text = date.dayOfMonth.toString()
        when {
            date == selected -> {
                cell.setBackgroundResource(R.drawable.bg_date_selected_pill)
                cell.setTextColor(color(R.color.cal_selected_text))
                cell.setOnClickListener { onDayPicked(date) }
            }
            date.isBefore(today) -> {
                cell.background = null
                cell.setTextColor(color(R.color.cal_day_disabled))
                cell.isClickable = false
            }
            else -> {
                cell.background = null
                cell.setTextColor(color(R.color.cal_day))
                cell.setOnClickListener { onDayPicked(date) }
            }
        }
    }

    private fun onDayPicked(date: LocalDate) {
        viewModel.setSubmissionDate(date)
        binding.calendarInclude.hwCalendar.isVisible = false
    }

    // ---- validation ----

    private fun renderValidation(validation: HomeworkValidation?) {
        // Reset every field outline first.
        val fields = listOf(
            HomeworkField.STANDARD to binding.fieldStandard,
            HomeworkField.SUBJECT to binding.fieldSubject,
            HomeworkField.BOOK_TYPE to binding.fieldBookType,
            HomeworkField.CHAPTER to binding.fieldChapter,
            HomeworkField.DATE to binding.fieldDate,
            HomeworkField.MESSAGE to binding.messageCard,
        )
        fields.forEach { (field, view) ->
            val error = validation?.invalid?.contains(field) == true
            view.setBackgroundResource(if (error) R.drawable.bg_hw_field_error else R.drawable.bg_hw_field)
        }

        if (validation == null) {
            binding.tvValidation.isVisible = false
        } else {
            binding.tvValidation.isVisible = true
            binding.tvValidation.text = getString(R.string.hw_error_prefix, getString(messageFor(validation.primary)))
        }
    }

    @StringRes
    private fun messageFor(field: HomeworkField): Int = when (field) {
        HomeworkField.STANDARD -> R.string.hw_err_standard
        HomeworkField.SUBJECT -> R.string.hw_err_subject
        HomeworkField.BOOK_TYPE -> R.string.hw_err_book_type
        HomeworkField.CHAPTER -> R.string.hw_err_chapter
        HomeworkField.DATE -> R.string.hw_err_date
        HomeworkField.MESSAGE -> R.string.hw_err_message
    }

    // ---- submit ----

    private fun onSubmitState(state: UiState<Unit>) {
        when (state) {
            is UiState.Loading -> setAssigning(true)
            is UiState.Success -> {
                setAssigning(false)
                binding.etMessage.setText("")
                binding.calendarInclude.hwCalendar.isVisible = false
                viewModel.resetForm()
                binding.hwRoot.showTimedSnackbar(R.string.hw_success)
                viewModel.onSubmitHandled()
            }
            is UiState.Error -> {
                setAssigning(false)
                binding.hwRoot.showTimedSnackbar(errorStateHelper.display(state).message)
                viewModel.onSubmitHandled()
            }
            is UiState.Idle -> setAssigning(false)
        }
    }

    private fun setAssigning(assigning: Boolean) {
        isAssigning = assigning
        binding.progressAssign.isVisible = assigning
        binding.btnAssign.text = if (assigning) "" else getString(R.string.hw_assign)
        binding.btnAssign.isEnabled = !assigning
        binding.btnAssign.alpha = if (assigning) 0.6f else 1f
    }

    // ---- insets ----

    /**
     * No manifest windowSoftInputMode applies here — this fragment lives inside MainActivity,
     * which runs edge-to-edge, so the keyboard never resizes the window automatically. The
     * Assign bar sits outside the scrollable content (swipeRefresh is constrained
     * bottom_toTopOf bottomBar), so raising it by the IME height also shrinks the scroll
     * view, which triggers NestedScrollView's own built-in "keep the focused field visible"
     * behaviour — the same thing adjustResize would do natively.
     */
    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.hwRoot) { _, insets ->
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.bottomBar.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = ime.bottom
            }
            insets
        }
    }

    // ---- helpers ----

    private fun setValue(tv: TextView, text: String) {
        tv.text = text
        tv.setTextColor(color(R.color.hw_value))
    }

    private fun setPlaceholder(tv: TextView, @StringRes res: Int) {
        tv.setText(res)
        tv.setTextColor(color(R.color.hw_placeholder))
    }

    private fun queryNameSize(uri: Uri): Pair<String, String> {
        var name = "image"
        var sizeBytes = -1L
        runCatching {
            requireContext().contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to formatSize(sizeBytes)
    }

    private fun formatSize(bytes: Long): String = when {
        bytes < 0 -> ""
        bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000.0)
        bytes >= 1000 -> "${bytes / 1000} KB"
        else -> "$bytes B"
    }

    private fun color(res: Int) = ContextCompat.getColor(requireContext(), res)

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private companion object {
        val IMAGE_TYPES = arrayOf("image/*")
        const val MESSAGE_MAX = 300
        val DATE_DISPLAY: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)
        val MONTH_TITLE: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)
    }
}
