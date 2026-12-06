package com.example.skipthatrope

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.skipthatrope.ui.theme.SkipThatRopeTheme

// The activities of the app
enum class Screen { Login, Home, Workout, History, Detail }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Saves the user's info and last workout on the phone
        val storage = AppStorage(applicationContext)

        setContent {
            SkipThatRopeTheme {
                var screen by rememberSaveable { mutableStateOf(Screen.Login) }
                var userName by remember { mutableStateOf(storage.userName) }
                var weightKg by remember { mutableStateOf(storage.weightKg) }
                var history by remember { mutableStateOf(storage.allWorkouts()) }
                var profileImage by remember { mutableStateOf(ProfileImage.load(applicationContext)) }

                // Which page of the list and which workout are open (kept when going back)
                var historyPage by rememberSaveable { mutableStateOf(0) }
                var selectedIndex by rememberSaveable { mutableStateOf(0) }

                // System back button: Detail -> list, list/workout -> Home
                BackHandler(enabled = screen in listOf(Screen.Workout, Screen.History, Screen.Detail)) {
                    screen = if (screen == Screen.Detail) Screen.History else Screen.Home
                }

                when (screen) {
                    Screen.Login -> LoginScreen(
                        onEnterApp = { screen = Screen.Home },
                    )

                    Screen.Home -> HomeScreen(
                        userName = userName,
                        weightKg = weightKg,
                        lastWorkout = history.firstOrNull(),
                        profileImage = profileImage,
                        onPhotoPicked = { uri ->
                            if (ProfileImage.save(applicationContext, uri)) {
                                profileImage = ProfileImage.load(applicationContext)
                            }
                        },
                        onRemovePhoto = {
                            ProfileImage.delete(applicationContext)
                            profileImage = null
                        },
                        onSaveProfile = { name, weight ->
                            userName = name
                            weightKg = weight
                            storage.userName = name
                            storage.weightKg = weight
                        },
                        onStartWorkout = { screen = Screen.Workout },
                        onMoreInfo = {
                            historyPage = 0
                            screen = Screen.History
                        },
                    )

                    Screen.Workout -> WorkoutScreen(
                        weightKg = weightKg,
                        onFinish = { result ->
                            storage.saveWorkout(result)
                            history = storage.allWorkouts()
                            screen = Screen.Home
                        },
                        onCancel = { screen = Screen.Home },
                    )

                    Screen.History -> HistoryScreen(
                        workouts = history,
                        page = historyPage,
                        onPageChange = { historyPage = it },
                        onOpenWorkout = { index ->
                            selectedIndex = index
                            screen = Screen.Detail
                        },
                        onBackToHome = { screen = Screen.Home },
                    )

                    Screen.Detail -> {
                        val workout = history.getOrNull(selectedIndex)
                        if (workout == null) {
                            screen = Screen.History
                        } else {
                            WorkoutDetailScreen(
                                workout = workout,
                                onBackToList = { screen = Screen.History },
                                onBackToHome = { screen = Screen.Home },
                                onDelete = {
                                    storage.deleteWorkout(selectedIndex)
                                    history = storage.allWorkouts()
                                    screen = Screen.History
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}