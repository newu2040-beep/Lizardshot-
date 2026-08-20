package com.example.camera

import android.content.Context
import androidx.camera.core.CameraInfo
import androidx.camera.core.DynamicRange
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder

object CameraCapabilityHelper {

    fun getSupportedQualities(cameraInfo: CameraInfo?): List<String> {
        if (cameraInfo == null) return listOf("1080p", "720p")
        val supported = mutableListOf<String>()

        val capabilities = Recorder.getVideoCapabilities(cameraInfo)
        val supportedDynamicQualities = capabilities.getSupportedQualities(DynamicRange.SDR)

        if (supportedDynamicQualities.contains(Quality.UHD)) supported.add("4K")
        if (supportedDynamicQualities.contains(Quality.FHD)) supported.add("1080p")
        if (supportedDynamicQualities.contains(Quality.HD)) supported.add("720p")
        if (supportedDynamicQualities.contains(Quality.SD)) supported.add("480p")

        if (supported.isEmpty()) {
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
        return listOf(24, 30, 60)
    }
}

