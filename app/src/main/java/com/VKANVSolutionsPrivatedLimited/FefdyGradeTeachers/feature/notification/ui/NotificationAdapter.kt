package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemNotificationBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.domain.model.NotificationItem

class NotificationAdapter :
    ListAdapter<NotificationItem, NotificationAdapter.NotificationViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class NotificationViewHolder(
        private val binding: ItemNotificationBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NotificationItem) {
            binding.tvTitle.text = item.title
            binding.tvMessage.text = item.message
            binding.tvDate.text = item.date
            // Message is hidden when empty so the card stays tidy.
            binding.tvMessage.visibility =
                if (item.message.isBlank()) android.view.View.GONE else android.view.View.VISIBLE
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<NotificationItem>() {
            override fun areItemsTheSame(old: NotificationItem, new: NotificationItem): Boolean =
                old.title == new.title && old.date == new.date

            override fun areContentsTheSame(old: NotificationItem, new: NotificationItem): Boolean =
                old == new
        }
    }
}
