package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemAttendanceStudentBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceStatus

/**
 * Renders one student row: the five status pills (the working one filled with its colour) and,
 * in already-submitted mode, a per-row Update button / progress / "Saved" state.
 */
class AttendanceAdapter(
    private val onStatus: (studentId: Int, status: AttendanceStatus) -> Unit,
    private val onUpdate: (studentId: Int) -> Unit,
) : ListAdapter<AttendanceRow, AttendanceAdapter.RowViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = ItemAttendanceStudentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return RowViewHolder(binding, onStatus, onUpdate)
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) =
        holder.bind(getItem(position))

    class RowViewHolder(
        private val binding: ItemAttendanceStudentBinding,
        private val onStatus: (Int, AttendanceStatus) -> Unit,
        private val onUpdate: (Int) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(row: AttendanceRow) {
            binding.tvName.text = row.name

            bindPill(binding.pillP, AttendanceStatus.PRESENT, row)
            bindPill(binding.pillA, AttendanceStatus.ABSENT, row)
            bindPill(binding.pillFn, AttendanceStatus.FORENOON_LEAVE, row)
            bindPill(binding.pillAn, AttendanceStatus.AFTERNOON_LEAVE, row)
            bindPill(binding.pillL, AttendanceStatus.LATE, row)

            bindAction(row)
        }

        private fun bindPill(pill: TextView, status: AttendanceStatus, row: AttendanceRow) {
            val context = pill.context
            val selected = row.status == status
            if (selected) {
                pill.setBackgroundResource(R.drawable.bg_att_pill_selected)
                pill.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(context, colorOf(status)))
                pill.setTextColor(ContextCompat.getColor(context, R.color.att_pill_on))
            } else {
                pill.setBackgroundResource(R.drawable.bg_att_pill_unselected)
                pill.backgroundTintList = null
                pill.setTextColor(ContextCompat.getColor(context, R.color.att_pill_unsel_text))
            }
            // A row mid-update is locked so the teacher can't change it before the call returns.
            pill.isEnabled = !row.updating
            pill.setOnClickListener { onStatus(row.id, status) }
        }

        private fun bindAction(row: AttendanceRow) {
            val context = binding.root.context
            if (!row.submitted) {
                // Fresh mode: no per-row control (bulk submit at the bottom).
                binding.tvUpdate.isVisible = false
                binding.progressUpdate.isVisible = false
                return
            }
            binding.progressUpdate.isVisible = row.updating
            binding.tvUpdate.isVisible = !row.updating

            if (row.saved) {
                binding.tvUpdate.text = context.getString(R.string.att_saved)
                binding.tvUpdate.background = null
                binding.tvUpdate.backgroundTintList = null
                binding.tvUpdate.setTextColor(ContextCompat.getColor(context, R.color.att_saved_text))
                binding.tvUpdate.isClickable = false
                binding.tvUpdate.setOnClickListener(null)
            } else {
                binding.tvUpdate.text = context.getString(R.string.att_update)
                binding.tvUpdate.setBackgroundResource(R.drawable.bg_att_update_btn)
                binding.tvUpdate.backgroundTintList =
                    ColorStateList.valueOf(ContextCompat.getColor(context, R.color.att_update_btn))
                binding.tvUpdate.setTextColor(ContextCompat.getColor(context, R.color.white))
                binding.tvUpdate.isClickable = true
                binding.tvUpdate.setOnClickListener { onUpdate(row.id) }
            }
        }

        @ColorRes
        private fun colorOf(status: AttendanceStatus): Int = when (status) {
            AttendanceStatus.PRESENT -> R.color.att_present
            AttendanceStatus.ABSENT -> R.color.att_absent
            AttendanceStatus.FORENOON_LEAVE -> R.color.att_fn
            AttendanceStatus.AFTERNOON_LEAVE -> R.color.att_an
            AttendanceStatus.LATE -> R.color.att_late
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<AttendanceRow>() {
            override fun areItemsTheSame(old: AttendanceRow, new: AttendanceRow) = old.id == new.id
            override fun areContentsTheSame(old: AttendanceRow, new: AttendanceRow) = old == new
        }
    }
}
