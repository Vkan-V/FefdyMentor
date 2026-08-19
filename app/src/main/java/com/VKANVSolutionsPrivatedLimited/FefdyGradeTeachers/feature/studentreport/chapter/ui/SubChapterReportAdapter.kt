package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemSubchapterReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ActivityStatus
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.SubChapterReport

/**
 * Read-only rows of subchapter progress. Each of the three activities keeps the SAME icon
 * whatever its state — only the colour changes: green icon on a green tile when complete,
 * red on red when not.
 */
class SubChapterReportAdapter :
    ListAdapter<SubChapterReport, SubChapterReportAdapter.ViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemSubchapterReportBinding.inflate(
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
        private val binding: ItemSubchapterReportBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SubChapterReport, isLast: Boolean) {
            binding.tvNumber.text = item.number
            binding.tvName.text = item.name

            applyStatus(binding.ivFlipbook, item.flipbook, R.string.sr_cd_flipbook)
            applyStatus(binding.ivVideo, item.storyVideos, R.string.sr_cd_video)
            applyStatus(binding.ivTest, item.takeTest, R.string.sr_cd_test)

            binding.divider.isVisible = !isLast
        }

        private fun applyStatus(view: ImageView, status: ActivityStatus, @StringRes labelRes: Int) {
            val context = view.context
            val complete = status.isComplete
            val iconColor = if (complete) R.color.sr_complete_icon else R.color.sr_incomplete_icon
            val tileColor = if (complete) R.color.sr_complete_bg else R.color.sr_incomplete_bg

            view.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, iconColor))
            view.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, tileColor))
            // Colour alone carries the meaning visually, so the state is spoken out loud too.
            view.contentDescription = context.getString(
                R.string.sr_cd_status_format,
                context.getString(labelRes),
                context.getString(
                    if (complete) R.string.sr_status_complete else R.string.sr_status_incomplete,
                ),
            )
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<SubChapterReport>() {
            // The API gives no subchapter id, so the number is the stable identity.
            override fun areItemsTheSame(old: SubChapterReport, new: SubChapterReport): Boolean =
                old.number == new.number && old.name == new.name

            override fun areContentsTheSame(old: SubChapterReport, new: SubChapterReport): Boolean =
                old == new
        }
    }
}
