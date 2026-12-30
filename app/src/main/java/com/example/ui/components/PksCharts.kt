package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.state.ChartDisplayMode
import com.example.ui.theme.LocalDamaiPalette
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

data class ChartSeries(
    val name: String,
    val color: Color,
    val values: List<Double>,
)

@Composable
fun InteractiveSeriesChart(
    labels: List<String>,
    series: List<ChartSeries>,
    mode: ChartDisplayMode,
    valueFormatter: (Double) -> String,
    targetValue: Double? = null,
    targetLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    if (labels.isEmpty() || series.isEmpty() || series.all { it.values.isEmpty() }) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(160.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Tidak ada data untuk filter ini",
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
            )
        }
        return
    }

    var selectedIndex by remember(labels, series) {
        mutableIntStateOf((labels.size - 1).coerceAtLeast(0))
    }

    val allValues = buildList {
        series.forEach { addAll(it.values) }
        if (targetValue != null) add(targetValue)
    }
    val rawMax = allValues.maxOrNull() ?: 1.0
    val rawMin = if (mode == ChartDisplayMode.BAR) 0.0 else (allValues.minOrNull() ?: 0.0)
    val span = (rawMax - rawMin).takeIf { it > 0.0001 } ?: max(1.0, rawMax)
    val yMin = if (mode == ChartDisplayMode.BAR) 0.0 else (rawMin - span * 0.18).coerceAtLeast(0.0)
    val yMax = rawMax + span * 0.16
    val yRange = (yMax - yMin).takeIf { it > 0.0001 } ?: 1.0

    val safeIndex = selectedIndex.coerceIn(0, labels.lastIndex)

    Column(modifier = modifier.fillMaxWidth()) {
        // Interactive Selected Callout Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.bgDeep.copy(alpha = 0.72f))
                .border(1.dp, palette.border.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = labels[safeIndex],
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.accentTertiary,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                series.forEach { s ->
                    val v = s.values.getOrElse(safeIndex) { 0.0 }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(s.color)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (series.size > 1) "${s.name}: ${valueFormatter(v)}" else valueFormatter(v),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.textPrimary,
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val labelTextColor = android.graphics.Color.argb(
            200,
            (palette.textMuted.red * 255).toInt(),
            (palette.textMuted.green * 255).toInt(),
            (palette.textMuted.blue * 255).toInt(),
        )
        val gridColor = palette.border.copy(alpha = 0.55f)
        val targetColor = palette.accentTertiary

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .pointerInput(labels.size) {
                    detectTapGestures { offset ->
                        val leftPad = 14.dp.toPx()
                        val rightPad = 14.dp.toPx()
                        val usableW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
                        val rel = ((offset.x - leftPad) / usableW).coerceIn(0f, 1f)
                        val idx = if (labels.size <= 1) 0 else (rel * (labels.size - 1)).roundToInt()
                        selectedIndex = idx.coerceIn(0, labels.lastIndex)
                    }
                }
        ) {
            val leftPad = 12.dp.toPx()
            val rightPad = 12.dp.toPx()
            val topPad = 12.dp.toPx()
            val bottomPad = 26.dp.toPx()
            val chartW = (size.width - leftPad - rightPad).coerceAtLeast(1f)
            val chartH = (size.height - topPad - bottomPad).coerceAtLeast(1f)

            fun xFor(idx: Int): Float = if (labels.size <= 1) {
                leftPad + chartW / 2f
            } else {
                leftPad + (idx.toFloat() / (labels.size - 1)) * chartW
            }

            fun yFor(value: Double): Float {
                val frac = ((value - yMin) / yRange).toFloat().coerceIn(0f, 1f)
                return topPad + chartH - (frac * chartH)
            }

            // Horizontal Gridlines
            for (g in 0..3) {
                val y = topPad + (chartH / 3f) * g
                drawLine(
                    color = gridColor,
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // Target / Budget Dashed Line
            if (targetValue != null) {
                val ty = yFor(targetValue)
                drawLine(
                    color = targetColor.copy(alpha = 0.85f),
                    start = Offset(leftPad, ty),
                    end = Offset(size.width - rightPad, ty),
                    strokeWidth = 1.4.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                )
            }

            if (mode == ChartDisplayMode.LINE) {
                // Selected vertical guide
                val sx = xFor(safeIndex)
                drawLine(
                    color = palette.textPrimary.copy(alpha = 0.25f),
                    start = Offset(sx, topPad),
                    end = Offset(sx, topPad + chartH),
                    strokeWidth = 1.2.dp.toPx(),
                )

                series.forEach { s ->
                    if (s.values.isEmpty()) return@forEach
                    val path = Path()
                    val fillPath = Path()

                    s.values.forEachIndexed { idx, v ->
                        val px = xFor(idx)
                        val py = yFor(v)
                        if (idx == 0) {
                            path.moveTo(px, py)
                            fillPath.moveTo(px, topPad + chartH)
                            fillPath.lineTo(px, py)
                        } else {
                            path.lineTo(px, py)
                            fillPath.lineTo(px, py)
                        }
                    }

                    if (series.size == 1 && s.values.size > 1) {
                        val lastX = xFor(s.values.lastIndex)
                        fillPath.lineTo(lastX, topPad + chartH)
                        fillPath.close()
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(s.color.copy(alpha = 0.34f), Color.Transparent),
                                startY = topPad,
                                endY = topPad + chartH,
                            )
                        )
                    }

                    drawPath(
                        path = path,
                        color = s.color,
                        style = Stroke(
                            width = 2.6.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )
                    )

                    s.values.forEachIndexed { idx, v ->
                        val px = xFor(idx)
                        val py = yFor(v)
                        val isSel = idx == safeIndex
                        if (isSel) {
                            drawCircle(
                                color = s.color.copy(alpha = 0.28f),
                                radius = 9.dp.toPx(),
                                center = Offset(px, py),
                            )
                        }
                        drawCircle(
                            color = palette.panel,
                            radius = if (isSel) 5.dp.toPx() else 3.2.dp.toPx(),
                            center = Offset(px, py),
                        )
                        drawCircle(
                            color = s.color,
                            radius = if (isSel) 3.4.dp.toPx() else 2.2.dp.toPx(),
                            center = Offset(px, py),
                        )
                    }
                }
            } else {
                // BAR mode (supports 1 or more grouped series)
                val slotW = chartW / labels.size.toFloat()
                val groupW = slotW * 0.72f
                val barGap = 3.dp.toPx()
                val barW = ((groupW - barGap * (series.size - 1)) / series.size.toFloat())
                    .coerceIn(4.dp.toPx(), 28.dp.toPx())

                labels.indices.forEach { idx ->
                    val slotCenter = leftPad + slotW * idx + slotW / 2f
                    val totalGroupW = barW * series.size + barGap * (series.size - 1)
                    val startX = slotCenter - totalGroupW / 2f
                    val isSel = idx == safeIndex

                    if (isSel) {
                        drawRoundRect(
                            color = palette.textPrimary.copy(alpha = 0.08f),
                            topLeft = Offset(slotCenter - slotW * 0.45f, topPad),
                            size = Size(slotW * 0.9f, chartH),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                        )
                    }

                    series.forEachIndexed { sIdx, s ->
                        val v = s.values.getOrElse(idx) { 0.0 }
                        val barTop = yFor(v)
                        val barH = (topPad + chartH - barTop).coerceAtLeast(2.dp.toPx())
                        val bx = startX + sIdx * (barW + barGap)
                        drawRoundRect(
                            color = if (isSel) s.color else s.color.copy(alpha = 0.76f),
                            topLeft = Offset(bx, barTop),
                            size = Size(barW, barH),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }
            }

            // X-Axis labels (auto-skip if crowded)
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = 10.dp.toPx()
                color = labelTextColor
                textAlign = android.graphics.Paint.Align.CENTER
            }
            val step = if (labels.size > 8) 2 else 1
            labels.forEachIndexed { idx, lbl ->
                if (idx % step == 0 || idx == labels.lastIndex || idx == safeIndex) {
                    val x = if (mode == ChartDisplayMode.LINE) {
                        xFor(idx)
                    } else {
                        val slotW = chartW / labels.size.toFloat()
                        leftPad + slotW * idx + slotW / 2f
                    }
                    paint.isFakeBoldText = (idx == safeIndex)
                    drawContext.canvas.nativeCanvas.drawText(
                        lbl,
                        x.coerceIn(leftPad + 12.dp.toPx(), size.width - rightPad - 12.dp.toPx()),
                        size.height - 6.dp.toPx(),
                        paint,
                    )
                }
            }
        }

        // Legend + optional target note
        if (series.size > 1 || targetLabel != null) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                series.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(s.color)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = s.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                        )
                    }
                }
                if (targetLabel != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(2.dp)
                                .background(palette.accentTertiary)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = targetLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentTertiary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StackedProportionBar(
    firstFraction: Float,
    firstColor: Color,
    secondColor: Color,
    modifier: Modifier = Modifier,
) {
    val safeFirst = firstFraction.coerceIn(0.02f, 0.98f)
    val safeSecond = min(1f, 1f - safeFirst)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(CircleShape),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(safeFirst)
                .height(10.dp)
                .background(firstColor)
        )
        Box(
            modifier = Modifier
                .weight(safeSecond)
                .height(10.dp)
                .background(secondColor)
        )
    }
}
