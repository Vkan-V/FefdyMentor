package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.LeaveRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class NewLeaveViewModel @Inject constructor(
    private val repository: LeaveRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _type = MutableLiveData(LeaveType.FULL_DAY)
    val type: LiveData<LeaveType> = _type

    private val _fromDate = MutableLiveData<LocalDate?>(null)
    val fromDate: LiveData<LocalDate?> = _fromDate

    private val _toDate = MutableLiveData<LocalDate?>(null)
    val toDate: LiveData<LocalDate?> = _toDate

    private val _reason = MutableLiveData("")

    private val _sendState = MutableLiveData<UiState<Unit>>(UiState.Idle)
    val sendState: LiveData<UiState<Unit>> = _sendState

    val isValid = MediatorLiveData<Boolean>().apply {
        val recompute = { value = computeValid() }
        addSource(_type) { recompute() }
        addSource(_fromDate) { recompute() }
        addSource(_toDate) { recompute() }
        addSource(_reason) { recompute() }
        addSource(_sendState) { recompute() }
        value = computeValid()
    }

    fun setType(type: LeaveType) {
        _type.value = type
        // Non-full-day is single day: mirror To onto From.
        if (!type.needsToDate) _toDate.value = _fromDate.value
    }

    fun setFromDate(date: LocalDate) {
        _fromDate.value = date
        if (_type.value?.needsToDate != true) _toDate.value = date
    }

    fun setToDate(date: LocalDate) {
        _toDate.value = date
    }

    fun setReason(reason: String) {
        if (_reason.value != reason) _reason.value = reason
    }

    fun submit() {
        if (!computeValid()) return
        val type = _type.value ?: return
        val from = _fromDate.value ?: return
        // Non-full-day sends the same date in To.
        val to = if (type.needsToDate) (_toDate.value ?: from) else from

        _sendState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.sendRequest(
                    leaveType = type.apiValue,
                    fromDate = from.format(SEND_FORMAT),
                    toDate = to.format(SEND_FORMAT),
                    reason = _reason.value.orEmpty().trim(),
                )
            }
            _sendState.value = result.toUiState(messageResolver)
        }
    }

    fun onSendHandled() {
        if (_sendState.value !is UiState.Idle && _sendState.value !is UiState.Loading) {
            _sendState.value = UiState.Idle
        }
    }

    private fun computeValid(): Boolean {
        val type = _type.value ?: return false
        val hasFrom = _fromDate.value != null
        val hasTo = if (type.needsToDate) _toDate.value != null else true
        val hasReason = !_reason.value.isNullOrBlank()
        val notSending = _sendState.value !is UiState.Loading
        return hasFrom && hasTo && hasReason && notSending
    }

    private companion object {
        val SEND_FORMAT: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.ENGLISH)
    }
}
