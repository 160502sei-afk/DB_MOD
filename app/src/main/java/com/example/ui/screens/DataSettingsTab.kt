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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.DownloadedReport
import com.example.data.PksRecord
import com.example.ui.components.PksPanelCard
import com.example.ui.components.SectionHeader
import com.example.ui.state.PksUiState
import com.example.ui.theme.DamaiThemeId
import com.example.ui.theme.LocalDamaiPalette
import com.example.ui.theme.paletteFor
import com.example.util.DownloadHelper

@Composable
fun DataSettingsTab(
    uiState: PksUiState,
    onOpenLiveWeb: () -> Unit,
    onCopyUrl: () -> Unit,
    onOpenBrowser: () -> Unit,
    onImportCsv: () -> Unit,
    onExportCsv: () -> Unit,
    onDownloadTemplate: () -> Unit,
    onUpsertRecord: (PksRecord) -> Unit,
    onResetDefaultData: () -> Unit,
    onThemeSelected: (DamaiThemeId) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onOpenReport: (DownloadedReport) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalDamaiPalette.current
    var showInputDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp, start = 16.dp, end = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Live Google Apps Script Banner
        item {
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
                    .border(1.dp, palette.accentPrimary.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudSync,
                            contentDescription = null,
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sinkronisasi Web Live",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "Buka Google Apps Script untuk sinkron Google Drive & upload Excel langsung",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary.copy(alpha = 0.85f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onOpenLiveWeb,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_live_web_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudSync,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Buka Dashboard Web Live",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onCopyUrl,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin URL", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onOpenBrowser,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Outlined.OpenInBrowser, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Browser", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Data Management Section
        item {
            SectionHeader(
                title = "Kelola Data PKS",
                subtitle = "${uiState.allRecords.size} baris aktif • Sumber: ${uiState.dataSource.badgeLabel}",
            )
        }

        item {
            PksPanelCard(padding = PaddingValues(vertical = 4.dp)) {
                ActionRow(
                    icon = Icons.Rounded.Add,
                    iconTint = palette.positive,
                    title = "Input / Edit Data Manual",
                    subtitle = "Tambah atau ubah angka TBS, OER, KER & biaya",
                    onClick = { showInputDialog = true },
                    testTag = "manual_input_row",
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                ActionRow(
                    icon = Icons.Outlined.FileUpload,
                    iconTint = palette.accentPrimary,
                    title = "Import File CSV",
                    subtitle = "Muat data produksi & biaya format 20 kolom",
                    onClick = onImportCsv,
                    testTag = "import_csv_row",
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                ActionRow(
                    icon = Icons.Outlined.FileDownload,
                    iconTint = palette.accentTertiary,
                    title = "Export Laporan CSV",
                    subtitle = "Simpan data terfilter ke folder Downloads",
                    onClick = onExportCsv,
                    testTag = "export_csv_row",
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                ActionRow(
                    icon = Icons.Outlined.Description,
                    iconTint = palette.accentSecondary,
                    title = "Unduh Template CSV",
                    subtitle = "Template siap isi sesuai kolom TBS N1 & N2",
                    onClick = onDownloadTemplate,
                    testTag = "template_csv_row",
                )
                HorizontalDivider(color = palette.border.copy(alpha = 0.55f), modifier = Modifier.padding(horizontal = 16.dp))
                ActionRow(
                    icon = Icons.Outlined.RestartAlt,
                    iconTint = palette.warning,
                    title = "Reset ke Simulasi 2026",
                    subtitle = "Kembalikan dataset contoh bawaan Damai Group",
                    onClick = { showResetConfirm = true },
                    testTag = "reset_data_row",
                )
            }
        }

        // Theme Selector (4 exact themes from the web app!)
        item {
            SectionHeader(
                title = "Pilihan Warna Antarmuka",
                subtitle = "Tersimpan otomatis di perangkat Anda",
            )
        }

        item {
            val themes = DamaiThemeId.entries
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeOptionCard(themes[0], uiState.settings.themeId == themes[0], onThemeSelected, Modifier.weight(1f))
                    ThemeOptionCard(themes[1], uiState.settings.themeId == themes[1], onThemeSelected, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeOptionCard(themes[2], uiState.settings.themeId == themes[2], onThemeSelected, Modifier.weight(1f))
                    ThemeOptionCard(themes[3], uiState.settings.themeId == themes[3], onThemeSelected, Modifier.weight(1f))
                }
            }
        }

        // Display Preferences
        item {
            SectionHeader(title = "Tampilan & Perangkat")
        }

        item {
            PksPanelCard(padding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onKeepScreenOnChange(!uiState.settings.keepScreenOn) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = palette.accentTertiary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Layar Tetap Menyala",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                        )
                        Text(
                            text = "Cegah layar tidur saat memantau KPI pabrik",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                        )
                    }
                    Switch(
                        checked = uiState.settings.keepScreenOn,
                        onCheckedChange = onKeepScreenOnChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = palette.bgVoid,
                            checkedTrackColor = palette.positive,
                        ),
                    )
                }
            }
        }

        // Exported Reports History
        if (uiState.exportedReports.isNotEmpty()) {
            item {
                SectionHeader(title = "File Tersimpan")
            }
            item {
                PksPanelCard(padding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        uiState.exportedReports.forEach { report ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenReport(report) }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = null,
                                    tint = palette.positive,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = report.fileName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${DownloadHelper.formatFileSize(report.sizeBytes)} • ${DownloadHelper.formatTimestamp(report.savedAtMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textMuted,
                                    )
                                }
                                Text(
                                    text = "Buka",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accentPrimary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInputDialog) {
        RecordInputDialog(
            units = uiState.availableUnits,
            existingRecords = uiState.allRecords,
            onDismiss = { showInputDialog = false },
            onSave = { record ->
                onUpsertRecord(record)
                showInputDialog = false
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = palette.panelElevated,
            title = { Text("Reset Data?", color = palette.textPrimary) },
            text = {
                Text(
                    "Semua data lokal hasil import atau input manual akan diganti dengan data Simulasi 2026.",
                    color = palette.textSecondary,
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetDefaultData()
                }) {
                    Text("Reset", color = palette.warning, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal", color = palette.textMuted)
                }
            },
        )
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val palette = LocalDamaiPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted,
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun ThemeOptionCard(
    themeId: DamaiThemeId,
    selected: Boolean,
    onSelect: (DamaiThemeId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val swatch = paletteFor(themeId)
    val currentPalette = LocalDamaiPalette.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(swatch.bgDeep)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) swatch.accentPrimary else currentPalette.border,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable { onSelect(themeId) }
            .padding(14.dp)
            .testTag("theme_option_${themeId.key}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(swatch.accentPrimary))
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(swatch.accentSecondary))
                Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(swatch.accentTertiary))
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Aktif",
                    tint = swatch.accentPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = themeId.label,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = swatch.textPrimary,
        )
        Text(
            text = themeId.description,
            style = MaterialTheme.typography.labelSmall,
            color = swatch.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
