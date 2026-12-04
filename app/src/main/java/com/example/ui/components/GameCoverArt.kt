package com.example.ui.components

import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsBasketball
import androidx.compose.material.icons.filled.Stars
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.GameVisualStyle
import com.example.network.RawgRepository
import com.example.ui.theme.VaultBg

@Composable
fun GameCoverImage(
    imageUrl: String?,
    contentDescription: String,
    visualStyle: GameVisualStyle,
    primaryAccent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier,
    onImageLoadError: ((String) -> Unit)? = null,
) {
    Box(modifier = modifier) {
        // Local bundled cover artwork as instant & offline-safe fallback
        GameCoverArt(
            visualStyle = visualStyle,
            primaryAccent = primaryAccent,
            secondaryAccent = secondaryAccent,
            modifier = Modifier.fillMaxSize(),
        )

        if (!imageUrl.isNullOrBlank()) {
            val context = LocalContext.current
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .addHeader("User-Agent", RawgRepository.USER_AGENT)
                    .crossfade(true)
                    .listener(
                        onError = { _, result ->
                            val msg = "Erreur image media.rawg.io : ${result.throwable.message ?: "chargement impossible"}"
                            Log.e("GameCoverImage", "$msg ($imageUrl)", result.throwable)
                            onImageLoadError?.invoke(msg)
                        },
                    )
                    .build(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                error = {
                    // Local cover remains displayed cleanly on failure
                },
            )
        }
    }
}

@Composable
fun GameCoverArt(
    visualStyle: GameVisualStyle,
    primaryAccent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier,
) {
    @DrawableRes val coverRes: Int? = when (visualStyle) {
        GameVisualStyle.GTA_V -> R.drawable.img_cover_gta_v
        GameVisualStyle.GTA_SA -> R.drawable.img_cover_gta_sa
        GameVisualStyle.FREE_FIRE -> R.drawable.img_cover_free_fire
        GameVisualStyle.ROBLOX -> R.drawable.img_cover_roblox
        GameVisualStyle.EA_FC -> R.drawable.img_cover_ea_fc
        GameVisualStyle.RDR2 -> R.drawable.img_cover_rdr2
        else -> null
    }

    val coverDescription = when (visualStyle) {
        GameVisualStyle.GTA_V -> "Jaquette de GTA V"
        GameVisualStyle.GTA_SA -> "Jaquette de GTA San Andreas"
        GameVisualStyle.FREE_FIRE -> "Jaquette de Free Fire"
        GameVisualStyle.ROBLOX -> "Jaquette de Roblox"
        GameVisualStyle.EA_FC -> "Jaquette de EA Sports FC"
        GameVisualStyle.RDR2 -> "Jaquette de Red Dead Redemption 2"
        GameVisualStyle.MINECRAFT -> "Jaquette de Minecraft"
        GameVisualStyle.FORTNITE -> "Jaquette de Fortnite"
        GameVisualStyle.GENSHIN -> "Jaquette de Genshin Impact"
        GameVisualStyle.SIMS_4 -> "Jaquette de Les Sims 4"
        GameVisualStyle.ROCKET_LEAGUE -> "Jaquette de Rocket League"
        GameVisualStyle.COD_WARZONE -> "Jaquette de Call of Duty: Warzone"
        GameVisualStyle.SKYRIM -> "Jaquette de Skyrim"
        GameVisualStyle.CYBERPUNK -> "Jaquette de Cyberpunk 2077"
        GameVisualStyle.PUBG_MOBILE -> "Jaquette de PUBG Mobile"
        GameVisualStyle.BRAWL_STARS -> "Jaquette de Brawl Stars"
        GameVisualStyle.NBA_2K -> "Jaquette de NBA 2K25"
        GameVisualStyle.WITCHER_3 -> "Jaquette de The Witcher 3"
        GameVisualStyle.CS2 -> "Jaquette de Counter-Strike 2"
        GameVisualStyle.HONKAI_SR -> "Jaquette de Honkai: Star Rail"
        GameVisualStyle.GTA_IV -> "Jaquette de GTA IV"
    }

    Box(
        modifier = modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    VaultBg,
                    primaryAccent.copy(alpha = 0.28f),
                    secondaryAccent.copy(alpha = 0.22f),
                ),
            ),
        ),
    ) {
        if (coverRes != null) {
            Image(
                painter = painterResource(id = coverRes),
                contentDescription = coverDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val emblem = when (visualStyle) {
                GameVisualStyle.MINECRAFT -> Icons.Filled.ViewInAr
                GameVisualStyle.FORTNITE -> Icons.Filled.Bolt
                GameVisualStyle.GENSHIN -> Icons.Filled.AutoAwesome
                GameVisualStyle.SIMS_4 -> Icons.Filled.Home
                GameVisualStyle.ROCKET_LEAGUE -> Icons.Filled.DirectionsCar
                GameVisualStyle.COD_WARZONE -> Icons.Filled.GpsFixed
                GameVisualStyle.SKYRIM -> Icons.Filled.Shield
                GameVisualStyle.CYBERPUNK -> Icons.Filled.Memory
                GameVisualStyle.PUBG_MOBILE -> Icons.Filled.MilitaryTech
                GameVisualStyle.BRAWL_STARS -> Icons.Filled.Stars
                GameVisualStyle.NBA_2K -> Icons.Filled.SportsBasketball
                GameVisualStyle.WITCHER_3 -> Icons.Filled.Shield
                GameVisualStyle.CS2 -> Icons.Filled.GpsFixed
                GameVisualStyle.HONKAI_SR -> Icons.Filled.AutoAwesome
                GameVisualStyle.GTA_IV -> Icons.Filled.DirectionsCar
                else -> Icons.Filled.Shield
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.4f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryAccent.copy(alpha = 0.45f),
                            secondaryAccent.copy(alpha = 0.16f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = size.minDimension * 0.58f,
                    ),
                    radius = size.minDimension * 0.58f,
                    center = center,
                )
                drawCircle(
                    color = primaryAccent.copy(alpha = 0.32f),
                    radius = size.minDimension * 0.28f,
                    center = center,
                    style = Stroke(width = 3f),
                )
                drawCircle(
                    color = secondaryAccent.copy(alpha = 0.25f),
                    radius = size.minDimension * 0.4f,
                    center = center,
                    style = Stroke(width = 1.5f),
                )
            }

            Icon(
                imageVector = emblem,
                contentDescription = coverDescription,
                tint = primaryAccent.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp),
            )
        }
    }
}
