package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.isRetryable
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.HomeworkReportRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Per-student submission status for one homework (from the list screen's View All). */
@HiltViewModel
class HomeworkDetailsViewModel @Inject constructor(
    private val repository: HomeworkReportRepository,
    savedStateHandle: SavedStateHandle,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val homeworkId: Int = savedStateHandle.get<Int>("homework_id") ?: 0
    private val keyList = "homework_students:$homeworkId"

    private val _state = MutableLiveData<UiState<List<HomeworkStudent>>>(UiState.Idle)
    val state: LiveData<UiState<List<HomeworkStudent>>> = _state

    /** Pull-to-refresh spinner, separate from [state]'s Loading — see [refreshList]. */
    private val _refreshing = MutableLiveData(false)
    val refreshing: LiveData<Boolean> = _refreshing

    init {
        load()
    }

    fun load() {
        if (_state.value is UiState.Success) return
        fetch()
    }

    fun refresh() = fetch()

    /**
     * Pull-to-refresh. Unlike [fetch] this keeps the current rows on screen instead of
     * hiding them behind the full-screen spinner, and only swaps them in on success. A
     * failure with something already on screen just stops the spinner and leaves the list
     * untouched; still takes part in the same keyed retry mechanism via storePending/
     * clearPending under [keyList].
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { repository.getStudentList(homeworkId) }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(keyList) { fetch() }
            } else {
                clearPending(keyList)
            }

            when (result) {
                is NetworkResult.Success -> _state.value = UiState.Success(result.data)
                else -> if (_state.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _state.value = (result as NetworkResult<List<HomeworkStudent>>).toUiState(messageResolver)
                }
            }
        }
    }

    private fun fetch() {
        launchRequest(_state, keyList) { repository.getStudentList(homeworkId) }
    }
}
