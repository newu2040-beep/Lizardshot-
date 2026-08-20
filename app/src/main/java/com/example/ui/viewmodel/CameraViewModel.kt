package com.example.ui.viewmodel

import android.app.Application
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.PendingRecording
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.camera.CameraCapabilityHelper
import com.example.data.AppDatabase
import com.example.data.CameraSettings
import com.example.data.CameraSettingsDataStore
import com.example.data.ProjectRepository
import com.example.data.model.ProjectEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executor

enum class CaptureMode {
    VIDEO,
    PHOTO
}

data class CameraUiState(
    val captureMode: CaptureMode = CaptureMode.VIDEO,
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val recordingDurationMs: Long = 0L,
    val countdownSeconds: Int = 0,
    val resolution: String = "4K",
    val supportedResolutions: List<String> = listOf("4K", "1080p", "720p"),
    val frameRate: Int = 60,
    val supportedFrameRates: List<Int> = listOf(24, 30, 60),
    val zoomRatio: Float = 1.0f,
    val maxZoomRatio: Float = 5.0f,
    val minZoomRatio: Float = 1.0f,
    val isFlashOn: Boolean = false,
    val isStabilizationOn: Boolean = true,
    val isGridOn: Boolean = true,
    val isLevelOn: Boolean = true,
    val isFocusLocked: Boolean = false,
    val audioQuality: String = "High",
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val timerDuration: Int = 0, // 0 = off, 3, 5, 10
    val selectedFilter: String = "None",
    val aspectRatio: String = "16:9",
    val statusMessage: String? = null,
    val lastRecordedProject: ProjectEntity? = null
)

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ProjectRepository = ProjectRepository(
        AppDatabase.getDatabase(application).projectDao(),
        application
    )
    private val settingsDataStore: CameraSettingsDataStore = CameraSettingsDataStore(application)

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private var activeRecording: Recording? = null
    private var currentRecordingFile: File? = null
    private var recordingStartTime: Long = 0L
    private var accumulatedPausedTime: Long = 0L
    private var pauseStartTime: Long = 0L
    private var timerJob: Job? = null
    private var countdownJob: Job? = null

    var cameraControl: CameraControl? = null
    var cameraInfo: CameraInfo? = null
    var videoCapture: VideoCapture<Recorder>? = null
    var imageCapture: ImageCapture? = null

    init {
        viewModelScope.launch {
            repository.initializeDefaultCreationsIfNeeded()
        }
        viewModelScope.launch {
            settingsDataStore.settingsFlow.collect { settings ->
                _uiState.value = _uiState.value.copy(
                    resolution = settings.resolution,
                    frameRate = settings.frameRate,
                    isStabilizationOn = settings.stabilizationEnabled,
                    isGridOn = settings.gridEnabled,
                    isLevelOn = settings.levelEnabled,
                    audioQuality = settings.audioQuality,
                    timerDuration = settings.timerDurationSeconds,
                    selectedFilter = settings.selectedFilter,
                    aspectRatio = settings.activeAspectRatio
                )
            }
        }
    }

    fun setCaptureMode(mode: CaptureMode) {
        if (_uiState.value.isRecording) return
        _uiState.value = _uiState.value.copy(captureMode = mode)
    }

    fun toggleCameraLens() {
        if (_uiState.value.isRecording) return
        val nextFacing = if (_uiState.value.lensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        _uiState.value = _uiState.value.copy(
            lensFacing = nextFacing,
            zoomRatio = 1.0f,
            isFlashOn = false
        )
    }

    fun setResolution(res: String) {
        _uiState.value = _uiState.value.copy(resolution = res)
        viewModelScope.launch {
            settingsDataStore.updateResolution(res)
        }
    }

    fun setFrameRate(fps: Int) {
        _uiState.value = _uiState.value.copy(frameRate = fps)
        viewModelScope.launch {
            settingsDataStore.updateFrameRate(fps)
        }
    }

    fun setZoom(ratio: Float) {
        val clamped = ratio.coerceIn(_uiState.value.minZoomRatio, _uiState.value.maxZoomRatio)
        _uiState.value = _uiState.value.copy(zoomRatio = clamped)
        cameraControl?.setZoomRatio(clamped)
    }

    fun toggleFlash() {
        val newState = !_uiState.value.isFlashOn
        _uiState.value = _uiState.value.copy(isFlashOn = newState)
        cameraControl?.enableTorch(newState)
    }

    fun toggleStabilization() {
        val newState = !_uiState.value.isStabilizationOn
        _uiState.value = _uiState.value.copy(isStabilizationOn = newState)
        viewModelScope.launch { settingsDataStore.toggleStabilization(newState) }
    }

    fun toggleGrid() {
        val newState = !_uiState.value.isGridOn
        _uiState.value = _uiState.value.copy(isGridOn = newState)
        viewModelScope.launch { settingsDataStore.toggleGrid(newState) }
    }

    fun toggleLevel() {
        val newState = !_uiState.value.isLevelOn
        _uiState.value = _uiState.value.copy(isLevelOn = newState)
        viewModelScope.launch { settingsDataStore.toggleLevel(newState) }
    }

    fun cycleTimer() {
        val next = when (_uiState.value.timerDuration) {
            0 -> 3
            3 -> 5
            5 -> 10
            else -> 0
        }
        _uiState.value = _uiState.value.copy(timerDuration = next)
        viewModelScope.launch { settingsDataStore.updateTimer(next) }
    }

    fun setFilter(filterName: String) {
        _uiState.value = _uiState.value.copy(selectedFilter = filterName)
        viewModelScope.launch { settingsDataStore.updateFilter(filterName) }
    }

    fun setAspectRatio(ratio: String) {
        _uiState.value = _uiState.value.copy(aspectRatio = ratio)
        viewModelScope.launch { settingsDataStore.updateAspectRatio(ratio) }
    }

    fun onFocusTap(x: Float, y: Float, width: Float, height: Float) {
        val factory = SurfaceOrientedMeteringPointFactory(width, height)
        val point = factory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
            .setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        cameraControl?.startFocusAndMetering(action)
    }

    fun toggleFocusLock() {
        val newLock = !_uiState.value.isFocusLocked
        _uiState.value = _uiState.value.copy(isFocusLocked = newLock)
    }

    fun pauseRecording() {
        if (_uiState.value.isRecording && !_uiState.value.isPaused) {
            try {
                activeRecording?.pause()
                pauseStartTime = System.currentTimeMillis()
                _uiState.value = _uiState.value.copy(isPaused = true)
                showStatus("Recording Paused")
            } catch (e: Exception) {
                Log.e("CameraVM", "Error pausing recording", e)
            }
        }
    }

    fun resumeRecording() {
        if (_uiState.value.isRecording && _uiState.value.isPaused) {
            try {
                if (pauseStartTime > 0) {
                    accumulatedPausedTime += (System.currentTimeMillis() - pauseStartTime)
                    pauseStartTime = 0L
                }
                activeRecording?.resume()
                _uiState.value = _uiState.value.copy(isPaused = false)
                showStatus("Recording Resumed")
            } catch (e: Exception) {
                Log.e("CameraVM", "Error resuming recording", e)
            }
        }
    }

    fun stopRecordingMidway() {
        stopRecording()
    }

    fun onShutterClicked(context: Context) {
        if (_uiState.value.captureMode == CaptureMode.PHOTO) {
            takePhoto(context)
        } else {
            if (_uiState.value.isRecording) {
                stopRecording()
            } else {
                startRecordingWithTimer(context)
            }
        }
    }

    private fun startRecordingWithTimer(context: Context) {
        val timer = _uiState.value.timerDuration
        if (timer > 0) {
            countdownJob?.cancel()
            countdownJob = viewModelScope.launch {
                for (i in timer downTo 1) {
                    _uiState.value = _uiState.value.copy(countdownSeconds = i)
                    delay(1000)
                }
                _uiState.value = _uiState.value.copy(countdownSeconds = 0)
                startActualRecording(context)
            }
        } else {
            startActualRecording(context)
        }
    }

    private fun startActualRecording(context: Context) {
        val capture = videoCapture ?: run {
            showStatus("Camera not ready for recording")
            return
        }

        val outputDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val videoFile = File(outputDir, "LIZARD_${timeStamp}.mp4")
        currentRecordingFile = videoFile
        accumulatedPausedTime = 0L
        pauseStartTime = 0L

        val outputOptions = FileOutputOptions.Builder(videoFile).build()

        try {
            val pending = capture.output.prepareRecording(context, outputOptions)
            
            val recording = pending.start(ContextCompat.getMainExecutor(context)) { recordEvent ->
                when (recordEvent) {
                    is VideoRecordEvent.Start -> {
                        recordingStartTime = System.currentTimeMillis()
                        _uiState.value = _uiState.value.copy(
                            isRecording = true,
                            isPaused = false,
                            recordingDurationMs = 0L
                        )
                        startTimerTracker()
                    }
                    is VideoRecordEvent.Pause -> {
                        _uiState.value = _uiState.value.copy(isPaused = true)
                    }
                    is VideoRecordEvent.Resume -> {
                        _uiState.value = _uiState.value.copy(isPaused = false)
                    }
                    is VideoRecordEvent.Finalize -> {
                        timerJob?.cancel()
                        val duration = if (recordingStartTime > 0) {
                            (System.currentTimeMillis() - recordingStartTime - accumulatedPausedTime).coerceAtLeast(1000L)
                        } else 1000L

                        _uiState.value = _uiState.value.copy(
                            isRecording = false,
                            isPaused = false,
                            recordingDurationMs = 0L
                        )
                        if (!recordEvent.hasError()) {
                            saveRecordedVideoToDatabase(context, videoFile, duration)
                        } else {
                            Log.e("CameraVM", "Recording error: ${recordEvent.error}")
                            if (videoFile.exists() && videoFile.length() > 0) {
                                saveRecordedVideoToDatabase(context, videoFile, duration)
                            } else {
                                showStatus("Recording stopped")
                            }
                        }
                    }
                    is VideoRecordEvent.Status -> {
                        val duration = recordEvent.recordingStats.recordedDurationNanos / 1_000_000
                        _uiState.value = _uiState.value.copy(recordingDurationMs = duration)
                    }
                }
            }
            activeRecording = recording
        } catch (e: SecurityException) {
            showStatus("Permission needed for audio/video")
        } catch (e: Exception) {
            Log.e("CameraVM", "Error starting recording", e)
            showStatus("Error starting recording: ${e.message}")
        }
    }

    fun stopRecording() {
        activeRecording?.stop()
        activeRecording = null
        timerJob?.cancel()
    }

    private fun startTimerTracker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.isRecording) {
                if (!_uiState.value.isPaused) {
                    val currentElapsed = System.currentTimeMillis() - recordingStartTime - accumulatedPausedTime
                    _uiState.value = _uiState.value.copy(recordingDurationMs = currentElapsed.coerceAtLeast(0L))
                }
                delay(200)
            }
        }
    }

    private fun saveRecordedVideoToDatabase(context: Context, file: File, durationMs: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val titleName = "Recording ${SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())}"
            
            // Auto save into device phone gallery
            com.example.util.GalleryStorageHelper.saveVideoToGallery(context, file)

            val project = ProjectEntity(
                title = titleName,
                filePath = file.absolutePath,
                thumbnailDrawableName = "thumb_mountains",
                durationMs = if (durationMs > 0) durationMs else 1000L,
                resolution = _uiState.value.resolution,
                fps = _uiState.value.frameRate,
                fileSizeBytes = file.length(),
                createdAt = System.currentTimeMillis(),
                filterName = _uiState.value.selectedFilter,
                aspectRatio = _uiState.value.aspectRatio,
                isFavorite = false,
                isPhoto = false
            )
            val savedId = repository.saveProject(project)
            val savedProject = project.copy(id = savedId)
            
            _uiState.value = _uiState.value.copy(
                lastRecordedProject = savedProject,
                statusMessage = "✨ Video saved to phone Gallery!"
            )

            // Post Push Notification
            val durationSec = (durationMs / 1000).coerceAtLeast(1)
            com.example.util.NotificationHelper.showMediaSavedNotification(
                context = context,
                title = "✨ Lizardshot: Video Saved to Gallery!",
                message = "Recorded ${durationSec}s • ${_uiState.value.resolution} • Saved in DCIM/Lizardshot",
                isPhoto = false
            )
        }
    }

    private fun takePhoto(context: Context) {
        val capture = imageCapture ?: run {
            showStatus("Camera not ready for photo")
            return
        }

        val outputDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val photoFile = File(outputDir, "LIZARD_PHOTO_${timeStamp}.jpg")

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    viewModelScope.launch(Dispatchers.IO) {
                        // Auto-save to phone gallery
                        com.example.util.GalleryStorageHelper.savePhotoToGallery(context, photoFile)

                        val titleName = "Photo ${SimpleDateFormat("MMM d, HH:mm", Locale.US).format(Date())}"
                        val project = ProjectEntity(
                            title = titleName,
                            filePath = photoFile.absolutePath,
                            thumbnailDrawableName = "thumb_mountains",
                            durationMs = 0L,
                            resolution = "4K Photo",
                            fps = 0,
                            fileSizeBytes = photoFile.length(),
                            createdAt = System.currentTimeMillis(),
                            filterName = _uiState.value.selectedFilter,
                            aspectRatio = _uiState.value.aspectRatio,
                            isFavorite = false,
                            isPhoto = true
                        )
                        val id = repository.saveProject(project)
                        _uiState.value = _uiState.value.copy(
                            lastRecordedProject = project.copy(id = id),
                            statusMessage = "📸 Photo saved to phone Gallery!"
                        )

                        // Post Push Notification
                        com.example.util.NotificationHelper.showMediaSavedNotification(
                            context = context,
                            title = "📸 Lizardshot: Photo Saved to Gallery!",
                            message = "High-Res 4K Photo • ${_uiState.value.aspectRatio} • Saved in Pictures/Lizardshot",
                            isPhoto = true
                        )
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    showStatus("Failed to capture photo")
                }
            }
        )
    }

    fun clearStatusMessage() {
        _uiState.value = _uiState.value.copy(statusMessage = null)
    }

    private fun showStatus(message: String) {
        _uiState.value = _uiState.value.copy(statusMessage = message)
    }
}
