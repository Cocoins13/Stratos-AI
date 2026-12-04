package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cheatVaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cheat_vault_preferences"
)

class FavoritesRepository(private val context: Context) {

    private val favoriteIdsKey = stringSetPreferencesKey("favorite_cheat_ids")

    val favoriteIds: Flow<Set<String>> = context.cheatVaultDataStore.data.map { preferences ->
        preferences[favoriteIdsKey] ?: emptySet()
    }

    suspend fun toggleFavorite(cheatId: String) {
        context.cheatVaultDataStore.edit { preferences ->
            val current = preferences[favoriteIdsKey] ?: emptySet()
            preferences[favoriteIdsKey] = if (cheatId in current) {
                current - cheatId
            } else {
                current + cheatId
            }
        }
    }
}
