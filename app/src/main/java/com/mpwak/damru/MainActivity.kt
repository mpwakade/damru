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
    private lateinit var soundPool: android.media.SoundPool
    private var soundId: Int = 0
    private var isLoaded = false

    // Sensor logic variables
    private var lastX = 0f
    private var lastUpdate = 0L
    private val SHAKE_THRESHOLD = 5.0f // Sensitivity for the "beat"
    private var canPlaySound = true

    // UI State
    private val _rotation = mutableFloatStateOf(0f)
    val rotationState: State<Float> = _rotation
    
    // Trigger for visual pulse
    private val _beatTrigger = mutableStateOf(0L)
    val beatTriggerState: State<Long> = _beatTrigger

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        
        // Initialize SoundPool
        val audioAttributes = android.media.AudioAttributes.Builder()
            .setUsage(android.media.AudioAttributes.USAGE_GAME)
            .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
            
        soundPool = android.media.SoundPool.Builder()
            .setMaxStreams(5) // Allow overlapping beats
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) isLoaded = true
        }
        
        soundId = soundPool.load(this, R.raw.damaru_beat, 1)

        setContent {
            DAMRUTheme {
                Surface(modifier = Modifier) {
                    DamruScreen(
                        rotation = rotationState,
                        beatTrigger = beatTriggerState,
                        onTap = { playBeat() }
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
            SensorManager.SENSOR_DELAY_GAME // Lower latency for gaming feel
        )
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
        soundPool.autoPause()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        soundPool.release()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            // Map X axis (-10 to 10) to Rotation (-45 to 45 degrees) for visual feedback
            // Inverted sign to match natural tilt feel
            _rotation.floatValue = -(x * 5).coerceIn(-45f, 45f)

            val currentTime = System.currentTimeMillis()
            
            // Detect "Twist" or "Hit"
            // Logic: If we cross a threshold rapidly or reach a peak
            // Simple approach: Trigger when crossing a threshold from neutral
            
            // Debounce slightly to prevent double hits on one swing
            if (currentTime - lastUpdate > 100) {
                
                // Check for Left Hit (Tilt Right -> X becomes negative)
                // Actually:
                // Phone Upright: X ~ 0
                // Tilt Left (Left side down): X > 0 (up to 9.8)
                // Tilt Right (Right side down): X < 0 (down to -9.8)
                
                // We want to trigger when the user "throws" the damru to one side.
                // So if X exceeds threshold AND we haven't triggered for this side yet.
                
                if (x > SHAKE_THRESHOLD && canPlaySound) {
                    playBeat()
                    canPlaySound = false // Wait for return to neutral
                    lastUpdate = currentTime
                } else if (x < -SHAKE_THRESHOLD && canPlaySound) {
                    playBeat()
                    canPlaySound = false
                    lastUpdate = currentTime
                } else if (Math.abs(x) < SHAKE_THRESHOLD - 2) {
                    // Reset when close to neutral (hysteresis)
                    canPlaySound = true
                }
            }
        }
    }

    private fun playBeat() {
        if (isLoaded) {
            // Play sound with slight pitch variation for realism
            val pitch = (0.9f + Math.random() * 0.2f).toFloat() 
            soundPool.play(soundId, 1f, 1f, 1, 0, pitch)
            
            // Trigger haptic
            startVibration()
            
            // Trigger visual pulse
            _beatTrigger.value = System.currentTimeMillis()
        }
    }

    private fun startVibration() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator.vibrate(50)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
