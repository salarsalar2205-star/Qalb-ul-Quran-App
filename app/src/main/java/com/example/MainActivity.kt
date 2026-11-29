package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.preferences.AppPreferences
import com.example.ui.navigation.QalbUlQuranApp
import com.example.ui.theme.QalbUlQuranTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: QalbAppContainer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        appContainer = QalbAppContainer(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            val prefs by appContainer.preferencesRepository.preferencesFlow
                .collectAsStateWithLifecycle(initialValue = AppPreferences())

            LaunchedEffect(
                prefs.selectedCityId,
                prefs.useCustomLocation,
                prefs.customLocationName,
                prefs.customLatitude,
                prefs.customLongitude,
                prefs.customTimezoneId,
                prefs.calculationMethod,
                prefs.asrMethod,
                prefs.use24HourFormat,
                prefs.prayerNotificationsEnabled,
                prefs.enabledPrayerNotifications,
                prefs.prayerReminderOffsetMinutes
            ) {
                appContainer.prayerNotificationScheduler.rescheduleFromPreferences(prefs)
            }

            val isDark = when (prefs.themeMode) {
                ThemeMode.CREAM_GOLD -> true
                ThemeMode.DARK_OBSIDIAN -> true
                ThemeMode.SYSTEM -> true
            }

            LaunchedEffect(isDark) {
                if (isDark) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                        navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    )
                }
            }

            QalbUlQuranTheme(
                themeMode = prefs.themeMode,
                accentStyle = prefs.accentStyle
            ) {
                QalbUlQuranApp(appContainer = appContainer)
            }
        }
    }
}
