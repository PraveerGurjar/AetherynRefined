package com.example.util

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * IdleTimerService monitors user interaction inactivity and triggers a session-specific
 * memory purge (WebView disk/RAM caches, WebStorage quotas, background session tab states,
 * and isolated memory clipboard) when the browser remains inactive for a user-defined duration.
 */
class IdleTimerService(
    private val context: Context,
    private val scope: CoroutineScope,
    private val cacheManagementUtility: CacheManagementUtility
) {
    private var lastActivityTimestamp: Long = System.currentTimeMillis()
    private var idleTimeoutMs: Long = 60_000L // Default 60 seconds
    private var isEnabled: Boolean = true
    private var hasPurgedCurrentIdleSession: Boolean = false

    private var timerJob: Job? = null

    private val _isIdle = MutableStateFlow(false)
    val isIdle: StateFlow<Boolean> = _isIdle.asStateFlow()

    private val _lastIdlePurgeTimestamp = MutableStateFlow<Long?>(null)
    val lastIdlePurgeTimestamp: StateFlow<Long?> = _lastIdlePurgeTimestamp.asStateFlow()

    var onSessionMemoryPurgeListener: (suspend () -> Unit)? = null

    fun updateConfig(enabled: Boolean, timeoutSeconds: Int) {
        this.isEnabled = enabled
        this.idleTimeoutMs = (timeoutSeconds.coerceAtLeast(10) * 1000).toLong()
        if (!enabled) {
            stopService()
        } else if (timerJob == null || timerJob?.isActive == false) {
            startService()
        }
    }

    fun recordUserInteraction() {
        lastActivityTimestamp = System.currentTimeMillis()
        if (_isIdle.value) {
            _isIdle.value = false
        }
        hasPurgedCurrentIdleSession = false
        cacheManagementUtility.recordUserInteraction()
    }

    fun startService() {
        if (!isEnabled) return
        timerJob?.cancel()
        timerJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(5_000L) // Poll idle status every 5 seconds
                val inactiveDuration = System.currentTimeMillis() - lastActivityTimestamp
                val currentlyIdle = inactiveDuration >= idleTimeoutMs

                _isIdle.value = currentlyIdle

                if (currentlyIdle && !hasPurgedCurrentIdleSession && isEnabled) {
                    hasPurgedCurrentIdleSession = true
                    executeIdleSessionMemoryPurge()
                }
            }
        }
    }

    fun stopService() {
        timerJob?.cancel()
        timerJob = null
    }

    private suspend fun executeIdleSessionMemoryPurge() = withContext(Dispatchers.Default) {
        try {
            Log.d("IdleTimerService", "Idle timeout reached ($idleTimeoutMs ms). Triggering session memory purge...")

            // 1. Clear secondary WebView non-persistent cache & WebStorage
            val bytesFreed = cacheManagementUtility.performNonPersistentCacheCleanup()

            // 2. Trigger session-specific memory purge listener (ViewModel state)
            onSessionMemoryPurgeListener?.invoke()

            _lastIdlePurgeTimestamp.value = System.currentTimeMillis()
            Log.d("IdleTimerService", "Session memory purge completed successfully. Freed $bytesFreed bytes.")
        } catch (e: Exception) {
            Log.e("IdleTimerService", "Error executing idle session memory purge: ${e.message}")
        }
    }
}
