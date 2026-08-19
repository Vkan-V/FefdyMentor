package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.ChapterReportRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportBookType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportSubject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Chapter Wise Report filter form. `report/dropdown` is fetched on entry and drives the
 * Class → Subject → Book Type cascade locally (subjects are nested under the standard,
 * book types under the subject — no extra calls). Choosing a book type completes the
 * triple that `getChapterlist` needs, so chapters are fetched at that moment.
 *
 * All four fields are mandatory; [canSearch] gates the Search button rather than validating
 * after the fact, since each field is only openable once the previous one is chosen.
 */
@HiltViewModel
class ChapterReportViewModel @Inject constructor(
    private val repository: ChapterReportRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _dropdownState = MutableLiveData<UiState<List<ReportStandard>>>(UiState.Idle)
    val dropdownState: LiveData<UiState<List<ReportStandard>>> = _dropdownState

    private val _selectedStandard = MutableLiveData<ReportStandard?>(null)
    val selectedStandard: LiveData<ReportStandard?> = _selectedStandard

    private val _selectedSubject = MutableLiveData<ReportSubject?>(null)
    val selectedSubject: LiveData<ReportSubject?> = _selectedSubject

    private val _selectedBookType = MutableLiveData<ReportBookType?>(null)
    val selectedBookType: LiveData<ReportBookType?> = _selectedBookType

    private val _chapterState = MutableLiveData<UiState<List<ReportChapter>>>(UiState.Idle)
    val chapterState: LiveData<UiState<List<ReportChapter>>> = _chapterState

    private val _selectedChapter = MutableLiveData<ReportChapter?>(null)
    val selectedChapter: LiveData<ReportChapter?> = _selectedChapter

    /** True only when all four filters are chosen — drives the Search button's enabled state. */
    val canSearch = MediatorLiveData<Boolean>().apply {
        val recompute = {
            value = _selectedStandard.value != null &&
                _selectedSubject.value != null &&
                _selectedBookType.value != null &&
                _selectedChapter.value != null
        }
        addSource(_selectedStandard) { recompute() }
        addSource(_selectedSubject) { recompute() }
        addSource(_selectedBookType) { recompute() }
        addSource(_selectedChapter) { recompute() }
        value = false
    }

    init {
        loadDropdown()
    }

    /** Called on entry; a no-op once the dropdown is already loaded (e.g. after rotation). */
    fun loadDropdown() {
        if (_dropdownState.value is UiState.Success) return
        fetchDropdown()
    }

    fun reloadDropdown() = fetchDropdown()

    private fun fetchDropdown() {
        launchRequest(_dropdownState, KEY_DROPDOWN) { repository.getDropdown() }
    }

    // ---------------------------------------------------------------- cascade

    /** Picking a class invalidates everything downstream — subject, book type and chapter. */
    fun selectStandard(standard: ReportStandard) {
        if (_selectedStandard.value?.id == standard.id) return
        _selectedStandard.value = standard
        _selectedSubject.value = null
        _selectedBookType.value = null
        resetChapters()
    }

    fun selectSubject(subject: ReportSubject) {
        if (_selectedSubject.value?.id == subject.id) return
        _selectedSubject.value = subject
        _selectedBookType.value = null
        resetChapters()
    }

    /** Completes the (standard, subject, book type) triple, so the chapter list is fetched. */
    fun selectBookType(bookType: ReportBookType) {
        if (_selectedBookType.value?.id == bookType.id) return
        _selectedBookType.value = bookType
        resetChapters()
        fetchChapters()
    }

    fun selectChapter(chapter: ReportChapter) {
        _selectedChapter.value = chapter
    }

    private fun resetChapters() {
        _selectedChapter.value = null
        _chapterState.value = UiState.Idle
    }

    private fun fetchChapters() {
        val std = _selectedStandard.value ?: return
        val sub = _selectedSubject.value ?: return
        val bt = _selectedBookType.value ?: return
        launchRequest(_chapterState, KEY_CHAPTERS) {
            repository.getChapters(std.id, sub.id, bt.id)
        }
    }

    /** Manual retry for the chapter list (snackbar action). */
    fun retryChapters() = fetchChapters()

    private companion object {
        const val KEY_DROPDOWN = "chapter_report_dropdown"
        const val KEY_CHAPTERS = "chapter_report_chapters"
    }
}
