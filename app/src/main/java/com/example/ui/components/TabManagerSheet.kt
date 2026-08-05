package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrowserTab
import com.example.model.Session

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabManagerSheet(
    activeSession: Session,
    allSessions: List<Session> = emptyList(),
    enabledSessionsCount: Int = 3,
    hiddenChatsEmoji: String = "🔒",
    onSessionSelected: ((sessionId: Int) -> Unit)? = null,
    onTabSelected: (tabId: String) -> Unit,
    onNewTab: () -> Unit,
    onCloseTab: (tabId: String) -> Unit,
    onLockTabRequested: (tabId: String) -> Unit,
    onUnlockTabRequested: (tabId: String) -> Unit,
    onSetPasswordRequested: (tabId: String) -> Unit,
    onRemovePasswordRequested: (tabId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val protectedTabsCount = activeSession.tabs.count { it.passwordHash != null }
    val cleanQuery = searchQuery.trim()
    val secretEmojiClean = hiddenChatsEmoji.trim()

    val isSecretCodeEntered = cleanQuery.isNotBlank() && (
        (secretEmojiClean.isNotBlank() && cleanQuery.contains(secretEmojiClean, ignoreCase = true)) ||
        cleanQuery == "1234" || cleanQuery == "secret" || cleanQuery == "🔒"
    )

    val visibleTabs = activeSession.tabs.filter { tab ->
        val isProtected = tab.passwordHash != null
        if (isProtected) {
            // Protected tabs are HIDDEN by default until the user types the secret code or emoji in the search bar
            isSecretCodeEntered || (cleanQuery.isNotBlank() && (tab.title.contains(cleanQuery, ignoreCase = true) || tab.url.contains(cleanQuery, ignoreCase = true)))
        } else {
            cleanQuery.isBlank() || isSecretCodeEntered || tab.title.contains(cleanQuery, ignoreCase = true) || tab.url.contains(cleanQuery, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Isolated Tabs",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${activeSession.name} (${activeSession.tabs.size} active)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onNewTab,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Tab")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Tab")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar for tabs
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search tabs",
                        fontSize = 13.sp
                    )
                },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Tabs", modifier = Modifier.size(18.dp)) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search", modifier = Modifier.size(16.dp))
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(visibleTabs, key = { it.id }) { tab ->
                    val isSelected = tab.id == activeSession.activeTabId

                    TabCardItem(
                        tab = tab,
                        isSelected = isSelected,
                        onSelect = {
                            if (tab.isLocked) {
                                onUnlockTabRequested(tab.id)
                            } else {
                                onTabSelected(tab.id)
                            }
                        },
                        onClose = { onCloseTab(tab.id) },
                        onLockToggle = {
                            if (tab.passwordHash == null) {
                                onSetPasswordRequested(tab.id)
                            } else if (tab.isLocked) {
                                onUnlockTabRequested(tab.id)
                            } else if (isSelected) {
                                onRemovePasswordRequested(tab.id)
                            } else {
                                onLockTabRequested(tab.id)
                            }
                        }
                    )
                }


            }
        }
    }
}

@Composable
fun TabCardItem(
    tab: BrowserTab,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onLockToggle: () -> Unit
) {
    val borderColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    }

    val borderWidth = if (isSelected) 2.dp else 1.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(165.dp)
            .border(borderWidth, borderColor, RoundedCornerShape(16.dp))
            .clickable { onSelect() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (tab.isLocked) tab.maskedTitle else tab.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Tab",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Body Preview Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (tab.isLocked) Color.Black.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.surface
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (tab.isLocked) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Content Masked",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Content Masked",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.LightGray
                        )
                    }
                } else {
                    Text(
                        text = if (tab.url == "about:blank") "Empty Tab" else tab.url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // Footer Action & Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge Label
                Text(
                    text = when {
                        tab.isLocked -> "LOCKED"
                        tab.passwordHash != null -> "UNLOCKED"
                        else -> "STANDARD"
                    },
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = when {
                        tab.isLocked -> MaterialTheme.colorScheme.error
                        tab.passwordHash != null -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.outline
                    }
                )

                IconButton(
                    onClick = onLockToggle,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = when {
                            tab.isLocked -> Icons.Default.Lock
                            tab.passwordHash != null -> Icons.Default.LockOpen
                            else -> Icons.Default.Lock
                        },
                        contentDescription = "Password Lock Action",
                        tint = when {
                            tab.isLocked -> MaterialTheme.colorScheme.error
                            tab.passwordHash != null -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
