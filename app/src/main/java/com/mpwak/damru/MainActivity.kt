package com.mpwak.damru

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.mpwak.damru.ui.theme.DAMRUTheme
import kotlin.math.sqrt

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private lateinit var vibrator: Vibrator
    private var mediaPlayer: MediaPlayer? = null
    private var lastShakeTime = 0L
    private var isPlaying = false

    private val _isShaking = mutableStateOf(false)
    val isShakingState: State<Boolean> = _isShaking

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        mediaPlayer = MediaPlayer.create(this, R.raw.damaru).apply {
            isLooping = true // keep looping while shaking
        }

        setContent {
            DAMRUTheme {
                Surface(modifier = Modifier) {
                    DamruScreen(
                        isShaking = isShakingState,
                        onTogglePlay = { toggleDamruSound() }
                    )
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
            // Only stop if it was started by shaking (we might want to differentiate manual vs shake, but for now let's keep it simple: shake overrides)
            if (isPlaying && (currentTime - lastShakeTime) > 1200) {
                // If we want manual toggle to persist, we need a flag.
                // For now, let's assume shake is the primary driver. 
                // If user tapped to play, isPlaying is true. If they don't shake, this logic will stop it after 1.2s of no shake?
                // That might be annoying if they want to just listen.
                // Let's add a 'manualMode' flag.
                if (!manualMode) {
                    stopDamruSound()
                    _isShaking.value = false
                }
            }
        }
    }

    private var manualMode = false

    private fun toggleDamruSound() {
        if (isPlaying) {
            manualMode = false
            stopDamruSound()
            _isShaking.value = false
        } else {
            manualMode = true
            playDamruSound()
            _isShaking.value = true
        }
    }

    private fun playDamruSound() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.seekTo(0)
                it.start()
                isPlaying = true
                startVibration()
            }
        }
    }

    private fun stopDamruSound() {
        mediaPlayer?.let {
            if (it.isPlaying) it.pause()
            isPlaying = false
            stopVibration()
        }
    }

    private fun startVibration() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Create a rhythmic vibration pattern
            val timings = longArrayOf(0, 100, 100) // vibrate 100ms, pause 100ms
            val amplitudes = intArrayOf(0, 255, 0)
            try {
                 vibrator.vibrate(VibrationEffect.createWaveform(timings, 0))
            } catch (e: Exception) {
                 // Fallback if waveform creation fails
                 vibrator.vibrate(longArrayOf(0, 100, 100), 0)
            }
        } else {
            vibrator.vibrate(longArrayOf(0, 100, 100), 0)
        }
    }

    private fun stopVibration() {
        vibrator.cancel()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
