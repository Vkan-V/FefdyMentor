package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemTimetableBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.domain.model.TimetableEntry

class TimetableAdapter :
    ListAdapter<TimetableEntry, TimetableAdapter.TimetableViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TimetableViewHolder {
        val binding = ItemTimetableBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return TimetableViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TimetableViewHolder, position: Int) {
        holder.bind(getItem(position), position + 1)
    }

    class TimetableViewHolder(
        private val binding: ItemTimetableBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: TimetableEntry, number: Int) {
            binding.tvNumber.text = number.toString()
            binding.tvSubject.text = item.subjectName
            binding.tvFromTime.text = item.fromTime
            binding.tvToTime.text = item.toTime
            binding.tvStandard.text = item.standardName
            binding.tvStandard.visibility =
                if (item.standardName.isBlank()) View.GONE else View.VISIBLE
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<TimetableEntry>() {
            override fun areItemsTheSame(old: TimetableEntry, new: TimetableEntry): Boolean =
                old.subjectName == new.subjectName &&
                    old.fromTime == new.fromTime &&
                    old.standardName == new.standardName

            override fun areContentsTheSame(old: TimetableEntry, new: TimetableEntry): Boolean =
                old == new
        }
    }
}
