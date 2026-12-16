package com.travel.bahtanddong.ui.screens

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.travel.bahtanddong.data.*
import com.travel.bahtanddong.ui.adaptive.AdaptiveWindowState
import com.travel.bahtanddong.util.CalcUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BudgetScreen(
    appState: AppStateData,
    adaptive: AdaptiveWindowState,
    onUpdateBudgetSettings: (Double, Int) -> Unit,
    onAddCash: (TripCountry, Double) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onBuildCsv: () -> String
) {
    val context = LocalContext.current
    var filterCountry by remember { mutableStateOf<TripCountry?>(null) }
    var showBudgetDialog by remember { mutableStateOf(false) }
    var cashDialogCountry by remember { mutableStateOf<TripCountry?>(null) }

    val totalSpentEur = appState.expenses.sumOf { it.eurAmount }
    val thailandSpentEur = appState.expenses.filter { it.country == TripCountry.THAILAND }.sumOf { it.eurAmount }
    val vietnamSpentEur = appState.expenses.filter { it.country == TripCountry.VIETNAM }.sumOf { it.eurAmount }
    val remainingEur = (appState.tripBudgetEur - totalSpentEur).coerceAtLeast(0.0)
    val dailyTargetEur = if (appState.tripDays > 0) appState.tripBudgetEur / appState.tripDays else 25.0
    val progress = if (appState.tripBudgetEur > 0) (totalSpentEur / appState.tripBudgetEur).toFloat().coerceIn(0f, 1f) else 0f

    val summaryPane: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Google Wallet Style Hero Budget Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${appState.tripDays}-Day Trip Budget",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        FilledTonalIconButton(onClick = { showBudgetDialog = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit budget")
                        }
                    }

                    Text(
                        text = CalcUtils.formatEur(totalSpentEur),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "of ${CalcUtils.formatEur(appState.tripBudgetEur)}  •  ${CalcUtils.formatEur(remainingEur)} left",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )

                    Spacer(Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.45f)
                    )

                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Daily target: ${CalcUtils.formatEur(dailyTargetEur)}/day",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            "🇹🇭 ${CalcUtils.formatEur(thailandSpentEur)}  |  🇻🇳 ${CalcUtils.formatEur(vietnamSpentEur)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Physical Cash Wallet Tracker (THB & VND)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Physical Cash Wallet", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Log ATM withdrawals here. Cash expenses auto-deduct so you spend down Baht cleanly before Vietnam.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CashWalletPill(
                            country = TripCountry.THAILAND,
                            amount = appState.cashThb,
                            eurEquivalent = appState.cashThb / appState.thbPerEur,
                            modifier = Modifier.weight(1f),
                            onTopUp = { cashDialogCountry = TripCountry.THAILAND }
                        )
                        CashWalletPill(
                            country = TripCountry.VIETNAM,
                            amount = appState.cashVnd,
                            eurEquivalent = appState.cashVnd / appState.vndPerEur,
                            modifier = Modifier.weight(1f),
                            onTopUp = { cashDialogCountry = TripCountry.VIETNAM }
                        )
                    }
                }
            }

            // Category Breakdown
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Spending by Category", style = MaterialTheme.typography.titleMedium)
                    ExpenseCategory.entries.forEach { cat ->
                        val catEur = appState.expenses.filter { it.category == cat }.sumOf { it.eurAmount }
                        val ratio = if (totalSpentEur > 0) (catEur / totalSpentEur).toFloat() else 0f
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cat.label, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    CalcUtils.formatEur(catEur),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier.fillMaxWidth().height(6.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    val historyPane: @Composable () -> Unit = {
        val filtered = appState.expenses.filter { filterCountry == null || it.country == filterCountry }
        val dateFmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Expenses (${filtered.size})", style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(
                        onClick = {
                            val csv = onBuildCsv()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_SUBJECT, "Thailand & Vietnam Trip Expenses.csv")
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Export CSV"))
                        },
                        enabled = appState.expenses.isNotEmpty()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV")
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filterCountry == null,
                        onClick = { filterCountry = null },
                        label = { Text("All") }
                    )
                    FilterChip(
                        selected = filterCountry == TripCountry.THAILAND,
                        onClick = { filterCountry = TripCountry.THAILAND },
                        label = { Text("🇹🇭 Thailand") }
                    )
                    FilterChip(
                        selected = filterCountry == TripCountry.VIETNAM,
                        onClick = { filterCountry = TripCountry.VIETNAM },
                        label = { Text("🇻🇳 Vietnam") }
                    )
                }

                if (filtered.isEmpty()) {
                    Text(
                        "No expenses logged yet. Convert a price on the Convert tab and tap 'Log to Budget'.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    filtered.forEach { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.note.ifBlank { item.category.label },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "${item.country.flag} ${item.category.label} • ${item.paymentMethod.label} • ${dateFmt.format(Date(item.timestampMillis))}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        CalcUtils.formatEur(item.eurAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        "${item.country.symbol}${CalcUtils.formatLocal(item.localAmount, item.country == TripCountry.VIETNAM)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteExpense(item.id) }) {
                                    Icon(
                                        Icons.Rounded.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (adaptive.isDualPane) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { summaryPane() }
            Spacer(Modifier.width(adaptive.hingeWidthDp))
            Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { historyPane() }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            summaryPane()
            historyPane()
            Spacer(Modifier.height(12.dp))
        }
    }

    // Edit Budget Dialog
    if (showBudgetDialog) {
        var budgetText by remember { mutableStateOf(appState.tripBudgetEur.toInt().toString()) }
        var daysText by remember { mutableStateOf(appState.tripDays.toString()) }
        AlertDialog(
            onDismissRequest = { showBudgetDialog = false },
            title = { Text("Trip Budget Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Total Budget (EUR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = daysText,
                        onValueChange = { daysText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Trip Length (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val b = budgetText.toDoubleOrNull() ?: appState.tripBudgetEur
                    val d = (daysText.toIntOrNull() ?: appState.tripDays).coerceAtLeast(1)
                    onUpdateBudgetSettings(b, d)
                    showBudgetDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showBudgetDialog = false }) { Text("Cancel") }
            }
        )
    }

    // Add Cash Dialog
    cashDialogCountry?.let { country ->
        var amountText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { cashDialogCountry = null },
            title = { Text("Add ${country.code} Cash") },
            text = {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount in ${country.symbol} (e.g. ${if (country == TripCountry.THAILAND) "10000" else "2000000"})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0) onAddCash(country, amt)
                    cashDialogCountry = null
                }) { Text("Add Cash") }
            },
            dismissButton = {
                TextButton(onClick = { cashDialogCountry = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CashWalletPill(
    country: TripCountry,
    amount: Double,
    eurEquivalent: Double,
    modifier: Modifier = Modifier,
    onTopUp: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${country.flag} ${country.code}", style = MaterialTheme.typography.labelLarge)
                FilledTonalIconButton(
                    onClick = onTopUp,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add cash", modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "${country.symbol}${CalcUtils.formatLocal(amount, country == TripCountry.VIETNAM)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "≈ ${CalcUtils.formatEur(eurEquivalent)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
