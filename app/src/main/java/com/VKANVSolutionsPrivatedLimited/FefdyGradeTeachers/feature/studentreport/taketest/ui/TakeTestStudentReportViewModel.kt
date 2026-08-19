package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.ui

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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.TakeTestReportRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportStudent
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.StudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.SubChapterStatusReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Take Test Report — one student's mastery level per subchapter. Two chained calls:
 * `report/studentlist` on entry, then `testReport/subChapter` for whichever student is
 * selected — the FIRST one automatically, so the screen never sits empty waiting for a
 * choice. Same shape as the Chapter Wise Report's Student Report screen.
 *
 * The student list deliberately does NOT go through launchRequest: that chaining (success →
 * pick first → fetch the report) has to happen inside the same coroutine. It still takes part
 * in the same keyed retry mechanism via storePending/clearPending.
 */
@HiltViewModel
class TakeTestStudentReportViewModel @Inject constructor(
    private val repository: TakeTestReportRepository,
    savedStateHandle: SavedStateHandle,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val standardId: Int =
        savedStateHandle.get<Int>(TakeTestStudentReportActivity.EXTRA_STANDARD_ID) ?: 0
    private val subjectId: Int =
        savedStateHandle.get<Int>(TakeTestStudentReportActivity.EXTRA_SUBJECT_ID) ?: 0
    private val chapterId: Int =
        savedStateHandle.get<Int>(TakeTestStudentReportActivity.EXTRA_CHAPTER_ID) ?: 0
    private val bookTypeId: Int =
        savedStateHandle.get<Int>(TakeTestStudentReportActivity.EXTRA_BOOK_TYPE_ID) ?: 0

    private val _studentsState = MutableLiveData<UiState<StudentListData>>(UiState.Idle)
    val studentsState: LiveData<UiState<StudentListData>> = _studentsState

    private val _selectedStudent = MutableLiveData<ReportStudent?>(null)
    val selectedStudent: LiveData<ReportStudent?> = _selectedStudent

    private val _reportState = MutableLiveData<UiState<List<SubChapterStatusReport>>>(UiState.Idle)
    val reportState: LiveData<UiState<List<SubChapterStatusReport>>> = _reportState

    /** Pull-to-refresh spinner, separate from [studentsState]'s Loading — see [refreshList]. */
    private val _refreshing = MutableLiveData(false)
    val refreshing: LiveData<Boolean> = _refreshing

    init {
        loadStudents()
    }

    fun loadStudents() {
        if (_studentsState.value is UiState.Loading) return
        _studentsState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.getStudentList(standardId, subjectId, chapterId)
            }
            if (result.isRetryable) {
                storePending(KEY_STUDENTS) { loadStudents() }
            } else {
                clearPending(KEY_STUDENTS)
            }
            _studentsState.value = result.toUiState(messageResolver)

            if (result is NetworkResult.Success) {
                result.data.students.firstOrNull()?.let { selectStudent(it) }
            }
        }
    }

    /**
     * Pull-to-refresh. Unlike [loadStudents] this keeps the header, picker and subchapter
     * rows on screen instead of hiding them behind the full-screen spinner. Reloads the
     * student list; if the currently selected student is still present their subchapter
     * report is re-fetched too (via the existing per-student loader, which already shows an
     * inline spinner in the card rather than blanking the screen), otherwise it falls back
     * to auto-selecting the first student, same as the initial load. A failure with
     * something already on screen just stops the spinner and leaves the content untouched;
     * still takes part in the same keyed retry mechanism via storePending/clearPending
     * under [KEY_STUDENTS].
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.getStudentList(standardId, subjectId, chapterId)
            }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(KEY_STUDENTS) { loadStudents() }
            } else {
                clearPending(KEY_STUDENTS)
            }

            when (result) {
                is NetworkResult.Success -> {
                    _studentsState.value = UiState.Success(result.data)
                    val current = _selectedStudent.value
                    val stillPresent = current?.let { sel -> result.data.students.firstOrNull { it.id == sel.id } }
                    if (stillPresent != null) {
                        _selectedStudent.value = stillPresent
                        fetchReport(stillPresent.id)
                    } else {
                        result.data.students.firstOrNull()?.let { selectStudent(it) }
                    }
                }
                else -> if (_studentsState.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _studentsState.value = (result as NetworkResult<StudentListData>).toUiState(messageResolver)
                }
            }
        }
    }

    /** Selecting a student swaps the list below; re-picking the same one is a no-op. */
    fun selectStudent(student: ReportStudent) {
        if (_selectedStudent.value?.id == student.id) return
        _selectedStudent.value = student
        fetchReport(student.id)
    }

    fun retryReport() {
        _selectedStudent.value?.let { fetchReport(it.id) }
    }

    private fun fetchReport(studentId: Int) {
        // Keyed per student, so switching students never clobbers another's pending retry.
        launchRequest(_reportState, "take_test_subchapter_report:$studentId") {
            repository.getSubChapterStatus(studentId, chapterId, bookTypeId)
        }
    }

    fun students(): List<ReportStudent> =
        (_studentsState.value as? UiState.Success)?.data?.students.orEmpty()

    private companion object {
        const val KEY_STUDENTS = "take_test_report_student_list"
    }
}
