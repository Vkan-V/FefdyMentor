package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemTakeTestSubchapterBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.MasteryLevel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.SubChapterStatusReport

/**
 * Read-only rows of test mastery: a subchapter and a single pill showing Beginner /
 * Intermediate / Master, coloured red / amber / green respectively (matching the legend
 * chips above the list).
 */
class TakeTestSubChapterAdapter :
    ListAdapter<SubChapterStatusReport, TakeTestSubChapterAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTakeTestSubchapterBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // The card already has a border, so the last row's divider would double it up.
        holder.bind(getItem(position), isLast = position == itemCount - 1)
    }

    class ViewHolder(
        private val binding: ItemTakeTestSubchapterBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SubChapterStatusReport, isLast: Boolean) {
            val context = binding.root.context
            binding.tvNumber.text = item.number
            binding.tvName.text = item.name

            val (bgRes, textRes, labelRes) = when (item.status) {
                MasteryLevel.BEGINNER ->
                    Triple(R.drawable.bg_ttr_pill_beginner, R.color.ttr_beginner_text, R.string.ttr_beginner)
                MasteryLevel.INTERMEDIATE ->
                    Triple(R.drawable.bg_ttr_pill_intermediate, R.color.ttr_intermediate_text, R.string.ttr_intermediate)
                MasteryLevel.MASTER ->
                    Triple(R.drawable.bg_ttr_pill_master, R.color.ttr_master_text, R.string.ttr_master)
            }
            binding.tvStatus.setBackgroundResource(bgRes)
            binding.tvStatus.setTextColor(ContextCompat.getColor(context, textRes))
            binding.tvStatus.setText(labelRes)

            binding.divider.isVisible = !isLast
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<SubChapterStatusReport>() {
            // The API gives no subchapter id, so the number is the stable identity.
            override fun areItemsTheSame(old: SubChapterStatusReport, new: SubChapterStatusReport): Boolean =
                old.number == new.number && old.name == new.name

            override fun areContentsTheSame(old: SubChapterStatusReport, new: SubChapterStatusReport): Boolean =
                old == new
        }
    }
}
