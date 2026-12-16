package com.travel.bahtanddong.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.travel.bahtanddong.data.*
import com.travel.bahtanddong.ui.adaptive.AdaptiveWindowState
import com.travel.bahtanddong.util.CalcUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolkitScreen(
    appState: AppStateData,
    adaptive: AdaptiveWindowState,
    selectedCountry: TripCountry,
    onSelectCountry: (TripCountry) -> Unit,
    onUpdateEmergency: (EmergencyProfile) -> Unit
) {
    val context = LocalContext.current
    var activeVendorPhrase by remember { mutableStateOf<PhraseCard?>(null) }
    var showEditEmergency by remember { mutableStateOf(false) }

    val baseRate = if (selectedCountry == TripCountry.THAILAND) appState.thbPerEur else appState.vndPerEur

    fun dial(number: String) {
        val clean = number.replace(" ", "")
        context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
    }

    val banknotesAndPricesPane: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                TripCountry.entries.forEachIndexed { idx, c ->
                    SegmentedButton(
                        shape = SegmentedButtonDefaults.itemShape(idx, TripCountry.entries.size),
                        selected = selectedCountry == c,
                        onClick = { onSelectCountry(c) },
                        label = { Text("${c.flag}  ${c.label}") }
                    )
                }
            }

            // Banknote Color Cheat Sheet
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Banknote Color Guide", style = MaterialTheme.typography.titleMedium)

                    if (selectedCountry == TripCountry.VIETNAM) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "Watch out in low light: 20,000 VND (€0.72) and 500,000 VND (€17.90) are both blue polymer bills!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    StaticTravelData.banknotes.filter { it.country == selectedCountry }.forEach { note ->
                        val eur = note.value / baseRate
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = note.cardColor
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        note.displayValue,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = note.textColor
                                    )
                                    Text(
                                        note.warningTag ?: note.colorName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = note.textColor.copy(alpha = 0.9f)
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "≈ ${CalcUtils.formatEur(eur)}",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fair Price Sanity Guide
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Fair Local Price Guide", style = MaterialTheme.typography.titleMedium)
                    StaticTravelData.fairPrices.filter { it.country == selectedCountry }.forEach { fp ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(fp.item, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(fp.localRange, style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "≈ ${CalcUtils.formatEur(fp.typicalLocal / baseRate)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val phrasesAndEmergencyPane: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Offline Vendor Phrase Cards
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tap a Card for Vendor View", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Shows large high-contrast text (auto-docks to top screen in Fold 8 Flex Mode).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    StaticTravelData.phrases.filter { it.country == selectedCountry }.forEach { phrase ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { activeVendorPhrase = phrase },
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(phrase.english, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        phrase.nativeScript,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        phrase.phonetic,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    Icons.Rounded.Fullscreen,
                                    contentDescription = "Show full screen",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Offline Emergency & Stay Info Card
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
                        Text("Offline Emergency & Stay", style = MaterialTheme.typography.titleMedium)
                        FilledTonalIconButton(onClick = { showEditEmergency = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit emergency card")
                        }
                    }

                    Text(
                        "${appState.emergency.insuranceProvider} • ${appState.emergency.policyNumber}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    FilledTonalButton(
                        onClick = { dial(appState.emergency.insurancePhone) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Call Insurance: ${appState.emergency.insurancePhone}")
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text("Local Emergency Quick-Dial", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedCountry == TripCountry.THAILAND) {
                            OutlinedButton(onClick = { dial("1155") }, modifier = Modifier.weight(1f)) {
                                Text("Tourist Pol. 1155")
                            }
                            OutlinedButton(onClick = { dial("1669") }, modifier = Modifier.weight(1f)) {
                                Text("Medical 1669")
                            }
                        } else {
                            OutlinedButton(onClick = { dial("113") }, modifier = Modifier.weight(1f)) {
                                Text("Police 113")
                            }
                            OutlinedButton(onClick = { dial("115") }, modifier = Modifier.weight(1f)) {
                                Text("Ambulance 115")
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text("Current Stay (Show to Driver)", style = MaterialTheme.typography.labelLarge)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(appState.emergency.hotelName, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                appState.emergency.hotelLocalAddress,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    // Flex Mode Tabletop Special Experience for Vendor Phrase Card!
    if (adaptive.isFlexMode && activeVendorPhrase != null) {
        val phrase = activeVendorPhrase!!
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        phrase.nativeScript,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        phrase.phonetic,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(Modifier.height(adaptive.hingeHeightDp))
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Showing to vendor: ${phrase.english}", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { activeVendorPhrase = null }, shape = CircleShape) {
                    Text("Close Vendor Card")
                }
            }
        }
        return
    }

    if (adaptive.isDualPane) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { banknotesAndPricesPane() }
            Spacer(Modifier.width(adaptive.hingeWidthDp))
            Box(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) { phrasesAndEmergencyPane() }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            banknotesAndPricesPane()
            phrasesAndEmergencyPane()
            Spacer(Modifier.height(12.dp))
        }
    }

    // Standard Vendor Card Dialog (Cover / Unfolded)
    activeVendorPhrase?.let { phrase ->
        AlertDialog(
            onDismissRequest = { activeVendorPhrase = null },
            title = { Text(phrase.english) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        phrase.nativeScript,
                        fontSize = 34.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        phrase.phonetic,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { activeVendorPhrase = null }) { Text("Done") }
            }
        )
    }

    // Edit Emergency & Stay Dialog
    if (showEditEmergency) {
        var provider by remember { mutableStateOf(appState.emergency.insuranceProvider) }
        var policy by remember { mutableStateOf(appState.emergency.policyNumber) }
        var phone by remember { mutableStateOf(appState.emergency.insurancePhone) }
        var hotel by remember { mutableStateOf(appState.emergency.hotelName) }
        var addr by remember { mutableStateOf(appState.emergency.hotelLocalAddress) }

        AlertDialog(
            onDismissRequest = { showEditEmergency = false },
            title = { Text("Edit Emergency & Stay") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = provider, onValueChange = { provider = it }, label = { Text("Insurance Provider") })
                    OutlinedTextField(value = policy, onValueChange = { policy = it }, label = { Text("Policy Number") })
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Emergency Phone") })
                    OutlinedTextField(value = hotel, onValueChange = { hotel = it }, label = { Text("Current Hotel / Hostel") })
                    OutlinedTextField(value = addr, onValueChange = { addr = it }, label = { Text("Local Address (Thai/Vietnamese)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateEmergency(
                        EmergencyProfile(provider, policy, phone, hotel, addr)
                    )
                    showEditEmergency = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditEmergency = false }) { Text("Cancel") }
            }
        )
    }
}
