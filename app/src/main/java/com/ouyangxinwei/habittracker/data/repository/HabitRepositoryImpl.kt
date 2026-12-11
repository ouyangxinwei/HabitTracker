package com.ouyangxinwei.habittracker.data.repository
import com.ouyangxinwei.habittracker.data.local.CheckInDao
import com.ouyangxinwei.habittracker.data.local.CheckInEntity
import com.ouyangxinwei.habittracker.data.local.HabitDao
import com.ouyangxinwei.habittracker.data.local.HabitEntity
import com.ouyangxinwei.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
class HabitRepositoryImpl(private val habitDao: HabitDao, private val checkInDao: CheckInDao) : HabitRepository {
    override fun observeActiveHabits(): Flow<List<HabitEntity>> = habitDao.observeActiveHabits()
    override fun observeArchivedHabits(): Flow<List<HabitEntity>> = habitDao.observeArchivedHabits()
    override fun observeAllHabits(): Flow<List<HabitEntity>> = habitDao.observeAllHabits()
    override fun observeHabit(id: Long): Flow<HabitEntity?> = habitDao.observeHabit(id)
    override fun observeCheckIns(date: String): Flow<List<CheckInEntity>> = checkInDao.observeByDate(date)
    override fun observeCheckInsBetween(startDate: String, endDate: String): Flow<List<CheckInEntity>> = checkInDao.observeBetween(startDate, endDate)
    override fun observeAllCheckIns(): Flow<List<CheckInEntity>> = checkInDao.observeAll()
    override fun observeCheckInsForHabit(habitId: Long): Flow<List<CheckInEntity>> = checkInDao.observeByHabit(habitId)
    override suspend fun createHabit(name: String, description: String?, now: Long): Long {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty() && cleanName.length <= 80) { "习惯名称需要为 1–80 个字符。" }
        return habitDao.insert(HabitEntity(name = cleanName, description = description?.trim()?.takeIf { it.isNotEmpty() }, createdAt = now, updatedAt = now))
    }
    override suspend fun updateHabit(id: Long, name: String, description: String?, now: Long) {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty() && cleanName.length <= 80) { "习惯名称需要为 1–80 个字符。" }
        habitDao.updateDetails(id, cleanName, description?.trim()?.takeIf { it.isNotEmpty() }, now)
    }
    override suspend fun setPaused(id: Long, paused: Boolean, now: Long) = habitDao.setPaused(id, paused, now)
    override suspend fun setArchived(id: Long, archivedAt: Long?, now: Long) = habitDao.setArchived(id, archivedAt, now)
    override suspend fun setReminder(id: Long, enabled: Boolean, minutes: Int, now: Long) {
        require(minutes in 0..1439) { "提醒时间无效。" }
        habitDao.updateReminder(id, enabled, minutes, now)
    }
    override suspend fun getHabitById(id: Long): HabitEntity? = habitDao.getHabitById(id)
    override suspend fun getEnabledReminders(): List<HabitEntity> = habitDao.getEnabledReminders()
    override suspend fun deleteHabit(id: Long) = habitDao.deleteById(id)
    override suspend fun toggleCheckIn(habitId: Long, localDate: String, today: String, completedAt: Long, timeZoneId: String) {
        require(LocalDate.parse(localDate) <= LocalDate.parse(today)) { "不能对未来日期打卡。" }
        if (checkInDao.find(habitId, localDate) != null) checkInDao.delete(habitId, localDate)
        else checkInDao.insert(CheckInEntity(habitId = habitId, localDate = localDate, completedAt = completedAt, timeZoneId = timeZoneId))
    }
}