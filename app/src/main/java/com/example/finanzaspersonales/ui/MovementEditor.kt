package com.example.finanzaspersonales.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.finanzaspersonales.data.*
import java.time.LocalDate

private const val MILLIS_PER_DAY = 86_400_000L
private val amountSyntax = Regex("[0-9]{1,9}([.,][0-9]{1,2})?")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MovementEditor(movement: Movement?, busy: Boolean, save: (Movement) -> Unit) {
    var amount by rememberSaveable {
        mutableStateOf(movement?.let { java.math.BigDecimal.valueOf(it.cents, 2).toPlainString() }.orEmpty())
    }
    var kind by rememberSaveable { mutableStateOf(movement?.kind ?: Kind.EXPENSE) }
    var category by rememberSaveable { mutableStateOf(movement?.category) }
    var epochDay by rememberSaveable { mutableStateOf(movement?.epochDay ?: LocalDate.now().toEpochDay()) }
    var note by rememberSaveable { mutableStateOf(movement?.note.orEmpty()) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    var categoriesOpen by remember { mutableStateOf(false) }
    val parsedCents = amount.trim().takeIf { amountSyntax.matches(it) }
        ?.replace(',', '.')?.toBigDecimal()?.movePointRight(2)?.longValueExact()
        ?.takeIf { it > 0L }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Panel {
            Text("Tipo de movimiento", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Kind.entries.forEach { option ->
                    FilterChip(
                        selected = kind == option, enabled = !busy,
                        onClick = { if (kind != option) { kind = option; category = null } },
                        label = { Text(option.label) }
                    )
                }
            }
            OutlinedTextField(
                value = amount, onValueChange = { if (it.length <= 13) amount = it },
                modifier = Modifier.fillMaxWidth(), enabled = !busy,
                label = { Text("Monto (S/)") }, placeholder = { Text("0,00") },
                singleLine = true, isError = submitted && parsedCents == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                supportingText = {
                    if (submitted && parsedCents == null) Text("Ingresa un monto positivo con hasta dos decimales.")
                }
            )
            Text("Categoría", style = MaterialTheme.typography.titleMedium)
            Box {
                OutlinedButton(onClick = { categoriesOpen = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(category?.label ?: "Elegir categoría", Modifier.weight(1f))
                    Icon(Icons.Default.ExpandMore, null)
                }
                DropdownMenu(expanded = categoriesOpen, onDismissRequest = { categoriesOpen = false }) {
                    Category.entries.filter { it.kind == kind }.forEach { selected ->
                        DropdownMenuItem(
                            text = { Text(selected.label) },
                            leadingIcon = { CategoryIcon(selected) },
                            onClick = { category = selected; categoriesOpen = false }
                        )
                    }
                }
            }
            if (submitted && category == null) Text("Selecciona una categoría.", color = MaterialTheme.colorScheme.error)
            Text("Fecha", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { calendarOpen = true }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(dayLabel(epochDay), Modifier.weight(1f))
                Icon(Icons.Default.CalendarMonth, null)
            }
            OutlinedTextField(
                value = note, onValueChange = { if (it.length <= 200) note = it },
                modifier = Modifier.fillMaxWidth(), enabled = !busy,
                label = { Text("Nota (opcional)") }, minLines = 2, maxLines = 4,
                supportingText = { Text("${note.length}/200") }
            )
        }
        Button(
            enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            onClick = {
                submitted = true
                val selected = category
                if (parsedCents != null && selected != null) {
                    save(Movement(movement?.id ?: 0L, parsedCents, selected, epochDay, note.trim()))
                }
            }
        ) { Text(if (busy) "Guardando…" else "Guardar movimiento") }
    }

    if (calendarOpen) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = epochDay * MILLIS_PER_DAY)
        DatePickerDialog(
            onDismissRequest = { calendarOpen = false },
            confirmButton = {
                TextButton(
                    enabled = picker.selectedDateMillis != null,
                    onClick = {
                        picker.selectedDateMillis?.let { epochDay = Math.floorDiv(it, MILLIS_PER_DAY) }
                        calendarOpen = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { calendarOpen = false }) { Text("Cancelar") } }
        ) { DatePicker(state = picker, title = null, headline = null, showModeToggle = false) }
    }
}
