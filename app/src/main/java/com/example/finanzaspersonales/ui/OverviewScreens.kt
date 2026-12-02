package com.example.finanzaspersonales.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.finanzaspersonales.data.*
import com.example.finanzaspersonales.ui.theme.*
import java.time.YearMonth

@Composable
internal fun Dashboard(rows: List<Movement>, onAll: () -> Unit, onEdit: (Long) -> Unit) {
    val month = YearMonth.now()
    val period = rows.forMonth(month)
    val balance = rows.total(Kind.INCOME) - rows.total(Kind.EXPENSE)
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Pine, Fern)), RoundedCornerShape(26.dp)
                ).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.AccountBalanceWallet, null, tint = Lime)
                Text("Balance total", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(money(balance), color = Color.White, style = MaterialTheme.typography.headlineLarge)
            }
        }
        item { Text(monthLabel(month), style = MaterialTheme.typography.titleLarge) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f)) { TotalCard(Kind.INCOME, period.total(Kind.INCOME)) }
                Box(Modifier.weight(1f)) { TotalCard(Kind.EXPENSE, period.total(Kind.EXPENSE)) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Movimientos recientes", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onAll) { Text("Ver todos") }
            }
        }
        if (rows.isEmpty()) item { EmptyPanel("Sin movimientos", "Usa el botón + para registrar tu primer movimiento.") }
        items(rows.take(5), key = { it.id }) { MovementRow(it, { onEdit(it.id) }) }
    }
}

@Composable
private fun TotalCard(kind: Kind, cents: Long) {
    val income = kind == Kind.INCOME
    val color = if (income) Fern else Brick
    Panel {
        Icon(if (income) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward, null, tint = color)
        Text(if (income) "Ingresos" else "Gastos", color = Muted)
        Text(money(cents), color = color, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
internal fun MovementsScreen(rows: List<Movement>, busy: Boolean, edit: (Long) -> Unit, delete: (Movement) -> Unit) {
    var filter by rememberSaveable { mutableStateOf<Kind?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    val filtered = rows.filter { filter == null || it.kind == filter }
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(null to "Todos", Kind.INCOME to "Ingresos", Kind.EXPENSE to "Gastos").forEach { (kind, label) ->
                    FilterChip(selected = filter == kind, onClick = { filter = kind }, label = { Text(label) })
                }
            }
        }
        if (filtered.isEmpty()) item { EmptyPanel("Sin movimientos", "No hay registros para este filtro.") }
        items(filtered, key = { it.id }) { movement ->
            MovementRow(movement, { edit(movement.id) }, { if (!busy) deleteId = movement.id })
        }
    }
    rows.firstOrNull { it.id == deleteId }?.let { movement ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            title = { Text("¿Eliminar movimiento?") },
            text = { Text("Se eliminará el registro de ${movement.category.label} por ${money(movement.cents)}.") },
            confirmButton = { TextButton(enabled = !busy, onClick = { deleteId = null; delete(movement) }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
internal fun ReportsScreen(rows: List<Movement>) {
    var monthOffset by rememberSaveable { mutableStateOf(0) }
    val month = YearMonth.now().plusMonths(monthOffset.toLong())
    val period = rows.forMonth(month)
    val income = period.total(Kind.INCOME)
    val expense = period.total(Kind.EXPENSE)
    val comparison = maxOf(income, expense)
    val expenseByCategory = period.filter { it.kind == Kind.EXPENSE }
        .groupBy { it.category }.mapValues { (_, movements) -> movements.sumOf { it.cents } }
        .entries.sortedByDescending { it.value }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Panel {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { monthOffset-- }) { Icon(Icons.Default.ChevronLeft, "Mes anterior") }
                    Text(monthLabel(month), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    IconButton(onClick = { monthOffset++ }) { Icon(Icons.Default.ChevronRight, "Mes siguiente") }
                }
                Text("Balance del mes", color = Muted)
                Text(money(income - expense), style = MaterialTheme.typography.headlineLarge)
            }
        }
        item {
            Panel {
                Text("Ingresos y gastos", style = MaterialTheme.typography.titleLarge)
                ReportBar("Ingresos", income, comparison, Fern)
                ReportBar("Gastos", expense, comparison, Brick)
            }
        }
        item {
            if (expenseByCategory.isEmpty()) {
                EmptyPanel("Sin gastos este mes", "La distribución por categoría aparecerá al registrar un gasto.")
            } else {
                Panel {
                    Text("Gastos por categoría", style = MaterialTheme.typography.titleLarge)
                    expenseByCategory.forEach { (category, cents) ->
                        ReportBar(category.label, cents, expense, Fern)
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportBar(label: String, cents: Long, max: Long, color: Color) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        Text(money(cents), style = MaterialTheme.typography.labelLarge)
    }
    Canvas(Modifier.fillMaxWidth().height(10.dp)) {
        val radius = CornerRadius(size.height / 2)
        drawRoundRect(Moss, cornerRadius = radius)
        if (max > 0 && cents > 0) {
            drawRoundRect(color, size = Size(size.width * (cents.toDouble() / max).toFloat(), size.height),
                cornerRadius = radius)
        }
    }
}

@Composable
internal fun CategoriesScreen(rows: List<Movement>) {
    val counts = rows.groupingBy { it.category }.eachCount()
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Kind.entries.forEach { kind ->
            item { Text(if (kind == Kind.INCOME) "Ingresos" else "Gastos", style = MaterialTheme.typography.titleLarge) }
            items(Category.entries.filter { it.kind == kind }, key = { it.name }) { category ->
                Panel {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CategoryIcon(category)
                        Column {
                            val count = counts[category] ?: 0
                            Text(category.label, style = MaterialTheme.typography.titleMedium)
                            Text(if (count == 1) "1 movimiento" else "$count movimientos", color = Muted)
                        }
                    }
                }
            }
        }
    }
}
