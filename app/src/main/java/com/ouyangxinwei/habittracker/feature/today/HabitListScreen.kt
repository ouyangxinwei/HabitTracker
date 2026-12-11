package com.ouyangxinwei.habittracker.feature.today

import android.app.TimePickerDialog
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ouyangxinwei.habittracker.data.local.HabitEntity

@Composable
fun HabitListScreen(viewModel: HabitListViewModel, title: String) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var showArchived by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<HabitEntity?>(null) }
    var permissionTarget by remember { mutableStateOf<HabitEntity?>(null) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        val habit = permissionTarget
        permissionTarget = null
        if (granted && habit != null) viewModel.setReminder(habit, true, habit.reminderMinutes ?: 9 * 60)
        else if (!granted) viewModel.showMessage("通知权限未开启。你仍可正常使用习惯和打卡功能，也可在系统设置中允许通知。")
    }

    LaunchedEffect(state.message) {
        state.message?.let { snackbarHostState.showSnackbar(it); viewModel.clearMessage() }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (title == "习惯") FloatingActionButton(onClick = {
                editingHabit = null
                showEditor = true
            }) { Icon(Icons.Default.Add, contentDescription = "新建习惯") }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium)
            if (title == "今日") {
                Text(state.dateLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("已完成 ${state.completedCount} / ${state.totalCount}", style = MaterialTheme.typography.titleMedium)
                HabitCards(state.habits, state.completedHabitIds, true, viewModel, modifier = Modifier.weight(1f))
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { showArchived = false }) { Text("进行中 (${state.habits.size})") }
                    TextButton(onClick = { showArchived = true }) { Text("已归档 (${state.archivedHabits.size})") }
                }
                if (showArchived) {
                    if (state.archivedHabits.isEmpty()) {
                        Column(
                            Modifier.fillMaxWidth().weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("暂无归档习惯", style = MaterialTheme.typography.titleMedium)
                            Text("归档的习惯会保留在这里。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.archivedHabits, key = { it.id }) { habit ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(habit.name, style = MaterialTheme.typography.titleMedium)
                                    Text("已归档", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row {
                                        TextButton(onClick = { viewModel.restore(habit) }) { Text("恢复") }
                                        TextButton(onClick = { deleteTarget = habit }) { Text("永久删除") }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (state.habits.isEmpty()) {
                        Column(
                            Modifier.fillMaxWidth().weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("从一个小习惯开始", style = MaterialTheme.typography.titleLarge)
                            Text("点击右下角的 + 创建第一个每日习惯。", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(state.habits, key = { it.id }) { habit ->
                            Card(modifier = Modifier.fillMaxWidth(), onClick = {
                                editingHabit = habit
                                showEditor = true
                            }) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(habit.name, style = MaterialTheme.typography.titleMedium)
                                    habit.description?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                                    if (habit.isPaused) Text("已暂停", color = MaterialTheme.colorScheme.tertiary)
                                    ReminderRow(
                                        habit = habit,
                                        onToggle = { enabled ->
                                            if (enabled && Build.VERSION.SDK_INT >= 33 &&
                                                context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                            ) {
                                                permissionTarget = habit
                                                notificationPermission.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                            } else viewModel.setReminder(habit, enabled, habit.reminderMinutes ?: 9 * 60)
                                        },
                                        onTimeChange = { minutes -> viewModel.setReminder(habit, habit.reminderEnabled, minutes) }
                                    )
                                    Row {
                                        TextButton(onClick = { viewModel.togglePaused(habit) }) { Text(if (habit.isPaused) "恢复" else "暂停") }
                                        TextButton(onClick = { viewModel.archive(habit) }) { Text("归档") }
                                        TextButton(onClick = { deleteTarget = habit }) { Text("删除") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) HabitEditorDialog(
        habit = editingHabit,
        onDismiss = { showEditor = false },
        onSave = { name, description ->
            viewModel.saveHabit(editingHabit?.id, name, description)
            showEditor = false
        }
    )
    deleteTarget?.let { habit ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("永久删除习惯？") },
            text = { Text("“${habit.name}”及其全部历史打卡记录都会被删除，且无法恢复。") },
            confirmButton = { Button(onClick = { viewModel.delete(habit); deleteTarget = null }) { Text("永久删除") } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("取消") } }
        )
    }
}

@Composable
private fun ReminderRow(habit: HabitEntity, onToggle: (Boolean) -> Unit, onTimeChange: (Int) -> Unit) {
    val context = LocalContext.current
    val minutes = habit.reminderMinutes ?: 9 * 60
    val hour = minutes / 60
    val minute = minutes % 60
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text("每日提醒", style = MaterialTheme.typography.bodyMedium)
            Text(if (habit.reminderEnabled) "每天提醒一次" else "未开启", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TextButton(onClick = {
            TimePickerDialog(context, { _, selectedHour, selectedMinute ->
                onTimeChange(selectedHour * 60 + selectedMinute)
            }, hour, minute, true).show()
        }) { Text("%02d:%02d".format(hour, minute)) }
        Switch(checked = habit.reminderEnabled, enabled = !habit.isPaused && habit.archivedAt == null, onCheckedChange = onToggle)
    }
}

@Composable
private fun HabitCards(
    habits: List<HabitEntity>,
    completedIds: Set<Long>,
    allowCheckIn: Boolean,
    viewModel: HabitListViewModel,
    modifier: Modifier = Modifier
) {
    if (habits.isEmpty()) {
        Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Text("还没有习惯", style = MaterialTheme.typography.titleLarge)
            Text("前往“习惯”页面创建第一个每日习惯。", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(habits, key = { it.id }) { habit ->
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(habit.name, style = MaterialTheme.typography.titleMedium)
                            habit.description?.takeIf { it.isNotBlank() }?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                            if (habit.isPaused) Text("已暂停", color = MaterialTheme.colorScheme.tertiary)
                        }
                        if (allowCheckIn) Checkbox(
                            checked = habit.id in completedIds,
                            enabled = !habit.isPaused,
                            onCheckedChange = { viewModel.toggleToday(habit) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitEditorDialog(habit: HabitEntity?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember(habit?.id) { mutableStateOf(habit?.name.orEmpty()) }
    var description by remember(habit?.id) { mutableStateOf(habit?.description.orEmpty()) }
    val valid = name.trim().isNotEmpty() && name.trim().length <= 80
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "新建习惯" else "编辑习惯") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it.take(100) }, label = { Text("习惯名称") }, supportingText = { Text("必填，最多 80 个字符") }, singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it.take(200) }, label = { Text("备注（可选）") }, minLines = 2, maxLines = 3)
            }
        },
        confirmButton = { Button(onClick = { onSave(name, description) }, enabled = valid) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}