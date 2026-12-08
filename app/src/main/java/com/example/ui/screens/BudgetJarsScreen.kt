package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.MoneyJarEntity
import com.example.data.local.TransactionType
import com.example.domain.util.IndianCurrencyFormatter
import com.example.ui.components.*
import com.example.ui.theme.LocalExtendedGoldColors
import com.example.ui.viewmodel.DhanvarshaUiState
import java.util.Calendar
import kotlin.math.roundToInt

@Composable
fun BudgetJarsScreen(
    state: DhanvarshaUiState,
    onUpdateJar: (MoneyJarEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val gold = LocalExtendedGoldColors.current
    val privacy = state.preferences.privacyShieldEnabled
    var editingJar by remember { mutableStateOf<MoneyJarEntity?>(null) }

    val totalPercent = state.spaceJars.sumOf { it.allocationPercent }
    val monthStart = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    val monthlyExpensesByJar = remember(state.spaceTransactions) {
        state.spaceTransactions
            .filter { it.type == TransactionType.EXPENSE.name && it.dateMillis >= monthStart }
            .groupBy { it.jarCode }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
    }
    val baseIncome = state.thisMonthIncome

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("budget_jars_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GoldenSurfaceCard(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                borderColor = gold.goldAccent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("9 मनी जार्स बजट सिस्टम", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "माह की आय: ${IndianCurrencyFormatter.format(baseIncome, privacy)} • कुल आवंटन: ${totalPercent.roundToInt()}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (totalPercent.roundToInt() == 100) gold.incomeColor else gold.overdraftColor
                        )
                    }
                    Icon(Icons.Filled.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp))
                }
            }
        }

        items(state.spaceJars, key = { it.id }) { jar ->
            val allocated = if (jar.monthlyBudgetLimit > 0.0) jar.monthlyBudgetLimit else (baseIncome * jar.allocationPercent / 100.0)
            val spent = monthlyExpensesByJar[jar.code] ?: 0.0
            val progress = if (allocated > 0.0) (spent / allocated).toFloat().coerceIn(0f, 1f) else 0f
            val isOver = allocated > 0.0 && spent > allocated

            GoldenSurfaceCard(
                onClick = { editingJar = jar },
                borderColor = if (isOver) gold.expenseColor else MaterialTheme.colorScheme.outline
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${jar.hindiName} • ${jar.name}", style = MaterialTheme.typography.titleMedium)
                        Text(jar.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${jar.allocationPercent.roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        IconButton(onClick = { editingJar = jar }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit jar", modifier = Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = if (isOver) gold.expenseColor else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "खर्च: ${IndianCurrencyFormatter.format(spent, privacy)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isOver) gold.expenseColor else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "लक्ष्य/बजट: ${IndianCurrencyFormatter.format(allocated, privacy)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    editingJar?.let { jar ->
        var percent by remember(jar) { mutableFloatStateOf(jar.allocationPercent.toFloat()) }
        var customLimit by remember(jar) { mutableDoubleStateOf(jar.monthlyBudgetLimit) }

        AlertDialog(
            onDismissRequest = { editingJar = null },
            title = { Text("${jar.hindiName} संपादित करें") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("आवंटन प्रतिशत: ${percent.roundToInt()}%", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = percent,
                        onValueChange = { percent = it },
                        valueRange = 0f..70f,
                        steps = 69
                    )
                    GoldenAmountField(
                        label = "कस्टम मासिक सीमा (₹) — 0 रखने पर आय का % लागू होगा",
                        value = customLimit,
                        onValueChange = { customLimit = it },
                        testTag = "jar_limit_field"
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateJar(jar.copy(allocationPercent = percent.roundToInt().toDouble(), monthlyBudgetLimit = customLimit))
                    editingJar = null
                }) { Text("अपडेट करें") }
            },
            dismissButton = { TextButton(onClick = { editingJar = null }) { Text("रद्द करें") } }
        )
    }
}
