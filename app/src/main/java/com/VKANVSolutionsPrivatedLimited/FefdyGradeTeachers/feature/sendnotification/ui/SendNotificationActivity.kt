package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showErrorSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivitySendNotificationBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.BottomSheetClassPickerBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.BottomSheetStudentPickerBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.RecipientMode
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.SendStandard
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SendNotificationActivity : BaseActivity<ActivitySendNotificationBinding>() {

    private val viewModel: SendNotificationViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private var standards: List<SendStandard> = emptyList()
    private var latestForm: SendFormUi? = null
    private var isSending = false

    private val pickFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.setImage(uri)
        }
    }

    override fun inflateBinding(): ActivitySendNotificationBinding =
        ActivitySendNotificationBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        binding.ivBack.setOnClickListener { finish() }
        binding.classCard.setOnClickListener { onClassCardClick() }
        binding.rowAll.setOnClickListener { viewModel.setRecipientMode(RecipientMode.ALL) }
        binding.rowCustomize.setOnClickListener { openStudentPicker() }
        binding.tvEditSelection.setOnClickListener { openStudentPicker() }
        binding.attachCard.setOnClickListener { pickFile.launch(FILE_TYPES) }
        binding.ivRemoveAttachment.setOnClickListener { viewModel.clearImage() }
        binding.btnSend.setOnClickListener { viewModel.send() }

        binding.etTitle.doAfterTextChanged { viewModel.setTitle(it?.toString().orEmpty()) }
        binding.etMessage.doAfterTextChanged {
            viewModel.setMessage(it?.toString().orEmpty())
            binding.tvMessageCounter.text = getString(R.string.send_count_format, it?.length ?: 0, MESSAGE_MAX)
        }
        binding.tvMessageCounter.text = getString(R.string.send_count_format, 0, MESSAGE_MAX)

        observe()
    }

    private fun observe() {
        viewModel.dropdownState.observe(this) { onDropdownState(it) }
        viewModel.selectedStandard.observe(this) { renderRecipients() }
        viewModel.recipientMode.observe(this) { renderRecipients() }
        viewModel.selectedStudentIds.observe(this) { renderRecipients() }
        viewModel.imageUri.observe(this) { renderAttachment(it) }
        viewModel.formUi.observe(this) { onFormUi(it) }
        viewModel.sendState.observe(this) { onSendState(it) }
    }

    // ---- dropdown ----

    private fun onDropdownState(state: UiState<List<SendStandard>>) {
        when (state) {
            is UiState.Success -> {
                standards = state.data
                if (viewModel.selectedStandard.value == null) {
                    binding.tvClassValue.text = getString(R.string.send_class_hint)
                    binding.tvClassValue.setTextColor(color(R.color.send_hint))
                }
            }
            is UiState.Error -> {
                binding.sendRoot.showErrorSnackbar(errorStateHelper.display(state)) { viewModel.reloadDropdown() }
            }
            else -> Unit
        }
    }

    private fun onClassCardClick() {
        when {
            standards.isNotEmpty() -> openClassPicker()
            viewModel.dropdownState.value is UiState.Error -> viewModel.reloadDropdown()
            else -> Unit // still loading
        }
    }

    // ---- recipients rendering ----

    private fun renderRecipients() {
        val standard = viewModel.selectedStandard.value
        if (standard == null) {
            binding.tvClassValue.text = getString(R.string.send_class_hint)
            binding.tvClassValue.setTextColor(color(R.color.send_hint))
            binding.emptyStudentsCard.isVisible = true
            binding.recipientSelector.isVisible = false
            binding.tvEditSelection.isVisible = false
            binding.tvSelectedCount.isVisible = false
            return
        }

        binding.tvClassValue.text = standard.name
        binding.tvClassValue.setTextColor(color(R.color.send_text))
        binding.emptyStudentsCard.isVisible = false
        binding.recipientSelector.isVisible = true
        binding.tvEditSelection.isVisible = true

        val total = standard.students.size
        val customCount = viewModel.selectedStudentIds.value.orEmpty().size
        val isAll = viewModel.recipientMode.value == RecipientMode.ALL

        binding.ivAllIndicator.setImageResource(
            if (isAll) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked,
        )
        binding.ivCustomizeIndicator.setImageResource(
            if (!isAll) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked,
        )
        binding.tvAllCount.text = getString(R.string.send_count_format, total, total)
        binding.tvCustomizeCount.text = getString(R.string.send_count_format, customCount, total)

        val count = if (isAll) total else customCount
        binding.tvSelectedCount.isVisible = true
        binding.tvSelectedCount.text = getString(R.string.send_recipients_selected, count)
    }

    // ---- attachment ----

    private fun renderAttachment(uri: Uri?) {
        if (uri == null) {
            binding.attachCard.isVisible = true
            binding.attachedCard.isVisible = false
            return
        }
        binding.attachCard.isVisible = false
        binding.attachedCard.isVisible = true
        val (name, size) = queryNameSize(uri)
        binding.tvAttachedName.text = name
        binding.tvAttachedSize.text = size
    }

    // ---- form / send ----

    private fun onFormUi(form: SendFormUi) {
        latestForm = form
        when {
            !form.hasRecipients -> {
                binding.tvStatusPrimary.setText(R.string.send_no_recipients)
                binding.tvStatusSecondary.setText(R.string.send_select_students)
            }
            !form.hasMessage -> {
                binding.tvStatusPrimary.text = getString(R.string.send_recipients_count, form.recipientCount)
                binding.tvStatusSecondary.setText(R.string.send_add_message)
            }
            else -> {
                binding.tvStatusPrimary.text = getString(R.string.send_recipients_count, form.recipientCount)
                binding.tvStatusSecondary.setText(R.string.send_ready)
            }
        }
        if (!isSending) binding.btnSend.isEnabled = form.canSend
    }

    private fun onSendState(state: UiState<Unit>) {
        when (state) {
            is UiState.Loading -> setSending(true)
            is UiState.Success -> {
                // Notification History (which launched us) refreshes off RESULT_OK — no
                // point resetting the form and staying open, so this screen closes itself.
                setSending(false)
                Toast.makeText(this, R.string.send_success, Toast.LENGTH_SHORT).show()
                viewModel.onSendHandled()
                setResult(Activity.RESULT_OK)
                finish()
            }
            is UiState.Error -> {
                setSending(false)
                binding.sendRoot.showTimedSnackbar(errorStateHelper.display(state).message)
                viewModel.onSendHandled()
            }
            is UiState.Idle -> setSending(false)
        }
    }

    private fun setSending(sending: Boolean) {
        isSending = sending
        binding.progressSend.isVisible = sending
        binding.btnSend.text = if (sending) "" else getString(R.string.send_action)
        binding.btnSend.isEnabled = if (sending) false else (latestForm?.canSend == true)
    }

    // ---- class picker sheet ----

    private fun openClassPicker() {
        val b = BottomSheetClassPickerBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(b.root)
        b.rvClasses.layoutManager = LinearLayoutManager(this)
        b.rvClasses.adapter = ClassPickerAdapter(standards) { standard ->
            viewModel.selectStandard(standard)
            dialog.dismiss()
        }
        dialog.show()
    }

    // ---- student picker sheet ----

    private fun openStudentPicker() {
        val standard = viewModel.selectedStandard.value ?: return
        val working = viewModel.selectedStudentIds.value.orEmpty().toMutableSet()
        val total = standard.students.size

        val b = BottomSheetStudentPickerBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(b.root)
        // A Dialog has its own Window, separate from the Activity's — the manifest's
        // windowSoftInputMode doesn't reach it, so without this the keyboard covers the
        // search field instead of the sheet resizing to make room for it.
        dialog.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        b.tvStudentSheetClass.text = standard.name

        fun refreshCounts() {
            b.tvStudentSheetCount.text = getString(R.string.send_count_format, working.size, total)
            b.tvStudentSheetFooter.text = getString(R.string.sheet_selected_count, working.size, total)
        }

        val adapter = StudentPickerAdapter(working) { refreshCounts() }
        b.rvStudents.layoutManager = LinearLayoutManager(this)
        b.rvStudents.adapter = adapter
        adapter.submit(buildStudentItems(standard, ""))
        refreshCounts()

        b.etStudentSearch.doAfterTextChanged {
            adapter.submit(buildStudentItems(standard, it?.toString().orEmpty()))
        }
        b.btnStudentsDone.setOnClickListener {
            viewModel.setSelectedStudents(working.toSet())
            dialog.dismiss()
        }
        dialog.show()
    }

    private fun buildStudentItems(standard: SendStandard, query: String): List<StudentListItem> {
        val filtered = standard.students
            .filter { query.isBlank() || it.name.contains(query.trim(), ignoreCase = true) }
            .sortedBy { it.name.lowercase() }
        val items = mutableListOf<StudentListItem>()
        var lastLetter = ""
        for (student in filtered) {
            val letter = student.name.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
            if (letter != lastLetter) {
                items.add(StudentListItem.Header(letter))
                lastLetter = letter
            }
            items.add(StudentListItem.Row(student))
        }
        return items
    }

    // ---- helpers ----

    private fun queryNameSize(uri: Uri): Pair<String, String> {
        var name = "attachment"
        var sizeBytes = -1L
        runCatching {
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (cursor.moveToFirst()) {
                    if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) sizeBytes = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to formatSize(sizeBytes)
    }

    private fun formatSize(bytes: Long): String = when {
        bytes < 0 -> ""
        bytes >= 1_000_000 -> "%.1f MB".format(bytes / 1_000_000.0)
        bytes >= 1000 -> "${bytes / 1000} KB"
        else -> "$bytes B"
    }

    private fun color(res: Int) = androidx.core.content.ContextCompat.getColor(this, res)

    private fun applyInsets() {
        val baseBottom = (12 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.sendRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            root.updatePadding(top = bars.top)
            // The nav-bar clearance only matters while the keyboard is closed — once it's
            // open, the keyboard itself sits below the bar, so that padding would just add
            // an empty gap above the keyboard.
            binding.bottomBar.updatePadding(bottom = baseBottom + if (ime.bottom > 0) 0 else bars.bottom)
            // Raise the Send bar above the keyboard. Because formScroll is constrained
            // bottom_toTopOf bottomBar, moving this margin also shrinks formScroll's height,
            // which triggers NestedScrollView's own built-in "keep the focused field
            // visible" behaviour — the same thing adjustResize does natively, but we have to
            // drive it ourselves since edge-to-edge turns that system behaviour off.
            binding.bottomBar.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = ime.bottom
            }
            insets
        }
    }

    private companion object {
        val FILE_TYPES = arrayOf("image/*", "application/pdf")
        const val MESSAGE_MAX = 300
    }
}
