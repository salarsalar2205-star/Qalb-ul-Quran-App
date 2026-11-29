package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.prayer.CityCatalog
import com.example.data.prayer.CityLocation
import com.example.data.prayer.PrayerName
import com.example.data.prayer.PrayerTimesCalculator
import com.example.data.preferences.AppPreferences
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class PrayerAlarmSpec(
    val prayer: PrayerName,
    val triggerAtMillis: Long,
    val prayerTimeMillis: Long,
    val formattedPrayerTime: String,
    val cityName: String,
    val offsetMinutes: Int
)

class PrayerNotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Prayer Time Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Daily reminders for Fajr, Dhuhr, Asr, Maghrib, and Isha based on your selected city."
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun rescheduleFromPreferences(
        prefs: AppPreferences,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PrayerAlarmSpec> {
        ensureNotificationChannel()
        cancelAll()

        if (!prefs.prayerNotificationsEnabled || prefs.enabledPrayerNotifications.isEmpty()) {
            return emptyList()
        }

        val city = prefs.resolveActiveLocation()
        val specs = computeUpcomingAlarms(
            city = city,
            prefs = prefs,
            nowMillis = nowMillis
        )

        specs.forEach { spec ->
            scheduleAlarm(spec)
        }
        return specs
    }

    fun cancelAll() {
        FARD_PRAYERS.forEach { prayer ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                action = ACTION_PRAYER_REMINDER
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCodeFor(prayer),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }

    @SuppressLint("MissingPermission")
    private fun scheduleAlarm(spec: PrayerAlarmSpec) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            action = ACTION_PRAYER_REMINDER
            putExtra(EXTRA_PRAYER_NAME, spec.prayer.name)
            putExtra(EXTRA_CITY_NAME, spec.cityName)
            putExtra(EXTRA_FORMATTED_TIME, spec.formattedPrayerTime)
            putExtra(EXTRA_OFFSET_MINUTES, spec.offsetMinutes)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(spec.prayer),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canScheduleExact) {
            try {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    spec.triggerAtMillis,
                    pendingIntent
                )
                return
            } catch (_: SecurityException) {
                // Fall back to inexact allow-while-idle alarm if exact alarm permission is revoked
            }
        }

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            spec.triggerAtMillis,
            pendingIntent
        )
    }

    @SuppressLint("MissingPermission")
    fun showPrayerNotification(
        prayer: PrayerName,
        cityName: String,
        formattedPrayerTime: String,
        offsetMinutes: Int,
        isTestNotification: Boolean = false
    ): Boolean {
        ensureNotificationChannel()
        if (!hasNotificationPermission()) {
            return false
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val tapPendingIntent = PendingIntent.getActivity(
            context,
            900 + prayer.ordinal,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            isTestNotification -> "${prayer.displayName} Reminder Preview • $cityName"
            offsetMinutes > 0 -> "${prayer.displayName} in $offsetMinutes min • $cityName"
            else -> "${prayer.displayName} Prayer Time • $cityName"
        }

        val body = if (offsetMinutes > 0) {
            "${prayer.displayName} (${prayer.arabicName}) is at $formattedPrayerTime. Prepare for Salah."
        } else {
            "It is now time for ${prayer.displayName} (${prayer.arabicName}) at $formattedPrayerTime."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_prayer_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_BASE + prayer.ordinal, notification)
        return true
    }

    companion object {
        const val CHANNEL_ID = "prayer_times_channel"
        const val ACTION_PRAYER_REMINDER = "com.example.ACTION_PRAYER_REMINDER"
        const val EXTRA_PRAYER_NAME = "extra_prayer_name"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_FORMATTED_TIME = "extra_formatted_time"
        const val EXTRA_OFFSET_MINUTES = "extra_offset_minutes"
        private const val REQUEST_CODE_BASE = 2100
        private const val NOTIFICATION_ID_BASE = 4100

        val FARD_PRAYERS: List<PrayerName> = listOf(
            PrayerName.FAJR,
            PrayerName.DHUHR,
            PrayerName.ASR,
            PrayerName.MAGHRIB,
            PrayerName.ISHA
        )

        private fun requestCodeFor(prayer: PrayerName): Int = REQUEST_CODE_BASE + prayer.ordinal

        fun computeUpcomingAlarms(
            city: CityLocation,
            prefs: AppPreferences,
            nowMillis: Long = System.currentTimeMillis()
        ): List<PrayerAlarmSpec> {
            if (!prefs.prayerNotificationsEnabled || prefs.enabledPrayerNotifications.isEmpty()) {
                return emptyList()
            }

            val offsetMillis = prefs.prayerReminderOffsetMinutes.coerceIn(0, 30) * 60_000L
            val todaySchedule = PrayerTimesCalculator.calculateSchedule(
                city = city,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrMethod,
                use24HourFormat = prefs.use24HourFormat,
                nowMillis = nowMillis
            )
            val tomorrowSchedule = PrayerTimesCalculator.calculateSchedule(
                city = city,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrMethod,
                use24HourFormat = prefs.use24HourFormat,
                nowMillis = nowMillis + 86_400_000L
            )

            return FARD_PRAYERS
                .filter { prefs.enabledPrayerNotifications.contains(it) }
                .mapNotNull { prayer ->
                    val todayEntry = todaySchedule.entries.firstOrNull { it.prayer == prayer }
                    val tomorrowEntry = tomorrowSchedule.entries.firstOrNull { it.prayer == prayer }
                    val chosen = when {
                        todayEntry != null && (todayEntry.epochMillis - offsetMillis) > nowMillis -> todayEntry
                        tomorrowEntry != null -> tomorrowEntry
                        else -> null
                    } ?: return@mapNotNull null

                    val triggerAt = (chosen.epochMillis - offsetMillis).coerceAtLeast(nowMillis + 1_000L)
                    PrayerAlarmSpec(
                        prayer = prayer,
                        triggerAtMillis = triggerAt,
                        prayerTimeMillis = chosen.epochMillis,
                        formattedPrayerTime = chosen.formattedTime,
                        cityName = city.name,
                        offsetMinutes = prefs.prayerReminderOffsetMinutes.coerceIn(0, 30)
                    )
                }
                .sortedBy { it.triggerAtMillis }
        }

        fun formatNextReminderLabel(spec: PrayerAlarmSpec?, timeZoneId: String, use24HourFormat: Boolean): String {
            if (spec == null) return "No reminders scheduled"
            val pattern = if (use24HourFormat) "HH:mm" else "h:mm a"
            val fmt = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                timeZone = TimeZone.getTimeZone(timeZoneId)
            }
            val triggerTimeStr = fmt.format(Date(spec.triggerAtMillis))
            return if (spec.offsetMinutes > 0) {
                "Next: ${spec.prayer.displayName} alert at $triggerTimeStr (${spec.offsetMinutes}m before ${spec.formattedPrayerTime})"
            } else {
                "Next: ${spec.prayer.displayName} at $triggerTimeStr"
            }
        }
    }
}
