package com.supplerhino.uppercask.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Liquor
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.supplerhino.uppercask.MainViewModel
import com.supplerhino.uppercask.R
import com.supplerhino.uppercask.data.ThemeMode
import com.supplerhino.uppercask.data.formatExportedAt
import com.supplerhino.uppercask.ui.components.ConfirmDialog
import com.supplerhino.uppercask.ui.components.Rule
import com.supplerhino.uppercask.ui.components.WoodBackground
import com.supplerhino.uppercask.ui.screens.InsightsScreen
import com.supplerhino.uppercask.ui.screens.LogDetailScreen
import com.supplerhino.uppercask.ui.screens.LogFormScreen
import com.supplerhino.uppercask.ui.screens.SettingsScreen
import com.supplerhino.uppercask.ui.screens.ShelfScreen
import com.supplerhino.uppercask.ui.theme.AlegreyaSans
import com.supplerhino.uppercask.ui.theme.LocalUpperCaskPalette
import com.supplerhino.uppercask.ui.theme.Rye
import com.supplerhino.uppercask.ui.theme.UpperCaskTheme

object Routes {
    const val SHELF = "shelf"
    const val INSIGHTS = "insights"
    const val SETTINGS = "settings"

    const val ARG_LOG_ID = "logId"

    const val LOG_DETAIL_PATTERN = "log/{$ARG_LOG_ID}"
    const val LOG_FORM_PATTERN = "logForm?$ARG_LOG_ID={$ARG_LOG_ID}"

    val topLevel = setOf(SHELF, INSIGHTS, SETTINGS)

    fun logDetail(logId: String): String = "log/$logId"

    fun logForm(logId: String? = null): String =
        if (logId == null) "logForm" else "logForm?$ARG_LOG_ID=$logId"
}

@Composable
fun UpperCaskApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (uiState.data.settings.theme) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    UpperCaskTheme(darkTheme = darkTheme) {
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.events.collect { message ->
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(message)
            }
        }

        if (uiState.isLoading) {
            LoadingScreen()
        } else {
            MainScaffold(
                uiState = uiState,
                viewModel = viewModel,
                snackbarHostState = snackbarHostState,
            )
        }

        ImportDialogs(uiState = uiState, viewModel = viewModel)
    }
}

@Composable
private fun MainScaffold(
    uiState: com.supplerhino.uppercask.UpperCaskUiState,
    viewModel: MainViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val c = LocalUpperCaskPalette.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val data = uiState.data

    Box(modifier = Modifier.fillMaxSize()) {
        WoodBackground(modifier = Modifier.matchParentSize())
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (currentRoute != null && currentRoute in Routes.topLevel) {
                    BottomLedgerBar(
                        currentRoute = currentRoute,
                        onNavigate = { route -> navController.navigateTopLevel(route) },
                    )
                }
            },
        ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SHELF,
            modifier = Modifier
                .padding(innerPadding)
                .imePadding(),
        ) {
            composable(Routes.SHELF) {
                ShelfScreen(
                    data = data,
                    onLogWhiskey = { navController.navigate(Routes.logForm()) },
                    onOpenLog = { logId -> navController.navigate(Routes.logDetail(logId)) },
                )
            }

            composable(Routes.INSIGHTS) {
                InsightsScreen(
                    data = data,
                    onLogWhiskey = { navController.navigate(Routes.logForm()) },
                    onOpenLog = { logId -> navController.navigate(Routes.logDetail(logId)) },
                )
            }

            composable(Routes.SETTINGS) {
                SettingsScreen(
                    data = data,
                    onSaveProfile = viewModel::saveProfile,
                    onSetTheme = viewModel::setTheme,
                    onExportTo = viewModel::exportBackup,
                    onImportFrom = viewModel::prepareImport,
                    onEraseLibrary = viewModel::eraseLibrary,
                )
            }

            composable(
                route = Routes.LOG_DETAIL_PATTERN,
                arguments = listOf(
                    navArgument(Routes.ARG_LOG_ID) { type = NavType.StringType },
                ),
            ) { entry ->
                val logId = entry.arguments?.getString(Routes.ARG_LOG_ID).orEmpty()
                LogDetailScreen(
                    logId = logId,
                    data = data,
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.logForm(id)) },
                    onToggleFavorite = viewModel::toggleFavorite,
                    onSetColour = viewModel::setColour,
                    onDelete = viewModel::deleteLog,
                )
            }

            composable(
                route = Routes.LOG_FORM_PATTERN,
                arguments = listOf(
                    navArgument(Routes.ARG_LOG_ID) {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    },
                ),
            ) { entry ->
                val logId = entry.arguments?.getString(Routes.ARG_LOG_ID)
                LogFormScreen(
                    logId = logId,
                    data = data,
                    onBack = { navController.popBackStack() },
                    onSave = viewModel::saveLog,
                )
            }
        }
        }
    }
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

private data class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Flat three-cell ledger bar. The selected cell is filled with golden sun and exposes
 * its selected state as a tab; thin ink rules divide the cells, and the system
 * navigation inset continues the paper strip below.
 */
@Composable
private fun BottomLedgerBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val c = LocalUpperCaskPalette.current
    val destinations = listOf(
        BottomDestination(Routes.SHELF, "Shelf", Icons.Rounded.Liquor),
        BottomDestination(Routes.INSIGHTS, "Insights", Icons.Rounded.Insights),
        BottomDestination(Routes.SETTINGS, "Settings", Icons.Rounded.Tune),
    )
    Surface(color = c.panel) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Rule(color = c.brass, thickness = 2.dp)
            Rule(color = c.ink.copy(alpha = 0.35f), thickness = 1.dp)
            Row(modifier = Modifier.fillMaxWidth().height(66.dp)) {
                destinations.forEachIndexed { index, destination ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .padding(vertical = 10.dp)
                                .background(c.brass.copy(alpha = 0.7f)),
                        )
                    }
                    val selected = currentRoute == destination.route
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (selected) c.wax else c.panel)
                            .selectable(
                                selected = selected,
                                role = Role.Tab,
                                onClick = { if (!selected) onNavigate(destination.route) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            // The text label sits in the same selectable cell, so the
                            // icon is decorative to avoid a doubled announcement.
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = null,
                                tint = if (selected) c.onWax else c.ink,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = destination.label.uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = AlegreyaSans,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.1.sp,
                                    fontSize = 11.5.sp,
                                ),
                                color = if (selected) c.onWax else c.ink,
                            )
                        }
                    }
                }
            }
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .background(c.panel),
            )
        }
    }
}

@Composable
private fun ImportDialogs(
    uiState: com.supplerhino.uppercask.UpperCaskUiState,
    viewModel: MainViewModel,
) {
    val c = LocalUpperCaskPalette.current

    // Backup packing/reading/restoring blocks the UI briefly so a large library cannot
    // be exported or imported twice by an impatient double tap.
    uiState.busyMessage?.let { message ->
        AlertDialog(
            onDismissRequest = {},
            containerColor = c.panel,
            shape = RectangleShape,
            titleContentColor = c.ink,
            textContentColor = c.inkMuted,
            title = {
                Text(
                    text = message.uppercase(),
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        color = c.wax,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Keep this screen open.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {},
        )
    }

    uiState.pendingImport?.let { preview ->
        val current = uiState.data
        val backupLogs = preview.data.logs.size
        val backupPhotos = preview.photos.size
        val message = buildString {
            append("Backup exported ")
            append(formatExportedAt(preview.exportedAt))
            append(". It holds $backupLogs log${if (backupLogs == 1) "" else "s"} and $backupPhotos label photo${if (backupPhotos == 1) "" else "s"}.")
            if (current.logs.isNotEmpty()) {
                append(" This replaces the ${current.logs.size} log${if (current.logs.size == 1) "" else "s"} currently on this device.")
            }
        }
        ConfirmDialog(
            title = "Restore this backup?",
            message = message,
            confirmLabel = "Restore backup",
            onConfirm = viewModel::confirmImport,
            onDismiss = viewModel::cancelImport,
        )
    }

    uiState.importError?.let { error ->
        AlertDialog(
            onDismissRequest = viewModel::dismissImportError,
            containerColor = c.panel,
            shape = RectangleShape,
            titleContentColor = c.ink,
            textContentColor = c.inkMuted,
            title = {
                Text(
                    text = "CAN'T IMPORT THAT FILE",
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissImportError) {
                    Text(
                        text = "OK",
                        color = c.wax,
                        fontWeight = FontWeight.Bold,
                    )
                }
            },
        )
    }
}

/** Branded launch screen while the private library is read from disk. */
@Composable
private fun LoadingScreen() {
    val c = LocalUpperCaskPalette.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        WoodBackground(modifier = Modifier.matchParentSize())
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            com.supplerhino.uppercask.ui.components.CaskSeal(size = 132.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                text = "UPPERCASK",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = Rye,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.sp,
                ),
                color = c.onWood,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "WHISKEY LEDGER",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = AlegreyaSans,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 2.4.sp,
                ),
                color = c.woodAccent,
            )
            Spacer(Modifier.height(26.dp))
            CircularProgressIndicator(
                color = c.woodAccent,
                trackColor = c.onWood.copy(alpha = 0.18f),
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
