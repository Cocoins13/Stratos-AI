package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CheatCode
import com.example.model.CodeExpirationStatus
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ActiveEmeraldBright
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultCodeSlot
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.VaultSurfaceElevated
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBg
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheatCodeCard(
    cheat: CheatCode,
    isFavorite: Boolean,
    onCopyCode: (CheatCode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier,
    nowMillis: Long = System.currentTimeMillis(),
    gameBadgeTitle: String? = null,
    onGameBadgeClick: (() -> Unit)? = null,
    onDeleteCustomCode: ((String) -> Unit)? = null,
) {
    var justCopied by remember(cheat.id) { mutableStateOf(false) }
    var showExpiredConfirmDialog by remember(cheat.id) { mutableStateOf(false) }

    val expirationStatus = cheat.expirationStatus(nowMillis)
    val expirationLabel = cheat.formatExpirationLabel(nowMillis)
    val isExpired = expirationStatus == CodeExpirationStatus.EXPIRED
    val isExpiringSoon = expirationStatus == CodeExpirationStatus.EXPIRING_SOON

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1500)
            justCopied = false
        }
    }

    val attemptCopy: () -> Unit = {
        if (isExpired) {
            showExpiredConfirmDialog = true
        } else {
            justCopied = true
            onCopyCode(cheat)
        }
    }

    val heartScale by animateFloatAsState(
        targetValue = if (isFavorite) 1.15f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "favorite_scale",
    )

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            justCopied -> ActiveEmerald
            isExpired -> FavoriteRose.copy(alpha = 0.7f)
            isExpiringSoon -> WarningAmber.copy(alpha = 0.65f)
            else -> VaultBorder.copy(alpha = 0.6f)
        },
        label = "card_border",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cheat_card_${cheat.id}"),
        shape = RoundedCornerShape(20.dp),
        color = VaultSurface,
        border = BorderStroke(1.dp, cardBorderColor),
        tonalElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
        ) {
            // Top row: optional game label + Effect title + actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (gameBadgeTitle != null) {
                        Text(
                            text = gameBadgeTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TabActiveLavender,
                            modifier = if (onGameBadgeClick != null) {
                                Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onGameBadgeClick() }
                                    .padding(vertical = 2.dp)
                            } else {
                                Modifier.padding(vertical = 2.dp)
                            },
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }

                    Text(
                        text = cheat.effectName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isExpired) TextSecondary else TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    FlowRow(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isExpired -> FavoriteRose
                                        isExpiringSoon -> WarningAmber
                                        else -> ActiveEmeraldBright
                                    },
                                ),
                        )
                        Text(
                            text = "${cheat.platform.label} • ${cheat.category}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.CenterVertically),
                        )
                        if (cheat.isNew && !isExpired) {
                            Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                                NewCodeBadge()
                            }
                        }
                        if (cheat.isCustom) {
                            Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                                CustomCodeBadge()
                            }
                        }
                        if (expirationLabel != null && (isExpired || isExpiringSoon || expirationStatus == CodeExpirationStatus.VALID)) {
                            Box(modifier = Modifier.align(Alignment.CenterVertically)) {
                                ExpirationBadge(
                                    status = expirationStatus,
                                    label = expirationLabel,
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (cheat.isCustom && onDeleteCustomCode != null) {
                        IconButton(
                            onClick = { onDeleteCustomCode(cheat.id) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_custom_button_${cheat.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.delete_custom_code),
                                tint = TextMuted,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }

                    IconButton(
                        onClick = { onToggleFavorite(cheat.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .scale(heartScale)
                            .testTag("favorite_button_${cheat.id}"),
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.favorite_remove else R.string.favorite_add
                            ),
                            tint = if (isFavorite) FavoriteRose else TextMuted,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tap-anywhere code vault slot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(VaultCodeSlot)
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = when {
                                justCopied -> listOf(ActiveEmerald, ActiveEmeraldBright)
                                isExpired -> listOf(FavoriteRose.copy(alpha = 0.5f), FavoriteRose.copy(alpha = 0.35f))
                                isExpiringSoon -> listOf(WarningAmber.copy(alpha = 0.6f), NeonBlue.copy(alpha = 0.45f))
                                else -> listOf(NeonPurple.copy(alpha = 0.45f), NeonBlue.copy(alpha = 0.45f))
                            },
                        ),
                        shape = RoundedCornerShape(14.dp),
                    )
                    .clickable(role = Role.Button, onClick = attemptCopy)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .alpha(if (isExpired) 0.72f else 1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = cheat.code,
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (cheat.code.length > 22) 15.sp else 18.sp,
                    lineHeight = if (cheat.code.length > 22) 22.sp else 25.sp,
                    letterSpacing = if (cheat.code.length > 22) 0.2.sp else 0.7.sp,
                    textDecoration = if (isExpired) TextDecoration.LineThrough else TextDecoration.None,
                    color = when {
                        justCopied -> ActiveEmeraldBright
                        isExpired -> FavoriteRose.copy(alpha = 0.9f)
                        else -> NeonBlue
                    },
                )
            }

            if (isExpired) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expired_warning_strip_${cheat.id}"),
                    shape = RoundedCornerShape(10.dp),
                    color = FavoriteRose.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, FavoriteRose.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = FavoriteRose,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.expired_code_warning),
                            style = MaterialTheme.typography.bodySmall,
                            color = FavoriteRose,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Hint + 1-tap Copy button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = cheat.hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Button(
                    onClick = attemptCopy,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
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
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("copy_button_${cheat.id}"),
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
                        text = stringResource(
                            if (justCopied) R.string.copied_feedback else R.string.copy_code
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showExpiredConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExpiredConfirmDialog = false },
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
                    text = "${cheat.effectName} (${cheat.code})\n\n${stringResource(R.string.expired_code_dialog_body)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExpiredConfirmDialog = false
                        justCopied = true
                        onCopyCode(cheat)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FavoriteRose,
                        contentColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_copy_expired_button"),
                ) {
                    Text(
                        text = stringResource(R.string.copy_anyway),
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showExpiredConfirmDialog = false },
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

@Composable
fun ExpirationBadge(
    status: CodeExpirationStatus,
    label: String,
    modifier: Modifier = Modifier,
) {
    val (bgColor, borderColor, textColor, icon) = when (status) {
        CodeExpirationStatus.EXPIRED -> listOf(
            FavoriteRose.copy(alpha = 0.16f),
            FavoriteRose.copy(alpha = 0.7f),
            FavoriteRose,
            Icons.Filled.WarningAmber,
        )
        CodeExpirationStatus.EXPIRING_SOON -> listOf(
            WarningAmberBg,
            WarningAmber.copy(alpha = 0.75f),
            WarningAmber,
            Icons.Filled.Schedule,
        )
        else -> listOf(
            VaultSurfaceElevated,
            VaultBorder,
            TextSecondary,
            Icons.Filled.Schedule,
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bgColor as Color,
        border = BorderStroke(1.dp, borderColor as Color),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon as androidx.compose.ui.graphics.vector.ImageVector,
                contentDescription = null,
                tint = textColor as Color,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun NewCodeBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = TabActiveLavender.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, TabActiveLavender.copy(alpha = 0.65f)),
    ) {
        Text(
            text = stringResource(R.string.new_badge),
            style = MaterialTheme.typography.labelSmall,
            color = TabActiveLavender,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun CustomCodeBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = NeonBlue.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.55f)),
    ) {
        Text(
            text = stringResource(R.string.custom_badge),
            style = MaterialTheme.typography.labelSmall,
            color = NeonBlue,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun PlatformTagBadge(
    label: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = VaultSurfaceElevated,
        border = BorderStroke(1.dp, NeonBlue.copy(alpha = 0.3f)),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}
