package com.example.lull.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.lull.R
import com.example.lull.data.ScheduleRule
import com.example.lull.ui.RulesViewModel
import com.example.lull.ui.components.TimePickerDialog
import com.example.lull.ui.formatDay
import com.example.lull.ui.formatTime
import java.time.DayOfWeek
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RuleEditScreen(ruleId: Long, vm: RulesViewModel, onDone: () -> Unit) {
    var rule by remember { mutableStateOf<ScheduleRule?>(null) }
    var timePicker by remember { mutableStateOf<TimeTarget?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(ruleId) {
        rule = if (ruleId == 0L) newRule() else vm.getRule(ruleId) ?: newRule()
    }

    val current = rule ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(if (ruleId == 0L) R.string.new_rule else R.string.edit_rule))
                },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { vm.save(current) { onDone() } },
                        enabled = isValid(current),
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.save))
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = current.name,
                onValueChange = { rule = current.copy(name = it) },
                label = { Text(stringResource(R.string.name_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = stringResource(R.string.days_label),
                style = MaterialTheme.typography.titleSmall,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayOfWeek.entries.forEach { day ->
                    FilterChip(
                        selected = day in current.days,
                        onClick = {
                            rule = if (day in current.days) {
                                current.copy(days = current.days - day)
                            } else {
                                current.copy(days = current.days + day)
                            }
                        },
                        label = { Text(formatDay(day)) },
                    )
                }
            }
            TimeField(
                label = stringResource(R.string.vibrate_from),
                time = current.vibrateStart,
                onClick = { timePicker = TimeTarget.START },
            )
            TimeField(
                label = stringResource(R.string.vibrate_to),
                time = current.vibrateEnd,
                onClick = { timePicker = TimeTarget.END },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = stringResource(R.string.enabled_label), modifier = Modifier.weight(1f))
                Switch(checked = current.enabled, onCheckedChange = { rule = current.copy(enabled = it) })
            }
            if (current.days.isEmpty()) {
                Text(
                    text = stringResource(R.string.error_empty_days),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (current.vibrateStart == current.vibrateEnd) {
                Text(
                    text = stringResource(R.string.error_equal_times),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (ruleId != 0L) {
                TextButton(onClick = { confirmDelete = true }) {
                    Text(
                        text = stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    timePicker?.let { target ->
        TimePickerDialog(
            initial = if (target == TimeTarget.START) current.vibrateStart else current.vibrateEnd,
            onConfirm = { picked ->
                rule = if (target == TimeTarget.START) {
                    current.copy(vibrateStart = picked)
                } else {
                    current.copy(vibrateEnd = picked)
                }
                timePicker = null
            },
            onDismiss = { timePicker = null },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_confirm_title)) },
            text = { Text(stringResource(R.string.delete_confirm_text, current.name)) },
            confirmButton = {
                TextButton(onClick = {
                    vm.delete(current)
                    onDone()
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }
}

private enum class TimeTarget { START, END }

private fun newRule(): ScheduleRule = ScheduleRule(
    name = "",
    days = emptySet(),
    vibrateStart = LocalTime.of(22, 0),
    vibrateEnd = LocalTime.of(7, 0),
    enabled = true,
)

private fun isValid(rule: ScheduleRule): Boolean =
    rule.days.isNotEmpty() && rule.vibrateStart != rule.vibrateEnd

@Composable
private fun TimeField(label: String, time: LocalTime, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, modifier = Modifier.weight(1f))
        TextButton(onClick = onClick) { Text(formatTime(time)) }
    }
}
