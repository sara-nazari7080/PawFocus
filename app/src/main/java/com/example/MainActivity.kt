package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.PawFocusDatabase
import com.example.data.local.PreferencesStore
import com.example.data.repository.LocalPawFocusRepository
import com.example.ui.screens.GardenScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.PawFocusTheme
import com.example.ui.viewmodel.PawFocusViewModel

const val ROUTE_HOME = "home"
const val ROUTE_TASKS = "tasks"
const val ROUTE_GARDEN = "garden"
const val ROUTE_STATS = "stats"
const val ROUTE_SETTINGS = "settings"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val Destinations = listOf(
    NavDestination(ROUTE_HOME, R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    NavDestination(ROUTE_TASKS, R.string.nav_tasks, Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
    NavDestination(ROUTE_GARDEN, R.string.nav_garden, Icons.Rounded.Pets, Icons.Outlined.Pets),
    NavDestination(ROUTE_STATS, R.string.nav_stats, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    NavDestination(ROUTE_SETTINGS, R.string.nav_settings, Icons.Rounded.Settings, Icons.Outlined.Settings),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PawFocusApp()
        }
    }
}

@Composable
fun PawFocusApp() {
    val viewModel: PawFocusViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = PawFocusDatabase.getInstance(app)
                val prefsStore = PreferencesStore(app)
                val repo = LocalPawFocusRepository(
                    taskDao = db.taskDao(),
                    sessionDao = db.focusSessionDao(),
                    prefsStore = prefsStore,
                )
                PawFocusViewModel(
                    repository = repo,
                    appContext = app.applicationContext,
                )
            }
        }
    )

    val prefs by viewModel.preferencesState.collectAsStateWithLifecycle()
    val onboardingCompleted by viewModel.onboardingCompletedState.collectAsStateWithLifecycle()
    val tasks by viewModel.tasksState.collectAsStateWithLifecycle()
    val sessions by viewModel.sessionsState.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val puppyActivity by viewModel.puppyActivity.collectAsStateWithLifecycle()
    val stats by viewModel.statsState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    PawFocusTheme(backgroundTheme = prefs.backgroundTheme) {
        val extended = PawFocusTheme.colors
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOME

        fun navigateTo(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        AnimatedContent(
            targetState = onboardingCompleted,
            transitionSpec = {
                fadeIn(animationSpec = tween(320)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "onboarding_gate",
        ) { completedState ->
            when (completedState) {
                null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(extended.canvasTop)
                    )
                }
                false -> {
                    WelcomeScreen(
                        prefs = prefs,
                        petReactionTick = timerState.petReactionTick,
                        onPetPuppy = viewModel::petPuppy,
                        onGetStarted = viewModel::completeOnboarding,
                    )
                }
                true -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = extended.canvasTop,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useNavRail) {
                        Surface(
                            color = extended.cardIvory,
                            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                            border = BorderStroke(1.8.dp, extended.outline),
                        ) {
                            NavigationBar(
                                containerColor = extended.cardIvory,
                                tonalElevation = 0.dp,
                            ) {
                                Destinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.onSurface,
                                            selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                            indicatorColor = extended.dustyPinkSoft,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                maxLines = 1,
                                            )
                                        },
                                        modifier = Modifier.testTag("nav_${dest.route}"),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = extended.cardIvory,
                        ) {
                            Destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.onSurface,
                                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                        indicatorColor = extended.dustyPinkSoft,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag("nav_${dest.route}"),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_HOME,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            composable(ROUTE_HOME) {
                                HomeScreen(
                                    prefs = prefs,
                                    timerState = timerState,
                                    puppyActivity = puppyActivity,
                                    tasks = tasks,
                                    stats = stats,
                                    onSelectSessionType = viewModel::selectSessionType,
                                    onStartOrResume = viewModel::startOrResumeTimer,
                                    onPause = viewModel::pauseTimer,
                                    onReset = viewModel::resetTimer,
                                    onPetPuppy = viewModel::petPuppy,
                                    onSelectTask = viewModel::selectActiveTask,
                                    onDismissCelebration = viewModel::dismissCelebration,
                                )
                            }
                            composable(ROUTE_TASKS) {
                                TasksScreen(
                                    tasks = tasks,
                                    selectedTaskId = timerState.selectedTaskId,
                                    onAddTask = viewModel::addTask,
                                    onUpdateTask = viewModel::updateTask,
                                    onToggleCompleted = viewModel::toggleTaskCompleted,
                                    onDeleteTask = viewModel::deleteTask,
                                    onFocusTask = { task ->
                                        viewModel.selectActiveTask(task.id)
                                        navigateTo(ROUTE_HOME)
                                    },
                                )
                            }
                            composable(ROUTE_GARDEN) {
                                GardenScreen(
                                    prefs = prefs,
                                    petReactionTick = timerState.petReactionTick,
                                    onPetPuppy = viewModel::petPuppy,
                                    onUnlockOrEquipAccessory = viewModel::unlockOrEquipAccessory,
                                    onUnlockOrEquipOutfit = viewModel::unlockOrEquipOutfit,
                                    onUnlockOrToggleDecoration = viewModel::unlockOrToggleDecoration,
                                    onUnlockOrEquipRoom = viewModel::unlockOrEquipRoom,
                                )
                            }
                            composable(ROUTE_STATS) {
                                StatsScreen(
                                    stats = stats,
                                    sessions = sessions,
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    prefs = prefs,
                                    onSaveSettings = viewModel::updateSettings,
                                    onPreviewSound = viewModel::previewSound,
                                )
                            }
                        }
                    }
                }
            }
        }
                }
            }
        }
    }
}
