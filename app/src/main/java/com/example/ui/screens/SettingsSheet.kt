package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DashboardPreferences
import com.example.data.DownloadedReport
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoPanel
import com.example.ui.theme.IndigoVoid
import com.example.ui.theme.RoseError
import com.example.ui.webview.DashboardUiState
import com.example.util.DownloadHelper
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    uiState: DashboardUiState,
    onDismiss: () -> Unit,
    onCopyUrl: () -> Unit,
    onOpenBrowser: () -> Unit,
    onUpdateUrl: (String) -> Boolean,
    onResetUrl: () -> Unit,
    onZoomChange: (Int) -> Unit,
    onDesktopModeChange: (Boolean) -> Unit,
    onKeepScreenOnChange: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onOpenReport: (DownloadedReport) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showUrlDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IndigoDeep,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = IndigoVoid.copy(alpha = 0.72f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.settings_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                StatusBadge(
                    isOnline = uiState.isOnline,
                    isLoading = uiState.isPageLoading,
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Connection Section
            SectionLabel(stringResource(R.string.settings_section_connection))
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IndigoPanel)
                    .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
            ) {
                Text(
                    text = stringResource(R.string.settings_endpoint_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = GoldAccent,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiState.settings.dashboardUrl,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onCopyUrl,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("copy_url_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_url),
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_copy),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                    OutlinedButton(
                        onClick = { showUrlDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("edit_url_button"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.settings_edit_url),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onOpenBrowser,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_open_browser_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.OpenInBrowser,
                        contentDescription = stringResource(R.string.cd_external_browser),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_open_browser),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Display Section
            SectionLabel(stringResource(R.string.settings_section_display))
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IndigoPanel)
                    .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp))
                    .padding(vertical = 8.dp),
            ) {
                var sliderValue by remember(uiState.settings.textZoomPercent) {
                    mutableFloatStateOf(uiState.settings.textZoomPercent.toFloat())
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FormatSize,
                        contentDescription = stringResource(R.string.cd_zoom_icon),
                        tint = IndigoAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.settings_zoom_label),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.settings_zoom_value, sliderValue.roundToInt()),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldAccent,
                    )
                }
                Slider(
                    value = sliderValue,
                    onValueChange = { sliderValue = it },
                    onValueChangeFinished = {
                        onZoomChange((sliderValue / 5f).roundToInt() * 5)
                    },
                    valueRange = 80f..130f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = EmeraldAccent,
                        activeTrackColor = EmeraldAccent,
                        inactiveTrackColor = IndigoBorder,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 14.dp)
                        .testTag("zoom_slider"),
                )

                HorizontalDivider(
                    color = IndigoBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )

                SettingToggleRow(
                    icon = Icons.Outlined.DesktopWindows,
                    iconDesc = stringResource(R.string.cd_desktop_icon),
                    title = stringResource(R.string.settings_desktop_mode),
                    subtitle = stringResource(R.string.settings_desktop_mode_desc),
                    checked = uiState.settings.desktopMode,
                    onCheckedChange = onDesktopModeChange,
                    testTag = "desktop_mode_switch",
                )

                HorizontalDivider(
                    color = IndigoBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                )

                SettingToggleRow(
                    icon = Icons.Outlined.WbSunny,
                    iconDesc = stringResource(R.string.cd_screen_icon),
                    title = stringResource(R.string.settings_keep_screen_on),
                    subtitle = stringResource(R.string.settings_keep_screen_on_desc),
                    checked = uiState.settings.keepScreenOn,
                    onCheckedChange = onKeepScreenOnChange,
                    testTag = "keep_screen_on_switch",
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Storage & Exports Section
            SectionLabel(stringResource(R.string.settings_section_data))
            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(IndigoPanel)
                    .border(1.dp, IndigoBorder, RoundedCornerShape(16.dp)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showClearCacheDialog = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                        .testTag("clear_cache_row"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CleaningServices,
                        contentDescription = stringResource(R.string.cd_cache_icon),
                        tint = GoldAccent,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.settings_clear_cache),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(R.string.settings_clear_cache_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                HorizontalDivider(
                    color = IndigoBorder.copy(alpha = 0.6f),
                    modifier = Modifier.padding(horizontal = 14.dp),
                )

                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.settings_downloads_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (uiState.downloadedReports.isEmpty()) {
                        Text(
                            text = stringResource(R.string.settings_downloads_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        )
                    } else {
                        uiState.downloadedReports.forEach { report ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onOpenReport(report) }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = stringResource(R.string.cd_download_icon),
                                    tint = EmeraldAccent,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = report.fileName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${DownloadHelper.formatFileSize(report.sizeBytes)} • ${DownloadHelper.formatTimestamp(report.savedAtMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.action_open),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IndigoAccent,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        EditUrlDialog(
            currentUrl = uiState.settings.dashboardUrl,
            onDismiss = { showUrlDialog = false },
            onSave = { newUrl ->
                val ok = onUpdateUrl(newUrl)
                if (ok) showUrlDialog = false
                ok
            },
            onReset = {
                onResetUrl()
                showUrlDialog = false
            },
        )
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            containerColor = IndigoPanel,
            title = {
                Text(
                    text = stringResource(R.string.settings_clear_cache_confirm_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_clear_cache_confirm_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearCacheDialog = false
                        onClearCache()
                    },
                    modifier = Modifier.testTag("confirm_clear_cache_button"),
                ) {
                    Text(
                        text = stringResource(R.string.settings_confirm_clear),
                        color = GoldAccent,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun StatusBadge(
    isOnline: Boolean,
    isLoading: Boolean,
) {
    val dotColor = when {
        !isOnline -> RoseError
        isLoading -> GoldAccent
        else -> EmeraldAccent
    }
    val label = when {
        !isOnline -> stringResource(R.string.status_offline)
        isLoading -> stringResource(R.string.status_loading)
        else -> stringResource(R.string.status_online)
    }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(dotColor.copy(alpha = 0.14f))
            .border(1.dp, dotColor.copy(alpha = 0.35f), CircleShape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = dotColor,
        )
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    iconDesc: String,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = iconDesc,
            tint = IndigoAccent,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = IndigoVoid,
                checkedTrackColor = EmeraldAccent,
            ),
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun EditUrlDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Boolean,
    onReset: () -> Unit,
) {
    var draft by remember { mutableStateOf(currentUrl) }
    var isInvalid by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IndigoPanel,
        title = {
            Text(
                text = stringResource(R.string.settings_url_dialog_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = draft,
                    onValueChange = {
                        draft = it
                        if (isInvalid && DashboardPreferences.isValidHttpsUrl(it.trim())) {
                            isInvalid = false
                        }
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.settings_url_dialog_hint),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    isError = isInvalid,
                    supportingText = if (isInvalid) {
                        {
                            Text(
                                text = stringResource(R.string.msg_url_invalid),
                                color = RoseError,
                            )
                        }
                    } else {
                        null
                    },
                    singleLine = false,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_input_field"),
                )
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("reset_url_button"),
                ) {
                    Text(
                        text = stringResource(R.string.action_reset),
                        color = GoldAccent,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val ok = onSave(draft)
                    if (!ok) isInvalid = true
                },
                modifier = Modifier.testTag("save_url_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    color = EmeraldAccent,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
