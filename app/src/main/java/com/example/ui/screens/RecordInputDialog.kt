package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.PksDefaultData
import com.example.data.PksRecord
import com.example.ui.theme.LocalDamaiPalette
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordInputDialog(
    units: List<String>,
    existingRecords: List<PksRecord>,
    onDismiss: () -> Unit,
    onSave: (PksRecord) -> Unit,
) {
    val palette = LocalDamaiPalette.current
    val months = PksDefaultData.MONTHS
    val safeUnits = units.ifEmpty { PksDefaultData.UNITS }

    var selectedUnit by remember { mutableStateOf(safeUnits.first()) }
    var selectedMonth by remember { mutableStateOf(months.first()) }
    var unitExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }

    val seed = existingRecords.firstOrNull {
        it.unit == selectedUnit && it.bulan == selectedMonth
    } ?: existingRecords.firstOrNull { it.unit == selectedUnit }

    var tbsN1Ton by remember(selectedUnit, selectedMonth) {
        mutableStateOf(((seed?.tbsN1ActualKg ?: 16_000_000L) / 1000L).toString())
    }
    var tbsBudTon by remember(selectedUnit, selectedMonth) {
        mutableStateOf(((seed?.tbsN1BudgetKg ?: 16_500_000L) / 1000L).toString())
    }
    var oer by remember(selectedUnit, selectedMonth) {
        mutableStateOf((seed?.oerPersen ?: 22.5).toString())
    }
    var ker by remember(selectedUnit, selectedMonth) {
        mutableStateOf((seed?.kerPersen ?: 4.9).toString())
    }
    var oilLoss by remember(selectedUnit, selectedMonth) {
        mutableStateOf((seed?.oilLossesPersen ?: 1.35).toString())
    }
    var kerLoss by remember(selectedUnit, selectedMonth) {
        mutableStateOf((seed?.kerLossesPersen ?: 0.29).toString())
    }
    var breakdown by remember(selectedUnit, selectedMonth) {
        mutableStateOf((seed?.breakdownJam ?: 18).toString())
    }
    var throughput by remember(selectedUnit, selectedMonth) {
        mutableStateOf((seed?.throughputTonJam ?: 44.0).toString())
    }
    var blPerKg by remember(selectedUnit, selectedMonth) {
        val v = if (seed != null && seed.tbsN1ActualKg > 0) seed.blActualPerKg.roundToLong() else 145L
        mutableStateOf(v.toString())
    }
    var btlPerKg by remember(selectedUnit, selectedMonth) {
        val v = if (seed != null && seed.tbsN1ActualKg > 0) seed.btlActualPerKg.roundToLong() else 70L
        mutableStateOf(v.toString())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.panelElevated,
        title = {
            Text(
                text = "Input / Edit Data PKS",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = unitExpanded,
                        onExpandedChange = { unitExpanded = !unitExpanded },
                        modifier = Modifier.weight(1f),
                    ) {
                        OutlinedTextField(
                            value = selectedUnit,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Unit") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            singleLine = true,
                        )
                        ExposedDropdownMenu(
                            expanded = unitExpanded,
                            onDismissRequest = { unitExpanded = false },
                        ) {
                            safeUnits.forEach { u ->
                                DropdownMenuItem(
                                    text = { Text(u) },
                                    onClick = {
                                        selectedUnit = u
                                        unitExpanded = false
                                    },
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = monthExpanded,
                        onExpandedChange = { monthExpanded = !monthExpanded },
                        modifier = Modifier.weight(1f),
                    ) {
                        OutlinedTextField(
                            value = selectedMonth,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Bulan") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = monthExpanded) },
                            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                            singleLine = true,
                        )
                        ExposedDropdownMenu(
                            expanded = monthExpanded,
                            onDismissRequest = { monthExpanded = false },
                        ) {
                            months.forEach { mo ->
                                DropdownMenuItem(
                                    text = { Text(mo) },
                                    onClick = {
                                        selectedMonth = mo
                                        monthExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("TBS N1 (Ton)", tbsN1Ton, { tbsN1Ton = it }, Modifier.weight(1f))
                    NumField("Budget (Ton)", tbsBudTon, { tbsBudTon = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("OER (%)", oer, { oer = it }, Modifier.weight(1f))
                    NumField("KER (%)", ker, { ker = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Oil Loss (%)", oilLoss, { oilLoss = it }, Modifier.weight(1f))
                    NumField("Ker Loss (%)", kerLoss, { kerLoss = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("Breakdown (j)", breakdown, { breakdown = it }, Modifier.weight(1f))
                    NumField("Capacity (T/j)", throughput, { throughput = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumField("BL (Rp/kg)", blPerKg, { blPerKg = it }, Modifier.weight(1f))
                    NumField("BTL (Rp/kg)", btlPerKg, { btlPerKg = it }, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Data tersimpan otomatis di perangkat dan langsung memperbarui seluruh grafik.",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val n1Kg = (tbsN1Ton.toDoubleOrNull()?.coerceAtLeast(1.0) ?: 16_000.0).roundToLong() * 1000L
                    val budKg = (tbsBudTon.toDoubleOrNull()?.coerceAtLeast(1.0) ?: (n1Kg / 1000.0)).roundToLong() * 1000L
                    val oerVal = oer.replace(",", ".").toDoubleOrNull() ?: 22.5
                    val kerVal = ker.replace(",", ".").toDoubleOrNull() ?: 4.9
                    val blRate = blPerKg.replace(",", ".").toDoubleOrNull() ?: 145.0
                    val btlRate = btlPerKg.replace(",", ".").toDoubleOrNull() ?: 70.0
                    val record = PksRecord(
                        bulan = selectedMonth,
                        unit = selectedUnit,
                        tbsN1Actual25Kg = seed?.tbsN1Actual25Kg ?: (n1Kg * 0.95).roundToLong(),
                        tbsN1ActualKg = n1Kg,
                        tbsN1BudgetKg = budKg,
                        tbsN2Actual25Kg = seed?.tbsN2Actual25Kg ?: (n1Kg * 0.93).roundToLong(),
                        tbsN2ActualKg = (n1Kg * 0.978).roundToLong(),
                        tbsN2BudgetKg = (budKg * 0.978).roundToLong(),
                        cpoKg = (n1Kg * (oerVal / 100.0)).roundToLong(),
                        kernelKg = (n1Kg * (kerVal / 100.0)).roundToLong(),
                        oerPersen = oerVal,
                        kerPersen = kerVal,
                        oilLossesPersen = oilLoss.replace(",", ".").toDoubleOrNull() ?: 1.35,
                        kerLossesPersen = kerLoss.replace(",", ".").toDoubleOrNull() ?: 0.29,
                        breakdownJam = breakdown.toIntOrNull()?.coerceAtLeast(0) ?: 18,
                        throughputTonJam = throughput.replace(",", ".").toDoubleOrNull() ?: 44.0,
                        biayaBlActualRp = (n1Kg * blRate).roundToLong(),
                        biayaBlBudgetRp = seed?.biayaBlBudgetRp ?: (budKg * 146.0).roundToLong(),
                        biayaBtlActualRp = (n1Kg * btlRate).roundToLong(),
                        biayaBtlBudgetRp = seed?.biayaBtlBudgetRp ?: (budKg * 70.0).roundToLong(),
                    )
                    onSave(record)
                },
                modifier = Modifier.testTag("save_record_button"),
            ) {
                Text(
                    text = "Simpan",
                    color = palette.positive,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Batal", color = palette.textMuted)
            }
        },
    )
}

@Composable
private fun NumField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier,
    )
}
