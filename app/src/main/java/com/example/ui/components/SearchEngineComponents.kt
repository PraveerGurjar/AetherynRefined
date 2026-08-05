package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NavigateNext
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import com.example.model.AddressBarPosition
import com.example.model.SearchEngine
import com.example.model.SettingsState

/**
 * Visual color and icon mapping for privacy search engines.
 */
val SearchEngine.badgeColor: Color
    get() = when (this) {
        SearchEngine.DUCKDUCKGO -> Color(0xFFDE5833) // DDG Orange
        SearchEngine.SEARX -> Color(0xFF00A896)      // SearX Teal
        SearchEngine.BRAVE -> Color(0xFFFB542B)      // Brave Red-Orange
        SearchEngine.STARTPAGE -> Color(0xFF655091)  // Startpage Violet
        SearchEngine.GOOGLE -> Color(0xFF4285F4)     // Google Blue
        SearchEngine.CUSTOM -> Color(0xFF8E24AA)     // Custom Purple
    }

val SearchEngine.badgeShortLabel: String
    get() = when (this) {
        SearchEngine.DUCKDUCKGO -> "DDG"
        SearchEngine.SEARX -> "SX"
        SearchEngine.BRAVE -> "BR"
        SearchEngine.STARTPAGE -> "SP"
        SearchEngine.GOOGLE -> "G"
        SearchEngine.CUSTOM -> "C"
    }

@Composable
fun SearchEngineLogoIcon(
    engine: SearchEngine,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    onClick: (() -> Unit)? = null
) {
    val clickableModifier = if (onClick != null) {
        modifier
            .clip(CircleShape)
            .clickable { onClick() }
    } else {
        modifier
    }

    Surface(
        shape = CircleShape,
        color = engine.badgeColor,
        shadowElevation = 2.dp,
        modifier = clickableModifier.size(size)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(2.dp)
        ) {
            Text(
                text = engine.badgeShortLabel,
                color = Color.White,
                fontSize = if (size < 26.dp) 9.sp else 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Dropdown Menu for quickly switching search engine provider.
 */
@Composable
fun QuickSearchEngineMenu(
    expanded: Boolean,
    currentEngine: SearchEngine,
    onEngineSelected: (SearchEngine) -> Unit,
    onDismissRequest: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = Modifier.width(240.dp)
    ) {
        Text(
            text = "Switch Search Engine",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        SearchEngine.entries.forEach { engine ->
            val isSelected = (engine == currentEngine)
            DropdownMenuItem(
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SearchEngineLogoIcon(engine = engine, size = 24.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = engine.displayName,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                onClick = {
                    onEngineSelected(engine)
                    onDismissRequest()
                }
            )
        }
    }
}

/**
 * Bottom Sheet for customizing top bar items and layout.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopBarCustomizationSheet(
    settings: SettingsState,
    onSettingsChanged: (SettingsState) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Top Bar Customization",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                ) {
                    Text(
                        text = "Toolbar Layout",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Toggle top bar controls to customize your browsing workspace.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Search Bar Position Selector
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Search Bar Position (Home & Web)", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(
                    "Choose whether the search bar appears at the top or bottom of the screen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    AddressBarPosition.entries.forEachIndexed { index, pos ->
                        SegmentedButton(
                            selected = (settings.addressBarPosition == pos),
                            onClick = { onSettingsChanged(settings.copy(addressBarPosition = pos)) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = AddressBarPosition.entries.size)
                        ) {
                            Text(if (pos == AddressBarPosition.TOP) "Top Search Bar" else "Bottom Search Bar", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Buttons Toggle
            TopBarToggleRow(
                title = "Navigation Buttons (Back / Forward)",
                subtitle = "Show page history back & forward arrows in top bar",
                icon = Icons.Default.NavigateNext,
                checked = settings.showTopBarNavButtons,
                onCheckedChange = { onSettingsChanged(settings.copy(showTopBarNavButtons = it)) }
            )

            // Search Engine Switcher Toggle
            TopBarToggleRow(
                title = "Search Engine Switcher Icon",
                subtitle = "Quick icon next to search bar to switch DuckDuckGo, Brave, Google, etc.",
                icon = Icons.Default.Search,
                checked = settings.showTopBarSearchEngineSwitcher,
                onCheckedChange = { onSettingsChanged(settings.copy(showTopBarSearchEngineSwitcher = it)) }
            )

            // Tab Manager Counter Toggle
            TopBarToggleRow(
                title = "Tab Manager Counter Badge",
                subtitle = "Show active tab count badge icon in top bar",
                icon = Icons.Default.Tab,
                checked = settings.showTopBarTabManager,
                onCheckedChange = { onSettingsChanged(settings.copy(showTopBarTabManager = it)) }
            )

            // Vault Scratchpad Note Toggle
            TopBarToggleRow(
                title = "Vault Scratchpad Note Button",
                subtitle = "Quick access button for isolated scratchpad note",
                icon = Icons.Default.Edit,
                checked = settings.showTopBarScratchpad,
                onCheckedChange = { onSettingsChanged(settings.copy(showTopBarScratchpad = it)) }
            )

            // Hide Home Screen Logo & Name Toggle
            TopBarToggleRow(
                title = "Hide Home Screen Logo & App Name",
                subtitle = "Removes branding emblem and app title from the home screen landing view",
                icon = Icons.Default.VisibilityOff,
                checked = settings.hideHomeScreenBranding,
                onCheckedChange = { onSettingsChanged(settings.copy(hideHomeScreenBranding = it)) }
            )

            // Quick Panic Wipe Button Toggle
            TopBarToggleRow(
                title = "Quick Panic Wipe Button",
                subtitle = "One-tap emergency panic button in top bar",
                icon = Icons.Default.Warning,
                checked = settings.quickPanicButtonTopBar,
                onCheckedChange = { onSettingsChanged(settings.copy(quickPanicButtonTopBar = it)) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun TopBarToggleRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
