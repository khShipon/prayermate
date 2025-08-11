package com.example.prayermate.notify

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.prayermate.R
import com.example.prayermate.auto.PrayerTimeProvider
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlin.random.Random

/**
 * Schedules and builds 10-minute-before prayer reminders with rotating
 * curated Hadith/Quran lines in Bangla/English.
 *
 * Note:
 * - We read current language flag from SharedPreferences "deen_prefs" (key "lang_bn")
 *   which should be set by the UI when user toggles language.
 * - For Android 13+ you must request POST_NOTIFICATIONS at runtime before posting.
 * - Call ReminderManager.scheduleToday(context) after you compute prayer times (e.g., on app open, at midnight, or when user edits times).
 */
object ReminderManager {

    const val CHANNEL_ID = "prayer_reminders"
    const val ACTION_PRAYER_REMINDER = "com.example.prayermate.ACTION_PRAYER_REMINDER"

    private const val PREFS = "deen_prefs"
    private const val KEY_LANG_BN = "lang_bn"

    fun isBangla(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_LANG_BN, false)

    fun setBangla(context: Context, bn: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_LANG_BN, bn).apply()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                CHANNEL_ID,
                if (isBangla(context)) "নামাজ রিমাইন্ডার" else "Prayer Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = if (isBangla(context)) "নামাজের ১০ মিনিট আগে রিমাইন্ডার" else "10-minute before prayer reminders"
                enableLights(true)
                lightColor = Color.GREEN
                enableVibration(true)
            }
            nm.createNotificationChannel(ch)
        }
    }

    /**
     * Cancel previously scheduled reminder alarms for today.
     */
    fun cancelToday(context: Context) {
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val list = PrayerTimeProvider.getTodayPrayerTimes(context)
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        list.forEach { (idx, start) ->
            val at = start - TimeUnit.MINUTES.toMillis(10)
            if (at > 0) {
                val pi = PendingIntent.getBroadcast(
                    context,
                    requestCode(idx, day),
                    Intent(context, ReminderReceiver::class.java).setAction(ACTION_PRAYER_REMINDER),
                    PendingIntent.FLAG_NO_CREATE or immutableFlag()
                )
                pi?.let { am.cancel(it) }
            }
        }
    }

    /**
     * Schedule 10-minute-before reminders for all remaining prayers today.
     */
    fun scheduleToday(context: Context) {
        ensureChannel(context)
        cancelToday(context)

        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val list = PrayerTimeProvider.getTodayPrayerTimes(context)
        val calDay = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        list.forEach { (idx, start) ->
            val at = start - TimeUnit.MINUTES.toMillis(10)
            if (at > now) {
                val intent = Intent(context, ReminderReceiver::class.java).apply {
                    action = ACTION_PRAYER_REMINDER
                    putExtra("idx", idx)
                    putExtra("start", start)
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    requestCode(idx, calDay),
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or immutableFlag()
                )
                setExactAllowIdle(am, at, pi)
            }
        }
    }

    /**
     * Return next prayer (idx, startMillis) from today's schedule, or null if all passed.
     */
    fun nextPrayerToday(context: Context): Pair<Int, Long>? {
        val now = System.currentTimeMillis()
        return PrayerTimeProvider.getTodayPrayerTimes(context).firstOrNull { it.second > now }
    }

    /**
     * Random curated line in current language.
     */
    fun randomLine(context: Context): String = if (isBangla(context)) bnLines.randomSafe() else enLines.randomSafe()

    private fun requestCode(idx: Int, dayOfYear: Int): Int = 70_000 + idx * 1000 + dayOfYear

    private fun setExactAllowIdle(am: AlarmManager, atMillis: Long, pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        } else {
            am.setExact(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    private fun immutableFlag(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0

    // --- Content helpers ---

    fun buildNotification(context: Context, idx: Int, millisUntilPrayer: Long): NotificationCompat.Builder {
        val bn = isBangla(context)
        val prayerName = if (bn) bnPrayerName(idx) else enPrayerName(idx)
        val mins = TimeUnit.MILLISECONDS.toMinutes(millisUntilPrayer.coerceAtLeast(0))
        val minsStr = if (bn) toBnDigits(mins.toString()) else mins.toString()

        val line = if (bn) bnLines.randomSafe() else enLines.randomSafe()
        val title = if (bn) "$minsStr মিনিট পর $prayerName" else "$prayerName in $mins minutes"
        val text = if (bn) line else line

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
    }

    private fun enPrayerName(idx: Int): String = when (idx) {
        0 -> "Fajr"; 1 -> "Dhuhr"; 2 -> "Asr"; 3 -> "Maghrib"; 4 -> "Isha"; 5 -> "Jummah"; else -> "Prayer"
    }
    private fun bnPrayerName(idx: Int): String = when (idx) {
        0 -> "ফজর"; 1 -> "যোহর"; 2 -> "আছর"; 3 -> "মাগরিব"; 4 -> "এশা"; 5 -> "জুম্মা"; else -> "নামাজ"
    }

    private fun <T> List<T>.randomSafe(): T = if (isNotEmpty()) this[Random.nextInt(size)] else this[0]

    private fun toBnDigits(s: String): String {
        val en = charArrayOf('0','1','2','3','4','5','6','7','8','9')
        val bn = arrayOf('০','১','২','৩','৪','৫','৬','৭','৮','৯')
        val out = StringBuilder()
        s.forEach { ch ->
            val idx = en.indexOf(ch)
            out.append(if (idx >= 0) bn[idx] else ch)
        }
        return out.toString()
    }

    // 25 Bangla + 25 English lines (curated)
    private val bnLines = listOf(
        "১০ মিনিট পর নামাজ — প্রস্তুত হন।",
        "নামাজ আপনার ঈমানের ঢাল।",
        "এখনই অজু সেরে নিন।",
        "নামাজই সফলতার চাবি।",
        "সময়মতো নামাজ আল্লাহর প্রিয়।",
        "অজু শুদ্ধ রাখুন, মন পবিত্র রাখুন।",
        "নামাজে দেরি করবেন না।",
        "আজকের নামাজই আপনার মুক্তি।",
        "নামাজে সান্ত্বনা আছে।",
        "জান্নাতের পথে প্রথম ধাপ — নামাজ।",
        "সঠিক সময়ে নামাজ পড়ুন।",
        "নামাজ শান্তির উৎস।",
        "১০ মিনিট বাকি — প্রস্তুত থাকুন।",
        "নামাজ হৃদয়কে পরিশুদ্ধ করে।",
        "নামাজ ত্যাগ করবেন না।",
        "নামাজ আল্লাহর আদেশ।",
        "নামাজে দোয়া কবুল হয়।",
        "নামাজে মন দিন।",
        "নামাজ হল আলো।",
        "নামাজ আখিরাতের সাথী।",
        "নামাজ ভুলে যাবেন না।",
        "নামাজে মনোযোগ দিন।",
        "নামাজ আনে বরকত।",
        "নামাজে শান্তি।",
        "নামাজ হলো ঈমানের প্রমাণ।"
    )

    private val enLines = listOf(
        "Prayer in 10 minutes — get ready.",
        "Prayer is your shield of faith.",
        "Make wudu now.",
        "Salah is the key to success.",
        "On-time prayer is loved by Allah.",
        "Keep wudu pure, keep the heart pure.",
        "Do not delay Salah.",
        "Today’s prayer is your salvation.",
        "Peace lies in prayer.",
        "First step to Jannah — Salah.",
        "Pray at the right time.",
        "Prayer is the source of peace.",
        "10 minutes left — be prepared.",
        "Salah purifies the heart.",
        "Never abandon prayer.",
        "Salah is Allah’s command.",
        "Duas are accepted in prayer.",
        "Focus in Salah.",
        "Salah is light.",
        "Prayer is your companion in the Hereafter.",
        "Don’t forget Salah.",
        "Concentrate in prayer.",
        "Prayer brings blessings.",
        "Prayer brings peace.",
        "Prayer proves your faith."
    )
}