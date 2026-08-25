package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.isRetryable
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.SendNotificationRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryFilter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

/** One entry in the month dropdown: the 1-12 value the API expects, plus its display label. */
data class HistoryMonth(val value: Int, val label: String)

/**
 * Notification History — the list of everything this teacher has sent, newest first, with
 * per-notification read receipts. The month dropdown is generated on-device (Jan-Dec, no
 * server round trip); the selected month's number (1-12) is the only month param sent.
 */
@HiltViewModel
class NotificationHistoryViewModel @Inject constructor(
    private val repository: SendNotificationRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    val months: List<HistoryMonth> = (1..12).map { value ->
        HistoryMonth(value, Month.of(value).getDisplayName(TextStyle.FULL, Locale.ENGLISH))
    }

    private val _selectedMonth = MutableLiveData(defaultMonth())
    val selectedMonth: LiveData<HistoryMonth> = _selectedMonth

    private val _state = MutableLiveData<UiState<List<NotificationHistoryItem>>>(UiState.Idle)
    val state: LiveData<UiState<List<NotificationHistoryItem>>> = _state

    private val _selectedFilter = MutableLiveData(NotificationHistoryFilter.ALL)
    val selectedFilter: LiveData<NotificationHistoryFilter> = _selectedFilter

    /** Pull-to-refresh spinner, separate from [state]'s Loading — see [refreshList]. */
    private val _refreshing = MutableLiveData(false)
    val refreshing: LiveData<Boolean> = _refreshing

    init {
        fetch()
    }

    /** Force refresh — used after a notification is sent, and by manual retry. */
    fun refresh() = fetch()

    /**
     * Pull-to-refresh. Unlike [refresh] this keeps the current rows on screen instead of
     * hiding them behind the full-screen spinner, and only swaps them in on success.
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        val month = _selectedMonth.value?.value ?: return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { repository.getHistory(month) }
            _refreshing.value = false

            val key = KEY_HISTORY + month
            if (result.isRetryable) storePending(key) { fetch() } else clearPending(key)

            when (result) {
                is NetworkResult.Success -> _state.value = UiState.Success(result.data)
                else -> if (_state.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _state.value = (result as NetworkResult<List<NotificationHistoryItem>>).toUiState(messageResolver)
                }
            }
        }
    }

    fun setMonth(month: HistoryMonth) {
        if (_selectedMonth.value?.value == month.value) return
        _selectedMonth.value = month
        fetch()
    }

    fun setFilter(filter: NotificationHistoryFilter) {
        if (_selectedFilter.value != filter) _selectedFilter.value = filter
    }

    fun currentItems(): List<NotificationHistoryItem> = (_state.value as? UiState.Success)?.data.orEmpty()

    private fun fetch() {
        val month = _selectedMonth.value?.value ?: return
        launchRequest(_state, KEY_HISTORY + month) { repository.getHistory(month) }
    }

    private fun defaultMonth(): HistoryMonth {
        val current = LocalDate.now().monthValue
        return months.first { it.value == current }
    }

    private companion object {
        const val KEY_HISTORY = "notification_history:"
    }
}
