package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.data.TaskRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskFilter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.tasks.domain.model.TaskStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val repository: TaskRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    /** Master list state (single source of truth). */
    private val _state = MutableLiveData<UiState<List<TaskItem>>>(UiState.Idle)
    val state: LiveData<UiState<List<TaskItem>>> = _state

    private val _selectedFilter = MutableLiveData(TaskFilter.ALL)
    val selectedFilter: LiveData<TaskFilter> = _selectedFilter

    /** Report (submit remarks) state, driving the bottom sheet. */
    private val _reportState = MutableLiveData<UiState<TaskItem>>(UiState.Idle)
    val reportState: LiveData<UiState<TaskItem>> = _reportState

    init {
        load()
    }

    fun load() {
        if (_state.value is UiState.Success) return
        fetch()
    }

    fun reload() {
        fetch()
    }

    private fun fetch() {
        launchRequest(_state, KEY_TASKS) { repository.getYourTasks() }
    }

    fun setFilter(filter: TaskFilter) {
        if (_selectedFilter.value != filter) _selectedFilter.value = filter
    }

    fun currentTasks(): List<TaskItem> = (_state.value as? UiState.Success)?.data.orEmpty()

    fun taskById(id: Int?): TaskItem? = currentTasks().firstOrNull { it.id == id }

    /**
     * Submits remarks + new status for a task. On success the returned (updated) task
     * REPLACES the matching item in the master list by task_id, and the list is re-emitted
     * — the ListAdapter's DiffUtil then updates just that one row. No full refetch needed.
     */
    fun reportTask(taskId: Int?, newStatus: TaskStatus, remarks: String) {
        val existing = taskById(taskId) ?: return
        if (_reportState.value is UiState.Loading) return

        _reportState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.reportTask(existing, newStatus, remarks)
            }
            when (result) {
                is com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult.Success -> {
                    val updated = result.data
                    val newList = currentTasks().map {
                        if (it.id != null && it.id == updated.id) updated else it
                    }
                    _state.value = UiState.Success(newList)
                    _reportState.value = UiState.Success(updated)
                }
                else -> _reportState.value = result.toUiState(messageResolver)
            }
        }
    }

    fun onReportHandled() {
        if (_reportState.value !is UiState.Idle && _reportState.value !is UiState.Loading) {
            _reportState.value = UiState.Idle
        }
    }

    private companion object {
        const val KEY_TASKS = "your_tasks"
    }
}
