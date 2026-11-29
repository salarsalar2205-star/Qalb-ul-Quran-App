package com.example

import android.content.Context
import com.example.data.preferences.PreferencesRepository
import com.example.data.quran.QuranRepository
import com.example.notifications.PrayerNotificationScheduler
import com.example.util.NetworkConnectivityMonitor
import java.io.File

class QalbAppContainer(context: Context) {
    private val appContext = context.applicationContext
    val networkMonitor = NetworkConnectivityMonitor(appContext)
    val preferencesRepository = PreferencesRepository(appContext)
    val quranRepository = QuranRepository(
        context = appContext,
        isOnlineProvider = networkMonitor::isOnline
    )
    val audioCacheDir: File = File(appContext.cacheDir, "quran_audio").apply { mkdirs() }
    val prayerNotificationScheduler = PrayerNotificationScheduler(appContext)
}
