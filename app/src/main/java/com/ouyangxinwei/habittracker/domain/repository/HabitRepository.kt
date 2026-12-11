package com.ouyangxinwei.habittracker.domain.repository
import com.ouyangxinwei.habittracker.data.local.CheckInEntity
import com.ouyangxinwei.habittracker.data.local.HabitEntity
import kotlinx.coroutines.flow.Flow
interface HabitRepository {
    fun observeActiveHabits(): Flow<List<HabitEntity>>
    fun observeArchivedHabits(): Flow<List<HabitEntity>>
    fun observeAllHabits(): Flow<List<HabitEntity>>
    fun observeHabit(id: Long): Flow<HabitEntity?>
    fun observeCheckIns(date: String): Flow<List<CheckInEntity>>
    fun observeCheckInsBetween(startDate: String, endDate: String): Flow<List<CheckInEntity>>
    fun observeAllCheckIns(): Flow<List<CheckInEntity>>
    fun observeCheckInsForHabit(habitId: Long): Flow<List<CheckInEntity>>
    suspend fun createHabit(name: String, description: String?, now: Long): Long
    suspend fun updateHabit(id: Long, name: String, description: String?, now: Long)
    suspend fun setPaused(id: Long, paused: Boolean, now: Long)
    suspend fun setArchived(id: Long, archivedAt: Long?, now: Long)
    suspend fun setReminder(id: Long, enabled: Boolean, minutes: Int, now: Long)
    suspend fun getHabitById(id: Long): HabitEntity?
    suspend fun getEnabledReminders(): List<HabitEntity>
    suspend fun deleteHabit(id: Long)
    suspend fun toggleCheckIn(habitId: Long, localDate: String, today: String, completedAt: Long, timeZoneId: String)
}