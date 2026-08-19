package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui.BaseActivity
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.update.InAppUpdateManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.databinding.ActivityMainBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.attendance.ui.AttendanceFragment
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.home.ui.HomeFragment
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.ui.HomeworkFragment
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Post-login home. Single activity hosting three bottom-navigation tabs as fragments with a
 * custom floating capsule bar (matching the previous Compose design): the selected tab shows
 * a white-circle icon with its label beside it; unselected tabs show only the icon.
 * Home is built; Calendar/Edit are placeholders until their screens arrive.
 */
@AndroidEntryPoint
class MainActivity : BaseActivity<ActivityMainBinding>() {

    private enum class Tab { HOME, CALENDAR, EDIT }

    private var selectedTab: Tab = Tab.HOME

    @Inject
    lateinit var inAppUpdateManager: InAppUpdateManager

    /**
     * Android 13+ (API 33) requires this to be requested at runtime — without it, push
     * notifications are delivered silently and never shown in the system tray. Must be
     * registered as a property (not inside onCreate) so it's ready before STARTED. Whichever
     * way the user answers, we just move on: there's no extra UI to react to it, notifications
     * simply won't show if denied.
     */
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    /**
     * Every build is IMMEDIATE-only (see InAppUpdateManager) — if the user backs out of the
     * full-screen update UI, re-show it right away rather than letting them continue on a
     * stale build.
     */
    private val updateResultLauncher: ActivityResultLauncher<IntentSenderRequest> =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { result ->
            if (result.resultCode != RESULT_OK) {
                inAppUpdateManager.checkForUpdate(updateResultLauncher)
            }
        }

    override fun inflateBinding(): ActivityMainBinding =
        ActivityMainBinding.inflate(layoutInflater)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyInsets()
        requestNotificationPermissionIfNeeded()

        binding.tabHome.setOnClickListener { selectTab(Tab.HOME) }
        binding.tabCalendar.setOnClickListener { selectTab(Tab.CALENDAR) }
        binding.tabEdit.setOnClickListener { selectTab(Tab.EDIT) }

        selectedTab = savedInstanceState?.getString(KEY_TAB)?.let { Tab.valueOf(it) } ?: Tab.HOME
        selectTab(selectedTab)
    }

    override fun onResume() {
        super.onResume()
        // onResume also covers first launch (it always fires right after onCreate), so this is
        // the single check site. It additionally catches a newer build going live while this
        // screen is already on-screen/backgrounded, and an IMMEDIATE flow that stalled because
        // the user left mid-update (e.g. to grant a permission) — Play does not resume that on
        // its own.
        inAppUpdateManager.checkForUpdate(updateResultLauncher)
    }

    /** No-op pre-Tiramisu, where notifications never needed runtime permission. */
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_TAB, selectedTab.name)
    }

    private fun selectTab(tab: Tab) {
        updateTabVisual(binding.circleHome, binding.tvHomeLabel, tab == Tab.HOME)
        updateTabVisual(binding.circleCalendar, binding.tvCalendarLabel, tab == Tab.CALENDAR)
        updateTabVisual(binding.circleEdit, binding.tvEditLabel, tab == Tab.EDIT)
        showFragment(tab)
        selectedTab = tab
    }

    private fun updateTabVisual(circle: FrameLayout, label: TextView, selected: Boolean) {
        circle.setBackgroundResource(if (selected) R.drawable.bg_tab_circle_selected else 0)
        label.isVisible = selected
    }

    private fun showFragment(tab: Tab) {
        val tag = tab.name
        val fm = supportFragmentManager
        val tx = fm.beginTransaction()
        tx.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
        fm.fragments.forEach { tx.hide(it) }
        val existing = fm.findFragmentByTag(tag)
        if (existing == null) {
            tx.add(R.id.fragmentContainer, createFragment(tab), tag)
        } else {
            tx.show(existing)
        }
        tx.commit()
    }

    private fun createFragment(tab: Tab): Fragment = when (tab) {
        Tab.HOME -> HomeFragment()
        Tab.CALENDAR -> AttendanceFragment()
        Tab.EDIT -> HomeworkFragment()
    }

    /** Called by tab fragments (e.g. the Attendance back arrow) to return to the Home tab. */
    fun goToHomeTab() {
        if (selectedTab != Tab.HOME) selectTab(Tab.HOME)
    }

    private fun applyInsets() {
        val baseBottomMargin = (BOTTOM_NAV_MARGIN_DP * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            // Content starts below the status bar; the capsule floats above the nav bar.
            binding.fragmentContainer.updatePadding(top = bars.top)
            binding.bottomBar.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = baseBottomMargin + bars.bottom
            }
            insets
        }
    }

    private companion object {
        const val BOTTOM_NAV_MARGIN_DP = 12
        const val KEY_TAB = "selected_tab"
    }
}
