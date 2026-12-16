package com.travel.bahtanddong.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.travel.bahtanddong.data.*
import com.travel.bahtanddong.ui.adaptive.AdaptiveWindowState
import com.travel.bahtanddong.util.CalcUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertScreen(
    appState: AppStateData,
    adaptive: AdaptiveWindowState,
    selectedCountry: TripCountry,
    onSelectCountry: (TripCountry) -> Unit,
    isRefreshingRates: Boolean,
    onRefreshRates: () -> Unit,
    onUpdateFxMarkup: (Double) -> Unit,
    onLogExpense: (TripCountry, Double, Double, ExpenseCategory, PaymentMethod, String) -> Unit
) {
    var expression by remember { mutableStateOf("") }
    var vndShorthandK by remember { mutableStateOf(false) }
    var discountPercent by remember { mutableStateOf(0) }
    var atmWithdrawThb by remember { mutableStateOf(20000.0) }
    var showLogSheet by remember { mutableStateOf(false) }

    val baseRate = if (selectedCountry == TripCountry.THAILAND) appState.thbPerEur else appState.vndPerEur
    val rawAmount = CalcUtils.evaluateExpression(expression)
    val effectiveLocal = (if (selectedCountry == TripCountry.VIETNAM && vndShorthandK) rawAmount * 1000.0 else rawAmount) *
        (1.0 - discountPercent / 100.0)
    val eurWithMarkup = if (baseRate > 0) (effectiveLocal / baseRate) * (1.0 + appState.fxMarkupPercent / 100.0) else 0.0

    fun appendToken(token: String) {
        if (expression.length >= 18) return
        expression += token
    }

    val converterDisplayCard: @Composable () -> Unit = {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Google-style Segmented Country Switcher
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    TripCountry.entries.forEachIndexed { index, country ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index, TripCountry.entries.size),
                            selected = selectedCountry == country,
                            onClick = {
                                onSelectCountry(country)
                                expression = ""
                                discountPercent = 0
                            },
                            label = {
                                Text(
                                    "${country.flag}  ${country.code} (${country.symbol})",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Rate Pill + Offline Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "€1 = ${selectedCountry.symbol}${CalcUtils.formatLocal(baseRate, selectedCountry == TripCountry.VIETNAM)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = appState.rateUpdatedLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalIconButton(
                        onClick = onRefreshRates,
                        enabled = !isRefreshingRates
                    ) {
                        if (isRefreshingRates) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh rates")
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Expression & Local Input
                Text(
                    text = if (expression.isEmpty()) "${selectedCountry.symbol} 0"
                    else "${selectedCountry.symbol} $expression" +
                        (if (selectedCountry == TripCountry.VIETNAM && vndShorthandK) "k" else "") +
                        (if (discountPercent > 0) " (−$discountPercent%)" else ""),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Hero Euro Result
                Text(
                    text = CalcUtils.formatEur(eurWithMarkup),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )

                if (appState.fxMarkupPercent > 0) {
                    Text(
                        text = "Includes +${appState.fxMarkupPercent}% bank FX markup",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Quick Modifier Chips (VND k mode, Haggling Discounts, FX Fee)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (selectedCountry == TripCountry.VIETNAM) {
                        FilterChip(
                            selected = vndShorthandK,
                            onClick = { vndShorthandK = !vndShorthandK },
                            label = { Text("k = ,000") }
                        )
                    }
                    listOf(10, 20, 30).forEach { pct ->
                        FilterChip(
                            selected = discountPercent == pct,
                            onClick = { discountPercent = if (discountPercent == pct) 0 else pct },
                            label = { Text("-$pct%") }
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Primary Google Pill CTA: Log Expense
                Button(
                    onClick = { showLogSheet = true },
                    enabled = effectiveLocal > 0.0,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = CircleShape
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Log ${CalcUtils.formatEur(eurWithMarkup)} to Budget")
                }
            }
        }
    }

    val keypadBlock: @Composable () -> Unit = {
        GoogleCalculatorKeypad(
            isVietnam = selectedCountry == TripCountry.VIETNAM,
            onKey = { key ->
                when (key) {
                    "C" -> {
                        expression = ""
                        discountPercent = 0
                    }
                    "BS" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                    "=" -> {
                        if (rawAmount > 0) {
                            expression = if (rawAmount % 1.0 == 0.0) rawAmount.toLong().toString()
                            else String.format(java.util.Locale.US, "%.2f", rawAmount)
                        }
                    }
                    else -> appendToken(key)
                }
            }
        )
    }

    val referenceAndToolsPane: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // FX Card Fee Markup Selector
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Card / Bank FX Fee", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Toggle markup to see real cost on non-zero-fee cards",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0.0, 1.5, 2.0, 3.0).forEach { pct ->
                            FilterChip(
                                selected = appState.fxMarkupPercent == pct,
                                onClick = { onUpdateFxMarkup(pct) },
                                label = { Text(if (pct == 0.0) "0% Mid" else "+$pct%") }
                            )
                        }
                    }
                }
            }

            // Quick Reference Cheat Sheet
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "Quick Cheat Sheet (${selectedCountry.code} → EUR)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(10.dp))
                    val presets = if (selectedCountry == TripCountry.THAILAND) {
                        listOf(20.0, 50.0, 100.0, 200.0, 500.0, 1000.0)
                    } else {
                        listOf(10000.0, 20000.0, 50000.0, 100000.0, 200000.0, 500000.0)
                    }
                    presets.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { amt ->
                                val eur = (amt / baseRate) * (1.0 + appState.fxMarkupPercent / 100.0)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable {
                                            vndShorthandK = false
                                            expression = amt.toLong().toString()
                                        },
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${selectedCountry.symbol}${CalcUtils.formatLocal(amt, selectedCountry == TripCountry.VIETNAM)}",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            CalcUtils.formatEur(eur),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Thailand 220 THB ATM Fee Calculator
            if (selectedCountry == TripCountry.THAILAND) {
                val feeThb = 220.0
                val feePct = (feeThb / atmWithdrawThb) * 100.0
                val totalEur = ((atmWithdrawThb + feeThb) / appState.thbPerEur) * (1.0 + appState.fxMarkupPercent / 100.0)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.LocalAtm,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Thai ATM Fee Optimizer (฿220 flat)", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(5000.0, 10000.0, 20000.0, 30000.0).forEach { amt ->
                                FilterChip(
                                    selected = atmWithdrawThb == amt,
                                    onClick = { atmWithdrawThb = amt },
                                    label = { Text("฿${(amt / 1000).toInt()}k") }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Withdrawing ฿${CalcUtils.formatLocal(atmWithdrawThb, false)} + ฿220 fee costs ~${CalcUtils.formatEur(totalEur)} (${String.format(java.util.Locale.US, "%.1f", feePct)}% fee overhead).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Fold 8 Posture-Aware Layout
    when {
        adaptive.isFlexMode -> {
            // Flex Mode Tabletop: Display on Top Half, Keypad on Bottom Half
            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    converterDisplayCard()
                }
                Spacer(Modifier.height(adaptive.hingeHeightDp))
                Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                    keypadBlock()
                }
            }
        }
        adaptive.isDualPane -> {
            // Unfolded 4:3 Dual-Pane with Hinge-Safe Center Gutter
            Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    converterDisplayCard()
                    keypadBlock()
                }
                Spacer(Modifier.width(adaptive.hingeWidthDp))
                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    referenceAndToolsPane()
                }
            }
        }
        else -> {
            // Compact Cover Screen (10:16)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                converterDisplayCard()
                keypadBlock()
                referenceAndToolsPane()
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // Material 3 ModalBottomSheet to Log Expense
    if (showLogSheet) {
        var category by remember { mutableStateOf(ExpenseCategory.FOOD) }
        var payment by remember { mutableStateOf(PaymentMethod.CASH) }
        var note by remember { mutableStateOf("") }

        ModalBottomSheet(onDismissRequest = { showLogSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Log Expense", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "${selectedCountry.symbol}${CalcUtils.formatLocal(effectiveLocal, selectedCountry == TripCountry.VIETNAM)}  →  ${CalcUtils.formatEur(eurWithMarkup)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpenseCategory.entries.take(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, maxLines = 1) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ExpenseCategory.entries.drop(3).forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label, maxLines = 1) }
                        )
                    }
                }

                Text("Paid with", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PaymentMethod.entries.forEach { method ->
                        FilterChip(
                            selected = payment == method,
                            onClick = { payment = method },
                            label = {
                                Text(
                                    if (method == PaymentMethod.CASH) "Cash (deducts wallet)" else "Card"
                                )
                            }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional, e.g. Pad Thai, Grab)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Button(
                    onClick = {
                        onLogExpense(selectedCountry, effectiveLocal, eurWithMarkup, category, payment, note.trim())
                        expression = ""
                        discountPercent = 0
                        showLogSheet = false
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = CircleShape
                ) {
                    Text("Save Expense")
                }
            }
        }
    }
}

@Composable
private fun GoogleCalculatorKeypad(
    isVietnam: Boolean,
    onKey: (String) -> Unit
) {
    val topRows = listOf(
        listOf("C", "÷", "×", "BS"),
        listOf("7", "8", "9", "−"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", if (isVietnam) "000" else "00")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        topRows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val (bg, fg) = when (key) {
                        "C" -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
                        "÷", "×", "−", "+", "BS" -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
                        "000", "00" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurface
                    }
                    CalcKeyButton(
                        label = key,
                        containerColor = bg,
                        contentColor = fg,
                        modifier = Modifier.weight(1f),
                        onClick = { onKey(key) }
                    )
                }
            }
        }
        // Bottom row: Google Calculator pill layout (wide 0, decimal, primary =)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalcKeyButton(
                label = "0",
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(2f),
                onClick = { onKey("0") }
            )
            CalcKeyButton(
                label = ".",
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                onClick = { onKey(".") }
            )
            CalcKeyButton(
                label = "=",
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f),
                onClick = { onKey("=") }
            )
        }
    }
}

@Composable
private fun CalcKeyButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        color = containerColor,
        shape = CircleShape
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (label == "BS") {
                Icon(Icons.Rounded.Backspace, contentDescription = "Delete", tint = contentColor)
            } else {
                Text(
                    text = label,
                    fontSize = if (label == "000") 18.sp else 22.sp,
                    fontWeight = FontWeight.Medium,
                    color = contentColor
                )
            }
        }
    }
}
