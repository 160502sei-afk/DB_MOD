package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Factory
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PksDefaultData
import com.example.data.PksMetricsCalculator
import com.example.data.UnitSummary
import com.example.ui.components.ChartModeSegmentedToggle
import com.example.ui.components.ChartSeries
import com.example.ui.components.InteractiveSeriesChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PksFilterStrip
import com.example.ui.components.PksPanelCard
import com.example.ui.components.PksProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.VariancePill
import com.example.ui.state.ChartDisplayMode
import com.example.ui.state.PksTab
import com.example.ui.state.PksUiState
import com.example.ui.theme.LocalDamaiPalette

@Composable
fun OverviewTab(
    uiState: PksUiState,
    onUnitSelected: (String) -> Unit,
    onMonthSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    onChartModeChange: (ChartDisplayMode) -> Unit,
    onNavigateTab: (PksTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    val m = uiState.metrics
    val labels = uiState.monthlySeries.map { it.label }

    val oerDelta = m.avgOerPersen - PksDefaultData.TARGET_OER
    val kerDelta = m.avgKerPersen - PksDefaultData.TARGET_KER
    val costVariance = m.costVariancePerKg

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

        // Hero TBS N1 vs Budget Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    palette.accentPrimary.copy(alpha = 0.28f),
                                    palette.panelElevated,
                                    palette.panel,
                                )
                            )
                        )
                        .border(1.dp, palette.accentPrimary.copy(alpha = 0.42f), RoundedCornerShape(22.dp))
                        .clickable { onNavigateTab(PksTab.PRODUKSI) }
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TBS Olah N1 (Actual vs Budget)",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary,
                        )
                        VariancePill(
                            text = "${PksMetricsCalculator.formatDec(m.tbsAchievementPct, 1)}%",
                            color = if (m.tbsAchievementPct >= 98.0) palette.positive else palette.warning,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = PksMetricsCalculator.formatTonCompact(m.tbsN1ActualKg),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Budget: ${PksMetricsCalculator.formatTonCompact(m.tbsN1BudgetKg)} • N2: ${PksMetricsCalculator.formatTonCompact(m.tbsN2ActualKg)} (Susut ${PksMetricsCalculator.formatDec(m.susutPct, 2)}%)",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    PksProgressBar(
                        progress = (m.tbsAchievementPct / 100.0).toFloat(),
                        color = if (m.tbsAchievementPct >= 98.0) palette.positive else palette.accentTertiary,
                    )
                }
            }
        }

        // Primary 2x2 KPI Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        label = "OER (%)",
                        value = "${PksMetricsCalculator.formatDec(m.avgOerPersen, 2)}%",
                        sublabel = "Target ${PksMetricsCalculator.formatDec(PksDefaultData.TARGET_OER, 2)}%",
                        icon = Icons.Rounded.LocalGasStation,
                        accentColor = palette.positive,
                        badgeText = "${if (oerDelta >= 0) "+" else ""}${PksMetricsCalculator.formatDec(oerDelta, 2)}",
                        badgeColor = if (oerDelta >= 0) palette.positive else palette.negative,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(PksTab.PRODUKSI) },
                    )
                    KpiMetricCard(
                        label = "KER (%)",
                        value = "${PksMetricsCalculator.formatDec(m.avgKerPersen, 2)}%",
                        sublabel = "Target ${PksMetricsCalculator.formatDec(PksDefaultData.TARGET_KER, 2)}%",
                        icon = Icons.Rounded.Grain,
                        accentColor = palette.accentTertiary,
                        badgeText = "${if (kerDelta >= 0) "+" else ""}${PksMetricsCalculator.formatDec(kerDelta, 2)}",
                        badgeColor = if (kerDelta >= 0) palette.positive else palette.negative,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(PksTab.PRODUKSI) },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        label = "Cost Total (N1)",
                        value = PksMetricsCalculator.formatRp(m.totalActualPerKg),
                        sublabel = "Bud ${PksMetricsCalculator.formatRp(m.totalBudgetPerKg)} / kg",
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accentColor = palette.accentPrimary,
                        badgeText = if (costVariance <= 0) "Hemat" else "+${PksMetricsCalculator.formatInt(costVariance.toLong())}",
                        badgeColor = if (costVariance <= 0) palette.positive else palette.negative,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(PksTab.BIAYA) },
                    )
                    KpiMetricCard(
                        label = "Mill Capacity",
                        value = "${PksMetricsCalculator.formatDec(m.avgThroughputTonJam, 1)} T/j",
                        sublabel = "Breakdown ${m.totalBreakdownJam} jam",
                        icon = Icons.Rounded.Speed,
                        accentColor = palette.accentSecondary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(PksTab.KAPASITAS) },
                    )
                }
            }
        }

        // BL & BTL Quick Strip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                val blOk = m.blActualPerKg <= m.blBudgetPerKg
                val btlOk = m.btlActualPerKg <= m.btlBudgetPerKg
                KpiMetricCard(
                    label = "Biaya Langsung (BL)",
                    value = "${PksMetricsCalculator.formatRp(m.blActualPerKg)}/kg",
                    sublabel = "Budget ${PksMetricsCalculator.formatRp(m.blBudgetPerKg)}",
                    icon = if (blOk) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                    accentColor = if (blOk) palette.positive else palette.warning,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(PksTab.BIAYA) },
                )
                KpiMetricCard(
                    label = "Tidak Langsung (BTL)",
                    value = "${PksMetricsCalculator.formatRp(m.btlActualPerKg)}/kg",
                    sublabel = "Budget ${PksMetricsCalculator.formatRp(m.btlBudgetPerKg)}",
                    icon = if (btlOk) Icons.Rounded.TrendingDown else Icons.Rounded.TrendingUp,
                    accentColor = if (btlOk) palette.positive else palette.warning,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(PksTab.BIAYA) },
                )
            }
        }

        // Interactive Charts Header + Mode Toggle
        item {
            SectionHeader(
                title = "Tren Kinerja PKS",
                subtitle = "Ketuk titik atau batang grafik untuk melihat angka detail",
                trailing = {
                    ChartModeSegmentedToggle(
                        mode = uiState.chartMode,
                        onModeChange = onChartModeChange,
                    )
                },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Chart 1: OER (%)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "1. Tren OER (%)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries(
                                name = "OER",
                                color = palette.positive,
                                values = uiState.monthlySeries.map { it.oer },
                            )
                        ),
                        mode = uiState.chartMode,
                        valueFormatter = { "${PksMetricsCalculator.formatDec(it, 2)}%" },
                        targetValue = PksDefaultData.TARGET_OER,
                        targetLabel = "Target 22,50%",
                    )
                }
            }
        }

        // Chart 2: KER (%)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "2. Tren KER (%)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries(
                                name = "KER",
                                color = palette.accentTertiary,
                                values = uiState.monthlySeries.map { it.ker },
                            )
                        ),
                        mode = uiState.chartMode,
                        valueFormatter = { "${PksMetricsCalculator.formatDec(it, 2)}%" },
                        targetValue = PksDefaultData.TARGET_KER,
                        targetLabel = "Target 4,90%",
                    )
                }
            }
        }

        // Chart 3: Total Cost (Rp/kg TBS N1)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "3. Cost Biaya (Rp/kg TBS N1)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries(
                                name = "BL",
                                color = palette.accentPrimary,
                                values = uiState.monthlySeries.map { it.blCostPerKg },
                            ),
                            ChartSeries(
                                name = "BTL",
                                color = palette.accentSecondary,
                                values = uiState.monthlySeries.map { it.btlCostPerKg },
                            ),
                        ),
                        mode = uiState.chartMode,
                        valueFormatter = { PksMetricsCalculator.formatRp(it) },
                    )
                }
            }
        }

        // Unit Comparison Header
        item {
            SectionHeader(
                title = "Ringkasan per Unit PKS",
                subtitle = "Ketuk unit untuk memfokuskan seluruh data",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        items(uiState.unitSummaries, key = { it.unit }) { summary ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                UnitOverviewRow(
                    summary = summary,
                    onClick = { onUnitSelected(summary.unit) },
                )
            }
        }
    }
}

@Composable
private fun UnitOverviewRow(
    summary: UnitSummary,
    onClick: () -> Unit,
) {
    val palette = LocalDamaiPalette.current
    val m = summary.metrics
    val costOk = m.costVariancePerKg <= 0

    PksPanelCard(
        padding = PaddingValues(14.dp),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Factory,
                    contentDescription = null,
                    tint = palette.accentPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.unit,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = palette.textPrimary,
                )
                Text(
                    text = "${PksMetricsCalculator.formatTonCompact(m.tbsN1ActualKg)} • Cap ${PksMetricsCalculator.formatDec(m.avgThroughputTonJam, 1)} T/j",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted,
                )
            }
            VariancePill(
                text = if (costOk) "Hemat" else "+${PksMetricsCalculator.formatInt(m.costVariancePerKg.toLong())}/kg",
                color = if (costOk) palette.positive else palette.negative,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            MiniStat("OER", "${PksMetricsCalculator.formatDec(m.avgOerPersen, 2)}%", palette.positive)
            MiniStat("KER", "${PksMetricsCalculator.formatDec(m.avgKerPersen, 2)}%", palette.accentTertiary)
            MiniStat("Cost/kg", PksMetricsCalculator.formatRp(m.totalActualPerKg), palette.textPrimary)
            MiniStat("BD", "${m.totalBreakdownJam} j", if (m.totalBreakdownJam > 200) palette.warning else palette.textSecondary)
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
) {
    val palette = LocalDamaiPalette.current
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
        )
    }
}
