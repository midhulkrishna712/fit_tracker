package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityEntry
import com.example.data.DateUtils
import com.example.data.DaySummary
import com.example.ui.components.ActivityEntryRow
import com.example.ui.theme.CampusBarMuted
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusGreenMuted
import com.example.ui.theme.CampusLime
import com.example.ui.theme.CampusLimeBorder
import com.example.ui.theme.CampusLimeSoft
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted
import com.example.ui.theme.CampusTrack

@Composable
fun WeekScreen(
    uiState: CampusFitUiState,
    onSelectDay: (String) -> Unit,
    onDeleteEntry: (ActivityEntry) -> Unit,
    onOpenClearDialog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val startKey = uiState.weekDays.firstOrNull()?.dateKey ?: uiState.todayKey
    val endKey = uiState.weekDays.lastOrNull()?.dateKey ?: uiState.todayKey
    val dateRange = DateUtils.formatShortRange(startKey, endKey)
    val selectedDay = uiState.selectedDaySummary

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("week_screen_list"),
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
                            text = stringResource(R.string.week_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = CampusDeepGreen,
                        )
                        Text(
                            text = dateRange,
                            style = MaterialTheme.typography.bodyLarge,
                            color = CampusGreenMuted,
                        )
                    }
                    IconButton(
                        onClick = onOpenClearDialog,
                        modifier = Modifier.testTag("week_clear_all_button"),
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

            item(key = "weekly_total_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = CampusSurface,
                    border = BorderStroke(1.dp, CampusBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.week_total_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = CampusGreenMuted,
                            )
                            Text(
                                text = stringResource(
                                    R.string.week_goal_days_summary,
                                    uiState.goalDaysMetCount,
                                    uiState.dailyGoalMinutes,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CampusGreenMuted,
                            )
                        }
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = uiState.weeklyTotalMinutes.toString(),
                                style = MaterialTheme.typography.displayMedium,
                                color = CampusDeepGreen,
                                modifier = Modifier.testTag("week_total_minutes_value"),
                            )
                            Text(
                                text = " ${stringResource(R.string.today_minutes_unit)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = CampusGreenMuted,
                                modifier = Modifier.padding(bottom = 6.dp),
                            )
                        }
                    }
                }
            }

            item(key = "week_chart_card") {
                WeekBarChartCard(
                    weekDays = uiState.weekDays,
                    selectedDateKey = selectedDay.dateKey,
                    dailyGoalMinutes = uiState.dailyGoalMinutes,
                    isWeekEmpty = uiState.isWeekEmpty,
                    onSelectDay = onSelectDay,
                )
            }

            item(key = "selected_day_header") {
                SelectedDaySummaryCard(summary = selectedDay)
            }

            if (selectedDay.entries.isEmpty()) {
                item(key = "selected_day_empty") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("week_selected_day_empty_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = CampusSurfaceMuted,
                        border = BorderStroke(1.dp, CampusBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = CampusGreenMuted,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = stringResource(R.string.week_selected_day_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CampusGreenMuted,
                            )
                        }
                    }
                }
            } else {
                items(
                    items = selectedDay.entries,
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
private fun WeekBarChartCard(
    weekDays: List<DaySummary>,
    selectedDateKey: String,
    dailyGoalMinutes: Int,
    isWeekEmpty: Boolean,
    onSelectDay: (String) -> Unit,
) {
    val maxScaleMinutes = maxOf(
        dailyGoalMinutes,
        weekDays.maxOfOrNull { it.activeMinutes } ?: 0,
        1,
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.week_chart_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = CampusDeepGreen,
                )
                Text(
                    text = stringResource(R.string.week_goal_line_label, dailyGoalMinutes),
                    style = MaterialTheme.typography.labelMedium,
                    color = CampusGreenMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                weekDays.forEach { day ->
                    val isSelected = day.dateKey == selectedDateKey
                    val barFraction = if (day.activeMinutes <= 0) {
                        0f
                    } else {
                        (day.activeMinutes.toFloat() / maxScaleMinutes.toFloat()).coerceIn(0.06f, 1f)
                    }
                    val meetsGoal = day.activeMinutes >= dailyGoalMinutes
                    val fullDate = DateUtils.formatFullDate(day.dateKey)
                    val cd = if (day.isToday) {
                        stringResource(R.string.cd_day_bar_today, fullDate, day.activeMinutes)
                    } else {
                        stringResource(R.string.cd_day_bar, fullDate, day.activeMinutes)
                    }

                    val barColor = when {
                        day.activeMinutes <= 0 -> CampusTrack
                        meetsGoal -> CampusLime
                        else -> CampusBarMuted
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 168.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) CampusSurfaceMuted else CampusSurface)
                            .border(
                                width = if (isSelected) 1.5.dp else 0.dp,
                                color = if (isSelected) CampusDeepGreen else CampusSurface,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .semantics {
                                contentDescription = cd
                                selected = isSelected
                            }
                            .clickable(role = Role.Button) { onSelectDay(day.dateKey) }
                            .padding(vertical = 8.dp, horizontal = 2.dp)
                            .testTag("week_day_bar_${day.dateKey}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = day.activeMinutes.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (day.activeMinutes > 0 || isSelected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.Medium
                                },
                            ),
                            color = if (day.activeMinutes > 0) CampusDeepGreen else CampusGreenMuted,
                        )

                        Box(
                            modifier = Modifier
                                .padding(vertical = 6.dp)
                                .fillMaxWidth(0.62f)
                                .height(92.dp),
                            contentAlignment = Alignment.BottomCenter,
                        ) {
                            if (day.activeMinutes <= 0) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(CampusTrack),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(barFraction)
                                        .clip(RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(barColor)
                                        .then(
                                            if (meetsGoal) {
                                                Modifier.border(
                                                    width = 1.dp,
                                                    color = CampusLimeBorder,
                                                    shape = RoundedCornerShape(
                                                        topStart = 7.dp,
                                                        topEnd = 7.dp,
                                                        bottomStart = 4.dp,
                                                        bottomEnd = 4.dp,
                                                    ),
                                                )
                                            } else {
                                                Modifier
                                            },
                                        ),
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateUtils.formatDayOfWeekShort(day.dateKey),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (day.isToday || isSelected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Medium
                                    },
                                ),
                                color = if (day.isToday || isSelected) CampusDeepGreen else CampusGreenMuted,
                            )
                            Text(
                                text = DateUtils.formatDayNumber(day.dateKey),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (day.isToday || isSelected) CampusDeepGreen else CampusGreenMuted,
                            )
                        }
                    }
                }
            }

            if (isWeekEmpty) {
                HorizontalDivider(color = CampusBorder, thickness = 1.dp)
                Text(
                    text = stringResource(R.string.week_chart_empty_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampusGreenMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .testTag("week_empty_note"),
                )
            }
        }
    }
}

@Composable
private fun SelectedDaySummaryCard(summary: DaySummary) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("selected_day_summary_card"),
        shape = RoundedCornerShape(20.dp),
        color = CampusSurface,
        border = BorderStroke(1.dp, CampusBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = DateUtils.formatFullDate(summary.dateKey),
                    style = MaterialTheme.typography.titleLarge,
                    color = CampusDeepGreen,
                    modifier = Modifier.testTag("selected_day_date_text"),
                )
                if (summary.isToday) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = CampusLimeSoft,
                        border = BorderStroke(1.dp, CampusLimeBorder),
                    ) {
                        Text(
                            text = stringResource(R.string.week_today_badge),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = CampusDeepGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = CampusSurfaceMuted,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = CampusDeepGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(
                                R.string.week_selected_day_minutes,
                                summary.activeMinutes,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = CampusDeepGreen,
                            modifier = Modifier.testTag("selected_day_minutes_text"),
                        )
                    }
                }

                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = CampusSurfaceMuted,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = null,
                            tint = CampusDeepGreen,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(
                                R.string.week_selected_day_water,
                                summary.waterMl,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = CampusDeepGreen,
                            modifier = Modifier.testTag("selected_day_water_text"),
                        )
                    }
                }
            }
        }
    }
}
