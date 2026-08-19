package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemArRowBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model.AttendanceReportRow

class AttendanceReportAdapter :
    ListAdapter<AttendanceReportRow, AttendanceReportAdapter.RowViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = ItemArRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RowViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) =
        holder.bind(getItem(position))

    class RowViewHolder(private val binding: ItemArRowBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(row: AttendanceReportRow) {
            binding.tvName.text = row.name
            binding.tvP.text = row.present
            binding.tvA.text = row.absent
            binding.tvL.text = row.late
            binding.tvFna.text = row.fn
            binding.tvAna.text = row.an
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<AttendanceReportRow>() {
            override fun areItemsTheSame(old: AttendanceReportRow, new: AttendanceReportRow) =
                old.name == new.name
            override fun areContentsTheSame(old: AttendanceReportRow, new: AttendanceReportRow) =
                old == new
        }
    }
}
