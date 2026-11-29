/*
 Observes the gravity sensor and reports a right tilt
 once until the phone returns to a neutral position.
 */
package com.griffith.androidproject_3144757.pages

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun DetectRightTilt(onTilt: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val callback = rememberUpdatedState(onTilt)

    DisposableEffect(context, activity, lifecycleOwner) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_GRAVITY)
        var armed = false
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                // Convert the sensor's natural-device axes to the current screen orientation.
                val screenX = when (activity?.windowManager?.defaultDisplay?.rotation) {
                    Surface.ROTATION_90 -> -y
                    Surface.ROTATION_180 -> -x
                    Surface.ROTATION_270 -> y
                    else -> x
                }
                // Require a neutral position before each tilt, including after resume.
                if (screenX > -SensorManager.GRAVITY_EARTH * 0.2f) armed = true
                if (armed && screenX < -SensorManager.GRAVITY_EARTH * 0.55f) {
                    armed = false
                    callback.value()
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        fun register() {
            if (sensor != null) manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        // Stop listening while the activity is paused.
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> register()
                Lifecycle.Event.ON_PAUSE -> {
                    manager.unregisterListener(listener)
                    armed = false
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) register()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            manager.unregisterListener(listener)
        }
    }
}
