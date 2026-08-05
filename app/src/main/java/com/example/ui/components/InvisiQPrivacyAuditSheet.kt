package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrowserTab
import com.example.model.Session
import com.example.model.SettingsState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InvisiQPrivacyAuditSheet(
    activeSession: Session,
    activeTab: BrowserTab?,
    settings: SettingsState,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onLockTabManually: (String) -> Unit,
    onSetTabPin: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onPurgeMemory: () -> Unit,
    onSettingsChanged: (SettingsState) -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = "InvisiQ Shield",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aetheryn Isolation Audit",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Real-time Zero-Footprint Security Matrix",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF1B5E20)
                ) {
                    Text(
                        text = "100% ISOLATED",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Active Tab Status Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CURRENT TAB AUDIT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (activeTab != null) {
                        Text(
                            text = if (activeTab.title.isBlank()) "Clean Landing Page" else activeTab.title,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (activeTab.url == "about:blank") "about:blank (Local Zero Memory)" else activeTab.url,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isPinSet = !activeTab.passwordHash.isNull_or_blank()
                            if (isPinSet) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (activeTab.isLocked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = if (activeTab.isLocked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (activeTab.isLocked) "Locked in Room DB" else "PIN Protected (Unlocked)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "No PIN Lock Set",
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        Text("No active tab open.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Zero-Footprint Security Metrics Matrix
            Text(
                text = "PRIVACY ENFORCEMENT TOGGLES",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.outline,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AuditItemRow(
                    icon = Icons.Default.Shield,
                    title = "Tracker & Analytics Blocker",
                    statusText = if (settings.blockTrackersEnabled) "Blocked" else "Disabled",
                    description = "Blocks doubleclick, analytics, facebook scripts, & behavioral trackers.",
                    isActive = settings.blockTrackersEnabled,
                    onToggle = { onSettingsChanged(settings.copy(blockTrackersEnabled = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.VisibilityOff,
                    title = "Anti-Screenshot Guard (FLAG_SECURE)",
                    statusText = if (settings.enableFlagSecure) "Enforced" else "Disabled",
                    description = "Prevents window capture, screen recording, and task switcher previews.",
                    isActive = settings.enableFlagSecure,
                    onToggle = { onSettingsChanged(settings.copy(enableFlagSecure = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.Cookie,
                    title = "Cookie & Storage Isolation",
                    statusText = if (settings.blockCookies) "Blocked & Purged" else "Accepted",
                    description = "Persistent web storage, WebSQL, and 3rd-party cookies are blocked and auto-flushed.",
                    isActive = settings.blockCookies,
                    onToggle = { onSettingsChanged(settings.copy(blockCookies = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.Security,
                    title = "Do Not Track (DNT) & Sec-GPC",
                    statusText = if (settings.doNotTrackEnabled) "Active Headers" else "Disabled",
                    description = "Injects DNT=1 and Sec-GPC=1 headers on every outbound HTTP request.",
                    isActive = settings.doNotTrackEnabled,
                    onToggle = { onSettingsChanged(settings.copy(doNotTrackEnabled = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.Public,
                    title = "HTTPS-Only Connection Upgrade",
                    statusText = if (settings.httpsOnlyEnabled) "Enforced HTTPS" else "Disabled",
                    description = "Automatically upgrades unencrypted http:// requests to secure https://.",
                    isActive = settings.httpsOnlyEnabled,
                    onToggle = { onSettingsChanged(settings.copy(httpsOnlyEnabled = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.Assignment,
                    title = "In-Memory Isolated Clipboard",
                    statusText = if (settings.isolatedClipboardEnabled) "Sandboxed Buffer" else "Disabled",
                    description = "Bypasses system Android Clipboard Manager to prevent keylogger & malware snoopers.",
                    isActive = settings.isolatedClipboardEnabled,
                    onToggle = { onSettingsChanged(settings.copy(isolatedClipboardEnabled = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.Policy,
                    title = "Block Popups & Redirect Windows",
                    statusText = if (settings.blockPopups) "Popups Blocked" else "Allowed",
                    description = "Prevents web pages from spawning unexpected popup windows or tabs.",
                    isActive = settings.blockPopups,
                    onToggle = { onSettingsChanged(settings.copy(blockPopups = it)) }
                )

                AuditItemRow(
                    icon = Icons.Default.Rule,
                    title = "DNS-over-HTTPS (DoH) Encryption",
                    statusText = if (settings.enableDoH) "Encrypted DNS" else "System DNS",
                    description = "Encrypts domain resolution requests using DoH Cloudflare/Google/Quad9 resolvers.",
                    isActive = settings.enableDoH,
                    onToggle = { onSettingsChanged(settings.copy(enableDoH = it)) }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (activeTab != null) {
                    val isPinSet = !activeTab.passwordHash.isNull_or_blank()
                    if (isPinSet) {
                        Button(
                            onClick = {
                                onLockTabManually(activeTab.id)
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lock Tab", fontSize = 13.sp)
                        }
                    } else {
                        OutlinedButton(
                            onClick = {
                                onSetTabPin(activeTab.id)
                                onDismiss()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Set Tab PIN", fontSize = 13.sp)
                        }
                    }
                }

                Button(
                    onClick = {
                        onPurgeMemory()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Purge Memory", fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    onOpenSettings()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Configure Privacy Settings")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun String?.isNull_or_blank(): Boolean {
    return this == null || this.isBlank()
}

@Composable
private fun AuditItemRow(
    icon: ImageVector,
    title: String,
    statusText: String,
    description: String,
    isActive: Boolean,
    onToggle: ((Boolean) -> Unit)? = null
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) MaterialTheme.colorScheme.primary else Color.Gray,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = statusText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (onToggle != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = isActive,
                    onCheckedChange = onToggle,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }
        }
    }
}
