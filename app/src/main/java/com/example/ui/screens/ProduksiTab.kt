package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PksMetricsCalculator
import com.example.data.PksRecord
import com.example.ui.components.ChartSeries
import com.example.ui.components.InteractiveSeriesChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PksFilterStrip
import com.example.ui.components.PksPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.VariancePill
import com.example.ui.state.ChartDisplayMode
import com.example.ui.state.PksUiState
import com.example.ui.theme.LocalDamaiPalette

@Composable
fun ProduksiTab(
    uiState: PksUiState,
    onUnitSelected: (String) -> Unit,
    onMonthSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    val m = uiState.metrics
    val labels = uiState.monthlySeries.map { it.label }
    var showTableView by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            PksFilterStrip(
                units = uiState.availableUnits,
                months = uiState.availableMonths,
                selectedUnit = uiState.selectedUnit,
                selectedMonth = uiState.selectedMonth,
                onUnitSelected = onUnitSelected,
                onMonthSelected = onMonthSelected,
                onReset = onResetFilters,
            )
        }

        // KPI Row
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        label = "Produksi CPO",
                        value = PksMetricsCalculator.formatTonCompact(m.cpoKg),
                        sublabel = "OER ${PksMetricsCalculator.formatDec(m.avgOerPersen, 2)}%",
                        icon = Icons.Rounded.OilBarrel,
                        accentColor = palette.positive,
                        modifier = Modifier.weight(1f),
                    )
                    KpiMetricCard(
                        label = "Produksi Kernel",
                        value = PksMetricsCalculator.formatTonCompact(m.kernelKg),
                        sublabel = "KER ${PksMetricsCalculator.formatDec(m.avgKerPersen, 2)}%",
                        icon = Icons.Rounded.Grain,
                        accentColor = palette.accentTertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        label = "TBS N1 (Actual)",
                        value = PksMetricsCalculator.formatTonCompact(m.tbsN1ActualKg),
                        sublabel = "Act '25: ${PksMetricsCalculator.formatTonCompact(m.tbsN1Actual25Kg)}",
                        icon = Icons.Rounded.Scale,
                        accentColor = palette.accentPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    KpiMetricCard(
                        label = "Susut N1 → N2",
                        value = "${PksMetricsCalculator.formatDec(m.susutPct, 2)}%",
                        sublabel = PksMetricsCalculator.formatTon(m.susutKg),
                        icon = Icons.Rounded.LocalGasStation,
                        accentColor = palette.warning,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // TBS N1 Actual '25 vs Actual '26 vs Budget '26
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "Perbandingan TBS N1 (Ton)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Actual '25 vs Actual '26 vs Budget '26",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries("Act '25", palette.textMuted, uiState.monthlySeries.map { it.tbsN1Act25Ton }),
                            ChartSeries("Act '26", palette.positive, uiState.monthlySeries.map { it.tbsN1ActTon }),
                            ChartSeries("Bud '26", palette.accentPrimary, uiState.monthlySeries.map { it.tbsN1BudTon }),
                        ),
                        mode = ChartDisplayMode.BAR,
                        valueFormatter = { "${PksMetricsCalculator.formatDec(it, 0)} T" },
                    )
                }
            }
        }

        // Oil & Kernel Losses
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "Tren Oil & Kernel Losses (%)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries("Oil Loss", palette.negative, uiState.monthlySeries.map { it.oilLoss }),
                            ChartSeries("Ker Loss", palette.warning, uiState.monthlySeries.map { it.kerLoss }),
                        ),
                        mode = ChartDisplayMode.LINE,
                        valueFormatter = { "${PksMetricsCalculator.formatDec(it, 2)}%" },
                    )
                }
            }
        }

        // Detail Header with Card/Table toggle
        item {
            SectionHeader(
                title = "Detail Produksi N1 & N2",
                subtitle = "${uiState.filteredRecords.size} baris data",
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(palette.bgDeep)
                            .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                            .padding(3.dp),
                    ) {
                        ToggleChip("Kartu", !showTableView) { showTableView = false }
                        ToggleChip("Tabel", showTableView) { showTableView = true }
                    }
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        if (showTableView) {
            item {
                ProduksiScrollTable(
                    rows = uiState.filteredRecords,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            items(
                items = uiState.filteredRecords.take(24),
                key = { "${it.bulan}_${it.unit}" },
            ) { record ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ProduksiRecordCard(record)
                }
            }
        }
    }
}

@Composable
private fun ToggleChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalDamaiPalette.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) palette.accentPrimary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (selected) Color.White else palette.textMuted,
        )
    }
}

@Composable
private fun ProduksiRecordCard(r: PksRecord) {
    val palette = LocalDamaiPalette.current
    PksPanelCard(padding = PaddingValues(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${r.unit} • ${r.bulan}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
            )
            VariancePill(
                text = "Susut ${PksMetricsCalculator.formatDec(r.susutPersen, 2)}%",
                color = palette.warning,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LabeledCell("TBS N1", PksMetricsCalculator.formatTon(r.tbsN1ActualKg))
            LabeledCell("TBS N2", PksMetricsCalculator.formatTon(r.tbsN2ActualKg))
            LabeledCell("OER", "${PksMetricsCalculator.formatDec(r.oerPersen, 2)}%", palette.positive)
            LabeledCell("KER", "${PksMetricsCalculator.formatDec(r.kerPersen, 2)}%", palette.accentTertiary)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            LabeledCell("CPO", PksMetricsCalculator.formatTon(r.cpoKg))
            LabeledCell("Kernel", PksMetricsCalculator.formatTon(r.kernelKg))
            LabeledCell("Oil Loss", "${PksMetricsCalculator.formatDec(r.oilLossesPersen, 2)}%", palette.negative)
            LabeledCell("Ker Loss", "${PksMetricsCalculator.formatDec(r.kerLossesPersen, 2)}%", palette.warning)
        }
    }
}

@Composable
private fun LabeledCell(
    label: String,
    value: String,
    color: Color? = null,
) {
    val palette = LocalDamaiPalette.current
    Column(modifier = Modifier.width(74.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = color ?: palette.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProduksiScrollTable(
    rows: List<PksRecord>,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    PksPanelCard(
        modifier = modifier,
        padding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Row(
                modifier = Modifier
                    .background(palette.bgDeep)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                TableHeadCell("Bulan", 56.dp, TextAlign.Start)
                TableHeadCell("Unit", 72.dp, TextAlign.Start)
                TableHeadCell("N1 (T)", 78.dp)
                TableHeadCell("N2 (T)", 78.dp)
                TableHeadCell("CPO (T)", 74.dp)
                TableHeadCell("OER %", 64.dp)
                TableHeadCell("KER %", 64.dp)
                TableHeadCell("Oil L%", 64.dp)
                TableHeadCell("Ker L%", 64.dp)
            }
            HorizontalDivider(color = palette.border)
            rows.forEachIndexed { idx, r ->
                Row(
                    modifier = Modifier
                        .background(if (idx % 2 == 0) Color.Transparent else palette.bgDeep.copy(alpha = 0.35f))
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                ) {
                    TableBodyCell(r.bulan, 56.dp, palette.textSecondary, TextAlign.Start)
                    TableBodyCell(r.unit, 72.dp, palette.textPrimary, TextAlign.Start, bold = true)
                    TableBodyCell(PksMetricsCalculator.formatDec(r.tbsN1ActualKg / 1000.0, 0), 78.dp, palette.textPrimary)
                    TableBodyCell(PksMetricsCalculator.formatDec(r.tbsN2ActualKg / 1000.0, 0), 78.dp, palette.textSecondary)
                    TableBodyCell(PksMetricsCalculator.formatDec(r.cpoKg / 1000.0, 0), 74.dp, palette.positive)
                    TableBodyCell("${PksMetricsCalculator.formatDec(r.oerPersen, 2)}%", 64.dp, palette.positive)
                    TableBodyCell("${PksMetricsCalculator.formatDec(r.kerPersen, 2)}%", 64.dp, palette.accentTertiary)
                    TableBodyCell("${PksMetricsCalculator.formatDec(r.oilLossesPersen, 2)}%", 64.dp, palette.negative)
                    TableBodyCell("${PksMetricsCalculator.formatDec(r.kerLossesPersen, 2)}%", 64.dp, palette.warning)
                }
                HorizontalDivider(color = palette.border.copy(alpha = 0.35f))
            }
        }
    }
}

@Composable
private fun TableHeadCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    align: TextAlign = TextAlign.End,
) {
    val palette = LocalDamaiPalette.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = palette.textMuted,
        textAlign = align,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp),
    )
}

@Composable
private fun TableBodyCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    color: Color,
    align: TextAlign = TextAlign.End,
    bold: Boolean = false,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        ),
        color = color,
        textAlign = align,
        maxLines = 1,
        modifier = Modifier
            .width(width)
            .padding(horizontal = 4.dp),
    )
}
