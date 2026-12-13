package de.ronnyfriedland.ui.dialogs

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import de.ronnyfriedland.model.Entry
import de.ronnyfriedland.ui.theme.Muted
import de.ronnyfriedland.ui.theme.Surface
import de.ronnyfriedland.ui.theme.TextMain
import de.ronnyfriedland.ui.theme.readableFieldColors
import de.ronnyfriedland.ui.util.currentStorageDate
import de.ronnyfriedland.ui.util.fmt
import de.ronnyfriedland.ui.util.formatDate
import de.ronnyfriedland.ui.util.localized
import java.util.Locale

/** Dialog for recording a new training entry or editing an existing one. */
@Composable
fun EntryDialog(
    context: Context,
    initialEntry: Entry? = null,
    onDismiss: () -> Unit,
    onSave: (Double?, Int, Int) -> Unit
) {
    val locale = Locale.getDefault()
    val displayDate = remember(initialEntry, locale) {
        formatDate(initialEntry?.date ?: currentStorageDate(), locale)
    }
    var weight by remember(initialEntry) { mutableStateOf(initialEntry?.weight?.let { fmt(it) } ?: "") }
    var reps by remember(initialEntry) { mutableStateOf(initialEntry?.reps?.toString() ?: "") }
    var rounds by remember(initialEntry) { mutableStateOf(initialEntry?.rounds?.toString() ?: "") }
    var weightError by remember { mutableStateOf(false) }
    var repsError by remember { mutableStateOf(false) }
    var roundsError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Surface,
        title = { Text(localized(context, "entry_title"), color = TextMain) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "${localized(context, "date")}: $displayDate",
                    color = Muted
                )
                OutlinedTextField(
                    value = weight,
                    onValueChange = {
                        weight = it
                        weightError = false
                    },
                    label = { Text(localized(context, "weight_kg"), color = TextMain) },
                    singleLine = true,
                    isError = weightError,
                    supportingText = {
                        if (weightError) {
                            Text(localized(context, "please_weight"), color = Color(0xFFFF8A80))
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = readableFieldColors()
                )
                OutlinedTextField(
                    value = reps,
                    onValueChange = {
                        reps = it
                        repsError = false
                    },
                    label = { Text(localized(context, "reps"), color = TextMain) },
                    singleLine = true,
                    isError = repsError,
                    supportingText = {
                        if (repsError) {
                            Text(localized(context, "please_reps"), color = Color(0xFFFF8A80))
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = readableFieldColors()
                )
                OutlinedTextField(
                    value = rounds,
                    onValueChange = {
                        rounds = it
                        roundsError = false
                    },
                    label = { Text(localized(context, "rounds"), color = TextMain) },
                    singleLine = true,
                    isError = roundsError,
                    supportingText = {
                        if (roundsError) {
                            Text(localized(context, "please_rounds"), color = Color(0xFFFF8A80))
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = readableFieldColors()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val w = weight.replace(',', '.').trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                val r = reps.toIntOrNull()
                val ro = rounds.toIntOrNull()
                val isWeightValid = weight.isBlank() || (w != null && w >= 0)
                val isRepsValid = r != null && r >= 0
                val isRoundsValid = rounds.isBlank() || (ro != null && ro >= 1)

                weightError = !isWeightValid
                repsError = !isRepsValid
                roundsError = !isRoundsValid

                if (isWeightValid && r != null && r >= 0 && isRoundsValid) {
                    onSave(w, r, (ro ?: 1).coerceAtLeast(1))
                }
            }) {
                Text(localized(context, "save"), color = Color(0xFF8BC6A0))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(localized(context, "cancel"), color = Muted)
            }
        }
    )
}
