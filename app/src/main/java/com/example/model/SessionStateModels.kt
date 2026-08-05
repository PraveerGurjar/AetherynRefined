package com.example.model

import java.security.MessageDigest

enum class PanicActionMode(val displayName: String, val description: String) {
    TOTAL_DESTROY("Nuclear Destroy Mode", "Self-destructs EVERYTHING: clears all tabs, sessions, tab passwords, cookies, cache, and resets all settings to zero.")
}

/**
 * Floating Ball Action options.
 */
enum class FloatingBallAction(val displayName: String, val summary: String) {
    NONE("Disabled / None", "No action executed"),
    PANIC_WIPE("Nuclear Panic Destroy", "☢️ Self-destructs all tabs, sessions, tab passwords & settings"),
    TOTAL_DESTROY("Nuclear Panic Destroy", "☢️ Self-destructs all tabs, sessions, tab passwords & settings"),
    NEW_TAB("Open New Tab", "Spawns a clean new tab in active session"),
    CLOSE_TAB("Close Active Tab", "Closes current active tab"),
    NEXT_SESSION("Switch to Next Session", "Cycles through active multi-session slots"),
    PROXIMITY_BLACKOUT("Toggle Blackout Shield", "Covers screen with pitch black overlay"),
    TOGGLE_SETTINGS("Open Settings Panel", "Toggles preferences overlay"),
    CLEAR_CACHE("Purge Web Cache", "Clears browser web cache instantly"),
    GO_HOME("Go to Clean Dashboard", "Loads clean about:blank home page"),
    TOGGLE_SCRATCHPAD("Toggle Vault Notes", "Opens floating vault scratchpad pad")
}

/**
 * Floating Ball visual aesthetic styles.
 */
enum class FloatingBallStyle(val displayName: String, val description: String) {
    ORB("Classic Glowing Orb", "Radiant neon sphere with animated aura ring"),
    SHIELD("Stealth Aegis Shield", "Metallic tactical emblem with glowing inner crest"),
    CYBER_PULSE("Cyber Pulse Ring", "Pulsing outer radar ring with cyber crosshair"),
    HOLOGRAPHIC("Holographic Core", "Glassy translucent core with rotating shimmer"),
    DARK_PEARL("Dark Stealth Pearl", "Sleek obsidian pearl with primary accent rim"),
    NEON_HEX("Neon Hexagon", "Sharp hexagonal badge with glowing neon edges")
}

/**
 * Floating Ball size dimensions.
 */
enum class FloatingBallSize(val displayName: String, val sizeDp: Int) {
    SMALL("Small (44 dp)", 44),
    MEDIUM("Medium (56 dp)", 56),
    LARGE("Large (68 dp)", 68),
    XLARGE("Extra Large (80 dp)", 80)
}

/**
 * Options for lockdown enforcement after password failures.
 */
enum class LockdownPenalty(val displayName: String, val description: String, val lockDurationMinutes: Long) {
    TERMINATE_AND_WIPE(
        displayName = "Permanently Terminate & Wipe Tab",
        description = "Immediately closes and wipes the tab data from memory.",
        lockDurationMinutes = -1L
    ),
    LOCK_1_MIN(
        displayName = "Lock & Hide for 1 Minute",
        description = "Locks and hides the tab for 1 minute before allowing another unlock attempt.",
        lockDurationMinutes = 1L
    ),
    LOCK_5_MINS(
        displayName = "Lock & Hide for 5 Minutes",
        description = "Locks and hides the tab for 5 minutes before allowing another unlock attempt.",
        lockDurationMinutes = 5L
    ),
    LOCK_15_MINS(
        displayName = "Lock & Hide for 15 Minutes",
        description = "Locks and hides the tab for 15 minutes before allowing another unlock attempt.",
        lockDurationMinutes = 15L
    ),
    LOCK_30_MINS(
        displayName = "Lock & Hide for 30 Minutes",
        description = "Locks and hides the tab for 30 minutes before allowing another unlock attempt.",
        lockDurationMinutes = 30L
    ),
    LOCK_60_MINS(
        displayName = "Lock & Hide for 60 Minutes",
        description = "Locks and hides the tab for 60 minutes before allowing another unlock attempt.",
        lockDurationMinutes = 60L
    )
}

/**
 * Supported privacy search engines.
 */
enum class SearchEngine(val displayName: String, val searchUrlPrefix: String, val homePageUrl: String) {
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q=", "https://duckduckgo.com"),
    SEARX("SearXNG", "https://searx.org/search?q=", "https://searx.org"),
    BRAVE("Brave Search", "https://search.brave.com/search?q=", "https://search.brave.com"),
    STARTPAGE("Startpage", "https://www.startpage.com/sp/search?query=", "https://www.startpage.com"),
    GOOGLE("Google", "https://www.google.com/search?q=", "https://www.google.com"),
    CUSTOM("Custom Search Engine", "", "")
}

/**
 * User-Agent Spoofing Presets.
 */
enum class UserAgentPreset(val displayName: String, val userAgentString: String?) {
    DEFAULT_ANDROID("Default Mobile Android", null),
    CHROME_DESKTOP("Chrome Desktop (Windows)", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"),
    FIREFOX_DESKTOP("Firefox Desktop (Windows)", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:121.0) Gecko/20100101 Firefox/121.0"),
    IPHONE_SAFARI("Safari Mobile (iOS iPhone)", "Mozilla/5.0 (iPhone; CPU iPhone OS 17_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Mobile/15E148 Safari/604.1"),
    CUSTOM("Custom User-Agent String", "")
}

/**
 * DNS-over-HTTPS Resolver Presets.
 */
enum class DohProviderPreset(val displayName: String, val url: String) {
    CLOUDFLARE("Cloudflare (1.1.1.1)", "https://1.1.1.1/dns-query"),
    QUAD9("Quad9 (9.9.9.9)", "https://dns.quad9.net/dns-query"),
    GOOGLE("Google DNS (8.8.8.8)", "https://dns.google/dns-query"),
    CUSTOM("Custom Resolver Endpoint", "")
}

/**
 * Address Bar position preference.
 */
enum class AddressBarPosition(val displayName: String) {
    TOP("Top Address Bar"),
    BOTTOM("Bottom Navigation Bar")
}

/**
 * Application Theme Mode.
 */
enum class AppThemeMode(val displayName: String, val description: String) {
    DARK_STEALTH("Obsidian Stealth", "OLED pitch dark palette with neon cyan privacy accents"),
    CYBERPUNK_NEON("Cyberpunk Neon", "High-octane neon magenta, cyan, and deep indigo canvas"),
    EMERALD_VAULT("Emerald Shield", "Vibrant emerald green and deep matrix dark theme"),
    DEEP_OCEAN("Deep Ocean", "Sapphire blue and deep sea navy palette"),
    AMETHYST_VAULT("Amethyst Vault", "Royal purple, electric violet, and onyx dark canvas"),
    WARM_AMBER("Warm Amber", "Sunset orange, warm gold, and dark amber canvas"),
    LIGHT_CLEAN("Clean Light", "Crisp high-visibility modern light surface with soft slate accents"),
    MONOCHROME("High-Contrast Monochrome", "Pure stark black & white high-contrast stealth mode"),
    CUSTOM("Custom Tailored", "Custom primary, accent, and background colors set by you"),
    SYSTEM_AUTO("System Default", "Automatically match your OS light/dark preference")
}

/**
 * Options for panic mode diversion.
 */
enum class PanicDivertOption(val displayName: String) {
    DECOY_APP("Launch Decoy System App"),
    DECOY_URL("Load Neutral Decoy Web Page"),
    HOME_SCREEN("Exit Immediately to Home Screen")
}

/**
 * Options for Emergency Hardware Key double-press panic trigger.
 */
enum class HardwarePanicKeyOption(val displayName: String) {
    VOLUME_DOWN("Volume Down Double-Press"),
    VOLUME_UP("Volume Up Double-Press"),
    ANY_VOLUME("Any Volume Key Double-Press")
}

/**
 * Corner touch zones for session switching gestures.
 */
enum class SessionCornerZone(val displayName: String, val defaultX: Float, val defaultY: Float) {
    TOP_LEFT("Top-Left Corner", 0.10f, 0.10f),
    TOP_RIGHT("Top-Right Corner", 0.90f, 0.10f),
    BOTTOM_LEFT("Bottom-Left Corner", 0.10f, 0.90f),
    BOTTOM_RIGHT("Bottom-Right Corner", 0.90f, 0.90f),
    CUSTOM("Custom Coordinates", 0.50f, 0.50f)
}

/**
 * Representation of an isolated browser tab.
 */
data class BrowserTab(
    val id: String,
    val url: String,
    val title: String = "New Tab",
    val passwordHash: String? = null,
    val isLocked: Boolean = false,
    val failedAttempts: Int = 0,
    val lockedUntilTimestamp: Long = 0L,
    val maskedTitle: String = "Secured Session [Locked]",
    val isLoading: Boolean = false,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val pendingUrlToLoad: String? = null
) {
    fun isTemporarilyLockedOut(): Boolean {
        return System.currentTimeMillis() < lockedUntilTimestamp
    }

    fun remainingLockoutMinutes(): Long {
        val diffMs = lockedUntilTimestamp - System.currentTimeMillis()
        return if (diffMs > 0) (diffMs / 60_000) + 1 else 0
    }

    companion object {
        fun hashPassword(password: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(password.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}

/**
 * Isolated runtime session containing its own set of tabs and gesture switcher configuration.
 */
data class Session(
    val sessionId: Int, // 1, 2, or 3
    val name: String = "Session $sessionId",
    val tabs: List<BrowserTab> = listOf(BrowserTab(id = "tab_${sessionId}_1", url = "about:blank", title = "New Tab")),
    val activeTabId: String? = "tab_${sessionId}_1",
    val tapLocationXPercent: Float = 0.1f,
    val tapLocationYPercent: Float = 0.1f,
    val requiredTaps: Int = 5
) {
    val activeTab: BrowserTab?
        get() = tabs.find { it.id == activeTabId } ?: tabs.firstOrNull()
}

/**
 * Global settings configuration persisted in DataStore.
 */
data class SettingsState(
    // 1. Security & Isolation
    val enableFlagSecure: Boolean = false,
    val appPasswordLockEnabled: Boolean = false,
    val appPasswordHash: String = "",
    val enableUnlockWipeOption: Boolean = true,
    val unlockWipeCheckboxText: String = "Wipe and restart tab on unlock",
    val unlockWipeRedirectUrl: String = "about:blank",
    val showPrivacyShieldBadge: Boolean = true,
    val quickPanicButtonTopBar: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val penaltyOption: LockdownPenalty = LockdownPenalty.TERMINATE_AND_WIPE,
    val maxUnlockAttempts: Int = 3,
    val autoClearClipboardMinutes: Int = 1, // 0 = never, 1, 3, 5
    val autoLockTabMinutes: Int = 5,
    val isolatedClipboardEnabled: Boolean = true,
    val hiddenChatsEmoji: String = "🔒",

    // 2. Web Engine & Rendering
    val javaScriptEnabled: Boolean = true,
    val blockCookies: Boolean = true,
    val blockTrackersEnabled: Boolean = true,
    val doNotTrackEnabled: Boolean = true,
    val httpsOnlyEnabled: Boolean = true,
    val desktopSiteDefault: Boolean = false,
    val userAgentPreset: UserAgentPreset = UserAgentPreset.DEFAULT_ANDROID,
    val customUserAgent: String = "",
    val loadImages: Boolean = true,
    val blockPopups: Boolean = true,

    // 3. Search & Address Bar
    val searchEngine: SearchEngine = SearchEngine.DUCKDUCKGO,
    val customSearchPrefixUrl: String = "https://duckduckgo.com/?q=",
    val homepageOption: String = "DEFAULT_ENGINE_HOME", // "DEFAULT_ENGINE_HOME", "Clean Dashboard", or "Custom URL"
    val customHomepageUrl: String = "https://duckduckgo.com",
    val addressBarPosition: AddressBarPosition = AddressBarPosition.TOP,
    val showTopBarNavButtons: Boolean = true,
    val showTopBarSearchEngineSwitcher: Boolean = true,
    val showTopBarTabManager: Boolean = true,
    val showTopBarScratchpad: Boolean = true,

    // 4. Network & Encrypted Routing
    val enableDoH: Boolean = true,
    val dohProviderPreset: DohProviderPreset = DohProviderPreset.CLOUDFLARE,
    val dohResolverUrl: String = "https://1.1.1.1/dns-query",
    val proxyEnabled: Boolean = false,
    val proxyType: String = "HTTP", // "HTTP" or "SOCKS5"
    val proxyHost: String = "",
    val proxyPort: Int = 8080,

    // 5. Hardware Sensors & Panic & Destroy Mode
    val panicActionMode: PanicActionMode = PanicActionMode.TOTAL_DESTROY,
    val shakePanicEnabled: Boolean = true,
    val shakeSensitivity: Float = 2.7f,
    val proximityBlackoutEnabled: Boolean = false,
    val proximityPanicEnabled: Boolean = false,
    val proximitySensitivityThresholdCm: Float = 4.0f,
    val hardwareButtonPanicEnabled: Boolean = true,
    val volumeComboPanicEnabled: Boolean = true,
    val chargerUnplugPanicEnabled: Boolean = false,
    val headsetUnplugPanicEnabled: Boolean = false,
    val fourFingerTapPanicEnabled: Boolean = false,
    val threeFingerSwipePanicEnabled: Boolean = true,
    val deviceFlipPanicEnabled: Boolean = false,
    val floatingBallPanicEnabled: Boolean = true,
    val failedPasswordsDestroyEnabled: Boolean = true,
    val hardwarePanicKey: HardwarePanicKeyOption = HardwarePanicKeyOption.VOLUME_DOWN,
    val panicDivertOption: PanicDivertOption = PanicDivertOption.DECOY_URL,
    val decoyAppPackage: String = "com.android.calculator2",
    val decoyUrl: String = "https://en.wikipedia.org",

    // 6. Multi-Session & Gestures
    val enabledSessionsCount: Int = 3, // 1, 2, or 3
    val gestureRequiredTaps: Int = 5, // 3, 5, 7, 10
    val sessionMaskTitle: String = "Secured Session",
    val session1Corner: SessionCornerZone = SessionCornerZone.TOP_LEFT,
    val session1CustomX: Float = 0.10f,
    val session1CustomY: Float = 0.10f,
    val session2Corner: SessionCornerZone = SessionCornerZone.TOP_RIGHT,
    val session2CustomX: Float = 0.90f,
    val session2CustomY: Float = 0.10f,
    val session3Corner: SessionCornerZone = SessionCornerZone.BOTTOM_RIGHT,
    val session3CustomX: Float = 0.90f,
    val session3CustomY: Float = 0.90f,

    // 7. Appearance & Branding
    val appDisplayName: String = "Aetheryn",
    val hideHomeScreenBranding: Boolean = false,
    val customIconUri: String = "",
    val homeWallpaperUri: String = "",
    val homeWallpaperType: String = "NONE", // "NONE", "GALLERY", "URL"
    val themeMode: AppThemeMode = AppThemeMode.LIGHT_CLEAN,
    val customPrimaryColorHex: String = "#00E5FF",
    val customAccentColorHex: String = "#00E676",
    val customBackgroundColorHex: String = "#080C14",
    val customIsDarkContent: Boolean = true,

    // 8. Battery & Power Saver Management
    val batterySaverEnabled: Boolean = true,
    val batterySaverThresholdPercent: Int = 20,

    // 9. Periodic Idle Cache Cleanup
    val idleCacheCleanupEnabled: Boolean = true,
    val idleCacheTimeoutSeconds: Int = 60,

    // 10. Floating Quick Action Ball
    val floatingBallEnabled: Boolean = false,
    val floatingBallLocked: Boolean = false,
    val floatingBallPositionX: Float = 0.85f,
    val floatingBallPositionY: Float = 0.50f,
    val floatingBallStyle: FloatingBallStyle = FloatingBallStyle.ORB,
    val floatingBallSize: FloatingBallSize = FloatingBallSize.MEDIUM,
    val floatingBallColorHex: String = "#00E5FF",
    val floatingBallOpacity: Float = 0.85f,
    val floatingBallIcon: String = "Zap",

    val floatingSingleTapAction: FloatingBallAction = FloatingBallAction.NEW_TAB,
    val floatingDoubleTapAction: FloatingBallAction = FloatingBallAction.PANIC_WIPE,
    val floatingTripleTapAction: FloatingBallAction = FloatingBallAction.TOTAL_DESTROY,
    val floatingLongPressAction: FloatingBallAction = FloatingBallAction.PROXIMITY_BLACKOUT,
    val floatingSwipeUpAction: FloatingBallAction = FloatingBallAction.NEXT_SESSION,
    val floatingSwipeDownAction: FloatingBallAction = FloatingBallAction.GO_HOME,
    val floatingSwipeSideAction: FloatingBallAction = FloatingBallAction.TOGGLE_SETTINGS,

    // 11. Developer Options & About App State
    val showDeveloperLaunchTip: Boolean = true,
    val isDeveloperModeUnlocked: Boolean = false,
    val devBuildNumber: String = "849201-AETH-v2.5.8",
    val devVerbosePrivacyLogs: Boolean = false,
    val devSimulatedNetworkLatency: String = "Disabled (Direct Fast)",
    val devStrictWebRtcBlock: Boolean = true,
    val devCanvasFingerprintNoise: Boolean = true,
    val devDisableCacheOnFly: Boolean = false,
    val devForceSslValidationStrict: Boolean = true
)

/**
 * Overall UI State for the StealthBrowser application.
 */
data class BrowserUiState(
    val sessions: List<Session> = listOf(
        Session(sessionId = 1),
        Session(sessionId = 2),
        Session(sessionId = 3)
    ),
    val activeSessionId: Int = 1,
    val settings: SettingsState = SettingsState(),
    val isProximityBlackoutActive: Boolean = false,
    val isolatedClipboardText: String? = null,
    val showTabManager: Boolean = false,
    val showSettingsScreen: Boolean = false,
    val showPasswordUnlockDialogTabId: String? = null,
    val showSetPasswordDialogTabId: String? = null,
    val showRemovePasswordDialogTabId: String? = null,
    val statusMessage: String? = null,
    val currentDecoyPageUrl: String? = null,
    val currentBatteryLevel: Int = 100,
    val isBatteryCharging: Boolean = false,
    val isLowBatteryThrottled: Boolean = false,
    val lastCacheCleanupTimestamp: Long? = null,
    val totalCacheClearedBytes: Long = 0L,
    val isBrowserIdle: Boolean = false,
    val blockedTrackersCount: Int = 0,
    val vaultScratchpadNote: String = "",
    val showVaultScratchpad: Boolean = false,
    val isAppLocked: Boolean = false
) {
    val activeSession: Session
        get() = sessions.find { it.sessionId == activeSessionId } ?: sessions.first()
}

