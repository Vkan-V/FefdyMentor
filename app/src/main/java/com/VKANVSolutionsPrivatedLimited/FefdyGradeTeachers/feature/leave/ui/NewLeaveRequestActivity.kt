package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.ui

import android.app.Activity
import android.os.Bundle
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.scrollFocusedFieldAboveKeyboard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityNewLeaveBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveType
import com.google.android.material.datepicker.MaterialDatePicker
import dagger.hilt.android.AndroidEntryPoint
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class NewLeaveRequestActivity : BaseActivity<ActivityNewLeaveBinding>() {

    private val viewModel: NewLeaveViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private var isValid = false
    private var isSending = false

    override fun inflateBinding(): ActivityNewLeaveBinding =
        ActivityNewLeaveBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.chipFull.setOnClickListener { viewModel.setType(LeaveType.FULL_DAY) }
        binding.chipHalf.setOnClickListener { viewModel.setType(LeaveType.HALF_DAY) }
        binding.chipPermission.setOnClickListener { viewModel.setType(LeaveType.PERMISSION) }
        binding.fromField.setOnClickListener { pickDate(isFrom = true) }
        binding.toField.setOnClickListener { pickDate(isFrom = false) }
        binding.etReason.doAfterTextChanged { viewModel.setReason(it?.toString().orEmpty()) }
        binding.btnSubmit.setOnClickListener { viewModel.submit() }

        observe()
    }

    private fun observe() {
        viewModel.type.observe(this) { renderType(it) }
        viewModel.fromDate.observe(this) { renderDate(binding.tvFromDate, it) }
        viewModel.toDate.observe(this) { renderDate(binding.tvToDate, it) }
        viewModel.isValid.observe(this) {
            isValid = it
            applySubmitState()
        }
        viewModel.sendState.observe(this) { onSendState(it) }
    }

    private fun renderType(type: LeaveType) {
        styleChip(binding.chipFull, type == LeaveType.FULL_DAY)
        styleChip(binding.chipHalf, type == LeaveType.HALF_DAY)
        styleChip(binding.chipPermission, type == LeaveType.PERMISSION)
        // Only Full Day needs a To date.
        binding.toGroup.isVisible = type.needsToDate
        // "From" only makes sense alongside a "To" — Half Day/Permission are single-day, so
        // the field is just "Date".
        binding.tvFromLabel.setText(if (type.needsToDate) R.string.nr_from else R.string.nr_date)
    }

    private fun styleChip(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(
            if (selected) R.drawable.bg_type_chip_selected else R.drawable.bg_type_chip_unselected,
        )
        chip.setTextColor(
            ContextCompat.getColor(
                this,
                if (selected) R.color.type_chip_sel_text else R.color.type_chip_unsel_text,
            ),
        )
    }

    private fun renderDate(field: TextView, date: LocalDate?) {
        if (date == null) {
            field.setText(R.string.nr_date_hint)
            field.setTextColor(ContextCompat.getColor(this, R.color.send_hint))
        } else {
            field.text = date.format(DISPLAY_FORMAT)
            field.setTextColor(ContextCompat.getColor(this, R.color.send_text))
        }
    }

    private fun pickDate(isFrom: Boolean) {
        val tag = if (isFrom) "from_date" else "to_date"
        // Guard against a double-tap queuing up a second calendar dialog before the first one
        // has actually attached.
        if (supportFragmentManager.findFragmentByTag(tag) != null) return

        val current = if (isFrom) viewModel.fromDate.value else viewModel.toDate.value
        val selection = (current ?: LocalDate.now())
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

        val picker = MaterialDatePicker.Builder.datePicker()
            .setSelection(selection)
            .build()
        picker.addOnPositiveButtonClickListener { millis ->
            val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
            if (isFrom) viewModel.setFromDate(date) else viewModel.setToDate(date)
        }
        picker.show(supportFragmentManager, tag)
    }

    private fun onSendState(state: UiState<Unit>) {
        when (state) {
            is UiState.Loading -> setSending(true)
            is UiState.Success -> {
                setSending(false)
                // Return to the history screen and refresh it.
                setResult(Activity.RESULT_OK)
                binding.nrRoot.showTimedSnackbar(R.string.nr_success)
                binding.nrRoot.postDelayed({ finish() }, 500)
                viewModel.onSendHandled()
            }
            is UiState.Error -> {
                setSending(false)
                binding.nrRoot.showTimedSnackbar(errorStateHelper.display(state).message)
                viewModel.onSendHandled()
            }
            is UiState.Idle -> setSending(false)
        }
    }

    private fun setSending(sending: Boolean) {
        isSending = sending
        binding.progressSubmit.isVisible = sending
        binding.btnSubmit.text = if (sending) "" else getString(R.string.nr_submit)
        applySubmitState()
    }

    private fun applySubmitState() {
        val enabled = isValid && !isSending
        binding.btnSubmit.isEnabled = enabled
        binding.btnSubmit.alpha = if (enabled) 1f else 0.45f
    }

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.nrRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            root.updatePadding(bottom = bars.bottom)
            // formScroll fills the rest of the screen with no separate bottom bar, so give
            // it room to scroll into above the keyboard, then explicitly bring the field
            // being typed into above it — padding alone doesn't scroll anything on its own.
            binding.formScroll.updatePadding(bottom = ime.bottom)
            binding.formScroll.scrollFocusedFieldAboveKeyboard(ime.bottom)
            insets
        }
    }

    private companion object {
        val DISPLAY_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
