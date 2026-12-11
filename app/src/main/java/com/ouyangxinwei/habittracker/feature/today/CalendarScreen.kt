package com.ouyangxinwei.habittracker.feature.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(viewModel: HabitListViewModel, onOpenHistory: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val month = YearMonth.parse(state.selectedMonth)
    val selected = LocalDate.parse(state.selectedDate)
    val today = LocalDate.parse(state.dateLabel)
    val marked = remember(state.allCheckIns, month) {
        state.allCheckIns.map { it.localDate }.filter { it.startsWith(month.toString()) }.toSet()
    }
    val offset = month.atDay(1).dayOfWeek.value - 1
    val days = (1..month.lengthOfMonth()).map { month.atDay(it) }

    LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("打卡日历", style = MaterialTheme.typography.headlineMedium)
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = { viewModel.selectMonth(month.minusMonths(1)) }) { Text("‹ 上个月") }
                Text(
                    month.month.getDisplayName(TextStyle.FULL, Locale.CHINA) + " " + month.year,
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(
                    enabled = month < YearMonth.from(today),
                    onClick = { viewModel.selectMonth(month.plusMonths(1)) }
                ) { Text("下个月 ›") }
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(it, style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.fillMaxWidth().height(292.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                userScrollEnabled = false
            ) {
                items(offset) { Box(Modifier.padding(4.dp)) }
                items(days) { date ->
                    val future = date.isAfter(today)
                    val done = date.toString() in marked
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = !future) {
                            viewModel.selectDate(date)
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                date == selected -> MaterialTheme.colorScheme.primaryContainer
                                done -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        )
                    ) {
                        Column(
                            Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                date.dayOfMonth.toString(),
                                fontWeight = if (date == today) FontWeight.Bold else FontWeight.Normal,
                                color = if (future) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                if (done) "●" else " ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            val selectedCheckIns = state.allCheckIns.filter { it.localDate == selected.toString() }
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(selected.toString(), style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (selected.isAfter(today)) "未来日期" else "当天完成 ${selectedCheckIns.size} 项习惯",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    val names = selectedCheckIns.mapNotNull { item ->
                        state.allHabits.firstOrNull { it.id == item.habitId }?.name
                    }
                    if (names.isEmpty()) {
                        Text("这一天还没有打卡记录。", color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall)
                    } else {
                        names.forEach { Text("✓  $it", style = MaterialTheme.typography.bodyMedium) }
                    }
                    Button(
                        onClick = onOpenHistory,
                        enabled = !selected.isAfter(today),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("查看当天完整明细") }
                }
            }
        }
    }
}
