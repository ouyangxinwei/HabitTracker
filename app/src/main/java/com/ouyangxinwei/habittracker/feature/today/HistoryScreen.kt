package com.ouyangxinwei.habittracker.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate

@Composable
fun HistoryScreen(viewModel: HabitListViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val selected = LocalDate.parse(state.selectedDate)
    val today = LocalDate.parse(state.dateLabel)
    val canGoForward = selected < today
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() }
    }
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("历史打卡", style = MaterialTheme.typography.headlineMedium)
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { viewModel.selectDate(selected.minusDays(1)) }) { Text("‹ 前一天") }
                Text(selected.toString(), style = MaterialTheme.typography.titleMedium)
                TextButton(enabled = canGoForward, onClick = { viewModel.selectDate(selected.plusDays(1)) }) { Text("后一天 ›") }
            }
            if (selected == today) Text("今天", color = MaterialTheme.colorScheme.primary)
            if (selected.isAfter(today)) {
                Text("未来日期不能打卡。")
            } else {
                val nextDayStart = selected.plusDays(1).atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
                val habits = state.allHabits.filter { it.createdAt < nextDayStart }
                val completed = state.completedHabitIds
                if (habits.isEmpty()) {
                    Text("暂无习惯记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(habits, key = { it.id }) { habit ->
                            val done = habit.id in completed
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(habit.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            when {
                                                habit.archivedAt != null -> "已归档 · 历史记录保留"
                                                habit.isPaused -> "已暂停"
                                                else -> if (done) "已完成" else "未完成"
                                            },
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Checkbox(
                                        checked = done,
                                        enabled = !selected.isAfter(today) && habit.archivedAt == null && !habit.isPaused,
                                        onCheckedChange = { viewModel.toggleOnDate(habit, selected) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
