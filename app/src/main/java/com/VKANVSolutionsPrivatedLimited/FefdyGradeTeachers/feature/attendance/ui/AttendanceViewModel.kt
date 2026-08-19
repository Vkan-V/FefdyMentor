package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.isRetryable
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.data.AttendanceRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.domain.model.AttendanceStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

/**
 * Drives the Attendance screen for a single date.
 *
 *  - Fresh mode (already_submitted = 0): everyone defaults to Present; the teacher edits pills
 *    and taps one bulk "Submit Attendance". On success we reload the same date, which now comes
 *    back already-submitted, flipping the screen into per-row Update mode.
 *  - Already-submitted mode (already_submitted = 1): stored statuses are shown; each row can be
 *    updated on its own. A row shows "Update" while its working status differs from the stored
 *    one, and "Saved" once in sync.
 *
 * The list fetch runs through [launchRequest] so it takes part in the standard retry machinery;
 * the submit/update writes are user actions surfaced via one-shot [events].
 */
@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val repository: AttendanceRepository,
    private val preferences: PreferencesManager,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _selectedDate = MutableLiveData(LocalDate.now())
    val selectedDate: LiveData<LocalDate> = _selectedDate

    private val _screen = MutableLiveData<UiState<AttendanceScreen>>(UiState.Idle)
    val screen: LiveData<UiState<AttendanceScreen>> = _screen

    /** Bulk fresh-submit in flight (drives the bottom button spinner). */
    private val _submitting = MutableLiveData(false)
    val submitting: LiveData<Boolean> = _submitting

    private val _events = MutableLiveData<Event<AttendanceEvent>>()
    val events: LiveData<Event<AttendanceEvent>> = _events

    /** Pull-to-refresh spinner, separate from [screen]'s Loading — see [refreshList]. */
    private val _refreshing = MutableLiveData(false)
    val refreshing: LiveData<Boolean> = _refreshing

    /** "1stStandard · A" from the stored profile, shown under the toolbar. */
    private val _classLabel = MutableLiveData("")
    val classLabel: LiveData<String> = _classLabel

    // --- Working state for the currently loaded date ---
    private var order: List<Int> = emptyList()
    private val names = HashMap<Int, String>()
    private val baseline = HashMap<Int, AttendanceStatus>()
    private val working = HashMap<Int, AttendanceStatus>()
    private var alreadySubmitted = false
    private var updatingId: Int? = null

    init {
        loadClassLabel()
        fetch()
    }

    private fun loadClassLabel() {
        viewModelScope.launch {
            val info = preferences.classInfo()
            _classLabel.value = listOf(info.standardName, info.section)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
        }
    }

    /** Manual retry from the error state — reloads the current date. */
    fun refresh() = fetch()

    /**
     * Pull-to-refresh. Unlike [fetch] (which drives [screen] through Loading and therefore
     * hides the list behind the centered spinner) this keeps the current rows on screen and
     * only swaps them in once the fresh data arrives, so the swipe indicator is the only
     * thing that moves. A failure leaves the existing list untouched and surfaces as a
     * one-shot snackbar instead of the full error state — unless there was nothing on screen
     * yet, in which case it falls back to the normal error state.
     *
     * Still takes part in the same keyed retry mechanism as [fetch] via storePending/
     * clearPending under [KEY_LIST], so a connectivity-restore replay works either way.
     */
    fun refreshList() {
        if (_refreshing.value == true) return
        val date = _selectedDate.value ?: LocalDate.now()
        _refreshing.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { repository.getStudentList(date) }
            _refreshing.value = false

            if (result.isRetryable) {
                storePending(KEY_LIST) { fetch() }
            } else {
                clearPending(KEY_LIST)
            }

            when (result) {
                is NetworkResult.Success -> {
                    seed(result.data)
                    _screen.value = UiState.Success(buildScreen())
                }
                else -> {
                    @Suppress("UNCHECKED_CAST")
                    val mapped = (result as NetworkResult<AttendanceScreen>).toUiState(messageResolver)
                    if (_screen.value is UiState.Success) {
                        val message = (mapped as? UiState.Error)?.message
                        if (!message.isNullOrEmpty()) _events.value = Event(AttendanceEvent.Failure(message))
                    } else {
                        _screen.value = mapped
                    }
                }
            }
        }
    }

    /** Change the viewed date and reload it. */
    fun setDate(date: LocalDate) {
        if (date == _selectedDate.value) return
        _selectedDate.value = date
        fetch()
    }

    private fun fetch() {
        val date = _selectedDate.value ?: LocalDate.now()
        launchRequest(_screen, KEY_LIST) {
            when (val result = repository.getStudentList(date)) {
                is NetworkResult.Success -> {
                    seed(result.data)
                    NetworkResult.Success(buildScreen())
                }
                else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<AttendanceScreen>)
            }
        }
    }

    private fun seed(data: AttendanceData) {
        order = data.students.map { it.id }
        names.clear(); baseline.clear(); working.clear()
        data.students.forEach {
            names[it.id] = it.name
            baseline[it.id] = it.status
            working[it.id] = it.status
        }
        alreadySubmitted = data.alreadySubmitted
        updatingId = null
    }

    private fun buildScreen(): AttendanceScreen {
        val rows = order.map { id ->
            val status = working.getValue(id)
            AttendanceRow(
                id = id,
                name = names[id].orEmpty(),
                status = status,
                submitted = alreadySubmitted,
                saved = alreadySubmitted && status == baseline[id],
                updating = updatingId == id,
            )
        }
        val counts = AttendanceStatus.ordered.associateWith { s -> working.values.count { it == s } }
        return AttendanceScreen(alreadySubmitted, rows, counts)
    }

    private fun emitScreen() {
        if (_screen.value is UiState.Success) _screen.value = UiState.Success(buildScreen())
    }

    /** Change one student's working status (both modes). */
    fun setStatus(studentId: Int, status: AttendanceStatus) {
        if (working[studentId] == status) return
        working[studentId] = status
        emitScreen()
    }

    /** Fresh-mode header action — reset everyone to Present. */
    fun markAllPresent() {
        if (alreadySubmitted) return
        order.forEach { working[it] = AttendanceStatus.PRESENT }
        emitScreen()
    }

    /** Fresh-mode bulk submit for all students. Reloads the date on success. */
    fun submitAll() {
        if (_submitting.value == true || order.isEmpty()) return
        val date = _selectedDate.value ?: return
        val entries = order.map { it to working.getValue(it).code }
        _submitting.value = true
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.submitEntry(date, alreadySubmitted = false, entries = entries)
            }
            _submitting.value = false
            when (val ui = result.toUiState(messageResolver)) {
                is UiState.Success -> {
                    _events.value = Event(AttendanceEvent.SubmitSuccess)
                    fetch() // returns already_submitted = 1 -> switches to per-row Update mode
                }
                is UiState.Error -> _events.value = Event(AttendanceEvent.Failure(ui.message))
                else -> Unit
            }
        }
    }

    /** Already-submitted mode — update a single student's record. */
    fun updateRow(studentId: Int) {
        if (updatingId != null) return // one row at a time
        val date = _selectedDate.value ?: return
        val status = working[studentId] ?: return
        updatingId = studentId
        emitScreen()
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.submitEntry(
                    date = date,
                    alreadySubmitted = true,
                    entries = listOf(studentId to status.code),
                )
            }
            updatingId = null
            when (val ui = result.toUiState(messageResolver)) {
                is UiState.Success -> {
                    baseline[studentId] = status // now in sync -> row shows "Saved"
                    emitScreen()
                    _events.value = Event(AttendanceEvent.RowSaved)
                }
                is UiState.Error -> {
                    emitScreen()
                    _events.value = Event(AttendanceEvent.Failure(ui.message))
                }
                else -> emitScreen()
            }
        }
    }

    private companion object {
        const val KEY_LIST = "attendance_student_list"
    }
}
