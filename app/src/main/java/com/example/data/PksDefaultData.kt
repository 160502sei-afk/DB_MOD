package com.example.data

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin

object PksDefaultData {

    val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agt", "Sep", "Okt", "Nov", "Des")
    val UNITS = listOf("PT MAG", "PT SIP", "PT CSL", "PT MAJU")

    const val TARGET_OER = 22.50
    const val TARGET_KER = 4.90

    private data class UnitProfile(
        val tbsAct: Double,
        val tbsBud: Double,
        val oer: Double,
        val ker: Double,
        val oilLoss: Double,
        val kerLoss: Double,
        val bd: Double,
        val tp: Double,
        val blAct: Double,
        val blBud: Double,
        val btlAct: Double,
        val btlBud: Double,
    )

    private val profiles = mapOf(
        "PT MAG" to UnitProfile(16_500_000.0, 17_000_000.0, 22.8, 5.05, 1.32, 0.28, 18.0, 45.2, 142.0, 146.0, 68.0, 70.0),
        "PT SIP" to UnitProfile(14_200_000.0, 14_800_000.0, 22.1, 4.85, 1.45, 0.31, 24.0, 41.0, 151.0, 148.0, 74.0, 72.0),
        "PT CSL" to UnitProfile(18_800_000.0, 18_500_000.0, 23.2, 5.20, 1.25, 0.26, 14.0, 48.5, 132.0, 138.0, 62.0, 67.0),
        "PT MAJU" to UnitProfile(12_100_000.0, 12_500_000.0, 21.5, 4.65, 1.56, 0.35, 31.0, 36.4, 164.0, 158.0, 82.0, 80.0),
    )

    private val seasonalFactor = doubleArrayOf(
        0.88, 0.84, 0.92, 0.96, 1.02, 1.08, 1.12, 1.15, 1.10, 1.04, 0.98, 0.91
    )

    /**
     * Exact parity with the default 2026 simulation dataset from the Damai Group Apps Script web app.
     */
    fun generate(): List<PksRecord> {
        val rows = mutableListOf<PksRecord>()
        MONTHS.forEachIndexed { mIdx, bulan ->
            UNITS.forEachIndexed { uIdx, unit ->
                val p = profiles.getValue(unit)
                val wave = sin((mIdx + uIdx) * 0.7)
                val tbsN1Act = (p.tbsAct * seasonalFactor[mIdx] * (1.0 + wave * 0.03)).roundToLong()
                val tbsN1Bud = (p.tbsBud * seasonalFactor[mIdx]).roundToLong()
                val tbsN1Act25 = (tbsN1Act * (0.94 + cos(mIdx.toDouble()) * 0.02)).roundToLong()
                val susutPct = 0.021 + abs(wave) * 0.006
                val tbsN2Act = (tbsN1Act * (1.0 - susutPct)).roundToLong()
                val tbsN2Bud = (tbsN1Bud * 0.978).roundToLong()
                val tbsN2Act25 = (tbsN1Act25 * (1.0 - (susutPct + 0.002))).roundToLong()
                val oer = ((p.oer + wave * 0.45) * 100.0).roundToInt() / 100.0
                val ker = ((p.ker + cos((mIdx + uIdx).toDouble()) * 0.18) * 100.0).roundToInt() / 100.0
                val cpoKg = (tbsN1Act * (oer / 100.0)).roundToLong()
                val kernelKg = (tbsN1Act * (ker / 100.0)).roundToLong()
                val oilLoss = ((p.oilLoss - wave * 0.08) * 100.0).roundToInt() / 100.0
                val kerLoss = ((p.kerLoss + sin(mIdx.toDouble()) * 0.03) * 100.0).roundToInt() / 100.0
                val breakdown = max(5, (p.bd + cos(mIdx * 1.1 + uIdx) * 6.0).roundToInt())
                val throughput = ((p.tp + wave * 2.1) * 10.0).roundToInt() / 10.0
                val biayaBlAct = (tbsN1Act * (p.blAct - wave * 5.0)).roundToLong()
                val biayaBlBud = (tbsN1Bud * p.blBud).roundToLong()
                val biayaBtlAct = (tbsN1Act * (p.btlAct - wave * 3.0)).roundToLong()
                val biayaBtlBud = (tbsN1Bud * p.btlBud).roundToLong()

                rows.add(
                    PksRecord(
                        bulan = bulan,
                        unit = unit,
                        tbsN1Actual25Kg = tbsN1Act25,
                        tbsN1ActualKg = tbsN1Act,
                        tbsN1BudgetKg = tbsN1Bud,
                        tbsN2Actual25Kg = tbsN2Act25,
                        tbsN2ActualKg = tbsN2Act,
                        tbsN2BudgetKg = tbsN2Bud,
                        cpoKg = cpoKg,
                        kernelKg = kernelKg,
                        oerPersen = oer,
                        kerPersen = ker,
                        oilLossesPersen = oilLoss,
                        kerLossesPersen = kerLoss,
                        breakdownJam = breakdown,
                        throughputTonJam = throughput,
                        biayaBlActualRp = biayaBlAct,
                        biayaBlBudgetRp = biayaBlBud,
                        biayaBtlActualRp = biayaBtlAct,
                        biayaBtlBudgetRp = biayaBtlBud,
                    )
                )
            }
        }
        return rows
    }
}
