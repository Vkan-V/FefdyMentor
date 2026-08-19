package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.MainActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseFragment
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.FragmentAttendanceBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceStatus
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/**
 * Attendance entry — the second bottom-navigation tab. Loads today's roster on first show and
 * lets the teacher mark P/A/FN/AN/L per student. Fresh dates get a bulk "Submit Attendance";
 * already-submitted dates switch to per-row "Update". Changing the date reloads that date.
 */
@AndroidEntryPoint
class AttendanceFragment : BaseFragment<FragmentAttendanceBinding>() {

    private val viewModel: AttendanceViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private val adapter by lazy {
        AttendanceAdapter(
            onStatus = viewModel::setStatus,
            onUpdate = viewModel::updateRow,
        )
    }

    override fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentAttendanceBinding = FragmentAttendanceBinding.inflate(inflater, container, false)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivBack.setOnClickListener { (activity as? MainActivity)?.goToHomeTab() }
        binding.rvStudents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvStudents.adapter = adapter
        binding.rvStudents.itemAnimator = null // no flicker on status toggles

        binding.dateChip.setOnClickListener { showDatePicker() }
        binding.tvMarkAllPresent.setOnClickListener { viewModel.markAllPresent() }
        binding.btnSubmit.setOnClickListener { viewModel.submitAll() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }

        binding.swipeRefresh.setColorSchemeResources(R.color.login_button_start)
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        tintSummaryDots()

        viewModel.selectedDate.observe(viewLifecycleOwner) { renderDateChip(it) }
        viewModel.classLabel.observe(viewLifecycleOwner) { binding.tvClassLabel.text = it }
        viewModel.screen.observe(viewLifecycleOwner) { render(it) }
        viewModel.submitting.observe(viewLifecycleOwner) { setSubmitting(it) }
        viewModel.refreshing.observe(viewLifecycleOwner) { binding.swipeRefresh.isRefreshing = it }
        viewModel.events.observe(viewLifecycleOwner) { event ->
            event.getIfNotHandled()?.let(::onEvent)
        }
    }

    // --- Rendering ---

    private fun render(state: UiState<AttendanceScreen>) {
        when (state) {
            is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success ->
                if (state.data.rows.isEmpty()) showEmpty() else showData(state.data)
        }
    }

    private fun showLoading() {
        binding.progress.isVisible = true
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = false
        setHeaderExtrasVisible(false)
        setBottomVisible(submit = false, hint = false)
    }

    private fun showError(state: UiState.Error) {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(state)
        binding.tvStateMessage.text = display.message
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
        setHeaderExtrasVisible(false)
        setBottomVisible(submit = false, hint = false)
    }

    private fun showEmpty() {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.att_empty)
        binding.btnRetry.isVisible = false
        setHeaderExtrasVisible(false)
        setBottomVisible(submit = false, hint = false)
    }

    private fun showData(screen: AttendanceScreen) {
        binding.progress.isVisible = false
        binding.stateView.isVisible = false
        binding.swipeRefresh.isVisible = true
        binding.summaryScroll.isVisible = true
        bindCounts(screen.counts)
        adapter.submitList(screen.rows)

        val submitted = screen.alreadySubmitted
        binding.tvMarkAllPresent.isVisible = !submitted
        binding.tvBanner.isVisible = submitted
        if (submitted) {
            binding.tvBanner.text = getString(R.string.att_banner, dayLabel(viewModel.selectedDate.value))
        }
        setBottomVisible(submit = !submitted, hint = submitted)
    }

    private fun setHeaderExtrasVisible(visible: Boolean) {
        binding.summaryScroll.isVisible = visible
        binding.tvMarkAllPresent.isVisible = visible
        binding.tvBanner.isVisible = visible
    }

    private fun setBottomVisible(submit: Boolean, hint: Boolean) {
        binding.submitContainer.isVisible = submit
        binding.tvUpdateHint.isVisible = hint
    }

    private fun bindCounts(counts: Map<AttendanceStatus, Int>) {
        setCount(binding.tvCountP, AttendanceStatus.PRESENT, counts)
        setCount(binding.tvCountA, AttendanceStatus.ABSENT, counts)
        setCount(binding.tvCountFn, AttendanceStatus.FORENOON_LEAVE, counts)
        setCount(binding.tvCountAn, AttendanceStatus.AFTERNOON_LEAVE, counts)
        setCount(binding.tvCountL, AttendanceStatus.LATE, counts)
    }

    private fun setCount(view: TextView, status: AttendanceStatus, counts: Map<AttendanceStatus, Int>) {
        view.text = getString(R.string.att_summary_format, status.shortLabel, counts[status] ?: 0)
    }

    private fun tintSummaryDots() {
        tintDot(binding.dotP, R.color.att_present)
        tintDot(binding.dotA, R.color.att_absent)
        tintDot(binding.dotFn, R.color.att_fn)
        tintDot(binding.dotAn, R.color.att_an)
        tintDot(binding.dotL, R.color.att_late)
    }

    private fun tintDot(dot: View, @ColorRes color: Int) {
        dot.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(requireContext(), color))
    }

    private fun setSubmitting(sending: Boolean) {
        binding.progressSubmit.isVisible = sending
        binding.btnSubmit.text = if (sending) "" else getString(R.string.att_submit)
        binding.btnSubmit.isEnabled = !sending
        binding.btnSubmit.alpha = if (sending) 0.6f else 1f
    }

    private fun onEvent(event: AttendanceEvent) {
        val message = when (event) {
            AttendanceEvent.SubmitSuccess -> getString(R.string.att_submit_success)
            AttendanceEvent.RowSaved -> getString(R.string.att_update_success)
            is AttendanceEvent.Failure -> event.message
        }
        binding.attRoot.showTimedSnackbar(message)
    }

    // --- Date chip + picker ---

    private fun renderDateChip(date: LocalDate) {
        binding.tvDate.text = if (date == LocalDate.now()) {
            getString(R.string.att_date_today, date.format(DAY_FORMAT))
        } else {
            date.format(DAY_FORMAT)
        }
    }

    private fun dayLabel(date: LocalDate?): String = (date ?: LocalDate.now()).format(DAY_FORMAT)

    private fun showDatePicker() {
        // Two quick taps on the chip (before the dialog has actually appeared) used to queue
        // up a second DialogFragment with the same tag, so the calendar showed twice. Guard
        // against that by bailing out if one is already attached.
        if (childFragmentManager.findFragmentByTag(DATE_PICKER_TAG) != null) return

        val current = viewModel.selectedDate.value ?: LocalDate.now()
        val selection = current.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        // Past + today only; there's no future attendance to enter.
        val constraints = CalendarConstraints.Builder()
            .setValidator(DateValidatorPointBackward.now())
            .setEnd(MaterialDatePicker.todayInUtcMilliseconds())
            .setOpenAt(selection)
            .build()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setSelection(selection)
            .setCalendarConstraints(constraints)
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            viewModel.setDate(date)
        }
        picker.show(childFragmentManager, DATE_PICKER_TAG)
    }

    private companion object {
        val DAY_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
        const val DATE_PICKER_TAG = "attendance_date"
    }
}
