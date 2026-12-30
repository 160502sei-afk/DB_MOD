package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CostMetrics
import com.example.data.DashboardPreferences
import com.example.data.DashboardSettings
import com.example.data.DataSourceKind
import com.example.data.DownloadedReport
import com.example.data.MonthSeriesPoint
import com.example.data.PksCsvCodec
import com.example.data.PksDefaultData
import com.example.data.PksMetricsCalculator
import com.example.data.PksRecord
import com.example.data.UnitSummary
import com.example.ui.theme.DamaiThemeId
import com.example.ui.webview.SnackbarMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PksTab(val label: String) {
    RINGKASAN("Ringkasan"),
    PRODUKSI("Produksi"),
    BIAYA("Biaya"),
    KAPASITAS("Kapasitas"),
    DATA("Data"),
}

enum class ChartDisplayMode(val label: String) {
    LINE("Garis"),
    BAR("Batang"),
}

const val FILTER_ALL = "Semua"

data class PksUiState(
    val activeTab: PksTab = PksTab.RINGKASAN,
    val showLiveWeb: Boolean = false,
    val chartMode: ChartDisplayMode = ChartDisplayMode.LINE,
    val selectedUnit: String = FILTER_ALL,
    val selectedMonth: String = FILTER_ALL,
    val availableUnits: List<String> = PksDefaultData.UNITS,
    val availableMonths: List<String> = PksDefaultData.MONTHS,
    val allRecords: List<PksRecord> = emptyList(),
    val filteredRecords: List<PksRecord> = emptyList(),
    val metrics: CostMetrics = PksMetricsCalculator.computeMetrics(emptyList()),
    val unitSummaries: List<UnitSummary> = emptyList(),
    val monthlySeries: List<MonthSeriesPoint> = emptyList(),
    val dataSource: DataSourceKind = DataSourceKind.SIMULASI,
    val settings: DashboardSettings = DashboardSettings(),
    val exportedReports: List<DownloadedReport> = emptyList(),
    val snackbar: SnackbarMessage? = null,
)

class PksViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = DashboardPreferences(application)
    private val _uiState = MutableStateFlow(PksUiState())
    val uiState: StateFlow<PksUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferences.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
            }
        }
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) {
                PksCsvCodec.loadLocalRecords(getApplication())
            }
            if (loaded != null && loaded.isNotEmpty()) {
                applyRecords(loaded, DataSourceKind.LOKAL)
            } else {
                applyRecords(PksDefaultData.generate(), DataSourceKind.SIMULASI)
            }
        }
    }

    private fun applyRecords(
        records: List<PksRecord>,
        source: DataSourceKind,
        unitFilter: String = _uiState.value.selectedUnit,
        monthFilter: String = _uiState.value.selectedMonth,
    ) {
        val units = records.map { it.unit }.distinct().ifEmpty { PksDefaultData.UNITS }
        val months = records.map { it.bulan }.distinct()
            .sortedBy { m -> PksDefaultData.MONTHS.indexOf(m).takeIf { it >= 0 } ?: 99 }
            .ifEmpty { PksDefaultData.MONTHS }

        val validUnit = if (unitFilter == FILTER_ALL || units.contains(unitFilter)) unitFilter else FILTER_ALL
        val validMonth = if (monthFilter == FILTER_ALL || months.contains(monthFilter)) monthFilter else FILTER_ALL

        val filtered = records.filter { r ->
            (validUnit == FILTER_ALL || r.unit == validUnit) &&
                (validMonth == FILTER_ALL || r.bulan == validMonth)
        }

        _uiState.update { state ->
            state.copy(
                allRecords = records,
                filteredRecords = filtered,
                availableUnits = units,
                availableMonths = months,
                selectedUnit = validUnit,
                selectedMonth = validMonth,
                metrics = PksMetricsCalculator.computeMetrics(filtered),
                unitSummaries = PksMetricsCalculator.groupByUnit(filtered),
                monthlySeries = PksMetricsCalculator.buildMonthlySeries(filtered),
                dataSource = source,
            )
        }
    }

    fun selectTab(tab: PksTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openLiveWeb() {
        _uiState.update { it.copy(showLiveWeb = true) }
    }

    fun closeLiveWeb() {
        _uiState.update { it.copy(showLiveWeb = false) }
    }

    fun selectUnit(unit: String) {
        applyRecords(_uiState.value.allRecords, _uiState.value.dataSource, unitFilter = unit)
    }

    fun selectMonth(month: String) {
        applyRecords(_uiState.value.allRecords, _uiState.value.dataSource, monthFilter = month)
    }

    fun resetFilters() {
        applyRecords(_uiState.value.allRecords, _uiState.value.dataSource, FILTER_ALL, FILTER_ALL)
    }

    fun setChartMode(mode: ChartDisplayMode) {
        _uiState.update { it.copy(chartMode = mode) }
    }

    fun setTheme(themeId: DamaiThemeId) {
        viewModelScope.launch {
            preferences.updateThemeId(themeId)
        }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch {
            preferences.updateKeepScreenOn(enabled)
        }
    }

    fun updateDashboardUrl(url: String): Boolean {
        if (!DashboardPreferences.isValidHttpsUrl(url.trim())) return false
        viewModelScope.launch {
            preferences.updateDashboardUrl(url)
        }
        return true
    }

    fun resetDashboardUrl() {
        viewModelScope.launch {
            preferences.resetDashboardUrl()
        }
    }

    fun upsertRecord(record: PksRecord) {
        val current = _uiState.value.allRecords.toMutableList()
        val idx = current.indexOfFirst {
            it.bulan.equals(record.bulan, ignoreCase = true) &&
                it.unit.equals(record.unit, ignoreCase = true)
        }
        if (idx >= 0) {
            current[idx] = record
        } else {
            current.add(record)
        }
        applyRecords(current, DataSourceKind.LOKAL)
        viewModelScope.launch(Dispatchers.IO) {
            PksCsvCodec.saveLocalRecords(getApplication(), current)
        }
        showMessage("Data ${record.unit} (${record.bulan}) disimpan")
    }

    fun deleteRecord(record: PksRecord) {
        val updated = _uiState.value.allRecords.filterNot {
            it.bulan.equals(record.bulan, ignoreCase = true) &&
                it.unit.equals(record.unit, ignoreCase = true)
        }
        if (updated.isEmpty()) {
            resetToDefaultData()
            return
        }
        applyRecords(updated, DataSourceKind.LOKAL)
        viewModelScope.launch(Dispatchers.IO) {
            PksCsvCodec.saveLocalRecords(getApplication(), updated)
        }
        showMessage("Data ${record.unit} (${record.bulan}) dihapus")
    }

    fun importCsvText(csvText: String): Int {
        val parsed = PksCsvCodec.parseCsv(csvText)
        if (parsed.isEmpty()) return 0
        applyRecords(parsed, DataSourceKind.LOKAL, FILTER_ALL, FILTER_ALL)
        viewModelScope.launch(Dispatchers.IO) {
            PksCsvCodec.saveLocalRecords(getApplication(), parsed)
        }
        showMessage("Berhasil mengimpor ${parsed.size} baris data")
        return parsed.size
    }

    fun resetToDefaultData() {
        val defaults = PksDefaultData.generate()
        applyRecords(defaults, DataSourceKind.SIMULASI, FILTER_ALL, FILTER_ALL)
        viewModelScope.launch(Dispatchers.IO) {
            PksCsvCodec.clearLocalRecords(getApplication())
        }
        showMessage("Data dikembalikan ke Simulasi 2026")
    }

    fun addExportedReport(report: DownloadedReport, message: String) {
        _uiState.update { state ->
            state.copy(
                exportedReports = listOf(report) + state.exportedReports.take(19),
                snackbar = SnackbarMessage(
                    id = System.nanoTime(),
                    message = message,
                    reportToOpen = report,
                ),
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { state ->
            state.copy(
                snackbar = SnackbarMessage(
                    id = System.nanoTime(),
                    message = message,
                )
            )
        }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbar = null) }
    }
}
