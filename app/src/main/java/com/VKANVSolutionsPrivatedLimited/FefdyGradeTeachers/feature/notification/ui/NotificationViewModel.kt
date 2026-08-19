package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.ui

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
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.data.NotificationRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.domain.model.NotificationItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val repository: NotificationRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _state = MutableLiveData<UiState<List<NotificationItem>>>(UiState.Idle)
    val state: LiveData<UiState<List<NotificationItem>>> = _state

    /** Pull-to-refresh spinner, separate from [state]'s Loading — see [refreshList]. */
    private val _refreshing = MutableLiveData(false)
    val refreshing: LiveData<Boolean> = _refreshing

    init {
        load()
    }

    /** Loads once; retained across rotation (ViewModel survives). */
    fun load() {
        if (_state.value is UiState.Success) return
        fetch()
    }

    /** Manual retry from the error state — always re-fetches. */
    fun reload() {
        fetch()
    }

    /**
     * Pull-to-refresh. Unlike [reload] this keeps the current list on screen instead of
     * hiding it behind the full-screen spinner, and only swaps it in on success. A failure
     * with something already on screen just stops the spinner and leaves the list
     * untouched; still takes part in the same keyed retry mechanism via storePending/
     * clearPending under [KEY_NOTIFICATIONS].
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { repository.getNotifications() }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(KEY_NOTIFICATIONS) { fetch() }
            } else {
                clearPending(KEY_NOTIFICATIONS)
            }

            when (result) {
                is NetworkResult.Success -> _state.value = UiState.Success(result.data)
                else -> if (_state.value !is UiState.Success) {
                    @Suppress("UNCHECKED_CAST")
                    _state.value = (result as NetworkResult<List<NotificationItem>>).toUiState(messageResolver)
                }
            }
        }
    }

    private fun fetch() {
        launchRequest(_state, KEY_NOTIFICATIONS) { repository.getNotifications() }
    }

    private companion object {
        const val KEY_NOTIFICATIONS = "notifications"
    }
}
