package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.Logger
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.notification.ui.NotificationActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject

/**
 * Receives every FCM push while the process is alive, in ANY app state (foreground,
 * background, or the OS having just woken the process for this message alone).
 *
 * The in-app Notification list is fetched fresh from the server (see NotificationRepository)
 * rather than built from push payloads, so this service has exactly one job: put a system
 * notification in the tray and, on tap, send the user to that same screen. Title/body are read
 * from whichever half of the payload the backend fills in — the `notification` block if it
 * sends one, otherwise the `data` map — so this keeps working regardless of which one the
 * server uses.
 *
 * Note: if the backend ever sends a `notification`-block payload while the app is backgrounded,
 * Android displays it automatically before this class even runs (that's standard FCM
 * behaviour) — using the channel/icon declared as manifest meta-data below, but tapping it just
 * opens the launcher rather than this deep link. Only messages that reach [onMessageReceived]
 * (foreground, or backend using a data-only payload) get the tap-through behaviour.
 */
@AndroidEntryPoint
class PushMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var logger: Logger

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Nothing to persist: FcmTokenProvider fetches a fresh token on demand for every
        // login/logout call rather than caching one, so there's no stored value to update here.
        logger.d("FCM token refreshed")
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title
            ?: message.data["title"]
            ?: getString(R.string.app_name)
        val body = message.notification?.body ?: message.data["message"].orEmpty()
        if (body.isBlank()) return
        showNotification(title, body)
    }

    private fun showNotification(title: String, body: String) {
        val manager = ContextCompat.getSystemService(this, NotificationManager::class.java) ?: return
        ensureChannel(manager)

        val tapIntent = Intent(this, NotificationActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        // Distinct id per push so multiple notifications stack instead of overwriting.
        manager.notify(idGenerator.incrementAndGet(), notification)
    }

    private fun ensureChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "fefdy_push_default"
        private val idGenerator = AtomicInteger(1000)
    }
}
