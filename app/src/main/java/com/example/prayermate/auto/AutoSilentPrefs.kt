package com.example.prayermate.auto

import android.content.Context

object AutoSilentPrefs {
    const val PREFS = "auto_silent_prefs"

    // Public keys (as requested)
    const val KEY_ENABLED = "pref_auto_silent_enabled"
    const val KEY_DEFAULT_DURATION = "pref_auto_silent_default_duration"
    const val KEY_PER_PRAYER_FAJR = "pref_auto_silent_per_prayer_fajr"
    const val KEY_PER_PRAYER_DHUHR = "pref_auto_silent_per_prayer_dhuhr"
    const val KEY_PER_PRAYER_ASR = "pref_auto_silent_per_prayer_asr"
    const val KEY_PER_PRAYER_MAGHRIB = "pref_auto_silent_per_prayer_maghrib"
    const val KEY_PER_PRAYER_ISHA = "pref_auto_silent_per_prayer_isha"
    const val KEY_PER_PRAYER_JUMMAH = "pref_auto_silent_per_prayer_jummah"
    const val KEY_SUSPENDED = "pref_auto_silent_suspended"

    // Prayer time override keys (HH:mm, 24h)
    const val KEY_TIME_FAJR = "pref_prayer_time_fajr"
    const val KEY_TIME_DHUHR = "pref_prayer_time_dhuhr"
    const val KEY_TIME_ASR = "pref_prayer_time_asr"
    const val KEY_TIME_MAGHRIB = "pref_prayer_time_maghrib"
    const val KEY_TIME_ISHA = "pref_prayer_time_isha"
    const val KEY_TIME_JUMMAH = "pref_prayer_time_jummah"

    // Internal keys
    const val KEY_SCHEDULED = "scheduled_csv"
    const val KEY_PREV_RINGER = "pref_prev_ringer_mode"

    fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, false)
    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun isSuspended(context: Context): Boolean = prefs(context).getBoolean(KEY_SUSPENDED, false)
    fun setSuspended(context: Context, value: Boolean) {
        prefs(context).edit().putBoolean(KEY_SUSPENDED, value).apply()
    }

    fun getDefaultDuration(context: Context, fallback: Int = 20): Int =
        prefs(context).getInt(KEY_DEFAULT_DURATION, fallback)

    fun getPerPrayerDurations(context: Context, defaultMinutes: Int): Map<Int, Int> {
        val p = prefs(context)
        return mapOf(
            PrayerTimeProvider.IDX_FAJR to p.getInt(KEY_PER_PRAYER_FAJR, defaultMinutes),
            PrayerTimeProvider.IDX_DHUHR to p.getInt(KEY_PER_PRAYER_DHUHR, defaultMinutes),
            PrayerTimeProvider.IDX_ASR to p.getInt(KEY_PER_PRAYER_ASR, defaultMinutes),
            PrayerTimeProvider.IDX_MAGHRIB to p.getInt(KEY_PER_PRAYER_MAGHRIB, defaultMinutes),
            PrayerTimeProvider.IDX_ISHA to p.getInt(KEY_PER_PRAYER_ISHA, defaultMinutes),
            PrayerTimeProvider.IDX_JUMMAH to p.getInt(KEY_PER_PRAYER_JUMMAH, 60) // default 60 for Jummah
        )
    }

    fun getOverrideTime(context: Context, idx: Int): String? {
        val p = prefs(context)
        return when (idx) {
            PrayerTimeProvider.IDX_FAJR -> p.getString(KEY_TIME_FAJR, null)
            PrayerTimeProvider.IDX_DHUHR -> p.getString(KEY_TIME_DHUHR, null)
            PrayerTimeProvider.IDX_ASR -> p.getString(KEY_TIME_ASR, null)
            PrayerTimeProvider.IDX_MAGHRIB -> p.getString(KEY_TIME_MAGHRIB, null)
            PrayerTimeProvider.IDX_ISHA -> p.getString(KEY_TIME_ISHA, null)
            PrayerTimeProvider.IDX_JUMMAH -> p.getString(KEY_TIME_JUMMAH, null)
            else -> null
        }
    }

    fun setOverrideTime(context: Context, idx: Int, hhmm24: String?) {
        val e = prefs(context).edit()
        when (idx) {
            PrayerTimeProvider.IDX_FAJR -> e.putString(KEY_TIME_FAJR, hhmm24)
            PrayerTimeProvider.IDX_DHUHR -> e.putString(KEY_TIME_DHUHR, hhmm24)
            PrayerTimeProvider.IDX_ASR -> e.putString(KEY_TIME_ASR, hhmm24)
            PrayerTimeProvider.IDX_MAGHRIB -> e.putString(KEY_TIME_MAGHRIB, hhmm24)
            PrayerTimeProvider.IDX_ISHA -> e.putString(KEY_TIME_ISHA, hhmm24)
            PrayerTimeProvider.IDX_JUMMAH -> e.putString(KEY_TIME_JUMMAH, hhmm24)
        }
        e.apply()
    }
}