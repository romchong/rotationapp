package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PermissionHelper
import com.example.data.stringsFor
import com.example.ui.screens.AppsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SetupScreen
import kotlinx.coroutines.flow.SharedFlow

private data class NavItem(
    val tab: AppTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val showAttentionDot: Boolean = false,
)

@Composable
fun RotateProScaffold(
    uiState: MainUiState,
    events: SharedFlow<String>,
    viewModel: MainViewModel,
    onRequestNotificationPermission: () -> Unit,
) {
    val context = LocalContext.current
    val strings = stringsFor(uiState.preferences.isKhmer)
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.HOME) }

    BackHandler(enabled = selectedTab != AppTab.HOME) {
        selectedTab = AppTab.HOME
    }

    LaunchedEffect(events) {
        events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navItems = listOf(
        NavItem(AppTab.HOME, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home),
        NavItem(AppTab.APPS, strings.navApps, Icons.Rounded.Apps, Icons.Outlined.Apps),
        NavItem(
            tab = AppTab.SETUP,
            label = strings.navSetup,
            selectedIcon = Icons.Rounded.Shield,
            unselectedIcon = Icons.Outlined.Shield,
            showAttentionDot = !uiState.permissions.overlayGranted,
        ),
        NavItem(AppTab.SETTINGS, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navItems.forEach { item ->
                            NavigationBarItem(
                                selected = selectedTab == item.tab,
                                onClick = { selectedTab = item.tab },
                                icon = {
                                    NavItemIcon(
                                        item = item,
                                        selected = selectedTab == item.tab,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        navItems.forEach { item ->
                            NavigationRailItem(
                                selected = selectedTab == item.tab,
                                onClick = { selectedTab = item.tab },
                                icon = {
                                    NavItemIcon(
                                        item = item,
                                        selected = selectedTab == item.tab,
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("rail_${item.tab.name.lowercase()}"),
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }

                val screenPadding = if (useNavRail) {
                    PaddingValues(
                        top = innerPadding.calculateTopPadding(),
                        bottom = innerPadding.calculateBottomPadding(),
                    )
                } else {
                    innerPadding
                }

                Crossfade(
                    targetState = selectedTab,
                    label = "tab_crossfade",
                    modifier = Modifier
                        .weight(1f)
                        .padding(
                            start = if (useNavRail) 0.dp else 0.dp,
                            end = 0.dp,
                        ),
                ) { tab ->
                    when (tab) {
                        AppTab.HOME -> HomeScreen(
                            uiState = uiState,
                            strings = strings,
                            onToggleService = {
                                viewModel.toggleMasterService(context) {
                                    selectedTab = AppTab.SETUP
                                }
                            },
                            onSelectMode = { mode ->
                                viewModel.selectGlobalMode(context, mode) {
                                    selectedTab = AppTab.SETUP
                                }
                            },
                            onToggleSystemAutoRotate = { enabled ->
                                viewModel.toggleSystemAutoRotate(context, enabled) {
                                    selectedTab = AppTab.SETUP
                                }
                            },
                            onToggleProtectHome = viewModel::setProtectHomeScreen,
                            onAddControlTile = { viewModel.requestAddControlPanelTile(context) },
                            onOpenSetup = { selectedTab = AppTab.SETUP },
                            onOpenApps = { selectedTab = AppTab.APPS },
                            contentPadding = screenPadding,
                        )

                        AppTab.APPS -> AppsScreen(
                            uiState = uiState,
                            strings = strings,
                            onSearchChange = viewModel::setSearchQuery,
                            onFilterChange = viewModel::setFilter,
                            onSetAppRule = viewModel::setAppRule,
                            onBatchAutoLand = viewModel::applyAutoLandscapeToAllVisible,
                            onResetAllRules = viewModel::clearAllRules,
                            onOpenSetup = { selectedTab = AppTab.SETUP },
                            contentPadding = screenPadding,
                        )

                        AppTab.SETUP -> SetupScreen(
                            uiState = uiState,
                            strings = strings,
                            onRequestOverlay = {
                                PermissionHelper.safeLaunchSettings(
                                    context,
                                    PermissionHelper.overlaySettingsIntent(context),
                                )
                            },
                            onRequestWriteSettings = {
                                PermissionHelper.safeLaunchSettings(
                                    context,
                                    PermissionHelper.writeSettingsIntent(context),
                                )
                            },
                            onRequestUsageAccess = {
                                PermissionHelper.safeLaunchSettings(
                                    context,
                                    PermissionHelper.usageAccessIntent(),
                                )
                            },
                            onRequestNotifications = onRequestNotificationPermission,
                            onRequestBattery = {
                                PermissionHelper.safeLaunchSettings(
                                    context,
                                    PermissionHelper.batteryOptimizationIntent(),
                                )
                            },
                            onAddControlTile = { viewModel.requestAddControlPanelTile(context) },
                            contentPadding = screenPadding,
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            strings = strings,
                            onTogglePerAppRules = viewModel::setPerAppRulesEnabled,
                            onToggleProtectHome = viewModel::setProtectHomeScreen,
                            onToggleStartOnBoot = viewModel::setStartOnBoot,
                            onToggleQuickNotification = viewModel::setShowQuickNotification,
                            onSelectDefaultMode = { mode ->
                                viewModel.selectGlobalMode(context, mode) {
                                    selectedTab = AppTab.SETUP
                                }
                            },
                            onSelectLanguage = viewModel::setLanguage,
                            onSelectTheme = viewModel::setThemePreference,
                            contentPadding = screenPadding,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItemIcon(
    item: NavItem,
    selected: Boolean,
) {
    val icon = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.showAttentionDot) {
        BadgedBox(
            badge = {
                Badge(containerColor = MaterialTheme.colorScheme.tertiary)
            },
        ) {
            Icon(imageVector = icon, contentDescription = item.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = item.label)
    }
}
