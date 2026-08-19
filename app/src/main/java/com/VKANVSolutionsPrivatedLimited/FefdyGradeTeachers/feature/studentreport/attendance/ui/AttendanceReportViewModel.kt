package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.AttendanceReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

/**
 * Filter screen for the attendance report. Batch + class come from the stored profile; the
 * month list runs June→May (academic year) and defaults to the current month. "Get PDF" hits
 * type=1 here; "View Details" (type=0) is handled by the details screen.
 */
@HiltViewModel
class AttendanceReportViewModel @Inject constructor(
    private val repository: AttendanceReportRepository,
    private val preferences: PreferencesManager,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    val months: List<String> = listOf(
        "June", "July", "August", "September", "October", "November",
        "December", "January", "February", "March", "April", "May",
    )

    private val _batchName = MutableLiveData("")
    val batchName: LiveData<String> = _batchName

    private val _className = MutableLiveData("")
    val className: LiveData<String> = _className

    private val _selectedMonth = MutableLiveData(defaultMonth())
    val selectedMonth: LiveData<String> = _selectedMonth

    private val _pdfState = MutableLiveData<UiState<String>>(UiState.Idle)
    val pdfState: LiveData<UiState<String>> = _pdfState

    init {
        viewModelScope.launch {
            val info = preferences.classInfo()
            _batchName.value = info.batchName
            _className.value = info.standardName
        }
    }

    fun setMonth(month: String) {
        if (month in months && _selectedMonth.value != month) _selectedMonth.value = month
    }

    fun getPdf() {
        val month = _selectedMonth.value ?: return
        launchRequest(_pdfState, KEY_PDF) { repository.getPdfUrl(month) }
    }

    fun onPdfHandled() {
        if (_pdfState.value !is UiState.Idle && _pdfState.value !is UiState.Loading) {
            _pdfState.value = UiState.Idle
        }
    }

    private fun defaultMonth(): String {
        val current = LocalDate.now().month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        return if (current in months) current else months.first()
    }

    private companion object {
        const val KEY_PDF = "attendance_report_pdf"
    }
}
