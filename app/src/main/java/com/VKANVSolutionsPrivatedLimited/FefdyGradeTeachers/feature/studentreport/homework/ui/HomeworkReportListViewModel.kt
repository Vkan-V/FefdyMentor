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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReportItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Fetches homework/list for the selection passed from the filter screen. */
@HiltViewModel
class HomeworkReportListViewModel @Inject constructor(
    private val repository: HomeworkReportRepository,
    savedStateHandle: SavedStateHandle,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val standardId: Int = savedStateHandle.get<Int>("standard_id") ?: 0
    private val subjectId: Int = savedStateHandle.get<Int>("subject_id") ?: 0
    private val bookTypeId: Int = savedStateHandle.get<Int>("book_type_id") ?: 0
    private val chapterId: Int = savedStateHandle.get<Int>("chapter_id") ?: 0

    private val _state = MutableLiveData<UiState<List<HomeworkReportItem>>>(UiState.Idle)
    val state: LiveData<UiState<List<HomeworkReportItem>>> = _state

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
     * clearPending under [KEY_LIST].
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.getList(standardId, subjectId, bookTypeId, chapterId)
            }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(KEY_LIST) { fetch() }
            } else {
                clearPending(KEY_LIST)
            }

            when (result) {
                is NetworkResult.Success -> _state.value = UiState.Success(result.data)
                else -> if (_state.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _state.value = (result as NetworkResult<List<HomeworkReportItem>>).toUiState(messageResolver)
                }
            }
        }
    }

    private fun fetch() {
        launchRequest(_state, KEY_LIST) {
            repository.getList(standardId, subjectId, bookTypeId, chapterId)
        }
    }

    private companion object {
        const val KEY_LIST = "homework_report_list"
    }
}
