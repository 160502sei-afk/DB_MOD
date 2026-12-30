package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.IndigoDeep

@Composable
fun DashboardBottomBar(
    canGoBack: Boolean,
    isLoading: Boolean,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onShare: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(IndigoDeep)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        HorizontalDivider(thickness = 1.dp, color = IndigoBorder.copy(alpha = 0.7f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BarActionButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = stringResource(R.string.nav_back),
                enabled = canGoBack,
                highlighted = false,
                testTag = "nav_back_button",
                onClick = onBack,
                modifier = Modifier.weight(1f),
            )
            BarActionButton(
                icon = Icons.Rounded.Refresh,
                label = stringResource(R.string.nav_reload),
                enabled = true,
                highlighted = isLoading,
                testTag = "nav_reload_button",
                onClick = onReload,
                modifier = Modifier.weight(1f),
            )
            BarActionButton(
                icon = Icons.Rounded.Home,
                label = stringResource(R.string.nav_home),
                enabled = true,
                highlighted = false,
                testTag = "nav_home_button",
                onClick = onHome,
                modifier = Modifier.weight(1f),
            )
            BarActionButton(
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.nav_share),
                enabled = true,
                highlighted = false,
                testTag = "nav_share_button",
                onClick = onShare,
                modifier = Modifier.weight(1f),
            )
            BarActionButton(
                icon = Icons.Rounded.Tune,
                label = stringResource(R.string.nav_settings),
                enabled = true,
                highlighted = false,
                testTag = "nav_settings_button",
                onClick = onOpenSettings,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun DashboardSideRail(
    canGoBack: Boolean,
    isLoading: Boolean,
    onBack: () -> Unit,
    onReload: () -> Unit,
    onHome: () -> Unit,
    onShare: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .background(IndigoDeep)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Vertical + WindowInsetsSides.Start
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .width(72.dp)
                .fillMaxHeight()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BarActionButton(
                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                label = stringResource(R.string.nav_back),
                enabled = canGoBack,
                highlighted = false,
                testTag = "rail_back_button",
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
            )
            BarActionButton(
                icon = Icons.Rounded.Refresh,
                label = stringResource(R.string.nav_reload),
                enabled = true,
                highlighted = isLoading,
                testTag = "rail_reload_button",
                onClick = onReload,
                modifier = Modifier.fillMaxWidth(),
            )
            BarActionButton(
                icon = Icons.Rounded.Home,
                label = stringResource(R.string.nav_home),
                enabled = true,
                highlighted = false,
                testTag = "rail_home_button",
                onClick = onHome,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.weight(1f))
            BarActionButton(
                icon = Icons.Rounded.Share,
                label = stringResource(R.string.nav_share),
                enabled = true,
                highlighted = false,
                testTag = "rail_share_button",
                onClick = onShare,
                modifier = Modifier.fillMaxWidth(),
            )
            BarActionButton(
                icon = Icons.Rounded.Tune,
                label = stringResource(R.string.nav_settings),
                enabled = true,
                highlighted = false,
                testTag = "rail_settings_button",
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        VerticalDivider(thickness = 1.dp, color = IndigoBorder.copy(alpha = 0.7f))
    }
}

@Composable
private fun BarActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    highlighted: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = when {
        highlighted -> IndigoAccent
        enabled -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    }

    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (highlighted) {
                    Modifier
                        .background(IndigoAccent.copy(alpha = 0.14f))
                        .border(1.dp, IndigoAccent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .clickable(enabled = enabled, onClick = onClick)
            .alpha(if (enabled) 1f else 0.6f)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(21.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
