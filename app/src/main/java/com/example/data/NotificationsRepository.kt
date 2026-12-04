package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.notificationsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "stratos_notifications_preferences"
)

class NotificationsRepository(private val context: Context) {

    companion object {
        val DEFAULT_FOLLOWED_GAMES: Set<String> = setOf("gta_v", "free_fire")
    }

    private val followedGamesKey = stringSetPreferencesKey("followed_game_ids")
    private val followedGamesInitializedKey = booleanPreferencesKey("followed_games_initialized")
    private val readNotificationIdsKey = stringSetPreferencesKey("read_notification_cheat_ids")
    private val systemAlertsEnabledKey = booleanPreferencesKey("system_alerts_enabled")

    val followedGameIds: Flow<Set<String>> = context.notificationsDataStore.data.map { preferences ->
        val initialized = preferences[followedGamesInitializedKey] ?: false
        if (!initialized) {
            DEFAULT_FOLLOWED_GAMES
        } else {
            preferences[followedGamesKey] ?: emptySet()
        }
    }

    val readNotificationIds: Flow<Set<String>> = context.notificationsDataStore.data.map { preferences ->
        preferences[readNotificationIdsKey] ?: emptySet()
    }

    val systemAlertsEnabled: Flow<Boolean> = context.notificationsDataStore.data.map { preferences ->
        preferences[systemAlertsEnabledKey] ?: false
    }

    suspend fun toggleFollowGame(gameId: String) {
        context.notificationsDataStore.edit { preferences ->
            val initialized = preferences[followedGamesInitializedKey] ?: false
            val current = if (!initialized) {
                DEFAULT_FOLLOWED_GAMES
            } else {
                preferences[followedGamesKey] ?: emptySet()
            }
            preferences[followedGamesInitializedKey] = true
            preferences[followedGamesKey] = if (gameId in current) {
                current - gameId
            } else {
                current + gameId
            }
        }
    }

    suspend fun markNotificationRead(cheatId: String) {
        context.notificationsDataStore.edit { preferences ->
            val current = preferences[readNotificationIdsKey] ?: emptySet()
            preferences[readNotificationIdsKey] = current + cheatId
        }
    }

    suspend fun markAllNotificationsRead(cheatIds: Collection<String>) {
        if (cheatIds.isEmpty()) return
        context.notificationsDataStore.edit { preferences ->
            val current = preferences[readNotificationIdsKey] ?: emptySet()
            preferences[readNotificationIdsKey] = current + cheatIds
        }
    }

    suspend fun setSystemAlertsEnabled(enabled: Boolean) {
        context.notificationsDataStore.edit { preferences ->
            preferences[systemAlertsEnabledKey] = enabled
        }
    }
}
