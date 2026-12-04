package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CheatCatalog
import com.example.model.CheatCode
import com.example.model.Platform
import com.example.ui.components.AddCheatCodeDialog
import com.example.ui.components.CheatCodeCard
import com.example.ui.components.GameCoverImage
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBg
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultSurface

@Composable
fun GameDetailScreen(
    gameId: String,
    coverUrl: String?,
    allCodes: List<CheatCode>,
    favoriteIds: Set<String>,
    isFollowed: Boolean,
    nowMillis: Long,
    onToggleFollow: () -> Unit,
    onBackClick: () -> Unit,
    onCopyCode: (CheatCode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddCustomCode: (String, String, String, Platform, String, String, Long?) -> Unit,
    onDeleteCustomCode: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val game = CheatCatalog.getGameById(gameId)
    var selectedPlatform by rememberSaveable(gameId) { mutableStateOf(Platform.ALL) }
    var showAddCodeDialog by remember { mutableStateOf(false) }

    if (game == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = "Jeu introuvable",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
            )
        }
        return
    }

    val allCodesForGame = remember(gameId, allCodes) {
        allCodes.filter { it.gameId == gameId }
    }
    val filteredCodes = remember(allCodesForGame, selectedPlatform) {
        if (selectedPlatform == Platform.ALL) {
            allCodesForGame
        } else {
            allCodesForGame.filter { it.platform == selectedPlatform }
        }
    }
    val primaryAccent = Color(game.primaryAccentHex)
    val secondaryAccent = Color(game.secondaryAccentHex)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
        ) {
            // Sleek Game Hero Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(162.dp),
            ) {
                GameCoverImage(
                    imageUrl = coverUrl,
                    contentDescription = "Jaquette officielle de ${game.title}",
                    visualStyle = game.visualStyle,
                    primaryAccent = primaryAccent,
                    secondaryAccent = secondaryAccent,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    VaultBg.copy(alpha = 0.25f),
                                    VaultBg.copy(alpha = 0.96f),
                                ),
                            ),
                        ),
                )

                // Back button
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                    shape = CircleShape,
                    color = VaultBg.copy(alpha = 0.76f),
                    border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.6f)),
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = TextPrimary,
                        )
                    }
                }

                // Follow / Unfollow pill top-right
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(role = Role.Checkbox, onClick = onToggleFollow)
                        .testTag("detail_follow_button"),
                    shape = RoundedCornerShape(999.dp),
                    color = if (isFollowed) TabActiveLavender.copy(alpha = 0.22f) else VaultBg.copy(alpha = 0.80f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isFollowed) TabActiveLavender else VaultBorder.copy(alpha = 0.65f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isFollowed) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = if (isFollowed) TabActiveLavender else TextPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(if (isFollowed) R.string.following_game else R.string.follow_game),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isFollowed) FontWeight.Bold else FontWeight.Medium,
                            color = if (isFollowed) TabActiveLavender else TextPrimary,
                        )
                    }
                }

                // Clean Title + Single Meta Line
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = game.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${game.genre} • ${filteredCodes.size} codes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }

            // Platform Filter Tabs (Play Store style)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 10.dp),
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("platform_filter_row"),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    items(Platform.entries) { platform ->
                        val isSelected = selectedPlatform == platform
                        val tabColor by animateColorAsState(
                            targetValue = if (isSelected) TabActiveLavender else TextSecondary,
                            label = "platform_tab_color",
                        )

                        Column(
                            modifier = Modifier
                                .width(IntrinsicSize.Max)
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                .clickable(role = Role.Tab) { selectedPlatform = platform }
                                .testTag("platform_tab_${platform.name}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = platform.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = tabColor,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                                    .background(if (isSelected) TabActiveLavender else Color.Transparent),
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = 1.dp,
                    color = VaultBorder.copy(alpha = 0.4f),
                )
            }

            // Airy Cheat Codes List
            if (filteredCodes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = VaultSurface,
                        border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.6f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsEsports,
                                contentDescription = null,
                                tint = NeonBlue,
                                modifier = Modifier.size(38.dp),
                            )
                            Text(
                                text = "Aucun code pour ${selectedPlatform.label}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Disponible sur : ${game.platforms.joinToString(" • ") { it.label }}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = { selectedPlatform = Platform.ALL },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonPurple,
                                    contentColor = TextPrimary,
                                ),
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text("Afficher tout (${CheatCatalog.getCodesForGame(gameId).size})")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("game_cheats_list"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(
                        items = filteredCodes,
                        key = { it.id },
                    ) { cheat ->
                        CheatCodeCard(
                            cheat = cheat,
                            isFavorite = cheat.id in favoriteIds,
                            onCopyCode = onCopyCode,
                            onToggleFavorite = onToggleFavorite,
                            nowMillis = nowMillis,
                            onDeleteCustomCode = onDeleteCustomCode,
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showAddCodeDialog = true },
            containerColor = NeonPurple,
            contentColor = TextPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("add_custom_code_fab"),
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.add_code_title),
            )
        }
    }

    if (showAddCodeDialog) {
        AddCheatCodeDialog(
            games = CheatCatalog.games,
            initialGameId = gameId,
            onDismiss = { showAddCodeDialog = false },
            onSaveCode = { targetGameId, effect, code, platform, category, hint, expiresAtMillis ->
                onAddCustomCode(targetGameId, effect, code, platform, category, hint, expiresAtMillis)
                showAddCodeDialog = false
            },
        )
    }
}
