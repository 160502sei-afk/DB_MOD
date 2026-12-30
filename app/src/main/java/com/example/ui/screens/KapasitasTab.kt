package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PksMetricsCalculator
import com.example.ui.components.ChartSeries
import com.example.ui.components.InteractiveSeriesChart
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.PksFilterStrip
import com.example.ui.components.PksPanelCard
import com.example.ui.components.PksProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.VariancePill
import com.example.ui.state.ChartDisplayMode
import com.example.ui.state.PksUiState
import com.example.ui.theme.LocalDamaiPalette

@Composable
fun KapasitasTab(
    uiState: PksUiState,
    onUnitSelected: (String) -> Unit,
    onMonthSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    val m = uiState.metrics
    val labels = uiState.monthlySeries.map { it.label }
    val rankedUnits = uiState.unitSummaries.sortedByDescending { it.metrics.avgThroughputTonJam }
    val maxThroughput = rankedUnits.maxOfOrNull { it.metrics.avgThroughputTonJam }?.takeIf { it > 0 } ?: 50.0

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

        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        label = "Avg Throughput",
                        value = "${PksMetricsCalculator.formatDec(m.avgThroughputTonJam, 1)} T/j",
                        sublabel = "Kapasitas olah aktual",
                        icon = Icons.Rounded.Speed,
                        accentColor = palette.accentPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    KpiMetricCard(
                        label = "Total Breakdown",
                        value = "${m.totalBreakdownJam} Jam",
                        sublabel = "Akumulasi downtime",
                        icon = Icons.Rounded.Build,
                        accentColor = palette.warning,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiMetricCard(
                        label = "Oil Losses",
                        value = "${PksMetricsCalculator.formatDec(m.avgOilLossPersen, 2)}%",
                        sublabel = "Rata-rata kehilangan minyak",
                        icon = Icons.Rounded.Opacity,
                        accentColor = palette.negative,
                        modifier = Modifier.weight(1f),
                    )
                    KpiMetricCard(
                        label = "Kernel Losses",
                        value = "${PksMetricsCalculator.formatDec(m.avgKerLossPersen, 2)}%",
                        sublabel = "Rata-rata kehilangan inti",
                        icon = Icons.Rounded.Grain,
                        accentColor = palette.accentTertiary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "Mill Capacity / Throughput (Ton/Jam)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries(
                                name = "Throughput",
                                color = palette.positive,
                                values = uiState.monthlySeries.map { it.throughputTonJam },
                            )
                        ),
                        mode = ChartDisplayMode.LINE,
                        valueFormatter = { "${PksMetricsCalculator.formatDec(it, 1)} T/j" },
                    )
                }
            }
        }

        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "Breakdown / Downtime (Jam)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries(
                                name = "Breakdown",
                                color = palette.warning,
                                values = uiState.monthlySeries.map { it.breakdownJam },
                            )
                        ),
                        mode = ChartDisplayMode.BAR,
                        valueFormatter = { "${it.toInt()} jam" },
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Peringkat Efisiensi Unit",
                subtitle = "Diurutkan berdasarkan rata-rata Throughput tertinggi",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        itemsIndexed(rankedUnits, key = { _, item -> item.unit }) { index, item ->
            val rankColor = when (index) {
                0 -> palette.accentTertiary
                1 -> palette.positive
                else -> palette.accentPrimary
            }
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard(padding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(rankColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = rankColor,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.unit,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "Breakdown: ${item.metrics.totalBreakdownJam} jam • Oil Loss ${PksMetricsCalculator.formatDec(item.metrics.avgOilLossPersen, 2)}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                            )
                        }
                        VariancePill(
                            text = "${PksMetricsCalculator.formatDec(item.metrics.avgThroughputTonJam, 1)} T/j",
                            color = rankColor,
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    PksProgressBar(
                        progress = (item.metrics.avgThroughputTonJam / maxThroughput).toFloat(),
                        color = rankColor,
                    )
                }
            }
        }
    }
}
