package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ItemClassPickBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.SendStandard

class ClassPickerAdapter(
    private val classes: List<SendStandard>,
    private val onClick: (SendStandard) -> Unit,
) : RecyclerView.Adapter<ClassPickerAdapter.ClassViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClassViewHolder {
        val binding = ItemClassPickBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false,
        )
        return ClassViewHolder(binding, onClick)
    }

    override fun getItemCount(): Int = classes.size

    override fun onBindViewHolder(holder: ClassViewHolder, position: Int) {
        holder.bind(classes[position])
    }

    class ClassViewHolder(
        private val binding: ItemClassPickBinding,
        private val onClick: (SendStandard) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: SendStandard) {
            binding.tvClassName.text = item.name
            binding.tvClassStudents.text = binding.root.resources.getQuantityString(
                R.plurals.send_student_count,
                item.students.size,
                item.students.size,
            )
            binding.root.setOnClickListener { onClick(item) }
        }
    }
}
