package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.ui

import android.content.Intent
import android.os.Bundle
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityStudentReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemReportCardBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.ui.AttendanceReportActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.ui.ChapterReportActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui.HomeworkReportActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.ui.TakeTestReportActivity
import dagger.hilt.android.AndroidEntryPoint

/**
 * Student Reports hub — a 2×2 grid of report types, each launching its own flow.
 */

@AndroidEntryPoint
class StudentReportActivity : BaseActivity<ActivityStudentReportBinding>() {

    override fun inflateBinding(): ActivityStudentReportBinding =
        ActivityStudentReportBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }

        bindCard(binding.cardAttendance, R.color.report_attendance_bg, R.drawable.ic_report_attendance, R.string.report_attendance) {
            startActivity(Intent(this, AttendanceReportActivity::class.java))
        }
        bindCard(binding.cardHomework, R.color.report_homework_bg, R.drawable.ic_report_homework, R.string.report_homework) {
            startActivity(Intent(this, HomeworkReportActivity::class.java))
        }
        bindCard(binding.cardChapter, R.color.report_chapter_bg, R.drawable.ic_report_chapter, R.string.report_chapter) {
            startActivity(Intent(this, ChapterReportActivity::class.java))
        }
        bindCard(binding.cardTest, R.color.report_test_bg, R.drawable.ic_report_test, R.string.report_test) {
            startActivity(Intent(this, TakeTestReportActivity::class.java))
        }
    }

    private fun bindCard(
        card: ItemReportCardBinding,
        @ColorRes bgColor: Int,
        @DrawableRes icon: Int,
        @StringRes label: Int,
        onClick: () -> Unit,
    ) {
        card.root.setCardBackgroundColor(ContextCompat.getColor(this, bgColor))
        card.ivIcon.setImageResource(icon)
        card.tvLabel.setText(label)
        card.root.setOnClickListener { onClick() }
    }

    private fun applyInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.reportRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            root.updatePadding(top = bars.top, bottom = bars.bottom)
            insets
        }
    }
}
