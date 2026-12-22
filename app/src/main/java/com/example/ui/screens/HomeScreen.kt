package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppStrings
import com.example.model.OrientationMode
import com.example.ui.MainUiState
import com.example.ui.components.HeroControlCard
import com.example.ui.components.ModeTileCard
import com.example.ui.components.OrientationSensorCard
import com.example.ui.components.SectionHeader

@Composable
fun HomeScreen(
    uiState: MainUiState,
    strings: AppStrings,
    onToggleService: () -> Unit,
    onSelectMode: (OrientationMode) -> Unit,
    onToggleSystemAutoRotate: (Boolean) -> Unit,
    onToggleProtectHome: (Boolean) -> Unit,
    onAddControlTile: () -> Unit,
    onOpenSetup: () -> Unit,
    onOpenApps: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val activeMode = if (uiState.runtime.isRunning) {
        uiState.runtime.activeMode
    } else {
        uiState.preferences.globalMode
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWide = maxWidth >= 720.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = if (isWide) 24.dp else 16.dp,
                end = if (isWide) 24.dp else 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                HomeTopHeader(strings = strings, isTablet = uiState.deviceInfo.isTablet)
            }

            if (isWide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            HeroControlCard(
                                strings = strings,
                                isRunning = uiState.runtime.isRunning,
                                activeMode = activeMode,
                                isTablet = uiState.deviceInfo.isTablet,
                                overlayGranted = uiState.permissions.overlayGranted,
                                usingCustomRule = uiState.runtime.usingCustomRule,
                                onToggleService = onToggleService,
                                onOpenSetup = onOpenSetup,
                            )
                            OrientationSensorCard(
                                strings = strings,
                                sensorAngle = uiState.sensorAngle,
                                displayRotationDegrees = uiState.deviceInfo.currentRotationDegrees,
                                isTablet = uiState.deviceInfo.isTablet,
                            )
                            QuickStatsRow(
                                uiState = uiState,
                                strings = strings,
                                onOpenSetup = onOpenSetup,
                                onOpenApps = onOpenApps,
                            )
                            SystemAutoRotateCard(
                                strings = strings,
                                enabled = uiState.deviceInfo.isSystemAutoRotateOn,
                                granted = uiState.permissions.writeSettingsGranted,
                                onToggle = onToggleSystemAutoRotate,
                            )
                            ProtectHomeScreenCard(
                                strings = strings,
                                enabled = uiState.preferences.protectHomeScreen,
                                usageAccessGranted = uiState.permissions.usageStatsGranted,
                                onToggle = onToggleProtectHome,
                                onOpenSetup = onOpenSetup,
                            )
                            AddControlTileCard(
                                strings = strings,
                                onAddTile = onAddControlTile,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            SectionHeader(
                                title = strings.quickModesTitle,
                                subtitle = strings.quickModesSubtitle,
                                badge = strings.allDevicesBadge,
                            )
                            ModesGrid(
                                modes = OrientationMode.entries,
                                selectedMode = uiState.preferences.globalMode,
                                isKhmer = strings.isKhmer,
                                onSelectMode = onSelectMode,
                            )
                        }
                    }
                }
            } else {
                item {
                    HeroControlCard(
                        strings = strings,
                        isRunning = uiState.runtime.isRunning,
                        activeMode = activeMode,
                        isTablet = uiState.deviceInfo.isTablet,
                        overlayGranted = uiState.permissions.overlayGranted,
                        usingCustomRule = uiState.runtime.usingCustomRule,
                        onToggleService = onToggleService,
                        onOpenSetup = onOpenSetup,
                    )
                }

                item {
                    QuickStatsRow(
                        uiState = uiState,
                        strings = strings,
                        onOpenSetup = onOpenSetup,
                        onOpenApps = onOpenApps,
                    )
                }

                item {
                    OrientationSensorCard(
                        strings = strings,
                        sensorAngle = uiState.sensorAngle,
                        displayRotationDegrees = uiState.deviceInfo.currentRotationDegrees,
                        isTablet = uiState.deviceInfo.isTablet,
                    )
                }

                item {
                    SystemAutoRotateCard(
                        strings = strings,
                        enabled = uiState.deviceInfo.isSystemAutoRotateOn,
                        granted = uiState.permissions.writeSettingsGranted,
                        onToggle = onToggleSystemAutoRotate,
                    )
                }

                item {
                    ProtectHomeScreenCard(
                        strings = strings,
                        enabled = uiState.preferences.protectHomeScreen,
                        usageAccessGranted = uiState.permissions.usageStatsGranted,
                        onToggle = onToggleProtectHome,
                        onOpenSetup = onOpenSetup,
                    )
                }

                item {
                    AddControlTileCard(
                        strings = strings,
                        onAddTile = onAddControlTile,
                    )
                }

                item {
                    SectionHeader(
                        title = strings.quickModesTitle,
                        subtitle = strings.quickModesSubtitle,
                        badge = strings.allDevicesBadge,
                    )
                }

                item {
                    ModesGrid(
                        modes = OrientationMode.entries,
                        selectedMode = uiState.preferences.globalMode,
                        isKhmer = strings.isKhmer,
                        onSelectMode = onSelectMode,
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun HomeTopHeader(
    strings: AppStrings,
    isTablet: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = strings.appSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Text(
                text = if (isTablet) strings.deviceTablet else strings.allDevicesBadge,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun QuickStatsRow(
    uiState: MainUiState,
    strings: AppStrings,
    onOpenSetup: () -> Unit,
    onOpenApps: () -> Unit,
) {
    val activeRulesCount = uiState.rulesMap.values.count { it.isEnabled }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        StatActionCard(
            icon = Icons.Rounded.Layers,
            label = if (uiState.runtime.overlayAttached) strings.overlayRunning else strings.overlayStandby,
            value = "${uiState.permissions.coreGrantedCount}/${uiState.permissions.totalCoreCount}",
            onClick = onOpenSetup,
            modifier = Modifier
                .weight(1f)
                .testTag("stat_permissions_card"),
        )
        StatActionCard(
            icon = Icons.Rounded.Apps,
            label = strings.navApps,
            value = "$activeRulesCount ${strings.rulesCountSuffix}",
            onClick = onOpenApps,
            modifier = Modifier
                .weight(1f)
                .testTag("stat_apps_card"),
        )
    }
}

@Composable
private fun StatActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SystemAutoRotateCard(
    strings: AppStrings,
    enabled: Boolean,
    granted: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (granted) Icons.Rounded.AutoMode else Icons.Rounded.Shield,
                contentDescription = strings.systemAutoRotateLabel,
                tint = if (granted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.size(24.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.systemAutoRotateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (granted) strings.granted else strings.missing,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("system_auto_rotate_switch"),
            )
        }
    }
}

@Composable
private fun ProtectHomeScreenCard(
    strings: AppStrings,
    enabled: Boolean,
    usageAccessGranted: Boolean,
    onToggle: (Boolean) -> Unit,
    onOpenSetup: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = strings.protectHomeTitle,
                    tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.protectHomeTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.protectHomeDesc,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("protect_home_switch"),
                )
            }
        }

        if (enabled && !usageAccessGranted) {
            Surface(
                onClick = onOpenSetup,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_overlap_warning_card"),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.homeOverlapWarningTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Text(
                            text = strings.homeOverlapWarningBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddControlTileCard(
    strings: AppStrings,
    onAddTile: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.DashboardCustomize,
                contentDescription = strings.addTileTitle,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = strings.addTileTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = strings.addTileDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Button(
                onClick = onAddTile,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_control_tile_button"),
            ) {
                Text(strings.addTileButton)
            }
        }
    }
}

@Composable
private fun ModesGrid(
    modes: List<OrientationMode>,
    selectedMode: OrientationMode,
    isKhmer: Boolean,
    onSelectMode: (OrientationMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        modes.chunked(2).forEach { rowModes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                rowModes.forEach { mode ->
                    ModeTileCard(
                        mode = mode,
                        isSelected = mode == selectedMode,
                        isKhmer = isKhmer,
                        onClick = { onSelectMode(mode) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (rowModes.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
