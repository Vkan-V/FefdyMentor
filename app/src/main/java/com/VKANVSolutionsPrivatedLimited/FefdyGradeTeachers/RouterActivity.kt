package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.ui.LoginActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Launcher / routing gate. Reads the persisted is-logged-in flag and sends the user to
 * either [MainActivity] (session present) or [LoginActivity] (no session), then finishes
 * so it never stays in the back stack. Holds no UI of its own.
 */
@AndroidEntryPoint
class RouterActivity : AppCompatActivity() {

    @Inject
    lateinit var preferences: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val target = if (preferences.isLoggedIn()) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(
                Intent(this@RouterActivity, target).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                },
            )
            finish()
        }
    }
}
