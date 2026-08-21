package com.example

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.CameraSettings
import com.example.data.CameraSettingsDataStore
import com.example.data.model.ProjectEntity
import com.example.ui.components.LizardshotBottomBar
import com.example.ui.navigation.Screen
import com.example.ui.screens.CreativeToolsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProCameraScreen
import com.example.ui.screens.ProjectDetailEditorScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.LizardshotTheme
import com.example.ui.theme.PastelThemePreset
import com.example.ui.viewmodel.CameraViewModel
import com.example.ui.viewmodel.CaptureMode
import com.example.ui.viewmodel.ProjectsViewModel
import com.example.util.NotificationHelper
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val cameraViewModel: CameraViewModel by viewModels()
    private val projectsViewModel: ProjectsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannel(applicationContext)

        val settingsDataStore = CameraSettingsDataStore(applicationContext)

        setContent {
            val settings by settingsDataStore.settingsFlow.collectAsState(initial = CameraSettings())
            val coroutineScope = rememberCoroutineScope()

            // Request full access: Camera, Microphone, Notifications & Storage
            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) { /* Handled gracefully by ViewModels */ }

            LaunchedEffect(Unit) {
                val permissionsToRequest = mutableListOf(
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.RECORD_AUDIO
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionsToRequest.add(android.Manifest.permission.POST_NOTIFICATIONS)
                    permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_IMAGES)
                    permissionsToRequest.add(android.Manifest.permission.READ_MEDIA_VIDEO)
                }
                permissionLauncher.launch(permissionsToRequest.toTypedArray())
            }

            val preset = PastelThemePreset.fromId(settings.pastelTheme)

            LizardshotTheme(
                pastelThemePreset = preset,
                darkTheme = settings.darkTheme
            ) {
                LizardshotApp(
                    cameraViewModel = cameraViewModel,
                    projectsViewModel = projectsViewModel,
                    settings = settings,
                    onUpdateSettings = { block ->
                        coroutineScope.launch {
                            block(settingsDataStore)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun LizardshotApp(
    cameraViewModel: CameraViewModel,
    projectsViewModel: ProjectsViewModel,
    settings: CameraSettings,
    onUpdateSettings: (suspend (CameraSettingsDataStore) -> Unit) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val cameraUiState by cameraViewModel.uiState.collectAsState()
    val projectsList by projectsViewModel.projects.collectAsState()
    val searchQuery by projectsViewModel.searchQuery.collectAsState()
    val selectedFilterTab by projectsViewModel.selectedTab.collectAsState()
    val isGridView by projectsViewModel.isGridView.collectAsState()

    var activeProjectForDetail by remember { mutableStateOf<ProjectEntity?>(null) }
    var selectedHomeMode by remember { mutableStateOf("Video") }

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Projects.route,
        Screen.Tools.route,
        Screen.Settings.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                LizardshotBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onRecordClick = {
                        cameraViewModel.setCaptureMode(CaptureMode.VIDEO)
                        navController.navigate(Screen.Camera.route)
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            NavHost(
                navController = navController,
                startDestination = if (settings.hasCompletedOnboarding) Screen.Home.route else Screen.Welcome.route
            ) {
                composable(Screen.Welcome.route) {
                    WelcomeScreen(
                        onGetStarted = {
                            onUpdateSettings { it.setOnboardingCompleted(true) }
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(Screen.Home.route) {
                    HomeScreen(
                        creations = projectsList,
                        selectedMode = selectedHomeMode,
                        onModeSelected = { mode ->
                            selectedHomeMode = mode
                            if (mode == "Photo") {
                                cameraViewModel.setCaptureMode(CaptureMode.PHOTO)
                            } else {
                                cameraViewModel.setCaptureMode(CaptureMode.VIDEO)
                            }
                        },
                        onStartRecording = {
                            navController.navigate(Screen.Camera.route)
                        },
                        onOpenTools = {
                            navController.navigate(Screen.Tools.route)
                        },
                        onOpenProjects = {
                            navController.navigate(Screen.Projects.route)
                        },
                        onProjectClick = { project ->
                            activeProjectForDetail = project
                            navController.navigate(Screen.ProjectDetail.createRoute(project.id))
                        },
                        onOpenSettings = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }

                composable(Screen.Camera.route) {
                    ProCameraScreen(
                        viewModel = cameraViewModel,
                        uiState = cameraUiState,
                        onBack = { navController.popBackStack() },
                        onOpenGallery = { navController.navigate(Screen.Projects.route) },
                        onOpenSettings = { navController.navigate(Screen.Settings.route) }
                    )
                }

                composable(Screen.Tools.route) {
                    CreativeToolsScreen(
                        onSelectTemplate = { template ->
                            cameraViewModel.setResolution(template.resolution)
                            cameraViewModel.setFrameRate(template.fps)
                            cameraViewModel.setFilter(template.filterName)
                            cameraViewModel.setAspectRatio(template.aspectRatio)
                            navController.navigate(Screen.Camera.route)
                        },
                        onSelectFilter = { preset ->
                            cameraViewModel.setFilter(preset.name)
                            navController.navigate(Screen.Camera.route)
                        },
                        onSelectEffect = { effectName ->
                            if (effectName == "Slow Motion") {
                                cameraViewModel.setFrameRate(60)
                            }
                            navController.navigate(Screen.Camera.route)
                        },
                        onOpenSettings = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }

                composable(Screen.Projects.route) {
                    ProjectsScreen(
                        viewModel = projectsViewModel,
                        projects = projectsList,
                        searchQuery = searchQuery,
                        selectedTab = selectedFilterTab,
                        isGridView = isGridView,
                        onProjectClick = { project ->
                            activeProjectForDetail = project
                            navController.navigate(Screen.ProjectDetail.createRoute(project.id))
                        },
                        onOpenSettings = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }

                composable(
                    route = Screen.ProjectDetail.route,
                    arguments = listOf(navArgument("projectId") { type = NavType.LongType })
                ) { backStackEntry ->
                    val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
                    val project = projectsList.find { it.id == projectId } ?: activeProjectForDetail
                    if (project != null) {
                        ProjectDetailEditorScreen(
                            project = project,
                            viewModel = projectsViewModel,
                            onBack = { navController.popBackStack() },
                            onUpdateProject = { updated ->
                                projectsViewModel.updateProject(updated)
                            }
                        )
                    }
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                        onToggleDarkTheme = { dark ->
                            onUpdateSettings { it.toggleDarkTheme(dark) }
                        },
                        onSelectPastelTheme = { themeId ->
                            onUpdateSettings { it.updatePastelTheme(themeId) }
                        },
                        onToggleStabilization = { enabled ->
                            onUpdateSettings { it.toggleStabilization(enabled) }
                        },
                        onToggleGrid = { enabled ->
                            onUpdateSettings { it.toggleGrid(enabled) }
                        },
                        onToggleLevel = { enabled ->
                            onUpdateSettings { it.toggleLevel(enabled) }
                        },
                        onToggleSaveToGallery = { enabled ->
                            onUpdateSettings { it.toggleSaveToGallery(enabled) }
                        },
                        onToggleShutterSound = { enabled ->
                            onUpdateSettings { it.toggleShutterSound(enabled) }
                        },
                        onSetResolution = { res ->
                            onUpdateSettings { it.updateResolution(res) }
                        },
                        onSetFrameRate = { fps ->
                            onUpdateSettings { it.updateFrameRate(fps) }
                        },
                        onSetAudioQuality = { qual ->
                            onUpdateSettings { it.updateAudioQuality(qual) }
                        },
                        onSetVideoBitrate = { bitrate ->
                            onUpdateSettings { it.updateVideoBitrate(bitrate) }
                        },
                        onSetAudioChannels = { channels ->
                            onUpdateSettings { it.updateAudioChannels(channels) }
                        },
                        onSetAudioSampleRate = { sampleRate ->
                            onUpdateSettings { it.updateAudioSampleRate(sampleRate) }
                        },
                        onToggleWindNoiseReduction = { enabled ->
                            onUpdateSettings { it.toggleWindNoiseReduction(enabled) }
                        },
                        onSetShutterSoundType = { soundType ->
                            onUpdateSettings { it.updateShutterSoundType(soundType) }
                        },
                        onToggleHdrVideo = { enabled ->
                            onUpdateSettings { it.toggleHdrVideo(enabled) }
                        }
                    )
                }
            }
        }
    }
}
