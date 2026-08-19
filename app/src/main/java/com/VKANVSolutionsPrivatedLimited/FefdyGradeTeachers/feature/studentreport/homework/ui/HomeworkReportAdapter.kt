package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemHomeworkReportBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.AttachmentType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReportItem

class HomeworkReportAdapter(
    private val onAttachment: (HomeworkReportItem) -> Unit,
    private val onViewAll: (HomeworkReportItem) -> Unit,
) : ListAdapter<HomeworkReportItem, HomeworkReportAdapter.ItemViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemHomeworkReportBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return ItemViewHolder(binding, onAttachment, onViewAll)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) =
        holder.bind(getItem(position))

    class ItemViewHolder(
        private val binding: ItemHomeworkReportBinding,
        private val onAttachment: (HomeworkReportItem) -> Unit,
        private val onViewAll: (HomeworkReportItem) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: HomeworkReportItem) {
            val context = binding.root.context
            binding.tvStandard.text = item.standard
            binding.tvBookType.text = item.bookType
            binding.tvSubject.text = item.subject
            binding.tvChapter.text = item.chapter
            binding.tvDescription.text = item.description
            binding.tvAssigned.text = context.getString(R.string.hr_assigned, item.fromDate)
            binding.tvFinal.text = context.getString(R.string.hr_final, item.toDate)

            // No attachment -> hide icon; PDF -> pdf glyph; image -> image glyph.
            binding.ivPdf.isVisible = item.hasFile
            if (item.hasFile) {
                binding.ivPdf.setImageResource(
                    if (item.attachment == AttachmentType.PDF) R.drawable.ic_pdf else R.drawable.ic_image,
                )
                binding.ivPdf.setOnClickListener { onAttachment(item) }
            }
            binding.tvViewAll.setOnClickListener { onViewAll(item) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<HomeworkReportItem>() {
            override fun areItemsTheSame(old: HomeworkReportItem, new: HomeworkReportItem) =
                old.id == new.id
            override fun areContentsTheSame(old: HomeworkReportItem, new: HomeworkReportItem) =
                old == new
        }
    }
}
