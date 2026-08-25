package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemNotificationRecipientBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.StudentRead

/** Recipient rows inside the read-receipts bottom sheet, one per student. */
class NotificationRecipientAdapter : ListAdapter<StudentRead, NotificationRecipientAdapter.ItemViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val binding = ItemNotificationRecipientBinding.inflate(
            LayoutInflater.from(parent.context), parent, false,
        )
        return ItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) =
        holder.bind(getItem(position))

    class ItemViewHolder(
        private val binding: ItemNotificationRecipientBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: StudentRead) {
            val context = binding.root.context
            binding.tvAvatar.text = initialsOf(item.name)
            binding.tvName.text = item.name

            val colorRes = if (item.isRead) R.color.nh_read_text else R.color.nh_unread_text
            val color = ContextCompat.getColor(context, colorRes)
            binding.statusDot.backgroundTintList = ColorStateList.valueOf(color)
            binding.tvStatus.setText(if (item.isRead) R.string.nh_read else R.string.nh_unread)
            binding.tvStatus.setTextColor(color)
        }

        /** "Vijay" -> "V"; "Diya Menon" -> "DM" — first letter of up to the first two words. */
        private fun initialsOf(name: String): String =
            name.trim().split(" ").filter { it.isNotBlank() }.take(2)
                .joinToString("") { it.first().uppercaseChar().toString() }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<StudentRead>() {
            override fun areItemsTheSame(old: StudentRead, new: StudentRead) = old.name == new.name
            override fun areContentsTheSame(old: StudentRead, new: StudentRead) = old == new
        }
    }
}
