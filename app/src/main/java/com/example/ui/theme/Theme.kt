package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val CheatVaultColorScheme = darkColorScheme(
    primary = NeonPurple,
    onPrimary = TextPrimary,
    primaryContainer = NeonPurpleDeep,
    onPrimaryContainer = TextPrimary,
    secondary = NeonBlue,
    onSecondary = VaultBg,
    secondaryContainer = NeonBlueContainer,
    onSecondaryContainer = NeonBlue,
    tertiary = ActiveEmerald,
    onTertiary = VaultBg,
    background = VaultBg,
    onBackground = TextPrimary,
    surface = VaultSurface,
    onSurface = TextPrimary,
    surfaceVariant = VaultSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = VaultBorder,
    outlineVariant = VaultBorderBright,
    error = FavoriteRose,
    onError = TextPrimary,
)

private val CheatVaultShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CheatVaultTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CheatVaultColorScheme,
        typography = Typography,
        shapes = CheatVaultShapes,
        content = content,
    )
}
