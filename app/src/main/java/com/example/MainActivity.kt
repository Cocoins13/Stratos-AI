package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.CheatCode
import com.example.model.CodeExpirationStatus
import com.example.ui.CheatVaultViewModel
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.GameDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ActiveEmerald
import com.example.ui.theme.ActiveEmeraldBg
import com.example.ui.theme.ActiveEmeraldBright
import com.example.ui.theme.CheatVaultTheme
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.StratosLogoBg
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBg
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultSurface
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_FAVORITES = "favorites"
private const val ROUTE_NOTIFICATIONS = "notifications"
private const val ROUTE_GAME_DETAIL = "game_detail/{gameId}"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            CheatVaultTheme {
                CheatVaultApp()
            }
        }
    }
}

@Composable
fun CheatVaultApp(
    viewModel: CheatVaultViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isTopLevelTab = currentDestination?.route == ROUTE_HOME ||
        currentDestination?.route == ROUTE_FAVORITES ||
        currentDestination?.route == ROUTE_NOTIFICATIONS

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val copiedMessage = stringResource(R.string.code_copied_toast)
    val copiedExpiringMessage = stringResource(R.string.code_copied_expiring_toast)
    val backupCopiedMessage = stringResource(R.string.backup_copied_toast)

    val handleCopyCode: (CheatCode) -> Unit = { cheat ->
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(cheat.effectName, cheat.code))
        val feedback = if (cheat.expirationStatus(uiState.currentTimeMillis) == CodeExpirationStatus.EXPIRING_SOON) {
            copiedExpiringMessage
        } else {
            copiedMessage
        }
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = feedback,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val handleCopyLocalBackup: () -> Unit = {
        val backupJson = viewModel.buildLocalBackupJson()
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Stratos AI Backup", backupJson))
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = backupCopiedMessage,
                duration = SnackbarDuration.Short,
            )
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        VaultBg,
                        Color(0xFF0A0C1D),
                        VaultBg,
                    ),
                ),
            ),
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && isTopLevelTab) {
                CheatVaultNavigationRail(
                    currentRoute = currentDestination?.route,
                    favoritesCount = uiState.favoriteItems.size,
                    unreadNotificationsCount = uiState.unreadNotificationsCount,
                    onNavigate = navigateToTab,
                    onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                )
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Surface(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = ActiveEmeraldBg,
                            border = BorderStroke(1.2.dp, ActiveEmerald),
                            shadowElevation = 8.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = ActiveEmeraldBright,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = data.visuals.message,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                },
                bottomBar = {
                    if (!useNavRail && isTopLevelTab) {
                        CheatVaultBottomBar(
                            currentDestinationHierarchy = currentDestination?.hierarchy,
                            favoritesCount = uiState.favoriteItems.size,
                            unreadNotificationsCount = uiState.unreadNotificationsCount,
                            onNavigate = navigateToTab,
                        )
                    }
                },
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    enterTransition = { fadeIn(animationSpec = tween(160)) },
                    exitTransition = { fadeOut(animationSpec = tween(140)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(160)) },
                    popExitTransition = { fadeOut(animationSpec = tween(140)) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            uiState = uiState,
                            countCodesForGame = viewModel::countCodesForGame,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onCategorySelected = viewModel::selectCategory,
                            onGameClick = { gameId ->
                                navController.navigate("game_detail/$gameId")
                            },
                            onToggleFollowGame = viewModel::toggleFollowGame,
                            onOpenNotifications = {
                                navigateToTab(ROUTE_NOTIFICATIONS)
                            },
                            onOpenSettings = {
                                navController.navigate(ROUTE_SETTINGS)
                            },
                            onDismissNotificationsAlert = viewModel::markAllNotificationsRead,
                            onCopyCode = handleCopyCode,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onAddCustomCode = viewModel::addCustomCode,
                            onDeleteCustomCode = viewModel::deleteCustomCode,
                            onRetryCovers = viewModel::retryLoadCovers,
                            onImageLoadError = viewModel::reportImageError,
                        )
                    }

                    composable(
                        route = ROUTE_GAME_DETAIL,
                        arguments = listOf(navArgument("gameId") { type = NavType.StringType }),
                    ) { backStackEntry ->
                        val gameId = backStackEntry.arguments?.getString("gameId") ?: ""
                        GameDetailScreen(
                            gameId = gameId,
                            coverUrl = uiState.gameCoverUrls[gameId],
                            allCodes = uiState.allCodes,
                            favoriteIds = uiState.favoriteIds,
                            isFollowed = gameId in uiState.followedGameIds,
                            nowMillis = uiState.currentTimeMillis,
                            onToggleFollow = { viewModel.toggleFollowGame(gameId) },
                            onBackClick = { navController.popBackStack() },
                            onCopyCode = handleCopyCode,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onAddCustomCode = viewModel::addCustomCode,
                            onDeleteCustomCode = viewModel::deleteCustomCode,
                        )
                    }

                    composable(ROUTE_FAVORITES) {
                        FavoritesScreen(
                            favoriteItems = uiState.favoriteItems,
                            nowMillis = uiState.currentTimeMillis,
                            onCopyCode = handleCopyCode,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onDeleteCustomCode = viewModel::deleteCustomCode,
                            onGameClick = { gameId ->
                                navController.navigate("game_detail/$gameId")
                            },
                            onExploreGamesClick = {
                                navigateToTab(ROUTE_HOME)
                            },
                        )
                    }

                    composable(ROUTE_NOTIFICATIONS) {
                        NotificationsScreen(
                            allGames = uiState.allGames,
                            followedGameIds = uiState.followedGameIds,
                            notificationItems = uiState.notificationItems,
                            unreadNotificationIds = uiState.unreadNotificationIds,
                            systemAlertsEnabled = uiState.systemAlertsEnabled,
                            nowMillis = uiState.currentTimeMillis,
                            onToggleFollowGame = viewModel::toggleFollowGame,
                            onMarkNotificationRead = viewModel::markNotificationRead,
                            onMarkAllRead = viewModel::markAllNotificationsRead,
                            onSetSystemAlertsEnabled = viewModel::setSystemAlertsEnabled,
                            onCopyCode = handleCopyCode,
                            onGameClick = { gameId ->
                                navController.navigate("game_detail/$gameId")
                            },
                            onExploreGamesClick = {
                                navigateToTab(ROUTE_HOME)
                            },
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            favoritesCount = uiState.favoriteItems.size,
                            customCodesCount = uiState.customCodes.size,
                            followedGamesCount = uiState.followedGameIds.size,
                            systemAlertsEnabled = uiState.systemAlertsEnabled,
                            onSetSystemAlertsEnabled = viewModel::setSystemAlertsEnabled,
                            onCopyLocalBackup = handleCopyLocalBackup,
                            onBackClick = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheatVaultBottomBar(
    currentDestinationHierarchy: Sequence<androidx.navigation.NavDestination>?,
    favoritesCount: Int,
    unreadNotificationsCount: Int,
    onNavigate: (String) -> Unit,
) {
    val isHomeSelected = currentDestinationHierarchy?.any { it.route == ROUTE_HOME } == true
    val isFavoritesSelected = currentDestinationHierarchy?.any { it.route == ROUTE_FAVORITES } == true
    val isNotificationsSelected = currentDestinationHierarchy?.any { it.route == ROUTE_NOTIFICATIONS } == true

    Surface(color = VaultSurface) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = VaultBorder.copy(alpha = 0.45f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(NavigationBarDefaults.windowInsets)
                    .height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PlayStoreNavTabItem(
                    label = stringResource(R.string.nav_home),
                    selected = isHomeSelected,
                    selectedIcon = Icons.Filled.SportsEsports,
                    unselectedIcon = Icons.Outlined.SportsEsports,
                    badgeCount = 0,
                    onClick = { onNavigate(ROUTE_HOME) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_home_tab"),
                )
                PlayStoreNavTabItem(
                    label = stringResource(R.string.nav_favorites),
                    selected = isFavoritesSelected,
                    selectedIcon = Icons.Filled.Favorite,
                    unselectedIcon = Icons.Outlined.FavoriteBorder,
                    badgeCount = favoritesCount,
                    onClick = { onNavigate(ROUTE_FAVORITES) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_favorites_tab"),
                )
                PlayStoreNavTabItem(
                    label = stringResource(R.string.nav_notifications),
                    selected = isNotificationsSelected,
                    selectedIcon = Icons.Filled.Notifications,
                    unselectedIcon = Icons.Outlined.Notifications,
                    badgeCount = unreadNotificationsCount,
                    onClick = { onNavigate(ROUTE_NOTIFICATIONS) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nav_notifications_tab"),
                )
            }
        }
    }
}

@Composable
private fun PlayStoreNavTabItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) TabActiveLavender else TextSecondary,
        label = "nav_tab_color",
    )
    val underlineWidth by animateDpAsState(
        targetValue = if (selected) 56.dp else 0.dp,
        label = "nav_tab_underline",
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                role = Role.Tab,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (badgeCount > 0) {
                BadgedBox(
                    badge = {
                        Badge(
                            containerColor = FavoriteRose,
                            contentColor = TextPrimary,
                        ) {
                            Text(
                                text = badgeCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (selected) selectedIcon else unselectedIcon,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            } else {
                Icon(
                    imageVector = if (selected) selectedIcon else unselectedIcon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
            )
        }

        if (underlineWidth > 0.dp) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .width(underlineWidth)
                    .height(3.dp)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(TabActiveLavender),
            )
        }
    }
}

@Composable
private fun CheatVaultNavigationRail(
    currentRoute: String?,
    favoritesCount: Int,
    unreadNotificationsCount: Int,
    onNavigate: (String) -> Unit,
    onOpenSettings: () -> Unit,
) {
    val isHomeSelected = currentRoute == ROUTE_HOME
    val isFavoritesSelected = currentRoute == ROUTE_FAVORITES
    val isNotificationsSelected = currentRoute == ROUTE_NOTIFICATIONS

    NavigationRail(
        modifier = Modifier.fillMaxHeight(),
        containerColor = VaultSurface,
        header = {
            Surface(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .size(44.dp),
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
        },
    ) {
        Spacer(modifier = Modifier.weight(1f))
        NavigationRailItem(
            selected = isHomeSelected,
            onClick = { onNavigate(ROUTE_HOME) },
            icon = {
                Icon(
                    imageVector = if (isHomeSelected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports,
                    contentDescription = stringResource(R.string.nav_home),
                )
            },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.nav_home),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isHomeSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                    if (isHomeSelected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(TabActiveLavender),
                        )
                    }
                }
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = TabActiveLavender,
                selectedTextColor = TabActiveLavender,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
            ),
        )
        NavigationRailItem(
            selected = isFavoritesSelected,
            onClick = { onNavigate(ROUTE_FAVORITES) },
            icon = {
                BadgedBox(
                    badge = {
                        if (favoritesCount > 0) {
                            Badge(
                                containerColor = FavoriteRose,
                                contentColor = TextPrimary,
                            ) {
                                Text(
                                    text = favoritesCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (isFavoritesSelected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.nav_favorites),
                    )
                }
            },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.nav_favorites),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isFavoritesSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                    if (isFavoritesSelected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(TabActiveLavender),
                        )
                    }
                }
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = TabActiveLavender,
                selectedTextColor = TabActiveLavender,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
            ),
        )
        NavigationRailItem(
            selected = isNotificationsSelected,
            onClick = { onNavigate(ROUTE_NOTIFICATIONS) },
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadNotificationsCount > 0) {
                            Badge(
                                containerColor = FavoriteRose,
                                contentColor = TextPrimary,
                            ) {
                                Text(
                                    text = unreadNotificationsCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    },
                ) {
                    Icon(
                        imageVector = if (isNotificationsSelected) Icons.Filled.Notifications else Icons.Outlined.Notifications,
                        contentDescription = stringResource(R.string.nav_notifications),
                    )
                }
            },
            label = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.nav_notifications),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isNotificationsSelected) FontWeight.Bold else FontWeight.Medium,
                    )
                    if (isNotificationsSelected) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(3.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(TabActiveLavender),
                        )
                    }
                }
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = TabActiveLavender,
                selectedTextColor = TabActiveLavender,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
            ),
        )
        Spacer(modifier = Modifier.weight(1f))
        NavigationRailItem(
            selected = currentRoute == ROUTE_SETTINGS,
            onClick = onOpenSettings,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.settings_title),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.labelMedium,
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = TabActiveLavender,
                selectedTextColor = TabActiveLavender,
                indicatorColor = Color.Transparent,
                unselectedIconColor = TextSecondary,
                unselectedTextColor = TextSecondary,
            ),
            modifier = Modifier.padding(bottom = 12.dp),
        )
    }
}
