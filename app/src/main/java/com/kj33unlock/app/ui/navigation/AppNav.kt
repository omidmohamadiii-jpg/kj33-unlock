package com.kj33unlock.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Usb
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kj33unlock.app.l10n.LocalAppStrings
import com.kj33unlock.app.ui.MainViewModel
import com.kj33unlock.app.ui.screens.ConnectScreen
import com.kj33unlock.app.ui.screens.HomeScreen
import com.kj33unlock.app.ui.screens.LogsScreen
import com.kj33unlock.app.ui.screens.ProbeScreen
import com.kj33unlock.app.ui.screens.SettingsScreen
import com.kj33unlock.app.ui.screens.UnlockScreen
import com.kj33unlock.app.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object ConnectRoute

@Serializable
object ProbeRoute

@Serializable
object UnlockRoute

@Serializable
object LogsRoute

@Serializable
object SettingsRoute

private data class TopLevelDestination(
    val route: Any,
    val labelKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Kj33AppShell(viewModel: MainViewModel) {
    val l = LocalAppStrings.current
    val cs = MaterialTheme.colorScheme
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isSettings = currentDest?.hasRoute<SettingsRoute>() == true

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val logs by viewModel.logs.collectAsStateWithLifecycle()
    val localeCode by viewModel.localeCode.collectAsStateWithLifecycle()
    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val destinations = remember {
        listOf(
            TopLevelDestination(HomeRoute, "home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            TopLevelDestination(ConnectRoute, "connect", Icons.Filled.Usb, Icons.Outlined.Usb, "nav_connect"),
            TopLevelDestination(ProbeRoute, "probe", Icons.Filled.Search, Icons.Outlined.Search, "nav_probe"),
            TopLevelDestination(UnlockRoute, "unlock", Icons.Filled.LockOpen, Icons.Outlined.LockOpen, "nav_unlock"),
            TopLevelDestination(LogsRoute, "logs", Icons.Filled.Article, Icons.Outlined.Article, "nav_logs")
        )
    }

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = cs.surface,
                        titleContentColor = cs.onSurface
                    ),
                    navigationIcon = {
                        if (isSettings) {
                            IconButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.testTag("settings_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = l.t("back")
                                )
                            }
                        }
                    },
                    title = {
                        if (isSettings) {
                            Text(
                                text = l.t("settings"),
                                style = MaterialTheme.typography.titleLarge
                            )
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cs.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Router,
                                        contentDescription = null,
                                        tint = cs.onPrimary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = l.t("appTitle"),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = SpaceGroteskFamily
                                        ),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = l.t("appSubtitle"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = cs.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (!isSettings) {
                            IconButton(
                                onClick = { navController.navigate(SettingsRoute) },
                                modifier = Modifier.testTag("open_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = l.t("settings")
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail && !isSettings) {
                    NavigationBar(containerColor = cs.surface) {
                        destinations.forEach { dest ->
                            val selected = when (dest.route) {
                                HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                ConnectRoute -> currentDest?.hasRoute<ConnectRoute>() == true
                                ProbeRoute -> currentDest?.hasRoute<ProbeRoute>() == true
                                UnlockRoute -> currentDest?.hasRoute<UnlockRoute>() == true
                                LogsRoute -> currentDest?.hasRoute<LogsRoute>() == true
                                else -> false
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = l.t(dest.labelKey)
                                    )
                                },
                                label = { Text(l.t(dest.labelKey), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && !isSettings) {
                    NavigationRail(containerColor = cs.surface) {
                        destinations.forEach { dest ->
                            val selected = when (dest.route) {
                                HomeRoute -> currentDest?.hasRoute<HomeRoute>() == true
                                ConnectRoute -> currentDest?.hasRoute<ConnectRoute>() == true
                                ProbeRoute -> currentDest?.hasRoute<ProbeRoute>() == true
                                UnlockRoute -> currentDest?.hasRoute<UnlockRoute>() == true
                                LogsRoute -> currentDest?.hasRoute<LogsRoute>() == true
                                else -> false
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = l.t(dest.labelKey)
                                    )
                                },
                                label = { Text(l.t(dest.labelKey), maxLines = 1) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                    modifier = Modifier.weight(1f)
                ) {
                    composable<HomeRoute> {
                        HomeScreen(
                            device = uiState.device,
                            onNavigateConnect = { navigateTopLevel(ConnectRoute) },
                            onNavigateProbe = { navigateTopLevel(ProbeRoute) }
                        )
                    }
                    composable<ConnectRoute> {
                        ConnectScreen(
                            device = uiState.device,
                            isDetecting = uiState.isDetecting,
                            onDetect = viewModel::detectDevice
                        )
                    }
                    composable<ProbeRoute> {
                        ProbeScreen(
                            probeResult = uiState.probeResult,
                            isProbing = uiState.isProbing,
                            onRunProbe = viewModel::runProbe
                        )
                    }
                    composable<UnlockRoute> {
                        UnlockScreen(
                            uiState = uiState,
                            methods = viewModel.methods,
                            onSelectMethod = viewModel::selectMethod,
                            onAdminUserChange = viewModel::updateAdminUser,
                            onAdminPassChange = viewModel::updateAdminPass,
                            onFirmwareChange = viewModel::updateFirmwarePath,
                            onToolPathChange = viewModel::updateToolPath,
                            onBackedUpChange = viewModel::updateBackedUp,
                            onStartUnlock = {
                                viewModel.runSelectedUnlock(
                                    onDeviceMissing = {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(l.t("notConnected"))
                                        }
                                    }
                                )
                            }
                        )
                    }
                    composable<LogsRoute> {
                        LogsScreen(
                            logs = logs,
                            formatEntry = viewModel::formatLog,
                            exportText = viewModel::exportLogsText,
                            onClearLogs = viewModel::clearLogs,
                            onCopied = { msg ->
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        )
                    }
                    composable<SettingsRoute> {
                        SettingsScreen(
                            localeCode = localeCode,
                            darkTheme = darkTheme,
                            onSelectLocale = viewModel::setLocale,
                            onToggleTheme = viewModel::setDarkTheme
                        )
                    }
                }
            }
        }
    }
}
