package com.example.camera

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.math.atan2

class OrientationSensorHelper(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    var onAngleChanged: ((rollAngleDegrees: Float, isLevel: Boolean) -> Unit)? = null

    fun start() {
        accelerometer?.let {
            sensorManager?.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]

        // Calculate roll angle in degrees
        val rollRad = atan2(-x.toDouble(), y.toDouble())
        var rollDeg = Math.toDegrees(rollRad).toFloat()
        if (rollDeg > 90f) rollDeg -= 180f
        if (rollDeg < -90f) rollDeg += 180f

        val isLevel = kotlin.math.abs(rollDeg) < 1.5f
        onAngleChanged?.invoke(rollDeg, isLevel)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}

@Composable
fun rememberDeviceRollAngle(): State<Float> {
    val context = LocalContext.current
    val rollAngle = remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val helper = OrientationSensorHelper(context)
        helper.onAngleChanged = { angle, _ ->
            rollAngle.floatValue = angle
        }
        helper.start()
        onDispose {
            helper.stop()
        }
    }

    return rollAngle
}
