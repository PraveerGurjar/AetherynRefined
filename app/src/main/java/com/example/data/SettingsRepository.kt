package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AddressBarPosition
import com.example.model.AppThemeMode
import com.example.model.DohProviderPreset
import com.example.model.FloatingBallAction
import com.example.model.FloatingBallSize
import com.example.model.FloatingBallStyle
import com.example.model.HardwarePanicKeyOption
import com.example.model.LockdownPenalty
import com.example.model.PanicActionMode
import com.example.model.PanicDivertOption
import com.example.model.SearchEngine
import com.example.model.SessionCornerZone
import com.example.model.SettingsState
import com.example.model.UserAgentPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stealth_browser_prefs")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ENABLE_FLAG_SECURE = booleanPreferencesKey("enable_flag_secure")
        val APP_PASSWORD_LOCK_ENABLED = booleanPreferencesKey("app_password_lock_enabled")
        val APP_PASSWORD_HASH = stringPreferencesKey("app_password_hash")
        val ENABLE_UNLOCK_WIPE_OPTION = booleanPreferencesKey("enable_unlock_wipe_option")
        val UNLOCK_WIPE_CHECKBOX_TEXT = stringPreferencesKey("unlock_wipe_checkbox_text")
        val UNLOCK_WIPE_REDIRECT_URL = stringPreferencesKey("unlock_wipe_redirect_url")
        val SHOW_PRIVACY_SHIELD_BADGE = booleanPreferencesKey("show_privacy_shield_badge")
        val QUICK_PANIC_BUTTON_TOP_BAR = booleanPreferencesKey("quick_panic_button_top_bar")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val PENALTY_OPTION = stringPreferencesKey("penalty_option")
        val MAX_UNLOCK_ATTEMPTS = intPreferencesKey("max_unlock_attempts")
        val AUTO_CLEAR_CLIPBOARD = intPreferencesKey("auto_clear_clipboard")
        val AUTO_LOCK_TAB = intPreferencesKey("auto_lock_tab")
        val ISOLATED_CLIPBOARD_ENABLED = booleanPreferencesKey("isolated_clipboard_enabled")
        val HIDDEN_CHATS_EMOJI = stringPreferencesKey("hidden_chats_emoji")

        val JAVASCRIPT_ENABLED = booleanPreferencesKey("javascript_enabled")
        val BLOCK_COOKIES = booleanPreferencesKey("block_cookies")
        val BLOCK_TRACKERS_ENABLED = booleanPreferencesKey("block_trackers_enabled")
        val DO_NOT_TRACK = booleanPreferencesKey("do_not_track")
        val HTTPS_ONLY_ENABLED = booleanPreferencesKey("https_only_enabled")
        val DESKTOP_SITE = booleanPreferencesKey("desktop_site")
        val USER_AGENT_PRESET = stringPreferencesKey("user_agent_preset")
        val CUSTOM_USER_AGENT = stringPreferencesKey("custom_user_agent")
        val LOAD_IMAGES = booleanPreferencesKey("load_images")
        val BLOCK_POPUPS = booleanPreferencesKey("block_popups")

        val SEARCH_ENGINE = stringPreferencesKey("search_engine")
        val CUSTOM_SEARCH_PREFIX = stringPreferencesKey("custom_search_prefix")
        val HOMEPAGE_OPTION = stringPreferencesKey("homepage_option")
        val CUSTOM_HOMEPAGE_URL = stringPreferencesKey("custom_homepage_url")
        val ADDRESS_BAR_POSITION = stringPreferencesKey("address_bar_position")
        val SHOW_TOP_BAR_NAV_BUTTONS = booleanPreferencesKey("show_top_bar_nav_buttons")
        val SHOW_TOP_BAR_SEARCH_ENGINE_SWITCHER = booleanPreferencesKey("show_top_bar_search_engine_switcher")
        val SHOW_TOP_BAR_TAB_MANAGER = booleanPreferencesKey("show_top_bar_tab_manager")
        val SHOW_TOP_BAR_SCRATCHPAD = booleanPreferencesKey("show_top_bar_scratchpad")

        val ENABLE_DOH = booleanPreferencesKey("enable_doh")
        val DOH_PROVIDER_PRESET = stringPreferencesKey("doh_provider_preset")
        val DOH_URL = stringPreferencesKey("doh_url")
        val PROXY_ENABLED = booleanPreferencesKey("proxy_enabled")
        val PROXY_TYPE = stringPreferencesKey("proxy_type")
        val PROXY_HOST = stringPreferencesKey("proxy_host")
        val PROXY_PORT = intPreferencesKey("proxy_port")

        val PANIC_ACTION_MODE = stringPreferencesKey("panic_action_mode")
        val SHAKE_PANIC_ENABLED = booleanPreferencesKey("shake_panic_enabled")
        val SHAKE_SENSITIVITY = floatPreferencesKey("shake_sensitivity")
        val PROXIMITY_ENABLED = booleanPreferencesKey("proximity_enabled")
        val PROXIMITY_PANIC_ENABLED = booleanPreferencesKey("proximity_panic_enabled")
        val PROXIMITY_SENSITIVITY_THRESHOLD = floatPreferencesKey("proximity_sensitivity_threshold")
        val HARDWARE_BUTTON_PANIC_ENABLED = booleanPreferencesKey("hardware_button_panic_enabled")
        val VOLUME_COMBO_PANIC_ENABLED = booleanPreferencesKey("volume_combo_panic_enabled")
        val CHARGER_UNPLUG_PANIC_ENABLED = booleanPreferencesKey("charger_unplug_panic_enabled")
        val HEADSET_UNPLUG_PANIC_ENABLED = booleanPreferencesKey("headset_unplug_panic_enabled")
        val FOUR_FINGER_TAP_PANIC_ENABLED = booleanPreferencesKey("four_finger_tap_panic_enabled")
        val THREE_FINGER_SWIPE_PANIC_ENABLED = booleanPreferencesKey("three_finger_swipe_panic_enabled")
        val DEVICE_FLIP_PANIC_ENABLED = booleanPreferencesKey("device_flip_panic_enabled")
        val FLOATING_BALL_PANIC_ENABLED = booleanPreferencesKey("floating_ball_panic_enabled")
        val FAILED_PASSWORDS_DESTROY_ENABLED = booleanPreferencesKey("failed_passwords_destroy_enabled")
        val HARDWARE_PANIC_KEY = stringPreferencesKey("hardware_panic_key")
        val PANIC_DIVERT = stringPreferencesKey("panic_divert")
        val DECOY_APP = stringPreferencesKey("decoy_app")
        val DECOY_URL = stringPreferencesKey("decoy_url")

        val ENABLED_SESSIONS_COUNT = intPreferencesKey("enabled_sessions_count")
        val GESTURE_REQUIRED_TAPS = intPreferencesKey("gesture_required_taps")
        val SESSION_MASK_TITLE = stringPreferencesKey("session_mask_title")
        val SESSION_1_CORNER = stringPreferencesKey("session_1_corner")
        val SESSION_1_CUSTOM_X = floatPreferencesKey("session_1_custom_x")
        val SESSION_1_CUSTOM_Y = floatPreferencesKey("session_1_custom_y")
        val SESSION_2_CORNER = stringPreferencesKey("session_2_corner")
        val SESSION_2_CUSTOM_X = floatPreferencesKey("session_2_custom_x")
        val SESSION_2_CUSTOM_Y = floatPreferencesKey("session_2_custom_y")
        val SESSION_3_CORNER = stringPreferencesKey("session_3_corner")
        val SESSION_3_CUSTOM_X = floatPreferencesKey("session_3_custom_x")
        val SESSION_3_CUSTOM_Y = floatPreferencesKey("session_3_custom_y")

        val BATTERY_SAVER_ENABLED = booleanPreferencesKey("battery_saver_enabled")
        val BATTERY_SAVER_THRESHOLD = intPreferencesKey("battery_saver_threshold")

        val IDLE_CACHE_CLEANUP_ENABLED = booleanPreferencesKey("idle_cache_cleanup_enabled")
        val IDLE_CACHE_TIMEOUT_SECONDS = intPreferencesKey("idle_cache_timeout_seconds")

        val APP_DISPLAY_NAME = stringPreferencesKey("app_display_name")
        val HIDE_HOME_SCREEN_BRANDING = booleanPreferencesKey("hide_home_screen_branding")
        val CUSTOM_ICON_URI = stringPreferencesKey("custom_icon_uri")
        val HOME_WALLPAPER_URI = stringPreferencesKey("home_wallpaper_uri")
        val HOME_WALLPAPER_TYPE = stringPreferencesKey("home_wallpaper_type")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CUSTOM_PRIMARY_HEX = stringPreferencesKey("custom_primary_hex")
        val CUSTOM_ACCENT_HEX = stringPreferencesKey("custom_accent_hex")
        val CUSTOM_BG_HEX = stringPreferencesKey("custom_bg_hex")
        val CUSTOM_DARK_CONTENT = booleanPreferencesKey("custom_dark_content")

        val FLOATING_BALL_ENABLED = booleanPreferencesKey("floating_ball_enabled")
        val FLOATING_BALL_LOCKED = booleanPreferencesKey("floating_ball_locked")
        val FLOATING_BALL_POS_X = floatPreferencesKey("floating_ball_pos_x")
        val FLOATING_BALL_POS_Y = floatPreferencesKey("floating_ball_pos_y")
        val FLOATING_BALL_STYLE = stringPreferencesKey("floating_ball_style")
        val FLOATING_BALL_SIZE = stringPreferencesKey("floating_ball_size")
        val FLOATING_BALL_COLOR_HEX = stringPreferencesKey("floating_ball_color_hex")
        val FLOATING_BALL_OPACITY = floatPreferencesKey("floating_ball_opacity")
        val FLOATING_BALL_ICON = stringPreferencesKey("floating_ball_icon")

        val FLOATING_SINGLE_TAP_ACTION = stringPreferencesKey("floating_single_tap_action")
        val FLOATING_DOUBLE_TAP_ACTION = stringPreferencesKey("floating_double_tap_action")
        val FLOATING_TRIPLE_TAP_ACTION = stringPreferencesKey("floating_triple_tap_action")
        val FLOATING_LONG_PRESS_ACTION = stringPreferencesKey("floating_long_press_action")
        val FLOATING_SWIPE_UP_ACTION = stringPreferencesKey("floating_swipe_up_action")
        val FLOATING_SWIPE_DOWN_ACTION = stringPreferencesKey("floating_swipe_down_action")
        val FLOATING_SWIPE_SIDE_ACTION = stringPreferencesKey("floating_swipe_side_action")

        val SHOW_DEVELOPER_LAUNCH_TIP = booleanPreferencesKey("show_developer_launch_tip")
        val IS_DEVELOPER_MODE_UNLOCKED = booleanPreferencesKey("is_developer_mode_unlocked")
        val DEV_BUILD_NUMBER = stringPreferencesKey("dev_build_number")
        val DEV_VERBOSE_PRIVACY_LOGS = booleanPreferencesKey("dev_verbose_privacy_logs")
        val DEV_SIMULATED_NETWORK_LATENCY = stringPreferencesKey("dev_simulated_network_latency")
        val DEV_STRICT_WEBRTC_BLOCK = booleanPreferencesKey("dev_strict_webrtc_block")
        val DEV_CANVAS_FINGERPRINT_NOISE = booleanPreferencesKey("dev_canvas_fingerprint_noise")
        val DEV_DISABLE_CACHE_ON_FLY = booleanPreferencesKey("dev_disable_cache_on_fly")
        val DEV_FORCE_SSL_VALIDATION_STRICT = booleanPreferencesKey("dev_force_ssl_validation_strict")
    }

    val settingsFlow: Flow<SettingsState> = context.dataStore.data.map { prefs ->
        val penaltyStr = prefs[Keys.PENALTY_OPTION] ?: LockdownPenalty.TERMINATE_AND_WIPE.name
        val penaltyOption = runCatching { LockdownPenalty.valueOf(penaltyStr) }.getOrDefault(LockdownPenalty.TERMINATE_AND_WIPE)

        val engineStr = prefs[Keys.SEARCH_ENGINE] ?: SearchEngine.DUCKDUCKGO.name
        val searchEngine = runCatching { SearchEngine.valueOf(engineStr) }.getOrDefault(SearchEngine.DUCKDUCKGO)

        val panicStr = prefs[Keys.PANIC_DIVERT] ?: PanicDivertOption.DECOY_URL.name
        val panicDivertOption = runCatching { PanicDivertOption.valueOf(panicStr) }.getOrDefault(PanicDivertOption.DECOY_URL)

        val uaStr = prefs[Keys.USER_AGENT_PRESET] ?: UserAgentPreset.DEFAULT_ANDROID.name
        val userAgentPreset = runCatching { UserAgentPreset.valueOf(uaStr) }.getOrDefault(UserAgentPreset.DEFAULT_ANDROID)

        val dohStr = prefs[Keys.DOH_PROVIDER_PRESET] ?: DohProviderPreset.CLOUDFLARE.name
        val dohProviderPreset = runCatching { DohProviderPreset.valueOf(dohStr) }.getOrDefault(DohProviderPreset.CLOUDFLARE)

        val posStr = prefs[Keys.ADDRESS_BAR_POSITION] ?: AddressBarPosition.TOP.name
        val addressBarPosition = runCatching { AddressBarPosition.valueOf(posStr) }.getOrDefault(AddressBarPosition.TOP)

        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.LIGHT_CLEAN.name
        val themeMode = runCatching { AppThemeMode.valueOf(themeStr) }.getOrDefault(AppThemeMode.LIGHT_CLEAN)

        val hwKeyStr = prefs[Keys.HARDWARE_PANIC_KEY] ?: HardwarePanicKeyOption.VOLUME_DOWN.name
        val hwKeyOption = runCatching { HardwarePanicKeyOption.valueOf(hwKeyStr) }.getOrDefault(HardwarePanicKeyOption.VOLUME_DOWN)

        val s1CornerStr = prefs[Keys.SESSION_1_CORNER] ?: SessionCornerZone.TOP_LEFT.name
        val s1Corner = runCatching { SessionCornerZone.valueOf(s1CornerStr) }.getOrDefault(SessionCornerZone.TOP_LEFT)

        val s2CornerStr = prefs[Keys.SESSION_2_CORNER] ?: SessionCornerZone.TOP_RIGHT.name
        val s2Corner = runCatching { SessionCornerZone.valueOf(s2CornerStr) }.getOrDefault(SessionCornerZone.TOP_RIGHT)

        val s3CornerStr = prefs[Keys.SESSION_3_CORNER] ?: SessionCornerZone.BOTTOM_RIGHT.name
        val s3Corner = runCatching { SessionCornerZone.valueOf(s3CornerStr) }.getOrDefault(SessionCornerZone.BOTTOM_RIGHT)

        SettingsState(
            enableFlagSecure = prefs[Keys.ENABLE_FLAG_SECURE] ?: false,
            appPasswordLockEnabled = prefs[Keys.APP_PASSWORD_LOCK_ENABLED] ?: false,
            appPasswordHash = prefs[Keys.APP_PASSWORD_HASH] ?: "",
            enableUnlockWipeOption = prefs[Keys.ENABLE_UNLOCK_WIPE_OPTION] ?: true,
            unlockWipeCheckboxText = prefs[Keys.UNLOCK_WIPE_CHECKBOX_TEXT] ?: "Wipe and restart tab on unlock",
            unlockWipeRedirectUrl = prefs[Keys.UNLOCK_WIPE_REDIRECT_URL] ?: "about:blank",
            showPrivacyShieldBadge = prefs[Keys.SHOW_PRIVACY_SHIELD_BADGE] ?: true,
            quickPanicButtonTopBar = prefs[Keys.QUICK_PANIC_BUTTON_TOP_BAR] ?: true,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK_ENABLED] ?: true,
            penaltyOption = penaltyOption,
            maxUnlockAttempts = prefs[Keys.MAX_UNLOCK_ATTEMPTS] ?: 3,
            autoClearClipboardMinutes = prefs[Keys.AUTO_CLEAR_CLIPBOARD] ?: 1,
            autoLockTabMinutes = prefs[Keys.AUTO_LOCK_TAB] ?: 5,
            isolatedClipboardEnabled = prefs[Keys.ISOLATED_CLIPBOARD_ENABLED] ?: true,
            hiddenChatsEmoji = prefs[Keys.HIDDEN_CHATS_EMOJI] ?: "🔒",

            javaScriptEnabled = prefs[Keys.JAVASCRIPT_ENABLED] ?: true,
            blockCookies = prefs[Keys.BLOCK_COOKIES] ?: true,
            blockTrackersEnabled = prefs[Keys.BLOCK_TRACKERS_ENABLED] ?: true,
            doNotTrackEnabled = prefs[Keys.DO_NOT_TRACK] ?: true,
            httpsOnlyEnabled = prefs[Keys.HTTPS_ONLY_ENABLED] ?: true,
            desktopSiteDefault = prefs[Keys.DESKTOP_SITE] ?: false,
            userAgentPreset = userAgentPreset,
            customUserAgent = prefs[Keys.CUSTOM_USER_AGENT] ?: "",
            loadImages = prefs[Keys.LOAD_IMAGES] ?: true,
            blockPopups = prefs[Keys.BLOCK_POPUPS] ?: true,

            searchEngine = searchEngine,
            customSearchPrefixUrl = prefs[Keys.CUSTOM_SEARCH_PREFIX] ?: "https://duckduckgo.com/?q=",
            homepageOption = prefs[Keys.HOMEPAGE_OPTION] ?: "DEFAULT_ENGINE_HOME",
            customHomepageUrl = prefs[Keys.CUSTOM_HOMEPAGE_URL] ?: "https://duckduckgo.com",
            addressBarPosition = addressBarPosition,
            showTopBarNavButtons = prefs[Keys.SHOW_TOP_BAR_NAV_BUTTONS] ?: true,
            showTopBarSearchEngineSwitcher = prefs[Keys.SHOW_TOP_BAR_SEARCH_ENGINE_SWITCHER] ?: true,
            showTopBarTabManager = prefs[Keys.SHOW_TOP_BAR_TAB_MANAGER] ?: true,
            showTopBarScratchpad = prefs[Keys.SHOW_TOP_BAR_SCRATCHPAD] ?: true,

            enableDoH = prefs[Keys.ENABLE_DOH] ?: true,
            dohProviderPreset = dohProviderPreset,
            dohResolverUrl = prefs[Keys.DOH_URL] ?: "https://1.1.1.1/dns-query",
            proxyEnabled = prefs[Keys.PROXY_ENABLED] ?: false,
            proxyType = prefs[Keys.PROXY_TYPE] ?: "HTTP",
            proxyHost = prefs[Keys.PROXY_HOST] ?: "",
            proxyPort = prefs[Keys.PROXY_PORT] ?: 8080,

            panicActionMode = PanicActionMode.TOTAL_DESTROY,
            shakePanicEnabled = prefs[Keys.SHAKE_PANIC_ENABLED] ?: true,
            shakeSensitivity = prefs[Keys.SHAKE_SENSITIVITY] ?: 2.7f,
            proximityBlackoutEnabled = prefs[Keys.PROXIMITY_ENABLED] ?: false,
            proximityPanicEnabled = prefs[Keys.PROXIMITY_PANIC_ENABLED] ?: false,
            proximitySensitivityThresholdCm = prefs[Keys.PROXIMITY_SENSITIVITY_THRESHOLD] ?: 4.0f,
            hardwareButtonPanicEnabled = prefs[Keys.HARDWARE_BUTTON_PANIC_ENABLED] ?: true,
            volumeComboPanicEnabled = prefs[Keys.VOLUME_COMBO_PANIC_ENABLED] ?: true,
            chargerUnplugPanicEnabled = prefs[Keys.CHARGER_UNPLUG_PANIC_ENABLED] ?: false,
            headsetUnplugPanicEnabled = prefs[Keys.HEADSET_UNPLUG_PANIC_ENABLED] ?: false,
            fourFingerTapPanicEnabled = prefs[Keys.FOUR_FINGER_TAP_PANIC_ENABLED] ?: false,
            threeFingerSwipePanicEnabled = prefs[Keys.THREE_FINGER_SWIPE_PANIC_ENABLED] ?: true,
            deviceFlipPanicEnabled = prefs[Keys.DEVICE_FLIP_PANIC_ENABLED] ?: false,
            floatingBallPanicEnabled = prefs[Keys.FLOATING_BALL_PANIC_ENABLED] ?: true,
            failedPasswordsDestroyEnabled = prefs[Keys.FAILED_PASSWORDS_DESTROY_ENABLED] ?: true,
            hardwarePanicKey = hwKeyOption,
            panicDivertOption = panicDivertOption,
            decoyAppPackage = prefs[Keys.DECOY_APP] ?: "com.android.calculator2",
            decoyUrl = prefs[Keys.DECOY_URL] ?: "https://en.wikipedia.org",

            enabledSessionsCount = prefs[Keys.ENABLED_SESSIONS_COUNT] ?: 3,
            gestureRequiredTaps = prefs[Keys.GESTURE_REQUIRED_TAPS] ?: 5,
            sessionMaskTitle = prefs[Keys.SESSION_MASK_TITLE] ?: "Secured Session",
            session1Corner = s1Corner,
            session1CustomX = prefs[Keys.SESSION_1_CUSTOM_X] ?: 0.10f,
            session1CustomY = prefs[Keys.SESSION_1_CUSTOM_Y] ?: 0.10f,
            session2Corner = s2Corner,
            session2CustomX = prefs[Keys.SESSION_2_CUSTOM_X] ?: 0.90f,
            session2CustomY = prefs[Keys.SESSION_2_CUSTOM_Y] ?: 0.10f,
            session3Corner = s3Corner,
            session3CustomX = prefs[Keys.SESSION_3_CUSTOM_X] ?: 0.90f,
            session3CustomY = prefs[Keys.SESSION_3_CUSTOM_Y] ?: 0.90f,

            appDisplayName = prefs[Keys.APP_DISPLAY_NAME] ?: "Aetheryn",
            hideHomeScreenBranding = prefs[Keys.HIDE_HOME_SCREEN_BRANDING] ?: false,
            customIconUri = prefs[Keys.CUSTOM_ICON_URI] ?: "",
            homeWallpaperUri = prefs[Keys.HOME_WALLPAPER_URI] ?: "",
            homeWallpaperType = prefs[Keys.HOME_WALLPAPER_TYPE] ?: "NONE",

            themeMode = themeMode,
            customPrimaryColorHex = prefs[Keys.CUSTOM_PRIMARY_HEX] ?: "#00E5FF",
            customAccentColorHex = prefs[Keys.CUSTOM_ACCENT_HEX] ?: "#00E676",
            customBackgroundColorHex = prefs[Keys.CUSTOM_BG_HEX] ?: "#080C14",
            customIsDarkContent = prefs[Keys.CUSTOM_DARK_CONTENT] ?: true,

            batterySaverEnabled = prefs[Keys.BATTERY_SAVER_ENABLED] ?: true,
            batterySaverThresholdPercent = prefs[Keys.BATTERY_SAVER_THRESHOLD] ?: 20,

            idleCacheCleanupEnabled = prefs[Keys.IDLE_CACHE_CLEANUP_ENABLED] ?: true,
            idleCacheTimeoutSeconds = prefs[Keys.IDLE_CACHE_TIMEOUT_SECONDS] ?: 60,

            floatingBallEnabled = prefs[Keys.FLOATING_BALL_ENABLED] ?: false,
            floatingBallLocked = prefs[Keys.FLOATING_BALL_LOCKED] ?: false,
            floatingBallPositionX = prefs[Keys.FLOATING_BALL_POS_X] ?: 0.85f,
            floatingBallPositionY = prefs[Keys.FLOATING_BALL_POS_Y] ?: 0.50f,
            floatingBallStyle = runCatching { FloatingBallStyle.valueOf(prefs[Keys.FLOATING_BALL_STYLE] ?: "") }.getOrDefault(FloatingBallStyle.ORB),
            floatingBallSize = runCatching { FloatingBallSize.valueOf(prefs[Keys.FLOATING_BALL_SIZE] ?: "") }.getOrDefault(FloatingBallSize.MEDIUM),
            floatingBallColorHex = prefs[Keys.FLOATING_BALL_COLOR_HEX] ?: "#00E5FF",
            floatingBallOpacity = prefs[Keys.FLOATING_BALL_OPACITY] ?: 0.85f,
            floatingBallIcon = prefs[Keys.FLOATING_BALL_ICON] ?: "Zap",

            floatingSingleTapAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_SINGLE_TAP_ACTION] ?: "") }.getOrDefault(FloatingBallAction.NEW_TAB),
            floatingDoubleTapAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_DOUBLE_TAP_ACTION] ?: "") }.getOrDefault(FloatingBallAction.PANIC_WIPE),
            floatingTripleTapAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_TRIPLE_TAP_ACTION] ?: "") }.getOrDefault(FloatingBallAction.TOTAL_DESTROY),
            floatingLongPressAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_LONG_PRESS_ACTION] ?: "") }.getOrDefault(FloatingBallAction.PROXIMITY_BLACKOUT),
            floatingSwipeUpAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_SWIPE_UP_ACTION] ?: "") }.getOrDefault(FloatingBallAction.NEXT_SESSION),
            floatingSwipeDownAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_SWIPE_DOWN_ACTION] ?: "") }.getOrDefault(FloatingBallAction.GO_HOME),
            floatingSwipeSideAction = runCatching { FloatingBallAction.valueOf(prefs[Keys.FLOATING_SWIPE_SIDE_ACTION] ?: "") }.getOrDefault(FloatingBallAction.TOGGLE_SETTINGS),

            showDeveloperLaunchTip = prefs[Keys.SHOW_DEVELOPER_LAUNCH_TIP] ?: true,
            isDeveloperModeUnlocked = prefs[Keys.IS_DEVELOPER_MODE_UNLOCKED] ?: false,
            devBuildNumber = prefs[Keys.DEV_BUILD_NUMBER] ?: "849201-AETH-v2.5.8",
            devVerbosePrivacyLogs = prefs[Keys.DEV_VERBOSE_PRIVACY_LOGS] ?: false,
            devSimulatedNetworkLatency = prefs[Keys.DEV_SIMULATED_NETWORK_LATENCY] ?: "Disabled (Direct Fast)",
            devStrictWebRtcBlock = prefs[Keys.DEV_STRICT_WEBRTC_BLOCK] ?: true,
            devCanvasFingerprintNoise = prefs[Keys.DEV_CANVAS_FINGERPRINT_NOISE] ?: true,
            devDisableCacheOnFly = prefs[Keys.DEV_DISABLE_CACHE_ON_FLY] ?: false,
            devForceSslValidationStrict = prefs[Keys.DEV_FORCE_SSL_VALIDATION_STRICT] ?: true
        )
    }

    suspend fun updateSettings(settings: SettingsState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ENABLE_FLAG_SECURE] = settings.enableFlagSecure
            prefs[Keys.APP_PASSWORD_LOCK_ENABLED] = settings.appPasswordLockEnabled
            prefs[Keys.APP_PASSWORD_HASH] = settings.appPasswordHash
            prefs[Keys.ENABLE_UNLOCK_WIPE_OPTION] = settings.enableUnlockWipeOption
            prefs[Keys.UNLOCK_WIPE_CHECKBOX_TEXT] = settings.unlockWipeCheckboxText
            prefs[Keys.UNLOCK_WIPE_REDIRECT_URL] = settings.unlockWipeRedirectUrl
            prefs[Keys.SHOW_PRIVACY_SHIELD_BADGE] = settings.showPrivacyShieldBadge
            prefs[Keys.QUICK_PANIC_BUTTON_TOP_BAR] = settings.quickPanicButtonTopBar
            prefs[Keys.HAPTIC_FEEDBACK_ENABLED] = settings.hapticFeedbackEnabled
            prefs[Keys.PENALTY_OPTION] = settings.penaltyOption.name
            prefs[Keys.MAX_UNLOCK_ATTEMPTS] = settings.maxUnlockAttempts
            prefs[Keys.AUTO_CLEAR_CLIPBOARD] = settings.autoClearClipboardMinutes
            prefs[Keys.AUTO_LOCK_TAB] = settings.autoLockTabMinutes
            prefs[Keys.ISOLATED_CLIPBOARD_ENABLED] = settings.isolatedClipboardEnabled
            prefs[Keys.HIDDEN_CHATS_EMOJI] = settings.hiddenChatsEmoji

            prefs[Keys.JAVASCRIPT_ENABLED] = settings.javaScriptEnabled
            prefs[Keys.BLOCK_COOKIES] = settings.blockCookies
            prefs[Keys.BLOCK_TRACKERS_ENABLED] = settings.blockTrackersEnabled
            prefs[Keys.DO_NOT_TRACK] = settings.doNotTrackEnabled
            prefs[Keys.HTTPS_ONLY_ENABLED] = settings.httpsOnlyEnabled
            prefs[Keys.DESKTOP_SITE] = settings.desktopSiteDefault
            prefs[Keys.USER_AGENT_PRESET] = settings.userAgentPreset.name
            prefs[Keys.CUSTOM_USER_AGENT] = settings.customUserAgent
            prefs[Keys.LOAD_IMAGES] = settings.loadImages
            prefs[Keys.BLOCK_POPUPS] = settings.blockPopups

            prefs[Keys.SEARCH_ENGINE] = settings.searchEngine.name
            prefs[Keys.CUSTOM_SEARCH_PREFIX] = settings.customSearchPrefixUrl
            prefs[Keys.HOMEPAGE_OPTION] = settings.homepageOption
            prefs[Keys.CUSTOM_HOMEPAGE_URL] = settings.customHomepageUrl
            prefs[Keys.ADDRESS_BAR_POSITION] = settings.addressBarPosition.name
            prefs[Keys.SHOW_TOP_BAR_NAV_BUTTONS] = settings.showTopBarNavButtons
            prefs[Keys.SHOW_TOP_BAR_SEARCH_ENGINE_SWITCHER] = settings.showTopBarSearchEngineSwitcher
            prefs[Keys.SHOW_TOP_BAR_TAB_MANAGER] = settings.showTopBarTabManager
            prefs[Keys.SHOW_TOP_BAR_SCRATCHPAD] = settings.showTopBarScratchpad

            prefs[Keys.ENABLE_DOH] = settings.enableDoH
            prefs[Keys.DOH_PROVIDER_PRESET] = settings.dohProviderPreset.name
            prefs[Keys.DOH_URL] = settings.dohResolverUrl
            prefs[Keys.PROXY_ENABLED] = settings.proxyEnabled
            prefs[Keys.PROXY_TYPE] = settings.proxyType
            prefs[Keys.PROXY_HOST] = settings.proxyHost
            prefs[Keys.PROXY_PORT] = settings.proxyPort

            prefs[Keys.PANIC_ACTION_MODE] = settings.panicActionMode.name
            prefs[Keys.SHAKE_PANIC_ENABLED] = settings.shakePanicEnabled
            prefs[Keys.SHAKE_SENSITIVITY] = settings.shakeSensitivity
            prefs[Keys.PROXIMITY_ENABLED] = settings.proximityBlackoutEnabled
            prefs[Keys.PROXIMITY_PANIC_ENABLED] = settings.proximityPanicEnabled
            prefs[Keys.PROXIMITY_SENSITIVITY_THRESHOLD] = settings.proximitySensitivityThresholdCm
            prefs[Keys.HARDWARE_BUTTON_PANIC_ENABLED] = settings.hardwareButtonPanicEnabled
            prefs[Keys.VOLUME_COMBO_PANIC_ENABLED] = settings.volumeComboPanicEnabled
            prefs[Keys.CHARGER_UNPLUG_PANIC_ENABLED] = settings.chargerUnplugPanicEnabled
            prefs[Keys.HEADSET_UNPLUG_PANIC_ENABLED] = settings.headsetUnplugPanicEnabled
            prefs[Keys.FOUR_FINGER_TAP_PANIC_ENABLED] = settings.fourFingerTapPanicEnabled
            prefs[Keys.THREE_FINGER_SWIPE_PANIC_ENABLED] = settings.threeFingerSwipePanicEnabled
            prefs[Keys.DEVICE_FLIP_PANIC_ENABLED] = settings.deviceFlipPanicEnabled
            prefs[Keys.FLOATING_BALL_PANIC_ENABLED] = settings.floatingBallPanicEnabled
            prefs[Keys.FAILED_PASSWORDS_DESTROY_ENABLED] = settings.failedPasswordsDestroyEnabled
            prefs[Keys.HARDWARE_PANIC_KEY] = settings.hardwarePanicKey.name
            prefs[Keys.PANIC_DIVERT] = settings.panicDivertOption.name
            prefs[Keys.DECOY_APP] = settings.decoyAppPackage
            prefs[Keys.DECOY_URL] = settings.decoyUrl

            prefs[Keys.ENABLED_SESSIONS_COUNT] = settings.enabledSessionsCount
            prefs[Keys.GESTURE_REQUIRED_TAPS] = settings.gestureRequiredTaps
            prefs[Keys.SESSION_MASK_TITLE] = settings.sessionMaskTitle
            prefs[Keys.SESSION_1_CORNER] = settings.session1Corner.name
            prefs[Keys.SESSION_1_CUSTOM_X] = settings.session1CustomX
            prefs[Keys.SESSION_1_CUSTOM_Y] = settings.session1CustomY
            prefs[Keys.SESSION_2_CORNER] = settings.session2Corner.name
            prefs[Keys.SESSION_2_CUSTOM_X] = settings.session2CustomX
            prefs[Keys.SESSION_2_CUSTOM_Y] = settings.session2CustomY
            prefs[Keys.SESSION_3_CORNER] = settings.session3Corner.name
            prefs[Keys.SESSION_3_CUSTOM_X] = settings.session3CustomX
            prefs[Keys.SESSION_3_CUSTOM_Y] = settings.session3CustomY

            prefs[Keys.APP_DISPLAY_NAME] = settings.appDisplayName
            prefs[Keys.HIDE_HOME_SCREEN_BRANDING] = settings.hideHomeScreenBranding
            prefs[Keys.CUSTOM_ICON_URI] = settings.customIconUri
            prefs[Keys.HOME_WALLPAPER_URI] = settings.homeWallpaperUri
            prefs[Keys.HOME_WALLPAPER_TYPE] = settings.homeWallpaperType

            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.CUSTOM_PRIMARY_HEX] = settings.customPrimaryColorHex
            prefs[Keys.CUSTOM_ACCENT_HEX] = settings.customAccentColorHex
            prefs[Keys.CUSTOM_BG_HEX] = settings.customBackgroundColorHex
            prefs[Keys.CUSTOM_DARK_CONTENT] = settings.customIsDarkContent

            prefs[Keys.BATTERY_SAVER_ENABLED] = settings.batterySaverEnabled
            prefs[Keys.BATTERY_SAVER_THRESHOLD] = settings.batterySaverThresholdPercent

            prefs[Keys.IDLE_CACHE_CLEANUP_ENABLED] = settings.idleCacheCleanupEnabled
            prefs[Keys.IDLE_CACHE_TIMEOUT_SECONDS] = settings.idleCacheTimeoutSeconds

            prefs[Keys.FLOATING_BALL_ENABLED] = settings.floatingBallEnabled
            prefs[Keys.FLOATING_BALL_LOCKED] = settings.floatingBallLocked
            prefs[Keys.FLOATING_BALL_POS_X] = settings.floatingBallPositionX
            prefs[Keys.FLOATING_BALL_POS_Y] = settings.floatingBallPositionY
            prefs[Keys.FLOATING_BALL_STYLE] = settings.floatingBallStyle.name
            prefs[Keys.FLOATING_BALL_SIZE] = settings.floatingBallSize.name
            prefs[Keys.FLOATING_BALL_COLOR_HEX] = settings.floatingBallColorHex
            prefs[Keys.FLOATING_BALL_OPACITY] = settings.floatingBallOpacity
            prefs[Keys.FLOATING_BALL_ICON] = settings.floatingBallIcon

            prefs[Keys.FLOATING_SINGLE_TAP_ACTION] = settings.floatingSingleTapAction.name
            prefs[Keys.FLOATING_DOUBLE_TAP_ACTION] = settings.floatingDoubleTapAction.name
            prefs[Keys.FLOATING_TRIPLE_TAP_ACTION] = settings.floatingTripleTapAction.name
            prefs[Keys.FLOATING_LONG_PRESS_ACTION] = settings.floatingLongPressAction.name
            prefs[Keys.FLOATING_SWIPE_UP_ACTION] = settings.floatingSwipeUpAction.name
            prefs[Keys.FLOATING_SWIPE_DOWN_ACTION] = settings.floatingSwipeDownAction.name
            prefs[Keys.FLOATING_SWIPE_SIDE_ACTION] = settings.floatingSwipeSideAction.name

            prefs[Keys.SHOW_DEVELOPER_LAUNCH_TIP] = settings.showDeveloperLaunchTip
            prefs[Keys.IS_DEVELOPER_MODE_UNLOCKED] = settings.isDeveloperModeUnlocked
            prefs[Keys.DEV_BUILD_NUMBER] = settings.devBuildNumber
            prefs[Keys.DEV_VERBOSE_PRIVACY_LOGS] = settings.devVerbosePrivacyLogs
            prefs[Keys.DEV_SIMULATED_NETWORK_LATENCY] = settings.devSimulatedNetworkLatency
            prefs[Keys.DEV_STRICT_WEBRTC_BLOCK] = settings.devStrictWebRtcBlock
            prefs[Keys.DEV_CANVAS_FINGERPRINT_NOISE] = settings.devCanvasFingerprintNoise
            prefs[Keys.DEV_DISABLE_CACHE_ON_FLY] = settings.devDisableCacheOnFly
            prefs[Keys.DEV_FORCE_SSL_VALIDATION_STRICT] = settings.devForceSslValidationStrict
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }
}

