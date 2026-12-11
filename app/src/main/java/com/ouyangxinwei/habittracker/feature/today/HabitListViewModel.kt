package com.ouyangxinwei.habittracker.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ouyangxinwei.habittracker.core.time.DateProvider
import com.ouyangxinwei.habittracker.data.local.HabitEntity
import com.ouyangxinwei.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class TodayUiState(
    val dateLabel: String,
    val habits: List<HabitEntity> = emptyList(),
    val archivedHabits: List<HabitEntity> = emptyList(),
    val allHabits: List<HabitEntity> = emptyList(),
    val completedHabitIds: Set<Long> = emptySet(),
    val selectedDate: String = dateLabel,
    val isLoading: Boolean = true,
    val message: String? = null
) {
    val completedCount: Int get() = habits.count { !it.isPaused && it.id in completedHabitIds }
    val totalCount: Int get() = habits.count { !it.isPaused }
}

class HabitListViewModel(
    private val repository: HabitRepository,
    private val dateProvider: DateProvider
) : ViewModel() {
    private val today = dateProvider.today()
    private val selectedDate = MutableStateFlow(today)
    private val message = MutableStateFlow<String?>(null)
    private val selectedDateCheckIns = selectedDate.flatMapLatest { repository.observeCheckIns(it.toString()) }
    private val habitLists = combine(
        repository.observeActiveHabits(),
        repository.observeArchivedHabits(),
        repository.observeAllHabits()
    ) { active, archived, all -> Triple(active, archived, all) }

    val uiState: StateFlow<TodayUiState> = combine(
        combine(habitLists, selectedDateCheckIns) { lists, checkIns -> lists to checkIns },
        selectedDate
    ) { data, date ->
        TodayUiState(
            dateLabel = today.toString(),
            habits = data.first.first,
            archivedHabits = data.first.second,
            allHabits = data.first.third,
            completedHabitIds = data.second.map { it.habitId }.toSet(),
            selectedDate = date.toString(),
            isLoading = false
        )
    }.combine(message) { state, currentMessage -> state.copy(message = currentMessage) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState(today.toString()))

    fun selectDate(date: LocalDate) {
        selectedDate.value = date.coerceAtMost(dateProvider.today())
    }

    fun toggleToday(habit: HabitEntity) = toggleOnDate(habit, today)

    fun toggleOnDate(habit: HabitEntity, date: LocalDate) {
        if (habit.isPaused || habit.archivedAt != null || date.isAfter(dateProvider.today())) return
        viewModelScope.launch {
            runCatching {
                repository.toggleCheckIn(
                    habitId = habit.id,
                    localDate = date.toString(),
                    today = dateProvider.today().toString(),
                    completedAt = dateProvider.nowMillis(),
                    timeZoneId = dateProvider.zoneId().id
                )
            }.onFailure { message.value = it.message ?: "打卡操作失败，请重试。" }
        }
    }

    fun togglePaused(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.setPaused(habit.id, !habit.isPaused, dateProvider.nowMillis()) }
                .onSuccess { message.value = if (habit.isPaused) "习惯已恢复" else "习惯已暂停" }
                .onFailure { message.value = it.message ?: "操作失败" }
        }
    }

    fun archive(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.setArchived(habit.id, dateProvider.nowMillis(), dateProvider.nowMillis()) }
                .onSuccess { message.value = "习惯已归档，历史记录已保留" }
                .onFailure { message.value = it.message ?: "归档失败" }
        }
    }

    fun restore(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.setArchived(habit.id, null, dateProvider.nowMillis()) }
                .onSuccess { message.value = "习惯已恢复" }
                .onFailure { message.value = it.message ?: "恢复失败" }
        }
    }

    fun delete(habit: HabitEntity) {
        viewModelScope.launch {
            runCatching { repository.deleteHabit(habit.id) }
                .onSuccess { message.value = "习惯及其打卡记录已删除" }
                .onFailure { message.value = it.message ?: "删除失败" }
        }
    }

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
        fun factory(repository: HabitRepository, dateProvider: DateProvider) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(HabitListViewModel::class.java))
                    return HabitListViewModel(repository, dateProvider) as T
                }
            }
    }
}
