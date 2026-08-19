package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemMyClassBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model.MyClassEntry

class MyClassAdapter :
    ListAdapter<MyClassEntry, MyClassAdapter.MyClassViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyClassViewHolder {
        val binding = ItemMyClassBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return MyClassViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyClassViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    class MyClassViewHolder(
        private val binding: ItemMyClassBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MyClassEntry, position: Int) {
            binding.tvNumber.text = (position + 1).toString()
            binding.tvSubject.text = item.subjectName
            binding.tvFromTime.text = item.fromTime
            binding.tvToTime.text = item.toTime
            binding.tvTeacher.text = item.teacherName
            binding.tvTeacher.visibility =
                if (item.teacherName.isBlank()) View.GONE else View.VISIBLE

            // Rotating badge color per row.
            val colorRes = BADGE_COLORS[position % BADGE_COLORS.size]
            binding.tvNumber.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(binding.root.context, colorRes),
            )
        }
    }

    private companion object {
        val BADGE_COLORS = intArrayOf(
            R.color.mc_badge_1,
            R.color.mc_badge_2,
            R.color.mc_badge_3,
            R.color.mc_badge_4,
            R.color.mc_badge_5,
            R.color.mc_badge_6,
        )

        val DIFF = object : DiffUtil.ItemCallback<MyClassEntry>() {
            override fun areItemsTheSame(old: MyClassEntry, new: MyClassEntry): Boolean =
                old.subjectName == new.subjectName &&
                    old.fromTime == new.fromTime &&
                    old.teacherName == new.teacherName

            override fun areContentsTheSame(old: MyClassEntry, new: MyClassEntry): Boolean =
                old == new
        }
    }
}
