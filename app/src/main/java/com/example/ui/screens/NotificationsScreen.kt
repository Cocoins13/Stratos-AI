package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CheatCode
import com.example.model.CodeExpirationStatus
import com.example.model.GameInfo
import com.example.notifications.NotificationsHelper
import com.example.ui.AlertKind
import com.example.ui.NotificationAlertItem
import com.example.ui.components.ExpirationBadge
import com.example.ui.components.NewCodeBadge
import com.example.ui.components.PlatformTagBadge
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ActiveEmeraldBright
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBg
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCodeSlot
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated
import com.example.ui.theme.WarningAmber

@Composable
fun NotificationsScreen(
    allGames: List<GameInfo>,
    followedGameIds: Set<String>,
    notificationItems: List<NotificationAlertItem>,
    unreadNotificationIds: Set<String>,
    systemAlertsEnabled: Boolean,
    nowMillis: Long,
    onToggleFollowGame: (String) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onSetSystemAlertsEnabled: (Boolean) -> Unit,
    onCopyCode: (CheatCode) -> Unit,
    onGameClick: (String) -> Unit,
    onExploreGamesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var permissionDeniedNote by remember { mutableStateOf(false) }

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

    val unreadCount = unreadNotificationIds.size

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .testTag("notifications_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(TabActiveLavender, NeonPurple),
                                    ),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = VaultBg,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.notifications_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Nouveaux codes & alertes d'expiration",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }

                    if (unreadCount > 0) {
                        TextButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mark_all_read_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DoneAll,
                                contentDescription = null,
                                tint = TabActiveLavender,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.mark_all_read),
                                style = MaterialTheme.typography.labelLarge,
                                color = TabActiveLavender,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Quick Followed Games Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Jeux suivis (${followedGameIds.size}/${allGames.size})",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                        )
                        if (unreadCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = TabActiveLavender.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, TabActiveLavender.copy(alpha = 0.65f)),
                            ) {
                                Text(
                                    text = if (unreadCount == 1) "1 non lue" else "$unreadCount non lues",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TabActiveLavender,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.testTag("notifications_follow_games_row"),
                    ) {
                        items(allGames, key = { it.id }) { game ->
                            val isFollowed = game.id in followedGameIds
                            val chipBg by animateColorAsState(
                                targetValue = if (isFollowed) TabActiveLavender.copy(alpha = 0.16f) else VaultSurface,
                                label = "follow_chip_bg",
                            )
                            val chipBorder by animateColorAsState(
                                targetValue = if (isFollowed) TabActiveLavender else VaultBorder,
                                label = "follow_chip_border",
                            )
                            val chipTint by animateColorAsState(
                                targetValue = if (isFollowed) TabActiveLavender else TextSecondary,
                                label = "follow_chip_tint",
                            )

                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(role = Role.Checkbox) { onToggleFollowGame(game.id) }
                                    .testTag("notif_follow_chip_${game.id}"),
                                shape = RoundedCornerShape(999.dp),
                                color = chipBg,
                                border = BorderStroke(if (isFollowed) 1.3.dp else 1.dp, chipBorder),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isFollowed) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                                        contentDescription = null,
                                        tint = chipTint,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = game.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isFollowed) FontWeight.Bold else FontWeight.Medium,
                                        color = chipTint,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // System Notifications Toggle Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VaultSurface,
                    border = BorderStroke(1.dp, VaultBorder),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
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
                                modifier = Modifier.testTag("system_alerts_switch"),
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

            // Notifications Feed or Empty State
            if (notificationItems.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(22.dp),
                        color = VaultSurface,
                        border = BorderStroke(1.dp, VaultBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsOff,
                                contentDescription = null,
                                tint = TabActiveLavender,
                                modifier = Modifier.size(38.dp),
                            )
                            Text(
                                text = stringResource(R.string.empty_notifications_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.empty_notifications_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onExploreGamesClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonPurple,
                                    contentColor = TextPrimary,
                                ),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.explore_games),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            } else {
                items(
                    items = notificationItems,
                    key = { "notif_${it.id}" },
                ) { item ->
                    val isUnread = item.id in unreadNotificationIds
                    NotificationAlertCard(
                        item = item,
                        isUnread = isUnread,
                        nowMillis = nowMillis,
                        onOpenGame = {
                            onMarkNotificationRead(item.id)
                            onGameClick(item.game.id)
                        },
                        onCopyCode = {
                            onMarkNotificationRead(item.id)
                            onCopyCode(item.cheat)
                        },
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun NotificationAlertCard(
    item: NotificationAlertItem,
    isUnread: Boolean,
    nowMillis: Long,
    onOpenGame: () -> Unit,
    onCopyCode: () -> Unit,
) {
    var justCopied by remember(item.id) { mutableStateOf(false) }
    var showExpiredDialog by remember(item.id) { mutableStateOf(false) }

    val isExpired = item.kind == AlertKind.EXPIRED
    val isExpiringSoon = item.kind == AlertKind.EXPIRING_SOON
    val expirationLabel = item.cheat.formatExpirationLabel(nowMillis)

    val attemptCopy: () -> Unit = {
        if (isExpired) {
            showExpiredDialog = true
        } else {
            justCopied = true
            onCopyCode()
        }
    }

    val borderColor = when {
        isExpired -> FavoriteRose.copy(alpha = if (isUnread) 0.9f else 0.55f)
        isExpiringSoon -> WarningAmber.copy(alpha = if (isUnread) 0.9f else 0.55f)
        isUnread -> TabActiveLavender.copy(alpha = 0.85f)
        else -> VaultBorder
    }

    val accentColor = when (item.kind) {
        AlertKind.EXPIRED -> FavoriteRose
        AlertKind.EXPIRING_SOON -> WarningAmber
        AlertKind.NEW_CODE -> TabActiveLavender
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenGame)
            .testTag("notification_card_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        color = VaultSurface,
        border = BorderStroke(
            width = if (isUnread || isExpired) 1.4.dp else 1.dp,
            color = borderColor,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (isUnread) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(accentColor),
                        )
                    }
                    Text(
                        text = item.game.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    when (item.kind) {
                        AlertKind.NEW_CODE -> NewCodeBadge()
                        AlertKind.EXPIRING_SOON -> ExpirationBadge(
                            status = CodeExpirationStatus.EXPIRING_SOON,
                            label = expirationLabel ?: stringResource(R.string.expiring_soon_badge),
                        )
                        AlertKind.EXPIRED -> ExpirationBadge(
                            status = CodeExpirationStatus.EXPIRED,
                            label = stringResource(R.string.expired_badge),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                PlatformTagBadge(label = item.cheat.platform.label)
            }

            Text(
                text = item.cheat.effectName,
                style = MaterialTheme.typography.titleMedium,
                color = if (isExpired) TextSecondary else TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(VaultCodeSlot)
                    .clickable(role = Role.Button, onClick = attemptCopy)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .alpha(if (isExpired) 0.72f else 1f),
            ) {
                Text(
                    text = item.cheat.code,
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (item.cheat.code.length > 22) 14.sp else 17.sp,
                    textDecoration = if (isExpired) TextDecoration.LineThrough else TextDecoration.None,
                    color = when {
                        justCopied -> ActiveEmeraldBright
                        isExpired -> FavoriteRose
                        else -> NeonBlue
                    },
                )
            }

            if (isExpired) {
                Text(
                    text = stringResource(R.string.expired_code_warning),
                    style = MaterialTheme.typography.bodySmall,
                    color = FavoriteRose,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                when (item.kind) {
                                    AlertKind.EXPIRED -> FavoriteRose
                                    AlertKind.EXPIRING_SOON -> WarningAmber
                                    AlertKind.NEW_CODE -> ActiveEmeraldBright
                                },
                            ),
                    )
                    Text(
                        text = item.cheat.category,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                    )
                }
                Button(
                    onClick = attemptCopy,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            justCopied -> ActiveEmerald
                            isExpired -> VaultSurfaceElevated
                            else -> NeonPurple
                        },
                        contentColor = when {
                            justCopied -> Color(0xFF031A12)
                            isExpired -> TextSecondary
                            else -> TextPrimary
                        },
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(
                        imageVector = when {
                            justCopied -> Icons.Filled.Check
                            isExpired -> Icons.Filled.WarningAmber
                            else -> Icons.Filled.ContentCopy
                        },
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(if (justCopied) R.string.copied_feedback else R.string.copy_code),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showExpiredDialog) {
        AlertDialog(
            onDismissRequest = { showExpiredDialog = false },
            containerColor = VaultSurface,
            shape = RoundedCornerShape(22.dp),
            icon = {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = FavoriteRose,
                    modifier = Modifier.size(28.dp),
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.expired_code_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
            },
            text = {
                Text(
                    text = "${item.cheat.effectName} (${item.cheat.code})\n\n${stringResource(R.string.expired_code_dialog_body)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExpiredDialog = false
                        justCopied = true
                        onCopyCode()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FavoriteRose,
                        contentColor = TextPrimary,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.copy_anyway),
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExpiredDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(
                        text = stringResource(R.string.close_action),
                        color = TextSecondary,
                    )
                }
            },
        )
    }
}
