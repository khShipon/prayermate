package com.example.prayermate.auto

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.util.Log

class SilentModeReceiver : BroadcastReceiver() {

    companion object {
        private const val ACTION_REFRESH = "com.example.prayermate.AUTO_SILENT_DAILY_REFRESH"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        Log.d("SilentModeReceiver", "onReceive action=$action")
        when (action) {
            AutoSilentScheduler.ACTION_START_SILENT -> startSilent(context, intent)
            AutoSilentScheduler.ACTION_END_SILENT -> endSilent(context)
            ACTION_REFRESH -> dailyRefresh(context)
        }
    }

    private fun startSilent(context: Context, intent: Intent) {
        if (!AutoSilentPrefs.isEnabled(context) || AutoSilentPrefs.isSuspended(context)) {
            Log.d("SilentModeReceiver", "Disabled or suspended; ignore START")
            return
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (!nm.isNotificationPolicyAccessGranted) {
            Log.w("SilentModeReceiver", "DND permission not granted; cannot enable silent.")
            return
        }

        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val prefs = AutoSilentPrefs.prefs(context)
        if (!prefs.contains(AutoSilentPrefs.KEY_PREV_RINGER)) {
            prefs.edit().putInt(AutoSilentPrefs.KEY_PREV_RINGER, am.ringerMode).apply()
        }
        am.ringerMode = AudioManager.RINGER_MODE_SILENT
        Log.i("SilentModeReceiver", "Set SILENT for prayer idx=${intent.getIntExtra("idx", -1)}")
    }

    private fun endSilent(context: Context) {
        if (!AutoSilentPrefs.isEnabled(context)) {
            Log.d("SilentModeReceiver", "Disabled; ignore END")
            return
        }
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val prefs = AutoSilentPrefs.prefs(context)
        val prev = prefs.getInt(AutoSilentPrefs.KEY_PREV_RINGER, AudioManager.RINGER_MODE_NORMAL)
        am.ringerMode = prev
        prefs.edit().remove(AutoSilentPrefs.KEY_PREV_RINGER).apply()
        Log.i("SilentModeReceiver", "Restored ringer mode=$prev")
    }

    private fun dailyRefresh(context: Context) {
        if (!AutoSilentPrefs.isEnabled(context) || AutoSilentPrefs.isSuspended(context)) {
            Log.d("SilentModeReceiver", "Daily refresh skipped")
            return
        }
        val defaultMinutes = AutoSilentPrefs.getDefaultDuration(context, 20)
        val per = AutoSilentPrefs.getPerPrayerDurations(context, defaultMinutes)
        val times = PrayerTimeProvider.getTodayPrayerTimes(context)
        AutoSilentScheduler.scheduleForDay(context, times, defaultMinutes, per)
        Log.i("SilentModeReceiver", "Daily refresh scheduled ${times.size} prayers")
    }
}