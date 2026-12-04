package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CheatCode
import com.example.model.Platform
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

private val Context.customCodesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "stratos_custom_codes_preferences",
)

data class StoredCustomCode(
    val id: String,
    val gameId: String,
    val effectName: String,
    val code: String,
    val platformName: String,
    val category: String,
    val hint: String,
    val expiresAtMillis: Long? = null,
)

data class LocalBackupSnapshot(
    val app: String = "Stratos AI",
    val favorites: List<String>,
    val followedGames: List<String>,
    val customCodes: List<StoredCustomCode>,
)

class CustomCodesRepository(private val context: Context) {

    private val customCodesJsonKey = stringPreferencesKey("custom_codes_json")

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, StoredCustomCode::class.java)
    private val listAdapter = moshi.adapter<List<StoredCustomCode>>(listType)
    private val backupAdapter = moshi.adapter(LocalBackupSnapshot::class.java)

    val customCodes: Flow<List<CheatCode>> = context.customCodesDataStore.data.map { preferences ->
        val rawJson = preferences[customCodesJsonKey].orEmpty()
        decodeCodes(rawJson).map { it.toCheatCode() }
    }

    suspend fun addCustomCode(
        gameId: String,
        effectName: String,
        code: String,
        platform: Platform,
        category: String,
        hint: String,
        expiresAtMillis: Long? = null,
    ): CheatCode {
        val cleanedEffect = effectName.trim()
        val cleanedCode = code.trim()
        val cleanedCategory = category.trim().ifEmpty { "Personnel" }
        val cleanedHint = hint.trim().ifEmpty { "Code ajouté localement sur cet appareil." }
        val newEntry = StoredCustomCode(
            id = "custom_${UUID.randomUUID()}",
            gameId = gameId,
            effectName = cleanedEffect,
            code = cleanedCode,
            platformName = platform.name,
            category = cleanedCategory,
            hint = cleanedHint,
            expiresAtMillis = expiresAtMillis,
        )

        context.customCodesDataStore.edit { preferences ->
            val current = decodeCodes(preferences[customCodesJsonKey].orEmpty())
            preferences[customCodesJsonKey] = listAdapter.toJson(listOf(newEntry) + current)
        }

        return newEntry.toCheatCode()
    }

    suspend fun deleteCustomCode(cheatId: String) {
        context.customCodesDataStore.edit { preferences ->
            val current = decodeCodes(preferences[customCodesJsonKey].orEmpty())
            val updated = current.filterNot { it.id == cheatId }
            preferences[customCodesJsonKey] = listAdapter.toJson(updated)
        }
    }

    fun buildBackupJson(
        favoriteIds: Set<String>,
        followedGameIds: Set<String>,
        customCodes: List<CheatCode>,
    ): String {
        val snapshot = LocalBackupSnapshot(
            favorites = favoriteIds.sorted(),
            followedGames = followedGameIds.sorted(),
            customCodes = customCodes.map {
                StoredCustomCode(
                    id = it.id,
                    gameId = it.gameId,
                    effectName = it.effectName,
                    code = it.code,
                    platformName = it.platform.name,
                    category = it.category,
                    hint = it.hint,
                    expiresAtMillis = it.expiresAtMillis,
                )
            },
        )
        return backupAdapter.toJson(snapshot)
    }

    private fun decodeCodes(rawJson: String): List<StoredCustomCode> {
        if (rawJson.isBlank()) return emptyList()
        return runCatching { listAdapter.fromJson(rawJson).orEmpty() }.getOrDefault(emptyList())
    }

    private fun StoredCustomCode.toCheatCode(): CheatCode {
        val resolvedPlatform = Platform.entries.firstOrNull { it.name == platformName } ?: Platform.ALL
        return CheatCode(
            id = id,
            gameId = gameId,
            effectName = effectName,
            code = code,
            platform = resolvedPlatform,
            category = category,
            hint = hint,
            isActive = true,
            isNew = false,
            isCustom = true,
            expiresAtMillis = expiresAtMillis,
        )
    }
}
