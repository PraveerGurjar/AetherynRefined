package com.example.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class ProximityAndPanicManager(
    private val context: Context,
    private val onProximityChanged: (isCovered: Boolean) -> Unit,
    private val onPanicShakeTriggered: () -> Unit,
    private val onPanicProximityTriggered: () -> Unit,
    private val onPanicFlipTriggered: () -> Unit
) : SensorEventListener {

    private val sensorManager: SensorManager = run {
        val attributionContext = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            context.createAttributionContext("device_sensors")
        } else {
            context
        }
        attributionContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }

    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastShakeTime: Long = 0
    private var lastProximityPanicTime: Long = 0
    private var lastFlipPanicTime: Long = 0
    private var shakeSensitivity: Float = 2.7f
    private var shakePanicEnabled: Boolean = true
    private var proximityPanicEnabled: Boolean = false
    private var deviceFlipPanicEnabled: Boolean = false
    private var proximityThresholdCm: Float = 4.0f
    private var isThrottled: Boolean = false
    private var isListening: Boolean = false

    fun setShakeSensitivity(sensitivity: Float) {
        this.shakeSensitivity = sensitivity
    }

    fun setShakePanicEnabled(enabled: Boolean) {
        this.shakePanicEnabled = enabled
    }

    fun setProximityPanicEnabled(enabled: Boolean) {
        this.proximityPanicEnabled = enabled
    }

    fun setDeviceFlipPanicEnabled(enabled: Boolean) {
        this.deviceFlipPanicEnabled = enabled
    }

    fun setProximityThresholdCm(thresholdCm: Float) {
        this.proximityThresholdCm = thresholdCm
    }

    fun setLowBatteryThrottled(throttled: Boolean) {
        if (this.isThrottled != throttled) {
            this.isThrottled = throttled
            if (isListening) {
                stopListening()
                startListening()
            }
        }
    }

    fun startListening() {
        val proximityDelay = if (isThrottled) SensorManager.SENSOR_DELAY_NORMAL else SensorManager.SENSOR_DELAY_UI
        val accelDelay = if (isThrottled) SensorManager.SENSOR_DELAY_NORMAL else SensorManager.SENSOR_DELAY_GAME

        proximitySensor?.let {
            sensorManager.registerListener(this, it, proximityDelay)
        }
        accelerometer?.let {
            sensorManager.registerListener(this, it, accelDelay)
        }
        isListening = true
    }

    fun stopListening() {
        sensorManager.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> {
                val distance = event.values[0]
                val maxRange = event.sensor.maximumRange
                val isCovered = distance < maxRange && distance <= proximityThresholdCm
                onProximityChanged(isCovered)

                if (isCovered && proximityPanicEnabled) {
                    val now = System.currentTimeMillis()
                    if (now - lastProximityPanicTime > 2000) { // 2s cooldown
                        lastProximityPanicTime = now
                        onPanicProximityTriggered()
                    }
                }
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]

                val gX = x / SensorManager.GRAVITY_EARTH
                val gY = y / SensorManager.GRAVITY_EARTH
                val gZ = z / SensorManager.GRAVITY_EARTH

                val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

                if (gForce > shakeSensitivity) {
                    val now = System.currentTimeMillis()
                    if (now - lastShakeTime > 1500) { // 1.5s cooldown
                        lastShakeTime = now
                        if (shakePanicEnabled) {
                            onPanicShakeTriggered()
                        }
                    }
                }

                if (gZ < -0.85f && deviceFlipPanicEnabled) { // Device flipped face-down
                    val now = System.currentTimeMillis()
                    if (now - lastFlipPanicTime > 2000) { // 2s cooldown
                        lastFlipPanicTime = now
                        onPanicFlipTriggered()
                    }
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not required
    }
}
