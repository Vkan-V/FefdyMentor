package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.AttendanceReportRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model.AttendanceReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/** Fetches the type=0 details table for the month passed from the filter screen. */
@HiltViewModel
class AttendanceReportDetailViewModel @Inject constructor(
    private val repository: AttendanceReportRepository,
    savedStateHandle: SavedStateHandle,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val month: String = savedStateHandle.get<String>("month").orEmpty()

    private val _state = MutableLiveData<UiState<AttendanceReport>>(UiState.Idle)
    val state: LiveData<UiState<AttendanceReport>> = _state

    init {
        load()
    }

    fun load() {
        if (_state.value is UiState.Success) return
        fetch()
    }

    fun refresh() = fetch()

    private fun fetch() {
        launchRequest(_state, "attendance_report_detail:$month") { repository.getDetails(month) }
    }
}
