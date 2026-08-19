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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReviewDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Files-review screen: loads a student's submission, and marks it Completed (2) or
 * Incomplete/Rejected (3). The Rejected button doubles as "Incomplete".
 */
@HiltViewModel
class HomeworkFilesReviewViewModel @Inject constructor(
    private val repository: HomeworkReportRepository,
    savedStateHandle: SavedStateHandle,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val homeworkId: Int = savedStateHandle.get<Int>("homework_id") ?: 0
    private val studentId: Int = savedStateHandle.get<Int>("student_id") ?: 0
    private val keyReview = "homework_review:$homeworkId:$studentId"

    private val _state = MutableLiveData<UiState<HomeworkReviewDetails>>(UiState.Idle)
    val state: LiveData<UiState<HomeworkReviewDetails>> = _state

    private val _submitState = MutableLiveData<UiState<String>>(UiState.Idle)
    val submitState: LiveData<UiState<String>> = _submitState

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
     * Pull-to-refresh. Unlike [fetch] this keeps the current details on screen instead of
     * hiding them behind the full-screen spinner, and only swaps them in on success. A
     * failure with something already on screen just stops the spinner and leaves the
     * details untouched; still takes part in the same keyed retry mechanism via
     * storePending/clearPending under [keyReview].
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { repository.getStudentDetails(homeworkId, studentId) }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(keyReview) { fetch() }
            } else {
                clearPending(keyReview)
            }

            when (result) {
                is NetworkResult.Success -> _state.value = UiState.Success(result.data)
                else -> if (_state.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _state.value = (result as NetworkResult<HomeworkReviewDetails>).toUiState(messageResolver)
                }
            }
        }
    }

    private fun fetch() {
        launchRequest(_state, keyReview) {
            repository.getStudentDetails(homeworkId, studentId)
        }
    }

    fun markComplete() = submit(STATUS_COMPLETED)

    fun markIncomplete() = submit(STATUS_REJECTED)

    private fun submit(status: Int) {
        if (_submitState.value is UiState.Loading) return
        _submitState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.submitReview(homeworkId, studentId, status)
            }
            _submitState.value = result.toUiState(messageResolver)
        }
    }

    fun onSubmitHandled() {
        if (_submitState.value !is UiState.Idle && _submitState.value !is UiState.Loading) {
            _submitState.value = UiState.Idle
        }
    }

    private companion object {
        const val STATUS_COMPLETED = 2
        const val STATUS_REJECTED = 4
    }
}
