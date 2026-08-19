package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwBookType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwSubject
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.HomeworkReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Filter for the homework report. Batch comes from the stored profile; standard / subject /
 * book type cascade from report/homework/dropdown; the chapter list is fetched from
 * homework/chapterlist once those three are chosen. "Get Report" is enabled only when all four
 * selections are made.
 */
@HiltViewModel
class HomeworkReportViewModel @Inject constructor(
    private val repository: HomeworkReportRepository,
    private val preferences: PreferencesManager,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _dropdownState = MutableLiveData<UiState<List<HwStandard>>>(UiState.Idle)
    val dropdownState: LiveData<UiState<List<HwStandard>>> = _dropdownState

    private val _batchName = MutableLiveData("")
    val batchName: LiveData<String> = _batchName

    private val _selectedStandard = MutableLiveData<HwStandard?>(null)
    val selectedStandard: LiveData<HwStandard?> = _selectedStandard

    private val _selectedSubject = MutableLiveData<HwSubject?>(null)
    val selectedSubject: LiveData<HwSubject?> = _selectedSubject

    private val _selectedBookType = MutableLiveData<HwBookType?>(null)
    val selectedBookType: LiveData<HwBookType?> = _selectedBookType

    private val _chapterState = MutableLiveData<UiState<List<HwChapter>>>(UiState.Idle)
    val chapterState: LiveData<UiState<List<HwChapter>>> = _chapterState

    private val _selectedChapter = MutableLiveData<HwChapter?>(null)
    val selectedChapter: LiveData<HwChapter?> = _selectedChapter

    init {
        viewModelScope.launch { _batchName.value = preferences.classInfo().batchName }
        loadDropdown()
    }

    fun loadDropdown() {
        if (_dropdownState.value is UiState.Success) return
        fetchDropdown()
    }

    fun reloadDropdown() = fetchDropdown()

    private fun fetchDropdown() {
        launchRequest(_dropdownState, KEY_DROPDOWN) { repository.getDropdown() }
    }

    fun selectStandard(standard: HwStandard) {
        if (_selectedStandard.value?.id == standard.id) return
        _selectedStandard.value = standard
        _selectedSubject.value = null
        _selectedBookType.value = null
        resetChapters()
    }

    fun selectSubject(subject: HwSubject) {
        if (_selectedSubject.value?.id == subject.id) return
        _selectedSubject.value = subject
        _selectedBookType.value = null
        resetChapters()
    }

    fun selectBookType(bookType: HwBookType) {
        _selectedBookType.value = bookType
        resetChapters()
        maybeFetchChapters()
    }

    fun selectChapter(chapter: HwChapter) {
        _selectedChapter.value = chapter
    }

    private fun resetChapters() {
        _selectedChapter.value = null
        _chapterState.value = UiState.Idle
    }

    private fun maybeFetchChapters() {
        val std = _selectedStandard.value ?: return
        val sub = _selectedSubject.value ?: return
        val bt = _selectedBookType.value ?: return
        launchRequest(_chapterState, KEY_CHAPTERS) { repository.getChapters(std.id, sub.id, bt.id) }
    }

    fun retryChapters() = maybeFetchChapters()

    /** All four selections made — ready to fetch the list. */
    fun canGetReport(): Boolean =
        _selectedStandard.value != null && _selectedSubject.value != null &&
            _selectedBookType.value != null && _selectedChapter.value != null

    private companion object {
        const val KEY_DROPDOWN = "homework_report_dropdown"
        const val KEY_CHAPTERS = "homework_report_chapters"
    }
}
