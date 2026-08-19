package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.ui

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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.ChapterReportRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ChapterOverview
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Chapter Wise Overview. The four filter ids come in as intent extras (read here through
 * [SavedStateHandle], as the other detail screens do) and are fixed for the life of the
 * screen — there is nothing to choose here, so the summary is fetched once on entry.
 */
@HiltViewModel
class ChapterOverviewViewModel @Inject constructor(
    private val repository: ChapterReportRepository,
    savedStateHandle: SavedStateHandle,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val standardId: Int = savedStateHandle.get<Int>(ChapterOverviewActivity.EXTRA_STANDARD_ID) ?: 0
    private val subjectId: Int = savedStateHandle.get<Int>(ChapterOverviewActivity.EXTRA_SUBJECT_ID) ?: 0
    private val chapterId: Int = savedStateHandle.get<Int>(ChapterOverviewActivity.EXTRA_CHAPTER_ID) ?: 0
    private val bookTypeId: Int = savedStateHandle.get<Int>(ChapterOverviewActivity.EXTRA_BOOK_TYPE_ID) ?: 0
    private val keyOverview = "chapter_overview:$standardId:$subjectId:$bookTypeId:$chapterId"

    private val _state = MutableLiveData<UiState<ChapterOverview>>(UiState.Idle)
    val state: LiveData<UiState<ChapterOverview>> = _state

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

    fun reload() = fetch()

    /**
     * Pull-to-refresh. Unlike [fetch] this keeps the current summary on screen instead of
     * hiding it behind the full-screen spinner, and only swaps it in on success. A failure
     * with something already on screen just stops the spinner and leaves the summary
     * untouched; still takes part in the same keyed retry mechanism via storePending/
     * clearPending under [keyOverview].
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.getOverview(
                    standardId = standardId,
                    subjectId = subjectId,
                    chapterId = chapterId,
                    bookTypeId = bookTypeId,
                )
            }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(keyOverview) { fetch() }
            } else {
                clearPending(keyOverview)
            }

            when (result) {
                is NetworkResult.Success -> _state.value = UiState.Success(result.data)
                else -> if (_state.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _state.value = (result as NetworkResult<ChapterOverview>).toUiState(messageResolver)
                }
            }
        }
    }

    private fun fetch() {
        // Keyed by the exact filter combination, so a retry replays this selection only.
        launchRequest(_state, keyOverview) {
            repository.getOverview(
                standardId = standardId,
                subjectId = subjectId,
                chapterId = chapterId,
                bookTypeId = bookTypeId,
            )
        }
    }
}
