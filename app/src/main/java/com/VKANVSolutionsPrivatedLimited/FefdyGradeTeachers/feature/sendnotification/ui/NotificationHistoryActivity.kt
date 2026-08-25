package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.ui

import android.app.Activity
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorAction
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.ErrorStateHelper
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.showTimedSnackbar
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityNotificationHistoryBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.BottomSheetNotificationRecipientsBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.DialogImagePreviewBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.AttachmentType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryFilter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.NotificationHistoryItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model.StudentRead
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Notification History — the hub in front of Send Notification. Shows everything the teacher
 * has sent this month, newest first, with per-notification read receipts. "+New" opens the
 * compose screen (Send Notification); a successful send refreshes this list.
 */
@AndroidEntryPoint
class NotificationHistoryActivity : BaseActivity<ActivityNotificationHistoryBinding>() {

    private val viewModel: NotificationHistoryViewModel by viewModels()

    @Inject
    lateinit var errorStateHelper: ErrorStateHelper

    private val adapter by lazy {
        NotificationHistoryAdapter(onAttachment = ::openAttachment, onRecipients = ::showRecipients)
    }

    /** Set right before a refresh we want to land on the newest (top) row once it lands. */
    private var pendingScrollToTop = false

    private val sendLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            pendingScrollToTop = true
            viewModel.refresh()
        }
    }

    override fun inflateBinding(): ActivityNotificationHistoryBinding =
        ActivityNotificationHistoryBinding.inflate(layoutInflater)

    override fun viewModelsForRetry(): List<BaseViewModel> = listOf(viewModel)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()

        binding.ivBack.setOnClickListener { finish() }
        binding.btnNew.setOnClickListener {
            sendLauncher.launch(Intent(this, SendNotificationActivity::class.java))
        }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refreshList() }

        binding.rvHistory.layoutManager = LinearLayoutManager(this)
        binding.rvHistory.adapter = adapter

        setupMonthDropdown()
        binding.chipAll.setOnClickListener { viewModel.setFilter(NotificationHistoryFilter.ALL) }
        binding.chipUnread.setOnClickListener { viewModel.setFilter(NotificationHistoryFilter.UNREAD_PENDING) }

        observe()
    }

    private fun observe() {
        viewModel.selectedMonth.observe(this) { month ->
            if (binding.actvMonth.text.toString() != month.label) binding.actvMonth.setText(month.label, false)
        }
        viewModel.selectedFilter.observe(this) { styleFilterChips(it); render() }
        viewModel.state.observe(this) { render() }
        viewModel.refreshing.observe(this) { binding.swipeRefresh.isRefreshing = it }
    }

    private fun setupMonthDropdown() {
        binding.actvMonth.isSaveEnabled = false // VM drives the selection; avoids stale restore
        binding.actvMonth.setAdapter(
            ArrayAdapter(this, android.R.layout.simple_list_item_1, viewModel.months.map { it.label }),
        )
        binding.actvMonth.setOnItemClickListener { _, _, position, _ ->
            viewModel.setMonth(viewModel.months[position])
        }
    }

    private fun styleFilterChips(filter: NotificationHistoryFilter) {
        setChipSelected(binding.chipAll, filter == NotificationHistoryFilter.ALL)
        setChipSelected(binding.chipUnread, filter == NotificationHistoryFilter.UNREAD_PENDING)
    }

    private fun setChipSelected(chip: TextView, selected: Boolean) {
        chip.setBackgroundResource(
            if (selected) R.drawable.bg_filter_chip_selected else R.drawable.bg_filter_chip_unselected,
        )
        chip.setTextColor(
            resolveColor(if (selected) R.color.filter_chip_sel_text else R.color.filter_chip_unsel_text),
        )
    }

    // ---------------------------------------------------------------- rendering

    private fun render() {
        when (val state = viewModel.state.value) {
            null, is UiState.Idle, is UiState.Loading -> showLoading()
            is UiState.Error -> showError(state)
            is UiState.Success -> renderList(state.data)
        }
    }

    private fun renderList(all: List<NotificationHistoryItem>) {
        val filter = viewModel.selectedFilter.value ?: NotificationHistoryFilter.ALL
        val filtered = all.filter { filter.matches(it) }
        when {
            all.isEmpty() -> showEmpty(monthEmpty = true)
            filtered.isEmpty() -> showEmpty(monthEmpty = false)
            else -> showData(filtered)
        }
    }

    private fun showLoading() {
        binding.progress.isVisible = true
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = false
    }

    private fun showError(state: UiState.Error) {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        val display = errorStateHelper.display(state)
        binding.tvStateMessage.text = display.message
        binding.tvStateHint.isVisible = false
        binding.btnRetry.isVisible = display.action == ErrorAction.RETRY
    }

    private fun showEmpty(monthEmpty: Boolean) {
        binding.progress.isVisible = false
        binding.swipeRefresh.isVisible = false
        binding.stateView.isVisible = true
        binding.btnRetry.isVisible = false
        if (monthEmpty) {
            val month = viewModel.selectedMonth.value?.label.orEmpty()
            binding.tvStateMessage.text = getString(R.string.nh_empty_format, month)
            binding.tvStateHint.isVisible = true
        } else {
            binding.tvStateMessage.setText(R.string.nh_empty_filtered)
            binding.tvStateHint.isVisible = false
        }
    }

    private fun showData(items: List<NotificationHistoryItem>) {
        binding.progress.isVisible = false
        binding.stateView.isVisible = false
        binding.swipeRefresh.isVisible = true
        if (pendingScrollToTop) {
            pendingScrollToTop = false
            // submitList diffs asynchronously; scroll only once the new top row has landed,
            // otherwise this can race the old list and land on the wrong offset.
            adapter.submitList(items) { binding.rvHistory.scrollToPosition(0) }
        } else {
            adapter.submitList(items)
        }
    }

    // ---------------------------------------------------------------- attachment

    private fun openAttachment(item: NotificationHistoryItem) {
        if (item.attachmentUrl.isBlank()) return
        if (item.attachment == AttachmentType.PDF) openPdf(item.attachmentUrl) else showImagePreview(item.attachmentUrl)
    }

    private fun openPdf(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            binding.nhRoot.showTimedSnackbar(R.string.nh_pdf_open_failed)
        }
    }

    private fun showImagePreview(url: String) {
        val dialogBinding = DialogImagePreviewBinding.inflate(layoutInflater)
        val dialog = Dialog(this)
        dialog.setContentView(dialogBinding.root)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        dialogBinding.ivPreview.load(url) {
            listener(
                onSuccess = { _, _ -> dialogBinding.previewProgress.isVisible = false },
                onError = { _, _ -> dialogBinding.previewProgress.isVisible = false },
            )
        }
        dialogBinding.ivClosePreview.setOnClickListener { dialog.dismiss() }
        dialog.show()
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog.window?.setGravity(Gravity.CENTER)
    }

    // ---------------------------------------------------------------- recipients sheet

    private fun showRecipients(item: NotificationHistoryItem) {
        val b = BottomSheetNotificationRecipientsBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(b.root)

        b.tvSheetTitle.text = item.title
        b.tvSheetSubtitle.text =
            getString(R.string.nh_sheet_subtitle_format, item.standard, item.totalCount, item.sentAt)
        b.tabUnread.text = getString(R.string.nh_sheet_tab_unread_format, item.unreadCount)
        b.tabRead.text = getString(R.string.nh_sheet_tab_read_format, item.readCount)
        b.tabAll.text = getString(R.string.nh_sheet_tab_all_format, item.totalCount)
        b.ivSheetClose.setOnClickListener { dialog.dismiss() }

        val recipientAdapter = NotificationRecipientAdapter()
        b.rvRecipients.layoutManager = LinearLayoutManager(this)
        b.rvRecipients.adapter = recipientAdapter

        fun selectTab(tab: TextView, others: List<TextView>, students: List<StudentRead>) {
            tab.setBackgroundResource(R.drawable.bg_nh_tab_selected)
            tab.setTextColor(resolveColor(R.color.nh_tab_sel_text))
            others.forEach {
                it.setBackgroundResource(R.drawable.bg_nh_tab_unselected)
                it.setTextColor(resolveColor(R.color.nh_tab_unsel_text))
            }
            recipientAdapter.submitList(students)
        }

        b.tabUnread.setOnClickListener {
            selectTab(b.tabUnread, listOf(b.tabRead, b.tabAll), item.students.filter { !it.isRead })
        }
        b.tabRead.setOnClickListener {
            selectTab(b.tabRead, listOf(b.tabUnread, b.tabAll), item.students.filter { it.isRead })
        }
        b.tabAll.setOnClickListener {
            selectTab(b.tabAll, listOf(b.tabUnread, b.tabRead), item.students)
        }

        // Default view: everyone.
        selectTab(b.tabAll, listOf(b.tabUnread, b.tabRead), item.students)

        dialog.show()
    }

    private fun resolveColor(res: Int) = ContextCompat.getColor(this, res)

    // ---------------------------------------------------------------- insets

    private fun applyInsets() {
        val toolbarHeight = (TOOLBAR_HEIGHT_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.nhRoot) { root, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            binding.toolbar.updatePadding(top = bars.top)
            binding.toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = bars.top + toolbarHeight
            }
            root.updatePadding(bottom = bars.bottom)
            insets
        }
    }

    private companion object {
        const val TOOLBAR_HEIGHT_DP = 56
    }
}
