package com.ouyangxinwei.habittracker.feature.today
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private data class HabitStatistics(val habitId: Long, val name: String, val monthCount: Int, val currentStreak: Int, val longestStreak: Int, val archived: Boolean, val paused: Boolean)

@Composable
fun StatisticsScreen(viewModel: HabitListViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val month = YearMonth.parse(state.selectedMonth)
    val today = LocalDate.parse(state.dateLabel)
    val byHabit = state.allCheckIns.groupBy { it.habitId }
    val monthly = state.monthCheckIns
    val title = month.month.getDisplayName(TextStyle.FULL, Locale.CHINA) + " " + month.year
    val stats = state.allHabits.map { habit ->
        val dates = byHabit[habit.id].orEmpty().mapNotNull { runCatching { LocalDate.parse(it.localDate) }.getOrNull() }.distinct().sorted()
        HabitStatistics(habit.id, habit.name, monthly.count { it.habitId == habit.id }, currentStreak(dates, today), longestStreak(dates), habit.archivedAt != null, habit.isPaused)
    }.sortedWith(compareByDescending<HabitStatistics> { it.monthCount }.thenBy { it.name })
    LaunchedEffect(state.message) { state.message?.let { snackbar.showSnackbar(it); viewModel.clearMessage() } }
    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("习惯统计", style = MaterialTheme.typography.headlineMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { viewModel.selectMonth(month.minusMonths(1)) }) { Text("‹ 上个月") }
                Text(title, style = MaterialTheme.typography.titleLarge)
                TextButton(enabled = month < YearMonth.from(today), onClick = { viewModel.selectMonth(month.plusMonths(1)) }) { Text("下个月 ›") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryCard("本月打卡", monthly.size.toString(), Modifier.weight(1f))
                SummaryCard("打卡天数", "${state.monthActiveDays} 天", Modifier.weight(1f))
                SummaryCard("习惯数量", state.allHabits.size.toString(), Modifier.weight(1f))
            }
            Text("各习惯表现", style = MaterialTheme.typography.titleLarge)
            if (stats.isEmpty()) Text("创建习惯并开始打卡后，这里会显示统计。", color = MaterialTheme.colorScheme.onSurfaceVariant)
            else LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(stats, key = { it.habitId }) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.name, style = MaterialTheme.typography.titleMedium)
                                Text(when { item.archived -> "已归档"; item.paused -> "已暂停"; else -> "进行中" }, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                            }
                            Text("本月打卡：${item.monthCount} 次")
                            Text("当前连续：${item.currentStreak} 天    最长连续：${item.longestStreak} 天")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier) { Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge)
    } }
}
private fun currentStreak(dates: List<LocalDate>, today: LocalDate): Int {
    val set = dates.toSet()
    var cursor = if (today in set) today else today.minusDays(1)
    if (cursor !in set) return 0
    var count = 0
    while (cursor in set) { count++; cursor = cursor.minusDays(1) }
    return count
}
private fun longestStreak(dates: List<LocalDate>): Int {
    if (dates.isEmpty()) return 0
    var longest = 1
    var current = 1
    for (i in 1 until dates.size) {
        current = if (dates[i] == dates[i - 1].plusDays(1)) current + 1 else 1
        longest = maxOf(longest, current)
    }
    return longest
}
