package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.battery.BackgroundPowerManager
import com.example.data.SettingsRepository
import com.example.engine.PanicEngine
import com.example.data.local.AppDatabase
import com.example.data.local.TabAuthRepository
import com.example.data.local.UnlockResult
import com.example.model.BrowserTab
import com.example.model.BrowserUiState
import com.example.model.LockdownPenalty
import com.example.model.PanicDivertOption
import com.example.model.SearchEngine
import com.example.model.Session
import com.example.model.SettingsState
import com.example.util.CacheManagementUtility
import com.example.util.IdleTimerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val panicEngine = PanicEngine(application)
    private val powerManager = BackgroundPowerManager(application)
    private val cacheManager = CacheManagementUtility(application, viewModelScope)
    private val idleTimerService = IdleTimerService(application, viewModelScope, cacheManager)
    private val tabAuthRepository = TabAuthRepository(AppDatabase.getInstance(application).tabAuthDao())

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private var tapHistory = mutableListOf<Pair<Long, Pair<Float, Float>>>()

    init {
        powerManager.startMonitoring()
        cacheManager.startMonitoring()

        // Sync tab authentication and lock states from Room Database
        viewModelScope.launch {
            tabAuthRepository.allTabAuthFlow.collectLatest { authList ->
                val authMap = authList.associateBy { it.tabId }
                _uiState.update { state ->
                    val updatedSessions = state.sessions.map { session ->
                        val updatedTabs = session.tabs.map { tab ->
                            val auth = authMap[tab.id]
                            if (auth != null) {
                                tab.copy(
                                    passwordHash = auth.passwordHash,
                                    isLocked = auth.isLocked,
                                    failedAttempts = auth.failedAttempts,
                                    lockedUntilTimestamp = auth.lockedUntilTimestamp
                                )
                            } else tab
                        }
                        session.copy(tabs = updatedTabs)
                    }
                    state.copy(sessions = updatedSessions)
                }
            }
        }

        // Hook up session memory purge listener on idle timer expiry
        idleTimerService.onSessionMemoryPurgeListener = {
            _uiState.update { state ->
                // Purge session memory: re-lock any password-protected tabs across sessions,
                // clear isolated clipboard & tap gesture history
                val purgedSessions = state.sessions.map { session ->
                    val updatedTabs = session.tabs.map { tab ->
                        if (tab.passwordHash != null && !tab.isLocked) {
                            tab.copy(isLocked = true)
                        } else tab
                    }
                    session.copy(tabs = updatedTabs)
                }
                state.copy(
                    sessions = purgedSessions,
                    isolatedClipboardText = null,
                    statusMessage = "Idle Session Memory Purge Completed (Zero-Footprint Active)"
                )
            }
            tapHistory.clear()
        }
        idleTimerService.startService()

        viewModelScope.launch {
            powerManager.isThrottled.collectLatest { throttled ->
                _uiState.update { state -> state.copy(isLowBatteryThrottled = throttled) }
            }
        }

        viewModelScope.launch {
            powerManager.batteryLevel.collectLatest { level ->
                _uiState.update { state -> state.copy(currentBatteryLevel = level) }
            }
        }

        viewModelScope.launch {
            powerManager.isCharging.collectLatest { charging ->
                _uiState.update { state -> state.copy(isBatteryCharging = charging) }
            }
        }

        viewModelScope.launch {
            cacheManager.lastCleanupTimestamp.collectLatest { ts ->
                _uiState.update { it.copy(lastCacheCleanupTimestamp = ts) }
            }
        }

        viewModelScope.launch {
            cacheManager.totalClearedBytes.collectLatest { bytes ->
                _uiState.update { it.copy(totalCacheClearedBytes = bytes) }
            }
        }

        viewModelScope.launch {
            idleTimerService.isIdle.collectLatest { idle ->
                _uiState.update { it.copy(isBrowserIdle = idle) }
            }
        }

        var isInitialLockHandled = false
        viewModelScope.launch {
            settingsRepository.settingsFlow.collectLatest { settings ->
                _uiState.update { state ->
                    val shouldBeLocked = if (!isInitialLockHandled && settings.appPasswordLockEnabled && settings.appPasswordHash.isNotBlank()) {
                        isInitialLockHandled = true
                        true
                    } else {
                        state.isAppLocked
                    }
                    state.copy(settings = settings, isAppLocked = shouldBeLocked)
                }
                powerManager.updateThresholdConfig(
                    enabled = settings.batterySaverEnabled,
                    thresholdPercent = settings.batterySaverThresholdPercent
                )
                cacheManager.updateConfig(
                    enabled = settings.idleCacheCleanupEnabled,
                    timeoutSeconds = settings.idleCacheTimeoutSeconds
                )
                idleTimerService.updateConfig(
                    enabled = settings.idleCacheCleanupEnabled,
                    timeoutSeconds = settings.idleCacheTimeoutSeconds
                )
            }
        }
    }

    /**
     * Standard URL normalization. If input is not a URL, construct a search query URL using configured engine.
     */
    fun formatUrlOrQuery(input: String, searchEngine: SearchEngine): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed == "about:blank") return "about:blank"

        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || trimmed.startsWith("file://") || trimmed.startsWith("about:")) {
            return trimmed
        }

        if (trimmed.contains(".") && !trimmed.contains(" ") && trimmed.length > 3) {
            return "https://$trimmed"
        }

        return searchEngine.searchUrlPrefix + java.net.URLEncoder.encode(trimmed, "UTF-8")
    }

    fun loadUrlInActiveTab(input: String, overrideSearchEngine: SearchEngine? = null) {
        val currentSettings = _uiState.value.settings
        val engine = overrideSearchEngine ?: currentSettings.searchEngine
        val targetUrl = formatUrlOrQuery(input, engine)

        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    val updatedTabs = session.tabs.map { tab ->
                        if (tab.id == session.activeTabId) {
                            tab.copy(url = targetUrl, pendingUrlToLoad = targetUrl, isLoading = true)
                        } else tab
                    }
                    session.copy(tabs = updatedTabs)
                } else session
            }
            state.copy(sessions = updatedSessions)
        }
    }

    fun clearPendingUrl(tabId: String) {
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                val updatedTabs = session.tabs.map { tab ->
                    if (tab.id == tabId) {
                        tab.copy(pendingUrlToLoad = null)
                    } else tab
                }
                session.copy(tabs = updatedTabs)
            }
            state.copy(sessions = updatedSessions)
        }
    }

    fun updateActiveTabState(
        url: String,
        title: String,
        canGoBack: Boolean,
        canGoForward: Boolean,
        isLoading: Boolean
    ) {
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    val updatedTabs = session.tabs.map { tab ->
                        if (tab.id == session.activeTabId) {
                            tab.copy(
                                url = url,
                                title = if (title.isBlank()) "Web Page" else title,
                                canGoBack = canGoBack,
                                canGoForward = canGoForward,
                                isLoading = isLoading
                            )
                        } else tab
                    }
                    session.copy(tabs = updatedTabs)
                } else session
            }
            state.copy(sessions = updatedSessions)
        }
    }

    fun lockAllProtectedTabs() {
        val protectedTabIds = _uiState.value.sessions.flatMap { session ->
            session.tabs.filter { it.passwordHash != null }.map { it.id }
        }
        if (protectedTabIds.isNotEmpty()) {
            viewModelScope.launch {
                protectedTabIds.forEach { tabId ->
                    tabAuthRepository.lockTab(tabId)
                }
            }
        }
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                val updatedTabs = session.tabs.map { tab ->
                    if (tab.passwordHash != null && !tab.isLocked) {
                        tab.copy(isLocked = true)
                    } else tab
                }
                session.copy(tabs = updatedTabs)
            }
            state.copy(sessions = updatedSessions)
        }
    }

    fun openNewTab(url: String = "about:blank") {
        lockAllProtectedTabs()
        val newTabId = "tab_${System.currentTimeMillis()}"
        _uiState.update { state ->
            val targetUrl = if (url == "about:blank") {
                when (state.settings.homepageOption) {
                    "DEFAULT_ENGINE_HOME" -> if (state.settings.searchEngine == SearchEngine.CUSTOM) state.settings.customHomepageUrl.ifBlank { "about:blank" } else state.settings.searchEngine.homePageUrl
                    "CUSTOM_URL" -> state.settings.customHomepageUrl.ifBlank { "about:blank" }
                    else -> "about:blank"
                }
            } else url

            val newTab = BrowserTab(
                id = newTabId,
                url = targetUrl,
                pendingUrlToLoad = targetUrl,
                title = if (targetUrl == "about:blank") "New Tab" else targetUrl,
                isLoading = targetUrl != "about:blank"
            )

            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    session.copy(
                        tabs = session.tabs + newTab,
                        activeTabId = newTabId
                    )
                } else session
            }
            state.copy(sessions = updatedSessions, showTabManager = false)
        }
    }

    fun closeTab(tabId: String) {
        lockAllProtectedTabs()
        viewModelScope.launch {
            tabAuthRepository.removeTabAuth(tabId)
        }
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    val remainingTabs = session.tabs.filter { it.id != tabId }
                    val newTabs = if (remainingTabs.isEmpty()) {
                        val fallbackId = "tab_${session.sessionId}_${System.currentTimeMillis()}"
                        listOf(BrowserTab(id = fallbackId, url = "about:blank", title = "New Tab"))
                    } else remainingTabs

                    val cleanTabs = if (newTabs.none { it.passwordHash == null }) {
                        val fallbackId = "tab_${session.sessionId}_${System.currentTimeMillis()}"
                        newTabs + BrowserTab(id = fallbackId, url = "about:blank", title = "New Tab")
                    } else {
                        newTabs
                    }

                    val newActiveId = if (session.activeTabId == tabId) {
                        val lastNonProtected = cleanTabs.lastOrNull { it.passwordHash == null }
                        lastNonProtected?.id ?: cleanTabs.last().id
                    } else session.activeTabId

                    session.copy(tabs = cleanTabs, activeTabId = newActiveId)
                } else session
            }
            state.copy(sessions = updatedSessions)
        }
    }

    fun switchTab(tabId: String) {
        lockAllProtectedTabs()
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    session.copy(activeTabId = tabId)
                } else session
            }
            state.copy(sessions = updatedSessions, showTabManager = false)
        }
    }

    /**
     * Password / PIN protection logic for tabs using Room Database.
     */
    fun setPasswordForTab(tabId: String, password: String) {
        if (password.isBlank()) return
        val hash = BrowserTab.hashPassword(password)

        viewModelScope.launch {
            tabAuthRepository.setPinForTab(tabId, password)
        }

        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    val updatedTabs = session.tabs.map { tab ->
                        if (tab.id == tabId) {
                            tab.copy(passwordHash = hash, isLocked = true, failedAttempts = 0)
                        } else tab
                    }
                    session.copy(tabs = updatedTabs)
                } else session
            }
            state.copy(sessions = updatedSessions, showSetPasswordDialogTabId = null, statusMessage = "Tab PIN stored in Room DB & locked")
        }
    }

    fun unlockTab(tabId: String, enteredPassword: String, wipeOnUnlock: Boolean = false, redirectUrl: String = "about:blank") {
        val currentSettings = _uiState.value.settings

        if (wipeOnUnlock) {
            val rawTarget = redirectUrl.ifBlank { currentSettings.unlockWipeRedirectUrl }.trim()
            val targetUrl = when {
                rawTarget.isBlank() || rawTarget.equals("about:blank", ignoreCase = true) -> "about:blank"
                rawTarget.startsWith("http://", ignoreCase = true) || rawTarget.startsWith("https://", ignoreCase = true) -> rawTarget
                else -> "https://$rawTarget"
            }

            viewModelScope.launch {
                tabAuthRepository.removeTabAuth(tabId)
                _uiState.update { state ->
                    val updatedSessions = state.sessions.map { session ->
                        if (session.sessionId == state.activeSessionId) {
                            val updatedTabs = session.tabs.map { tab ->
                                if (tab.id == tabId) {
                                    tab.copy(
                                        url = targetUrl,
                                        title = if (targetUrl == "about:blank") "New Tab" else targetUrl,
                                        passwordHash = null,
                                        isLocked = false,
                                        failedAttempts = 0,
                                        lockedUntilTimestamp = 0
                                    )
                                } else tab
                            }
                            session.copy(tabs = updatedTabs)
                        } else session
                    }
                    state.copy(
                        sessions = updatedSessions,
                        showPasswordUnlockDialogTabId = null,
                        statusMessage = if (targetUrl == "about:blank") "Emergency wipe: Tab restarted to clean state" else "Emergency wipe: Tab restarted & redirected to $targetUrl"
                    )
                }
            }
            return
        }

        viewModelScope.launch {
            val result = tabAuthRepository.verifyAndUnlock(tabId, enteredPassword)
            when (result) {
                is UnlockResult.Success -> {
                    _uiState.update { state ->
                        val updatedSessions = state.sessions.map { session ->
                            if (session.sessionId == state.activeSessionId) {
                                val updatedTabs = session.tabs.map { tab ->
                                    if (tab.id == tabId) {
                                        tab.copy(isLocked = false, failedAttempts = 0)
                                    } else tab
                                }
                                session.copy(tabs = updatedTabs)
                            } else session
                        }
                        state.copy(sessions = updatedSessions, showPasswordUnlockDialogTabId = null, statusMessage = "Tab authenticated via Room DB")
                    }
                }
                is UnlockResult.IncorrectPin -> {
                    val failed = result.newFailedCount
                    if (failed >= currentSettings.maxUnlockAttempts) {
                        if (currentSettings.penaltyOption == LockdownPenalty.TERMINATE_AND_WIPE) {
                            tabAuthRepository.removeTabAuth(tabId)
                            _uiState.update { state ->
                                val updatedSessions = state.sessions.map { session ->
                                    if (session.sessionId == state.activeSessionId) {
                                        val remainingTabs = session.tabs.filter { it.id != tabId }
                                        val fallbackTabs = if (remainingTabs.isEmpty()) {
                                            listOf(BrowserTab(id = "tab_${session.sessionId}_fresh", url = "about:blank"))
                                        } else remainingTabs
                                        session.copy(
                                            tabs = fallbackTabs,
                                            activeTabId = fallbackTabs.last().id
                                        )
                                    } else session
                                }
                                state.copy(sessions = updatedSessions, showPasswordUnlockDialogTabId = null, statusMessage = "Lockout penalty: Tab wiped")
                            }
                        } else {
                            val durationMins = currentSettings.penaltyOption.lockDurationMinutes
                            val lockUntil = System.currentTimeMillis() + (durationMins * 60_000L)
                            tabAuthRepository.recordPenalty(tabId, lockUntil)
                            _uiState.update { state ->
                                val updatedSessions = state.sessions.map { session ->
                                    if (session.sessionId == state.activeSessionId) {
                                        val updatedTabs = session.tabs.map { tab ->
                                            if (tab.id == tabId) {
                                                tab.copy(failedAttempts = 0, lockedUntilTimestamp = lockUntil, isLocked = true)
                                            } else tab
                                        }
                                        session.copy(tabs = updatedTabs)
                                    } else session
                                }
                                state.copy(sessions = updatedSessions, showPasswordUnlockDialogTabId = null, statusMessage = "Tab locked for $durationMins mins")
                            }
                        }
                    } else {
                        _uiState.update { state ->
                            val updatedSessions = state.sessions.map { session ->
                                if (session.sessionId == state.activeSessionId) {
                                    val updatedTabs = session.tabs.map { tab ->
                                        if (tab.id == tabId) {
                                            tab.copy(failedAttempts = failed)
                                        } else tab
                                    }
                                    session.copy(tabs = updatedTabs)
                                } else session
                            }
                            state.copy(sessions = updatedSessions)
                        }
                    }
                }
                is UnlockResult.LockedOut -> {
                    _uiState.update { it.copy(statusMessage = "Locked out. Remaining time: ${result.remainingMinutes} minutes") }
                }
                is UnlockResult.NotFound -> {
                    val inputHash = BrowserTab.hashPassword(enteredPassword)
                    val currentTab = _uiState.value.activeSession.tabs.find { it.id == tabId }
                    if (currentTab != null && currentTab.passwordHash == inputHash) {
                        tabAuthRepository.setPinForTab(tabId, enteredPassword)
                        tabAuthRepository.unlockTabWithoutPin(tabId)
                        _uiState.update { state ->
                            val updatedSessions = state.sessions.map { session ->
                                if (session.sessionId == state.activeSessionId) {
                                    val updatedTabs = session.tabs.map { tab ->
                                        if (tab.id == tabId) tab.copy(isLocked = false, failedAttempts = 0) else tab
                                    }
                                    session.copy(tabs = updatedTabs)
                                } else session
                            }
                            state.copy(sessions = updatedSessions, showPasswordUnlockDialogTabId = null)
                        }
                    }
                }
            }
        }
    }

    fun lockTabManually(tabId: String) {
        viewModelScope.launch {
            tabAuthRepository.lockTab(tabId)
        }
        _uiState.update { state ->
            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == state.activeSessionId) {
                    val updatedTabs = session.tabs.map { tab ->
                        if (tab.id == tabId && tab.passwordHash != null) {
                            tab.copy(isLocked = true)
                        } else tab
                    }
                    session.copy(tabs = updatedTabs)
                } else session
            }
            state.copy(sessions = updatedSessions)
        }
    }

    fun removePasswordForTab(tabId: String, password: String) {
        if (password.isBlank()) return
        val inputHash = BrowserTab.hashPassword(password)
        val activeTabId = _uiState.value.activeSession.activeTabId

        if (tabId != activeTabId) {
            _uiState.update { it.copy(statusMessage = "Must be viewing the secured tab to remove its password") }
            return
        }

        val currentTab = _uiState.value.activeSession.tabs.find { it.id == tabId }
        if (currentTab == null || currentTab.passwordHash == null) {
            _uiState.update { it.copy(showRemovePasswordDialogTabId = null) }
            return
        }

        viewModelScope.launch {
            val unlockResult = tabAuthRepository.verifyAndUnlock(tabId, password)
            val isVerified = unlockResult is UnlockResult.Success || currentTab.passwordHash == inputHash

            if (isVerified) {
                tabAuthRepository.removeTabAuth(tabId)
                _uiState.update { state ->
                    val updatedSessions = state.sessions.map { session ->
                        if (session.sessionId == state.activeSessionId) {
                            val updatedTabs = session.tabs.map { tab ->
                                if (tab.id == tabId) {
                                    tab.copy(passwordHash = null, isLocked = false, failedAttempts = 0)
                                } else tab
                            }
                            session.copy(tabs = updatedTabs)
                        } else session
                    }
                    state.copy(
                        sessions = updatedSessions,
                        showRemovePasswordDialogTabId = null,
                        statusMessage = "Password protection removed from tab"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        showRemovePasswordDialogTabId = null,
                        statusMessage = "Incorrect password. Could not remove protection."
                    )
                }
            }
        }
    }

    /**
     * Tracker Shield & Privacy Statistics
     */
    fun incrementBlockedTrackers() {
        _uiState.update { it.copy(blockedTrackersCount = it.blockedTrackersCount + 1) }
    }

    /**
     * Vault Scratchpad & Notes
     */
    fun updateVaultScratchpadNote(note: String) {
        _uiState.update { it.copy(vaultScratchpadNote = note) }
    }

    fun setShowVaultScratchpad(show: Boolean) {
        _uiState.update { it.copy(showVaultScratchpad = show) }
    }

    /**
     * Clipboard Operations
     */
    fun copyToIsolatedClipboard(text: String) {
        _uiState.update { it.copy(isolatedClipboardText = text, statusMessage = "Copied to Isolated Memory Clipboard") }
    }

    fun clearIsolatedClipboard() {
        _uiState.update { it.copy(isolatedClipboardText = null) }
    }

    fun copyToSystemClipboard(context: android.content.Context, text: String, label: String = "Aetheryn") {
        if (text.isBlank()) return
        try {
            val attrContext = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                context.createAttributionContext("clipboard_access")
            } else {
                context
            }
            val clipboard = attrContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText(label, text)
            clipboard?.setPrimaryClip(clip)
            _uiState.update { it.copy(isolatedClipboardText = text, statusMessage = "Copied to Clipboard") }
        } catch (e: Exception) {
            copyToIsolatedClipboard(text)
        }
    }

    fun pasteFromSystemClipboard(context: android.content.Context): String? {
        return try {
            val attrContext = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                context.createAttributionContext("clipboard_access")
            } else {
                context
            }
            val clipboard = attrContext.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
            val item = clipboard?.primaryClip?.getItemAt(0)
            val pasted = item?.text?.toString() ?: _uiState.value.isolatedClipboardText
            if (!pasted.isNullOrEmpty()) {
                _uiState.update { it.copy(statusMessage = "Pasted from Clipboard") }
            }
            pasted
        } catch (e: Exception) {
            _uiState.value.isolatedClipboardText
        }
    }

    /**
     * Session switching & Gesture switcher
     */
    fun switchSession(sessionId: Int) {
        lockAllProtectedTabs()
        _uiState.update { state ->
            val engineHome = if (state.settings.searchEngine == SearchEngine.CUSTOM) {
                state.settings.customHomepageUrl.ifBlank { "https://www.google.com" }
            } else {
                state.settings.searchEngine.homePageUrl.ifBlank { "https://www.google.com" }
            }

            val updatedSessions = state.sessions.map { session ->
                if (session.sessionId == sessionId) {
                    val activeId = session.activeTabId ?: session.tabs.firstOrNull()?.id
                    if (session.tabs.isEmpty()) {
                        val newTabId = "tab_${sessionId}_${System.currentTimeMillis()}"
                        val newTab = BrowserTab(
                            id = newTabId,
                            url = engineHome,
                            pendingUrlToLoad = engineHome,
                            title = state.settings.searchEngine.displayName,
                            isLoading = true
                        )
                        session.copy(tabs = listOf(newTab), activeTabId = newTabId)
                    } else {
                        val updatedTabs = session.tabs.map { tab ->
                            if (tab.id == activeId) {
                                tab.copy(
                                    url = engineHome,
                                    pendingUrlToLoad = engineHome,
                                    isLoading = true
                                )
                            } else tab
                        }
                        session.copy(tabs = updatedTabs, activeTabId = activeId)
                    }
                } else session
            }
            state.copy(
                activeSessionId = sessionId,
                sessions = updatedSessions,
                statusMessage = "Switched to Session $sessionId"
            )
        }
    }

    fun registerTapGesture(xPercent: Float, yPercent: Float) {
        val now = System.currentTimeMillis()
        tapHistory.add(now to (xPercent to yPercent))

        // Keep taps within 3 seconds
        tapHistory.retainAll { (time, _) -> now - time < 3000 }

        val settings = _uiState.value.settings
        val activeSessionsCount = settings.enabledSessionsCount.coerceAtMost(3)
        val requiredTaps = settings.gestureRequiredTaps

        for (sessionId in 1..activeSessionsCount) {
            val (targetX, targetY) = getSessionCoordinates(sessionId, settings)

            val matchingTaps = tapHistory.count { (_, coords) ->
                val (x, y) = coords
                Math.abs(x - targetX) < 0.18f && Math.abs(y - targetY) < 0.18f
            }

            if (matchingTaps >= requiredTaps) {
                tapHistory.clear()
                switchSession(sessionId)
                break
            }
        }
    }

    private fun getSessionCoordinates(sessionId: Int, settings: SettingsState): Pair<Float, Float> {
        return when (sessionId) {
            1 -> {
                if (settings.session1Corner == com.example.model.SessionCornerZone.CUSTOM) {
                    settings.session1CustomX to settings.session1CustomY
                } else {
                    settings.session1Corner.defaultX to settings.session1Corner.defaultY
                }
            }
            2 -> {
                if (settings.session2Corner == com.example.model.SessionCornerZone.CUSTOM) {
                    settings.session2CustomX to settings.session2CustomY
                } else {
                    settings.session2Corner.defaultX to settings.session2Corner.defaultY
                }
            }
            3 -> {
                if (settings.session3Corner == com.example.model.SessionCornerZone.CUSTOM) {
                    settings.session3CustomX to settings.session3CustomY
                } else {
                    settings.session3Corner.defaultX to settings.session3Corner.defaultY
                }
            }
            else -> 0.10f to 0.10f
        }
    }

    /**
     * Proximity Blackout State
     */
    fun setProximityBlackout(active: Boolean) {
        if (_uiState.value.settings.proximityBlackoutEnabled) {
            _uiState.update { it.copy(isProximityBlackoutActive = active) }
        } else {
            _uiState.update { it.copy(isProximityBlackoutActive = false) }
        }
    }

    /**
     * Unified Nuclear Panic Destroy Mode Handlers
     */
    fun handlePanicTrigger(source: com.example.engine.PanicTriggerSource = com.example.engine.PanicTriggerSource.ACCELEROMETER_SHAKE) {
        triggerDestroyMode(source)
    }

    fun triggerPanicWipe(source: com.example.engine.PanicTriggerSource = com.example.engine.PanicTriggerSource.ACCELEROMETER_SHAKE) {
        triggerDestroyMode(source)
    }

    /**
     * Unified Nuclear Panic Destroy Mode: Self-destructs everything including tabs, sessions, passwords, and settings.
     */
    fun triggerDestroyMode(source: com.example.engine.PanicTriggerSource = com.example.engine.PanicTriggerSource.ACCELEROMETER_SHAKE) {
        val currentSettings = _uiState.value.settings

        viewModelScope.launch {
            // 1. Permanently wipe all tab password/PIN credentials in Room DB
            tabAuthRepository.clearAll()
            // 2. Clear all DataStore user settings and preferences (Factory Reset)
            settingsRepository.resetToDefaults()
        }

        // 3. Purge WebStorage, Cookies, Caches, RAM
        panicEngine.triggerPanicWipe(
            settings = currentSettings,
            onWipeSessionState = {
                _uiState.update { state ->
                    val cleanSessions = (1..3).map { id ->
                        Session(sessionId = id, tabs = listOf(BrowserTab(id = "tab_${id}_clean", url = "about:blank")))
                    }
                    state.copy(
                        sessions = cleanSessions,
                        activeSessionId = 1,
                        settings = SettingsState(), // In-memory reset to factory defaults
                        isolatedClipboardText = null,
                        showTabManager = false,
                        showSettingsScreen = false,
                        statusMessage = "☢️ NUCLEAR PANIC DESTROY EXECUTED: All tabs, sessions, passwords & settings destroyed! (${source.displayName})"
                    )
                }
            },
            onLoadDecoyUrl = { decoyUrl ->
                loadUrlInActiveTab(decoyUrl)
            }
        )
    }

    /**
     * Direct manual trigger for Nuclear Destroy Mode from UI settings or quick actions.
     */
    fun executeManualDestroy() {
        viewModelScope.launch {
            tabAuthRepository.clearAll()
            settingsRepository.resetToDefaults()
        }
        panicEngine.purgeMemory()
        _uiState.update { state ->
            val cleanSessions = (1..3).map { id ->
                Session(sessionId = id, tabs = listOf(BrowserTab(id = "tab_${id}_clean", url = "about:blank")))
            }
            state.copy(
                sessions = cleanSessions,
                activeSessionId = 1,
                settings = SettingsState(),
                isolatedClipboardText = null,
                showTabManager = false,
                showSettingsScreen = false,
                statusMessage = "☢️ TOTAL DESTROY EXECUTED: All tabs, sessions, passwords, and settings permanently self-destructed!"
            )
        }
    }

    fun togglePanicTriggerSource(source: com.example.engine.PanicTriggerSource) {
        val updatedSettings = panicEngine.toggleTriggerSource(source, _uiState.value.settings)
        updateSettings(updatedSettings)
    }

    fun extractQueryFromUrl(url: String): Pair<SearchEngine, String>? {
        try {
            val uri = android.net.Uri.parse(url)
            val host = uri.host ?: return null
            
            if (host.contains("duckduckgo.com")) {
                val query = uri.getQueryParameter("q")
                if (!query.isNullOrBlank()) return Pair(SearchEngine.DUCKDUCKGO, query)
            }
            if (host.contains("searx.be")) {
                val query = uri.getQueryParameter("q")
                if (!query.isNullOrBlank()) return Pair(SearchEngine.SEARX, query)
            }
            if (host.contains("search.brave.com")) {
                val query = uri.getQueryParameter("q")
                if (!query.isNullOrBlank()) return Pair(SearchEngine.BRAVE, query)
            }
            if (host.contains("startpage.com")) {
                val query = uri.getQueryParameter("query")
                if (!query.isNullOrBlank()) return Pair(SearchEngine.STARTPAGE, query)
            }
            if (host.contains("google.com")) {
                val query = uri.getQueryParameter("q")
                if (!query.isNullOrBlank()) return Pair(SearchEngine.GOOGLE, query)
            }
        } catch (e: Exception) {
            // ignore
        }
        return null
    }

    fun updateSettings(newSettings: SettingsState) {
        val oldEngine = _uiState.value.settings.searchEngine
        viewModelScope.launch {
            settingsRepository.updateSettings(newSettings)
        }
        _uiState.update { it.copy(settings = newSettings) }

        if (oldEngine != newSettings.searchEngine) {
            val activeSession = _uiState.value.sessions.find { it.sessionId == _uiState.value.activeSessionId }
            val activeTab = activeSession?.tabs?.find { it.id == activeSession.activeTabId }
            if (activeTab != null && activeTab.url != "about:blank") {
                val queryInfo = extractQueryFromUrl(activeTab.url)
                if (queryInfo != null) {
                    loadUrlInActiveTab(queryInfo.second, overrideSearchEngine = newSettings.searchEngine)
                }
            }
        }
    }

    fun setShowTabManager(show: Boolean) {
        if (show) {
            lockAllProtectedTabs()
        }
        _uiState.update { it.copy(showTabManager = show) }
    }

    fun setShowSettingsScreen(show: Boolean) {
        _uiState.update { it.copy(showSettingsScreen = show) }
    }

    fun setShowPasswordUnlockDialog(tabId: String?) {
        _uiState.update { it.copy(showPasswordUnlockDialogTabId = tabId) }
    }

    fun setShowSetPasswordDialog(tabId: String?) {
        _uiState.update { it.copy(showSetPasswordDialogTabId = tabId) }
    }

    fun setShowRemovePasswordDialog(tabId: String?) {
        val activeTabId = _uiState.value.activeSession.activeTabId
        if (tabId != null && tabId != activeTabId) {
            _uiState.update { it.copy(statusMessage = "Must be viewing the secured tab to remove its password") }
            return
        }
        _uiState.update { it.copy(showRemovePasswordDialogTabId = tabId) }
    }

    fun recordUserInteraction() {
        cacheManager.recordUserInteraction()
        idleTimerService.recordUserInteraction()
    }

    fun triggerManualCacheCleanup() {
        viewModelScope.launch {
            val bytesFreed = cacheManager.performNonPersistentCacheCleanup()
            _uiState.update { it.copy(statusMessage = "Non-persistent cache cleared ($bytesFreed bytes freed)") }
        }
    }

    fun purgeSessionMemory() {
        _uiState.update { state ->
            val purgedSessions = state.sessions.map { session ->
                val updatedTabs = session.tabs.map { tab ->
                    if (tab.passwordHash != null && !tab.isLocked) {
                        tab.copy(isLocked = true)
                    } else tab
                }
                session.copy(tabs = updatedTabs)
            }
            state.copy(
                sessions = purgedSessions,
                isolatedClipboardText = null,
                statusMessage = "Session Memory Purged (Zero-Footprint Active)"
            )
        }
        tapHistory.clear()
        triggerManualCacheCleanup()
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    /**
     * Floating Ball Actions Handler
     */
    fun executeFloatingBallAction(action: com.example.model.FloatingBallAction) {
        val state = _uiState.value
        val activeSession = state.activeSession
        val activeTabId = activeSession.activeTabId

        when (action) {
            com.example.model.FloatingBallAction.NONE -> {}
            com.example.model.FloatingBallAction.PANIC_WIPE -> triggerDestroyMode(com.example.engine.PanicTriggerSource.FLOATING_BALL_QUICK_TAP)
            com.example.model.FloatingBallAction.TOTAL_DESTROY -> triggerDestroyMode(com.example.engine.PanicTriggerSource.FLOATING_BALL_QUICK_TAP)
            com.example.model.FloatingBallAction.NEW_TAB -> openNewTab("about:blank")
            com.example.model.FloatingBallAction.CLOSE_TAB -> {
                if (activeTabId != null) {
                    closeTab(activeTabId)
                }
            }
            com.example.model.FloatingBallAction.NEXT_SESSION -> {
                val activeCount = state.settings.enabledSessionsCount.coerceIn(1, 3)
                val nextSessionId = if (state.activeSessionId >= activeCount) 1 else state.activeSessionId + 1
                switchSession(nextSessionId)
            }
            com.example.model.FloatingBallAction.PROXIMITY_BLACKOUT -> {
                _uiState.update { it.copy(isProximityBlackoutActive = !it.isProximityBlackoutActive) }
            }
            com.example.model.FloatingBallAction.TOGGLE_SETTINGS -> {
                setShowSettingsScreen(!state.showSettingsScreen)
            }
            com.example.model.FloatingBallAction.CLEAR_CACHE -> {
                triggerManualCacheCleanup()
            }
            com.example.model.FloatingBallAction.GO_HOME -> {
                loadUrlInActiveTab(state.settings.customHomepageUrl.ifBlank { "about:blank" })
            }
            com.example.model.FloatingBallAction.TOGGLE_SCRATCHPAD -> {
                setShowVaultScratchpad(!state.showVaultScratchpad)
            }
        }
    }

    fun updateFloatingBallPosition(xPercent: Float, yPercent: Float) {
        val updated = _uiState.value.settings.copy(
            floatingBallPositionX = xPercent.coerceIn(0.02f, 0.98f),
            floatingBallPositionY = yPercent.coerceIn(0.02f, 0.98f)
        )
        updateSettings(updated)
    }

    fun toggleFloatingBallLock(locked: Boolean) {
        val updated = _uiState.value.settings.copy(floatingBallLocked = locked)
        updateSettings(updated)
    }

    /**
     * Developer Options Actions
     */
    fun unlockDeveloperMode() {
        val updated = _uiState.value.settings.copy(isDeveloperModeUnlocked = true)
        updateSettings(updated)
        _uiState.update {
            it.copy(statusMessage = "🎉 Developer Options Unlocked! Advanced privacy & web tools available in Settings.")
        }
    }

    fun relockDeveloperMode() {
        val updated = _uiState.value.settings.copy(isDeveloperModeUnlocked = false)
        updateSettings(updated)
        _uiState.update {
            it.copy(statusMessage = "🔒 Developer Options locked.")
        }
    }

    fun dismissDeveloperLaunchTip() {
        val updated = _uiState.value.settings.copy(showDeveloperLaunchTip = false)
        updateSettings(updated)
    }

    fun dumpRamHeapAndInspect() {
        System.gc()
        val runtime = Runtime.getRuntime()
        val usedMemMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val maxMemMb = runtime.maxMemory() / (1024 * 1024)
        _uiState.update {
            it.copy(statusMessage = "⚡ RAM Heap Flushed & Garbage Collected! Active Heap: $usedMemMb MB / $maxMemMb MB")
        }
    }

    /**
     * Export ONLY Settings to JSON string.
     * Tabs, passwords, history, cookies, and cache are strictly excluded.
     */
    fun exportSettingsToJson(): String {
        val settings = _uiState.value.settings
        return com.example.util.DataBackupManager.exportToJson(settings)
    }

    /**
     * Import ONLY Settings from JSON string.
     */
    fun importSettingsFromJson(jsonString: String) {
        viewModelScope.launch {
            when (val result = com.example.util.DataBackupManager.importFromJson(jsonString)) {
                is com.example.util.ImportResult.Success -> {
                    updateSettings(result.settings)
                    _uiState.update { state ->
                        state.copy(
                            statusMessage = "✅ Import Successful: Settings restored and applied!"
                        )
                    }
                }
                is com.example.util.ImportResult.Error -> {
                    _uiState.update {
                        it.copy(statusMessage = "❌ Import Failed: ${result.message}")
                    }
                }
            }
        }
    }

    /**
     * App Password Lock Control Methods
     */
    fun unlockAppWithPassword(password: String): Boolean {
        val settings = _uiState.value.settings
        if (!settings.appPasswordLockEnabled || settings.appPasswordHash.isBlank()) {
            _uiState.update { it.copy(isAppLocked = false) }
            return true
        }
        val inputHash = BrowserTab.hashPassword(password)
        if (inputHash == settings.appPasswordHash) {
            _uiState.update { it.copy(isAppLocked = false, statusMessage = "App Unlocked") }
            return true
        } else {
            _uiState.update { it.copy(statusMessage = "Incorrect App Password") }
            return false
        }
    }

    fun lockAppIfEnabled() {
        val settings = _uiState.value.settings
        if (settings.appPasswordLockEnabled && settings.appPasswordHash.isNotBlank()) {
            _uiState.update { it.copy(isAppLocked = true) }
        }
    }

    fun setAppPassword(newPassword: String) {
        val hash = BrowserTab.hashPassword(newPassword)
        val updated = _uiState.value.settings.copy(
            appPasswordLockEnabled = true,
            appPasswordHash = hash
        )
        updateSettings(updated)
        _uiState.update { it.copy(isAppLocked = false, statusMessage = "App Password Protection Activated") }
    }

    fun disableAppPassword() {
        val updated = _uiState.value.settings.copy(
            appPasswordLockEnabled = false,
            appPasswordHash = ""
        )
        updateSettings(updated)
        _uiState.update { it.copy(isAppLocked = false, statusMessage = "App Password Protection Disabled") }
    }

    override fun onCleared() {
        super.onCleared()
        powerManager.stopMonitoring()
        cacheManager.stopMonitoring()
        idleTimerService.stopService()
    }
}
