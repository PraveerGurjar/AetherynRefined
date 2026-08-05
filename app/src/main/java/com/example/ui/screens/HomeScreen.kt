package com.example.ui.screens

import android.webkit.WebView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import java.io.File
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.input.pointer.pointerInput
import com.example.model.AddressBarPosition
import com.example.model.BrowserUiState
import com.example.model.SearchEngine
import com.example.ui.components.BrowserWebView
import com.example.ui.components.QuickSearchEngineMenu
import com.example.ui.components.SearchEngineLogoIcon
import com.example.ui.components.TopBarCustomizationSheet
import com.example.ui.components.FloatingBallOverlay
import com.example.ui.components.InvisiQPrivacyAuditSheet
import com.example.ui.components.OfflineFileOpenerSheet
import com.example.ui.components.RemoveTabPasswordDialog
import com.example.ui.components.SecureTabAuthWrapper
import com.example.ui.components.SetTabPasswordDialog
import com.example.ui.components.SessionManagerSheet
import com.example.ui.components.TabManagerSheet
import com.example.ui.components.UnlockTabPasswordDialog
import com.example.ui.components.VaultScratchpadSheet
import com.example.viewmodel.BrowserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: BrowserUiState,
    viewModel: BrowserViewModel,
    onOpenSettings: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val activeSession = uiState.activeSession
    val activeTab = activeSession.activeTab
    val focusManager = LocalFocusManager.current
    val snackbarHostState = remember { SnackbarHostState() }

    var urlInput by remember(activeTab?.url) {
        mutableStateOf(if (activeTab?.url == "about:blank") "" else activeTab?.url ?: "")
    }

    var showSessionManagerSheet by remember { mutableStateOf(false) }
    var showWebMoreMenu by remember { mutableStateOf(false) }
    var showPrivacyAuditSheet by remember { mutableStateOf(false) }
    var showSearchEngineMenu by remember { mutableStateOf(false) }
    var showSearchBarEngineMenu by remember { mutableStateOf(false) }
    var showTopBarCustomizationSheet by remember { mutableStateOf(false) }
    var showOfflineFileOpenerSheet by remember { mutableStateOf(false) }
    val privacySheetState = rememberModalBottomSheetState()
    var activeWebViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(uiState.statusMessage) {
        uiState.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Session Indicator Badge Button (Triggers Isolated Session Manager Sheet)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showSessionManagerSheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Session",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "S${activeSession.sessionId}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Navigation & Search Bar (Only shown when viewing an active web page)
                        if (activeTab != null && activeTab.url != "about:blank") {
                            // Back Button
                            if (uiState.settings.showTopBarNavButtons) {
                                IconButton(
                                    onClick = { activeWebViewRef?.goBack() },
                                    enabled = activeTab.canGoBack,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = if (activeTab.canGoBack) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                // Forward Button
                                if (activeTab.canGoForward) {
                                    IconButton(
                                        onClick = { activeWebViewRef?.goForward() },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Forward",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }

                            // Emergency Destroy / Panic Wipe Button
                            if (uiState.settings.quickPanicButtonTopBar) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { viewModel.triggerPanicWipe() }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = "Nuclear Destroy / Panic Wipe",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                            }

                            // Compact URL / Search Input Bar with On-Search Bar Search Engine Switcher Icon
                            OutlinedTextField(
                                value = urlInput,
                                onValueChange = { urlInput = it },
                                placeholder = { Text("Search ${uiState.settings.searchEngine.displayName}...", fontSize = 12.sp) },
                                singleLine = true,
                                leadingIcon = {
                                    // On-Search Bar Search Engine Switcher Icon
                                    Box {
                                        SearchEngineLogoIcon(
                                            engine = uiState.settings.searchEngine,
                                            size = 22.dp,
                                            onClick = { showSearchBarEngineMenu = true }
                                        )
                                        QuickSearchEngineMenu(
                                            expanded = showSearchBarEngineMenu,
                                            currentEngine = uiState.settings.searchEngine,
                                            onEngineSelected = { engine ->
                                                viewModel.updateSettings(uiState.settings.copy(searchEngine = engine))
                                                showSearchBarEngineMenu = false
                                            },
                                            onDismissRequest = { showSearchBarEngineMenu = false }
                                        )
                                    }
                                },
                                trailingIcon = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(end = 4.dp)
                                    ) {
                                        if (urlInput.isNotEmpty()) {
                                            IconButton(
                                                onClick = { activeWebViewRef?.reload() },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = "Reload Site",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    focusManager.clearFocus()
                                                    if (uiState.settings.hiddenChatsEmoji.isNotBlank() && urlInput.contains(uiState.settings.hiddenChatsEmoji)) {
                                                        viewModel.setShowTabManager(true)
                                                        urlInput = ""
                                                    } else {
                                                        viewModel.loadUrlInActiveTab(urlInput)
                                                    }
                                                },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = "Go",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { urlInput = "" },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(14.dp))
                                            }
                                        } else {
                                            IconButton(
                                                onClick = { activeWebViewRef?.reload() },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(Icons.Default.Refresh, contentDescription = "Reload", modifier = Modifier.size(14.dp))
                                            }
                                            IconButton(
                                                onClick = {
                                                    val pasted = viewModel.pasteFromSystemClipboard(context)
                                                    if (!pasted.isNullOrEmpty()) {
                                                        urlInput = pasted
                                                    }
                                                },
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentPaste,
                                                    contentDescription = "Paste Clipboard",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        focusManager.clearFocus()
                                        if (uiState.settings.hiddenChatsEmoji.isNotBlank() && urlInput.contains(uiState.settings.hiddenChatsEmoji)) {
                                            viewModel.setShowTabManager(true)
                                            urlInput = ""
                                        } else {
                                            viewModel.loadUrlInActiveTab(urlInput)
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            // Tab Manager Counter Button
                            if (uiState.settings.showTopBarTabManager) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text(activeSession.tabs.size.toString()) }
                                    }
                                ) {
                                    IconButton(
                                        onClick = { viewModel.setShowTabManager(true) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Tab, contentDescription = "Tabs", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }

                            // Web Options Overflow Menu (3-Dots)
                            Box {
                                IconButton(
                                    onClick = { showWebMoreMenu = true },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More Options",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                DropdownMenu(
                                    expanded = showWebMoreMenu,
                                    onDismissRequest = { showWebMoreMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Reload / Refresh Site") },
                                        onClick = {
                                            activeWebViewRef?.reload()
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Home Landing") },
                                        onClick = {
                                            viewModel.loadUrlInActiveTab("about:blank")
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Switch Search Engine (${uiState.settings.searchEngine.displayName})") },
                                        onClick = {
                                            showSearchEngineMenu = true
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { SearchEngineLogoIcon(engine = uiState.settings.searchEngine, size = 20.dp) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Customize Top Bar Layout") },
                                        onClick = {
                                            showTopBarCustomizationSheet = true
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    if (activeTab.passwordHash != null) {
                                        DropdownMenuItem(
                                            text = { Text("Remove Tab Password") },
                                            onClick = {
                                                viewModel.setShowRemovePasswordDialog(activeTab.id)
                                                showWebMoreMenu = false
                                            },
                                            leadingIcon = { Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                        )
                                    } else {
                                        DropdownMenuItem(
                                            text = { Text("Lock Tab with Password") },
                                            onClick = {
                                                viewModel.setShowSetPasswordDialog(activeTab.id)
                                                showWebMoreMenu = false
                                            },
                                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Copy Page URL") },
                                        onClick = {
                                            viewModel.copyToSystemClipboard(context, activeTab.url, "Aetheryn URL")
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Vault Scratchpad Note") },
                                        onClick = {
                                            viewModel.setShowVaultScratchpad(true)
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Offline File Opener") },
                                        onClick = {
                                            showOfflineFileOpenerSheet = true
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Privacy Shield Audit") },
                                        onClick = {
                                            showPrivacyAuditSheet = true
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                    if (uiState.settings.quickPanicButtonTopBar) {
                                        DropdownMenuItem(
                                            text = { Text("Nuclear Destroy Mode", color = MaterialTheme.colorScheme.error) },
                                            onClick = {
                                                viewModel.triggerPanicWipe()
                                                showWebMoreMenu = false
                                            },
                                            leadingIcon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp)) }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Settings") },
                                        onClick = {
                                            onOpenSettings()
                                            showWebMoreMenu = false
                                        },
                                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                    )
                                }
                            }
                        } else {
                            // Flexible spacer on Home Landing
                            Spacer(modifier = Modifier.weight(1f))

                            // Customize Top Bar Action Button
                            IconButton(
                                onClick = { showTopBarCustomizationSheet = true },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Customize Top Bar Layout",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // Vault Scratchpad Quick Note Button
                            if (uiState.settings.showTopBarScratchpad) {
                                IconButton(
                                    onClick = { viewModel.setShowVaultScratchpad(true) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Vault Scratchpad Note",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Tab Manager Counter Button
                            if (uiState.settings.showTopBarTabManager) {
                                BadgedBox(
                                    badge = {
                                        Badge { Text(activeSession.tabs.size.toString()) }
                                    }
                                ) {
                                    IconButton(
                                        onClick = { viewModel.setShowTabManager(true) },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(Icons.Default.Tab, contentDescription = "Tabs", modifier = Modifier.size(20.dp))
                                    }
                                }
                            }

                            // Panic Wipe Quick Action Button
                            if (uiState.settings.quickPanicButtonTopBar) {
                                IconButton(
                                    onClick = { viewModel.triggerPanicWipe() },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = "Panic Emergency Wipe",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Settings Button
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .pointerInput(uiState.settings.fourFingerTapPanicEnabled, uiState.settings.threeFingerSwipePanicEnabled) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (uiState.settings.fourFingerTapPanicEnabled && event.changes.size >= 4 && event.changes.any { it.pressed }) {
                                viewModel.handlePanicTrigger(com.example.engine.PanicTriggerSource.FOUR_FINGER_TAP_GESTURE)
                            } else if (uiState.settings.threeFingerSwipePanicEnabled && event.changes.size == 3 && event.changes.any { it.pressed }) {
                                viewModel.handlePanicTrigger(com.example.engine.PanicTriggerSource.THREE_FINGER_SWIPE_DOWN)
                            }
                        }
                    }
                }
        ) {
            if (activeTab == null || (activeTab.url == "about:blank" && !activeTab.isLocked)) {
                // Home Landing Page (Strictly address bar & zero footprint info)
                CleanHomeLanding(
                    appDisplayName = uiState.settings.appDisplayName,
                    hideHomeScreenBranding = uiState.settings.hideHomeScreenBranding,
                    customIconUri = uiState.settings.customIconUri,
                    homeWallpaperUri = uiState.settings.homeWallpaperUri,
                    currentEngine = uiState.settings.searchEngine,
                    addressBarPosition = uiState.settings.addressBarPosition,
                    blockedTrackersCount = uiState.blockedTrackersCount,
                    showDeveloperLaunchTip = uiState.settings.showDeveloperLaunchTip,
                    onDismissDeveloperTip = { viewModel.dismissDeveloperLaunchTip() },
                    onOpenSettings = { viewModel.setShowSettingsScreen(true) },
                    onOpenOfflineFileOpener = { showOfflineFileOpenerSheet = true },
                    onEngineSelected = { engine ->
                        viewModel.updateSettings(uiState.settings.copy(searchEngine = engine))
                    },
                    onToggleSearchPosition = { newPos ->
                        viewModel.updateSettings(uiState.settings.copy(addressBarPosition = newPos))
                    },
                    onQuerySubmitted = { query -> viewModel.loadUrlInActiveTab(query) }
                )
            } else {
                SecureTabAuthWrapper(
                    tab = activeTab,
                    enableUnlockWipeOption = uiState.settings.enableUnlockWipeOption,
                    unlockWipeCheckboxText = uiState.settings.unlockWipeCheckboxText,
                    unlockWipeRedirectUrl = uiState.settings.unlockWipeRedirectUrl,
                    onUnlockWithPin = { pin, wipeTab, redirectUrl -> viewModel.unlockTab(activeTab.id, pin, wipeTab, redirectUrl) },
                    onSetPin = { pin -> viewModel.setPasswordForTab(activeTab.id, pin) },
                    onLockTab = { viewModel.lockTabManually(activeTab.id) },
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (activeTab.url == "about:blank") {
                        CleanHomeLanding(
                            appDisplayName = uiState.settings.appDisplayName,
                            hideHomeScreenBranding = uiState.settings.hideHomeScreenBranding,
                            customIconUri = uiState.settings.customIconUri,
                            homeWallpaperUri = uiState.settings.homeWallpaperUri,
                            currentEngine = uiState.settings.searchEngine,
                            addressBarPosition = uiState.settings.addressBarPosition,
                            blockedTrackersCount = uiState.blockedTrackersCount,
                            showDeveloperLaunchTip = uiState.settings.showDeveloperLaunchTip,
                            onDismissDeveloperTip = { viewModel.dismissDeveloperLaunchTip() },
                            onOpenSettings = { viewModel.setShowSettingsScreen(true) },
                            onOpenOfflineFileOpener = { showOfflineFileOpenerSheet = true },
                            onEngineSelected = { engine ->
                                viewModel.updateSettings(uiState.settings.copy(searchEngine = engine))
                            },
                            onToggleSearchPosition = { newPos ->
                                viewModel.updateSettings(uiState.settings.copy(addressBarPosition = newPos))
                            },
                            onQuerySubmitted = { query -> viewModel.loadUrlInActiveTab(query) }
                        )
                    } else {
                        // Active WebView (Only composed and rendered when authenticated)
                        BrowserWebView(
                            url = activeTab.url,
                            pendingUrl = activeTab.pendingUrlToLoad,
                            onPendingUrlLoaded = { viewModel.clearPendingUrl(activeTab.id) },
                            settingsState = uiState.settings,
                            isLowBatteryThrottled = uiState.isLowBatteryThrottled,
                            onStateChanged = { url, title, canGoBack, canGoForward, isLoading ->
                                viewModel.updateActiveTabState(url, title, canGoBack, canGoForward, isLoading)
                            },
                            onIsolatedCopy = { text ->
                                viewModel.copyToIsolatedClipboard(text)
                            },
                            onTrackerBlocked = {
                                viewModel.incrementBlockedTrackers()
                            },
                            onWebViewCreated = { webView ->
                                activeWebViewRef = webView
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            FloatingBallOverlay(
                settings = uiState.settings,
                onUpdatePosition = { x, y -> viewModel.updateFloatingBallPosition(x, y) },
                onToggleLock = { locked -> viewModel.toggleFloatingBallLock(locked) },
                onExecuteAction = { action -> viewModel.executeFloatingBallAction(action) }
            )
        }
    }

    // Top Bar Layout Customization Sheet
    if (showTopBarCustomizationSheet) {
        TopBarCustomizationSheet(
            settings = uiState.settings,
            onSettingsChanged = { updatedSettings ->
                viewModel.updateSettings(updatedSettings)
            },
            onDismiss = { showTopBarCustomizationSheet = false }
        )
    }

    // Vault Scratchpad In-Memory Notes Sheet
    if (uiState.showVaultScratchpad) {
        val scratchpadSheetState = rememberModalBottomSheetState()
        VaultScratchpadSheet(
            noteText = uiState.vaultScratchpadNote,
            sheetState = scratchpadSheetState,
            onNoteChanged = { note -> viewModel.updateVaultScratchpadNote(note) },
            onCopyToClipboard = { text -> viewModel.copyToSystemClipboard(context, text, "Vault Note") },
            onPasteFromClipboard = { viewModel.pasteFromSystemClipboard(context) },
            onOpenAsUrl = { url -> viewModel.loadUrlInActiveTab(url) },
            onDismiss = { viewModel.setShowVaultScratchpad(false) }
        )
    }

    // InvisiQ Privacy Audit Bottom Sheet
    if (showPrivacyAuditSheet) {
        InvisiQPrivacyAuditSheet(
            activeSession = activeSession,
            activeTab = activeTab,
            settings = uiState.settings,
            sheetState = privacySheetState,
            onDismiss = { showPrivacyAuditSheet = false },
            onLockTabManually = { tabId -> viewModel.lockTabManually(tabId) },
            onSetTabPin = { tabId -> viewModel.setShowSetPasswordDialog(tabId) },
            onOpenSettings = onOpenSettings,
            onPurgeMemory = { viewModel.purgeSessionMemory() },
            onSettingsChanged = { updatedSettings -> viewModel.updateSettings(updatedSettings) }
        )
    }

    // Modal Sheet for Tab Management
    if (uiState.showTabManager) {
        TabManagerSheet(
            activeSession = activeSession,
            allSessions = uiState.sessions,
            enabledSessionsCount = uiState.settings.enabledSessionsCount,
            hiddenChatsEmoji = uiState.settings.hiddenChatsEmoji,
            onSessionSelected = { sessionId -> viewModel.switchSession(sessionId) },
            onTabSelected = { tabId -> viewModel.switchTab(tabId) },
            onNewTab = { viewModel.openNewTab() },
            onCloseTab = { tabId -> viewModel.closeTab(tabId) },
            onLockTabRequested = { tabId -> viewModel.lockTabManually(tabId) },
            onUnlockTabRequested = { tabId -> viewModel.setShowPasswordUnlockDialog(tabId) },
            onSetPasswordRequested = { tabId -> viewModel.setShowSetPasswordDialog(tabId) },
            onRemovePasswordRequested = { tabId -> viewModel.setShowRemovePasswordDialog(tabId) },
            onDismiss = { viewModel.setShowTabManager(false) }
        )
    }

    // Modal Sheet for Isolated Multi-Session Manager
    if (showSessionManagerSheet) {
        SessionManagerSheet(
            sessions = uiState.sessions,
            activeSessionId = uiState.activeSessionId,
            settings = uiState.settings,
            onSwitchSession = { sessionId -> viewModel.switchSession(sessionId) },
            onDismiss = { showSessionManagerSheet = false }
        )
    }

    // Set Tab Password Dialog
    if (uiState.showSetPasswordDialogTabId != null) {
        SetTabPasswordDialog(
            tabTitle = activeTab?.title ?: "Tab",
            onConfirm = { password -> viewModel.setPasswordForTab(uiState.showSetPasswordDialogTabId!!, password) },
            onDismiss = { viewModel.setShowSetPasswordDialog(null) }
        )
    }

    // Unlock Tab Password Dialog
    if (uiState.showPasswordUnlockDialogTabId != null) {
        val targetTab = activeSession.tabs.find { it.id == uiState.showPasswordUnlockDialogTabId }
        if (targetTab != null) {
            UnlockTabPasswordDialog(
                tab = targetTab,
                enableUnlockWipeOption = uiState.settings.enableUnlockWipeOption,
                unlockWipeCheckboxText = uiState.settings.unlockWipeCheckboxText,
                unlockWipeRedirectUrl = uiState.settings.unlockWipeRedirectUrl,
                onConfirmUnlock = { password, wipeTab, redirectUrl ->
                    viewModel.unlockTab(targetTab.id, password, wipeTab, redirectUrl)
                },
                onDismiss = { viewModel.setShowPasswordUnlockDialog(null) }
            )
        }
    }

    // Remove Tab Password Dialog
    if (uiState.showRemovePasswordDialogTabId != null) {
        val targetTab = activeSession.tabs.find { it.id == uiState.showRemovePasswordDialogTabId }
        RemoveTabPasswordDialog(
            tabTitle = targetTab?.title ?: "Tab",
            onConfirmRemove = { password -> viewModel.removePasswordForTab(uiState.showRemovePasswordDialogTabId!!, password) },
            onDismiss = { viewModel.setShowRemovePasswordDialog(null) }
        )
    }

    // Modal Sheet for Offline File Opener (PDF, MP3, MP4, WEBP, PNG, Text)
    if (showOfflineFileOpenerSheet) {
        OfflineFileOpenerSheet(
            onDismissRequest = { showOfflineFileOpenerSheet = false }
        )
    }
}

@Composable
fun CleanHomeLanding(
    appDisplayName: String,
    hideHomeScreenBranding: Boolean = false,
    customIconUri: String = "",
    homeWallpaperUri: String = "",
    currentEngine: SearchEngine,
    addressBarPosition: AddressBarPosition,
    blockedTrackersCount: Int,
    showDeveloperLaunchTip: Boolean,
    onDismissDeveloperTip: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOfflineFileOpener: () -> Unit = {},
    onEngineSelected: (SearchEngine) -> Unit,
    onToggleSearchPosition: (AddressBarPosition) -> Unit,
    onQuerySubmitted: (String) -> Unit
) {
    var queryText by remember { mutableStateOf("") }
    var showEngineMenu by remember { mutableStateOf(false) }

    val wallpaperFile = remember(homeWallpaperUri) { if (homeWallpaperUri.isNotBlank()) File(homeWallpaperUri) else null }
    val isWallpaperActive = wallpaperFile != null && wallpaperFile.exists()
    val customIconFile = remember(customIconUri) { if (customIconUri.isNotBlank()) File(customIconUri) else null }
    val isCustomIconActive = customIconFile != null && customIconFile.exists()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        // Render custom home wallpaper background if configured
        if (isWallpaperActive && wallpaperFile != null) {
            coil.compose.AsyncImage(
                model = wallpaperFile,
                contentDescription = "Home Wallpaper Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Dark scrim overlay for visual contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Reusable Branding Header
            val brandingHeader = @Composable {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    // App Logo Container
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Black,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            if (isCustomIconActive && customIconFile != null) {
                                coil.compose.AsyncImage(
                                    model = customIconFile,
                                    contentDescription = "Custom App Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(22.dp))
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_logo_a),
                                    contentDescription = "Default App Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(8.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                )
                            }
                        }
                    }

                    Text(
                        text = if (appDisplayName.isNotBlank()) appDisplayName else "Aetheryn",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isWallpaperActive) Color.White else MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Zero History Footprint • Encrypted Memory",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isWallpaperActive) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        fontSize = 11.sp
                    )
                }
            }

            // Reusable Search Field + Quick Action Chips Block
            val searchAndChipsBlock = @Composable {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = queryText,
                        onValueChange = { queryText = it },
                        placeholder = { Text("Search ${currentEngine.displayName} or URL", fontSize = 13.sp) },
                        singleLine = true,
                        leadingIcon = {
                            Box {
                                SearchEngineLogoIcon(
                                    engine = currentEngine,
                                    size = 24.dp,
                                    onClick = { showEngineMenu = true }
                                )

                                QuickSearchEngineMenu(
                                    expanded = showEngineMenu,
                                    currentEngine = currentEngine,
                                    onEngineSelected = onEngineSelected,
                                    onDismissRequest = { showEngineMenu = false }
                                )
                            }
                        },
                        trailingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                if (queryText.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            if (queryText.isNotBlank()) {
                                                onQuerySubmitted(queryText)
                                            }
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = "Search",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { queryText = "" },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Clear,
                                            contentDescription = "Clear",
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                        keyboardActions = KeyboardActions(
                            onGo = {
                                if (queryText.isNotBlank()) {
                                    onQuerySubmitted(queryText)
                                }
                            }
                        ),
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.8f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Action Chips Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Engine Switcher Chip
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { showEngineMenu = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SearchEngineLogoIcon(engine = currentEngine, size = 16.dp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = currentEngine.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Search Bar Position Toggle Chip (Top vs Bottom)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    val nextPos = if (addressBarPosition == AddressBarPosition.TOP) AddressBarPosition.BOTTOM else AddressBarPosition.TOP
                                    onToggleSearchPosition(nextPos)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Bar Position",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (addressBarPosition == AddressBarPosition.TOP) "Bar: Top" else "Bar: Bottom",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Offline File Opener Chip
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { onOpenOfflineFileOpener() }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = "Offline Files",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Files",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            if (addressBarPosition == AddressBarPosition.TOP) {
                // TOP BAR LAYOUT:
                // Top: Search Bar & Quick Chips
                // Center: Branding Header
                // Bottom: Shield Badge
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    searchAndChipsBlock()
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (!hideHomeScreenBranding) {
                        brandingHeader()
                    }
                }

                // Minimal Bottom Shield Badge
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Shield Active • $blockedTrackersCount Trackers Blocked",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                // BOTTOM BAR LAYOUT:
                // Top/Center: Branding Header & Shield Badge
                // Bottom: Search Bar & Quick Chips
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (!hideHomeScreenBranding) {
                            brandingHeader()
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Minimal Shield Badge
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Shield Active • $blockedTrackersCount Trackers Blocked",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    searchAndChipsBlock()
                }
            }
        }
    }
}

@Composable
fun SecurityFeaturePill(label: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun LockedTabCard(
    tab: com.example.model.BrowserTab,
    onUnlockRequested: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.95f)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .padding(32.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Secured Session",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(56.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = tab.maskedTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "This tab is password protected and its contents are hidden.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onUnlockRequested,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Unlock Tab Password")
                }
            }
        }
    }
}
