package com.example.util

import android.content.Context
import android.util.Log
import android.webkit.WebStorage
import android.webkit.WebView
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
import java.io.File

/**
 * CacheManagementUtility periodically clears secondary WebView non-persistent caches
 * (HTTP disk cache, temporary WebStorage data, code cache, app cache subdirectories)
 * when the browser is idle to further minimize the digital footprint beyond the standard session-wipe logic.
 */
class CacheManagementUtility(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private var lastUserInteractionTime: Long = System.currentTimeMillis()
    private var idleTimeoutMs: Long = 60_000L // Default 60 seconds
    private var isEnabled: Boolean = true

    private var monitorJob: Job? = null

    private val _lastCleanupTimestamp = MutableStateFlow<Long?>(null)
    val lastCleanupTimestamp: StateFlow<Long?> = _lastCleanupTimestamp.asStateFlow()

    private val _totalClearedBytes = MutableStateFlow<Long>(0L)
    val totalClearedBytes: StateFlow<Long> = _totalClearedBytes.asStateFlow()

    private val _isIdle = MutableStateFlow<Boolean>(false)
    val isIdle: StateFlow<Boolean> = _isIdle.asStateFlow()

    fun updateConfig(enabled: Boolean, timeoutSeconds: Int) {
        this.isEnabled = enabled
        this.idleTimeoutMs = (timeoutSeconds.coerceAtLeast(10) * 1000).toLong()
        if (!enabled) {
            stopMonitoring()
        } else if (monitorJob == null || monitorJob?.isActive == false) {
            startMonitoring()
        }
    }

    fun recordUserInteraction() {
        lastUserInteractionTime = System.currentTimeMillis()
        _isIdle.value = false
    }

    fun startMonitoring() {
        if (!isEnabled) return
        monitorJob?.cancel()
        monitorJob = scope.launch(Dispatchers.Default) {
            while (isActive) {
                delay(10_000L) // Poll idle status every 10 seconds
                val idleDuration = System.currentTimeMillis() - lastUserInteractionTime
                val currentlyIdle = idleDuration >= idleTimeoutMs
                _isIdle.value = currentlyIdle

                if (currentlyIdle && isEnabled) {
                    performNonPersistentCacheCleanup()
                }
            }
        }
    }

    fun stopMonitoring() {
        monitorJob?.cancel()
        monitorJob = null
    }

    /**
     * Clears secondary non-persistent WebView caches, temporary HTTP cache files,
     * code caches, and WebStorage quotas without destroying active session state.
     */
    suspend fun performNonPersistentCacheCleanup(): Long = withContext(Dispatchers.IO) {
        var clearedBytes = 0L

        try {
            // 1. Clear WebView cache via WebView API on Main Thread
            withContext(Dispatchers.Main) {
                try {
                    val dummyWebView = WebView(context)
                    dummyWebView.clearCache(true)
                    dummyWebView.destroy()
                } catch (e: Exception) {
                    Log.w("CacheManagementUtility", "Error calling WebView.clearCache: ${e.message}")
                }
                try {
                    WebStorage.getInstance().deleteAllData()
                } catch (e: Exception) {
                    Log.w("CacheManagementUtility", "Error clearing WebStorage: ${e.message}")
                }
            }

            // 2. Clear secondary non-persistent cache subdirectories on IO thread
            val cacheDir = context.cacheDir
            val secondaryCacheDirs = listOf(
                File(cacheDir, "org.chromium.android_webview"),
                File(cacheDir, "WebView"),
                File(cacheDir, "webviewCache"),
                File(cacheDir, "http"),
                File(cacheDir, "code_cache"),
                File(context.filesDir, "app_webview/Default/HTTP Cache"),
                File(context.filesDir, "app_webview/Cache"),
                File(context.filesDir, "app_webview/GPUCache")
            )

            for (dir in secondaryCacheDirs) {
                if (dir.exists()) {
                    clearedBytes += deleteDirectoryContents(dir)
                }
            }

            // Ensure WebView HTTP cache directory structures exist so Chromium file enumerator does not log opendir errors
            ensureWebViewCacheDirectoriesExist(context)

            _lastCleanupTimestamp.value = System.currentTimeMillis()
            _totalClearedBytes.value += clearedBytes

            Log.d("CacheManagementUtility", "Idle non-persistent cache cleanup complete. Cleared $clearedBytes bytes.")
        } catch (e: Exception) {
            Log.e("CacheManagementUtility", "Error during cache cleanup: ${e.message}")
        }

        clearedBytes
    }

    private fun deleteDirectoryContents(directory: File): Long {
        var bytesFreed = 0L
        val files = directory.listFiles() ?: return 0L
        for (file in files) {
            if (file.isDirectory) {
                bytesFreed += deleteDirectoryContents(file)
            }
            val size = file.length()
            if (file.delete()) {
                bytesFreed += size
            }
        }
        return bytesFreed
    }

    companion object {
        fun ensureWebViewCacheDirectoriesExist(context: Context) {
            runCatching {
                val cacheDir = context.cacheDir
                val filesDir = context.filesDir
                val requiredDirs = listOf(
                    File(cacheDir, "WebView/Default/HTTP Cache/Cache_Data"),
                    File(cacheDir, "WebView/Default/HTTP Cache"),
                    File(cacheDir, "WebView/Default"),
                    File(cacheDir, "WebView"),
                    File(cacheDir, "org.chromium.android_webview"),
                    File(cacheDir, "webviewCache"),
                    File(cacheDir, "http"),
                    File(cacheDir, "code_cache"),
                    File(filesDir, "app_webview/Default/HTTP Cache/Cache_Data"),
                    File(filesDir, "app_webview/Default/HTTP Cache"),
                    File(filesDir, "app_webview/Cache"),
                    File(filesDir, "app_webview/GPUCache")
                )
                for (dir in requiredDirs) {
                    if (!dir.exists()) {
                        dir.mkdirs()
                    }
                }
            }
        }
    }
}
