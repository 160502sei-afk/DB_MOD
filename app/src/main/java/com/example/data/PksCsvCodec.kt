package com.example.data

import android.content.Context
import java.io.File
import kotlin.math.roundToLong

object PksCsvCodec {

    private const val LOCAL_STORE_NAME = "damai_pks_custom_data.csv"

    private val HEADER = listOf(
        "Bulan", "Unit",
        "TBS_N1_Actual25_Kg", "TBS_N1_Actual_Kg", "TBS_N1_Budget_Kg",
        "TBS_N2_Actual25_Kg", "TBS_N2_Actual_Kg", "TBS_N2_Budget_Kg",
        "CPO_Kg", "Kernel_Kg",
        "OER_Persen", "KER_Persen",
        "Oil_Losses_Persen", "Ker_Losses_Persen",
        "Breakdown_Jam", "Throughput_TonJam",
        "Biaya_BL_Actual_Rp", "Biaya_BL_Budget_Rp",
        "Biaya_BTL_Actual_Rp", "Biaya_BTL_Budget_Rp",
    )

    fun toCsv(rows: List<PksRecord>): String {
        val sb = StringBuilder()
        sb.appendLine(HEADER.joinToString(","))
        rows.forEach { r ->
            sb.appendLine(
                listOf(
                    escapeCsv(r.bulan),
                    escapeCsv(r.unit),
                    r.tbsN1Actual25Kg,
                    r.tbsN1ActualKg,
                    r.tbsN1BudgetKg,
                    r.tbsN2Actual25Kg,
                    r.tbsN2ActualKg,
                    r.tbsN2BudgetKg,
                    r.cpoKg,
                    r.kernelKg,
                    r.oerPersen,
                    r.kerPersen,
                    r.oilLossesPersen,
                    r.kerLossesPersen,
                    r.breakdownJam,
                    r.throughputTonJam,
                    r.biayaBlActualRp,
                    r.biayaBlBudgetRp,
                    r.biayaBtlActualRp,
                    r.biayaBtlBudgetRp,
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    fun parseCsv(content: String): List<PksRecord> {
        val lines = content
            .replace("\uFEFF", "")
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.size < 2) return emptyList()

        val delimiter = if (lines.first().count { it == ';' } > lines.first().count { it == ',' }) ';' else ','
        val headers = splitLine(lines.first(), delimiter).map { it.trim().lowercase() }
        val indexByName = headers.withIndex().associate { it.value to it.index }

        fun getStr(cols: List<String>, vararg keys: String): String {
            for (k in keys) {
                val idx = indexByName[k.lowercase()]
                if (idx != null && idx < cols.size) return cols[idx].trim()
            }
            return ""
        }

        fun getDouble(cols: List<String>, vararg keys: String): Double {
            val raw = getStr(cols, *keys).replace(" ", "")
            if (raw.isEmpty()) return 0.0
            val normalized = when {
                raw.contains(',') && raw.contains('.') -> raw.replace(".", "").replace(",", ".")
                raw.contains(',') -> raw.replace(",", ".")
                else -> raw
            }
            return normalized.toDoubleOrNull() ?: 0.0
        }

        fun getLong(cols: List<String>, vararg keys: String): Long =
            getDouble(cols, *keys).roundToLong()

        return lines.drop(1).mapNotNull { line ->
            val cols = splitLine(line, delimiter)
            if (cols.size < 4) return@mapNotNull null

            val bulan = getStr(cols, "Bulan").ifEmpty { return@mapNotNull null }
            val unit = getStr(cols, "Unit").ifEmpty { "PT MAG" }
            val n1Act = getLong(cols, "TBS_N1_Actual_Kg", "TBS_Olah_Kg")
            val n1Bud = getLong(cols, "TBS_N1_Budget_Kg").takeIf { it > 0 } ?: n1Act
            val n1Act25 = getLong(cols, "TBS_N1_Actual25_Kg").takeIf { it > 0 } ?: (n1Act * 0.95).roundToLong()
            val n2Act = getLong(cols, "TBS_N2_Actual_Kg").takeIf { it > 0 } ?: (n1Act * 0.978).roundToLong()
            val n2Bud = getLong(cols, "TBS_N2_Budget_Kg").takeIf { it > 0 } ?: (n1Bud * 0.978).roundToLong()
            val n2Act25 = getLong(cols, "TBS_N2_Actual25_Kg").takeIf { it > 0 } ?: (n1Act25 * 0.976).roundToLong()

            PksRecord(
                bulan = bulan,
                unit = unit,
                tbsN1Actual25Kg = n1Act25,
                tbsN1ActualKg = n1Act,
                tbsN1BudgetKg = n1Bud,
                tbsN2Actual25Kg = n2Act25,
                tbsN2ActualKg = n2Act,
                tbsN2BudgetKg = n2Bud,
                cpoKg = getLong(cols, "CPO_Kg"),
                kernelKg = getLong(cols, "Kernel_Kg"),
                oerPersen = getDouble(cols, "OER_Persen"),
                kerPersen = getDouble(cols, "KER_Persen"),
                oilLossesPersen = getDouble(cols, "Oil_Losses_Persen"),
                kerLossesPersen = getDouble(cols, "Ker_Losses_Persen"),
                breakdownJam = getLong(cols, "Breakdown_Jam").toInt(),
                throughputTonJam = getDouble(cols, "Throughput_TonJam"),
                biayaBlActualRp = getLong(cols, "Biaya_BL_Actual_Rp"),
                biayaBlBudgetRp = getLong(cols, "Biaya_BL_Budget_Rp"),
                biayaBtlActualRp = getLong(cols, "Biaya_BTL_Actual_Rp"),
                biayaBtlBudgetRp = getLong(cols, "Biaya_BTL_Budget_Rp"),
            )
        }
    }

    fun loadLocalRecords(context: Context): List<PksRecord>? {
        val file = File(context.filesDir, LOCAL_STORE_NAME)
        if (!file.exists()) return null
        return runCatching {
            parseCsv(file.readText(Charsets.UTF_8)).takeIf { it.isNotEmpty() }
        }.getOrNull()
    }

    fun saveLocalRecords(context: Context, rows: List<PksRecord>) {
        val file = File(context.filesDir, LOCAL_STORE_NAME)
        runCatching {
            file.writeText(toCsv(rows), Charsets.UTF_8)
        }
    }

    fun clearLocalRecords(context: Context) {
        val file = File(context.filesDir, LOCAL_STORE_NAME)
        if (file.exists()) {
            runCatching { file.delete() }
        }
    }

    private fun escapeCsv(value: String): String {
        return if (value.contains(',') || value.contains('"') || value.contains('\n')) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    private fun splitLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' -> {
                    if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                        current.append('"')
                        i++
                    } else {
                        inQuotes = !inQuotes
                    }
                }
                c == delimiter && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }
}
