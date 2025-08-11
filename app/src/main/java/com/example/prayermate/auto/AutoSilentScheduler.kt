package com.example.prayermate.auto

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AutoSilentScheduler {

    const val ACTION_START_SILENT = "com.example.prayermate.AUTO_SILENT_START"
    const val ACTION_END_SILENT = "com.example.prayermate.AUTO_SILENT_END"

    // Preference keys
    private const val PREFS = "auto_silent_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_SCHEDULED = "scheduled_csv" // format: idx:millis:duration;idx:millis:duration
    private const val KEY_SUSPENDED = "suspended"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun setSuspended(context: Context, suspended: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_SUSPENDED, suspended).apply()
    }

    fun isSuspended(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_SUSPENDED, false)

    /**
     * times: list of (prayerIndex, triggerTimeMillis).
     * durationMinutesPerPrayer: map of index -> minutes, if missing fallback to defaultMinutes
     * prayerIndex mapping is up to the caller, but for UX we use:
     * 0=Fajr, 1=Dhuhr, 2=Asr, 3=Maghrib, 4=Isha, 5=Jummah
     */
    fun scheduleForDay(
        context: Context,
        times: List<Pair<Int, Long>>,
        defaultMinutes: Int,
        durationMinutesPerPrayer: Map<Int, Int> = emptyMap()
    ) {
        if (!isEnabled(context)) return
        if (isSuspended(context)) return

        cancelAll(context) // clear any previous
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val csvParts = mutableListOf<String>()
        times.forEach { (idx, startMillis) ->
            val durationMin = durationMinutesPerPrayer[idx] ?: defaultMinutes
            val endMillis = startMillis + TimeUnit.MINUTES.toMillis(durationMin.toLong())

            // START
            val startIntent = Intent(context, SilentModeReceiver::class.java).apply {
                action = ACTION_START_SILENT
                putExtra("idx", idx)
                putExtra("start", startMillis)
                putExtra("end", endMillis)
            }
            val startPi = PendingIntent.getBroadcast(
                context,
                requestCode(idx, startMillis, true),
                startIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
            )
            setExactAllowIdle(am, startMillis, startPi)

            // END
            val endIntent = Intent(context, SilentModeReceiver::class.java).apply {
                action = ACTION_END_SILENT
                putExtra("idx", idx)
                putExtra("end", endMillis)
            }
            val endPi = PendingIntent.getBroadcast(
                context,
                requestCode(idx, endMillis, false),
                endIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
            )
            setExactAllowIdle(am, endMillis, endPi)

            csvParts.add("$idx:$startMillis:$durationMin")
        }

        // Save a snapshot so BootReceiver can reschedule
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SCHEDULED, csvParts.joinToString(";"))
            .apply()

        // Schedule a daily refresh at 00:01 to allow caller to recompute prayer times and re-call schedule
        scheduleDailyRefresh(context)
        Log.d("AutoSilentScheduler", "Scheduled ${times.size} prayers, default=$defaultMinutes")
    }

    fun rescheduleFromStored(context: Context) {
        if (!isEnabled(context) || isSuspended(context)) return
        val csv = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_SCHEDULED, null) ?: return
        val items = csv.split(";").mapNotNull {
            val parts = it.split(":")
            if (parts.size == 3) {
                val idx = parts[0].toIntOrNull() ?: return@mapNotNull null
                val start = parts[1].toLongOrNull() ?: return@mapNotNull null
                val durationMin = parts[2].toIntOrNull() ?: return@mapNotNull null
                Triple(idx, start, durationMin)
            } else null
        }
        if (items.isEmpty()) return

        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        items.forEach { (idx, startMillis, durationMin) ->
            val endMillis = startMillis + TimeUnit.MINUTES.toMillis(durationMin.toLong())
            // If times are in the past, skip
            val now = System.currentTimeMillis()
            if (now <= endMillis) {
                if (now <= startMillis) {
                    val startIntent = Intent(context, SilentModeReceiver::class.java).apply {
                        action = ACTION_START_SILENT
                        putExtra("idx", idx)
                        putExtra("start", startMillis)
                        putExtra("end", endMillis)
                    }
                    val startPi = PendingIntent.getBroadcast(
                        context, requestCode(idx, startMillis, true), startIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
                    )
                    setExactAllowIdle(am, startMillis, startPi)
                }
                val endIntent = Intent(context, SilentModeReceiver::class.java).apply {
                    action = ACTION_END_SILENT
                    putExtra("idx", idx)
                    putExtra("end", endMillis)
                }
                val endPi = PendingIntent.getBroadcast(
                    context, requestCode(idx, endMillis, false), endIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
                )
                setExactAllowIdle(am, endMillis, endPi)
            }
        }
        scheduleDailyRefresh(context)
        Log.d("AutoSilentScheduler", "Rescheduled from stored entries: ${items.size}")
    }

    fun cancelAll(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        // Best effort: cancel for today with a range of indices and markers
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        for (idx in 0..6) {
            // both start and end
            val startPi = PendingIntent.getBroadcast(
                context, idx * 100000 + day * 10 + 1,
                Intent(context, SilentModeReceiver::class.java).setAction(ACTION_START_SILENT),
                PendingIntent.FLAG_NO_CREATE or immutableFlag()
            )
            val endPi = PendingIntent.getBroadcast(
                context, idx * 100000 + day * 10 + 2,
                Intent(context, SilentModeReceiver::class.java).setAction(ACTION_END_SILENT),
                PendingIntent.FLAG_NO_CREATE or immutableFlag()
            )
            startPi?.let { am.cancel(it) }
            endPi?.let { am.cancel(it) }
        }
    }

    private fun scheduleDailyRefresh(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 0)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 1)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val pi = PendingIntent.getBroadcast(
            context,
            999_001,
            Intent(context, SilentModeReceiver::class.java).setAction("com.example.prayermate.AUTO_SILENT_DAILY_REFRESH"),
            PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
        )
        setExactAllowIdle(am, cal.timeInMillis, pi)
    }

    private fun requestCode(idx: Int, atMillis: Long, isStart: Boolean): Int {
        val day = Calendar.getInstance().apply { timeInMillis = atMillis }.get(Calendar.DAY_OF_YEAR)
        val marker = if (isStart) 1 else 2
        return idx * 100000 + day * 10 + marker
    }

    private fun setExactAllowIdle(am: AlarmManager, atMillis: Long, pi: PendingIntent) {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ->
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
            else ->
                am.setExact(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    private fun immutableFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
}