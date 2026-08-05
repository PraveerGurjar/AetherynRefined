package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Snackbar
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Upload
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import android.widget.Toast

import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.layout.ColumnScope

private enum class SettingsCategoryFilter(val label: String) {
    ALL("All"),
    NETWORK("Connections"),
    SEARCH("Search Engine"),
    WEB_ENGINE("Web Engine"),
    SESSIONS("Sessions"),
    FLOATING_BALL("Floating Ball"),
    APPEARANCE("Appearance"),
    BATTERY("Battery & Power"),
    CACHE("Cache & Storage"),
    BRANDING("Name & Icon"),
    BACKUP("Import & Export"),
    ABOUT("About App"),
    DEVELOPER("Developer Options")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: SettingsState,
    onSettingsChanged: (SettingsState) -> Unit,
    onBack: () -> Unit,
    currentBatteryLevel: Int = 100,
    isBatteryCharging: Boolean = false,
    isLowBatteryThrottled: Boolean = false,
    lastCacheCleanupTimestamp: Long? = null,
    totalCacheClearedBytes: Long = 0L,
    isBrowserIdle: Boolean = false,
    onManualCacheCleanup: () -> Unit = {},
    onManualDestroy: () -> Unit = {},
    onExportData: () -> String = { "" },
    onImportData: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(SettingsCategoryFilter.ALL) }
    var activeCategoryDetail by remember { mutableStateOf<SettingsCategoryFilter?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showResetConfirmationDialog by remember { mutableStateOf(false) }

    fun isCategoryVisible(filter: SettingsCategoryFilter): Boolean {
        if (activeCategoryDetail != null) {
            return activeCategoryDetail == filter
        }
        if (selectedFilter != SettingsCategoryFilter.ALL) {
            return selectedFilter == filter
        }
        if (searchQuery.isNotBlank()) {
            return true
        }
        return false
    }

    // Export & Import Document Launchers
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        uri?.let { targetUri ->
            runCatching {
                context.contentResolver.openOutputStream(targetUri)?.use { outputStream ->
                    val json = onExportData()
                    outputStream.write(json.toByteArray(Charsets.UTF_8))
                }
                Toast.makeText(context, "✅ Settings exported successfully to file!", Toast.LENGTH_SHORT).show()
            }.onFailure { e ->
                Toast.makeText(context, "❌ Export failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val importDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { sourceUri ->
            runCatching {
                val jsonString = context.contentResolver.openInputStream(sourceUri)?.use { inputStream ->
                    inputStream.bufferedReader(Charsets.UTF_8).readText()
                }
                if (!jsonString.isNullOrBlank()) {
                    onImportData(jsonString)
                    Toast.makeText(context, "✅ Settings restored from file!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "❌ Selected file is empty", Toast.LENGTH_SHORT).show()
                }
            }.onFailure { e ->
                Toast.makeText(context, "❌ Import failed: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Unconditional Launchers registered at top level of Composable
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { sourceUri ->
            runCatching {
                context.filesDir.listFiles()?.filter { it.name.startsWith("custom_app_icon_") }?.forEach { it.delete() }
                val file = File(context.filesDir, "custom_app_icon_${System.currentTimeMillis()}.png")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                if (file.exists() && file.length() > 0) {
                    onSettingsChanged(settings.copy(customIconUri = file.absolutePath))
                    Toast.makeText(context, "✅ App icon updated successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "❌ Unable to copy image file.", Toast.LENGTH_SHORT).show()
                }
            }.onFailure { e ->
                Toast.makeText(context, "❌ Failed to set icon: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    var wallpaperStatusMessageState by remember { mutableStateOf<String?>(null) }
    val wallpaperGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { sourceUri ->
            runCatching {
                context.filesDir.listFiles()?.filter { it.name.startsWith("home_wallpaper_") }?.forEach { it.delete() }
                val file = File(context.filesDir, "home_wallpaper_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(file).use { output ->
                        input.copyTo(output)
                    }
                }
                onSettingsChanged(
                    settings.copy(
                        homeWallpaperUri = file.absolutePath,
                        homeWallpaperType = "GALLERY"
                    )
                )
                wallpaperStatusMessageState = "Gallery wallpaper applied to Home screen!"
            }.onFailure { err ->
                wallpaperStatusMessageState = "Failed to copy image: ${err.localizedMessage}"
            }
        }
    }
    var showDestroyConfirmationDialog by remember { mutableStateOf(false) }
    var buildTapCount by remember { mutableStateOf(0) }
    var devToastMessage by remember { mutableStateOf<String?>(null) }

    fun matchesSearch(vararg terms: String): Boolean {
        if (searchQuery.isBlank()) return true
        return terms.any { it.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                title = { Text(activeCategoryDetail?.label ?: "Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (activeCategoryDetail != null) {
                            activeCategoryDetail = null
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Main Settings Scrollable List
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    // One UI Group Cards Overview
                    if (activeCategoryDetail == null && selectedFilter == SettingsCategoryFilter.ALL && searchQuery.isBlank()) {

                        // Group Card 1: Connections & Search
                        OneUIGroupCard {
                            OneUIRowItem(
                                title = "Connections & Proxy",
                                subtitle = "Wi-Fi, DNS presets, Proxy host & port",
                                icon = Icons.Default.Wifi,
                                iconBgColor = Color(0xFF2563EB),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.NETWORK }
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            OneUIRowItem(
                                title = "Search Engine & Address Bar",
                                subtitle = "${settings.searchEngine.displayName} • ${settings.addressBarPosition.name}",
                                icon = Icons.Default.Search,
                                iconBgColor = Color(0xFF0284C7),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.SEARCH }
                            )
                        }

                        // Group Card 2: Web Engine & Features
                        OneUIGroupCard {
                            OneUIRowItem(
                                title = "Web Engine & Rendering",
                                subtitle = "JavaScript, Cookies, DNT & Desktop Mode",
                                icon = Icons.Default.Language,
                                iconBgColor = Color(0xFF4F46E5),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.WEB_ENGINE }
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            OneUIRowItem(
                                title = "Multi-Session Containers",
                                subtitle = "Isolated browser tabs & corner gesture shortcuts",
                                icon = Icons.Default.Smartphone,
                                iconBgColor = Color(0xFF7C3AED),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.SESSIONS }
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            OneUIRowItem(
                                title = "Floating Quick Orb",
                                subtitle = "Assistive quick ball size, style & gestures",
                                icon = Icons.Default.CompassCalibration,
                                iconBgColor = Color(0xFFEC4899),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.FLOATING_BALL }
                            )
                        }

                        // Group Card 3: Display & Storage
                        OneUIGroupCard {
                            OneUIRowItem(
                                title = "Appearance & Themes",
                                subtitle = "Themes, color palette & dark mode",
                                icon = Icons.Default.Palette,
                                iconBgColor = Color(0xFF84CC16),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.APPEARANCE }
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            OneUIRowItem(
                                title = "Battery & Saver Mode",
                                subtitle = "Level: ${currentBatteryLevel}% • Throttling & saver mode",
                                icon = Icons.Default.Speed,
                                iconBgColor = Color(0xFF10B981),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.BATTERY }
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            OneUIRowItem(
                                title = "Storage & Cache Memory",
                                subtitle = "RAM purge & automatic cache cleanup",
                                icon = Icons.Default.DeleteSweep,
                                iconBgColor = Color(0xFFF59E0B),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.CACHE }
                            )
                        }

                        // Group Card 4: Customization & Backup
                        OneUIGroupCard {
                            OneUIRowItem(
                                title = "Custom App Style",
                                subtitle = "App title, launcher icon & home wallpaper",
                                icon = Icons.Default.Edit,
                                iconBgColor = Color(0xFFF43F5E),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.BRANDING }
                            )
                            HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            OneUIRowItem(
                                title = "Backup & Restore",
                                subtitle = "JSON settings export and import",
                                icon = Icons.Default.Download,
                                iconBgColor = Color(0xFF3B82F6),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.BACKUP }
                            )
                        }

                        // Group Card 5: About & Developer
                        OneUIGroupCard {
                            OneUIRowItem(
                                title = "About Browser",
                                subtitle = "Version v2.5.8 • Browser architecture specs",
                                icon = Icons.Default.Info,
                                iconBgColor = Color(0xFF6B7280),
                                onClick = { activeCategoryDetail = SettingsCategoryFilter.ABOUT }
                            )
                            if (settings.isDeveloperModeUnlocked) {
                                HorizontalDivider(modifier = Modifier.padding(start = 68.dp, end = 16.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                OneUIRowItem(
                                    title = "Developer Options",
                                    subtitle = "Latency logs, WebRTC flags & memory stats",
                                    icon = Icons.Default.Code,
                                    iconBgColor = Color(0xFFEF4444),
                                    onClick = { activeCategoryDetail = SettingsCategoryFilter.DEVELOPER }
                                )
                            }
                        }
                    }

                // IMPORT & EXPORT (BACKUP & RESTORE)
                if (isCategoryVisible(SettingsCategoryFilter.BACKUP) && matchesSearch("Import", "Export", "Backup", "Restore", "JSON", "File", "Settings")) {
                    SettingsCategoryCard(
                        title = "Import & Export Backup",
                        subtitle = "Backup and restore app settings as a JSON file",
                        icon = Icons.Default.Download,
                        iconBgColor = Color(0xFF673AB7).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF673AB7)
                    ) {
                        Text(
                            text = "Export & Import Settings File",
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Save your app settings to a JSON file or restore settings from a previously saved file. Browsing history, active tabs, and passwords are strictly excluded for your security.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    exportDocumentLauncher.launch("aetheryn_settings_backup.json")
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export Settings File")
                            }

                            OutlinedButton(
                                onClick = {
                                    importDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Import Settings File")
                            }
                        }
                    }
                }

                // 2. WEB ENGINE & RENDERING CONTROL
                if (isCategoryVisible(SettingsCategoryFilter.WEB_ENGINE) && matchesSearch("Web Engine", "Rendering", "JavaScript", "Cookies", "Do Not Track", "DNT", "Desktop", "User-Agent", "Images", "Popups")) {
                    SettingsCategoryCard(
                        title = "Web Engine & Rendering Control",
                        subtitle = "Manage JavaScript, cookies, images, & user-agent spoofing",
                        icon = Icons.Default.Code,
                        iconBgColor = Color(0xFF00838F).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF00838F)
                    ) {
                        SettingsToggleRow(
                            title = "JavaScript Engine",
                            description = "Enable JavaScript execution for dynamic web apps",
                            checked = settings.javaScriptEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(javaScriptEnabled = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Block Trackers & Analytics Scripts",
                            description = "Block known doubleclick, analytics, facebook scripts, & behavioral trackers",
                            checked = settings.blockTrackersEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(blockTrackersEnabled = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Block All Cookies & Web Storage",
                            description = "Prevent websites from storing persistent or session cookies",
                            checked = settings.blockCookies,
                            onCheckedChange = { onSettingsChanged(settings.copy(blockCookies = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Send Do Not Track (DNT) & Sec-GPC Headers",
                            description = "Request servers not to track browsing across sites",
                            checked = settings.doNotTrackEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(doNotTrackEnabled = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "HTTPS-Only Mode (Enforce Encrypted Web)",
                            description = "Automatically upgrade unencrypted http:// links to secure https:// connections",
                            checked = settings.httpsOnlyEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(httpsOnlyEnabled = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Force Desktop Site Mode",
                            description = "Request desktop viewports and desktop layouts by default",
                            checked = settings.desktopSiteDefault,
                            onCheckedChange = { onSettingsChanged(settings.copy(desktopSiteDefault = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Load Web Images",
                            description = "Disable image loading for ultra-fast browsing and bandwidth saving",
                            checked = settings.loadImages,
                            onCheckedChange = { onSettingsChanged(settings.copy(loadImages = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Block Popups & Redirects",
                            description = "Prevent pages from automatically spawning popups or tabs",
                            checked = settings.blockPopups,
                            onCheckedChange = { onSettingsChanged(settings.copy(blockPopups = it)) }
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // User-Agent Spoofing
                        Text("User-Agent Browser Identity", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        UserAgentPreset.entries.forEach { ua ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = (settings.userAgentPreset == ua),
                                        onClick = { onSettingsChanged(settings.copy(userAgentPreset = ua)) }
                                    )
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (settings.userAgentPreset == ua),
                                    onClick = { onSettingsChanged(settings.copy(userAgentPreset = ua)) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(ua.displayName, fontSize = 14.sp)
                            }
                        }

                        if (settings.userAgentPreset == UserAgentPreset.CUSTOM) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = settings.customUserAgent,
                                onValueChange = { onSettingsChanged(settings.copy(customUserAgent = it)) },
                                label = { Text("Custom User-Agent String") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 3. SEARCH ENGINE & ADDRESS BAR
                if (isCategoryVisible(SettingsCategoryFilter.SEARCH) && matchesSearch("Search", "Address Bar", "Engine", "DuckDuckGo", "Startpage", "SearXNG", "Google", "Brave", "Homepage", "Position")) {
                    SettingsCategoryCard(
                        title = "Search Engine & Address Bar",
                        subtitle = "Customize search provider, custom homepage, & layout",
                        icon = Icons.Default.Search,
                        iconBgColor = Color(0xFF0288D1).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF0288D1)
                    ) {
                        Text("Default Privacy Search Engine", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        SearchEngine.entries.forEach { engine ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .selectable(
                                        selected = (settings.searchEngine == engine),
                                        onClick = { onSettingsChanged(settings.copy(searchEngine = engine)) }
                                    )
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (settings.searchEngine == engine),
                                    onClick = { onSettingsChanged(settings.copy(searchEngine = engine)) }
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(engine.displayName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    if (engine.homePageUrl.isNotEmpty()) {
                                        Text(engine.homePageUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        if (settings.searchEngine == SearchEngine.CUSTOM) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = settings.customSearchPrefixUrl,
                                onValueChange = { onSettingsChanged(settings.copy(customSearchPrefixUrl = it)) },
                                label = { Text("Custom Search Query URL (e.g. https://example.com/search?q=)") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        // Address Bar Position
                        Text("Address Bar Position", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            AddressBarPosition.entries.forEachIndexed { index, pos ->
                                SegmentedButton(
                                    selected = (settings.addressBarPosition == pos),
                                    onClick = { onSettingsChanged(settings.copy(addressBarPosition = pos)) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = AddressBarPosition.entries.size)
                                ) {
                                    Text(pos.displayName, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // 4. NETWORK & ENCRYPTED ROUTING
                if (isCategoryVisible(SettingsCategoryFilter.NETWORK) && matchesSearch("Network", "DNS", "DoH", "Cloudflare", "Quad9", "Proxy", "HTTP", "SOCKS5")) {
                    SettingsCategoryCard(
                        title = "Network Encrypted Routing",
                        subtitle = "DNS-over-HTTPS (DoH) & HTTP/SOCKS Proxy configuration",
                        icon = Icons.Default.NetworkCheck,
                        iconBgColor = Color(0xFF1565C0).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF1565C0)
                    ) {
                        SettingsToggleRow(
                            title = "DNS-over-HTTPS (DoH)",
                            description = "Encrypt DNS queries via HTTPS to prevent ISP/network DNS eavesdropping",
                            checked = settings.enableDoH,
                            onCheckedChange = { onSettingsChanged(settings.copy(enableDoH = it)) }
                        )

                        if (settings.enableDoH) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("DoH Resolver Endpoint Preset", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            DohProviderPreset.entries.forEach { preset ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = (settings.dohProviderPreset == preset),
                                            onClick = {
                                                val targetUrl = if (preset.url.isNotEmpty()) preset.url else settings.dohResolverUrl
                                                onSettingsChanged(settings.copy(dohProviderPreset = preset, dohResolverUrl = targetUrl))
                                            }
                                        )
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (settings.dohProviderPreset == preset),
                                        onClick = {
                                            val targetUrl = if (preset.url.isNotEmpty()) preset.url else settings.dohResolverUrl
                                            onSettingsChanged(settings.copy(dohProviderPreset = preset, dohResolverUrl = targetUrl))
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(preset.displayName, fontSize = 14.sp)
                                }
                            }

                            if (settings.dohProviderPreset == DohProviderPreset.CUSTOM) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = settings.dohResolverUrl,
                                    onValueChange = { onSettingsChanged(settings.copy(dohResolverUrl = it)) },
                                    label = { Text("Custom DoH Endpoint URL") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsToggleRow(
                            title = "Proxy Traffic Hook",
                            description = "Route web request traffic through a configured HTTP or SOCKS5 proxy",
                            checked = settings.proxyEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(proxyEnabled = it)) }
                        )

                        if (settings.proxyEnabled) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Proxy Type", fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                listOf("HTTP", "SOCKS5").forEachIndexed { index, type ->
                                    SegmentedButton(
                                        selected = (settings.proxyType == type),
                                        onClick = { onSettingsChanged(settings.copy(proxyType = type)) },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = 2)
                                    ) {
                                        Text(type)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = settings.proxyHost,
                                    onValueChange = { onSettingsChanged(settings.copy(proxyHost = it)) },
                                    label = { Text("Host IP / Domain") },
                                    modifier = Modifier.weight(0.65f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedTextField(
                                    value = settings.proxyPort.toString(),
                                    onValueChange = {
                                        val port = it.toIntOrNull() ?: 8080
                                        onSettingsChanged(settings.copy(proxyPort = port))
                                    },
                                    label = { Text("Port") },
                                    modifier = Modifier.weight(0.35f)
                                )
                            }
                        }
                    }
                }

                // FLOATING QUICK ACTION BALL & CUSTOMIZER
                if (isCategoryVisible(SettingsCategoryFilter.FLOATING_BALL) && matchesSearch("Floating", "Ball", "Orb", "Gesture", "Single", "Double", "Triple", "Tap", "Lock", "Swipe", "Appearance", "Icon")) {
                    SettingsCategoryCard(
                        title = "Floating Quick Action Ball",
                        subtitle = "Interactive floating button with single, double, triple tap, long press, and swipe shortcuts",
                        icon = Icons.Default.Build,
                        iconBgColor = Color(0xFF00796B).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF00796B)
                    ) {
                        SettingsToggleRow(
                            title = "Enable Floating Action Ball",
                            description = "Overlay an interactive quick action ball on screen for effortless gestures",
                            checked = settings.floatingBallEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(floatingBallEnabled = it)) }
                        )

                        if (settings.floatingBallEnabled) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            Text("Position & Lock Settings", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(4.dp))

                            SettingsToggleRow(
                                title = "Lock Ball Position on Screen",
                                description = "Prevents dragging or moving the ball accidentally",
                                checked = settings.floatingBallLocked,
                                onCheckedChange = { onSettingsChanged(settings.copy(floatingBallLocked = it)) }
                            )

                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Position Coordinates (X: ${(settings.floatingBallPositionX * 100).toInt()}%, Y: ${(settings.floatingBallPositionY * 100).toInt()}%)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                TextButton(
                                    onClick = { onSettingsChanged(settings.copy(floatingBallPositionX = 0.88f, floatingBallPositionY = 0.50f)) }
                                ) {
                                    Text("Reset Center-Right", fontSize = 11.sp)
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            Text("Creative Appearance & Styling", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))

                            Text("Visual Aesthetic Style:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            FloatingBallStyle.entries.forEach { style ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .selectable(
                                            selected = (settings.floatingBallStyle == style),
                                            onClick = { onSettingsChanged(settings.copy(floatingBallStyle = style)) }
                                        )
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (settings.floatingBallStyle == style),
                                        onClick = { onSettingsChanged(settings.copy(floatingBallStyle = style)) }
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text(style.displayName, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(style.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Ball Size Dimension:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                FloatingBallSize.entries.forEachIndexed { index, size ->
                                    SegmentedButton(
                                        selected = (settings.floatingBallSize == size),
                                        onClick = { onSettingsChanged(settings.copy(floatingBallSize = size)) },
                                        shape = SegmentedButtonDefaults.itemShape(index = index, count = FloatingBallSize.entries.size)
                                    ) {
                                        Text(size.displayName.split(" ")[0], fontSize = 11.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Primary Ball Color:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            val colorPresets = listOf(
                                "#00E5FF" to "Cyan",
                                "#00E676" to "Green",
                                "#D500F9" to "Purple",
                                "#FFD600" to "Gold",
                                "#FF1744" to "Crimson",
                                "#1E293B" to "Slate",
                                "#FFFFFF" to "White"
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                colorPresets.forEach { (hex, name) ->
                                    val presetColor = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(Color.Cyan)
                                    val isSelected = settings.floatingBallColorHex.equals(hex, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(presetColor)
                                            .border(
                                                width = if (isSelected) 2.5.dp else 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                                shape = CircleShape
                                            )
                                            .clickable { onSettingsChanged(settings.copy(floatingBallColorHex = hex)) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Ball Opacity / Transparency", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("${(settings.floatingBallOpacity * 100).toInt()}%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Slider(
                                value = settings.floatingBallOpacity,
                                onValueChange = { onSettingsChanged(settings.copy(floatingBallOpacity = it)) },
                                valueRange = 0.15f..1.0f,
                                steps = 16
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Inner Symbol Icon Emblem:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            val iconOptions = listOf("Zap", "Shield", "Lock", "Eye", "Star", "Home", "Settings", "Tab", "Note", "Refresh", "Warning", "Swap")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                iconOptions.take(6).forEach { iconName ->
                                    val isSel = settings.floatingBallIcon == iconName
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { onSettingsChanged(settings.copy(floatingBallIcon = iconName)) },
                                        label = { Text(iconName, fontSize = 11.sp) }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                iconOptions.drop(6).forEach { iconName ->
                                    val isSel = settings.floatingBallIcon == iconName
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { onSettingsChanged(settings.copy(floatingBallIcon = iconName)) },
                                        label = { Text(iconName, fontSize = 11.sp) }
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            Text("Gesture Shortcut Actions", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(6.dp))

                            FloatingBallActionSelectorRow(
                                label = "1. Single Tap Shortcut",
                                selectedAction = settings.floatingSingleTapAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingSingleTapAction = it)) }
                            )

                            FloatingBallActionSelectorRow(
                                label = "2. Double Tap Shortcut",
                                selectedAction = settings.floatingDoubleTapAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingDoubleTapAction = it)) }
                            )

                            FloatingBallActionSelectorRow(
                                label = "3. Triple Tap Shortcut",
                                selectedAction = settings.floatingTripleTapAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingTripleTapAction = it)) }
                            )

                            FloatingBallActionSelectorRow(
                                label = "4. Long Press Hold Shortcut",
                                selectedAction = settings.floatingLongPressAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingLongPressAction = it)) }
                            )

                            FloatingBallActionSelectorRow(
                                label = "5. Swipe UP Gesture",
                                selectedAction = settings.floatingSwipeUpAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingSwipeUpAction = it)) }
                            )

                            FloatingBallActionSelectorRow(
                                label = "6. Swipe DOWN Gesture",
                                selectedAction = settings.floatingSwipeDownAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingSwipeDownAction = it)) }
                            )

                            FloatingBallActionSelectorRow(
                                label = "7. Swipe SIDE (Left / Right) Gesture",
                                selectedAction = settings.floatingSwipeSideAction,
                                onActionSelected = { onSettingsChanged(settings.copy(floatingSwipeSideAction = it)) }
                            )
                        }
                    }
                }

                // 7. MULTI-SESSION & GESTURES
                if (isCategoryVisible(SettingsCategoryFilter.SESSIONS) && matchesSearch("Sessions", "Multi-Session", "Gestures", "Touch", "Corner", "Zone", "Mask", "Title")) {
                    SettingsCategoryCard(
                        title = "Multi-Session & Gestures",
                        subtitle = "Session counts, gesture tap counts, and masked titles",
                        icon = Icons.Default.Smartphone,
                        iconBgColor = Color(0xFF3F51B5).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF3F51B5)
                    ) {
                        Text("Active Multi-Session Workspace Count", fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(8.dp))
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf(1, 2, 3).forEachIndexed { index, count ->
                                SegmentedButton(
                                    selected = (settings.enabledSessionsCount == count),
                                    onClick = { onSettingsChanged(settings.copy(enabledSessionsCount = count)) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
                                ) {
                                    Text("$count Sessions")
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        OutlinedTextField(
                            value = settings.sessionMaskTitle,
                            onValueChange = { onSettingsChanged(settings.copy(sessionMaskTitle = it)) },
                            label = { Text("Masked Title for Password-Locked Tabs") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 7. BATTERY & POWER SAVER MANAGEMENT
                if (isCategoryVisible(SettingsCategoryFilter.BATTERY) && matchesSearch("Battery", "Power", "Throttle", "Saver", "Level")) {
                    SettingsCategoryCard(
                        title = "Battery & Power Saver Management",
                        subtitle = "Throttle background WebView refresh tasks and reduce sensor polling when battery is low",
                        icon = Icons.Default.Speed,
                        iconBgColor = Color(0xFFE65100).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFFE65100)
                    ) {
                        // Battery status header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Current Battery Status",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "$currentBatteryLevel%",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (currentBatteryLevel <= settings.batterySaverThresholdPercent) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isBatteryCharging) "(Charging ⚡)" else "(Discharging 🔋)",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                color = if (isLowBatteryThrottled) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (isLowBatteryThrottled) "⚡ Power Saver Active" else "Full Performance",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLowBatteryThrottled) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsToggleRow(
                            title = "Enable Adaptive Battery Saver Mode",
                            description = "Automatically throttles WebView background JS timers and lowers sensor sampling rate when battery drops below threshold",
                            checked = settings.batterySaverEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(batterySaverEnabled = it)) }
                        )

                        if (settings.batterySaverEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Low Battery Activation Threshold", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    text = "${settings.batterySaverThresholdPercent}%",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Slider(
                                value = settings.batterySaverThresholdPercent.toFloat(),
                                onValueChange = { onSettingsChanged(settings.copy(batterySaverThresholdPercent = it.toInt())) },
                                valueRange = 5f..50f,
                                steps = 44
                            )

                            Text(
                                text = "When battery drops to or below ${settings.batterySaverThresholdPercent}%, WebView background JS timers are throttled and sensor polling frequency is reduced from high-rate to normal-rate.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 8. AUTOMATIC IDLE CACHE CLEANUP
                if ((selectedFilter == SettingsCategoryFilter.ALL || selectedFilter == SettingsCategoryFilter.CACHE) && matchesSearch("Cache", "RAM", "Idle", "Purge", "Scrub", "Cleanup")) {
                    SettingsCategoryCard(
                        title = "Automatic Idle Cache Cleanup",
                        subtitle = "Periodically clear secondary WebView non-persistent caches when idle to minimize digital footprint",
                        icon = Icons.Default.DeleteSweep,
                        iconBgColor = Color(0xFFD84315).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFFD84315)
                    ) {
                        // Status Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.6f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Idle Cache Status",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (isBrowserIdle) "Browser Idle (Cleanup Active)" else "Active User Session",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBrowserIdle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                val lastTimeStr = if (lastCacheCleanupTimestamp != null) {
                                    val dateStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                                        .format(java.util.Date(lastCacheCleanupTimestamp))
                                    "Last cleaned at $dateStr ($totalCacheClearedBytes bytes freed)"
                                } else {
                                    "No idle cleanup performed yet"
                                }
                                Text(
                                    text = lastTimeStr,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Button(
                                onClick = onManualCacheCleanup,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                            ) {
                                Text("Clear Now", fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        SettingsToggleRow(
                            title = "Enable Periodic Idle Cache Wipe",
                            description = "When enabled, secondary non-persistent WebView caches, HTTP disk caches, and temporary WebStorage are purged automatically during idle periods",
                            checked = settings.idleCacheCleanupEnabled,
                            onCheckedChange = { onSettingsChanged(settings.copy(idleCacheCleanupEnabled = it)) }
                        )

                        if (settings.idleCacheCleanupEnabled) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val currentMinutes = (settings.idleCacheTimeoutSeconds / 60).coerceIn(1, 60)
                            val formattedTime = if (currentMinutes == 1) "1 minute" else "$currentMinutes minutes"

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Idle Inactivity Timeout", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(
                                    text = formattedTime,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            Slider(
                                value = currentMinutes.toFloat(),
                                onValueChange = { newMinutes ->
                                    val newSeconds = newMinutes.toInt() * 60
                                    onSettingsChanged(settings.copy(idleCacheTimeoutSeconds = newSeconds))
                                },
                                valueRange = 1f..60f,
                                steps = 58
                            )

                            Text(
                                text = "Purges non-persistent WebView caches, WebStorage, and executes session memory purge after $formattedTime of user inactivity to maintain a zero-footprint state.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 9.5 HOME SCREEN WALLPAPER & BACKGROUND
                if ((isCategoryVisible(SettingsCategoryFilter.BRANDING) || isCategoryVisible(SettingsCategoryFilter.APPEARANCE)) &&
                    matchesSearch("Wallpaper", "Background", "Gallery", "URL", "Download", "Image", "Home", "Canvas")
                ) {
                    val coroutineScope = rememberCoroutineScope()
                    var wallpaperUrlInput by remember { mutableStateOf("") }
                    var isDownloadingWallpaper by remember { mutableStateOf(false) }

                    SettingsCategoryCard(
                        title = "Home Screen Wallpaper",
                        subtitle = "Apply a custom background image to the Home screen from gallery or via direct image URL",
                        icon = Icons.Default.Wallpaper,
                        iconBgColor = Color(0xFF00897B).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF00897B)
                    ) {
                        Text("Current Wallpaper Preview", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = "Customize your clean landing home screen with any background photo. URL images are safely downloaded directly into private app storage.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        // Live Wallpaper Preview Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                contentAlignment = Alignment.Center
                            ) {
                                if (settings.homeWallpaperUri.isNotBlank() && File(settings.homeWallpaperUri).exists()) {
                                    coil.compose.AsyncImage(
                                        model = File(settings.homeWallpaperUri),
                                        contentDescription = "Home Wallpaper Preview",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    // Dark dim overlay for readable preview badge
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.35f))
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Text(
                                            text = if (settings.homeWallpaperType == "URL") "URL Downloaded Wallpaper Active" else "Gallery Wallpaper Active",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Wallpaper,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(36.dp)
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Default Theme Background",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Option 1: Choose from Gallery
                        Text("Option 1: Pick from Gallery", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { wallpaperGalleryLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose from Gallery")
                            }

                            if (settings.homeWallpaperUri.isNotBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        runCatching {
                                            context.filesDir.listFiles()?.filter { it.name.startsWith("home_wallpaper_") }?.forEach { it.delete() }
                                        }
                                        onSettingsChanged(
                                            settings.copy(
                                                homeWallpaperUri = "",
                                                homeWallpaperType = "NONE"
                                            )
                                        )
                                        wallpaperStatusMessageState = "Wallpaper removed. Default background restored."
                                    }
                                ) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remove")
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Option 2: Put Image URL & Download into App Storage
                        Text("Option 2: Download Image via URL", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(
                            text = "Provide any web image URL. The app will download it directly into private app storage (not in gallery) and set it as your home wallpaper.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = wallpaperUrlInput,
                            onValueChange = { wallpaperUrlInput = it },
                            label = { Text("Image URL") },
                            placeholder = { Text("https://example.com/wallpaper.jpg") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Default.Link, contentDescription = "URL Link", modifier = Modifier.size(18.dp)) },
                            trailingIcon = {
                                if (wallpaperUrlInput.isNotEmpty()) {
                                    IconButton(onClick = { wallpaperUrlInput = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear URL", modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Button(
                            onClick = {
                                val urlStr = wallpaperUrlInput.trim()
                                if (urlStr.isNotBlank() && (urlStr.startsWith("http://") || urlStr.startsWith("https://"))) {
                                    isDownloadingWallpaper = true
                                    wallpaperStatusMessageState = null
                                    coroutineScope.launch(Dispatchers.IO) {
                                        runCatching {
                                            var activeUrl = URL(urlStr)
                                            var conn = activeUrl.openConnection() as HttpURLConnection
                                            conn.instanceFollowRedirects = true
                                            conn.connectTimeout = 15000
                                            conn.readTimeout = 20000
                                            conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile)")
                                            conn.setRequestProperty("Accept", "image/*,*/*")
                                            conn.doInput = true
                                            conn.connect()

                                            var responseCode = conn.responseCode
                                            var redirectCount = 0
                                            while ((responseCode == HttpURLConnection.HTTP_MOVED_PERM || responseCode == HttpURLConnection.HTTP_MOVED_TEMP || responseCode == HttpURLConnection.HTTP_SEE_OTHER) && redirectCount < 5) {
                                                val loc = conn.getHeaderField("Location") ?: break
                                                activeUrl = URL(loc)
                                                conn = activeUrl.openConnection() as HttpURLConnection
                                                conn.instanceFollowRedirects = true
                                                conn.connectTimeout = 15000
                                                conn.readTimeout = 20000
                                                conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13; Mobile)")
                                                conn.setRequestProperty("Accept", "image/*,*/*")
                                                conn.connect()
                                                responseCode = conn.responseCode
                                                redirectCount++
                                            }

                                            if (responseCode == HttpURLConnection.HTTP_OK) {
                                                context.filesDir.listFiles()?.filter { it.name.startsWith("home_wallpaper_") }?.forEach { it.delete() }
                                                val file = File(context.filesDir, "home_wallpaper_${System.currentTimeMillis()}.jpg")
                                                conn.inputStream.use { input ->
                                                    FileOutputStream(file).use { output ->
                                                        input.copyTo(output)
                                                    }
                                                }
                                                withContext(Dispatchers.Main) {
                                                    isDownloadingWallpaper = false
                                                    onSettingsChanged(
                                                        settings.copy(
                                                            homeWallpaperUri = file.absolutePath,
                                                            homeWallpaperType = "URL"
                                                        )
                                                    )
                                                    wallpaperStatusMessageState = "Wallpaper downloaded to app storage & applied!"
                                                    wallpaperUrlInput = ""
                                                }
                                            } else {
                                                throw Exception("Server returned HTTP status $responseCode")
                                            }
                                        }.onFailure { err ->
                                            withContext(Dispatchers.Main) {
                                                isDownloadingWallpaper = false
                                                wallpaperStatusMessageState = "Download failed: ${err.localizedMessage ?: "Invalid URL or network error"}"
                                            }
                                        }
                                    }
                                } else {
                                    wallpaperStatusMessageState = "Please enter a valid URL starting with http:// or https://"
                                }
                            },
                            enabled = !isDownloadingWallpaper && wallpaperUrlInput.isNotBlank(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isDownloadingWallpaper) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Downloading to App Storage...")
                            } else {
                                Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Download & Apply URL Wallpaper")
                            }
                        }

                        // Status message feedback banner
                        wallpaperStatusMessageState?.let { status ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                color = if (status.startsWith("Download failed") || status.startsWith("Failed") || status.startsWith("Please"))
                                    MaterialTheme.colorScheme.errorContainer
                                else
                                    MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = status,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = if (status.startsWith("Download failed") || status.startsWith("Failed") || status.startsWith("Please"))
                                        MaterialTheme.colorScheme.onErrorContainer
                                    else
                                        MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // 9.8 HOME SCREEN BRANDING & TITLE VISIBILITY
                if ((isCategoryVisible(SettingsCategoryFilter.BRANDING) || isCategoryVisible(SettingsCategoryFilter.APPEARANCE)) &&
                    matchesSearch("Hide", "Branding", "Title", "Name", "Logo", "Home")
                ) {
                    SettingsCategoryCard(
                        title = "Home Screen Title & Logo Display",
                        subtitle = "Control whether the app logo emblem and app title are shown on the home screen landing view",
                        icon = Icons.Default.Visibility,
                        iconBgColor = Color(0xFF6366F1).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF6366F1)
                    ) {
                        SettingsToggleRow(
                            title = "Hide App Logo & Name on Home Screen",
                            description = "Hides branding emblem and title from the main home view for a cleaner appearance",
                            checked = settings.hideHomeScreenBranding,
                            onCheckedChange = { onSettingsChanged(settings.copy(hideHomeScreenBranding = it)) }
                        )
                    }
                }

                // 10. APPEARANCE & CUSTOM THEME BUILDER
                if (isCategoryVisible(SettingsCategoryFilter.APPEARANCE) && matchesSearch("Appearance", "Theme", "Palette", "Color", "Custom", "Hex", "Obsidian", "Cyberpunk", "Emerald", "Amethyst", "Ocean", "Amber")) {
                    SettingsCategoryCard(
                        title = "Appearance & Theme Customization",
                        subtitle = "Select a rich color theme preset or fully tailor custom primary, accent & canvas colors",
                        icon = Icons.Default.Palette,
                        iconBgColor = Color(0xFF7B1FA2).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF7B1FA2)
                    ) {
                        // Quick Switch for Stealth Monochrome Mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "High-Contrast Monochrome Mode",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (settings.themeMode == AppThemeMode.MONOCHROME) "Active: Pure black & white mode" else "Toggle to switch directly to stark high-contrast monochrome",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = (settings.themeMode == AppThemeMode.MONOCHROME),
                                onCheckedChange = { isMonochrome ->
                                    val targetMode = if (isMonochrome) AppThemeMode.MONOCHROME else AppThemeMode.DARK_STEALTH
                                    onSettingsChanged(settings.copy(themeMode = targetMode))
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Color Theme Presets", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                val isSelected = (settings.themeMode == mode)

                                val (primaryHex, accentHex, bgHex) = when (mode) {
                                    AppThemeMode.DARK_STEALTH -> Triple("#00E5FF", "#00E676", "#080C14")
                                    AppThemeMode.CYBERPUNK_NEON -> Triple("#FF007F", "#00F0FF", "#0D0221")
                                    AppThemeMode.EMERALD_VAULT -> Triple("#00E676", "#69F0AE", "#04150C")
                                    AppThemeMode.DEEP_OCEAN -> Triple("#29B6F6", "#00E5FF", "#03101E")
                                    AppThemeMode.AMETHYST_VAULT -> Triple("#D500F9", "#B388FF", "#10051A")
                                    AppThemeMode.WARM_AMBER -> Triple("#FF9100", "#FFD600", "#1A0F02")
                                    AppThemeMode.LIGHT_CLEAN -> Triple("#006689", "#00838F", "#F4F9FC")
                                    AppThemeMode.MONOCHROME -> Triple("#FFFFFF", "#E0E0E0", "#000000")
                                    AppThemeMode.CUSTOM -> Triple(settings.customPrimaryColorHex, settings.customAccentColorHex, settings.customBackgroundColorHex)
                                    AppThemeMode.SYSTEM_AUTO -> Triple("#00E5FF", "#00E676", "#080C14")
                                }

                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSettingsChanged(settings.copy(themeMode = mode)) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSettingsChanged(settings.copy(themeMode = mode)) }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = mode.displayName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = mode.description,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        // Theme Preview Swatches
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(com.example.parseHexColor(bgHex, Color.DarkGray))
                                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(com.example.parseHexColor(primaryHex, Color.Cyan))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clip(CircleShape)
                                                    .background(com.example.parseHexColor(accentHex, Color.Green))
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Fully Customizable Theme Panel (when CUSTOM or expanded)
                        AnimatedVisibility(visible = (settings.themeMode == AppThemeMode.CUSTOM)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Tailor Custom Colors", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary)
                                Text("Select quick preset palettes or enter custom 6-character hex color codes:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                // Quick Preset Color Palette Chips
                                Text("Quick Palette Presets:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val presets = listOf(
                                        Triple("Neon Cyan", "#00E5FF", "#00E676"),
                                        Triple("Emerald", "#00E676", "#69F0AE"),
                                        Triple("Cyber Pink", "#FF007F", "#00F0FF"),
                                        Triple("Amber Gold", "#FF9100", "#FFD600"),
                                        Triple("Electric Violet", "#D500F9", "#B388FF"),
                                        Triple("Ocean Sapphire", "#29B6F6", "#00E5FF")
                                    )
                                    presets.forEach { (name, pri, acc) ->
                                        Surface(
                                            shape = RoundedCornerShape(20.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .clickable {
                                                    onSettingsChanged(
                                                        settings.copy(
                                                            customPrimaryColorHex = pri,
                                                            customAccentColorHex = acc
                                                        )
                                                    )
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(12.dp)
                                                        .clip(CircleShape)
                                                        .background(com.example.parseHexColor(pri, Color.Cyan))
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                // Custom Hex Text Fields
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(com.example.parseHexColor(settings.customPrimaryColorHex, Color.Cyan))
                                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                    )
                                    OutlinedTextField(
                                        value = settings.customPrimaryColorHex,
                                        onValueChange = { onSettingsChanged(settings.copy(customPrimaryColorHex = it)) },
                                        label = { Text("Primary Hex") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(com.example.parseHexColor(settings.customAccentColorHex, Color.Green))
                                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                    )
                                    OutlinedTextField(
                                        value = settings.customAccentColorHex,
                                        onValueChange = { onSettingsChanged(settings.copy(customAccentColorHex = it)) },
                                        label = { Text("Accent Hex") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(com.example.parseHexColor(settings.customBackgroundColorHex, Color.Black))
                                            .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                                    )
                                    OutlinedTextField(
                                        value = settings.customBackgroundColorHex,
                                        onValueChange = { onSettingsChanged(settings.copy(customBackgroundColorHex = it)) },
                                        label = { Text("Background Hex") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Custom Dark Theme Base", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Switch(
                                        checked = settings.customIsDarkContent,
                                        onCheckedChange = { onSettingsChanged(settings.copy(customIsDarkContent = it)) }
                                    )
                                }
                            }
                        }
                    }
                }

                // 11. ABOUT APP & SYSTEM BUILD NUMBER (TAP 7 TIMES TO UNLOCK DEVELOPER OPTIONS)
                if (isCategoryVisible(SettingsCategoryFilter.ABOUT) && matchesSearch("About", "Build", "Version", "Developer", "Architecture", "Aetheryn", "Info", "Specs")) {
                    SettingsCategoryCard(
                        title = "About App & System Build",
                        subtitle = "App manifest details, zero-knowledge RAM architecture, and system build number",
                        icon = Icons.Default.Info,
                        iconBgColor = Color(0xFF455A64).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF455A64)
                    ) {
                        // App Identity Header Card
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = "App Emblem",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (settings.appDisplayName.isNotBlank()) settings.appDisplayName else "Aetheryn Privacy Engine",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Version 2.5.8-stealth (Release Build)",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Zero-Disk RAM Execution • Encrypted DNS • Anti-Forensic",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text("App Architecture & Security Specs", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))

                        val specs = listOf(
                            "RAM-Only Execution" to "Active browsing tabs, cookies, and cache run purely in volatile RAM.",
                            "Anti-Forensic Panic Engine" to "Multi-sensor triggers (Shake, Proximity, Volume Key, 4-Finger Tap) execute instant memory wipes.",
                            "Encrypted DNS & Proxy Pipeline" to "Native DNS-over-HTTPS (Cloudflare / Quad9) and SOCKS5 / HTTP proxy tunneling.",
                            "Isolated Multi-Session Containers" to "Up to 3 completely separated browsing environments with non-overlapping cookie jars.",
                            "Privacy Shield Engine" to "Dynamic canvas fingerprint blinding, script sandboxing, and real-time tracker blocking."
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            specs.forEach { (title, desc) ->
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Text("• ", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Column {
                                        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))

                        // BUILD NUMBER TAP-TO-UNLOCK ITEM
                        Text("Build Identification", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Click / tap the Build Number below 7 times to unlock Developer Options & Advanced Debugging Tools.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (settings.isDeveloperModeUnlocked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                                else MaterialTheme.colorScheme.surfaceContainerHighest
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (settings.isDeveloperModeUnlocked) MaterialTheme.colorScheme.secondary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (settings.isDeveloperModeUnlocked) {
                                        devToastMessage = "Developer Options are already unlocked! Check the Developer Options section below."
                                    } else {
                                        buildTapCount++
                                        val remaining = 7 - buildTapCount
                                        if (buildTapCount >= 7) {
                                            onSettingsChanged(settings.copy(isDeveloperModeUnlocked = true))
                                            buildTapCount = 0
                                            devToastMessage = "🎉 Developer Options Unlocked! Developer mode is now active."
                                        } else if (buildTapCount >= 3) {
                                            devToastMessage = "You are now $remaining ${if (remaining == 1) "step" else "steps"} away from unlocking Developer Options."
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Build Number", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = settings.devBuildNumber,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (settings.isDeveloperModeUnlocked) "🎉 Developer Options Unlocked"
                                        else if (buildTapCount > 0) "Tapped $buildTapCount/7 times (keep tapping)"
                                        else "Tap 7 times to unlock Developer Options",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (settings.isDeveloperModeUnlocked) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.primary
                                    )
                                }

                                Icon(
                                    imageVector = if (settings.isDeveloperModeUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = if (settings.isDeveloperModeUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // 12. DEVELOPER OPTIONS (VISIBLE WHEN UNLOCKED OR FILTER SELECTED)
                if ((isCategoryVisible(SettingsCategoryFilter.DEVELOPER) || activeCategoryDetail == SettingsCategoryFilter.DEVELOPER) && (settings.isDeveloperModeUnlocked || selectedFilter == SettingsCategoryFilter.DEVELOPER || activeCategoryDetail == SettingsCategoryFilter.DEVELOPER) && matchesSearch("Developer", "Dev", "Log", "Latency", "WebRTC", "Canvas", "Heap", "RAM", "Debug")) {
                    SettingsCategoryCard(
                        title = "🛠️ Developer Options",
                        subtitle = "Advanced WebEngine debugging, network simulation, and privacy engine overrides",
                        icon = Icons.Default.Code,
                        iconBgColor = Color(0xFF37474F).copy(alpha = 0.18f),
                        iconTintColor = Color(0xFF37474F)
                    ) {
                        if (!settings.isDeveloperModeUnlocked) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Developer Options are currently locked. Tap the Build Number in the About App section 7 times to unlock.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        } else {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("DEVELOPER MODE UNLOCKED", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                                            Text("Full access to experimental privacy engine parameters", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    TextButton(
                                        onClick = { onSettingsChanged(settings.copy(isDeveloperModeUnlocked = false)) }
                                    ) {
                                        Text("Re-Lock", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Master Toggle to turn off Developer Options
                            SettingsToggleRow(
                                title = "Developer Options Master Switch",
                                description = "Master control switch to enable or disable developer options and advanced hiding/protecting sub-systems",
                                checked = settings.isDeveloperModeUnlocked,
                                onCheckedChange = { if (!it) onSettingsChanged(settings.copy(isDeveloperModeUnlocked = false)) }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Gated Sub-systems (Hiding and Protecting)
                            Text("🔒 Security & Anti-Forensics Settings", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    SecurityAndAntiForensicsContent(settings, onSettingsChanged)
                                }
                            }

                            Text("☢️ Hardware Sensors & Panic Triggers", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    HardwareSensorsAndPanicTriggersContent(
                                        settings = settings,
                                        onSettingsChanged = onSettingsChanged,
                                        onShowDestroyConfirmationDialog = { showDestroyConfirmationDialog = true }
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                            Text("🛠️ Core Developer Debug Options", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                            Spacer(modifier = Modifier.height(8.dp))

                            SettingsToggleRow(
                                title = "Show Developer First-Launch Tip Banner",
                                description = "Displays the developer tip card on the Home Screen landing view",
                                checked = settings.showDeveloperLaunchTip,
                                onCheckedChange = { onSettingsChanged(settings.copy(showDeveloperLaunchTip = it)) }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            SettingsToggleRow(
                                title = "Verbose Privacy & Tracker Console Logging",
                                description = "Logs raw script sandboxing, blocked tracking domains, and DNS-over-HTTPS query metadata to system logcat",
                                checked = settings.devVerbosePrivacyLogs,
                                onCheckedChange = { onSettingsChanged(settings.copy(devVerbosePrivacyLogs = it)) }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text("Simulated Network Pipeline Speed:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(4.dp))
                            val latencies = listOf(
                                "Disabled (Direct Fast)",
                                "Slow 3G Simulation",
                                "Fast 4G Latency",
                                "Tor Mesh Multi-Hop Latency"
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                latencies.forEach { mode ->
                                    FilterChip(
                                        selected = (settings.devSimulatedNetworkLatency == mode),
                                        onClick = { onSettingsChanged(settings.copy(devSimulatedNetworkLatency = mode)) },
                                        label = { Text(mode, fontSize = 11.sp) }
                                    )
                                }
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                            SettingsToggleRow(
                                  title = "Strict WebRTC Local IP Masking",
                                  description = "Forces WebRTC media connections to route through proxy and hide peer local IPs",
                                  checked = settings.devStrictWebRtcBlock,
                                  onCheckedChange = { onSettingsChanged(settings.copy(devStrictWebRtcBlock = it)) }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            SettingsToggleRow(
                                  title = "Inject Canvas & WebGL Noise Blinding",
                                  description = "Adds pseudo-random imperceptible noise to HTML canvas element pixels to defeat browser fingerprinting",
                                  checked = settings.devCanvasFingerprintNoise,
                                  onCheckedChange = { onSettingsChanged(settings.copy(devCanvasFingerprintNoise = it)) }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            SettingsToggleRow(
                                  title = "Disable WebEngine Caching Completely",
                                  description = "Forces LOAD_NO_CACHE on all HTTP resource requests",
                                  checked = settings.devDisableCacheOnFly,
                                  onCheckedChange = { onSettingsChanged(settings.copy(devDisableCacheOnFly = it)) }
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            SettingsToggleRow(
                                  title = "Strict TLS/SSL Certificate Validation",
                                  description = "Abort connection instantly on self-signed or mismatched SSL certificates",
                                  checked = settings.devForceSslValidationStrict,
                                  onCheckedChange = { onSettingsChanged(settings.copy(devForceSslValidationStrict = it)) }
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { onManualCacheCleanup() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Flush RAM Heap & Trigger Garbage Collector")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Floating Pill Search Bar (Samsung One UI Style)
        if (activeCategoryDetail == null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.95f),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

        if (devToastMessage != null) {
            Snackbar(
                modifier = Modifier.padding(16.dp),
                action = {
                    TextButton(onClick = { devToastMessage = null }) {
                        Text("OK")
                    }
                }
            ) {
                Text(devToastMessage!!)
            }
        }
    }

    // Reset Confirmation Dialog
    if (showResetConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmationDialog = false },
            icon = { Icon(Icons.Default.Refresh, contentDescription = null) },
            title = { Text("Reset All Settings?") },
            text = { Text("Are you sure you want to restore all settings and parameters to their default security configurations?") },
            confirmButton = {
                Button(
                    onClick = {
                        onSettingsChanged(SettingsState())
                        showResetConfirmationDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Reset to Defaults")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Nuclear Destroy Mode Confirmation Dialog
    if (showDestroyConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showDestroyConfirmationDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("☢️ CONFIRM NUCLEAR SELF-DESTRUCT?", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold) },
            text = { Text("THIS ACTION IS IRREVERSIBLE!\n\nThis will immediately wipe:\n• All active and background browser tabs\n• All multi-session state\n• All tab PINs and password hashes\n• All web storage, cookies, and cache\n• Reset all app preferences to default zero state.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDestroyConfirmationDialog = false
                        onManualDestroy()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("PERMANENTLY DESTROY EVERYTHING", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDestroyConfirmationDialog = false }) {
                    Text("Cancel / Abort")
                }
            }
        )
    }


}

@Composable
fun SettingsCategoryCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBgColor: Color? = null,
    iconTintColor: Color? = null,
    content: @Composable () -> Unit
) {
    val defaultBg = MaterialTheme.colorScheme.primaryContainer
    val defaultTint = MaterialTheme.colorScheme.primary
    val bg = iconBgColor ?: defaultBg
    val tint = iconTintColor ?: defaultTint

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = bg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            content()
        }
    }
}

@Composable
fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SessionCoordinateConfig(
    sessionNumber: Int,
    corner: SessionCornerZone,
    customX: Float,
    customY: Float,
    onCornerChanged: (SessionCornerZone) -> Unit,
    onCustomXChanged: (Float) -> Unit,
    onCustomYChanged: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Session $sessionNumber Touch Hotspot",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )

            val currentX = if (corner == SessionCornerZone.CUSTOM) customX else corner.defaultX
            val currentY = if (corner == SessionCornerZone.CUSTOM) customY else corner.defaultY
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "X: ${(currentX * 100).toInt()}% | Y: ${(currentY * 100).toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text("Target Touch Region:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        SessionCornerZone.entries.forEach { zone ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (corner == zone),
                        onClick = { onCornerChanged(zone) }
                    )
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (corner == zone),
                    onClick = { onCornerChanged(zone) }
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(zone.displayName, fontSize = 13.sp)
            }
        }

        if (corner == SessionCornerZone.CUSTOM) {
            Spacer(modifier = Modifier.height(8.dp))
            Text("Custom Touch Coordinates:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("X Position: ${(customX * 100).toInt()}%", fontSize = 12.sp, modifier = Modifier.width(110.dp))
                Slider(
                    value = customX,
                    onValueChange = onCustomXChanged,
                    valueRange = 0.05f..0.95f,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Y Position: ${(customY * 100).toInt()}%", fontSize = 12.sp, modifier = Modifier.width(110.dp))
                Slider(
                    value = customY,
                    onValueChange = onCustomYChanged,
                    valueRange = 0.05f..0.95f,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Screen Hotspot Visual Map:",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            val displayX = if (corner == SessionCornerZone.CUSTOM) customX else corner.defaultX
            val displayY = if (corner == SessionCornerZone.CUSTOM) customY else corner.defaultY

            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 110.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            ) {
                Box(
                    modifier = Modifier
                        .align(
                            androidx.compose.ui.BiasAlignment(
                                horizontalBias = (displayX * 2f) - 1f,
                                verticalBias = (displayY * 2f) - 1f
                            )
                        )
                        .size(16.dp)
                        .background(MaterialTheme.colorScheme.error, CircleShape)
                        .border(1.5.dp, Color.White, CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FloatingBallActionSelectorRow(
    label: String,
    selectedAction: FloatingBallAction,
    onActionSelected: (FloatingBallAction) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(2.dp))
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedAction.displayName,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().clickable { expanded = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Select Action")
                    }
                }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.88f)
            ) {
                FloatingBallAction.entries.forEach { action ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(action.displayName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(action.summary, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        },
                        onClick = {
                            onActionSelected(action)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SecurityAndAntiForensicsContent(
    settings: SettingsState,
    onSettingsChanged: (SettingsState) -> Unit
) {
    var showSetAppPasswordDialog by remember { mutableStateOf(false) }
    var showDisableAppPasswordDialog by remember { mutableStateOf(false) }
    var newPasswordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var currentPasswordInput by remember { mutableStateOf("") }
    var dialogError by remember { mutableStateOf<String?>(null) }

    // App Password Protection (WhatsApp Style) Switch
    SettingsToggleRow(
        title = "App Password Protection (PIN / Password)",
        description = "Require PIN/Password on app launch and resume (No biometrics allowed)",
        checked = settings.appPasswordLockEnabled && settings.appPasswordHash.isNotBlank(),
        onCheckedChange = { enable ->
            if (enable) {
                newPasswordInput = ""
                confirmPasswordInput = ""
                dialogError = null
                showSetAppPasswordDialog = true
            } else {
                currentPasswordInput = ""
                dialogError = null
                showDisableAppPasswordDialog = true
            }
        }
    )

    if (settings.appPasswordLockEnabled && settings.appPasswordHash.isNotBlank()) {
        Spacer(modifier = Modifier.height(4.dp))
        Button(
            onClick = {
                newPasswordInput = ""
                confirmPasswordInput = ""
                dialogError = null
                showSetAppPasswordDialog = true
            },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Text("Change App Password / PIN", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Hide Home Screen App Name & Icon Toggle
    SettingsToggleRow(
        title = "Hide App Logo & Name on Home Screen",
        description = "Hides branding emblem and title from the main home view for a cleaner appearance",
        checked = settings.hideHomeScreenBranding,
        onCheckedChange = { onSettingsChanged(settings.copy(hideHomeScreenBranding = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // FLAG_SECURE Switch
    SettingsToggleRow(
        title = "Enforce FLAG_SECURE Window Protection",
        description = "Blocks screenshots, screen recording, and app switcher preview blur",
        checked = settings.enableFlagSecure,
        onCheckedChange = { onSettingsChanged(settings.copy(enableFlagSecure = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Tab Unlock Wipe Checkbox Settings
    SettingsToggleRow(
        title = "Show Tab Unlock Wipe Checkbox",
        description = "Adds an emergency checkbox on secured tab unlock screen to wipe & restart tab on unlock",
        checked = settings.enableUnlockWipeOption,
        onCheckedChange = { onSettingsChanged(settings.copy(enableUnlockWipeOption = it)) }
    )

    if (settings.enableUnlockWipeOption) {
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = settings.unlockWipeCheckboxText,
            onValueChange = { onSettingsChanged(settings.copy(unlockWipeCheckboxText = it)) },
            label = { Text("Unlock Checkbox Content / Text") },
            placeholder = { Text("e.g. Wipe and restart tab on unlock") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Isolated Clipboard Switch
    SettingsToggleRow(
        title = "In-Memory Isolated Clipboard Bridge",
        description = "Bypasses system Android Clipboard Manager to prevent keylogger & malware snoopers",
        checked = settings.isolatedClipboardEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(isolatedClipboardEnabled = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Aetheryn Shield Badge Switch
    SettingsToggleRow(
        title = "Show 'Aetheryn' Privacy Shield Badge in Top Bar",
        description = "Displays live interactive privacy audit pill in top bar",
        checked = settings.showPrivacyShieldBadge,
        onCheckedChange = { onSettingsChanged(settings.copy(showPrivacyShieldBadge = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Quick Panic Button Switch
    SettingsToggleRow(
        title = "Show Emergency Panic Wipe Button in Top Bar",
        description = "One-tap emergency trigger to divert app and purge memory",
        checked = settings.quickPanicButtonTopBar,
        onCheckedChange = { onSettingsChanged(settings.copy(quickPanicButtonTopBar = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Haptic Feedback Switch
    SettingsToggleRow(
        title = "Haptic Feedback on Secure Actions",
        description = "Tactile vibration feedback on PIN keypad entries and panic triggers",
        checked = settings.hapticFeedbackEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(hapticFeedbackEnabled = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Lock Penalty
    Text("Failed Unlock Password Penalty", fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(4.dp))
    LockdownPenalty.entries.forEach { penalty ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = (settings.penaltyOption == penalty),
                    onClick = { onSettingsChanged(settings.copy(penaltyOption = penalty)) }
                )
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = (settings.penaltyOption == penalty),
                onClick = { onSettingsChanged(settings.copy(penaltyOption = penalty)) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(penalty.displayName, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text(penalty.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Max Failed Attempts Segmented Buttons
    Text("Max Allowed Unlock Attempts", fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf(1, 3, 5).forEachIndexed { index, attempts ->
            SegmentedButton(
                selected = (settings.maxUnlockAttempts == attempts),
                onClick = { onSettingsChanged(settings.copy(maxUnlockAttempts = attempts)) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = 3)
            ) {
                Text("$attempts Attempts")
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Auto Clear Clipboard Timeout
    Text("Auto-Clear Isolated Clipboard Buffer", fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf(0 to "Never", 1 to "1 Min", 3 to "3 Mins", 5 to "5 Mins").forEachIndexed { index, (mins, label) ->
            SegmentedButton(
                selected = (settings.autoClearClipboardMinutes == mins),
                onClick = { onSettingsChanged(settings.copy(autoClearClipboardMinutes = mins)) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = 4)
            ) {
                Text(label, fontSize = 11.sp)
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Auto Lock Tab Timeout
    Text("Auto-Lock Inactive Secured Tabs", fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(8.dp))
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf(0 to "Never", 1 to "1 Min", 3 to "3 Mins", 5 to "5 Mins", 15 to "15 Mins").forEachIndexed { index, (mins, label) ->
            SegmentedButton(
                selected = (settings.autoLockTabMinutes == mins),
                onClick = { onSettingsChanged(settings.copy(autoLockTabMinutes = mins)) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = 5)
            ) {
                Text(label, fontSize = 10.sp)
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Custom Tab Mask Title
    Text("Custom Tab Lock Masked Title", fontWeight = FontWeight.SemiBold)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "Disguises tab titles in the tab switcher when locked",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = settings.sessionMaskTitle,
        onValueChange = { onSettingsChanged(settings.copy(sessionMaskTitle = it)) },
        label = { Text("Masked Title String (e.g. Secured Session)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    if (showSetAppPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showSetAppPasswordDialog = false },
            title = { Text(if (settings.appPasswordLockEnabled) "Change App Password" else "Set App Password Lock") },
            text = {
                Column {
                    Text("Enter a PIN or Password for global app access:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newPasswordInput,
                        onValueChange = { newPasswordInput = it; dialogError = null },
                        label = { Text("New Password / PIN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmPasswordInput,
                        onValueChange = { confirmPasswordInput = it; dialogError = null },
                        label = { Text("Confirm Password / PIN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(dialogError.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPasswordInput.isBlank()) {
                            dialogError = "Password cannot be empty"
                        } else if (newPasswordInput != confirmPasswordInput) {
                            dialogError = "Passwords do not match"
                        } else {
                            val hash = com.example.model.BrowserTab.hashPassword(newPasswordInput)
                            onSettingsChanged(settings.copy(appPasswordLockEnabled = true, appPasswordHash = hash))
                            showSetAppPasswordDialog = false
                        }
                    }
                ) {
                    Text("Save Password")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSetAppPasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showDisableAppPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showDisableAppPasswordDialog = false },
            title = { Text("Disable App Password Lock") },
            text = {
                Column {
                    Text("Enter current app password to confirm disabling lock:", fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = currentPasswordInput,
                        onValueChange = { currentPasswordInput = it; dialogError = null },
                        label = { Text("Current Password / PIN") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (dialogError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(dialogError.orEmpty(), color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val inputHash = com.example.model.BrowserTab.hashPassword(currentPasswordInput)
                        if (inputHash == settings.appPasswordHash) {
                            onSettingsChanged(settings.copy(appPasswordLockEnabled = false, appPasswordHash = ""))
                            showDisableAppPasswordDialog = false
                        } else {
                            dialogError = "Incorrect current password"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Disable Lock")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDisableAppPasswordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HardwareSensorsAndPanicTriggersContent(
    settings: SettingsState,
    onSettingsChanged: (SettingsState) -> Unit,
    onShowDestroyConfirmationDialog: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("☢️", fontSize = 20.sp, modifier = Modifier.padding(end = 10.dp))
            Column {
                Text(
                    "Unified Nuclear Self-Destruct Active",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    "All panic triggers instantly execute full nuclear wipe: erases all open tabs, multi-session state, tab passwords, cache, cookies, and resets settings before redirecting.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    Text("Nuclear Panic Trigger Methods", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    Text(
        text = "Enable any combination of physical hardware, gesture, and automated self-destruct triggers below.",
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(modifier = Modifier.height(8.dp))

    SettingsToggleRow(
        title = "1. Accelerometer Rapid Shake",
        description = "Rapidly shaking device triggers nuclear self-destruct",
        checked = settings.shakePanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(shakePanicEnabled = it)) }
    )

    if (settings.shakePanicEnabled) {
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Shake Sensitivity Threshold", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            val label = when {
                settings.shakeSensitivity < 2.0f -> "Gentle Shake"
                settings.shakeSensitivity < 3.0f -> "Medium Shake"
                else -> "Hard Shake"
            }
            Text(label, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Slider(
            value = settings.shakeSensitivity,
            onValueChange = { onSettingsChanged(settings.copy(shakeSensitivity = it)) },
            valueRange = 1.5f..4.5f,
            steps = 6,
            modifier = Modifier.padding(start = 12.dp)
        )
    }

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "2. Proximity Sensor Coverage",
        description = "Covering proximity sensor or placing device screen-down triggers nuclear self-destruct",
        checked = settings.proximityPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(proximityPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "3. Emergency Volume Double-Press",
        description = "Rapid double-press on physical volume buttons triggers nuclear self-destruct",
        checked = settings.hardwareButtonPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(hardwareButtonPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "4. Volume Key Combo Sequence (Up-Down-Up)",
        description = "Pressing Volume Up -> Volume Down -> Volume Up triggers nuclear self-destruct",
        checked = settings.volumeComboPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(volumeComboPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "5. Charger Cable Disconnect / Cord Pull",
        description = "Triggers nuclear self-destruct instantly when charger cable or power cord is pulled out",
        checked = settings.chargerUnplugPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(chargerUnplugPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "6. Headphone Jack / Audio Disconnect",
        description = "Triggers nuclear self-destruct instantly when wired headphones or audio cable is pulled",
        checked = settings.headsetUnplugPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(headsetUnplugPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "7. 4-Finger Screen Slam Tap Gesture",
        description = "Simultaneously slamming/tapping screen with 4 fingers triggers nuclear self-destruct",
        checked = settings.fourFingerTapPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(fourFingerTapPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "8. 3-Finger Downward Swipe Gesture",
        description = "Swiping downward on screen with 3 fingers triggers nuclear self-destruct",
        checked = settings.threeFingerSwipePanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(threeFingerSwipePanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "9. Rapid Device Flip Face-Down",
        description = "Quickly flipping device face-down on table or surface triggers nuclear self-destruct",
        checked = settings.deviceFlipPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(deviceFlipPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "10. Floating Ball ☢️ Badge Quick-Tap",
        description = "Tapping the ☢️ nuclear self-destruct badge on floating ball executes nuclear wipe",
        checked = settings.floatingBallPanicEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(floatingBallPanicEnabled = it)) }
    )

    Spacer(modifier = Modifier.height(6.dp))
    SettingsToggleRow(
        title = "11. Auto-Destroy on 3 Failed PIN Attempts",
        description = "Entering wrong password/PIN 3 times on locked tab auto-executes nuclear self-destruct",
        checked = settings.failedPasswordsDestroyEnabled,
        onCheckedChange = { onSettingsChanged(settings.copy(failedPasswordsDestroyEnabled = it)) }
    )

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    // Nuclear Destroy Mode Manual Trigger Card
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Nuclear Destroy",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Nuclear Self-Destruct Mode",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Directly obliterates every single tab, session, tab PIN password, cookie, cache, and resets all app settings to default.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onShowDestroyConfirmationDialog,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("☢️ EXECUTE DESTROY MODE NOW", fontWeight = FontWeight.Bold)
            }
        }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

    Text("Panic Divert Action", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    Spacer(modifier = Modifier.height(4.dp))
    PanicDivertOption.entries.forEach { option ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectable(
                    selected = (settings.panicDivertOption == option),
                    onClick = { onSettingsChanged(settings.copy(panicDivertOption = option)) }
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = (settings.panicDivertOption == option),
                onClick = { onSettingsChanged(settings.copy(panicDivertOption = option)) }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(option.displayName, fontSize = 14.sp)
        }
    }

    if (settings.panicDivertOption == PanicDivertOption.DECOY_APP) {
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = settings.decoyAppPackage,
            onValueChange = { onSettingsChanged(settings.copy(decoyAppPackage = it)) },
            label = { Text("Decoy App Package Name (e.g. com.android.calculator2)") },
            modifier = Modifier.fillMaxWidth()
        )
    } else if (settings.panicDivertOption == PanicDivertOption.DECOY_URL) {
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = settings.decoyUrl,
            onValueChange = { onSettingsChanged(settings.copy(decoyUrl = it)) },
            label = { Text("Decoy Neutral Webpage URL") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun OneUIGroupCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.95f)
        )
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            content()
        }
    }
}

@Composable
private fun OneUIRowItem(
    title: String,
    subtitle: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconBgColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = iconBgColor,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(20.dp)
        )
    }
}

