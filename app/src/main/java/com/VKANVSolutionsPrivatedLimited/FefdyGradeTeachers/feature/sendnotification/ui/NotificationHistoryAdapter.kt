package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemNotificationHistoryBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.AttachmentType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryItem

class NotificationHistoryAdapter(
    private val onAttachment: (NotificationHistoryItem) -> Unit,
    private val onRecipients: (NotificationHistoryItem) -> Unit,
) : ListAdapter<NotificationHistoryItem, NotificationHistoryAdapter.ItemViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemNotificationHistoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return ItemViewHolder(binding, onAttachment, onRecipients)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) =
        holder.bind(getItem(position))

    class ItemViewHolder(
        private val binding: ItemNotificationHistoryBinding,
        private val onAttachment: (NotificationHistoryItem) -> Unit,
        private val onRecipients: (NotificationHistoryItem) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: NotificationHistoryItem) {
            val context = binding.root.context
            binding.tvTitle.text = item.title
            binding.tvSentAt.text = item.sentAt
            binding.tvMessage.text = item.message
            binding.tvMeta.text = context.getString(R.string.nh_meta_format, item.standard, item.totalCount)

            binding.attachmentChip.isVisible = item.hasAttachment
            if (item.hasAttachment) {
                binding.tvAttachmentKind.setText(
                    if (item.attachment == AttachmentType.PDF) R.string.nh_pdf_label else R.string.nh_img_label,
                )
                binding.tvAttachmentName.text = item.attachmentName
                binding.attachmentChip.setOnClickListener { onAttachment(item) }
            }

            val total = item.totalCount
            binding.progressRead.progress = if (total == 0) 0 else (item.readCount * 100) / total
            binding.tvProgress.text = context.getString(R.string.nh_progress_format, item.readCount, total)
            binding.progressRow.setOnClickListener { onRecipients(item) }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<NotificationHistoryItem>() {
            override fun areItemsTheSame(old: NotificationHistoryItem, new: NotificationHistoryItem) =
                old.id == new.id
            override fun areContentsTheSame(old: NotificationHistoryItem, new: NotificationHistoryItem) =
                old == new
        }
    }
}
