package com.example.model

enum class Platform(val label: String) {
    ALL("Tout"),
    PS("PS4/PS5"),
    XBOX("Xbox"),
    PC("PC"),
    MOBILE("Mobile"),
}

enum class GameCategory(val label: String) {
    ALL("Tout"),
    ACTION("Action"),
    FPS("FPS"),
    RPG("RPG"),
    SPORT("Sport"),
    SANDBOX("Sandbox"),
}

enum class GameVisualStyle {
    GTA_V,
    GTA_SA,
    FREE_FIRE,
    ROBLOX,
    EA_FC,
    RDR2,
    MINECRAFT,
    FORTNITE,
    GENSHIN,
    SIMS_4,
    ROCKET_LEAGUE,
    COD_WARZONE,
    SKYRIM,
    CYBERPUNK,
    PUBG_MOBILE,
    BRAWL_STARS,
    NBA_2K,
    WITCHER_3,
    CS2,
    HONKAI_SR,
    GTA_IV,
}

enum class CodeExpirationStatus {
    NONE,
    VALID,
    EXPIRING_SOON,
    EXPIRED,
}

data class GameInfo(
    val id: String,
    val title: String,
    val subtitle: String,
    val genre: String,
    val categories: Set<GameCategory>,
    val rawgQuery: String,
    val platforms: List<Platform>,
    val primaryAccentHex: Long,
    val secondaryAccentHex: Long,
    val visualStyle: GameVisualStyle,
)

data class CheatCode(
    val id: String,
    val gameId: String,
    val effectName: String,
    val code: String,
    val platform: Platform,
    val category: String,
    val hint: String,
    val isActive: Boolean = true,
    val isNew: Boolean = false,
    val isCustom: Boolean = false,
    val expiresAtMillis: Long? = null,
) {
    fun expirationStatus(nowMillis: Long = System.currentTimeMillis()): CodeExpirationStatus {
        if (!isActive) return CodeExpirationStatus.EXPIRED
        val expiry = expiresAtMillis ?: return CodeExpirationStatus.NONE
        val remainingMillis = expiry - nowMillis
        return when {
            remainingMillis <= 0L -> CodeExpirationStatus.EXPIRED
            remainingMillis <= EXPIRING_SOON_WINDOW_MS -> CodeExpirationStatus.EXPIRING_SOON
            else -> CodeExpirationStatus.VALID
        }
    }

    fun formatExpirationLabel(nowMillis: Long = System.currentTimeMillis()): String? {
        return when (expirationStatus(nowMillis)) {
            CodeExpirationStatus.NONE -> null
            CodeExpirationStatus.EXPIRED -> "Expiré"
            CodeExpirationStatus.EXPIRING_SOON,
            CodeExpirationStatus.VALID -> {
                val remainingMillis = (expiresAtMillis ?: return null) - nowMillis
                val totalMinutes = (remainingMillis / 60_000L).coerceAtLeast(1L)
                val totalHours = totalMinutes / 60L
                val totalDays = totalHours / 24L
                when {
                    totalDays >= 1L -> "Expire dans ${totalDays}j"
                    totalHours >= 1L -> "Expire dans ${totalHours}h"
                    else -> "Expire dans ${totalMinutes}min"
                }
            }
        }
    }

    companion object {
        const val EXPIRING_SOON_WINDOW_MS: Long = 48L * 60L * 60L * 1000L
    }
}
