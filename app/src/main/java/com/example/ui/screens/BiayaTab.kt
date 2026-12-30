package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.PksMetricsCalculator
import com.example.ui.components.ChartSeries
import com.example.ui.components.InteractiveSeriesChart
import com.example.ui.components.PksFilterStrip
import com.example.ui.components.PksPanelCard
import com.example.ui.components.PksProgressBar
import com.example.ui.components.SectionHeader
import com.example.ui.components.StackedProportionBar
import com.example.ui.components.VariancePill
import com.example.ui.state.ChartDisplayMode
import com.example.ui.state.PksUiState
import com.example.ui.theme.LocalDamaiPalette

@Composable
fun BiayaTab(
    uiState: PksUiState,
    onUnitSelected: (String) -> Unit,
    onMonthSelected: (String) -> Unit,
    onResetFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    val m = uiState.metrics
    val variance = m.costVariancePerKg
    val isUnderBudget = variance <= 0
    val blShare = if (m.totalActualRp > 0) (m.blActualRp.toFloat() / m.totalActualRp.toFloat()) else 0.68f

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

        // Hero Cost Card
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    palette.accentSecondary.copy(alpha = 0.25f),
                                    palette.panelElevated,
                                    palette.panel,
                                )
                            )
                        )
                        .border(1.dp, palette.accentSecondary.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
                        .padding(18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Total Cost (Rp/kg TBS N1)",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textSecondary,
                        )
                        VariancePill(
                            text = if (isUnderBudget) "Hemat ${PksMetricsCalculator.formatRp(kotlin.math.abs(variance))}" else "Over +${PksMetricsCalculator.formatRp(variance)}",
                            color = if (isUnderBudget) palette.positive else palette.negative,
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${PksMetricsCalculator.formatRp(m.totalActualPerKg)} / kg",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Budget ${PksMetricsCalculator.formatRp(m.totalBudgetPerKg)}/kg • Total ${PksMetricsCalculator.formatRpCompact(m.totalActualRp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary.copy(alpha = 0.85f),
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    StackedProportionBar(
                        firstFraction = blShare,
                        firstColor = palette.accentPrimary,
                        secondColor = palette.accentSecondary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        LegendDotText("BL ${(blShare * 100).toInt()}%", palette.accentPrimary)
                        LegendDotText("BTL ${((1f - blShare) * 100).toInt()}%", palette.accentSecondary)
                    }
                }
            }
        }

        // BL & BTL Breakdown Cards
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CostCategoryCard(
                    title = "Biaya Langsung (BL)",
                    actualPerKg = m.blActualPerKg,
                    budgetPerKg = m.blBudgetPerKg,
                    actualTotal = m.blActualRp,
                    accent = palette.accentPrimary,
                    modifier = Modifier.weight(1f),
                )
                CostCategoryCard(
                    title = "Tidak Langsung (BTL)",
                    actualPerKg = m.btlActualPerKg,
                    budgetPerKg = m.btlBudgetPerKg,
                    actualTotal = m.btlActualRp,
                    accent = palette.accentSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // BL vs BTL per Unit Chart
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "Breakdown BL vs BTL per Unit (Rp/kg)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = uiState.unitSummaries.map { it.unit },
                        series = listOf(
                            ChartSeries("BL Act", palette.accentPrimary, uiState.unitSummaries.map { it.metrics.blActualPerKg }),
                            ChartSeries("BTL Act", palette.accentSecondary, uiState.unitSummaries.map { it.metrics.btlActualPerKg }),
                            ChartSeries("Tot Bud", palette.accentTertiary, uiState.unitSummaries.map { it.metrics.totalBudgetPerKg }),
                        ),
                        mode = ChartDisplayMode.BAR,
                        valueFormatter = { PksMetricsCalculator.formatRp(it) },
                    )
                }
            }
        }

        // Monthly Cost Trend
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard {
                    Text(
                        text = "Tren Total Cost Bulanan (Rp/kg)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    InteractiveSeriesChart(
                        labels = uiState.monthlySeries.map { it.label },
                        series = listOf(
                            ChartSeries("Total", palette.positive, uiState.monthlySeries.map { it.totalCostPerKg }),
                        ),
                        mode = ChartDisplayMode.LINE,
                        valueFormatter = { PksMetricsCalculator.formatRp(it) },
                        targetValue = m.totalBudgetPerKg.takeIf { it > 0 },
                        targetLabel = "Budget ${PksMetricsCalculator.formatRp(m.totalBudgetPerKg)}",
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Rincian Biaya per Unit PKS",
                subtitle = "Perbandingan Actual vs Budget (Rp/kg TBS N1)",
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        items(
            items = uiState.unitSummaries.sortedBy { it.metrics.totalActualPerKg },
            key = { it.unit },
        ) { u ->
            val ok = u.metrics.costVariancePerKg <= 0
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PksPanelCard(padding = PaddingValues(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = u.unit,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                        )
                        VariancePill(
                            text = if (ok) "Hemat ${PksMetricsCalculator.formatRp(kotlin.math.abs(u.metrics.costVariancePerKg))}" else "+${PksMetricsCalculator.formatRp(u.metrics.costVariancePerKg)}",
                            color = if (ok) palette.positive else palette.negative,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "BL: ${PksMetricsCalculator.formatRp(u.metrics.blActualPerKg)} (Bud ${PksMetricsCalculator.formatRp(u.metrics.blBudgetPerKg)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                        Text(
                            text = "BTL: ${PksMetricsCalculator.formatRp(u.metrics.btlActualPerKg)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    val ratio = if (u.metrics.totalBudgetPerKg > 0) {
                        (u.metrics.totalActualPerKg / (u.metrics.totalBudgetPerKg * 1.15)).toFloat()
                    } else 0f
                    PksProgressBar(
                        progress = ratio,
                        color = if (ok) palette.positive else palette.negative,
                    )
                }
            }
        }
    }
}

@Composable
private fun CostCategoryCard(
    title: String,
    actualPerKg: Double,
    budgetPerKg: Double,
    actualTotal: Long,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    val ok = actualPerKg <= budgetPerKg
    PksPanelCard(
        modifier = modifier,
        padding = PaddingValues(14.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMuted,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${PksMetricsCalculator.formatRp(actualPerKg)}/kg",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary,
        )
        Text(
            text = "Bud ${PksMetricsCalculator.formatRp(budgetPerKg)}/kg",
            style = MaterialTheme.typography.labelSmall,
            color = if (ok) palette.positive else palette.negative,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = PksMetricsCalculator.formatRpCompact(actualTotal),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
        )
    }
}

@Composable
private fun LegendDotText(text: String, color: androidx.compose.ui.graphics.Color) {
    val palette = LocalDamaiPalette.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textSecondary,
        )
    }
}
