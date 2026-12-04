package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CheatCatalog
import com.example.data.CustomCodesRepository
import com.example.data.FavoritesRepository
import com.example.data.NotificationsRepository
import com.example.model.CheatCode
import com.example.model.CodeExpirationStatus
import com.example.model.GameCategory
import com.example.model.GameInfo
import com.example.model.Platform
import com.example.network.RawgFetchResult
import com.example.network.RawgGameItem
import com.example.network.RawgRepository
import com.example.notifications.NotificationsHelper
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

data class CheatWithGame(
    val game: GameInfo,
    val cheat: CheatCode,
)

enum class AlertKind {
    NEW_CODE,
    EXPIRING_SOON,
    EXPIRED,
}

data class NotificationAlertItem(
    val id: String,
    val game: GameInfo,
    val cheat: CheatCode,
    val kind: AlertKind,
)

data class CheatVaultUiState(
    val searchQuery: String = "",
    val selectedCategory: GameCategory = GameCategory.ALL,
    val allGames: List<GameInfo> = CheatCatalog.games,
    val filteredGames: List<GameInfo> = CheatCatalog.games,
    val matchingCodesInSearch: List<CheatWithGame> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteItems: List<CheatWithGame> = emptyList(),
    val followedGameIds: Set<String> = emptySet(),
    val notificationItems: List<NotificationAlertItem> = emptyList(),
    val unreadNotificationIds: Set<String> = emptySet(),
    val systemAlertsEnabled: Boolean = false,
    val gameCoverUrls: Map<String, String?> = emptyMap(),
    val searchRawgPreview: RawgGameItem? = null,
    val coverErrorMessage: String? = null,
    val customCodes: List<CheatCode> = emptyList(),
    val allCodes: List<CheatCode> = CheatCatalog.codes,
    val totalCodesCount: Int = CheatCatalog.codes.size,
    val currentTimeMillis: Long = System.currentTimeMillis(),
) {
    val unreadNotificationsCount: Int
        get() = unreadNotificationIds.size

    val expiredAlertsCount: Int
        get() = notificationItems.count { it.kind == AlertKind.EXPIRED }
}

private data class UserLocalDataSnapshot(
    val favoriteIds: Set<String>,
    val customCodes: List<CheatCode>,
)

private data class NotificationPrefSnapshot(
    val followedGameIds: Set<String>,
    val readIds: Set<String>,
    val systemAlertsEnabled: Boolean,
)

@OptIn(FlowPreview::class)
class CheatVaultViewModel(application: Application) : AndroidViewModel(application) {

    private val favoritesRepository = FavoritesRepository(application.applicationContext)
    private val customCodesRepository = CustomCodesRepository(application.applicationContext)
    private val notificationsRepository = NotificationsRepository(application.applicationContext)
    private val rawgRepository = RawgRepository()

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedCategoryFlow = MutableStateFlow(GameCategory.ALL)
    private val gameCoverUrlsFlow = MutableStateFlow<Map<String, String?>>(emptyMap())
    private val searchRawgPreviewFlow = MutableStateFlow<RawgGameItem?>(null)
    private val coverErrorFlow = MutableStateFlow<String?>(null)
    private var catalogLoadJob: Job? = null

    private val currentTimeFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(15_000L)
        }
    }

    private val notificationsPrefFlow = combine(
        notificationsRepository.followedGameIds,
        notificationsRepository.readNotificationIds,
        notificationsRepository.systemAlertsEnabled,
    ) { followedIds, readIds, systemAlerts ->
        NotificationPrefSnapshot(
            followedGameIds = followedIds,
            readIds = readIds,
            systemAlertsEnabled = systemAlerts,
        )
    }

    private val userLocalDataFlow = combine(
        favoritesRepository.favoriteIds,
        customCodesRepository.customCodes,
    ) { favoriteIds, customCodes ->
        UserLocalDataSnapshot(
            favoriteIds = favoriteIds,
            customCodes = customCodes,
        )
    }

    val uiState: StateFlow<CheatVaultUiState> = combine(
        combine(searchQueryFlow, selectedCategoryFlow) { query, category -> query to category },
        combine(userLocalDataFlow, notificationsPrefFlow) { localData, notif -> localData to notif },
        combine(gameCoverUrlsFlow, currentTimeFlow) { covers, now -> covers to now },
        searchRawgPreviewFlow,
        coverErrorFlow,
    ) { (query, selectedCategory), (localData, notifSnapshot), (coverUrls, nowMillis), rawgPreview, coverError ->
        val favoriteIds = localData.favoriteIds
        val customCodes = localData.customCodes
        val combinedCodes = customCodes + CheatCatalog.codes

        val trimmed = query.trim()
        val categoryGames = CheatCatalog.getGamesForCategory(selectedCategory)
        val filteredGames = if (trimmed.isEmpty()) {
            categoryGames
        } else {
            categoryGames.filter { game ->
                game.title.contains(trimmed, ignoreCase = true) ||
                    game.subtitle.contains(trimmed, ignoreCase = true) ||
                    game.genre.contains(trimmed, ignoreCase = true) ||
                    game.rawgQuery.contains(trimmed, ignoreCase = true)
            }
        }

        val matchingCodes = if (trimmed.length >= 2) {
            combinedCodes.mapNotNull { cheat ->
                val game = CheatCatalog.getGameById(cheat.gameId) ?: return@mapNotNull null
                if (selectedCategory != GameCategory.ALL && selectedCategory !in game.categories) {
                    return@mapNotNull null
                }
                val matches = cheat.effectName.contains(trimmed, ignoreCase = true) ||
                    cheat.code.contains(trimmed, ignoreCase = true) ||
                    cheat.category.contains(trimmed, ignoreCase = true)
                if (matches) CheatWithGame(game = game, cheat = cheat) else null
            }.take(10)
        } else {
            emptyList()
        }

        val favoriteItems = combinedCodes.mapNotNull { cheat ->
            if (cheat.id in favoriteIds) {
                val game = CheatCatalog.getGameById(cheat.gameId) ?: return@mapNotNull null
                CheatWithGame(game = game, cheat = cheat)
            } else {
                null
            }
        }

        val expirationAlerts = combinedCodes.mapNotNull { cheat ->
            val isTracked = cheat.gameId in notifSnapshot.followedGameIds ||
                cheat.id in favoriteIds ||
                cheat.isCustom
            if (!isTracked) return@mapNotNull null
            val game = CheatCatalog.getGameById(cheat.gameId) ?: return@mapNotNull null
            when (cheat.expirationStatus(nowMillis)) {
                CodeExpirationStatus.EXPIRED -> NotificationAlertItem(
                    id = "exp_${cheat.id}",
                    game = game,
                    cheat = cheat,
                    kind = AlertKind.EXPIRED,
                )
                CodeExpirationStatus.EXPIRING_SOON -> NotificationAlertItem(
                    id = "exp_${cheat.id}",
                    game = game,
                    cheat = cheat,
                    kind = AlertKind.EXPIRING_SOON,
                )
                CodeExpirationStatus.NONE,
                CodeExpirationStatus.VALID -> null
            }
        }

        val newCodeAlerts = CheatCatalog.codes.mapNotNull { cheat ->
            if (cheat.isNew && cheat.gameId in notifSnapshot.followedGameIds) {
                val game = CheatCatalog.getGameById(cheat.gameId) ?: return@mapNotNull null
                NotificationAlertItem(
                    id = cheat.id,
                    game = game,
                    cheat = cheat,
                    kind = AlertKind.NEW_CODE,
                )
            } else {
                null
            }
        }

        val notificationItems = (expirationAlerts.sortedBy {
            if (it.kind == AlertKind.EXPIRED) 0 else 1
        } + newCodeAlerts)

        val unreadIds = notificationItems
            .asSequence()
            .map { it.id }
            .filter { it !in notifSnapshot.readIds }
            .toSet()

        val externalPreview = if (
            trimmed.length >= 2 &&
            filteredGames.isEmpty() &&
            rawgPreview != null &&
            !rawgPreview.backgroundImage.isNullOrBlank()
        ) {
            rawgPreview
        } else {
            null
        }

        CheatVaultUiState(
            searchQuery = query,
            selectedCategory = selectedCategory,
            allGames = CheatCatalog.games,
            filteredGames = filteredGames,
            matchingCodesInSearch = matchingCodes,
            favoriteIds = favoriteIds,
            favoriteItems = favoriteItems,
            followedGameIds = notifSnapshot.followedGameIds,
            notificationItems = notificationItems,
            unreadNotificationIds = unreadIds,
            systemAlertsEnabled = notifSnapshot.systemAlertsEnabled,
            gameCoverUrls = coverUrls,
            searchRawgPreview = externalPreview,
            coverErrorMessage = coverError,
            customCodes = customCodes,
            allCodes = combinedCodes,
            totalCodesCount = combinedCodes.size,
            currentTimeMillis = nowMillis,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CheatVaultUiState(),
    )

    init {
        loadCatalogCovers()
        observeSearchForRawgCovers()
        observeLiveExpirations()
    }

    private fun observeLiveExpirations() {
        viewModelScope.launch {
            var knownExpiredIds: Set<String>? = null
            combine(
                userLocalDataFlow,
                notificationsPrefFlow,
                currentTimeFlow,
            ) { localData, notifPref, nowMillis ->
                Triple(localData, notifPref, nowMillis)
            }.collectLatest { (localData, notifPref, nowMillis) ->
                val allCodes = localData.customCodes + CheatCatalog.codes
                val trackedExpired = allCodes.filter { cheat ->
                    val isTracked = cheat.gameId in notifPref.followedGameIds ||
                        cheat.id in localData.favoriteIds ||
                        cheat.isCustom
                    isTracked && cheat.expirationStatus(nowMillis) == CodeExpirationStatus.EXPIRED
                }
                val currentExpiredIds = trackedExpired.map { it.id }.toSet()
                val previous = knownExpiredIds
                if (previous != null) {
                    val newlyExpired = trackedExpired.filter { it.id !in previous }
                    if (newlyExpired.isNotEmpty() && notifPref.systemAlertsEnabled) {
                        val gameNames = newlyExpired.mapNotNull { CheatCatalog.getGameById(it.gameId)?.title }
                        NotificationsHelper.postExpirationAlert(
                            context = getApplication(),
                            expiredCount = newlyExpired.size,
                            expiringSoonCount = 0,
                            gameNames = gameNames,
                        )
                    }
                }
                knownExpiredIds = currentExpiredIds
            }
        }
    }

    fun retryLoadCovers() {
        loadCatalogCovers()
    }

    fun reportImageError(message: String) {
        if (coverErrorFlow.value == null) {
            coverErrorFlow.value = message
        }
    }

    private fun loadCatalogCovers() {
        catalogLoadJob?.cancel()
        catalogLoadJob = viewModelScope.launch {
            coverErrorFlow.value = null
            var firstError: String? = null
            val semaphore = Semaphore(permits = 5)
            val entries = CheatCatalog.games.map { game ->
                async {
                    val result = semaphore.withPermit {
                        rawgRepository.searchFirstGameCover(game.rawgQuery)
                    }
                    when (result) {
                        is RawgFetchResult.Success -> game.id to result.item?.backgroundImage
                        is RawgFetchResult.Error -> {
                            if (firstError == null) firstError = result.message
                            game.id to null
                        }
                    }
                }
            }.awaitAll()

            gameCoverUrlsFlow.value = entries.toMap()
            coverErrorFlow.value = firstError
        }
    }

    private fun observeSearchForRawgCovers() {
        viewModelScope.launch {
            searchQueryFlow
                .map { it.trim() }
                .distinctUntilChanged()
                .debounce(350L)
                .collectLatest { query ->
                    if (query.length < 2) {
                        searchRawgPreviewFlow.value = null
                        return@collectLatest
                    }

                    val matchingGames = CheatCatalog.games.filter { game ->
                        game.title.contains(query, ignoreCase = true) ||
                            game.rawgQuery.contains(query, ignoreCase = true)
                    }
                    if (matchingGames.isNotEmpty()) {
                        val currentCovers = gameCoverUrlsFlow.value.toMutableMap()
                        var updated = false
                        matchingGames.forEach { game ->
                            if (currentCovers[game.id].isNullOrBlank()) {
                                when (val fetched = rawgRepository.searchFirstGameCover(game.rawgQuery)) {
                                    is RawgFetchResult.Success -> {
                                        val url = fetched.item?.backgroundImage
                                        if (!url.isNullOrBlank()) {
                                            currentCovers[game.id] = url
                                            updated = true
                                        }
                                    }
                                    is RawgFetchResult.Error -> {
                                        coverErrorFlow.value = fetched.message
                                    }
                                }
                            }
                        }
                        if (updated) {
                            gameCoverUrlsFlow.value = currentCovers
                            coverErrorFlow.value = null
                        }
                        searchRawgPreviewFlow.value = null
                    } else {
                        when (val fetched = rawgRepository.searchFirstGameCover(query)) {
                            is RawgFetchResult.Success -> {
                                searchRawgPreviewFlow.value = fetched.item
                                if (fetched.item != null) {
                                    coverErrorFlow.value = null
                                }
                            }
                            is RawgFetchResult.Error -> {
                                coverErrorFlow.value = fetched.message
                                searchRawgPreviewFlow.value = null
                            }
                        }
                    }
                }
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectCategory(category: GameCategory) {
        selectedCategoryFlow.value = category
    }

    fun toggleFavorite(cheatId: String) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(cheatId)
        }
    }

    fun toggleFollowGame(gameId: String) {
        viewModelScope.launch {
            val wasFollowed = gameId in uiState.value.followedGameIds
            notificationsRepository.toggleFollowGame(gameId)
            if (!wasFollowed && uiState.value.systemAlertsEnabled) {
                val newForGame = CheatCatalog.codes.filter { it.gameId == gameId && it.isNew }
                val gameName = CheatCatalog.getGameById(gameId)?.title
                if (newForGame.isNotEmpty() && gameName != null) {
                    NotificationsHelper.postNewCodesAlert(
                        context = getApplication(),
                        unreadCount = newForGame.size,
                        gameNames = listOf(gameName),
                    )
                }
            }
        }
    }

    fun markNotificationRead(alertId: String) {
        viewModelScope.launch {
            notificationsRepository.markNotificationRead(alertId)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            val unreadIds = uiState.value.unreadNotificationIds
            if (unreadIds.isNotEmpty()) {
                notificationsRepository.markAllNotificationsRead(unreadIds)
            }
        }
    }

    fun setSystemAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            notificationsRepository.setSystemAlertsEnabled(enabled)
            if (enabled) {
                val current = uiState.value
                val unreadItems = current.notificationItems.filter { it.id in current.unreadNotificationIds }
                val newItems = unreadItems.filter { it.kind == AlertKind.NEW_CODE }
                if (newItems.isNotEmpty()) {
                    NotificationsHelper.postNewCodesAlert(
                        context = getApplication(),
                        unreadCount = newItems.size,
                        gameNames = newItems.map { it.game.title },
                    )
                }
                val expiredItems = unreadItems.filter { it.kind == AlertKind.EXPIRED }
                val expiringSoonItems = unreadItems.filter { it.kind == AlertKind.EXPIRING_SOON }
                if (expiredItems.isNotEmpty() || expiringSoonItems.isNotEmpty()) {
                    NotificationsHelper.postExpirationAlert(
                        context = getApplication(),
                        expiredCount = expiredItems.size,
                        expiringSoonCount = expiringSoonItems.size,
                        gameNames = (expiredItems + expiringSoonItems).map { it.game.title },
                    )
                }
            }
        }
    }

    fun addCustomCode(
        gameId: String,
        effectName: String,
        code: String,
        platform: Platform,
        category: String,
        hint: String,
        expiresAtMillis: Long? = null,
    ) {
        viewModelScope.launch {
            customCodesRepository.addCustomCode(
                gameId = gameId,
                effectName = effectName,
                code = code,
                platform = platform,
                category = category,
                hint = hint,
                expiresAtMillis = expiresAtMillis,
            )
        }
    }

    fun deleteCustomCode(cheatId: String) {
        viewModelScope.launch {
            customCodesRepository.deleteCustomCode(cheatId)
        }
    }

    fun buildLocalBackupJson(): String {
        val current = uiState.value
        return customCodesRepository.buildBackupJson(
            favoriteIds = current.favoriteIds,
            followedGameIds = current.followedGameIds,
            customCodes = current.customCodes,
        )
    }

    fun countCodesForGame(gameId: String): Int =
        uiState.value.allCodes.count { it.gameId == gameId }
}
