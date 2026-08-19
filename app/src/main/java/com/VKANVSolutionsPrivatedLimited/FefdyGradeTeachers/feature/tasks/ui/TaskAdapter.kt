package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemTaskBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskStatus
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.isOverdue

class TaskAdapter(
    private val onClick: (TaskItem) -> Unit,
) : ListAdapter<TaskItem, TaskAdapter.TaskViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return TaskViewHolder(binding, onClick)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TaskViewHolder(
        private val binding: ItemTaskBinding,
        private val onClick: (TaskItem) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TaskItem) {
            val context = binding.root.context
            val overdue = item.isOverdue()

            // Status chip
            val (labelRes, bgRes, textRes) = statusStyle(item.status)
            binding.tvStatus.setText(labelRes)
            binding.tvStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, bgRes))
            binding.tvStatus.setTextColor(ContextCompat.getColor(context, textRes))

            binding.tvOverdue.visibility = if (overdue) View.VISIBLE else View.GONE

            binding.tvTaskNo.text =
                item.id?.let { context.getString(R.string.task_number_format, it) }.orEmpty()

            binding.tvDescription.text = item.description

            // Remarks preview box (only when there are remarks)
            if (item.remarks.isBlank()) {
                binding.tvRemarksPreview.visibility = View.GONE
            } else {
                binding.tvRemarksPreview.visibility = View.VISIBLE
                binding.tvRemarksPreview.text =
                    context.getString(R.string.task_remarks_display, item.remarks)
            }

            binding.tvAssignedDate.text = item.assignedDate
            binding.tvDueDate.text = item.finalDate
            binding.tvDueDate.setTextColor(
                ContextCompat.getColor(
                    context,
                    if (overdue) R.color.task_due_overdue else R.color.task_value,
                ),
            )

            binding.tvAction.setText(actionText(item.status))

            binding.root.setOnClickListener { onClick(item) }
            binding.tvAction.setOnClickListener { onClick(item) }
        }

        @StringRes
        private fun actionText(status: TaskStatus): Int = when (status) {
            TaskStatus.PENDING -> R.string.task_action_update
            TaskStatus.INCOMPLETE -> R.string.task_action_mark_complete
            TaskStatus.COMPLETED -> R.string.task_action_view
        }

        private fun statusStyle(status: TaskStatus): StatusStyle = when (status) {
            TaskStatus.PENDING -> StatusStyle(
                R.string.task_status_pending,
                R.color.task_pending_bg,
                R.color.task_pending_text,
            )
            TaskStatus.COMPLETED -> StatusStyle(
                R.string.task_status_completed,
                R.color.task_completed_bg,
                R.color.task_completed_text,
            )
            TaskStatus.INCOMPLETE -> StatusStyle(
                R.string.task_status_incomplete,
                R.color.task_incomplete_bg,
                R.color.task_incomplete_text,
            )
        }
    }

    private data class StatusStyle(
        @param:StringRes val labelRes: Int,
        @param:ColorRes val bgRes: Int,
        @param:ColorRes val textRes: Int,
    )

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<TaskItem>() {
            override fun areItemsTheSame(old: TaskItem, new: TaskItem): Boolean =
                if (old.id != null && new.id != null) old.id == new.id else old === new

            override fun areContentsTheSame(old: TaskItem, new: TaskItem): Boolean =
                old == new
        }
    }
}
