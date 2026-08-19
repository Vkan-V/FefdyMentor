package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemHomeworkStudentBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudent
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudentStatus

class HomeworkStudentAdapter(
    private val onViewFile: (HomeworkStudent) -> Unit,
) : ListAdapter<HomeworkStudent, HomeworkStudentAdapter.StudentViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val binding = ItemHomeworkStudentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return StudentViewHolder(binding, onViewFile)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) =
        holder.bind(getItem(position))

    class StudentViewHolder(
        private val binding: ItemHomeworkStudentBinding,
        private val onViewFile: (HomeworkStudent) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(student: HomeworkStudent) {
            val context = binding.root.context
            val statusColor = ContextCompat.getColor(context, colorOf(student.status))

            binding.tvName.text = student.name

            binding.tvStatus.setText(labelOf(student.status))
            binding.tvStatus.setTextColor(statusColor)

            // Border stroke follows the status colour.
            binding.root.setStrokeColor(statusColor)

            // Only non-Pending rows can open the file / be clicked.
            val canView = student.status.canViewFile
            binding.tvViewFile.isEnabled = canView
            binding.tvViewFile.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (canView) R.color.hd_viewfile_enabled else R.color.hd_viewfile_disabled,
                ),
            )
            binding.root.isClickable = canView
            if (canView) {
                binding.tvViewFile.setOnClickListener { onViewFile(student) }
                binding.root.setOnClickListener { onViewFile(student) }
            } else {
                binding.tvViewFile.setOnClickListener(null)
                binding.root.setOnClickListener(null)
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
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<HomeworkStudent>() {
            override fun areItemsTheSame(old: HomeworkStudent, new: HomeworkStudent) = old.id == new.id
            override fun areContentsTheSame(old: HomeworkStudent, new: HomeworkStudent) = old == new
        }
    }
}
