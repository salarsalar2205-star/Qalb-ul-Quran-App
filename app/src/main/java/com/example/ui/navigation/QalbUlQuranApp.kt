package com.example.ui.navigation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RadioButtonChecked
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.QalbAppContainer
import com.example.ui.components.GoldHairlineDivider
import com.example.ui.prayer.PrayerAndQiblaScreen
import com.example.ui.prayer.PrayerViewModel
import com.example.ui.preferences.PreferencesScreen
import com.example.ui.preferences.PreferencesViewModel
import com.example.ui.privacy.PrivacyPolicyScreen
import com.example.ui.quran.BookmarksScreen
import com.example.ui.quran.QuranDirectoryScreen
import com.example.ui.quran.QuranViewModel
import com.example.ui.quran.SurahReaderScreen
import com.example.ui.tasbeeh.TasbeehScreen
import com.example.ui.tasbeeh.TasbeehViewModel
import com.example.ui.theme.RichGold
import com.example.ui.theme.WarmCreamCard

const val ROUTE_QURAN = "quran"
const val ROUTE_BOOKMARKS = "bookmarks"
const val ROUTE_SURAH_READER = "surah_reader/{surahNumber}?ayah={ayahNumber}"
const val ROUTE_PRIVACY_POLICY = "privacy_policy"
const val ROUTE_TASBEEH = "tasbeeh"
const val ROUTE_PRAYER = "prayer"
const val ROUTE_PREFERENCES = "preferences"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopTabs = listOf(
    NavTab(
        route = ROUTE_QURAN,
        label = "Quran",
        selectedIcon = Icons.AutoMirrored.Rounded.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
        testTag = "nav_tab_quran"
    ),
    NavTab(
        route = ROUTE_BOOKMARKS,
        label = "Bookmarks",
        selectedIcon = Icons.Rounded.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_tab_bookmarks"
    ),
    NavTab(
        route = ROUTE_TASBEEH,
        label = "Tasbeeh",
        selectedIcon = Icons.Rounded.RadioButtonChecked,
        unselectedIcon = Icons.Outlined.RadioButtonChecked,
        testTag = "nav_tab_tasbeeh"
    ),
    NavTab(
        route = ROUTE_PRAYER,
        label = "Prayer",
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_prayer"
    ),
    NavTab(
        route = ROUTE_PREFERENCES,
        label = "Profile",
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_tab_preferences"
    )
)

@Composable
fun QalbUlQuranApp(
    appContainer: QalbAppContainer
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isSubScreenRoute = currentDestination?.route == ROUTE_SURAH_READER ||
        currentDestination?.route == ROUTE_PRIVACY_POLICY

    val quranViewModel: QuranViewModel = viewModel(
        factory = QuranViewModel.Factory(
            quranRepository = appContainer.quranRepository,
            preferencesRepository = appContainer.preferencesRepository,
            networkMonitor = appContainer.networkMonitor,
            audioCacheDir = appContainer.audioCacheDir
        )
    )
    val tasbeehViewModel: TasbeehViewModel = viewModel(
        factory = TasbeehViewModel.Factory(appContainer.preferencesRepository)
    )
    val prayerViewModel: PrayerViewModel = viewModel(
        factory = PrayerViewModel.Factory(
            appContainer.preferencesRepository,
            appContainer.prayerNotificationScheduler
        )
    )
    val preferencesViewModel: PreferencesViewModel = viewModel(
        factory = PreferencesViewModel.Factory(appContainer.preferencesRepository)
    )

    val navigateToTopTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail && !isSubScreenRoute) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        GoldHairlineDivider(alpha = 0.25f)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            TopTabs.forEach { tab ->
                                val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = RichGold,
                                        selectedTextColor = WarmCreamCard,
                                        indicatorColor = WarmCreamCard,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(tab.testTag)
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && !isSubScreenRoute) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        TopTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RichGold,
                                    selectedTextColor = WarmCreamCard,
                                    indicatorColor = WarmCreamCard,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_QURAN,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(ROUTE_QURAN) {
                        QuranDirectoryScreen(
                            viewModel = quranViewModel,
                            onOpenSurah = { surahNumber ->
                                navController.navigate("surah_reader/$surahNumber?ayah=0")
                            },
                            onOpenPrayerTimes = {
                                navigateToTopTab(ROUTE_PRAYER)
                            },
                            onOpenPrivacyPolicy = {
                                navController.navigate(ROUTE_PRIVACY_POLICY)
                            }
                        )
                    }

                    composable(ROUTE_BOOKMARKS) {
                        BookmarksScreen(
                            viewModel = quranViewModel,
                            onOpenAyah = { surahNumber, ayahNumber ->
                                navController.navigate("surah_reader/$surahNumber?ayah=$ayahNumber")
                            },
                            onBrowseSurahs = {
                                navigateToTopTab(ROUTE_QURAN)
                            }
                        )
                    }

                    composable(
                        route = ROUTE_SURAH_READER,
                        arguments = listOf(
                            navArgument("surahNumber") { type = NavType.IntType },
                            navArgument("ayahNumber") {
                                type = NavType.IntType
                                defaultValue = 0
                            }
                        )
                    ) { entry ->
                        val surahNumber = entry.arguments?.getInt("surahNumber") ?: 1
                        val ayahNumber = entry.arguments?.getInt("ayahNumber") ?: 0
                        SurahReaderScreen(
                            surahNumber = surahNumber,
                            initialAyahNumber = ayahNumber,
                            viewModel = quranViewModel,
                            onBack = { navController.popBackStack() },
                            onNavigateToSurah = { targetSurah ->
                                navController.navigate("surah_reader/$targetSurah?ayah=0") {
                                    popUpTo(ROUTE_SURAH_READER) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(ROUTE_PRIVACY_POLICY) {
                        PrivacyPolicyScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_TASBEEH) {
                        TasbeehScreen(viewModel = tasbeehViewModel)
                    }

                    composable(ROUTE_PRAYER) {
                        PrayerAndQiblaScreen(viewModel = prayerViewModel)
                    }

                    composable(ROUTE_PREFERENCES) {
                        PreferencesScreen(viewModel = preferencesViewModel)
                    }
                }
            }
        }
    }
}
