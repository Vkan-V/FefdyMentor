package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.TimetableRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.domain.model.DayTimetable
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

@HiltViewModel
class TimetableViewModel @Inject constructor(
    private val repository: TimetableRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _state = MutableLiveData<UiState<List<DayTimetable>>>(UiState.Idle)
    val state: LiveData<UiState<List<DayTimetable>>> = _state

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
        launchRequest(_state, KEY_TIMETABLE) { repository.getMyTimetable() }
    }

    private companion object {
        const val KEY_TIMETABLE = "timetable"
    }
}
