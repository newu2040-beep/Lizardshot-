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
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
    val snackbarHostState = remember { SnackbarHostState() }

    var hasCameraPermission by remember { mutableStateOf(false) }
    var hasAudioPermission by remember { mutableStateOf(false) }
    var showRatioPicker by remember { mutableStateOf(false) }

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
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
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
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = "Aspect Ratio",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = uiState.aspectRatio,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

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

            // Mode Selector Pill (Video / Photo)
            if (!uiState.isRecording) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp, vertical = 2.dp)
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

            // Camera Viewfinder Canvas / Container with Ratio Masking
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.Black)
                    .shadow(8.dp, RoundedCornerShape(26.dp)),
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
                                        viewModel.cameraInfo = camera.cameraInfo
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
                        val isLevel = kotlin.math.abs(rollAngle) < 1.5f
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

                // Top Info Badge (4K | 60fps & Recording status with Pause indicator)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Resolution, FPS & Ratio Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.65f))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${uiState.resolution} • ${uiState.frameRate}fps • ${uiState.aspectRatio}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Recording indicator or battery status
                    if (uiState.isRecording) {
                        val secs = uiState.recordingDurationMs / 1000
                        val mins = secs / 60
                        val remSecs = secs % 60
                        val timeStr = String.format("%02d:%02d", mins, remSecs)

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (uiState.isPaused) Color(0xFFFF9800) else AccentRed)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("recording_status_badge")
                        ) {
                            Text(
                                text = if (uiState.isPaused) "⏸ PAUSED $timeStr" else "● REC $timeStr",
                                fontSize = 12.sp,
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
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BatteryChargingFull,
                                    contentDescription = "Battery",
                                    tint = AccentGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "94%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // Right Side Zoom Selector Pill (1x, 2x, 3x)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(3.0f to "3x", 2.0f to "2x", 1.0f to "1x").forEach { (zoom, label) ->
                        val isSelected = uiState.zoomRatio == zoom
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .clickable { viewModel.setZoom(zoom) }
                                .testTag("zoom_btn_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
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

            Spacer(modifier = Modifier.height(8.dp))

            // Pro Manual Controls Deck (6 Cards)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Row 1: Resolution, Frame Rate, Ratio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Shutter / Action Controls Deck
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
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
                            .padding(8.dp)
                            .testTag("camera_pause_resume_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (uiState.isPaused) AccentGreen else Color(0xFFFFB74D)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (uiState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (uiState.isPaused) "Resume" else "Pause",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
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
                            .size(80.dp)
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
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(AccentRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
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
                            .padding(8.dp)
                            .testTag("camera_finish_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .shadow(6.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(AccentRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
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
                            .padding(8.dp)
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
                        Spacer(modifier = Modifier.height(4.dp))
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
                            .size(80.dp)
                            .shadow(12.dp, CircleShape, spotColor = MaterialTheme.colorScheme.primary)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable { viewModel.onShutterClicked(context) }
                            .testTag("camera_shutter_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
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
                            .padding(8.dp)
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
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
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
private fun CameraControlCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .shadow(2.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("control_card_${label.lowercase().replace(" ", "_")}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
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
