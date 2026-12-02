package com.example.finanzaspersonales.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.finanzaspersonales.data.*
import com.example.finanzaspersonales.ui.theme.*
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

internal val SpanishPeru = Locale("es", "PE")
private val dayFormat = DateTimeFormatter.ofPattern("d MMM yyyy", SpanishPeru)
private val monthFormat = DateTimeFormatter.ofPattern("MMMM yyyy", SpanishPeru)

internal fun money(cents: Long): String = NumberFormat.getCurrencyInstance(SpanishPeru).apply {
    currency = Currency.getInstance("PEN")
}.format(BigDecimal.valueOf(cents, 2))

internal fun monthLabel(month: YearMonth): String =
    month.format(monthFormat).replaceFirstChar { it.titlecase(SpanishPeru) }

internal fun dayLabel(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dayFormat)

internal fun List<Movement>.forMonth(month: YearMonth): List<Movement> =
    filter { it.epochDay in month.atDay(1).toEpochDay()..month.atEndOfMonth().toEpochDay() }

internal fun List<Movement>.total(kind: Kind): Long = filter { it.kind == kind }.sumOf { it.cents }

@Composable
internal fun CategoryIcon(category: Category) {
    val image = when (category) {
        Category.SALARY -> Icons.Default.Payments
        Category.FREELANCE -> Icons.Default.Work
        Category.FOOD -> Icons.Default.Restaurant
        Category.TRANSPORT -> Icons.Default.DirectionsBus
        Category.LEISURE -> Icons.Default.Movie
        Category.HOME -> Icons.Default.Home
        Category.HEALTH -> Icons.Default.Favorite
    }
    Box(
        Modifier.size(44.dp).background(if (category.kind == Kind.INCOME) Moss else Paper, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(image, null, tint = Fern, modifier = Modifier.size(22.dp))
    }
}

@Composable
internal fun MovementRow(movement: Movement, onOpen: () -> Unit, onDelete: (() -> Unit)? = null) {
    val income = movement.kind == Kind.INCOME
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = if (onDelete == null) 12.dp else 4.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CategoryIcon(movement.category)
            Column(Modifier.weight(1f)) {
                Text(movement.category.label, style = MaterialTheme.typography.titleMedium,
                    maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(dayLabel(movement.epochDay), style = MaterialTheme.typography.labelMedium, color = Muted)
                if (movement.note.isNotBlank()) {
                    Text(movement.note, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
            Text((if (income) "+" else "−") + money(movement.cents),
                color = if (income) Fern else Brick, style = MaterialTheme.typography.labelLarge)
            if (onDelete != null) IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, "Eliminar movimiento", tint = Muted)
            }
        }
    }
}

@Composable
internal fun EmptyPanel(title: String, detail: String) {
    Panel {
        Icon(Icons.AutoMirrored.Filled.ReceiptLong, null, tint = Fern)
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(detail, color = Muted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content)
    }
}
