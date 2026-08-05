package com.example.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Background Power Manager that monitors device battery status
 * and evaluates whether background tasks & sensor polling should be throttled.
 */
class BackgroundPowerManager(private val context: Context) {

    private val _batteryLevel = MutableStateFlow(100)
    val batteryLevel: StateFlow<Int> = _batteryLevel.asStateFlow()

    private val _isCharging = MutableStateFlow(false)
    val isCharging: StateFlow<Boolean> = _isCharging.asStateFlow()

    private val _isThrottled = MutableStateFlow(false)
    val isThrottled: StateFlow<Boolean> = _isThrottled.asStateFlow()

    private var targetThresholdPercent: Int = 20
    private var batterySaverEnabled: Boolean = true

    private var isReceiverRegistered = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                updateBatteryStatus(intent)
            }
        }
    }

    fun updateThresholdConfig(enabled: Boolean, thresholdPercent: Int) {
        this.batterySaverEnabled = enabled
        this.targetThresholdPercent = thresholdPercent
        reevaluateThrottling()
    }

    fun startMonitoring() {
        if (!isReceiverRegistered) {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val stickyIntent = context.registerReceiver(batteryReceiver, filter)
            stickyIntent?.let { updateBatteryStatus(it) }
            isReceiverRegistered = true
        }
    }

    fun stopMonitoring() {
        if (isReceiverRegistered) {
            try {
                context.unregisterReceiver(batteryReceiver)
            } catch (e: Exception) {
                // Ignore if unregistered
            }
            isReceiverRegistered = false
        }
    }

    private fun updateBatteryStatus(intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)

        val pct = if (level >= 0 && scale > 0) {
            (level * 100) / scale
        } else {
            100
        }

        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

        _batteryLevel.value = pct
        _isCharging.value = charging
        reevaluateThrottling()
    }

    private fun reevaluateThrottling() {
        val shouldThrottle = batterySaverEnabled &&
                !_isCharging.value &&
                (_batteryLevel.value <= targetThresholdPercent)
        _isThrottled.value = shouldThrottle
    }
}
