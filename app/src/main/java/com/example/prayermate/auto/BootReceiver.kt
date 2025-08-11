package com.example.prayermate.auto

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        Log.i("BootReceiver", "Device boot completed: rescheduling auto-silent if enabled.")
        // Re-schedule previously stored alarms
        AutoSilentScheduler.rescheduleFromStored(context)
    }
}