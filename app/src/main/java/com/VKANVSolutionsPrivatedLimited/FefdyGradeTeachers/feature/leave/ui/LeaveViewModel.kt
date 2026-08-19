package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.LeaveRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveFilter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

@HiltViewModel
class LeaveViewModel @Inject constructor(
    private val repository: LeaveRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _state = MutableLiveData<UiState<List<LeaveItem>>>(UiState.Idle)
    val state: LiveData<UiState<List<LeaveItem>>> = _state

    private val _selectedFilter = MutableLiveData(LeaveFilter.ALL)
    val selectedFilter: LiveData<LeaveFilter> = _selectedFilter

    init {
        load()
    }

    /** First load (guarded). */
    fun load() {
        if (_state.value is UiState.Success) return
        fetch()
    }

    /** Force refresh — used after a new request is submitted, and by manual retry. */
    fun refresh() = fetch()

    private fun fetch() {
        launchRequest(_state, KEY_LEAVE) { repository.getHistory() }
    }

    fun setFilter(filter: LeaveFilter) {
        if (_selectedFilter.value != filter) _selectedFilter.value = filter
    }

    fun currentItems(): List<LeaveItem> = (_state.value as? UiState.Success)?.data.orEmpty()

    private companion object {
        const val KEY_LEAVE = "leave_history"
    }
}
