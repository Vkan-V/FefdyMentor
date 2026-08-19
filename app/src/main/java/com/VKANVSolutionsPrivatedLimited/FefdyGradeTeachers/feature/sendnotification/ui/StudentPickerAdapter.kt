package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemStudentHeaderBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemStudentPickBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.Student

/** Flattened list entries: alphabetical section headers + student rows. */
sealed interface StudentListItem {
    data class Header(val letter: String) : StudentListItem
    data class Row(val student: Student) : StudentListItem
}

class StudentPickerAdapter(
    private val selectedIds: MutableSet<Int>,
    private val onSelectionChanged: () -> Unit,
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items: List<StudentListItem> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun submit(newItems: List<StudentListItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int =
        if (items[position] is StudentListItem.Header) TYPE_HEADER else TYPE_ROW

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderViewHolder(ItemStudentHeaderBinding.inflate(inflater, parent, false))
        } else {
            RowViewHolder(ItemStudentPickBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is StudentListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is StudentListItem.Row -> (holder as RowViewHolder).bind(item.student)
        }
    }

    private class HeaderViewHolder(
        private val binding: ItemStudentHeaderBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: StudentListItem.Header) {
            binding.tvSectionLetter.text = header.letter
        }
    }

    private inner class RowViewHolder(
        private val binding: ItemStudentPickBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(student: Student) {
            binding.tvStudentName.text = student.name
            binding.cbStudent.isChecked = selectedIds.contains(student.id)
            binding.studentRow.setOnClickListener {
                if (!selectedIds.add(student.id)) selectedIds.remove(student.id)
                binding.cbStudent.isChecked = selectedIds.contains(student.id)
                onSelectionChanged()
            }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ROW = 1
    }
}
