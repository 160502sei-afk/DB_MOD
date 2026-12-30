package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.state.ChartDisplayMode
import com.example.ui.state.FILTER_ALL
import com.example.ui.theme.LocalDamaiPalette

@Composable
fun PksPanelCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    accentBorder: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalDamaiPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.panelElevated.copy(alpha = 0.72f),
                        palette.panel.copy(alpha = 0.92f),
                    )
                )
            )
            .border(
                width = 1.dp,
                color = accentBorder ?: palette.border.copy(alpha = 0.85f),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(padding),
        content = content,
    )
}

@Composable
fun KpiMetricCard(
    label: String,
    value: String,
    sublabel: String,
    icon: ImageVector,
    accentColor: Color,
    badgeText: String? = null,
    badgeColor: Color = accentColor,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalDamaiPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        palette.panelElevated.copy(alpha = 0.75f),
                        palette.panel.copy(alpha = 0.95f),
                    )
                )
            )
            .border(
                width = 1.dp,
                color = palette.border.copy(alpha = 0.8f),
                shape = RoundedCornerShape(18.dp),
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (badgeText != null) {
                VariancePill(text = badgeText, color = badgeColor)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = sublabel,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary.copy(alpha = 0.8f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun VariancePill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = color,
            maxLines = 1,
        )
    }
}

@Composable
fun PksProgressBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(420),
        label = "kpi_progress",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(CircleShape)
            .background(palette.border.copy(alpha = 0.55f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(7.dp)
                .clip(CircleShape)
                .background(color),
        )
    }
}

@Composable
fun ChartModeSegmentedToggle(
    mode: ChartDisplayMode,
    onModeChange: (ChartDisplayMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.bgDeep)
            .border(1.dp, palette.border, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        ChartDisplayMode.entries.forEach { option ->
            val selected = option == mode
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (selected) palette.accentPrimary else Color.Transparent)
                    .clickable { onModeChange(option) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("chart_mode_${option.name.lowercase()}"),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (selected) Color.White else palette.textMuted,
                )
            }
        }
    }
}

@Composable
fun PksFilterStrip(
    units: List<String>,
    months: List<String>,
    selectedUnit: String,
    selectedMonth: String,
    onUnitSelected: (String) -> Unit,
    onMonthSelected: (String) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    var monthMenuExpanded by remember { mutableStateOf(false) }
    val hasActiveFilter = selectedUnit != FILTER_ALL || selectedMonth != FILTER_ALL

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Month Dropdown Chip
            Box {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(
                            if (selectedMonth != FILTER_ALL) palette.accentSecondary.copy(alpha = 0.2f)
                            else palette.panel
                        )
                        .border(
                            width = 1.dp,
                            color = if (selectedMonth != FILTER_ALL) palette.accentSecondary else palette.border,
                            shape = CircleShape,
                        )
                        .clickable { monthMenuExpanded = true }
                        .padding(horizontal = 12.dp)
                        .testTag("filter_month_button"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = if (selectedMonth != FILTER_ALL) palette.accentSecondary else palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedMonth == FILTER_ALL) "Semua Bln" else selectedMonth,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (selectedMonth != FILTER_ALL) palette.accentSecondary else palette.textPrimary,
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(16.dp),
                    )
                }

                DropdownMenu(
                    expanded = monthMenuExpanded,
                    onDismissRequest = { monthMenuExpanded = false },
                    containerColor = palette.panelElevated,
                ) {
                    DropdownMenuItem(
                        text = { Text("Semua Bulan", color = palette.textPrimary) },
                        onClick = {
                            onMonthSelected(FILTER_ALL)
                            monthMenuExpanded = false
                        },
                    )
                    months.forEach { month ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = month,
                                    color = if (month == selectedMonth) palette.accentPrimary else palette.textPrimary,
                                    fontWeight = if (month == selectedMonth) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                            onClick = {
                                onMonthSelected(month)
                                monthMenuExpanded = false
                            },
                        )
                    }
                }
            }

            // Unit Chips
            (listOf(FILTER_ALL) + units).forEach { unit ->
                val active = unit == selectedUnit
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(if (active) palette.accentPrimary else palette.panel)
                        .border(
                            width = 1.dp,
                            color = if (active) palette.accentPrimary else palette.border,
                            shape = CircleShape,
                        )
                        .clickable { onUnitSelected(unit) }
                        .padding(horizontal = 14.dp)
                        .testTag("filter_unit_${unit.replace(" ", "_").lowercase()}"),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = unit,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (active) Color.White else palette.textSecondary,
                    )
                }
            }

            // Reset chip
            if (hasActiveFilter) {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(palette.negativeContainer)
                        .border(1.dp, palette.negative.copy(alpha = 0.4f), CircleShape)
                        .clickable(onClick = onReset)
                        .padding(horizontal = 12.dp)
                        .testTag("filter_reset_button"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Reset filter",
                        tint = palette.negative,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.negative,
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted,
                    maxLines = 2,
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}
