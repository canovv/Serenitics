package com.Srenitics.projectpab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.Srenitics.projectpab.data.SereniticsRepository
import com.Srenitics.projectpab.ui.home.HomeScreen
import com.Srenitics.projectpab.ui.login.LoginScreen
import com.Srenitics.projectpab.ui.login.RegisterScreen
import com.Srenitics.projectpab.ui.mood.AddMoodScreen
import com.Srenitics.projectpab.ui.chat.ChatScreen
import com.Srenitics.projectpab.ui.sleep.AddSleepScreen
import com.Srenitics.projectpab.ui.sleep.EditSleepScreen
import com.Srenitics.projectpab.ui.splash.SereniticsSplashScreen
import com.Srenitics.projectpab.ui.stats.StatsScreen
import com.Srenitics.projectpab.data.SleepRecordEntity
import com.Srenitics.projectpab.ui.history.HistoryScreenNew
import com.Srenitics.projectpab.ui.profile.ProfileScreen
import com.Srenitics.projectpab.ui.theme.ProjectPABTheme
import com.Srenitics.projectpab.ui.welcome.WelcomeScreen
import com.Srenitics.projectpab.ui.components.BottomNavigationBar
import com.Srenitics.projectpab.ui.notifications.NotificationScreen
import com.Srenitics.projectpab.ui.settings.SettingsScreen
import kotlinx.coroutines.delay

// Enum untuk daftar status layar agar rapi
enum class AppScreen {
    SPLASH,
    WELCOME,
    LOGIN,
    REGISTER,
    HOME,
    ADD_SLEEP,
    ADD_MOOD,
    STATS,
    HISTORY,
    PROFILE,
    EDIT_SLEEP,
    CHAT,
    NOTIFICATIONS,
    SETTINGS
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProjectPABTheme {
                val context = LocalContext.current
                val repository = remember { SereniticsRepository.getInstance(context) }

                var currentScreen by remember { mutableStateOf(AppScreen.SPLASH) }
                var sleepRecordToEdit by remember { mutableStateOf<SleepRecordEntity?>(null) }

                // LaunchedEffect to check login status once
                LaunchedEffect(Unit) {
                    delay(3000) // Splash screen delay
                    currentScreen = if (repository.isLoggedIn()) {
                        AppScreen.HOME
                    } else {
                        AppScreen.WELCOME
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentScreen in listOf(AppScreen.HOME, AppScreen.STATS, AppScreen.HISTORY, AppScreen.PROFILE)) {
                            BottomNavigationBar(
                                currentScreen = currentScreen,
                                onHomeClick = { currentScreen = AppScreen.HOME },
                                onStatsClick = { currentScreen = AppScreen.STATS },
                                onHistoryClick = { currentScreen = AppScreen.HISTORY },
                                onProfileClick = { currentScreen = AppScreen.PROFILE }
                            )
                        }
                    }
                ) { paddingValues ->

                    when (currentScreen) {
                        AppScreen.SPLASH -> {
                            SereniticsSplashScreen(onTimeout = { /* Handled by LaunchedEffect */ })
                        }
                        AppScreen.WELCOME -> {
                            WelcomeScreen(
                                onGetStartedClick = {
                                    currentScreen = AppScreen.LOGIN
                                }
                            )
                        }
                        AppScreen.LOGIN -> {
                            LoginScreen(
                                onLoginSuccess = { currentScreen = AppScreen.HOME },
                                onRegisterClick = { currentScreen = AppScreen.REGISTER }
                            )
                        }
                        AppScreen.REGISTER -> {
                            RegisterScreen(
                                onRegisterSuccess = { currentScreen = AppScreen.LOGIN },
                                onLoginClick = { currentScreen = AppScreen.LOGIN }
                            )
                        }
                        AppScreen.HOME -> {
                            HomeScreen(
                                paddingValues = paddingValues,
                                onAddSleepClick = { currentScreen = AppScreen.ADD_SLEEP },
                                onAddMoodClick = { currentScreen = AppScreen.ADD_SLEEP },
                                onStatsClick = { currentScreen = AppScreen.STATS },
                                onHistoryClick = { currentScreen = AppScreen.HISTORY },
                                onProfileClick = { currentScreen = AppScreen.PROFILE },
                                onChatClick = { currentScreen = AppScreen.CHAT },
                                onNotificationClick = { currentScreen = AppScreen.NOTIFICATIONS },
                                onSettingsClick = { currentScreen = AppScreen.SETTINGS }
                            )
                        }
                        AppScreen.ADD_SLEEP -> {
                            val calendar = java.util.Calendar.getInstance()
                            AddSleepScreen(
                                initialBedHour = calendar.get(java.util.Calendar.HOUR_OF_DAY),
                                initialBedMinute = calendar.get(java.util.Calendar.MINUTE),
                                onBackClick = { currentScreen = AppScreen.HOME },
                                onSaved = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.ADD_MOOD -> {
                            AddMoodScreen(
                                onBackClick = { currentScreen = AppScreen.HOME },
                                onSaved = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.STATS -> {
                            StatsScreen(
                                paddingValues = paddingValues,
                                onBackClick = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.HISTORY -> {
                            HistoryScreenNew(
                                onEditClick = { record ->
                                    sleepRecordToEdit = record
                                    currentScreen = AppScreen.EDIT_SLEEP
                                }
                            )
                        }
                        AppScreen.EDIT_SLEEP -> {
                            sleepRecordToEdit?.let { record ->
                                EditSleepScreen(
                                    record = record,
                                    onBackClick = { currentScreen = AppScreen.HISTORY },
                                    onSaved = { currentScreen = AppScreen.HISTORY }
                                )
                            }
                        }
                        AppScreen.PROFILE -> {
                            ProfileScreen(paddingValues = paddingValues)
                        }
                        AppScreen.CHAT -> {
                            ChatScreen(
                                onBackClick = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.NOTIFICATIONS -> {
                            NotificationScreen(
                                onBackClick = { currentScreen = AppScreen.HOME }
                            )
                        }
                        AppScreen.SETTINGS -> {
                            SettingsScreen(
                                onBackClick = { currentScreen = AppScreen.HOME },
                                onLogout = { currentScreen = AppScreen.LOGIN }
                            )
                        }
                    }
                }
            }
        }
    }
}