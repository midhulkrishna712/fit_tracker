package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivityType
import com.example.data.MinutesValidation
import com.example.data.validateWholeMinutes
import com.example.ui.theme.CampusBorder
import com.example.ui.theme.CampusBorderStrong
import com.example.ui.theme.CampusDeepGreen
import com.example.ui.theme.CampusError
import com.example.ui.theme.CampusGreenMuted
import com.example.ui.theme.CampusLimeBorder
import com.example.ui.theme.CampusLimeSoft
import com.example.ui.theme.CampusSurface
import com.example.ui.theme.CampusSurfaceMuted
import com.example.ui.theme.CampusWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LogActivitySheet(
    onDismiss: () -> Unit,
    onSave: (ActivityType, Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(ActivityType.WALKING) }
    var minutesText by remember { mutableStateOf("") }
    var errorRes by remember { mutableStateOf<Int?>(null) }
    var isSaved by remember { mutableStateOf(false) }

    fun attemptSave() {
        if (isSaved) return
        when (val result = validateWholeMinutes(minutesText)) {
            is MinutesValidation.Valid -> {
                isSaved = true
                onSave(selectedType, result.minutes)
            }
            MinutesValidation.Empty -> errorRes = R.string.error_minutes_empty
            MinutesValidation.NotWholeNumber -> errorRes = R.string.error_minutes_whole
            MinutesValidation.OutOfRange -> errorRes = R.string.error_minutes_range
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CampusSurface,
        contentColor = CampusDeepGreen,
        contentWindowInsets = { WindowInsets(0) },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.log_sheet_title),
                style = MaterialTheme.typography.headlineLarge,
                color = CampusDeepGreen,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.log_sheet_type_label),
                    style = MaterialTheme.typography.labelLarge,
                    color = CampusGreenMuted,
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ActivityType.entries.forEach { type ->
                        val isSelected = selectedType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedType = type },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("activity_chip_${type.name.lowercase()}"),
                            label = {
                                Text(
                                    text = stringResource(type.labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = type.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CampusSurfaceMuted,
                                labelColor = CampusDeepGreen,
                                iconColor = CampusGreenMuted,
                                selectedContainerColor = CampusLimeSoft,
                                selectedLabelColor = CampusDeepGreen,
                                selectedLeadingIconColor = CampusDeepGreen,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CampusBorder,
                                selectedBorderColor = CampusLimeBorder,
                                borderWidth = 1.dp,
                                selectedBorderWidth = 1.5.dp,
                            ),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = minutesText,
                onValueChange = { updated ->
                    minutesText = updated
                    if (errorRes != null) errorRes = null
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("minutes_input"),
                label = { Text(stringResource(R.string.log_sheet_minutes_label)) },
                placeholder = { Text(stringResource(R.string.log_sheet_minutes_placeholder)) },
                singleLine = true,
                isError = errorRes != null,
                supportingText = {
                    val res = errorRes
                    if (res != null) {
                        Text(
                            text = stringResource(res),
                            color = CampusError,
                            modifier = Modifier.testTag("minutes_error_text"),
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CampusDeepGreen,
                    unfocusedBorderColor = CampusBorderStrong,
                    focusedLabelColor = CampusDeepGreen,
                    unfocusedLabelColor = CampusGreenMuted,
                    cursorColor = CampusDeepGreen,
                    errorBorderColor = CampusError,
                    errorLabelColor = CampusError,
                ),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cancel_log_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CampusBorderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CampusDeepGreen),
                ) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                Button(
                    onClick = { attemptSave() },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("save_activity_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampusDeepGreen,
                        contentColor = CampusWhite,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_save),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
fun EditGoalDialog(
    currentGoalMinutes: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var goalText by remember { mutableStateOf(currentGoalMinutes.toString()) }
    var errorRes by remember { mutableStateOf<Int?>(null) }

    fun attemptSave() {
        when (val result = validateWholeMinutes(goalText)) {
            is MinutesValidation.Valid -> onSave(result.minutes)
            MinutesValidation.Empty -> errorRes = R.string.error_goal_empty
            MinutesValidation.NotWholeNumber -> errorRes = R.string.error_goal_whole
            MinutesValidation.OutOfRange -> errorRes = R.string.error_goal_range
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        titleContentColor = CampusDeepGreen,
        textContentColor = CampusGreenMuted,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = stringResource(R.string.goal_dialog_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CampusDeepGreen,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = stringResource(R.string.goal_dialog_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = CampusGreenMuted,
                )
                OutlinedTextField(
                    value = goalText,
                    onValueChange = {
                        goalText = it
                        if (errorRes != null) errorRes = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("goal_input"),
                    label = { Text(stringResource(R.string.goal_dialog_label)) },
                    singleLine = true,
                    isError = errorRes != null,
                    supportingText = {
                        val res = errorRes
                        if (res != null) {
                            Text(
                                text = stringResource(res),
                                color = CampusError,
                                modifier = Modifier.testTag("goal_error_text"),
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CampusDeepGreen,
                        unfocusedBorderColor = CampusBorderStrong,
                        focusedLabelColor = CampusDeepGreen,
                        unfocusedLabelColor = CampusGreenMuted,
                        cursorColor = CampusDeepGreen,
                        errorBorderColor = CampusError,
                        errorLabelColor = CampusError,
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_goal_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = CampusGreenMuted,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { attemptSave() },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_goal_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusDeepGreen,
                    contentColor = CampusWhite,
                ),
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}

@Composable
fun ClearAllConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CampusSurface,
        titleContentColor = CampusDeepGreen,
        textContentColor = CampusGreenMuted,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = stringResource(R.string.clear_dialog_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CampusDeepGreen,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.clear_dialog_body),
                style = MaterialTheme.typography.bodyMedium,
                color = CampusGreenMuted,
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_clear_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = CampusDeepGreen,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("confirm_clear_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampusError,
                    contentColor = CampusWhite,
                ),
            ) {
                Text(
                    text = stringResource(R.string.clear_dialog_confirm),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
    )
}
