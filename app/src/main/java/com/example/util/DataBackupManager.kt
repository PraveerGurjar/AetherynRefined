package com.example.util

import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject

/**
 * Utility for exporting and importing ONLY Settings configuration as a file.
 * Tabs, password hashes, browsing history, cookies, and web cache are strictly excluded.
 */
object DataBackupManager {

    /**
     * Exports ONLY settings configuration to JSON string.
     */
    fun exportToJson(settings: SettingsState): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("exportType", "SETTINGS_ONLY")
        root.put("timestamp", System.currentTimeMillis())

        // 1. Export Settings Object
        val settingsObj = JSONObject()
        settingsObj.put("enableFlagSecure", settings.enableFlagSecure)
        settingsObj.put("appPasswordLockEnabled", settings.appPasswordLockEnabled)
        settingsObj.put("appPasswordHash", settings.appPasswordHash)
        settingsObj.put("enableUnlockWipeOption", settings.enableUnlockWipeOption)
        settingsObj.put("unlockWipeCheckboxText", settings.unlockWipeCheckboxText)
        settingsObj.put("unlockWipeRedirectUrl", settings.unlockWipeRedirectUrl)
        settingsObj.put("showPrivacyShieldBadge", settings.showPrivacyShieldBadge)
        settingsObj.put("quickPanicButtonTopBar", settings.quickPanicButtonTopBar)
        settingsObj.put("hapticFeedbackEnabled", settings.hapticFeedbackEnabled)
        settingsObj.put("penaltyOption", settings.penaltyOption.name)
        settingsObj.put("maxUnlockAttempts", settings.maxUnlockAttempts)
        settingsObj.put("autoClearClipboardMinutes", settings.autoClearClipboardMinutes)
        settingsObj.put("autoLockTabMinutes", settings.autoLockTabMinutes)
        settingsObj.put("isolatedClipboardEnabled", settings.isolatedClipboardEnabled)
        settingsObj.put("hiddenChatsEmoji", settings.hiddenChatsEmoji)

        settingsObj.put("javaScriptEnabled", settings.javaScriptEnabled)
        settingsObj.put("blockCookies", settings.blockCookies)
        settingsObj.put("blockTrackersEnabled", settings.blockTrackersEnabled)
        settingsObj.put("doNotTrackEnabled", settings.doNotTrackEnabled)
        settingsObj.put("httpsOnlyEnabled", settings.httpsOnlyEnabled)
        settingsObj.put("desktopSiteDefault", settings.desktopSiteDefault)
        settingsObj.put("userAgentPreset", settings.userAgentPreset.name)
        settingsObj.put("customUserAgent", settings.customUserAgent)
        settingsObj.put("loadImages", settings.loadImages)
        settingsObj.put("blockPopups", settings.blockPopups)

        settingsObj.put("searchEngine", settings.searchEngine.name)
        settingsObj.put("customSearchPrefixUrl", settings.customSearchPrefixUrl)
        settingsObj.put("homepageOption", settings.homepageOption)
        settingsObj.put("customHomepageUrl", settings.customHomepageUrl)
        settingsObj.put("addressBarPosition", settings.addressBarPosition.name)
        settingsObj.put("showTopBarNavButtons", settings.showTopBarNavButtons)
        settingsObj.put("showTopBarSearchEngineSwitcher", settings.showTopBarSearchEngineSwitcher)
        settingsObj.put("showTopBarTabManager", settings.showTopBarTabManager)
        settingsObj.put("showTopBarScratchpad", settings.showTopBarScratchpad)

        settingsObj.put("enableDoH", settings.enableDoH)
        settingsObj.put("dohProviderPreset", settings.dohProviderPreset.name)
        settingsObj.put("dohResolverUrl", settings.dohResolverUrl)
        settingsObj.put("proxyEnabled", settings.proxyEnabled)
        settingsObj.put("proxyType", settings.proxyType)
        settingsObj.put("proxyHost", settings.proxyHost)
        settingsObj.put("proxyPort", settings.proxyPort)

        settingsObj.put("panicActionMode", settings.panicActionMode.name)
        settingsObj.put("shakePanicEnabled", settings.shakePanicEnabled)
        settingsObj.put("shakeSensitivity", settings.shakeSensitivity)
        settingsObj.put("proximityBlackoutEnabled", settings.proximityBlackoutEnabled)
        settingsObj.put("proximityPanicEnabled", settings.proximityPanicEnabled)
        settingsObj.put("proximitySensitivityThresholdCm", settings.proximitySensitivityThresholdCm)
        settingsObj.put("hardwareButtonPanicEnabled", settings.hardwareButtonPanicEnabled)
        settingsObj.put("volumeComboPanicEnabled", settings.volumeComboPanicEnabled)
        settingsObj.put("chargerUnplugPanicEnabled", settings.chargerUnplugPanicEnabled)
        settingsObj.put("headsetUnplugPanicEnabled", settings.headsetUnplugPanicEnabled)
        settingsObj.put("fourFingerTapPanicEnabled", settings.fourFingerTapPanicEnabled)
        settingsObj.put("threeFingerSwipePanicEnabled", settings.threeFingerSwipePanicEnabled)
        settingsObj.put("deviceFlipPanicEnabled", settings.deviceFlipPanicEnabled)
        settingsObj.put("floatingBallPanicEnabled", settings.floatingBallPanicEnabled)
        settingsObj.put("failedPasswordsDestroyEnabled", settings.failedPasswordsDestroyEnabled)
        settingsObj.put("hardwarePanicKey", settings.hardwarePanicKey.name)
        settingsObj.put("panicDivertOption", settings.panicDivertOption.name)
        settingsObj.put("decoyAppPackage", settings.decoyAppPackage)
        settingsObj.put("decoyUrl", settings.decoyUrl)

        settingsObj.put("enabledSessionsCount", settings.enabledSessionsCount)
        settingsObj.put("gestureRequiredTaps", settings.gestureRequiredTaps)
        settingsObj.put("sessionMaskTitle", settings.sessionMaskTitle)
        settingsObj.put("session1Corner", settings.session1Corner.name)
        settingsObj.put("session1CustomX", settings.session1CustomX)
        settingsObj.put("session1CustomY", settings.session1CustomY)
        settingsObj.put("session2Corner", settings.session2Corner.name)
        settingsObj.put("session2CustomX", settings.session2CustomX)
        settingsObj.put("session2CustomY", settings.session2CustomY)
        settingsObj.put("session3Corner", settings.session3Corner.name)
        settingsObj.put("session3CustomX", settings.session3CustomX)
        settingsObj.put("session3CustomY", settings.session3CustomY)

        settingsObj.put("appDisplayName", settings.appDisplayName)
        settingsObj.put("hideHomeScreenBranding", settings.hideHomeScreenBranding)
        settingsObj.put("customIconUri", settings.customIconUri)
        settingsObj.put("homeWallpaperUri", settings.homeWallpaperUri)
        settingsObj.put("homeWallpaperType", settings.homeWallpaperType)
        settingsObj.put("themeMode", settings.themeMode.name)
        settingsObj.put("customPrimaryColorHex", settings.customPrimaryColorHex)
        settingsObj.put("customAccentColorHex", settings.customAccentColorHex)
        settingsObj.put("customBackgroundColorHex", settings.customBackgroundColorHex)
        settingsObj.put("customIsDarkContent", settings.customIsDarkContent)

        settingsObj.put("batterySaverEnabled", settings.batterySaverEnabled)
        settingsObj.put("batterySaverThresholdPercent", settings.batterySaverThresholdPercent)
        settingsObj.put("idleCacheCleanupEnabled", settings.idleCacheCleanupEnabled)
        settingsObj.put("idleCacheTimeoutSeconds", settings.idleCacheTimeoutSeconds)

        settingsObj.put("floatingBallEnabled", settings.floatingBallEnabled)
        settingsObj.put("floatingBallLocked", settings.floatingBallLocked)
        settingsObj.put("floatingBallPositionX", settings.floatingBallPositionX)
        settingsObj.put("floatingBallPositionY", settings.floatingBallPositionY)
        settingsObj.put("floatingBallStyle", settings.floatingBallStyle.name)
        settingsObj.put("floatingBallSize", settings.floatingBallSize.name)
        settingsObj.put("floatingBallColorHex", settings.floatingBallColorHex)
        settingsObj.put("floatingBallOpacity", settings.floatingBallOpacity)
        settingsObj.put("floatingBallIcon", settings.floatingBallIcon)

        settingsObj.put("floatingSingleTapAction", settings.floatingSingleTapAction.name)
        settingsObj.put("floatingDoubleTapAction", settings.floatingDoubleTapAction.name)
        settingsObj.put("floatingTripleTapAction", settings.floatingTripleTapAction.name)
        settingsObj.put("floatingLongPressAction", settings.floatingLongPressAction.name)
        settingsObj.put("floatingSwipeUpAction", settings.floatingSwipeUpAction.name)
        settingsObj.put("floatingSwipeDownAction", settings.floatingSwipeDownAction.name)
        settingsObj.put("floatingSwipeSideAction", settings.floatingSwipeSideAction.name)

        settingsObj.put("showDeveloperLaunchTip", settings.showDeveloperLaunchTip)
        settingsObj.put("isDeveloperModeUnlocked", settings.isDeveloperModeUnlocked)
        settingsObj.put("devBuildNumber", settings.devBuildNumber)
        settingsObj.put("devVerbosePrivacyLogs", settings.devVerbosePrivacyLogs)
        settingsObj.put("devSimulatedNetworkLatency", settings.devSimulatedNetworkLatency)
        settingsObj.put("devStrictWebRtcBlock", settings.devStrictWebRtcBlock)
        settingsObj.put("devCanvasFingerprintNoise", settings.devCanvasFingerprintNoise)
        settingsObj.put("devDisableCacheOnFly", settings.devDisableCacheOnFly)
        settingsObj.put("devForceSslValidationStrict", settings.devForceSslValidationStrict)

        root.put("settings", settingsObj)

        return root.toString(2)
    }

    /**
     * Parses JSON string and restores Settings configuration.
     */
    fun importFromJson(jsonString: String): ImportResult {
        return try {
            val root = JSONObject(jsonString)
            val defaultSettings = SettingsState()
            val settingsObj = root.optJSONObject("settings") ?: root

            val importedSettings = SettingsState(
                enableFlagSecure = settingsObj.optBoolean("enableFlagSecure", defaultSettings.enableFlagSecure),
                appPasswordLockEnabled = settingsObj.optBoolean("appPasswordLockEnabled", defaultSettings.appPasswordLockEnabled),
                appPasswordHash = settingsObj.optString("appPasswordHash", defaultSettings.appPasswordHash),
                enableUnlockWipeOption = settingsObj.optBoolean("enableUnlockWipeOption", defaultSettings.enableUnlockWipeOption),
                unlockWipeCheckboxText = settingsObj.optString("unlockWipeCheckboxText", defaultSettings.unlockWipeCheckboxText),
                unlockWipeRedirectUrl = settingsObj.optString("unlockWipeRedirectUrl", defaultSettings.unlockWipeRedirectUrl),
                showPrivacyShieldBadge = settingsObj.optBoolean("showPrivacyShieldBadge", defaultSettings.showPrivacyShieldBadge),
                quickPanicButtonTopBar = settingsObj.optBoolean("quickPanicButtonTopBar", defaultSettings.quickPanicButtonTopBar),
                hapticFeedbackEnabled = settingsObj.optBoolean("hapticFeedbackEnabled", defaultSettings.hapticFeedbackEnabled),
                penaltyOption = runCatching { LockdownPenalty.valueOf(settingsObj.optString("penaltyOption")) }.getOrDefault(defaultSettings.penaltyOption),
                maxUnlockAttempts = settingsObj.optInt("maxUnlockAttempts", defaultSettings.maxUnlockAttempts),
                autoClearClipboardMinutes = settingsObj.optInt("autoClearClipboardMinutes", defaultSettings.autoClearClipboardMinutes),
                autoLockTabMinutes = settingsObj.optInt("autoLockTabMinutes", defaultSettings.autoLockTabMinutes),
                isolatedClipboardEnabled = settingsObj.optBoolean("isolatedClipboardEnabled", defaultSettings.isolatedClipboardEnabled),
                hiddenChatsEmoji = settingsObj.optString("hiddenChatsEmoji", defaultSettings.hiddenChatsEmoji),

                javaScriptEnabled = settingsObj.optBoolean("javaScriptEnabled", defaultSettings.javaScriptEnabled),
                blockCookies = settingsObj.optBoolean("blockCookies", defaultSettings.blockCookies),
                blockTrackersEnabled = settingsObj.optBoolean("blockTrackersEnabled", defaultSettings.blockTrackersEnabled),
                doNotTrackEnabled = settingsObj.optBoolean("doNotTrackEnabled", defaultSettings.doNotTrackEnabled),
                httpsOnlyEnabled = settingsObj.optBoolean("httpsOnlyEnabled", defaultSettings.httpsOnlyEnabled),
                desktopSiteDefault = settingsObj.optBoolean("desktopSiteDefault", defaultSettings.desktopSiteDefault),
                userAgentPreset = runCatching { UserAgentPreset.valueOf(settingsObj.optString("userAgentPreset")) }.getOrDefault(defaultSettings.userAgentPreset),
                customUserAgent = settingsObj.optString("customUserAgent", defaultSettings.customUserAgent),
                loadImages = settingsObj.optBoolean("loadImages", defaultSettings.loadImages),
                blockPopups = settingsObj.optBoolean("blockPopups", defaultSettings.blockPopups),

                searchEngine = runCatching { SearchEngine.valueOf(settingsObj.optString("searchEngine")) }.getOrDefault(defaultSettings.searchEngine),
                customSearchPrefixUrl = settingsObj.optString("customSearchPrefixUrl", defaultSettings.customSearchPrefixUrl),
                homepageOption = settingsObj.optString("homepageOption", defaultSettings.homepageOption),
                customHomepageUrl = settingsObj.optString("customHomepageUrl", defaultSettings.customHomepageUrl),
                addressBarPosition = runCatching { AddressBarPosition.valueOf(settingsObj.optString("addressBarPosition")) }.getOrDefault(defaultSettings.addressBarPosition),
                showTopBarNavButtons = settingsObj.optBoolean("showTopBarNavButtons", defaultSettings.showTopBarNavButtons),
                showTopBarSearchEngineSwitcher = settingsObj.optBoolean("showTopBarSearchEngineSwitcher", defaultSettings.showTopBarSearchEngineSwitcher),
                showTopBarTabManager = settingsObj.optBoolean("showTopBarTabManager", defaultSettings.showTopBarTabManager),
                showTopBarScratchpad = settingsObj.optBoolean("showTopBarScratchpad", defaultSettings.showTopBarScratchpad),

                enableDoH = settingsObj.optBoolean("enableDoH", defaultSettings.enableDoH),
                dohProviderPreset = runCatching { DohProviderPreset.valueOf(settingsObj.optString("dohProviderPreset")) }.getOrDefault(defaultSettings.dohProviderPreset),
                dohResolverUrl = settingsObj.optString("dohResolverUrl", defaultSettings.dohResolverUrl),
                proxyEnabled = settingsObj.optBoolean("proxyEnabled", defaultSettings.proxyEnabled),
                proxyType = settingsObj.optString("proxyType", defaultSettings.proxyType),
                proxyHost = settingsObj.optString("proxyHost", defaultSettings.proxyHost),
                proxyPort = settingsObj.optInt("proxyPort", defaultSettings.proxyPort),

                panicActionMode = PanicActionMode.TOTAL_DESTROY,
                shakePanicEnabled = settingsObj.optBoolean("shakePanicEnabled", defaultSettings.shakePanicEnabled),
                shakeSensitivity = settingsObj.optDouble("shakeSensitivity", defaultSettings.shakeSensitivity.toDouble()).toFloat(),
                proximityBlackoutEnabled = settingsObj.optBoolean("proximityBlackoutEnabled", defaultSettings.proximityBlackoutEnabled),
                proximityPanicEnabled = settingsObj.optBoolean("proximityPanicEnabled", defaultSettings.proximityPanicEnabled),
                proximitySensitivityThresholdCm = settingsObj.optDouble("proximitySensitivityThresholdCm", defaultSettings.proximitySensitivityThresholdCm.toDouble()).toFloat(),
                hardwareButtonPanicEnabled = settingsObj.optBoolean("hardwareButtonPanicEnabled", defaultSettings.hardwareButtonPanicEnabled),
                volumeComboPanicEnabled = settingsObj.optBoolean("volumeComboPanicEnabled", defaultSettings.volumeComboPanicEnabled),
                chargerUnplugPanicEnabled = settingsObj.optBoolean("chargerUnplugPanicEnabled", defaultSettings.chargerUnplugPanicEnabled),
                headsetUnplugPanicEnabled = settingsObj.optBoolean("headsetUnplugPanicEnabled", defaultSettings.headsetUnplugPanicEnabled),
                fourFingerTapPanicEnabled = settingsObj.optBoolean("fourFingerTapPanicEnabled", defaultSettings.fourFingerTapPanicEnabled),
                threeFingerSwipePanicEnabled = settingsObj.optBoolean("threeFingerSwipePanicEnabled", defaultSettings.threeFingerSwipePanicEnabled),
                deviceFlipPanicEnabled = settingsObj.optBoolean("deviceFlipPanicEnabled", defaultSettings.deviceFlipPanicEnabled),
                floatingBallPanicEnabled = settingsObj.optBoolean("floatingBallPanicEnabled", defaultSettings.floatingBallPanicEnabled),
                failedPasswordsDestroyEnabled = settingsObj.optBoolean("failedPasswordsDestroyEnabled", defaultSettings.failedPasswordsDestroyEnabled),
                hardwarePanicKey = runCatching { HardwarePanicKeyOption.valueOf(settingsObj.optString("hardwarePanicKey")) }.getOrDefault(defaultSettings.hardwarePanicKey),
                panicDivertOption = runCatching { PanicDivertOption.valueOf(settingsObj.optString("panicDivertOption")) }.getOrDefault(defaultSettings.panicDivertOption),
                decoyAppPackage = settingsObj.optString("decoyAppPackage", defaultSettings.decoyAppPackage),
                decoyUrl = settingsObj.optString("decoyUrl", defaultSettings.decoyUrl),

                enabledSessionsCount = settingsObj.optInt("enabledSessionsCount", defaultSettings.enabledSessionsCount),
                gestureRequiredTaps = settingsObj.optInt("gestureRequiredTaps", defaultSettings.gestureRequiredTaps),
                sessionMaskTitle = settingsObj.optString("sessionMaskTitle", defaultSettings.sessionMaskTitle),
                session1Corner = runCatching { SessionCornerZone.valueOf(settingsObj.optString("session1Corner")) }.getOrDefault(defaultSettings.session1Corner),
                session1CustomX = settingsObj.optDouble("session1CustomX", defaultSettings.session1CustomX.toDouble()).toFloat(),
                session1CustomY = settingsObj.optDouble("session1CustomY", defaultSettings.session1CustomY.toDouble()).toFloat(),
                session2Corner = runCatching { SessionCornerZone.valueOf(settingsObj.optString("session2Corner")) }.getOrDefault(defaultSettings.session2Corner),
                session2CustomX = settingsObj.optDouble("session2CustomX", defaultSettings.session2CustomX.toDouble()).toFloat(),
                session2CustomY = settingsObj.optDouble("session2CustomY", defaultSettings.session2CustomY.toDouble()).toFloat(),
                session3Corner = runCatching { SessionCornerZone.valueOf(settingsObj.optString("session3Corner")) }.getOrDefault(defaultSettings.session3Corner),
                session3CustomX = settingsObj.optDouble("session3CustomX", defaultSettings.session3CustomX.toDouble()).toFloat(),
                session3CustomY = settingsObj.optDouble("session3CustomY", defaultSettings.session3CustomY.toDouble()).toFloat(),

                appDisplayName = settingsObj.optString("appDisplayName", defaultSettings.appDisplayName),
                hideHomeScreenBranding = settingsObj.optBoolean("hideHomeScreenBranding", defaultSettings.hideHomeScreenBranding),
                customIconUri = settingsObj.optString("customIconUri", defaultSettings.customIconUri),
                homeWallpaperUri = settingsObj.optString("homeWallpaperUri", defaultSettings.homeWallpaperUri),
                homeWallpaperType = settingsObj.optString("homeWallpaperType", defaultSettings.homeWallpaperType),
                themeMode = runCatching { AppThemeMode.valueOf(settingsObj.optString("themeMode")) }.getOrDefault(defaultSettings.themeMode),
                customPrimaryColorHex = settingsObj.optString("customPrimaryColorHex", defaultSettings.customPrimaryColorHex),
                customAccentColorHex = settingsObj.optString("customAccentColorHex", defaultSettings.customAccentColorHex),
                customBackgroundColorHex = settingsObj.optString("customBackgroundColorHex", defaultSettings.customBackgroundColorHex),
                customIsDarkContent = settingsObj.optBoolean("customIsDarkContent", defaultSettings.customIsDarkContent),

                batterySaverEnabled = settingsObj.optBoolean("batterySaverEnabled", defaultSettings.batterySaverEnabled),
                batterySaverThresholdPercent = settingsObj.optInt("batterySaverThresholdPercent", defaultSettings.batterySaverThresholdPercent),
                idleCacheCleanupEnabled = settingsObj.optBoolean("idleCacheCleanupEnabled", defaultSettings.idleCacheCleanupEnabled),
                idleCacheTimeoutSeconds = settingsObj.optInt("idleCacheTimeoutSeconds", defaultSettings.idleCacheTimeoutSeconds),

                floatingBallEnabled = settingsObj.optBoolean("floatingBallEnabled", defaultSettings.floatingBallEnabled),
                floatingBallLocked = settingsObj.optBoolean("floatingBallLocked", defaultSettings.floatingBallLocked),
                floatingBallPositionX = settingsObj.optDouble("floatingBallPositionX", defaultSettings.floatingBallPositionX.toDouble()).toFloat(),
                floatingBallPositionY = settingsObj.optDouble("floatingBallPositionY", defaultSettings.floatingBallPositionY.toDouble()).toFloat(),
                floatingBallStyle = runCatching { FloatingBallStyle.valueOf(settingsObj.optString("floatingBallStyle")) }.getOrDefault(defaultSettings.floatingBallStyle),
                floatingBallSize = runCatching { FloatingBallSize.valueOf(settingsObj.optString("floatingBallSize")) }.getOrDefault(defaultSettings.floatingBallSize),
                floatingBallColorHex = settingsObj.optString("floatingBallColorHex", defaultSettings.floatingBallColorHex),
                floatingBallOpacity = settingsObj.optDouble("floatingBallOpacity", defaultSettings.floatingBallOpacity.toDouble()).toFloat(),
                floatingBallIcon = settingsObj.optString("floatingBallIcon", defaultSettings.floatingBallIcon),

                floatingSingleTapAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingSingleTapAction")) }.getOrDefault(defaultSettings.floatingSingleTapAction),
                floatingDoubleTapAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingDoubleTapAction")) }.getOrDefault(defaultSettings.floatingDoubleTapAction),
                floatingTripleTapAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingTripleTapAction")) }.getOrDefault(defaultSettings.floatingTripleTapAction),
                floatingLongPressAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingLongPressAction")) }.getOrDefault(defaultSettings.floatingLongPressAction),
                floatingSwipeUpAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingSwipeUpAction")) }.getOrDefault(defaultSettings.floatingSwipeUpAction),
                floatingSwipeDownAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingSwipeDownAction")) }.getOrDefault(defaultSettings.floatingSwipeDownAction),
                floatingSwipeSideAction = runCatching { FloatingBallAction.valueOf(settingsObj.optString("floatingSwipeSideAction")) }.getOrDefault(defaultSettings.floatingSwipeSideAction),

                showDeveloperLaunchTip = settingsObj.optBoolean("showDeveloperLaunchTip", defaultSettings.showDeveloperLaunchTip),
                isDeveloperModeUnlocked = settingsObj.optBoolean("isDeveloperModeUnlocked", defaultSettings.isDeveloperModeUnlocked),
                devBuildNumber = settingsObj.optString("devBuildNumber", defaultSettings.devBuildNumber),
                devVerbosePrivacyLogs = settingsObj.optBoolean("devVerbosePrivacyLogs", defaultSettings.devVerbosePrivacyLogs),
                devSimulatedNetworkLatency = settingsObj.optString("devSimulatedNetworkLatency", defaultSettings.devSimulatedNetworkLatency),
                devStrictWebRtcBlock = settingsObj.optBoolean("devStrictWebRtcBlock", defaultSettings.devStrictWebRtcBlock),
                devCanvasFingerprintNoise = settingsObj.optBoolean("devCanvasFingerprintNoise", defaultSettings.devCanvasFingerprintNoise),
                devDisableCacheOnFly = settingsObj.optBoolean("devDisableCacheOnFly", defaultSettings.devDisableCacheOnFly),
                devForceSslValidationStrict = settingsObj.optBoolean("devForceSslValidationStrict", defaultSettings.devForceSslValidationStrict)
            )

            ImportResult.Success(importedSettings)
        } catch (e: Exception) {
            ImportResult.Error("Failed to parse settings import file: ${e.localizedMessage}")
        }
    }
}

sealed class ImportResult {
    data class Success(
        val settings: SettingsState
    ) : ImportResult()

    data class Error(val message: String) : ImportResult()
}

