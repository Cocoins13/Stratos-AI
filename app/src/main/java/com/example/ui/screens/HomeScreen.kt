package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CheatCode
import com.example.model.GameCategory
import com.example.model.GameInfo
import com.example.model.GameVisualStyle
import com.example.model.Platform
import com.example.network.RawgGameItem
import com.example.ui.CheatVaultUiState
import com.example.ui.components.AddCheatCodeDialog
import com.example.ui.components.CheatCodeCard
import com.example.ui.components.GameCoverImage
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonPurpleBright
import com.example.ui.theme.StratosLogoBg
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBg
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultSurface

@Composable
fun HomeScreen(
    uiState: CheatVaultUiState,
    countCodesForGame: (String) -> Int,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (GameCategory) -> Unit,
    onGameClick: (String) -> Unit,
    onToggleFollowGame: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSettings: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onDismissNotificationsAlert: () -> Unit,
    onCopyCode: (CheatCode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddCustomCode: (String, String, String, Platform, String, String, Long?) -> Unit,
    onDeleteCustomCode: (String) -> Unit,
    onRetryCovers: () -> Unit,
    onImageLoadError: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    var showAddCodeDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 158.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .testTag("home_games_grid"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Minimal Brand Header
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("home_app_logo"),
                                shape = RoundedCornerShape(12.dp),
                                color = StratosLogoBg,
                                border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.75f)),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.app_icon_stratos),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "${uiState.allGames.size} jeux • ${uiState.totalCodesCount} codes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { showAddCodeDialog = true },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("home_add_code_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.add_code_title),
                                    tint = TabActiveLavender,
                                )
                            }

                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("notifications_bell_button"),
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (uiState.unreadNotificationsCount > 0) {
                                            Badge(
                                                containerColor = FavoriteRose,
                                                contentColor = TextPrimary,
                                                modifier = Modifier.testTag("notifications_bell_badge"),
                                            ) {
                                                Text(
                                                    text = uiState.unreadNotificationsCount.toString(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            }
                                        }
                                    },
                                ) {
                                    Icon(
                                        imageVector = if (uiState.unreadNotificationsCount > 0) {
                                            Icons.Filled.NotificationsActive
                                        } else {
                                            Icons.Outlined.Notifications
                                        },
                                        contentDescription = stringResource(R.string.notifications_title),
                                        tint = if (uiState.unreadNotificationsCount > 0) TabActiveLavender else TextSecondary,
                                    )
                                }
                            }

                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Settings,
                                    contentDescription = stringResource(R.string.settings_title),
                                    tint = TextSecondary,
                                )
                            }
                        }
                    }

                    uiState.coverErrorMessage?.let { errorMsg ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("rawg_error_banner"),
                            shape = RoundedCornerShape(14.dp),
                            color = FavoriteRose.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, FavoriteRose.copy(alpha = 0.45f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = FavoriteRose,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = errorMsg,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = onRetryCovers,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("retry_covers_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Réessayer le chargement RAWG",
                                        tint = NeonBlue,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Instant Search Bar
            item(span = { GridItemSpan(maxLineSpan) }) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_search_input"),
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextMuted,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = NeonBlue,
                        )
                    },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = uiState.searchQuery.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.clear_search),
                                    tint = TextSecondary,
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = VaultSurface,
                        unfocusedContainerColor = VaultSurface,
                        focusedBorderColor = TabActiveLavender,
                        unfocusedBorderColor = VaultBorder.copy(alpha = 0.65f),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = TabActiveLavender,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                )
            }

            // Horizontal Category Filter Chips
            item(span = { GridItemSpan(maxLineSpan) }) {
                GameCategoryChipsRow(
                    selectedCategory = uiState.selectedCategory,
                    onCategorySelected = onCategorySelected,
                )
            }

            // Section Title
            if (uiState.filteredGames.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val sectionTitle = if (uiState.selectedCategory == GameCategory.ALL) {
                        stringResource(R.string.popular_games_title)
                    } else {
                        uiState.selectedCategory.label
                    }
                    val gamesCountLabel = if (uiState.filteredGames.size == 1) {
                        "1 jeu"
                    } else {
                        "${uiState.filteredGames.size} jeux"
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = sectionTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                        Text(
                            text = gamesCountLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                        )
                    }
                }
            }

            // Clean Games Grid
            items(
                items = uiState.filteredGames,
                key = { it.id },
            ) { game ->
                GameGridCard(
                    game = game,
                    coverUrl = uiState.gameCoverUrls[game.id],
                    codeCount = countCodesForGame(game.id),
                    isFollowed = game.id in uiState.followedGameIds,
                    onClick = { onGameClick(game.id) },
                    onToggleFollow = { onToggleFollowGame(game.id) },
                    onImageLoadError = onImageLoadError,
                )
            }

            // External RAWG preview card when searching outside catalog
            uiState.searchRawgPreview?.let { rawgItem ->
                item(span = { GridItemSpan(maxLineSpan) }) {
                    RawgSearchPreviewCard(
                        item = rawgItem,
                        onImageLoadError = onImageLoadError,
                    )
                }
            }

            // Matching codes when searching
            if (uiState.matchingCodesInSearch.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "Codes (${uiState.matchingCodesInSearch.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = NeonBlue,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(
                    items = uiState.matchingCodesInSearch,
                    key = { "search_${it.cheat.id}" },
                    span = { GridItemSpan(maxLineSpan) },
                ) { item ->
                    CheatCodeCard(
                        cheat = item.cheat,
                        isFavorite = item.cheat.id in uiState.favoriteIds,
                        onCopyCode = onCopyCode,
                        onToggleFavorite = onToggleFavorite,
                        nowMillis = uiState.currentTimeMillis,
                        gameBadgeTitle = item.game.title,
                        onGameBadgeClick = { onGameClick(item.game.id) },
                        onDeleteCustomCode = onDeleteCustomCode,
                    )
                }
            }

            // Empty search result
            if (
                uiState.filteredGames.isEmpty() &&
                uiState.matchingCodesInSearch.isEmpty() &&
                uiState.searchRawgPreview == null
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = VaultSurface,
                        border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.6f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = NeonPurpleBright,
                                modifier = Modifier.size(34.dp),
                            )
                            Text(
                                text = stringResource(R.string.empty_search_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = stringResource(R.string.empty_search_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showAddCodeDialog && uiState.allGames.isNotEmpty()) {
        AddCheatCodeDialog(
            games = uiState.allGames,
            initialGameId = null,
            onDismiss = { showAddCodeDialog = false },
            onSaveCode = { gameId, effect, code, platform, category, hint, expiresAtMillis ->
                onAddCustomCode(gameId, effect, code, platform, category, hint, expiresAtMillis)
                showAddCodeDialog = false
            },
        )
    }
}

@Composable
private fun GameCategoryChipsRow(
    selectedCategory: GameCategory,
    onCategorySelected: (GameCategory) -> Unit,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_category_chips"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(GameCategory.entries) { category ->
            val isSelected = category == selectedCategory
            val backgroundColor by animateColorAsState(
                targetValue = if (isSelected) TabActiveLavender.copy(alpha = 0.18f) else VaultSurface,
                label = "category_chip_bg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (isSelected) TabActiveLavender else VaultBorder.copy(alpha = 0.6f),
                label = "category_chip_border",
            )
            val contentColor by animateColorAsState(
                targetValue = if (isSelected) TabActiveLavender else TextSecondary,
                label = "category_chip_content",
            )

            Surface(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .clickable(role = Role.Tab) { onCategorySelected(category) }
                    .testTag("category_chip_${category.name}"),
                shape = RoundedCornerShape(999.dp),
                color = backgroundColor,
                border = BorderStroke(1.dp, borderColor),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                    )
                }
            }
        }
    }
}

private fun categoryIcon(category: GameCategory): ImageVector = when (category) {
    GameCategory.ALL -> Icons.Filled.Apps
    GameCategory.ACTION -> Icons.Filled.LocalFireDepartment
    GameCategory.FPS -> Icons.Filled.GpsFixed
    GameCategory.RPG -> Icons.Filled.AutoAwesome
    GameCategory.SPORT -> Icons.Filled.SportsSoccer
    GameCategory.SANDBOX -> Icons.Filled.Extension
}

@Composable
private fun GameGridCard(
    game: GameInfo,
    coverUrl: String?,
    codeCount: Int,
    isFollowed: Boolean,
    onClick: () -> Unit,
    onToggleFollow: () -> Unit,
    onImageLoadError: (String) -> Unit,
) {
    val primaryAccent = Color(game.primaryAccentHex)
    val secondaryAccent = Color(game.secondaryAccentHex)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.78f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag("game_card_${game.id}"),
        shape = RoundedCornerShape(20.dp),
        color = VaultSurface,
        border = BorderStroke(1.dp, VaultBorder.copy(alpha = 0.65f)),
        tonalElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GameCoverImage(
                imageUrl = coverUrl,
                contentDescription = "Jaquette officielle de ${game.title}",
                visualStyle = game.visualStyle,
                primaryAccent = primaryAccent,
                secondaryAccent = secondaryAccent,
                modifier = Modifier.fillMaxSize(),
                onImageLoadError = onImageLoadError,
            )

            // Smooth dark gradient scrim for crisp readable text
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.50f to Color.Transparent,
                            0.74f to VaultBg.copy(alpha = 0.72f),
                            1.0f to VaultBg.copy(alpha = 0.96f),
                        ),
                    ),
            )

            // Minimal code count pill top-left
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(999.dp),
                color = VaultBg.copy(alpha = 0.80f),
            ) {
                Text(
                    text = "$codeCount",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }

            // Follow game bell top-right (48dp touch target)
            IconButton(
                onClick = onToggleFollow,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(2.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("follow_game_button_${game.id}"),
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isFollowed) TabActiveLavender.copy(alpha = 0.28f) else VaultBg.copy(alpha = 0.76f),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isFollowed) TabActiveLavender else Color.Transparent,
                    ),
                ) {
                    Icon(
                        imageVector = if (isFollowed) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                        contentDescription = if (isFollowed) {
                            "Ne plus suivre ${game.title}"
                        } else {
                            "Suivre ${game.title}"
                        },
                        tint = if (isFollowed) TabActiveLavender else TextPrimary,
                        modifier = Modifier
                            .padding(6.dp)
                            .size(16.dp),
                    )
                }
            }

            // Clean bottom title + single platform summary line
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = game.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = game.platforms.joinToString(" • ") { it.label },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun RawgSearchPreviewCard(
    item: RawgGameItem,
    onImageLoadError: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(20.dp))
            .testTag("rawg_search_preview_card"),
        shape = RoundedCornerShape(20.dp),
        color = VaultSurface,
        border = BorderStroke(1.dp, VaultBorder),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GameCoverImage(
                imageUrl = item.backgroundImage,
                contentDescription = "Jaquette officielle de ${item.name}",
                visualStyle = GameVisualStyle.ROBLOX,
                primaryAccent = NeonPurple,
                secondaryAccent = NeonBlue,
                modifier = Modifier.fillMaxSize(),
                onImageLoadError = onImageLoadError,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to VaultBg.copy(alpha = 0.65f),
                            1.0f to VaultBg.copy(alpha = 0.96f),
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Aucun code enregistré dans le coffre",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }
    }
}
