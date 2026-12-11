package com.ouyangxinwei.habittracker.feature.today
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ouyangxinwei.habittracker.core.time.DateProvider
import com.ouyangxinwei.habittracker.data.local.CheckInEntity
import com.ouyangxinwei.habittracker.data.local.HabitEntity
import com.ouyangxinwei.habittracker.domain.repository.HabitRepository
import com.ouyangxinwei.habittracker.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class TodayUiState(
    val dateLabel: String,
    val habits: List<HabitEntity> = emptyList(),
    val archivedHabits: List<HabitEntity> = emptyList(),
    val allHabits: List<HabitEntity> = emptyList(),
    val completedHabitIds: Set<Long> = emptySet(),
    val allCheckIns: List<CheckInEntity> = emptyList(),
    val selectedDate: String = dateLabel,
    val selectedMonth: String = dateLabel.take(7),
    val isLoading: Boolean = true,
    val message: String? = null
) {
    val completedCount get() = habits.count { !it.isPaused && it.id in completedHabitIds }
    val totalCount get() = habits.count { !it.isPaused }
    val monthCheckIns get() = allCheckIns.filter { it.localDate.startsWith(selectedMonth) }
    val monthActiveDays get() = monthCheckIns.map { it.localDate }.distinct().size
}
private data class HabitLists(val active: List<HabitEntity>, val archived: List<HabitEntity>, val all: List<HabitEntity>)
private data class DailyData(val lists: HabitLists, val checkIns: List<CheckInEntity>)

class HabitListViewModel(
    private val repository: HabitRepository,
    private val dateProvider: DateProvider,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {
    private val currentToday = MutableStateFlow(dateProvider.today())
    private val selectedDate = MutableStateFlow(currentToday.value)
    private val selectedMonth = MutableStateFlow(YearMonth.from(currentToday.value))
    private val message = MutableStateFlow<String?>(null)
    private val selectedDateCheckIns = selectedDate.flatMapLatest { repository.observeCheckIns(it.toString()) }
    private val habitLists = combine(repository.observeActiveHabits(), repository.observeArchivedHabits(), repository.observeAllHabits()) { active, archived, all ->
        HabitLists(active, archived, all)
    }
    private val dailyData = combine(habitLists, selectedDateCheckIns) { lists, checkIns -> DailyData(lists, checkIns) }
    val uiState: StateFlow<TodayUiState> = combine(
        dailyData, repository.observeAllCheckIns(), selectedDate, selectedMonth, currentToday
    ) { daily, allCheckIns, date, month, today ->
        TodayUiState(
            dateLabel = today.toString(), habits = daily.lists.active, archivedHabits = daily.lists.archived,
            allHabits = daily.lists.all, completedHabitIds = daily.checkIns.map { it.habitId }.toSet(),
            allCheckIns = allCheckIns, selectedDate = date.toString(), selectedMonth = month.toString(), isLoading = false
        )
    }.combine(message) { state, currentMessage -> state.copy(message = currentMessage) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState(currentToday.value.toString()))

    fun refreshDateState() {
        val latestToday = dateProvider.today()
        val previousToday = currentToday.value
        if (latestToday == previousToday) return
        currentToday.value = latestToday
        if (selectedDate.value == previousToday) {
            selectedDate.value = latestToday
            selectedMonth.value = YearMonth.from(latestToday)
        }
    }

    fun selectDate(date: LocalDate) {
        val safe = date.coerceAtMost(dateProvider.today())
        selectedDate.value = safe
        selectedMonth.value = YearMonth.from(safe)
    }
    fun selectMonth(month: YearMonth) {
        val currentMonth = YearMonth.from(dateProvider.today())
        val safeMonth = if (month.isAfter(currentMonth)) currentMonth else month
        val currentDate = selectedDate.value
        val candidate = safeMonth.atDay(minOf(currentDate.dayOfMonth, safeMonth.lengthOfMonth()))
        val safeDate = candidate.coerceAtMost(dateProvider.today())
        selectedMonth.value = safeMonth
        selectedDate.value = safeDate
    }
    fun toggleToday(habit: HabitEntity) = toggleOnDate(habit, dateProvider.today())
    fun toggleOnDate(habit: HabitEntity, date: LocalDate) {
        if (habit.isPaused || habit.archivedAt != null || date.isAfter(dateProvider.today())) return
        viewModelScope.launch {
            runCatching {
                repository.toggleCheckIn(habit.id, date.toString(), dateProvider.today().toString(), dateProvider.nowMillis(), dateProvider.zoneId().id)
            }.onFailure { message.value = it.message ?: "打卡操作失败，请重试。" }
        }
    }
    fun togglePaused(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.setPaused(habit.id, !habit.isPaused, dateProvider.nowMillis()) }
                .onSuccess {
                    if (habit.isPaused) reminderScheduler.schedule(habit.copy(isPaused = false)) else reminderScheduler.cancel(habit.id)
                    message.value = if (habit.isPaused) "习惯已恢复" else "习惯已暂停"
                }.onFailure { message.value = it.message ?: "操作失败" }
        }
    }
    fun archive(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.setArchived(habit.id, dateProvider.nowMillis(), dateProvider.nowMillis()) }
                .onSuccess { reminderScheduler.cancel(habit.id); message.value = "习惯已归档，历史记录已保留" }
                .onFailure { message.value = it.message ?: "归档失败" }
        }
    }
    fun restore(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.setArchived(habit.id, null, dateProvider.nowMillis()) }
                .onSuccess {
                    if (!habit.isPaused) reminderScheduler.schedule(habit.copy(archivedAt = null))
                    message.value = "习惯已恢复"
                }.onFailure { message.value = it.message ?: "恢复失败" }
        }
    }
    fun delete(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.deleteHabit(habit.id) }
                .onSuccess { reminderScheduler.cancel(habit.id); message.value = "习惯及其打卡记录已删除" }
                .onFailure { message.value = it.message ?: "删除失败" }
        }
    }
    fun setReminder(habit: HabitEntity, enabled: Boolean, minutes: Int) {
        viewModelScope.launch {
            runCatching { repository.setReminder(habit.id, enabled, minutes, dateProvider.nowMillis()) }
                .onSuccess {
                    val updated = habit.copy(reminderEnabled = enabled, reminderMinutes = minutes)
                    if (enabled && !updated.isPaused && updated.archivedAt == null) reminderScheduler.schedule(updated)
                    else reminderScheduler.cancel(habit.id)
                    message.value = if (enabled) "已设置每日提醒" else "已关闭提醒"
                }.onFailure { message.value = it.message ?: "提醒设置失败" }
        }
    }
    fun showMessage(text: String) { message.value = text }
    fun saveHabit(id: Long?, name: String, description: String) {
        viewModelScope.launch {
            runCatching {
                if (id == null) repository.createHabit(name, description, dateProvider.nowMillis())
                else repository.updateHabit(id, name, description, dateProvider.nowMillis())
            }.onSuccess { message.value = if (id == null) "习惯已创建" else "习惯已保存" }
                .onFailure { message.value = it.message ?: "保存失败，请重试。" }
        }
    }
    fun clearMessage() { message.value = null }
    companion object {
        fun factory(repository: HabitRepository, dateProvider: DateProvider, reminderScheduler: ReminderScheduler) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(HabitListViewModel::class.java))
                return HabitListViewModel(repository, dateProvider, reminderScheduler) as T
            }
        }
    }
}
