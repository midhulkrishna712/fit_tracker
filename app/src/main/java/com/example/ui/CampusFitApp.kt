package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarViewWeek
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.ActivityEntry
import com.example.ui.components.ClearAllConfirmDialog
import com.example.ui.components.EditGoalDialog
import com.example.ui.components.LogActivitySheet
import com.example.ui.theme.CampusBackground
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusGreenMuted
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeSoft
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CampusFitApp(viewModel: CampusFitViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showLogSheet by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }

    // Refresh local date whenever app returns to foreground.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshDate()
    }

    // Automatically refresh local date when local midnight passes while app is open.
    LaunchedEffect(uiState.todayKey) {
        val waitMillis = viewModel.millisUntilNextMidnight()
        delay(waitMillis)
        viewModel.refreshDate()
    }

    BackHandler(enabled = uiState.selectedTab == CampusTab.WEEK) {
        viewModel.selectTab(CampusTab.TODAY)
    }

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    fun handleDeleteEntry(entry: ActivityEntry) {
        val deleted = viewModel.deleteActivity(entry.id) ?: return
        val label = context.getString(deleted.type.labelRes)
        val message = context.getString(R.string.snackbar_entry_deleted, label, deleted.minutes)
        val undoLabel = context.getString(R.string.action_undo)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreActivity(deleted)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CampusBackground),
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = CampusBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = RoundedCornerShape(14.dp),
                        containerColor = CampusDeepGreen,
                        contentColor = CampusWhite,
                        actionColor = CampusLime,
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = CampusBorder)
                        NavigationBar(
                            containerColor = CampusSurface,
                            tonalElevation = 0.dp,
                        ) {
                            NavigationBarItem(
                                selected = uiState.selectedTab == CampusTab.TODAY,
                                onClick = { viewModel.selectTab(CampusTab.TODAY) },
                                modifier = Modifier.testTag("nav_today"),
                                icon = {
                                    Icon(
                                        imageVector = if (uiState.selectedTab == CampusTab.TODAY) {
                                            Icons.Rounded.Today
                                        } else {
                                            Icons.Outlined.Today
                                        },
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_today)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CampusDeepGreen,
                                    selectedTextColor = CampusDeepGreen,
                                    indicatorColor = CampusLimeSoft,
                                    unselectedIconColor = CampusGreenMuted,
                                    unselectedTextColor = CampusGreenMuted,
                                ),
                            )
                            NavigationBarItem(
                                selected = uiState.selectedTab == CampusTab.WEEK,
                                onClick = { viewModel.selectTab(CampusTab.WEEK) },
                                modifier = Modifier.testTag("nav_week"),
                                icon = {
                                    Icon(
                                        imageVector = if (uiState.selectedTab == CampusTab.WEEK) {
                                            Icons.Rounded.CalendarViewWeek
                                        } else {
                                            Icons.Outlined.CalendarViewWeek
                                        },
                                        contentDescription = null,
                                    )
                                },
                                label = { Text(stringResource(R.string.nav_week)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CampusDeepGreen,
                                    selectedTextColor = CampusDeepGreen,
                                    indicatorColor = CampusLimeSoft,
                                    unselectedIconColor = CampusGreenMuted,
                                    unselectedTextColor = CampusGreenMuted,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    NavigationRail(
                        containerColor = CampusSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets(0)),
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))
                        NavigationRailItem(
                            selected = uiState.selectedTab == CampusTab.TODAY,
                            onClick = { viewModel.selectTab(CampusTab.TODAY) },
                            modifier = Modifier.testTag("nav_today"),
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == CampusTab.TODAY) {
                                        Icons.Rounded.Today
                                    } else {
                                        Icons.Outlined.Today
                                    },
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_today)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CampusDeepGreen,
                                selectedTextColor = CampusDeepGreen,
                                indicatorColor = CampusLimeSoft,
                                unselectedIconColor = CampusGreenMuted,
                                unselectedTextColor = CampusGreenMuted,
                            ),
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        NavigationRailItem(
                            selected = uiState.selectedTab == CampusTab.WEEK,
                            onClick = { viewModel.selectTab(CampusTab.WEEK) },
                            modifier = Modifier.testTag("nav_week"),
                            icon = {
                                Icon(
                                    imageVector = if (uiState.selectedTab == CampusTab.WEEK) {
                                        Icons.Rounded.CalendarViewWeek
                                    } else {
                                        Icons.Outlined.CalendarViewWeek
                                    },
                                    contentDescription = null,
                                )
                            },
                            label = { Text(stringResource(R.string.nav_week)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = CampusDeepGreen,
                                selectedTextColor = CampusDeepGreen,
                                indicatorColor = CampusLimeSoft,
                                unselectedIconColor = CampusGreenMuted,
                                unselectedTextColor = CampusGreenMuted,
                            ),
                        )
                    }
                    VerticalDivider(thickness = 1.dp, color = CampusBorder)
                    Box(modifier = Modifier.weight(1f)) {
                        ActiveTabContent(
                            uiState = uiState,
                            onOpenLogSheet = { showLogSheet = true },
                            onOpenGoalDialog = { showGoalDialog = true },
                            onOpenClearDialog = { showClearDialog = true },
                            onAddWater = { viewModel.addWater() },
                            onUndoWater = { viewModel.undoLastWaterToday() },
                            onDeleteEntry = ::handleDeleteEntry,
                            onSelectWeekDay = { viewModel.selectWeekDay(it) },
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    ActiveTabContent(
                        uiState = uiState,
                        onOpenLogSheet = { showLogSheet = true },
                        onOpenGoalDialog = { showGoalDialog = true },
                        onOpenClearDialog = { showClearDialog = true },
                        onAddWater = { viewModel.addWater() },
                        onUndoWater = { viewModel.undoLastWaterToday() },
                        onDeleteEntry = ::handleDeleteEntry,
                        onSelectWeekDay = { viewModel.selectWeekDay(it) },
                    )
                }
            }
        }
    }

    if (showLogSheet) {
        LogActivitySheet(
            onDismiss = { showLogSheet = false },
            onSave = { type, minutes ->
                viewModel.logActivity(type, minutes)
                showLogSheet = false
            },
        )
    }

    if (showGoalDialog) {
        EditGoalDialog(
            currentGoalMinutes = uiState.dailyGoalMinutes,
            onDismiss = { showGoalDialog = false },
            onSave = { minutes ->
                if (viewModel.updateDailyGoal(minutes)) {
                    showGoalDialog = false
                    showMessage(context.getString(R.string.snackbar_goal_updated, minutes))
                }
            },
        )
    }

    if (showClearDialog) {
        ClearAllConfirmDialog(
            onDismiss = { showClearDialog = false },
            onConfirm = {
                viewModel.clearAllData()
                showClearDialog = false
                showMessage(context.getString(R.string.snackbar_data_cleared))
            },
        )
    }
}

@Composable
private fun ActiveTabContent(
    uiState: CampusFitUiState,
    onOpenLogSheet: () -> Unit,
    onOpenGoalDialog: () -> Unit,
    onOpenClearDialog: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteEntry: (ActivityEntry) -> Unit,
    onSelectWeekDay: (String) -> Unit,
) {
    when (uiState.selectedTab) {
        CampusTab.TODAY -> TodayScreen(
            uiState = uiState,
            onOpenLogSheet = onOpenLogSheet,
            onOpenGoalDialog = onOpenGoalDialog,
            onOpenClearDialog = onOpenClearDialog,
            onAddWater = onAddWater,
            onUndoWater = onUndoWater,
            onDeleteEntry = onDeleteEntry,
        )
        CampusTab.WEEK -> WeekScreen(
            uiState = uiState,
            onSelectDay = onSelectWeekDay,
            onDeleteEntry = onDeleteEntry,
            onOpenClearDialog = onOpenClearDialog,
        )
    }
}
