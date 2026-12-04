package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.notifications.NotificationsHelper
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ActiveEmeraldBright
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBg
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultSurface

@Composable
fun SettingsScreen(
    favoritesCount: Int,
    customCodesCount: Int,
    followedGamesCount: Int,
    systemAlertsEnabled: Boolean,
    onSetSystemAlertsEnabled: (Boolean) -> Unit,
    onCopyLocalBackup: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var permissionDeniedNote by remember { mutableStateOf(false) }
    var showFutureSyncDialog by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onSetSystemAlertsEnabled(true)
        } else {
            permissionDeniedNote = true
            onSetSystemAlertsEnabled(false)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("settings_screen_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = TextPrimary,
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.settings_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                        )
                        Text(
                            text = stringResource(R.string.settings_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Local Storage Status Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.65f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = null,
                                tint = ActiveEmeraldBright,
                                modifier = Modifier.size(22.dp),
                            )
                            Column {
                                Text(
                                    text = "Sauvegarde locale active",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Accès 100 % libre sans compte ni connexion",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ActiveEmeraldBright,
                                )
                            }
                        }

                        Text(
                            text = "Tous vos favoris ($favoritesCount), jeux suivis ($followedGamesCount) et codes ajoutés ($customCodesCount) sont enregistrés localement sur cet appareil.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                        )

                        OutlinedButton(
                            onClick = onCopyLocalBackup,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("export_backup_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                tint = NeonBlue,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Copier la sauvegarde locale",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonBlue,
                            )
                        }
                    }
                }
            }

            // System Notifications Preference
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.65f)),
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = TabActiveLavender,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.system_alerts_title),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = stringResource(R.string.system_alerts_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = systemAlertsEnabled,
                                onCheckedChange = { wantEnabled ->
                                    if (!wantEnabled) {
                                        permissionDeniedNote = false
                                        onSetSystemAlertsEnabled(false)
                                    } else if (
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !NotificationsHelper.hasSystemNotificationPermission(context)
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        permissionDeniedNote = false
                                        onSetSystemAlertsEnabled(true)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = VaultBg,
                                    checkedTrackColor = TabActiveLavender,
                                    uncheckedThumbColor = TextSecondary,
                                    uncheckedTrackColor = VaultBg,
                                ),
                                modifier = Modifier.testTag("settings_system_alerts_switch"),
                            )
                        }

                        if (permissionDeniedNote) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.notifications_permission_denied),
                                style = MaterialTheme.typography.bodySmall,
                                color = FavoriteRose,
                            )
                        }
                    }
                }
            }

            // Discreet optional future sync button
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "Optionnel • Synchronisation multi-appareils",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                    TextButton(
                        onClick = { showFutureSyncDialog = true },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("future_sync_login_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.future_sync_button),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextSecondary,
                        )
                    }
                }
            }
        }
    }

    if (showFutureSyncDialog) {
        AlertDialog(
            onDismissRequest = { showFutureSyncDialog = false },
            containerColor = VaultSurface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Synchronisation cloud bientôt disponible",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "Vos favoris et codes ajoutés sont déjà sauvegardés localement sur votre appareil sans aucune inscription.\n\nLa connexion facultative pour synchroniser vos données entre appareils arrivera prochainement. En attendant, vous pouvez copier une sauvegarde locale JSON à tout moment.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFutureSyncDialog = false
                        onCopyLocalBackup()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ActiveEmerald,
                        contentColor = VaultBg,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Copier la sauvegarde", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showFutureSyncDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text("Fermer", color = TextSecondary)
                }
            },
        )
    }
}
