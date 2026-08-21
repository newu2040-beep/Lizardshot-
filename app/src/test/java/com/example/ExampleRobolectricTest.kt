package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ProjectEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Lizardshot", appName)
  }

  @Test
  fun `project entity formatting test`() {
    val project = ProjectEntity(
      id = 1L,
      title = "Sunset Clip",
      filePath = "/storage/emulated/0/Movies/sunset.mp4",
      durationMs = 45000L,
      resolution = "4K",
      fps = 60,
      fileSizeBytes = 52428800L
    )
    assertEquals("00:45", project.getFormattedDuration())
    assertEquals("50.0 MB", project.getFormattedSize())
  }

  @Test
  fun `camera exposure and temperature state adjustments`() {
    val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    val viewModel = com.example.ui.viewmodel.CameraViewModel(context)
    
    // Test exposure compensation index & EV
    viewModel.setExposureIndex(2)
    assertEquals(2, viewModel.uiState.value.exposureIndex)
    assertEquals(1.0f, viewModel.uiState.value.exposureEv, 0.01f)
    
    viewModel.resetExposure()
    assertEquals(0, viewModel.uiState.value.exposureIndex)
    assertEquals(0.0f, viewModel.uiState.value.exposureEv, 0.01f)

    // Test Color Temperature Kelvin adjustment
    viewModel.setColorTemperature(3200)
    assertEquals(3200, viewModel.uiState.value.colorTemperatureKelvin)

    viewModel.resetColorTemperature()
    assertEquals(5500, viewModel.uiState.value.colorTemperatureKelvin)

    // Test Audio recording toggle
    viewModel.setAudioRecordingEnabled(true)
    assertEquals(true, viewModel.uiState.value.isAudioRecordingEnabled)
    viewModel.toggleAudioRecording()
    assertEquals(false, viewModel.uiState.value.isAudioRecordingEnabled)

    // Test Zoom 0.5x, 5.0x, 10.0x presets and clamping
    viewModel.setZoom(0.5f)
    assertEquals(0.5f, viewModel.uiState.value.zoomRatio, 0.01f)
    viewModel.setZoom(5.0f)
    assertEquals(5.0f, viewModel.uiState.value.zoomRatio, 0.01f)
    viewModel.setZoom(10.0f)
    assertEquals(10.0f, viewModel.uiState.value.zoomRatio, 0.01f)
    viewModel.setZoom(15.0f) // Clamped to 10.0x max
    assertEquals(10.0f, viewModel.uiState.value.zoomRatio, 0.01f)
    viewModel.setZoom(0.1f) // Clamped to 0.5x min
    assertEquals(0.5f, viewModel.uiState.value.zoomRatio, 0.01f)

    // Test New Unique Filters
    viewModel.setFilter("Cyberpunk")
    assertEquals("Cyberpunk", viewModel.uiState.value.selectedFilter)
    assertNotNull(com.example.creative.CreativeToolsData.getColorFilter("Cyberpunk"))
    assertNotNull(com.example.creative.CreativeToolsData.getColorFilter("GoldenHour"))
    assertNotNull(com.example.creative.CreativeToolsData.getColorFilter("Emerald"))
    assertNotNull(com.example.creative.CreativeToolsData.getColorFilter("TealOrange"))
    assertNotNull(com.example.creative.CreativeToolsData.getColorFilter("PastelSakura"))
  }
}
