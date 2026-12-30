package com.example.data

data class PksRecord(
    val bulan: String,
    val unit: String,
    val tbsN1Actual25Kg: Long,
    val tbsN1ActualKg: Long,
    val tbsN1BudgetKg: Long,
    val tbsN2Actual25Kg: Long,
    val tbsN2ActualKg: Long,
    val tbsN2BudgetKg: Long,
    val cpoKg: Long,
    val kernelKg: Long,
    val oerPersen: Double,
    val kerPersen: Double,
    val oilLossesPersen: Double,
    val kerLossesPersen: Double,
    val breakdownJam: Int,
    val throughputTonJam: Double,
    val biayaBlActualRp: Long,
    val biayaBlBudgetRp: Long,
    val biayaBtlActualRp: Long,
    val biayaBtlBudgetRp: Long,
) {
    val totalBiayaActualRp: Long get() = biayaBlActualRp + biayaBtlActualRp
    val totalBiayaBudgetRp: Long get() = biayaBlBudgetRp + biayaBtlBudgetRp
    val blActualPerKg: Double get() = if (tbsN1ActualKg > 0) biayaBlActualRp.toDouble() / tbsN1ActualKg else 0.0
    val blBudgetPerKg: Double get() = if (tbsN1BudgetKg > 0) biayaBlBudgetRp.toDouble() / tbsN1BudgetKg else 0.0
    val btlActualPerKg: Double get() = if (tbsN1ActualKg > 0) biayaBtlActualRp.toDouble() / tbsN1ActualKg else 0.0
    val btlBudgetPerKg: Double get() = if (tbsN1BudgetKg > 0) biayaBtlBudgetRp.toDouble() / tbsN1BudgetKg else 0.0
    val totalActualPerKg: Double get() = blActualPerKg + btlActualPerKg
    val totalBudgetPerKg: Double get() = blBudgetPerKg + btlBudgetPerKg
    val susutPersen: Double get() = if (tbsN1ActualKg > 0) ((tbsN1ActualKg - tbsN2ActualKg).toDouble() / tbsN1ActualKg) * 100.0 else 0.0
}

enum class DataSourceKind(val badgeLabel: String) {
    SIMULASI("Simulasi 2026"),
    LOKAL("Data Kustom"),
}

data class CostMetrics(
    val tbsN1ActualKg: Long,
    val tbsN1BudgetKg: Long,
    val tbsN1Actual25Kg: Long,
    val tbsN2ActualKg: Long,
    val tbsN2BudgetKg: Long,
    val tbsN2Actual25Kg: Long,
    val cpoKg: Long,
    val kernelKg: Long,
    val avgOerPersen: Double,
    val avgKerPersen: Double,
    val avgOilLossPersen: Double,
    val avgKerLossPersen: Double,
    val totalBreakdownJam: Int,
    val avgThroughputTonJam: Double,
    val blActualRp: Long,
    val blBudgetRp: Long,
    val btlActualRp: Long,
    val btlBudgetRp: Long,
) {
    val totalActualRp: Long get() = blActualRp + btlActualRp
    val totalBudgetRp: Long get() = blBudgetRp + btlBudgetRp
    val blActualPerKg: Double get() = if (tbsN1ActualKg > 0) blActualRp.toDouble() / tbsN1ActualKg else 0.0
    val blBudgetPerKg: Double get() = if (tbsN1BudgetKg > 0) blBudgetRp.toDouble() / tbsN1BudgetKg else 0.0
    val btlActualPerKg: Double get() = if (tbsN1ActualKg > 0) btlActualRp.toDouble() / tbsN1ActualKg else 0.0
    val btlBudgetPerKg: Double get() = if (tbsN1BudgetKg > 0) btlBudgetRp.toDouble() / tbsN1BudgetKg else 0.0
    val totalActualPerKg: Double get() = if (tbsN1ActualKg > 0) totalActualRp.toDouble() / tbsN1ActualKg else 0.0
    val totalBudgetPerKg: Double get() = if (tbsN1BudgetKg > 0) totalBudgetRp.toDouble() / tbsN1BudgetKg else 0.0
    val tbsAchievementPct: Double get() = if (tbsN1BudgetKg > 0) (tbsN1ActualKg.toDouble() / tbsN1BudgetKg) * 100.0 else 0.0
    val susutKg: Long get() = tbsN1ActualKg - tbsN2ActualKg
    val susutPct: Double get() = if (tbsN1ActualKg > 0) (susutKg.toDouble() / tbsN1ActualKg) * 100.0 else 0.0
    val costVariancePerKg: Double get() = totalActualPerKg - totalBudgetPerKg
}

data class UnitSummary(
    val unit: String,
    val metrics: CostMetrics,
)

data class MonthSeriesPoint(
    val label: String,
    val oer: Double,
    val ker: Double,
    val totalCostPerKg: Double,
    val blCostPerKg: Double,
    val btlCostPerKg: Double,
    val oilLoss: Double,
    val kerLoss: Double,
    val breakdownJam: Double,
    val throughputTonJam: Double,
    val tbsN1Act25Ton: Double,
    val tbsN1ActTon: Double,
    val tbsN1BudTon: Double,
    val tbsN2ActTon: Double,
)
