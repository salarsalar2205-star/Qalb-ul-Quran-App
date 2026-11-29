package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.prayer.PrayerName
import com.example.data.preferences.PreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != PrayerNotificationScheduler.ACTION_PRAYER_REMINDER) return

        val prayerNameRaw = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_PRAYER_NAME) ?: return
        val prayer = PrayerName.entries.find { it.name == prayerNameRaw } ?: return
        val cityName = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_CITY_NAME).orEmpty().ifBlank { "Your City" }
        val formattedTime = intent.getStringExtra(PrayerNotificationScheduler.EXTRA_FORMATTED_TIME).orEmpty()
        val offsetMinutes = intent.getIntExtra(PrayerNotificationScheduler.EXTRA_OFFSET_MINUTES, 0)

        val scheduler = PrayerNotificationScheduler(context.applicationContext)
        scheduler.showPrayerNotification(
            prayer = prayer,
            cityName = cityName,
            formattedPrayerTime = formattedTime,
            offsetMinutes = offsetMinutes
        )

        val pendingResult = goAsync()
        val repository = PreferencesRepository(context.applicationContext)
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val prefs = repository.preferencesFlow.first()
                scheduler.rescheduleFromPreferences(prefs)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
