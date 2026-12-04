package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CheatCode
import com.example.ui.CheatWithGame
import com.example.ui.components.CheatCodeCard
import com.example.ui.theme.FavoriteRose
import com.example.ui.theme.NeonBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultSurface

@Composable
fun FavoritesScreen(
    favoriteItems: List<CheatWithGame>,
    nowMillis: Long,
    onCopyCode: (CheatCode) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteCustomCode: (String) -> Unit,
    onGameClick: (String) -> Unit,
    onExploreGamesClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
        ) {
            // Clean Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(FavoriteRose, NeonPurple),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Favorite,
                        contentDescription = null,
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column {
                    Text(
                        text = stringResource(R.string.nav_favorites),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                    val countLabel = when (favoriteItems.size) {
                        0 -> "Vos codes sauvegardés hors ligne"
                        1 -> "1 code enregistré hors ligne"
                        else -> "${favoriteItems.size} codes enregistrés hors ligne"
                    }
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }
            }

            if (favoriteItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = VaultSurface,
                        border = BorderStroke(1.dp, VaultBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            PixelHeartIllustration(
                                modifier = Modifier
                                    .padding(vertical = 8.dp)
                                    .testTag("empty_favorites_pixel_heart"),
                            )
                            Text(
                                text = stringResource(R.string.empty_favorites_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.empty_favorites_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Button(
                                onClick = onExploreGamesClick,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonPurple,
                                    contentColor = TextPrimary,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("explore_games_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.explore_games),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("favorites_list"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    items(
                        items = favoriteItems,
                        key = { it.cheat.id },
                    ) { item ->
                        CheatCodeCard(
                            cheat = item.cheat,
                            isFavorite = true,
                            onCopyCode = onCopyCode,
                            onToggleFavorite = onToggleFavorite,
                            nowMillis = nowMillis,
                            gameBadgeTitle = item.game.title,
                            onGameBadgeClick = { onGameClick(item.game.id) },
                            onDeleteCustomCode = onDeleteCustomCode,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PixelHeartIllustration(
    modifier: Modifier = Modifier,
) {
    val grid = listOf(
        "..XXX.XXX..",
        ".XXXXXXXXX.",
        "XXXXXXXXXXX",
        "XXXXXXXXXXX",
        ".XXXXXXXXX.",
        "..XXXXXXX..",
        "...XXXXX...",
        "....XXX....",
        ".....X.....",
    )
    val cols = 11
    val rows = grid.size
    val highlightPixels = setOf(2 to 1, 1 to 2)

    Box(
        modifier = modifier
            .size(120.dp)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        FavoriteRose.copy(alpha = 0.22f),
                        Color.Transparent,
                    ),
                ),
            )
            .semantics { contentDescription = "Cœur pixel" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier.size(width = 88.dp, height = 72.dp),
        ) {
            val pixelSize = minOf(size.width / cols, size.height / rows)
            val startX = (size.width - pixelSize * cols) / 2f
            val startY = (size.height - pixelSize * rows) / 2f

            for (y in 0 until rows) {
                val line = grid[y]
                for (x in 0 until cols) {
                    if (line[x] == 'X') {
                        val color = if ((x to y) in highlightPixels) {
                            TextPrimary.copy(alpha = 0.75f)
                        } else {
                            FavoriteRose
                        }
                        drawRect(
                            color = color,
                            topLeft = Offset(
                                x = startX + x * pixelSize,
                                y = startY + y * pixelSize,
                            ),
                            size = Size(pixelSize + 0.5f, pixelSize + 0.5f),
                        )
                    }
                }
            }
        }
    }
}

