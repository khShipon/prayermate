package com.example.prayermate.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import com.example.prayermate.notify.ReminderManager.ACTION_PRAYER_REMINDER

/**
 * BroadcastReceiver that posts the 10-minute-before prayer notification.
 * Registered in AndroidManifest.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PRAYER_REMINDER) return

        val idx = intent.getIntExtra("idx", -1)
        val start = intent.getLongExtra("start", -1L)
        if (idx < 0 || start <= 0L) return

        // Android 13+ POST_NOTIFICATIONS runtime permission required
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val nm = NotificationManagerCompat.from(context)
            if (!nm.areNotificationsEnabled()) {
                // Can't post; just return silently.
                return
            }
        }

        ReminderManager.ensureChannel(context)

        val now = System.currentTimeMillis()
        val millisUntilPrayer = (start - now).coerceAtLeast(0)
        val builder = ReminderManager.buildNotification(context, idx, millisUntilPrayer)

        NotificationManagerCompat.from(context).notify(
            // Unique-ish id per invocation
            (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
            builder.build()
        )
    }
}