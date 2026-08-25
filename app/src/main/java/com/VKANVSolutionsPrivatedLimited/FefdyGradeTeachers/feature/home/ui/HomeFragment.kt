package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.home.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import coil.load
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseFragment
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.FragmentHomeBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemDateCellBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemFeatureCardBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.ui.LeaveActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.ui.MyClassActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.ui.NotificationActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model.Profile
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.ui.ProfileActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui.NotificationHistoryActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.ui.StudentReportActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.ui.TaskActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.ui.TimetableActivity
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>() {

    private val viewModel: HomeViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    override fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): FragmentHomeBinding = FragmentHomeBinding.inflate(inflater, container, false)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvGreeting.setText(greetingRes())
        binding.ivNotifications.setOnClickListener {
            startActivity(Intent(requireContext(), NotificationActivity::class.java))
        }
        binding.ivAvatar.setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }
        buildDateStrip()
        setupFeatureCards()
        observeProfile()
    }

    private fun observeProfile() {
        viewModel.profileState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is UiState.Idle, is UiState.Loading -> Unit // keep placeholders
                is UiState.Success -> bindProfile(state.data)
                is UiState.Error -> {
                    showErrorSnackbar(state)
                    viewModel.onErrorHandled()
                }
            }
        }
    }

    private fun bindProfile(profile: Profile) {
        binding.tvName.text = profile.name
        binding.ivAvatar.load(profile.profileImageUrl) {
            placeholder(R.drawable.ic_avatar_placeholder)
            error(R.drawable.ic_avatar_placeholder)
            fallback(R.drawable.ic_avatar_placeholder)
        }
        bindClassChips(profile)
    }

    /**
     * Standard / Section / Batch chips. The standard is shown exactly as the API sends it;
     * section and batch get their label prefixed. Blank values hide their chip, and the whole
     * row hides when nothing is available.
     */
    private fun bindClassChips(profile: Profile) {
        val standard = profile.standard.trim()
        val section = profile.section.trim()
        val batch = profile.batch.trim()

        setChip(binding.chipStandard, null, standard)
        setChip(binding.chipSection, getString(R.string.home_chip_section), section)
        setChip(binding.chipBatch, getString(R.string.home_chip_batch), batch)

        binding.classChipRow.isVisible =
            standard.isNotEmpty() || section.isNotEmpty() || batch.isNotEmpty()
    }

    /** Renders "<label> <value>" with the value in bold; hides the chip when value is blank. */
    private fun setChip(chip: TextView, label: String?, value: String) {
        if (value.isEmpty()) {
            chip.isVisible = false
            return
        }
        chip.isVisible = true
        val text = if (label.isNullOrEmpty()) value else "$label $value"
        chip.text = SpannableString(text).apply {
            setSpan(
                StyleSpan(Typeface.BOLD),
                text.length - value.length,
                text.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE,
            )
        }
    }

    private fun showErrorSnackbar(error: UiState.Error) {
        val display = errorStateHelper.display(error)
        if (display.action == ErrorAction.RETRY) {
            Snackbar.make(binding.root, display.message, Snackbar.LENGTH_LONG)
                .setAction(display.actionLabel) { viewModel.retryPending() }
                .show()
        } else {
            binding.root.showTimedSnackbar(display.message)
        }
    }

    private fun setupFeatureCards() {
        val features = listOf(
            FeatureItem(binding.cardTimetable, R.string.feature_timetable, R.drawable.ic_feature_timetable),
            FeatureItem(binding.cardMyClasses, R.string.feature_my_classes, R.drawable.ic_feature_my_classes),
            FeatureItem(binding.cardSendNotification, R.string.feature_send_notification, R.drawable.ic_feature_send_notification),
            FeatureItem(binding.cardMyTask, R.string.feature_my_task, R.drawable.ic_feature_my_task),
            FeatureItem(binding.cardStudentReports, R.string.feature_student_reports, R.drawable.ic_feature_student_reports),
            FeatureItem(binding.cardLeaveRequests, R.string.feature_leave_requests, R.drawable.ic_feature_leave),
        )
        features.forEach { item ->
            item.card.tvLabel.setText(item.labelRes)
            item.card.ivIcon.setImageResource(item.iconRes)
            item.card.root.setOnClickListener { onFeatureClick(item.labelRes) }
        }
    }

    private fun onFeatureClick(@StringRes labelRes: Int) {
        when (labelRes) {
            R.string.feature_timetable ->
                startActivity(Intent(requireContext(), TimetableActivity::class.java))
            R.string.feature_my_classes ->
                startActivity(Intent(requireContext(), MyClassActivity::class.java))
            R.string.feature_my_task ->
                startActivity(Intent(requireContext(), TaskActivity::class.java))
            R.string.feature_send_notification ->
                // History-first: this tile now opens the sent-notifications list; "+New"
                // on that screen is what actually opens the compose screen.
                startActivity(Intent(requireContext(), NotificationHistoryActivity::class.java))
            R.string.feature_leave_requests ->
                startActivity(Intent(requireContext(), LeaveActivity::class.java))
            R.string.feature_student_reports ->
                startActivity(Intent(requireContext(), StudentReportActivity::class.java))
            // Remaining screens not built yet — placeholder action.
            else -> binding.root.showTimedSnackbar(
                getString(R.string.feature_coming_soon, getString(labelRes)),
            )
        }
    }

    private fun buildDateStrip() {
        val today = LocalDate.now()
        val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
        val inflater = LayoutInflater.from(requireContext())
        binding.dateStrip.removeAllViews()

        val ctx = requireContext()
        val selectedTextColor = ContextCompat.getColor(ctx, R.color.date_today_text)
        val dayColor = ContextCompat.getColor(ctx, R.color.date_day_name)
        val numberColor = ContextCompat.getColor(ctx, R.color.date_number)
        val dotColor = ContextCompat.getColor(ctx, R.color.date_dot)

        for (offset in 0..6) {
            val day = monday.plusDays(offset.toLong())
            val cell = ItemDateCellBinding.inflate(inflater, binding.dateStrip, false)
            cell.tvDayName.text = day.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
            cell.tvDateNumber.text = day.dayOfMonth.toString()

            if (day == today) {
                cell.cellRoot.setBackgroundResource(R.drawable.bg_date_selected_pill)
                cell.tvDayName.setTextColor(selectedTextColor)
                cell.tvDateNumber.setTextColor(selectedTextColor)
                cell.dotView.backgroundTintList = ColorStateList.valueOf(selectedTextColor)
                // Pill covers this cell — hide the connecting line so it doesn't cross it.
                cell.lineView.visibility = View.INVISIBLE
            } else {
                cell.cellRoot.background = null
                cell.tvDayName.setTextColor(dayColor)
                cell.tvDateNumber.setTextColor(numberColor)
                cell.dotView.backgroundTintList = ColorStateList.valueOf(dotColor)
                cell.lineView.visibility = View.VISIBLE
            }
            binding.dateStrip.addView(cell.root)
        }
    }

    @StringRes
    private fun greetingRes(): Int = when (LocalTime.now().hour) {
        in 0..11 -> R.string.greeting_morning
        in 12..16 -> R.string.greeting_afternoon
        else -> R.string.greeting_evening
    }

    private data class FeatureItem(
        val card: ItemFeatureCardBinding,
        @param:StringRes val labelRes: Int,
        @param:DrawableRes val iconRes: Int,
    )
}
