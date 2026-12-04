package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameInfo
import com.example.model.Platform
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.TabActiveLavender
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VaultBg
import com.example.ui.theme.VaultBorder
import com.example.ui.theme.VaultSurface
import com.example.ui.theme.WarningAmber

private enum class ExpirationOption(val label: String, val durationMillis: Long?) {
    NONE("Aucune", null),
    FIVE_MIN("5 min", 5L * 60_000L),
    ONE_DAY("24h", 24L * 3_600_000L),
    SEVEN_DAYS("7 jours", 7L * 24L * 3_600_000L),
}

@Composable
fun AddCheatCodeDialog(
    games: List<GameInfo>,
    initialGameId: String?,
    onDismiss: () -> Unit,
    onSaveCode: (
        gameId: String,
        effectName: String,
        code: String,
        platform: Platform,
        category: String,
        hint: String,
        expiresAtMillis: Long?,
    ) -> Unit,
) {
    val defaultGame = remember(initialGameId, games) {
        games.firstOrNull { it.id == initialGameId } ?: games.first()
    }
    var selectedGameId by remember { mutableStateOf(defaultGame.id) }
    var effectName by remember { mutableStateOf("") }
    var codeValue by remember { mutableStateOf("") }
    var selectedPlatform by remember {
        mutableStateOf(defaultGame.platforms.firstOrNull() ?: Platform.PC)
    }
    var selectedExpiration by remember { mutableStateOf(ExpirationOption.NONE) }
    var category by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }

    val canSave = effectName.trim().isNotEmpty() && codeValue.trim().isNotEmpty()
    val selectablePlatforms = remember { Platform.entries.filter { it != Platform.ALL } }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = VaultBg,
        unfocusedContainerColor = VaultBg,
        focusedBorderColor = TabActiveLavender,
        unfocusedBorderColor = VaultBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = TabActiveLavender,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VaultSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.add_code_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "Enregistré localement sur cet appareil",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (initialGameId == null) {
                    Text(
                        text = "Jeu",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp),
                    ) {
                        items(games, key = { it.id }) { game ->
                            val selected = game.id == selectedGameId
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(role = Role.RadioButton) {
                                        selectedGameId = game.id
                                    },
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) TabActiveLavender.copy(alpha = 0.2f) else VaultBg,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) TabActiveLavender else VaultBorder,
                                ),
                            ) {
                                Text(
                                    text = game.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) TabActiveLavender else TextSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = effectName,
                    onValueChange = { effectName = it },
                    label = { Text("Effet du code", color = TextSecondary) },
                    placeholder = { Text("Ex: Munitions infinies", color = TextMuted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_code_effect_input"),
                )

                OutlinedTextField(
                    value = codeValue,
                    onValueChange = { codeValue = it },
                    label = { Text("Code ou combinaison", color = TextSecondary) },
                    placeholder = { Text("Ex: FULLCLIP", color = TextMuted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_code_value_input"),
                )

                Text(
                    text = "Plateforme",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    selectablePlatforms.forEach { platform ->
                        val selected = selectedPlatform == platform
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.RadioButton) { selectedPlatform = platform },
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) TabActiveLavender.copy(alpha = 0.2f) else VaultBg,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) TabActiveLavender else VaultBorder,
                            ),
                        ) {
                            Text(
                                text = platform.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) TabActiveLavender else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            )
                        }
                    }
                }

                Text(
                    text = "Alerte d'expiration",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpirationOption.entries.forEach { option ->
                        val selected = selectedExpiration == option
                        val activeColor = if (option == ExpirationOption.NONE) TabActiveLavender else WarningAmber
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.RadioButton) { selectedExpiration = option }
                                .testTag("expiration_option_${option.name}"),
                            shape = RoundedCornerShape(999.dp),
                            color = if (selected) activeColor.copy(alpha = 0.18f) else VaultBg,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) activeColor else VaultBorder,
                            ),
                        ) {
                            Text(
                                text = option.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) activeColor else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Catégorie (optionnel)", color = TextSecondary) },
                    placeholder = { Text("Ex: Survie, Récompense", color = TextMuted) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = hint,
                    onValueChange = { hint = it },
                    label = { Text("Astuce (optionnel)", color = TextSecondary) },
                    placeholder = { Text("Où saisir ce code en jeu", color = TextMuted) },
                    maxLines = 2,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val expiresAtMillis = selectedExpiration.durationMillis?.let {
                        System.currentTimeMillis() + it
                    }
                    onSaveCode(
                        selectedGameId,
                        effectName,
                        codeValue,
                        selectedPlatform,
                        category,
                        hint,
                        expiresAtMillis,
                    )
                },
                enabled = canSave,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonPurple,
                    contentColor = TextPrimary,
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_custom_code_button"),
            ) {
                Text(
                    text = "Enregistrer",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text("Annuler", color = TextSecondary)
            }
        },
    )
}
