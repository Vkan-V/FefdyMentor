package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.isRetryable
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

/**
 * Base for every ViewModel. Centralises the Loading -> IO -> map -> UiState pipeline and
 * the retry machinery.
 *
 * Retry model (locked):
 *  - Each distinct call is keyed. On a retryable failure the request closure is stored in
 *    [pendingRetries] under its own key, so different calls never clobber each other's
 *    retry (no single pendingRetryCall slot).
 *  - [retryPending] replays and clears the map. It is the ONLY retry entry point: both the
 *    manual retry button and the connectivity-restore edge call it.
 */
abstract class BaseViewModel(
    private val resolver: ErrorMessageResolver,
    private val ioDispatcher: CoroutineDispatcher,
) : ViewModel() {

    /** key -> replayable request. Concurrent because retry may re-add while iterating. */
    private val pendingRetries = ConcurrentHashMap<String, suspend () -> Unit>()

    /**
     * Runs [request], driving [state] through Loading and a terminal state.
     *
     * @param state per-call LiveData holding this request's [UiState].
     * @param key   stable, unique id for this call (e.g. "login", "profile:42"). Used as
     *              the pending-map key so retries are per-call.
     * @param request repository call returning a [NetworkResult].
     */
    protected fun <T> launchRequest(
        state: MutableLiveData<UiState<T>>,
        key: String,
        request: suspend () -> NetworkResult<T>,
    ) {
        state.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { request() }
            if (result.isRetryable) {
                // Store this exact call so retryPending() can replay it. Replaces only
                // its own key.
                pendingRetries[key] = { launchRequest(state, key, request) }
            } else {
                // Success or a terminal (non-retryable) error clears any prior pending.
                pendingRetries.remove(key)
            }
            state.value = result.toUiState(resolver)
        }
    }

    /**
     * Replays every pending (retryable) request, then clears the map. Safe to call when
     * empty (no-op). Called by the retry button and by the connectivity false->true edge.
     */
    fun retryPending() {
        if (pendingRetries.isEmpty()) return
        val toReplay = pendingRetries.values.toList()
        pendingRetries.clear()
        viewModelScope.launch {
            toReplay.forEach { it.invoke() }
        }
    }

    /**
     * For bespoke flows (e.g. login, which intercepts 401 before mapping) that cannot use
     * [launchRequest] directly but must still take part in the SAME single [retryPending]
     * mechanism. Stores a replayable request under its own [key] — no separate retry slot.
     */
    protected fun storePending(key: String, block: suspend () -> Unit) {
        pendingRetries[key] = block
    }

    /** Clears a single pending entry (call on success or terminal, non-retryable error). */
    protected fun clearPending(key: String) {
        pendingRetries.remove(key)
    }

    protected val messageResolver: ErrorMessageResolver get() = resolver
}
