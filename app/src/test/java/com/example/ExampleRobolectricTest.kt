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
}
