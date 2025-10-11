package com.mpwak.damru

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.mpwak.damru.ui.theme.DAMRUTheme
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var mediaPlayer: MediaPlayer? = null
    private var lastShakeTime = 0L
    private var isPlaying = false

    private val _isShaking = mutableStateOf(false)
    val isShakingState: State<Boolean> = _isShaking

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        mediaPlayer = MediaPlayer.create(this, R.raw.damaru).apply {
            isLooping = true // keep looping while shaking
        }

        setContent {
            DAMRUTheme {
                Surface(modifier = Modifier) {
                    DamruScreen(isShaking = isShakingState)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_UI
        )
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        stopDamruSound()
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        val acceleration = sqrt((x * x + y * y + z * z).toDouble()) - SensorManager.GRAVITY_EARTH
        val currentTime = System.currentTimeMillis()

        if (acceleration > 12) { // detect shaking
            lastShakeTime = currentTime
            if (!isPlaying) {
                playDamruSound()
                _isShaking.value = true
            }
        } else {
            // stop sound and animation if no movement for 1.2 seconds
            if (isPlaying && (currentTime - lastShakeTime) > 1200) {
                stopDamruSound()
                _isShaking.value = false
            }
        }
    }

    private fun playDamruSound() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.seekTo(0)
                it.start()
                isPlaying = true
            }
        }
    }

    private fun stopDamruSound() {
        mediaPlayer?.let {
            if (it.isPlaying) it.pause()
            isPlaying = false
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
