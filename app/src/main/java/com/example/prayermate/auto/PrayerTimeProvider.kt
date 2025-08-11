package com.example.prayermate.auto

import android.content.Context
import java.util.Calendar
import java.util.TimeZone

/**
 * Minimal provider for today's prayer times in device timezone.
 * In a real implementation, wire this to your prayer time calculation module.
 *
 * Index mapping:
 * 0=FAJR, 1=DHUHR, 2=ASR, 3=MAGHRIB, 4=ISHA, 5=JUMMAH
 */
object PrayerTimeProvider {

    const val IDX_FAJR = 0
    const val IDX_DHUHR = 1
    const val IDX_ASR = 2
    const val IDX_MAGHRIB = 3
    const val IDX_ISHA = 4
    const val IDX_JUMMAH = 5

    /**
     * Returns list of Pair(prayerIndex, startMillis) for the current day.
     * Times are simple placeholders to make scheduling work offline.
     */
    fun getTodayPrayerTimes(context: Context): List<Pair<Int, Long>> {
        val tz = TimeZone.getDefault()
        val c = Calendar.getInstance(tz)
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)
        val dayOfWeek = c.get(Calendar.DAY_OF_WEEK)

        fun at(h: Int, m: Int): Long {
            return Calendar.getInstance(tz).apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, h)
                set(Calendar.MINUTE, m)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        // Sample Dhaka-like defaults; can be overridden via AutoSilentPrefs (HH:mm, 24h)
        fun parse(hhmm: String?): Long? {
            if (hhmm.isNullOrBlank()) return null
            val parts = hhmm.trim().split(":")
            if (parts.size != 2) return null
            val h = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            return at(h, m)
        }

        val fajr = parse(AutoSilentPrefs.getOverrideTime(context, IDX_FAJR)) ?: at(4, 15)
        val dhuhr = parse(AutoSilentPrefs.getOverrideTime(context, IDX_DHUHR)) ?: at(12, 3)
        val asr = parse(AutoSilentPrefs.getOverrideTime(context, IDX_ASR)) ?: at(15, 34)
        val maghrib = parse(AutoSilentPrefs.getOverrideTime(context, IDX_MAGHRIB)) ?: at(18, 42)
        val isha = parse(AutoSilentPrefs.getOverrideTime(context, IDX_ISHA)) ?: at(19, 58)

        val list = mutableListOf(
            IDX_FAJR to fajr,
            IDX_DHUHR to dhuhr,
            IDX_ASR to asr,
            IDX_MAGHRIB to maghrib,
            IDX_ISHA to isha
        )

        // Add Jummah on Friday (or if explicitly overridden)
        val jummahOverride = parse(AutoSilentPrefs.getOverrideTime(context, IDX_JUMMAH))
        if (dayOfWeek == Calendar.FRIDAY || jummahOverride != null) {
            val jummah = jummahOverride ?: at(13, 15) // default 1:15 PM
            list.add(IDX_JUMMAH to jummah)
        }

        // Only future times or those within today
        val now = System.currentTimeMillis()
        return list.filter { (_, t) -> t >= now || now - t <= 2 * 60 * 60 * 1000L } // keep recent within 2h window
            .sortedBy { it.second }
    }
}