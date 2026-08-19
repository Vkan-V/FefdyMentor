package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.ui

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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemLeaveBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveStatus

class LeaveAdapter : ListAdapter<LeaveItem, LeaveAdapter.LeaveViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LeaveViewHolder {
        val binding = ItemLeaveBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return LeaveViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LeaveViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class LeaveViewHolder(
        private val binding: ItemLeaveBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: LeaveItem) {
            val context = binding.root.context
            binding.tvType.text = item.typeLabel
            binding.tvFrom.text = item.fromDate

            // Show "TO" only when it's a real range (different from From).
            val showTo = item.toDate.isNotBlank() && item.toDate != item.fromDate
            binding.toGroup.visibility = if (showTo) View.VISIBLE else View.INVISIBLE
            binding.tvTo.text = item.toDate

            // Reason may be absent (not in the base API response).
            binding.reasonGroup.visibility = if (item.reason.isBlank()) View.GONE else View.VISIBLE
            binding.tvReason.text = item.reason

            val style = statusStyle(item.status)
            binding.tvStatus.setText(style.labelRes)
            binding.tvStatus.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, style.chipBgRes))
            binding.tvStatus.setTextColor(ContextCompat.getColor(context, style.chipTextRes))
            binding.accentBar.setBackgroundColor(ContextCompat.getColor(context, style.barRes))
        }

        private fun statusStyle(status: LeaveStatus): StatusStyle = when (status) {
            LeaveStatus.PENDING -> StatusStyle(
                R.string.leave_status_pending,
                R.color.task_pending_bg,
                R.color.task_pending_text,
                R.color.leave_bar_pending,
            )
            LeaveStatus.APPROVED -> StatusStyle(
                R.string.leave_status_approved,
                R.color.task_completed_bg,
                R.color.task_completed_text,
                R.color.leave_bar_approved,
            )
            LeaveStatus.REJECTED -> StatusStyle(
                R.string.leave_status_rejected,
                R.color.task_incomplete_bg,
                R.color.task_incomplete_text,
                R.color.leave_bar_rejected,
            )
        }
    }

    private data class StatusStyle(
        @param:StringRes val labelRes: Int,
        @param:ColorRes val chipBgRes: Int,
        @param:ColorRes val chipTextRes: Int,
        @param:ColorRes val barRes: Int,
    )

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<LeaveItem>() {
            override fun areItemsTheSame(old: LeaveItem, new: LeaveItem): Boolean = old === new
            override fun areContentsTheSame(old: LeaveItem, new: LeaveItem): Boolean = old == new
        }
    }
}
