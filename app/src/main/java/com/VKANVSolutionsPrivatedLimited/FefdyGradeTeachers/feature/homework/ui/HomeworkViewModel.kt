package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.ui

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.HomeworkRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwBookType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwSubject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

/**
 * Homework assignment form. Standard → Subject → Book type cascade from a single dropdown call;
 * once all three are chosen the chapter list is fetched. Everything except the image and the
 * mandatory toggle is required; Assign validates and shows an inline banner for the first gap.
 */
@HiltViewModel
class HomeworkViewModel @Inject constructor(
    private val repository: HomeworkRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _dropdownState = MutableLiveData<UiState<List<HwStandard>>>(UiState.Idle)
    val dropdownState: LiveData<UiState<List<HwStandard>>> = _dropdownState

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

    private val _imageUri = MutableLiveData<Uri?>(null)
    val imageUri: LiveData<Uri?> = _imageUri

    private val _description = MutableLiveData("")
    val description: LiveData<String> = _description

    private val _submissionDate = MutableLiveData<LocalDate?>(null)
    val submissionDate: LiveData<LocalDate?> = _submissionDate

    private val _mandatory = MutableLiveData(false)
    val mandatory: LiveData<Boolean> = _mandatory

    private val _validation = MutableLiveData<HomeworkValidation?>(null)
    val validation: LiveData<HomeworkValidation?> = _validation

    private val _submitState = MutableLiveData<UiState<Unit>>(UiState.Idle)
    val submitState: LiveData<UiState<Unit>> = _submitState

    init {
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

    // ---- cascading selection ----

    fun selectStandard(standard: HwStandard) {
        if (_selectedStandard.value?.id == standard.id) return
        _selectedStandard.value = standard
        _selectedSubject.value = null
        _selectedBookType.value = null
        resetChapters()
        clearValidation()
    }

    fun selectSubject(subject: HwSubject) {
        if (_selectedSubject.value?.id == subject.id) return
        _selectedSubject.value = subject
        _selectedBookType.value = null
        resetChapters()
        clearValidation()
    }

    fun selectBookType(bookType: HwBookType) {
        _selectedBookType.value = bookType
        resetChapters()
        clearValidation()
        maybeFetchChapters()
    }

    fun selectChapter(chapter: HwChapter) {
        _selectedChapter.value = chapter
        clearValidation()
    }

    private fun resetChapters() {
        _selectedChapter.value = null
        _chapterState.value = UiState.Idle
    }

    private fun maybeFetchChapters() {
        val std = _selectedStandard.value ?: return
        val sub = _selectedSubject.value ?: return
        val bt = _selectedBookType.value ?: return
        launchRequest(_chapterState, KEY_CHAPTERS) {
            repository.getChapters(std.id, sub.id, bt.id)
        }
    }

    /** Manual retry for the chapter list (e.g. from a snackbar action). */
    fun retryChapters() = maybeFetchChapters()

    // ---- other fields ----

    fun setImage(uri: Uri?) { _imageUri.value = uri }
    fun clearImage() { _imageUri.value = null }

    fun setDescription(text: String) {
        if (_description.value != text) _description.value = text
        if (text.isNotBlank()) clearValidation()
    }

    fun setSubmissionDate(date: LocalDate) {
        _submissionDate.value = date
        clearValidation()
    }

    fun setMandatory(value: Boolean) { _mandatory.value = value }

    private fun clearValidation() {
        if (_validation.value != null) _validation.value = null
    }

    // ---- assign ----

    fun assign() {
        if (_submitState.value is UiState.Loading) return

        val missing = buildList {
            if (_selectedStandard.value == null) add(HomeworkField.STANDARD)
            if (_selectedSubject.value == null) add(HomeworkField.SUBJECT)
            if (_selectedBookType.value == null) add(HomeworkField.BOOK_TYPE)
            if (_selectedChapter.value == null) add(HomeworkField.CHAPTER)
            if (_submissionDate.value == null) add(HomeworkField.DATE)
            if (_description.value.isNullOrBlank()) add(HomeworkField.MESSAGE)
        }
        if (missing.isNotEmpty()) {
            _validation.value = HomeworkValidation(invalid = missing.toSet(), primary = missing.first())
            return
        }

        val standard = _selectedStandard.value ?: return
        val subject = _selectedSubject.value ?: return
        val bookType = _selectedBookType.value ?: return
        val chapter = _selectedChapter.value ?: return
        val date = _submissionDate.value ?: return

        _validation.value = null
        _submitState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.submitHomework(
                    standardId = standard.id,
                    subjectId = subject.id,
                    bookTypeId = bookType.id,
                    chapterId = chapter.id,
                    description = _description.value.orEmpty().trim(),
                    submissionDate = date,
                    isMandatory = _mandatory.value == true,
                    imageUri = _imageUri.value,
                )
            }
            _submitState.value = result.toUiState(messageResolver)
        }
    }

    /** Clears the form after a successful assign (the loaded dropdown is kept). */
    fun resetForm() {
        _selectedStandard.value = null
        _selectedSubject.value = null
        _selectedBookType.value = null
        resetChapters()
        _imageUri.value = null
        _description.value = ""
        _submissionDate.value = null
        _mandatory.value = false
        _validation.value = null
    }

    fun onSubmitHandled() {
        if (_submitState.value !is UiState.Idle && _submitState.value !is UiState.Loading) {
            _submitState.value = UiState.Idle
        }
    }

    private companion object {
        const val KEY_DROPDOWN = "homework_dropdown"
        const val KEY_CHAPTERS = "homework_chapters"
    }
}
