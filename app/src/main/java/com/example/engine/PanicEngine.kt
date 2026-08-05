package com.example.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.view.KeyEvent
import android.webkit.CookieManager
import android.webkit.WebStorage
import android.webkit.WebView
import com.example.model.HardwarePanicKeyOption
import com.example.model.PanicDivertOption
import com.example.model.SettingsState

enum class PanicTriggerSource(val displayName: String) {
    ACCELEROMETER_SHAKE("Accelerometer Rapid Shake"),
    PROXIMITY_SCREEN_DOWN("Screen-Down Proximity Coverage"),
    HARDWARE_BUTTON_DOUBLE_PRESS("Emergency Hardware Volume Double-Press"),
    VOLUME_SEQUENCE_COMBO("Volume Key Sequence Combo (Up-Down-Up)"),
    CHARGER_UNPLUG_TRIGGER("Charger Cable Disconnect / Cord Pull"),
    HEADSET_UNPLUG_TRIGGER("Headphone Audio Cable Disconnect"),
    FOUR_FINGER_TAP_GESTURE("4-Finger Screen Slam Tap"),
    THREE_FINGER_SWIPE_DOWN("3-Finger Downward Swipe Gesture"),
    DEVICE_RAPID_FLIP_DOWN("Rapid Flip Face-Down"),
    FLOATING_BALL_QUICK_TAP("Floating Ball ☢️ Nuclear Badge Tap"),
    FAILED_PASSWORDS_AUTO_DESTROY("Auto-Destroy on 3 Failed Password Attempts")
}

/**
 * Functional interface for handling physical key events for panic trigger detection.
 */
fun interface KeyEventListener {
    fun onKeyEvent(keyCode: Int, event: KeyEvent?): Boolean
}

class PanicEngine(private val context: Context) {

    private var lastHardwareKeyPressTime: Long = 0L
    private var lastVolumeChangeTime: Long = 0L
    private val keySequenceHistory = mutableListOf<Int>()
    private var isReceiverRegistered: Boolean = false
    private var hardwareBroadcastReceiver: BroadcastReceiver? = null

    /**
     * Checks if a panic trigger source is enabled in current settings.
     */
    fun isSourceEnabled(source: PanicTriggerSource, settings: SettingsState): Boolean {
        return when (source) {
            PanicTriggerSource.ACCELEROMETER_SHAKE -> settings.shakePanicEnabled
            PanicTriggerSource.PROXIMITY_SCREEN_DOWN -> settings.proximityPanicEnabled
            PanicTriggerSource.HARDWARE_BUTTON_DOUBLE_PRESS -> settings.hardwareButtonPanicEnabled
            PanicTriggerSource.VOLUME_SEQUENCE_COMBO -> settings.volumeComboPanicEnabled
            PanicTriggerSource.CHARGER_UNPLUG_TRIGGER -> settings.chargerUnplugPanicEnabled
            PanicTriggerSource.HEADSET_UNPLUG_TRIGGER -> settings.headsetUnplugPanicEnabled
            PanicTriggerSource.FOUR_FINGER_TAP_GESTURE -> settings.fourFingerTapPanicEnabled
            PanicTriggerSource.THREE_FINGER_SWIPE_DOWN -> settings.threeFingerSwipePanicEnabled
            PanicTriggerSource.DEVICE_RAPID_FLIP_DOWN -> settings.deviceFlipPanicEnabled
            PanicTriggerSource.FLOATING_BALL_QUICK_TAP -> settings.floatingBallPanicEnabled
            PanicTriggerSource.FAILED_PASSWORDS_AUTO_DESTROY -> settings.failedPasswordsDestroyEnabled
        }
    }

    /**
     * Toggles a specific trigger source on or off in the provided settings state.
     */
    fun toggleTriggerSource(source: PanicTriggerSource, settings: SettingsState): SettingsState {
        return when (source) {
            PanicTriggerSource.ACCELEROMETER_SHAKE ->
                settings.copy(shakePanicEnabled = !settings.shakePanicEnabled)
            PanicTriggerSource.PROXIMITY_SCREEN_DOWN ->
                settings.copy(proximityPanicEnabled = !settings.proximityPanicEnabled)
            PanicTriggerSource.HARDWARE_BUTTON_DOUBLE_PRESS ->
                settings.copy(hardwareButtonPanicEnabled = !settings.hardwareButtonPanicEnabled)
            PanicTriggerSource.VOLUME_SEQUENCE_COMBO ->
                settings.copy(volumeComboPanicEnabled = !settings.volumeComboPanicEnabled)
            PanicTriggerSource.CHARGER_UNPLUG_TRIGGER ->
                settings.copy(chargerUnplugPanicEnabled = !settings.chargerUnplugPanicEnabled)
            PanicTriggerSource.HEADSET_UNPLUG_TRIGGER ->
                settings.copy(headsetUnplugPanicEnabled = !settings.headsetUnplugPanicEnabled)
            PanicTriggerSource.FOUR_FINGER_TAP_GESTURE ->
                settings.copy(fourFingerTapPanicEnabled = !settings.fourFingerTapPanicEnabled)
            PanicTriggerSource.THREE_FINGER_SWIPE_DOWN ->
                settings.copy(threeFingerSwipePanicEnabled = !settings.threeFingerSwipePanicEnabled)
            PanicTriggerSource.DEVICE_RAPID_FLIP_DOWN ->
                settings.copy(deviceFlipPanicEnabled = !settings.deviceFlipPanicEnabled)
            PanicTriggerSource.FLOATING_BALL_QUICK_TAP ->
                settings.copy(floatingBallPanicEnabled = !settings.floatingBallPanicEnabled)
            PanicTriggerSource.FAILED_PASSWORDS_AUTO_DESTROY ->
                settings.copy(failedPasswordsDestroyEnabled = !settings.failedPasswordsDestroyEnabled)
        }
    }

    /**
     * Updates the status of a specific trigger source in the provided settings state.
     */
    fun setTriggerSourceEnabled(source: PanicTriggerSource, enabled: Boolean, settings: SettingsState): SettingsState {
        return when (source) {
            PanicTriggerSource.ACCELEROMETER_SHAKE ->
                settings.copy(shakePanicEnabled = enabled)
            PanicTriggerSource.PROXIMITY_SCREEN_DOWN ->
                settings.copy(proximityPanicEnabled = enabled)
            PanicTriggerSource.HARDWARE_BUTTON_DOUBLE_PRESS ->
                settings.copy(hardwareButtonPanicEnabled = enabled)
            PanicTriggerSource.VOLUME_SEQUENCE_COMBO ->
                settings.copy(volumeComboPanicEnabled = enabled)
            PanicTriggerSource.CHARGER_UNPLUG_TRIGGER ->
                settings.copy(chargerUnplugPanicEnabled = enabled)
            PanicTriggerSource.HEADSET_UNPLUG_TRIGGER ->
                settings.copy(headsetUnplugPanicEnabled = enabled)
            PanicTriggerSource.FOUR_FINGER_TAP_GESTURE ->
                settings.copy(fourFingerTapPanicEnabled = enabled)
            PanicTriggerSource.THREE_FINGER_SWIPE_DOWN ->
                settings.copy(threeFingerSwipePanicEnabled = enabled)
            PanicTriggerSource.DEVICE_RAPID_FLIP_DOWN ->
                settings.copy(deviceFlipPanicEnabled = enabled)
            PanicTriggerSource.FLOATING_BALL_QUICK_TAP ->
                settings.copy(floatingBallPanicEnabled = enabled)
            PanicTriggerSource.FAILED_PASSWORDS_AUTO_DESTROY ->
                settings.copy(failedPasswordsDestroyEnabled = enabled)
        }
    }

    /**
     * Returns a list of currently active panic trigger sources for the given settings.
     */
    fun getActiveTriggerSources(settings: SettingsState): List<PanicTriggerSource> {
        return PanicTriggerSource.entries.filter { isSourceEnabled(it, settings) }
    }

    /**
     * Creates a KeyEventListener that monitors hardware button key down events
     * (e.g. Volume Down / Up) and triggers panic wipe on rapid double-press within 500ms.
     */
    fun createKeyEventListener(
        settingsSupplier: () -> SettingsState,
        onWipeSessionState: () -> Unit,
        onLoadDecoyUrl: (String) -> Unit
    ): KeyEventListener {
        return KeyEventListener { keyCode, event ->
            handleKeyEvent(keyCode, event, settingsSupplier(), onWipeSessionState, onLoadDecoyUrl)
        }
    }

    /**
     * Processes a key event for double-press hardware panic activation.
     */
    fun handleKeyEvent(
        keyCode: Int,
        event: KeyEvent?,
        settings: SettingsState,
        onWipeSessionState: () -> Unit,
        onLoadDecoyUrl: (String) -> Unit
    ): Boolean {
        if (!settings.hardwareButtonPanicEnabled) {
            return false
        }

        val isTargetKey = when (settings.hardwarePanicKey) {
            HardwarePanicKeyOption.VOLUME_DOWN -> keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
            HardwarePanicKeyOption.VOLUME_UP -> keyCode == KeyEvent.KEYCODE_VOLUME_UP
            HardwarePanicKeyOption.ANY_VOLUME -> keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP
        }

        if (isTargetKey && event?.action == KeyEvent.ACTION_DOWN) {
            val now = System.currentTimeMillis()
            if (now - lastHardwareKeyPressTime in 50..500) { // Double press within 500ms
                lastHardwareKeyPressTime = 0L
                triggerPanicWipeFromSource(
                    source = PanicTriggerSource.HARDWARE_BUTTON_DOUBLE_PRESS,
                    settings = settings,
                    onWipeSessionState = onWipeSessionState,
                    onLoadDecoyUrl = onLoadDecoyUrl
                )
                return true
            }
            lastHardwareKeyPressTime = now
        }
        return false
    }

    /**
     * Registers a custom BroadcastReceiver to monitor hardware volume changes, charger unplug,
     * and headphone disconnect events as system-wide panic triggers.
     */
    fun registerHardwareButtonBroadcastReceiver(
        settingsSupplier: () -> SettingsState,
        onTriggerPanic: (PanicTriggerSource) -> Unit,
        onLoadDecoyUrl: (String) -> Unit
    ) {
        if (isReceiverRegistered) return

        hardwareBroadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val action = intent?.action ?: return
                val settings = settingsSupplier()

                when (action) {
                    "android.media.VOLUME_CHANGED_ACTION" -> {
                        if (!settings.hardwareButtonPanicEnabled) return
                        val now = System.currentTimeMillis()
                        if (now - lastVolumeChangeTime in 50..500) {
                            lastVolumeChangeTime = 0L
                            onTriggerPanic(PanicTriggerSource.HARDWARE_BUTTON_DOUBLE_PRESS)
                        } else {
                            lastVolumeChangeTime = now
                        }
                    }
                    Intent.ACTION_POWER_DISCONNECTED -> {
                        if (settings.chargerUnplugPanicEnabled) {
                            onTriggerPanic(PanicTriggerSource.CHARGER_UNPLUG_TRIGGER)
                        }
                    }
                    android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY,
                    Intent.ACTION_HEADSET_PLUG -> {
                        if (settings.headsetUnplugPanicEnabled) {
                            val state = intent.getIntExtra("state", -1)
                            if (action == android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY || state == 0) {
                                onTriggerPanic(PanicTriggerSource.HEADSET_UNPLUG_TRIGGER)
                            }
                        }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            addAction(Intent.ACTION_HEADSET_PLUG)
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(hardwareBroadcastReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                context.registerReceiver(hardwareBroadcastReceiver, filter)
            }
            isReceiverRegistered = true
        } catch (e: Exception) {
            // Receiver registration fallback
        }
    }

    /**
     * Unregisters the hardware button BroadcastReceiver.
     */
    fun unregisterHardwareButtonBroadcastReceiver() {
        if (isReceiverRegistered && hardwareBroadcastReceiver != null) {
            try {
                context.unregisterReceiver(hardwareBroadcastReceiver)
            } catch (e: Exception) {
                // Ignore if already unregistered
            }
            isReceiverRegistered = false
            hardwareBroadcastReceiver = null
        }
    }

    /**
     * Evaluates trigger source against settings and executes panic wipe if enabled.
     */
    fun triggerPanicWipeFromSource(
        source: PanicTriggerSource,
        settings: SettingsState,
        onWipeSessionState: () -> Unit,
        onLoadDecoyUrl: (String) -> Unit
    ): Boolean {
        if (!isSourceEnabled(source, settings)) {
            return false
        }
        triggerPanicWipe(settings, onWipeSessionState, onLoadDecoyUrl)
        return true
    }

    /**
     * Executes instant memory scrub, purges WebView storage and cookies, and handles decoy diversion.
     */
    fun triggerPanicWipe(
        settings: SettingsState,
        onWipeSessionState: () -> Unit,
        onLoadDecoyUrl: (String) -> Unit
    ) {
        // 1. RAM Scrubbing & Memory Purge
        runCatching {
            WebStorage.getInstance().deleteAllData()
        }
        runCatching {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
        runCatching {
            WebView(context).clearCache(true)
            com.example.util.CacheManagementUtility.ensureWebViewCacheDirectoriesExist(context)
        }

        // Wipe runtime tab/session states in ViewModel
        onWipeSessionState()

        // Request Garbage Collection
        System.gc()

        // 2. Redirect according to user setting
        runCatching {
            when (settings.panicDivertOption) {
                PanicDivertOption.DECOY_APP -> {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(settings.decoyAppPackage)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        context.startActivity(launchIntent)
                    } else {
                        // Fallback to decoy URL if package intent not found
                        onLoadDecoyUrl(settings.decoyUrl)
                    }
                }
                PanicDivertOption.DECOY_URL -> {
                    val targetUrl = settings.decoyUrl.ifBlank { "https://www.google.com" }
                    onLoadDecoyUrl(targetUrl)
                }
                PanicDivertOption.HOME_SCREEN -> {
                    val activity = (context as? android.app.Activity)
                    val moved = activity?.moveTaskToBack(true) ?: false
                    if (!moved) {
                        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                            addCategory(Intent.CATEGORY_HOME)
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        }
                        context.startActivity(homeIntent)
                    }
                }
            }
        }.onFailure {
            // Fallback to loading decoy URL if external activity launch is blocked
            onLoadDecoyUrl(settings.decoyUrl)
        }
    }

    /**
     * Standard RAM purge called on app minimize or session reset.
     */
    fun purgeMemory() {
        runCatching {
            WebStorage.getInstance().deleteAllData()
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
        System.gc()
    }
}
