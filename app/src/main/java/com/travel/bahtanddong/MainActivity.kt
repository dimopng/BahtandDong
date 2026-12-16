package com.travel.bahtanddong

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.travel.bahtanddong.data.*
import com.travel.bahtanddong.ui.adaptive.rememberAdaptiveWindowState
import com.travel.bahtanddong.ui.screens.BudgetScreen
import com.travel.bahtanddong.ui.screens.ConvertScreen
import com.travel.bahtanddong.ui.screens.ToolkitScreen
import com.travel.bahtanddong.ui.theme.BahtAndDongTheme
import com.travel.bahtanddong.widget.RateWidgetProvider
import kotlinx.coroutines.launch
import java.util.UUID

enum class NavTab(val label: String, val icon: ImageVector) {
    CONVERT("Convert", Icons.Rounded.CurrencyExchange),
    BUDGET("Budget", Icons.Rounded.AccountBalanceWallet),
    TOOLKIT("Toolkit", Icons.Rounded.Explore)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BahtAndDongTheme {
                BahtAndDongApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BahtAndDongApp() {
    val context = LocalContext.current
    val repo = remember { TravelRepository(context) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val adaptive = rememberAdaptiveWindowState()

    var appState by remember { mutableStateOf(repo.load()) }
    var currentTab by remember { mutableStateOf(NavTab.CONVERT) }
    var selectedCountry by remember { mutableStateOf(TripCountry.THAILAND) }
    var isRefreshingRates by remember { mutableStateOf(false) }

    fun persist(newState: AppStateData) {
        appState = newState
        repo.save(newState)
        RateWidgetProvider.refreshAll(context)
    }

    fun refreshRates(silent: Boolean = false) {
        scope.launch {
            isRefreshingRates = true
            val live = repo.fetchLiveRates()
            isRefreshingRates = false
            if (live != null) {
                persist(
                    appState.copy(
                        thbPerEur = live.first,
                        vndPerEur = live.second,
                        rateUpdatedLabel = repo.formatNowLabel()
                    )
                )
                if (!silent) snackbarHostState.showSnackbar("Exchange rates updated")
            } else if (!silent) {
                snackbarHostState.showSnackbar("Offline — using saved exchange rates")
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshRates(silent = true)
    }

    val screenContent: @Composable (Modifier) -> Unit = { mod ->
        Box(modifier = mod) {
            when (currentTab) {
                NavTab.CONVERT -> ConvertScreen(
                    appState = appState,
                    adaptive = adaptive,
                    selectedCountry = selectedCountry,
                    onSelectCountry = { selectedCountry = it },
                    isRefreshingRates = isRefreshingRates,
                    onRefreshRates = { refreshRates(silent = false) },
                    onUpdateFxMarkup = { pct -> persist(appState.copy(fxMarkupPercent = pct)) },
                    onLogExpense = { country, localAmt, eurAmt, cat, pay, note ->
                        val item = ExpenseItem(
                            id = UUID.randomUUID().toString(),
                            country = country,
                            localAmount = localAmt,
                            eurAmount = eurAmt,
                            category = cat,
                            paymentMethod = pay,
                            note = note,
                            timestampMillis = System.currentTimeMillis()
                        )
                        val updatedCashThb = if (pay == PaymentMethod.CASH && country == TripCountry.THAILAND) {
                            (appState.cashThb - localAmt).coerceAtLeast(0.0)
                        } else appState.cashThb
                        val updatedCashVnd = if (pay == PaymentMethod.CASH && country == TripCountry.VIETNAM) {
                            (appState.cashVnd - localAmt).coerceAtLeast(0.0)
                        } else appState.cashVnd

                        persist(
                            appState.copy(
                                expenses = listOf(item) + appState.expenses,
                                cashThb = updatedCashThb,
                                cashVnd = updatedCashVnd
                            )
                        )
                        scope.launch { snackbarHostState.showSnackbar("Expense logged to budget") }
                    }
                )
                NavTab.BUDGET -> BudgetScreen(
                    appState = appState,
                    adaptive = adaptive,
                    onUpdateBudgetSettings = { budget, days ->
                        persist(appState.copy(tripBudgetEur = budget, tripDays = days))
                    },
                    onAddCash = { country, amount ->
                        val next = if (country == TripCountry.THAILAND) {
                            appState.copy(cashThb = appState.cashThb + amount)
                        } else {
                            appState.copy(cashVnd = appState.cashVnd + amount)
                        }
                        persist(next)
                    },
                    onDeleteExpense = { id ->
                        persist(appState.copy(expenses = appState.expenses.filterNot { it.id == id }))
                    },
                    onBuildCsv = { repo.buildCsv(appState.expenses) }
                )
                NavTab.TOOLKIT -> ToolkitScreen(
                    appState = appState,
                    adaptive = adaptive,
                    selectedCountry = selectedCountry,
                    onSelectCountry = { selectedCountry = it },
                    onUpdateEmergency = { profile -> persist(appState.copy(emergency = profile)) }
                )
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (currentTab) {
                            NavTab.CONVERT -> "Baht & Dong"
                            NavTab.BUDGET -> "Trip Budget"
                            NavTab.TOOLKIT -> "Travel Toolkit"
                        }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            if (!adaptive.isDualPane) {
                NavigationBar {
                    NavTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (adaptive.isDualPane) {
            // Unfolded Galaxy Z Fold 8: Left Material 3 NavigationRail + Dual-Pane Content
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                NavigationRail(
                    modifier = Modifier.padding(top = 8.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    NavTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
                screenContent(Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            screenContent(Modifier.fillMaxSize().padding(innerPadding))
        }
    }
}
