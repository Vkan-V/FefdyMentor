package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.ui

import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityMyClassBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model.DayMyClass
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MyClassActivity : BaseActivity<ActivityMyClassBinding>() {

    private val viewModel: MyClassViewModel by viewModels()
    private val adapter = MyClassAdapter()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private var days: List<DayMyClass> = emptyList()
    private var selectedDay: String? = null

    override fun inflateBinding(): ActivityMyClassBinding =
        ActivityMyClassBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedDay = savedInstanceState?.getString(KEY_SELECTED_DAY)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.btnRetry.setOnClickListener { viewModel.reload() }
        binding.rvMyClass.layoutManager = LinearLayoutManager(this)
        binding.rvMyClass.adapter = adapter
        // Don't let the dropdown restore its own state on rotation (it would collapse the
        // popup to just the selected day). We re-populate + re-select from the ViewModel.
        binding.actvDay.isSaveEnabled = false
        binding.actvDay.setOnItemClickListener { _, _, position, _ ->
            days.getOrNull(position)?.let { selectDay(it) }
        }
        observe()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_DAY, selectedDay)
    }

    private fun observe() {
        viewModel.classInfo.observe(this) { info -> bindHeader(info) }
        viewModel.state.observe(this) { state ->
            when (state) {
                is UiState.Idle, is UiState.Loading -> showLoading()
                is UiState.Success -> {
                    days = state.data
                    if (days.isEmpty()) showEmptyOverall() else showContent(days)
                }
                is UiState.Error -> showError(state)
            }
        }
    }

    private fun bindHeader(info: PreferencesManager.ClassInfo) {
        binding.tvStandard.text = info.standardName
        binding.tvStandard.isVisible = info.standardName.isNotBlank()
        binding.tvSection.isVisible = info.section.isNotBlank()
        if (info.section.isNotBlank()) {
            binding.tvSection.text = getString(R.string.myclasses_section, info.section)
        }
    }

    private fun showLoading() {
        binding.progressMyClass.isVisible = true
        binding.contentGroup.isVisible = false
        binding.stateView.isVisible = false
    }

    private fun showEmptyOverall() {
        binding.progressMyClass.isVisible = false
        binding.contentGroup.isVisible = false
        binding.stateView.isVisible = true
        binding.tvStateMessage.setText(R.string.myclasses_empty)
        binding.btnRetry.isVisible = false
    }

    private fun showError(error: UiState.Error) {
        binding.progressMyClass.isVisible = false
        binding.contentGroup.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(error)
        binding.tvStateMessage.text = display.message
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showContent(days: List<DayMyClass>) {
        binding.progressMyClass.isVisible = false
        binding.stateView.isVisible = false
        binding.contentGroup.isVisible = true

        binding.actvDay.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, days.map { it.day }),
        )

        val index = days.indexOfFirst { it.day == selectedDay }.takeIf { it >= 0 } ?: 0
        val selected = days[index]
        selectedDay = selected.day
        binding.actvDay.setText(selected.day, false)
        showDay(selected)
    }

    private fun selectDay(day: DayMyClass) {
        selectedDay = day.day
        binding.actvDay.setText(day.day, false)
        showDay(day)
    }

    private fun showDay(day: DayMyClass) {
        if (day.entries.isEmpty()) {
            binding.rvMyClass.isVisible = false
            binding.tvDayEmpty.isVisible = true
            adapter.submitList(emptyList())
        } else {
            binding.tvDayEmpty.isVisible = false
            binding.rvMyClass.isVisible = true
            adapter.submitList(day.entries)
        }
    }

    private fun applyInsets() {
        val baseBottom = (LIST_BOTTOM_PADDING_DP * resources.displayMetrics.density).toInt()
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.mcRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            binding.rvMyClass.updatePadding(bottom = baseBottom + bars.bottom)
            insets
        }
    }

    private companion object {
        const val KEY_SELECTED_DAY = "selected_day"
        const val LIST_BOTTOM_PADDING_DP = 16
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
