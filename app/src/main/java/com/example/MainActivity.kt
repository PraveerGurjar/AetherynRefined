package com.example

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import com.example.engine.KeyEventListener
import com.example.engine.PanicEngine
import com.example.engine.PanicTriggerSource
import com.example.model.AppThemeMode
import com.example.model.HardwarePanicKeyOption
import com.example.sensor.ProximityAndPanicManager
import com.example.ui.components.AppLockOverlayScreen
import com.example.ui.components.ProximityBlackoutOverlay
import com.example.util.CacheManagementUtility
import com.example.ui.components.SessionSwitcherOverlay
import com.example.ui.components.SettingsScreen
import com.example.ui.screens.HomeScreen
import com.example.viewmodel.BrowserViewModel
import kotlinx.coroutines.delay

class MainActivity : BaseActivity() {

    private val viewModel: BrowserViewModel by viewModels()
    private lateinit var sensorManager: ProximityAndPanicManager
    private val panicEngine by lazy { PanicEngine(this) }
    private lateinit var keyEventListener: KeyEventListener

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Setup PanicEngine KeyEventListener for hardware double-press panic trigger
        keyEventListener = panicEngine.createKeyEventListener(
            settingsSupplier = { viewModel.uiState.value.settings },
            onWipeSessionState = { viewModel.handlePanicTrigger(PanicTriggerSource.HARDWARE_BUTTON_DOUBLE_PRESS) },
            onLoadDecoyUrl = { url -> viewModel.loadUrlInActiveTab(url) }
        )

        // 1. Hardware Sensor Integration
        sensorManager = ProximityAndPanicManager(
            context = this,
            onProximityChanged = { isCovered ->
                viewModel.setProximityBlackout(isCovered)
            },
            onPanicShakeTriggered = {
                viewModel.handlePanicTrigger(PanicTriggerSource.ACCELEROMETER_SHAKE)
            },
            onPanicProximityTriggered = {
                viewModel.handlePanicTrigger(PanicTriggerSource.PROXIMITY_SCREEN_DOWN)
            },
            onPanicFlipTriggered = {
                viewModel.handlePanicTrigger(PanicTriggerSource.DEVICE_RAPID_FLIP_DOWN)
            }
        )

        enableEdgeToEdge()
        CacheManagementUtility.ensureWebViewCacheDirectoriesExist(this)

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            val view = LocalView.current

            LaunchedEffect(Unit) {
                delay(50)
                view.requestLayout()
                view.invalidate()
                delay(150)
                view.requestLayout()
                view.invalidate()
            }

            val activeTab = uiState.activeSession.activeTab
            val isProtectedOrLocked = activeTab != null && activeTab.isLocked
            val shouldBeSecure = uiState.settings.enableFlagSecure || isProtectedOrLocked

            // Update FLAG_SECURE dynamically based on settings or protected/locked active tab
            DisposableEffect(shouldBeSecure) {
                setSecureFlagEnabled(shouldBeSecure)
                onDispose { }
            }

            // Update sensor sensitivity, panic triggers & battery throttling dynamically
            DisposableEffect(
                uiState.settings.shakeSensitivity,
                uiState.settings.shakePanicEnabled,
                uiState.settings.proximityPanicEnabled,
                uiState.settings.deviceFlipPanicEnabled,
                uiState.settings.proximitySensitivityThresholdCm,
                uiState.isLowBatteryThrottled
            ) {
                sensorManager.setShakeSensitivity(uiState.settings.shakeSensitivity)
                sensorManager.setShakePanicEnabled(uiState.settings.shakePanicEnabled)
                sensorManager.setProximityPanicEnabled(uiState.settings.proximityPanicEnabled)
                sensorManager.setDeviceFlipPanicEnabled(uiState.settings.deviceFlipPanicEnabled)
                sensorManager.setProximityThresholdCm(uiState.settings.proximitySensitivityThresholdCm)
                sensorManager.setLowBatteryThrottled(uiState.isLowBatteryThrottled)
                onDispose { }
            }

            InvisiQTheme(settings = uiState.settings) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (uiState.isAppLocked) {
                            AppLockOverlayScreen(
                                onUnlock = { password -> viewModel.unlockAppWithPassword(password) },
                                statusMessage = uiState.statusMessage
                            )
                        } else if (uiState.showSettingsScreen) {
                            SettingsScreen(
                                settings = uiState.settings,
                                onSettingsChanged = { updated -> viewModel.updateSettings(updated) },
                                onBack = { viewModel.setShowSettingsScreen(false) },
                                currentBatteryLevel = uiState.currentBatteryLevel,
                                isBatteryCharging = uiState.isBatteryCharging,
                                isLowBatteryThrottled = uiState.isLowBatteryThrottled,
                                lastCacheCleanupTimestamp = uiState.lastCacheCleanupTimestamp,
                                totalCacheClearedBytes = uiState.totalCacheClearedBytes,
                                isBrowserIdle = uiState.isBrowserIdle,
                                onManualCacheCleanup = { viewModel.triggerManualCacheCleanup() },
                                onManualDestroy = { viewModel.executeManualDestroy() },
                                onExportData = { viewModel.exportSettingsToJson() },
                                onImportData = { json -> viewModel.importSettingsFromJson(json) }
                            )
                        } else {
                            HomeScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onOpenSettings = { viewModel.setShowSettingsScreen(true) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        viewModel.recordUserInteraction()
        return super.dispatchTouchEvent(ev)
    }

    override fun onResume() {
        super.onResume()
        val settings = viewModel.uiState.value.settings
        val activeTab = viewModel.uiState.value.activeSession.activeTab
        val isProtectedOrLocked = activeTab != null && activeTab.isLocked
        setSecureFlagEnabled(settings.enableFlagSecure || isProtectedOrLocked)
        sensorManager.startListening()
        panicEngine.registerHardwareButtonBroadcastReceiver(
            settingsSupplier = { viewModel.uiState.value.settings },
            onTriggerPanic = { source -> viewModel.handlePanicTrigger(source) },
            onLoadDecoyUrl = { url -> viewModel.loadUrlInActiveTab(url) }
        )
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        viewModel.lockAllProtectedTabs()
        viewModel.lockAppIfEnabled()
        val settings = viewModel.uiState.value.settings
        val activeTab = viewModel.uiState.value.activeSession.activeTab
        if (settings.enableFlagSecure || (activeTab != null && activeTab.isLocked)) {
            setSecureFlagEnabled(true)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.stopListening()
        panicEngine.unregisterHardwareButtonBroadcastReceiver()
        viewModel.lockAllProtectedTabs()
        viewModel.lockAppIfEnabled()
        // Mask screen thumbnail in Recents list if FLAG_SECURE is enabled or active tab is locked
        val settings = viewModel.uiState.value.settings
        val activeTab = viewModel.uiState.value.activeSession.activeTab
        if (settings.enableFlagSecure || (activeTab != null && activeTab.isLocked)) {
            setSecureFlagEnabled(true)
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.lockAllProtectedTabs()
        viewModel.lockAppIfEnabled()
        // Scrub RAM and clear temporary cache on app minimize
        viewModel.clearIsolatedClipboard()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_BACKGROUND) {
            viewModel.triggerPanicWipe()
        }
    }

    @SuppressLint("RestrictedApi")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (keyEventListener.onKeyEvent(event.keyCode, event)) {
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyEventListener.onKeyEvent(keyCode, event)) {
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}

fun parseHexColor(hex: String, defaultColor: Color): Color {
    return try {
        val sanitized = hex.trim().removePrefix("#")
        val colorInt = when (sanitized.length) {
            6 -> android.graphics.Color.parseColor("#FF$sanitized")
            8 -> android.graphics.Color.parseColor("#$sanitized")
            else -> return defaultColor
        }
        Color(colorInt)
    } catch (e: Exception) {
        defaultColor
    }
}

@Composable
fun InvisiQTheme(
    settings: com.example.model.SettingsState = com.example.model.SettingsState(),
    content: @Composable () -> Unit
) {
    val darkStealth = darkColorScheme(
        primary = Color(0xFF00E5FF),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF004D40),
        onPrimaryContainer = Color(0xFF80D8FF),
        secondary = Color(0xFF00E676),
        background = Color(0xFF080C14),
        surface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFF1E293B),
        surfaceContainer = Color(0xFF141E33),
        surfaceContainerHigh = Color(0xFF1E2B45),
        surfaceContainerHighest = Color(0xFF283857),
        error = Color(0xFFFF5252),
        errorContainer = Color(0xFF5C0000)
    )

    val cyberpunkNeon = darkColorScheme(
        primary = Color(0xFFFF007F),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF6B003A),
        onPrimaryContainer = Color(0xFFFF80C0),
        secondary = Color(0xFF00F0FF),
        background = Color(0xFF0D0221),
        surface = Color(0xFF190A38),
        surfaceVariant = Color(0xFF281154),
        surfaceContainer = Color(0xFF200C45),
        surfaceContainerHigh = Color(0xFF2F1463),
        surfaceContainerHighest = Color(0xFF3F1C82),
        error = Color(0xFFFF3366)
    )

    val emeraldVault = darkColorScheme(
        primary = Color(0xFF00E676),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF004D20),
        onPrimaryContainer = Color(0xFFB9F6CA),
        secondary = Color(0xFF69F0AE),
        background = Color(0xFF04150C),
        surface = Color(0xFF0B2818),
        surfaceVariant = Color(0xFF143D26),
        surfaceContainer = Color(0xFF0E331F),
        surfaceContainerHigh = Color(0xFF174D2F),
        surfaceContainerHighest = Color(0xFF21683F),
        error = Color(0xFFFF5252)
    )

    val deepOcean = darkColorScheme(
        primary = Color(0xFF29B6F6),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF00365D),
        onPrimaryContainer = Color(0xFFB3E5FC),
        secondary = Color(0xFF00E5FF),
        background = Color(0xFF03101E),
        surface = Color(0xFF091F38),
        surfaceVariant = Color(0xFF132F52),
        surfaceContainer = Color(0xFF0C2747),
        surfaceContainerHigh = Color(0xFF173860),
        surfaceContainerHighest = Color(0xFF224A7A),
        error = Color(0xFFFF5252)
    )

    val amethystVault = darkColorScheme(
        primary = Color(0xFFD500F9),
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A005B),
        onPrimaryContainer = Color(0xFFEA80FC),
        secondary = Color(0xFFB388FF),
        background = Color(0xFF10051A),
        surface = Color(0xFF1D0B2E),
        surfaceVariant = Color(0xFF2C1445),
        surfaceContainer = Color(0xFF25103B),
        surfaceContainerHigh = Color(0xFF341A52),
        surfaceContainerHighest = Color(0xFF432369),
        error = Color(0xFFFF5252)
    )

    val warmAmber = darkColorScheme(
        primary = Color(0xFFFF9100),
        onPrimary = Color.Black,
        primaryContainer = Color(0xFF663800),
        onPrimaryContainer = Color(0xFFFFD180),
        secondary = Color(0xFFFFD600),
        background = Color(0xFF1A0F02),
        surface = Color(0xFF2B1A06),
        surfaceVariant = Color(0xFF3D270B),
        surfaceContainer = Color(0xFF342108),
        surfaceContainerHigh = Color(0xFF49300C),
        surfaceContainerHighest = Color(0xFF5F3F10),
        error = Color(0xFFFF5252)
    )

    val monochromeColors = darkColorScheme(
        primary = Color(0xFFFFFFFF),
        onPrimary = Color(0xFF000000),
        primaryContainer = Color(0xFF333333),
        onPrimaryContainer = Color(0xFFFFFFFF),
        secondary = Color(0xFFE0E0E0),
        onSecondary = Color(0xFF000000),
        background = Color(0xFF000000),
        onBackground = Color(0xFFFFFFFF),
        surface = Color(0xFF121212),
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF242424),
        surfaceContainer = Color(0xFF1E1E1E),
        surfaceContainerHigh = Color(0xFF2D2D2D),
        surfaceContainerHighest = Color(0xFF3D3D3D),
        onSurfaceVariant = Color(0xFFEEEEEE),
        outline = Color(0xFFFFFFFF),
        outlineVariant = Color(0xFF888888),
        error = Color(0xFFFFFFFF),
        errorContainer = Color(0xFF444444)
    )

    val lightColors = lightColorScheme(
        primary = Color(0xFF006689),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFC2E8FF),
        onPrimaryContainer = Color(0xFF001E2C),
        secondary = Color(0xFF00838F),
        background = Color(0xFFF4F9FC),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFE1ECF2),
        surfaceContainer = Color(0xFFEAEFF5),
        surfaceContainerHigh = Color(0xFFE3E9F0),
        surfaceContainerHighest = Color(0xFFDCE3EA),
        error = Color(0xFFBA1A1A),
        errorContainer = Color(0xFFFFDAD6)
    )

    val customColors = if (settings.customIsDarkContent) {
        val primary = parseHexColor(settings.customPrimaryColorHex, Color(0xFF00E5FF))
        val secondary = parseHexColor(settings.customAccentColorHex, Color(0xFF00E676))
        val bg = parseHexColor(settings.customBackgroundColorHex, Color(0xFF080C14))
        darkColorScheme(
            primary = primary,
            onPrimary = Color.Black,
            secondary = secondary,
            background = bg,
            surface = bg,
            surfaceVariant = Color(0xFF1E293B),
            surfaceContainer = Color(0xFF141E33),
            surfaceContainerHigh = Color(0xFF1E2B45),
            surfaceContainerHighest = Color(0xFF283857)
        )
    } else {
        val primary = parseHexColor(settings.customPrimaryColorHex, Color(0xFF006689))
        val secondary = parseHexColor(settings.customAccentColorHex, Color(0xFF00838F))
        val bg = parseHexColor(settings.customBackgroundColorHex, Color(0xFFF4F9FC))
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            secondary = secondary,
            background = bg,
            surface = Color.White,
            surfaceVariant = Color(0xFFE1ECF2),
            surfaceContainer = Color(0xFFEAEFF5),
            surfaceContainerHigh = Color(0xFFE3E9F0),
            surfaceContainerHighest = Color(0xFFDCE3EA)
        )
    }

    val colorScheme = when (settings.themeMode) {
        AppThemeMode.DARK_STEALTH -> darkStealth
        AppThemeMode.CYBERPUNK_NEON -> cyberpunkNeon
        AppThemeMode.EMERALD_VAULT -> emeraldVault
        AppThemeMode.DEEP_OCEAN -> deepOcean
        AppThemeMode.AMETHYST_VAULT -> amethystVault
        AppThemeMode.WARM_AMBER -> warmAmber
        AppThemeMode.LIGHT_CLEAN -> lightColors
        AppThemeMode.MONOCHROME -> monochromeColors
        AppThemeMode.CUSTOM -> customColors
        AppThemeMode.SYSTEM_AUTO -> if (isSystemInDarkTheme()) darkStealth else lightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
