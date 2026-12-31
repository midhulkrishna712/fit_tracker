package com.example.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DateUtils
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusBorderStrong
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusGreenMuted
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeBorder
import com.example.ui.theme.CampusLimeSoft
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted
import com.example.ui.theme.CampusTrack
import com.example.ui.theme.CampusWhite

@Composable
fun TodayScreen(
    uiState: CampusFitUiState,
    onOpenLogSheet: () -> Unit,
    onOpenGoalDialog: () -> Unit,
    onOpenClearDialog: () -> Unit,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
    onDeleteEntry: (ActivityEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedDate = DateUtils.formatFullDate(uiState.todayKey)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .testTag("today_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineLarge,
                            color = CampusDeepGreen,
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CampusGreenMuted,
                            modifier = Modifier.testTag("today_date_text"),
                        )
                    }
                    IconButton(
                        onClick = onOpenClearDialog,
                        modifier = Modifier.testTag("clear_all_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = stringResource(R.string.cd_clear_all),
                            tint = CampusDeepGreen,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }

            item(key = "progress_card") {
                ProgressHeroCard(
                    activeMinutes = uiState.todayActiveMinutes,
                    goalMinutes = uiState.dailyGoalMinutes,
                    ringProgress = uiState.ringProgress,
                    ringPercent = uiState.ringPercent,
                    isGoalMet = uiState.isGoalMet,
                    onEditGoal = onOpenGoalDialog,
                )
            }

            item(key = "log_button") {
                Button(
                    onClick = onOpenLogSheet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("log_activity_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusDeepGreen,
                        contentColor = CampusWhite,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = CampusLime,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = stringResource(R.string.action_log_activity),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }

            item(key = "water_card") {
                WaterCard(
                    waterMl = uiState.todayWaterMl,
                    canUndo = uiState.canUndoWaterToday,
                    onAddWater = onAddWater,
                    onUndoWater = onUndoWater,
                )
            }

            item(key = "entries_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.today_entries_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = CampusDeepGreen,
                    )
                    if (uiState.todayEntries.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = CampusSurfaceMuted,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.today_entries_count,
                                    uiState.todayEntries.size,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = CampusGreenMuted,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            if (uiState.todayEntries.isEmpty()) {
                item(key = "empty_entries") {
                    EmptyTodayEntriesCard()
                }
            } else {
                items(
                    items = uiState.todayEntries,
                    key = { it.id },
                ) { entry ->
                    ActivityEntryRow(
                        entry = entry,
                        onDelete = onDeleteEntry,
                    )
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ProgressHeroCard(
    activeMinutes: Int,
    goalMinutes: Int,
    ringProgress: Float,
    ringPercent: Int,
    isGoalMet: Boolean,
    onEditGoal: () -> Unit,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = ringProgress,
        animationSpec = tween(durationMillis = 260),
        label = "progress_ring_sweep",
    )
    val ringDescription = stringResource(
        R.string.cd_progress_ring,
        activeMinutes,
        goalMinutes,
        ringPercent.coerceAtMost(100),
    )
    val editGoalDescription = stringResource(R.string.cd_edit_goal, goalMinutes)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(204.dp)
                    .semantics(mergeDescendants = true) {
                        contentDescription = ringDescription
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokePx = 18.dp.toPx()
                    val diameter = size.minDimension - strokePx
                    val topLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = (size.height - diameter) / 2f,
                    )
                    val arcSize = Size(diameter, diameter)

                    // Flat muted ring track
                    drawArc(
                        color = CampusTrack,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )

                    // Flat lime progress arc capped strictly at 360° (100%)
                    val cappedSweep = (animatedProgress.coerceIn(0f, 1f)) * 360f
                    if (cappedSweep > 0f) {
                        drawArc(
                            color = CampusLime,
                            startAngle = -90f,
                            sweepAngle = cappedSweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = activeMinutes.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = CampusDeepGreen,
                        modifier = Modifier.testTag("today_active_minutes_value"),
                    )
                    Text(
                        text = stringResource(R.string.today_active_minutes_label),
                        style = MaterialTheme.typography.labelLarge,
                        color = CampusGreenMuted,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.today_goal_of, goalMinutes),
                        style = MaterialTheme.typography.labelMedium,
                        color = CampusGreenMuted,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onEditGoal,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = editGoalDescription }
                        .testTag("edit_goal_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = CampusSurfaceMuted,
                    border = BorderStroke(1.dp, CampusBorder),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.action_edit_goal, goalMinutes),
                            style = MaterialTheme.typography.labelLarge,
                            color = CampusDeepGreen,
                        )
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = CampusDeepGreen,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                val extraMinutes = activeMinutes - goalMinutes
                if (isGoalMet) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CampusLimeSoft,
                        border = BorderStroke(1.dp, CampusLimeBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = CampusDeepGreen,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (extraMinutes > 0) {
                                    stringResource(R.string.today_goal_reached_extra, extraMinutes)
                                } else {
                                    stringResource(R.string.today_goal_reached)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = CampusDeepGreen,
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(
                            R.string.today_goal_remaining,
                            (goalMinutes - activeMinutes).coerceAtLeast(0),
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = CampusGreenMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun WaterCard(
    waterMl: Int,
    canUndo: Boolean,
    onAddWater: () -> Unit,
    onUndoWater: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CampusLimeSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = null,
                            tint = CampusDeepGreen,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.today_water_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = CampusDeepGreen,
                        )
                        Text(
                            text = if (waterMl == 0) {
                                stringResource(R.string.today_water_empty_hint)
                            } else {
                                stringResource(R.string.today_water_subtitle)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = CampusGreenMuted,
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.today_water_value, waterMl),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                    ),
                    color = CampusDeepGreen,
                    modifier = Modifier.testTag("today_water_value"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val addWaterCd = stringResource(R.string.cd_add_water)
                Button(
                    onClick = onAddWater,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .semantics {
                            contentDescription = addWaterCd
                        }
                        .testTag("add_water_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusLime,
                        contentColor = CampusDeepGreen,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.action_add_water),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }

                OutlinedButton(
                    onClick = onUndoWater,
                    enabled = canUndo,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("undo_water_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(
                        1.dp,
                        if (canUndo) CampusBorderStrong else CampusBorder,
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = CampusDeepGreen,
                        disabledContentColor = CampusGreenMuted.copy(alpha = 0.45f),
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.action_undo),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTodayEntriesCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_today_entries_card"),
        shape = RoundedCornerShape(18.dp),
        color = CampusSurfaceMuted,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.DirectionsRun,
                contentDescription = null,
                tint = CampusGreenMuted,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = stringResource(R.string.today_entries_empty_title),
                style = MaterialTheme.typography.titleMedium,
                color = CampusDeepGreen,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.today_entries_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = CampusGreenMuted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
