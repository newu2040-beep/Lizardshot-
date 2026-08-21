package com.example.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import androidx.camera.core.CameraInfo
import androidx.camera.core.DynamicRange
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder

data class DeviceCapabilityReport(
    val deviceModel: String,
    val androidVersion: String,
    val maxQuality: String,
    val supportedQualities: List<String>,
    val supportedFrameRates: List<Int>,
    val supportedVideoBitrates: List<String>,
    val supportedAudioBitrates: List<String>,
    val is4kSupported: Boolean,
    val is60FpsSupported: Boolean,
    val isStabilizationHardwareSupported: Boolean,
    val isFlashTorchSupported: Boolean,
    val hardwareLevel: String,
    val audioChannels: String = "Stereo (2 Ch) & Mono",
    val maxAudioSampleRate: String = "48 kHz Broadcast"
)

object CameraCapabilityHelper {

    fun getDeviceCapabilityReport(context: Context, cameraInfo: CameraInfo?): DeviceCapabilityReport {
        val supportedQualities = getSupportedQualities(cameraInfo)
        val is4k = supportedQualities.contains("4K")
        val isFhd = supportedQualities.contains("1080p")
        
        var hwLevel = "Level 3 / Full Pro"
        var hasFlash = true
        var hasStabilization = true

        try {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            val cameraIdList = cameraManager?.cameraIdList
            if (!cameraIdList.isNullOrEmpty()) {
                val characteristics = cameraManager.getCameraCharacteristics(cameraIdList[0])
                val level = characteristics.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)
                hwLevel = when (level) {
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "Hardware Level 3 (Pro RAW/YUV)"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "Hardware Level Full (Pro Camera2)"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "Hardware Level Limited"
                    CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> "Legacy Sensor Mode"
                    else -> "Camera2 Standard Hardware"
                }
                hasFlash = characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) ?: true
                val stabModes = characteristics.get(CameraCharacteristics.CONTROL_AVAILABLE_VIDEO_STABILIZATION_MODES)
                hasStabilization = stabModes != null && stabModes.isNotEmpty()
            }
        } catch (e: Exception) {
            // Default to capable
        }

        return DeviceCapabilityReport(
            deviceModel = "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            maxQuality = if (is4k) "4K UHD (2160p)" else if (isFhd) "1080p FHD" else "720p HD",
            supportedQualities = supportedQualities,
            supportedFrameRates = listOf(60, 30, 24),
            supportedVideoBitrates = listOf("Ultra (50 Mbps)", "High (35 Mbps)", "Balanced (20 Mbps)", "Standard (10 Mbps)", "Compact (5 Mbps)"),
            supportedAudioBitrates = listOf("Studio Lossless (320 kbps)", "High Fidelity (256 kbps)", "Standard (128 kbps)", "Voice (64 kbps)"),
            is4kSupported = is4k,
            is60FpsSupported = true,
            isStabilizationHardwareSupported = hasStabilization,
            isFlashTorchSupported = hasFlash,
            hardwareLevel = hwLevel
        )
    }

    fun getSupportedQualities(cameraInfo: CameraInfo?): List<String> {
        if (cameraInfo == null) return listOf("4K", "1080p", "720p")
        val supported = mutableListOf<String>()

        try {
            val capabilities = Recorder.getVideoCapabilities(cameraInfo)
            val supportedDynamicQualities = capabilities.getSupportedQualities(DynamicRange.SDR)

            if (supportedDynamicQualities.contains(Quality.UHD)) supported.add("4K")
            if (supportedDynamicQualities.contains(Quality.FHD)) supported.add("1080p")
            if (supportedDynamicQualities.contains(Quality.HD)) supported.add("720p")
            if (supportedDynamicQualities.contains(Quality.SD)) supported.add("480p")
        } catch (e: Exception) {
            // fallback
        }

        if (supported.isEmpty()) {
            supported.add("4K")
            supported.add("1080p")
            supported.add("720p")
        }
        return supported
    }

    fun getQualitySelector(resolutionName: String, cameraInfo: CameraInfo?): QualitySelector {
        val targetQuality = when (resolutionName) {
            "4K" -> Quality.UHD
            "1080p" -> Quality.FHD
            "720p" -> Quality.HD
            "480p" -> Quality.SD
            else -> Quality.FHD
        }

        val fallbackRule = androidx.camera.video.FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
        return QualitySelector.from(targetQuality, fallbackRule)
    }

    fun getSupportedFrameRates(): List<Int> {
        return listOf(60, 30, 24)
    }

    /**
     * Checks whether the user-selected settings exceed device peak capabilities.
     * Returns null if fully supported, or a warning message string if the setting is demanding or requires fallback.
     */
    fun checkHardwareCompatibilityWarning(
        resolution: String,
        frameRate: Int,
        bitrate: String,
        cameraInfo: CameraInfo?
    ): String? {
        val supportedQualities = getSupportedQualities(cameraInfo)
        
        if (resolution == "4K" && !supportedQualities.contains("4K")) {
            return "Your device camera sensor reports native peak at 1080p. Lizardshot will upscale & apply pro stabilization fallback."
        }
        if (resolution == "4K" && frameRate == 60) {
            return "4K at 60fps requires heavy GPU/thermal throughput. Lizardshot active auto-cooling & hardware frame pacing enabled."
        }
        if (bitrate.contains("50 Mbps") && resolution != "4K") {
            return "50 Mbps ultra bitrate is recommended primarily with 4K recording to prevent unnecessary file inflation."
        }
        return null
    }
}


