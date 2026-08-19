package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.data.SendNotificationRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.RecipientMode
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.SendStandard
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Derived UI state for the recipient summary + Send button. */
data class SendFormUi(
    val recipientCount: Int,
    val canSend: Boolean,
    val hasRecipients: Boolean,
    val hasMessage: Boolean,
)

@HiltViewModel
class SendNotificationViewModel @Inject constructor(
    private val repository: SendNotificationRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _dropdownState = MutableLiveData<UiState<List<SendStandard>>>(UiState.Idle)
    val dropdownState: LiveData<UiState<List<SendStandard>>> = _dropdownState

    private val _selectedStandard = MutableLiveData<SendStandard?>(null)
    val selectedStandard: LiveData<SendStandard?> = _selectedStandard

    private val _recipientMode = MutableLiveData(RecipientMode.ALL)
    val recipientMode: LiveData<RecipientMode> = _recipientMode

    private val _selectedStudentIds = MutableLiveData<Set<Int>>(emptySet())
    val selectedStudentIds: LiveData<Set<Int>> = _selectedStudentIds



    private val _imageUri = MutableLiveData<Uri?>(null)
    val imageUri: LiveData<Uri?> = _imageUri

    private val _title = MutableLiveData("")
    private val _message = MutableLiveData("")

    private val _sendState = MutableLiveData<UiState<Unit>>(UiState.Idle)
    val sendState: LiveData<UiState<Unit>> = _sendState

    /** Combined form state for the bottom bar + Send enablement. */
    val formUi = MediatorLiveData<SendFormUi>().apply {
        val recompute = { value = computeFormUi() }
        addSource(_selectedStandard) { recompute() }
        addSource(_recipientMode) { recompute() }
        addSource(_selectedStudentIds) { recompute() }
        addSource(_title) { recompute() }
        addSource(_message) { recompute() }
        addSource(_sendState) { recompute() }
        value = computeFormUi()
    }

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

    // ---- recipients ----

    fun selectStandard(standard: SendStandard) {
        _selectedStandard.value = standard
        _recipientMode.value = RecipientMode.ALL
        _selectedStudentIds.value = emptySet()
    }

    fun setRecipientMode(mode: RecipientMode) {
        _recipientMode.value = mode
    }

    fun setSelectedStudents(ids: Set<Int>) {
        _selectedStudentIds.value = ids
        _recipientMode.value = RecipientMode.CUSTOM
    }

    // ---- message + attachment ----

    fun setTitle(title: String) {
        if (_title.value != title) _title.value = title
    }

    fun setMessage(message: String) {
        if (_message.value != message) _message.value = message
    }

    fun setImage(uri: Uri?) {
        _imageUri.value = uri
    }

    fun clearImage() {
        _imageUri.value = null
    }

    // ---- send ----

    fun send() {
        val standard = _selectedStandard.value ?: return
        val ui = computeFormUi()
        if (!ui.canSend) return

        val mode = effectiveMode(standard)
        val studentIds = if (mode == RecipientMode.ALL) {
            emptyList()
        } else {
            _selectedStudentIds.value.orEmpty().toList()
        }

        _sendState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.sendNotification(
                    standardId = standard.id,
                    mode = mode,
                    studentIds = studentIds,
                    title = _title.value.orEmpty().trim(),
                    message = _message.value.orEmpty().trim(),
                    imageUri = _imageUri.value,
                )
            }
            _sendState.value = result.toUiState(messageResolver)
        }
    }

    /**
     * The mode actually sent as `type`. [RecipientMode.CUSTOM] collapses to
     * [RecipientMode.ALL] when every student of the class has been ticked by hand, so the
     * server gets type 0 + "[]" instead of an explicit list that means the same thing.
     * Compared by id set (not size) so a stale selection can never fake a full class.
     */
    private fun effectiveMode(standard: SendStandard): RecipientMode {
        if (_recipientMode.value == RecipientMode.ALL) return RecipientMode.ALL
        if (standard.students.isEmpty()) return RecipientMode.CUSTOM
        val selected = _selectedStudentIds.value.orEmpty()
        val everyone = standard.students.map { it.id }.toSet()
        return if (selected.containsAll(everyone)) RecipientMode.ALL else RecipientMode.CUSTOM
    }

    /** Clears the whole form after a successful send (classes stay loaded). */
    fun resetForm() {
        _selectedStandard.value = null
        _recipientMode.value = RecipientMode.ALL
        _selectedStudentIds.value = emptySet()
        _title.value = ""
        _message.value = ""
        _imageUri.value = null
    }

    fun onSendHandled() {
        if (_sendState.value !is UiState.Idle && _sendState.value !is UiState.Loading) {
            _sendState.value = UiState.Idle
        }
    }

    fun recipientCount(): Int = computeFormUi().recipientCount

    private fun computeFormUi(): SendFormUi {
        val standard = _selectedStandard.value
        val count = when {
            standard == null -> 0
            _recipientMode.value == RecipientMode.ALL -> standard.students.size
            else -> _selectedStudentIds.value.orEmpty().size
        }
        val hasRecipients = standard != null && count > 0
        val hasMessage = !_title.value.isNullOrBlank() && !_message.value.isNullOrBlank()
        val notSending = _sendState.value !is UiState.Loading
        return SendFormUi(
            recipientCount = count,
            canSend = hasRecipients && hasMessage && notSending,
            hasRecipients = hasRecipients,
            hasMessage = hasMessage,
        )
    }

    private companion object {
        const val KEY_DROPDOWN = "notification_dropdown"
    }
}
