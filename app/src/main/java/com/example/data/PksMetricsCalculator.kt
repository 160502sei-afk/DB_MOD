package com.example.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

object PksMetricsCalculator {

    private val idLocale = Locale.forLanguageTag("id-ID")

    fun computeMetrics(rows: List<PksRecord>): CostMetrics {
        if (rows.isEmpty()) {
            return CostMetrics(
                tbsN1ActualKg = 0L, tbsN1BudgetKg = 0L, tbsN1Actual25Kg = 0L,
                tbsN2ActualKg = 0L, tbsN2BudgetKg = 0L, tbsN2Actual25Kg = 0L,
                cpoKg = 0L, kernelKg = 0L,
                avgOerPersen = 0.0, avgKerPersen = 0.0,
                avgOilLossPersen = 0.0, avgKerLossPersen = 0.0,
                totalBreakdownJam = 0, avgThroughputTonJam = 0.0,
                blActualRp = 0L, blBudgetRp = 0L, btlActualRp = 0L, btlBudgetRp = 0L,
            )
        }
        val n1Act = rows.sumOf { it.tbsN1ActualKg }
        val n1Bud = rows.sumOf { it.tbsN1BudgetKg }
        val n1Act25 = rows.sumOf { it.tbsN1Actual25Kg }
        val n2Act = rows.sumOf { it.tbsN2ActualKg }
        val n2Bud = rows.sumOf { it.tbsN2BudgetKg }
        val n2Act25 = rows.sumOf { it.tbsN2Actual25Kg }
        val cpo = rows.sumOf { it.cpoKg }
        val ker = rows.sumOf { it.kernelKg }
        val count = rows.size.toDouble()
        return CostMetrics(
            tbsN1ActualKg = n1Act,
            tbsN1BudgetKg = n1Bud,
            tbsN1Actual25Kg = n1Act25,
            tbsN2ActualKg = n2Act,
            tbsN2BudgetKg = n2Bud,
            tbsN2Actual25Kg = n2Act25,
            cpoKg = cpo,
            kernelKg = ker,
            avgOerPersen = if (n1Act > 0) (cpo.toDouble() / n1Act) * 100.0 else rows.sumOf { it.oerPersen } / count,
            avgKerPersen = if (n1Act > 0) (ker.toDouble() / n1Act) * 100.0 else rows.sumOf { it.kerPersen } / count,
            avgOilLossPersen = rows.sumOf { it.oilLossesPersen } / count,
            avgKerLossPersen = rows.sumOf { it.kerLossesPersen } / count,
            totalBreakdownJam = rows.sumOf { it.breakdownJam },
            avgThroughputTonJam = rows.sumOf { it.throughputTonJam } / count,
            blActualRp = rows.sumOf { it.biayaBlActualRp },
            blBudgetRp = rows.sumOf { it.biayaBlBudgetRp },
            btlActualRp = rows.sumOf { it.biayaBtlActualRp },
            btlBudgetRp = rows.sumOf { it.biayaBtlBudgetRp },
        )
    }

    fun groupByUnit(rows: List<PksRecord>): List<UnitSummary> {
        val units = rows.map { it.unit }.distinct()
        return units.map { unit ->
            UnitSummary(
                unit = unit,
                metrics = computeMetrics(rows.filter { it.unit == unit }),
            )
        }
    }

    fun buildMonthlySeries(rows: List<PksRecord>): List<MonthSeriesPoint> {
        val monthOrder = PksDefaultData.MONTHS
        val available = rows.map { it.bulan }.distinct()
            .sortedBy { m -> monthOrder.indexOf(m).takeIf { it >= 0 } ?: 99 }
        return available.map { bulan ->
            val bucket = rows.filter { it.bulan == bulan }
            val m = computeMetrics(bucket)
            MonthSeriesPoint(
                label = bulan,
                oer = m.avgOerPersen,
                ker = m.avgKerPersen,
                totalCostPerKg = m.totalActualPerKg,
                blCostPerKg = m.blActualPerKg,
                btlCostPerKg = m.btlActualPerKg,
                oilLoss = m.avgOilLossPersen,
                kerLoss = m.avgKerLossPersen,
                breakdownJam = m.totalBreakdownJam.toDouble(),
                throughputTonJam = m.avgThroughputTonJam,
                tbsN1Act25Ton = m.tbsN1Actual25Kg / 1000.0,
                tbsN1ActTon = m.tbsN1ActualKg / 1000.0,
                tbsN1BudTon = m.tbsN1BudgetKg / 1000.0,
                tbsN2ActTon = m.tbsN2ActualKg / 1000.0,
            )
        }
    }

    fun formatInt(value: Long): String =
        NumberFormat.getIntegerInstance(idLocale).format(value)

    fun formatDec(value: Double, decimals: Int = 2): String {
        val nf = NumberFormat.getNumberInstance(idLocale).apply {
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        return nf.format(value)
    }

    fun formatRp(value: Double): String = "Rp ${formatInt(value.roundToLong())}"

    fun formatRpLong(value: Long): String = "Rp ${formatInt(value)}"

    fun formatRpCompact(value: Long): String {
        val absVal = kotlin.math.abs(value.toDouble())
        val sign = if (value < 0) "-" else ""
        return when {
            absVal >= 1_000_000_000.0 -> "${sign}Rp ${formatDec(absVal / 1_000_000_000.0, 2)} M"
            absVal >= 1_000_000.0 -> "${sign}Rp ${formatDec(absVal / 1_000_000.0, 1)} Jt"
            else -> "${sign}Rp ${formatInt(absVal.roundToLong())}"
        }
    }

    fun formatTonCompact(kg: Long): String {
        val ton = kg / 1000.0
        return when {
            ton >= 1000.0 -> "${formatDec(ton / 1000.0, 2)} Rb T"
            else -> "${formatDec(ton, 0)} T"
        }
    }

    fun formatTon(kg: Long): String = "${formatInt((kg / 1000.0).roundToLong())} T"
}
