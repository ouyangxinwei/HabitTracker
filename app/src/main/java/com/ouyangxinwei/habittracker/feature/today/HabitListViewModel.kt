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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
    val dateLabel: String,
    val habits: List<HabitEntity> = emptyList(),
    val completedHabitIds: Set<Long> = emptySet(),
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
    private val message = MutableStateFlow<String?>(null)

    val uiState: StateFlow<TodayUiState> = combine(
        repository.observeActiveHabits(),
        repository.observeCheckIns(today.toString()),
        message
    ) { habits, checkIns, currentMessage ->
        TodayUiState(
            dateLabel = today.toString(),
            habits = habits,
            completedHabitIds = checkIns.map { it.habitId }.toSet(),
            isLoading = false,
            message = currentMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TodayUiState(today.toString()))

    fun saveHabit(id: Long?, name: String, description: String) {
        viewModelScope.launch {
            runCatching {
                if (id == null) repository.createHabit(name, description, dateProvider.nowMillis())
                else repository.updateHabit(id, name, description, dateProvider.nowMillis())
            }.onSuccess {
                message.value = if (id == null) "习惯已创建" else "习惯已保存"
            }.onFailure {
                message.value = it.message ?: "保存失败，请重试。"
            }
        }
    }

    fun toggleToday(habit: HabitEntity) {
        if (habit.isPaused) return
        viewModelScope.launch {
            runCatching {
                repository.toggleCheckIn(
                    habitId = habit.id,
                    localDate = today.toString(),
                    today = dateProvider.today().toString(),
                    completedAt = dateProvider.nowMillis(),
                    timeZoneId = dateProvider.zoneId().id
                )
            }.onFailure {
                message.value = it.message ?: "打卡失败，请重试。"
            }
        }
    }

    fun clearMessage() {
        message.value = null
    }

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
