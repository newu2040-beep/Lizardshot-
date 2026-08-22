package com.example.ui.screens

import android.content.Context
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.R
import com.example.camera.rememberDeviceRollAngle
import com.example.ui.components.SegmentedModeTabs
import com.example.ui.theme.AccentGold
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentRed
import com.example.ui.theme.LizardshotPrimaryGradient
import com.example.ui.viewmodel.CameraUiState
import com.example.ui.viewmodel.CameraViewModel
import com.example.ui.viewmodel.CaptureMode
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProCameraScreen(
    viewModel: CameraViewModel,
    uiState: CameraUiState,
    onBack: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val hapticFeedback = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }

    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }
    var showRatioPicker by remember { mutableStateOf(false) }
    var batteryLevel by remember { mutableStateOf(100) }
    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val filter = android.content.IntentFilter(android.content.Intent.ACTION_BATTERY_CHANGED)
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(context: android.content.Context, intent: android.content.Intent) {
                val level = intent.getIntExtra(android.os.BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(android.os.BatteryManager.EXTRA_SCALE, -1)
                if (level != -1 && scale != -1) {
                    batteryLevel = (level * 100 / scale.toFloat()).toInt()
                }
            }
        }
        context.registerReceiver(receiver, filter)

        while (true) {
            val format = java.text.SimpleDateFormat("hh:mm a • MMM dd", java.util.Locale.getDefault())
            currentTime = format.format(java.util.Date())
            kotlinx.coroutines.delay(1000)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[android.Manifest.permission.CAMERA] == true
        hasAudioPermission = permissions[android.Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.RECORD_AUDIO
            )
        )
    }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearStatusMessage()
        }
    }

    val rollAngle by rememberDeviceRollAngle()
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var showFocusRing by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "recording_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recording_scale"
    )

    val supportedAspectRatios = listOf(
        "16:9" to "16:9 (Widescreen)",
        "9:16" to "9:16 (Reels/Shorts)",
        "1:1" to "1:1 (Square)",
        "4:3" to "4:3 (Standard)",
        "3:4" to "3:4 (Portrait)",
        "2.39:1" to "2.39:1 (Cinematic)",
        "Full" to "Full Screen"
    )

    val ratioMultiplier = when (uiState.aspectRatio) {
        "9:16" -> 9f / 16f
        "1:1" -> 1f
        "4:3" -> 4f / 3f
        "3:4" -> 3f / 4f
        "2.39:1" -> 2.39f
        "Full" -> null
        else -> 16f / 9f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("pro_camera_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top App Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("camera_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Aspect Ratio Quick Badge
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showRatioPicker = true }
                        .testTag("camera_aspect_ratio_badge"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "Aspect Ratio",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = uiState.aspectRatio,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                // Top Controls: Timer, HDR, Settings
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Timer Button
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { viewModel.cycleTimer() }
                            .testTag("camera_timer_toggle"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (uiState.timerDuration > 0) AccentGold else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (uiState.timerDuration > 0) "${uiState.timerDuration}s" else "Timer",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (uiState.timerDuration > 0) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }

                    // Settings Button
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("camera_settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Mode Selector: Video vs Photo (only when not recording)
            if (!uiState.isRecording) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 2.dp)
                ) {
                    SegmentedModeTabs(
                        selectedTab = if (uiState.captureMode == CaptureMode.VIDEO) "Video" else "Photo",
                        tabs = listOf(
                            "Video" to Icons.Outlined.Videocam,
                            "Photo" to Icons.Outlined.PhotoCamera
                        ),
                        onTabSelected = { mode ->
                            viewModel.setCaptureMode(
                                if (mode == "Video") CaptureMode.VIDEO else CaptureMode.PHOTO
                            )
                        }
                    )
                }
            }

            // Camera Viewfinder Canvas / Container with Ratio Masking & Live Color Temperature / Exposure Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black)
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Aspect Ratio Masking Box
                Box(
                    modifier = if (ratioMultiplier != null) {
                        Modifier
                            .fillMaxSize()
                            .aspectRatio(ratioMultiplier, matchHeightConstraintsFirst = false)
                    } else {
                        Modifier.fillMaxSize()
                    },
                    contentAlignment = Alignment.Center
                ) {
                    // Live CameraX Preview Surface
                    if (hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                }

                                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                                cameraProviderFuture.addListener({
                                    try {
                                        val cameraProvider = cameraProviderFuture.get()

                                        val preview = Preview.Builder().build().also {
                                            it.setSurfaceProvider(previewView.surfaceProvider)
                                        }

                                        val quality = when (uiState.resolution) {
                                            "4K" -> Quality.UHD
                                            "1080p" -> Quality.FHD
                                            "720p" -> Quality.HD
                                            else -> Quality.FHD
                                        }
                                        val qualitySelector = QualitySelector.from(
                                            quality,
                                            androidx.camera.video.FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
                                        )

                                        val recorder = Recorder.Builder()
                                            .setQualitySelector(qualitySelector)
                                            .setExecutor(ContextCompat.getMainExecutor(ctx))
                                            .build()

                                        val videoCapture = VideoCapture.withOutput(recorder)
                                        viewModel.videoCapture = videoCapture

                                        val imageCapture = ImageCapture.Builder()
                                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                            .build()
                                        viewModel.imageCapture = imageCapture

                                        val cameraSelector = CameraSelector.Builder()
                                            .requireLensFacing(uiState.lensFacing)
                                            .build()

                                        cameraProvider.unbindAll()
                                        val camera = cameraProvider.bindToLifecycle(
                                            lifecycleOwner,
                                            cameraSelector,
                                            preview,
                                            videoCapture,
                                            imageCapture
                                        )

                                        viewModel.cameraControl = camera.cameraControl
                                        viewModel.updateCameraInfo(camera.cameraInfo)
                                    } catch (e: Exception) {
                                        Log.e("ProCamera", "Binding failed", e)
                                    }
                                }, ContextCompat.getMainExecutor(ctx))

                                previewView
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        focusPoint = offset
                                        showFocusRing = true
                                        viewModel.onFocusTap(offset.x, offset.y, size.width.toFloat(), size.height.toFloat())
                                    }
                                }
                        )
                    } else {
                        // Simulation Backdrop
                        Image(
                            painter = painterResource(id = R.drawable.thumb_mountains),
                            contentDescription = "Camera Simulation",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    // Live Exposure Brightness Compensation Overlay Simulation
                    if (uiState.exposureEv != 0f) {
                        val ev = uiState.exposureEv
                        val isBright = ev > 0f
                        val alpha = if (isBright) {
                            (ev / 4f * 0.35f).coerceIn(0f, 0.42f)
                        } else {
                            (abs(ev) / 4f * 0.55f).coerceIn(0f, 0.65f)
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (isBright) Color.White.copy(alpha = alpha) else Color.Black.copy(alpha = alpha))
                        )
                    }

                    // Live Color Temperature Kelvin Overlay (Warm Golden Sunset / Cool Ice Blue)
                    if (uiState.colorTemperatureKelvin != 5500) {
                        val k = uiState.colorTemperatureKelvin
                        if (k > 5500) {
                            // Warm Golden Amber Tint
                            val factor = ((k - 5500) / 3000f).coerceIn(0f, 1f)
                            val alpha = (factor * 0.34f).coerceIn(0f, 0.38f)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFFFF9800).copy(alpha = alpha * 1.1f),
                                                Color(0xFFFF5722).copy(alpha = alpha * 0.75f)
                                            )
                                        )
                                    )
                            )
                        } else {
                            // Cool Cyan Ice Tint
                            val factor = ((5500 - k) / 3000f).coerceIn(0f, 1f)
                            val alpha = (factor * 0.34f).coerceIn(0f, 0.38f)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color(0xFF00B4D8).copy(alpha = alpha * 1.1f),
                                                Color(0xFF0077B6).copy(alpha = alpha * 0.75f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    // Live Filter Gradient / Shader Overlay
                    if (uiState.selectedFilter != "None") {
                        val filterPreset = com.example.creative.CreativeToolsData.filterPresets.find {
                            it.name.equals(uiState.selectedFilter, ignoreCase = true)
                        }
                        if (filterPreset != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                filterPreset.previewColorStart.copy(alpha = 0.30f),
                                                filterPreset.previewColorEnd.copy(alpha = 0.22f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    // Aesthetic Frames Overlay
                    if (uiState.selectedFrame != "None") {
                        val framePreset = com.example.creative.CreativeToolsData.framePresets.find {
                            it.name.equals(uiState.selectedFrame, ignoreCase = true)
                        }
                        if (framePreset != null) {
                            when (framePreset.type) {
                                com.example.creative.FrameType.POLAROID -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(bottom = 80.dp)
                                            .border(16.dp, Color(0xFFF9F6F0))
                                            .border(17.dp, Color(0xFFE6E2D8))
                                    )
                                }
                                com.example.creative.FrameType.FILM_ROLL -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .border(24.dp, Color.Black)
                                    ) {
                                        // Film sprocket holes (simulated with dashed border / dots along edge)
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            for (y in 20..size.height.toInt() step 50) {
                                                drawRoundRect(color = Color.White.copy(alpha = 0.9f), topLeft = androidx.compose.ui.geometry.Offset(8.dp.toPx(), y.toFloat()), size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 16.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                                                drawRoundRect(color = Color.White.copy(alpha = 0.9f), topLeft = androidx.compose.ui.geometry.Offset(size.width - 16.dp.toPx(), y.toFloat()), size = androidx.compose.ui.geometry.Size(8.dp.toPx(), 16.dp.toPx()), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()))
                                            }
                                        }
                                    }
                                }
                                com.example.creative.FrameType.CUTE_HEARTS -> {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            // Top Left Heart
                                            drawCircle(color = Color(0xFFFF7597).copy(alpha = 0.6f), radius = 20.dp.toPx(), center = androidx.compose.ui.geometry.Offset(40.dp.toPx(), 40.dp.toPx()))
                                            // Top Right Heart
                                            drawCircle(color = Color(0xFFFF7597).copy(alpha = 0.6f), radius = 15.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width - 40.dp.toPx(), 60.dp.toPx()))
                                            // Bottom Left Heart
                                            drawCircle(color = Color(0xFFFF7597).copy(alpha = 0.6f), radius = 25.dp.toPx(), center = androidx.compose.ui.geometry.Offset(50.dp.toPx(), size.height - 60.dp.toPx()))
                                            // Bottom Right Heart
                                            drawCircle(color = Color(0xFFFF7597).copy(alpha = 0.6f), radius = 18.dp.toPx(), center = androidx.compose.ui.geometry.Offset(size.width - 50.dp.toPx(), size.height - 80.dp.toPx()))
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .border(4.dp, Color(0xFFFF7597).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                        )
                                    }
                                }
                                com.example.creative.FrameType.NEON_GLOW -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .border(4.dp, Color(0xFFFF007F).copy(alpha = 0.8f))
                                            .border(8.dp, Color(0xFF00F0FF).copy(alpha = 0.3f))
                                    )
                                }
                                com.example.creative.FrameType.CINEMATIC_BARS -> {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth().weight(0.12f).background(Color.Black))
                                        Spacer(modifier = Modifier.weight(0.76f))
                                        Box(modifier = Modifier.fillMaxWidth().weight(0.12f).background(Color.Black))
                                    }
                                }
                                else -> {}
                            }
                        }
                    }

                    // Battery and Time HUD
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 10.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Surface(
                            color = Color.Black.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (batteryLevel > 20) "🔋" else "🪫",
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = "$batteryLevel%  |  $currentTime",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Grid 3x3 Overlay
                    if (uiState.isGridOn) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 1.dp.toPx()
                            val color = Color.White.copy(alpha = 0.35f)
                            val w = size.width
                            val h = size.height

                            drawLine(color, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = stroke)
                            drawLine(color, Offset(2 * w / 3f, 0f), Offset(2 * w / 3f, h), strokeWidth = stroke)
                            drawLine(color, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = stroke)
                            drawLine(color, Offset(0f, 2 * h / 3f), Offset(w, 2 * h / 3f), strokeWidth = stroke)
                        }
                    }

                    // Digital Horizon Level Indicator
                    if (uiState.isLevelOn) {
                        val isLevel = abs(rollAngle) < 1.5f
                        val levelColor = if (isLevel) AccentGreen else Color.White.copy(alpha = 0.8f)

                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(width = 120.dp, height = 24.dp)
                                .rotate(rollAngle),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val centerY = size.height / 2f
                                drawLine(
                                    color = levelColor,
                                    start = Offset(0f, centerY),
                                    end = Offset(36f, centerY),
                                    strokeWidth = 2.5.dp.toPx()
                                )
                                drawCircle(
                                    color = levelColor,
                                    radius = 3.dp.toPx(),
                                    center = Offset(size.width / 2f, centerY)
                                )
                                drawLine(
                                    color = levelColor,
                                    start = Offset(size.width - 36f, centerY),
                                    end = Offset(size.width, centerY),
                                    strokeWidth = 2.5.dp.toPx()
                                )
                            }
                        }
                    }

                    // Tap-to-Focus Ring Animation
                    if (showFocusRing && focusPoint != null) {
                        val p = focusPoint!!
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = AccentGold,
                                radius = 28.dp.toPx(),
                                center = p,
                                style = Stroke(width = 2.dp.toPx())
                            )
                        }
                    }
                }

                // Top Viewfinder HUD Strip (Resolution, Live EV Pill, Live Temp Pill, Live Mic Pill, Timer/Status)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Format & FPS Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${uiState.resolution} • ${uiState.frameRate}fps",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Center Interactive Status Badges (EV, Temp, Audio Mic)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        // Live Exposure EV Pill
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.setActiveControlPanel("exposure") }
                                .testTag("hud_exposure_pill"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (uiState.activeControlPanel == "exposure") Color(0xFFFFB74D) else Color.Black.copy(alpha = 0.65f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = "EV Brightness",
                                    tint = if (uiState.activeControlPanel == "exposure") Color.Black else AccentGold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${if (uiState.exposureEv >= 0) "+" else ""}${"%.1f".format(uiState.exposureEv)} EV",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.activeControlPanel == "exposure") Color.Black else Color.White
                                )
                            }
                        }

                        // Live Color Temperature Kelvin Pill
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.setActiveControlPanel("temperature") }
                                .testTag("hud_temperature_pill"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (uiState.activeControlPanel == "temperature") Color(0xFF80D8FF) else Color.Black.copy(alpha = 0.65f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Thermostat,
                                    contentDescription = "WB Temperature",
                                    tint = if (uiState.activeControlPanel == "temperature") Color.Black else Color(0xFF80D8FF),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${uiState.colorTemperatureKelvin}K",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (uiState.activeControlPanel == "temperature") Color.Black else Color.White
                                )
                            }
                        }

                        // Live Audio Mic Recording Pill
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.toggleAudioRecording() }
                                .testTag("hud_audio_mic_pill"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (uiState.isAudioRecordingEnabled) AccentGreen.copy(alpha = 0.85f) else AccentRed.copy(alpha = 0.85f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.isAudioRecordingEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                                    contentDescription = "Audio Recording",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (uiState.isAudioRecordingEnabled) "MIC ON" else "MUTE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // Right: Recording Timer or Battery
                    if (uiState.isRecording) {
                        val secs = uiState.recordingDurationMs / 1000
                        val mins = secs / 60
                        val remSecs = secs % 60
                        val timeStr = String.format("%02d:%02d", mins, remSecs)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (uiState.isPaused) Color(0xFFFF9800) else AccentRed)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                .testTag("recording_status_badge")
                        ) {
                            Text(
                                text = if (uiState.isPaused) "⏸ $timeStr" else "● $timeStr",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else {
                        // Battery Pill
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BatteryChargingFull,
                                    contentDescription = "Battery",
                                    tint = AccentGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "94%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Right Side Zoom Selector Pill (0.5x, 1x, 2x, 3x, 5x, 10x)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(vertical = 4.dp, horizontal = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    listOf(
                        10.0f to "10x",
                        5.0f to "5x",
                        3.0f to "3x",
                        2.0f to "2x",
                        1.0f to "1x",
                        0.5f to ".5x"
                    ).forEach { (zoom, label) ->
                        val isSelected = abs(uiState.zoomRatio - zoom) < 0.15f
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { viewModel.setZoom(zoom) }
                                .testTag("zoom_btn_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }
                }

                // Countdown Overlay
                if (uiState.countdownSeconds > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${uiState.countdownSeconds}",
                            fontSize = 72.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Pro Quick Mode Tabs (Exposure, Temperature, Zoom, Filters, Audio)
            QuickAdjustTabs(
                activePanel = uiState.activeControlPanel,
                isAudioEnabled = uiState.isAudioRecordingEnabled,
                onSelectPanel = { viewModel.setActiveControlPanel(it) },
                onToggleAudio = { viewModel.toggleAudioRecording() }
            )

            // Dynamic Live Adjustment Drawer / Sliders (accessible both BEFORE and DURING recording!)
            AnimatedVisibility(
                visible = uiState.activeControlPanel != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                when (uiState.activeControlPanel) {
                    "exposure" -> {
                        LiveExposureControlPanel(
                            exposureEv = uiState.exposureEv,
                            onExposureChange = { viewModel.setExposureEv(it) },
                            onStepDown = { viewModel.setExposureEv(uiState.exposureEv - 0.5f) },
                            onStepUp = { viewModel.setExposureEv(uiState.exposureEv + 0.5f) },
                            onReset = { viewModel.resetExposure() }
                        )
                    }
                    "temperature" -> {
                        LiveTemperatureControlPanel(
                            currentKelvin = uiState.colorTemperatureKelvin,
                            onKelvinChange = { viewModel.setColorTemperature(it) },
                            onReset = { viewModel.resetColorTemperature() }
                        )
                    }
                    "zoom" -> {
                        LiveZoomControlPanel(
                            zoomRatio = uiState.zoomRatio,
                            onZoomChange = { viewModel.setZoom(it) }
                        )
                    }
                    "filters" -> {
                        LiveFilterControlPanel(
                            selectedFilter = uiState.selectedFilter,
                            onSelectFilter = { viewModel.setFilter(it) }
                        )
                    }
                    "frames" -> {
                        LiveFrameControlPanel(
                            selectedFrame = uiState.selectedFrame,
                            onSelectFrame = { viewModel.setFrame(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Pro Manual Controls Deck (6 Cards)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Row 1: Resolution, Frame Rate, Ratio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CameraControlCard(
                        icon = Icons.Default.Tv,
                        label = "Resolution",
                        value = uiState.resolution,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val next = when (uiState.resolution) {
                                "4K" -> "1080p"
                                "1080p" -> "720p"
                                else -> "4K"
                            }
                            viewModel.setResolution(next)
                        }
                    )
                    CameraControlCard(
                        icon = Icons.Default.Bolt,
                        label = "Frame Rate",
                        value = "${uiState.frameRate}fps",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val next = when (uiState.frameRate) {
                                60 -> 30
                                30 -> 24
                                else -> 60
                            }
                            viewModel.setFrameRate(next)
                        }
                    )
                    CameraControlCard(
                        icon = Icons.Default.AspectRatio,
                        label = "Ratio",
                        value = uiState.aspectRatio,
                        modifier = Modifier.weight(1f),
                        onClick = { showRatioPicker = true }
                    )
                }

                // Row 2: Grid, Level, Lens Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CameraControlCard(
                        icon = Icons.Default.GridOn,
                        label = "Grid 3x3",
                        value = if (uiState.isGridOn) "On" else "Off",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.toggleGrid() }
                    )
                    CameraControlCard(
                        icon = Icons.Default.Verified,
                        label = "Level",
                        value = if (uiState.isLevelOn) "On" else "Off",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.toggleLevel() }
                    )
                    CameraControlCard(
                        icon = Icons.Default.Cameraswitch,
                        label = "Lens",
                        value = if (uiState.lensFacing == CameraSelector.LENS_FACING_BACK) "Back" else "Front",
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.toggleCameraLens() }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Bottom Shutter / Action Controls Deck
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.isRecording) {
                    // Recording Action 1: Pause / Resume Button
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                if (uiState.isPaused) viewModel.resumeRecording()
                                else viewModel.pauseRecording()
                            }
                            .padding(6.dp)
                            .testTag("camera_pause_resume_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (uiState.isPaused) AccentGreen else Color(0xFFFFB74D)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (uiState.isPaused) "Resume" else "Pause",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (uiState.isPaused) "Resume" else "Pause",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    // Recording Action 2: Center Stop Button
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(12.dp, CircleShape, spotColor = AccentRed)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { viewModel.stopRecording() }
                            .testTag("camera_stop_recording_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .scale(pulseScale)
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(AccentRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color.White)
                            )
                        }
                    }

                    // Recording Action 3: Stop & Save Shortcut
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { viewModel.stopRecording() }
                            .padding(6.dp)
                            .testTag("camera_finish_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(AccentRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Stop & Save",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentRed
                        )
                    }
                } else {
                    // Ready Mode: Left: Gallery Shortcut
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onOpenGallery)
                            .padding(6.dp)
                            .testTag("camera_gallery_shortcut")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(4.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.thumb_mountains),
                                contentDescription = "Gallery",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Projects",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Ready Mode: Center: Big Shutter / Record Button
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .shadow(12.dp, CircleShape, spotColor = MaterialTheme.colorScheme.primary)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                viewModel.onShutterClicked(context)
                            }
                            .testTag("camera_shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(
                                    if (uiState.captureMode == CaptureMode.PHOTO)
                                        Brush.horizontalGradient(listOf(Color(0xFFFF8DA1), Color(0xFFFFB38A)))
                                    else
                                        LizardshotPrimaryGradient
                                )
                        )
                    }

                    // Ready Mode: Right: Flash / Torch Toggle
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { viewModel.toggleFlash() }
                            .padding(6.dp)
                            .testTag("camera_flash_toggle")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .shadow(4.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (uiState.isFlashOn) AccentGold else MaterialTheme.colorScheme.surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isFlashOn) Icons.Default.FlashOn else Icons.Default.Bolt,
                                contentDescription = "Flash",
                                tint = if (uiState.isFlashOn) Color.White else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (uiState.isFlashOn) "Torch On" else "Flash",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Aspect Ratio Selector Modal Sheet
        if (showRatioPicker) {
            val sheetState = rememberModalBottomSheetState()
            ModalBottomSheet(
                onDismissRequest = { showRatioPicker = false },
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Select Aspect Ratio (Video & Photo)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Choose framing for cinematic widescreen, vertical reels, square, or classic sizes",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    supportedAspectRatios.forEach { (ratio, label) ->
                        val isSelected = uiState.aspectRatio == ratio
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.setAspectRatio(ratio)
                                    showRatioPicker = false
                                }
                                .testTag("aspect_ratio_option_$ratio"),
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = ratio,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 90.dp)
        )
    }
}

@Composable
private fun QuickAdjustTabs(
    activePanel: String?,
    isAudioEnabled: Boolean,
    onSelectPanel: (String) -> Unit,
    onToggleAudio: () -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            // Exposure Button
            QuickModeChip(
                icon = Icons.Default.WbSunny,
                label = "Exposure",
                isSelected = activePanel == "exposure",
                modifier = Modifier.width(80.dp),
                onClick = { onSelectPanel("exposure") }
            )
        }
        item {
            // Temperature Button
            QuickModeChip(
                icon = Icons.Default.Thermostat,
                label = "Temp",
                isSelected = activePanel == "temperature",
                modifier = Modifier.width(70.dp),
                onClick = { onSelectPanel("temperature") }
            )
        }
        item {
            // Zoom Button
            QuickModeChip(
                icon = Icons.Default.ZoomIn,
                label = "Zoom",
                isSelected = activePanel == "zoom",
                modifier = Modifier.width(70.dp),
                onClick = { onSelectPanel("zoom") }
            )
        }
        item {
            // Filters Button
            QuickModeChip(
                icon = Icons.Default.ColorLens,
                label = "Filters",
                isSelected = activePanel == "filters",
                modifier = Modifier.width(80.dp),
                onClick = { onSelectPanel("filters") }
            )
        }
        item {
            // Frames Button
            QuickModeChip(
                icon = Icons.Default.AspectRatio,
                label = "Frames",
                isSelected = activePanel == "frames",
                modifier = Modifier.width(80.dp),
                onClick = { onSelectPanel("frames") }
            )
        }
        item {
            // Audio Mic Toggle Button
            QuickModeChip(
                icon = if (isAudioEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                label = if (isAudioEnabled) "Audio" else "Mute",
                isSelected = false,
                activeColor = if (isAudioEnabled) AccentGreen else AccentRed,
                modifier = Modifier.width(70.dp),
                onClick = onToggleAudio
            )
        }
    }
}

@Composable
private fun QuickModeChip(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    activeColor: Color? = null,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        activeColor != null -> activeColor.copy(alpha = 0.18f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        activeColor != null -> activeColor
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                if (!isSelected) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onClick()
            }
            .testTag("quick_tab_${label.lowercase()}"),
        shape = RoundedCornerShape(12.dp),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

@Composable
private fun LiveExposureControlPanel(
    exposureEv: Float,
    onExposureChange: (Float) -> Unit,
    onStepDown: () -> Unit,
    onStepUp: () -> Unit,
    onReset: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("live_exposure_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = "Exposure",
                        tint = AccentGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Exposure Brightness",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${if (exposureEv >= 0) "+" else ""}${"%.1f".format(exposureEv)} EV",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onReset)
                            .testTag("reset_exposure_btn"),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "0 EV",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onStepDown,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease EV",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Slider(
                    value = exposureEv,
                    onValueChange = onExposureChange,
                    valueRange = -4f..4f,
                    steps = 15,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exposure_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                IconButton(
                    onClick = onStepUp,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase EV",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveTemperatureControlPanel(
    currentKelvin: Int,
    onKelvinChange: (Int) -> Unit,
    onReset: () -> Unit
) {
    val tempLabel = when {
        currentKelvin <= 2800 -> "Cold Ice ❄️"
        currentKelvin <= 3600 -> "Tungsten 💡"
        currentKelvin <= 4600 -> "Fluorescent 🏢"
        currentKelvin <= 5800 -> "Daylight ☀️"
        currentKelvin <= 7000 -> "Cloudy ⛅"
        else -> "Golden Sunset 🔥"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("live_temperature_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Thermostat,
                        contentDescription = "Color Temperature",
                        tint = if (currentKelvin > 5500) Color(0xFFFF9800) else Color(0xFF00B4D8),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Color Temperature (WB)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${currentKelvin}K ($tempLabel)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (currentKelvin > 5500) Color(0xFFFF9800) else Color(0xFF0096C7)
                    )
                    Text(
                        text = "Preview Only",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onReset)
                            .testTag("reset_temperature_btn"),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "5500K",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            
            Text(
                text = "Note: Applied to live viewfinder and photos only. Hardware video encoding passes require external plugins.",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 11.sp
            )

            // Temperature Slider
            Slider(
                value = currentKelvin.toFloat(),
                onValueChange = { onKelvinChange(it.roundToInt()) },
                valueRange = 2500f..8500f,
                steps = 60,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("temperature_slider"),
                colors = SliderDefaults.colors(
                    thumbColor = if (currentKelvin > 5500) Color(0xFFFF9800) else Color(0xFF00B4D8),
                    activeTrackColor = if (currentKelvin > 5500) Color(0xFFFFB74D) else Color(0xFF80D8FF),
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )

            // Preset Kelvin Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val presets = listOf(
                    2500 to "2500K ❄️",
                    3200 to "3200K 💡",
                    5500 to "5500K ☀️",
                    6500 to "6500K ⛅",
                    8000 to "8000K 🔥"
                )
                items(presets) { (k, label) ->
                    val isSelected = abs(currentKelvin - k) < 150
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onKelvinChange(k) }
                            .testTag("temp_preset_$k"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveZoomControlPanel(
    zoomRatio: Float,
    onZoomChange: (Float) -> Unit
) {
    val lensLabel = when {
        zoomRatio <= 0.7f -> "Ultra-Wide (0.5x)"
        zoomRatio <= 1.3f -> "Standard Wide (1.0x)"
        zoomRatio <= 2.4f -> "2x Optical / Sensor Crop"
        zoomRatio <= 3.5f -> "3x Pro Telephoto"
        zoomRatio <= 6.0f -> "5x Super Telephoto"
        else -> "10x Ultra Zoom"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("live_zoom_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ZoomIn,
                        contentDescription = "Zoom",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Zoom Magnification",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${"%.1f".format(zoomRatio)}x ($lensLabel)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onZoomChange(1.0f) }
                            .testTag("reset_zoom_btn"),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = "1.0x",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Zoom Slider with Fine Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { onZoomChange((zoomRatio - 0.5f).coerceAtLeast(0.5f)) },
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Zoom Out",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Slider(
                    value = zoomRatio,
                    onValueChange = onZoomChange,
                    valueRange = 0.5f..10.0f,
                    steps = 95,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("zoom_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )

                IconButton(
                    onClick = { onZoomChange((zoomRatio + 0.5f).coerceAtMost(10.0f)) },
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Zoom In",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Quick Preset Focal Length Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val focalPresets = listOf(
                    0.5f to "0.5x (Ultra)",
                    1.0f to "1.0x (Wide)",
                    2.0f to "2.0x (Tele)",
                    3.0f to "3.0x (Pro)",
                    5.0f to "5.0x (Super)",
                    10.0f to "10.0x (Max)"
                )
                items(focalPresets) { (z, lbl) ->
                    val isSelected = abs(zoomRatio - z) < 0.15f
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onZoomChange(z) }
                            .testTag("zoom_chip_${lbl.take(4).trim()}"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = lbl,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveFilterControlPanel(
    selectedFilter: String,
    onSelectFilter: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("live_filter_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Creative Filters & Color Grades",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Preview Only",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Text(
                text = "Note: Applied to live viewfinder and photos only. Hardware video encoding passes require external plugins.",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 11.sp
            )

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(com.example.creative.CreativeToolsData.filterPresets) { preset ->
                    val isSelected = selectedFilter.equals(preset.name, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectFilter(preset.name) }
                            .testTag("camera_filter_${preset.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(preset.previewColorStart, preset.previewColorEnd)
                                        )
                                    )
                            )
                            Text(
                                text = preset.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CameraControlCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("control_card_${label.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LiveFrameControlPanel(
    selectedFrame: String,
    onSelectFrame: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp))
            .testTag("live_frame_panel"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aesthetic Frames & Borders",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Preview Only",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.error
                )
            }
            
            Text(
                text = "Note: Applied to live viewfinder and photos only.",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 11.sp
            )

            androidx.compose.foundation.lazy.LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(com.example.creative.CreativeToolsData.framePresets) { preset ->
                    val isSelected = selectedFrame.equals(preset.name, ignoreCase = true)
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectFrame(preset.name) }
                            .testTag("camera_frame_${preset.name}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = preset.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
