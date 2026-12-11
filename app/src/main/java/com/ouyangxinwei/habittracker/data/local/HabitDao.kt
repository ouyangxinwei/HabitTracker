package com.ouyangxinwei.habittracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE archivedAt IS NULL ORDER BY createdAt DESC")
    fun observeActiveHabits(): Flow<List<HabitEntity>>
    @Query("SELECT * FROM habits WHERE archivedAt IS NOT NULL ORDER BY archivedAt DESC")
    fun observeArchivedHabits(): Flow<List<HabitEntity>>
    @Query("SELECT * FROM habits ORDER BY createdAt DESC")
    fun observeAllHabits(): Flow<List<HabitEntity>>
    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    fun observeHabit(id: Long): Flow<HabitEntity?>
    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun getHabitById(id: Long): HabitEntity?
    @Query("SELECT * FROM habits WHERE reminderEnabled = 1 AND reminderMinutes IS NOT NULL AND isPaused = 0 AND archivedAt IS NULL")
    suspend fun getEnabledReminders(): List<HabitEntity>
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(habit: HabitEntity): Long
    @Query("UPDATE habits SET name=:name, description=:description, updatedAt=:updatedAt WHERE id=:id AND archivedAt IS NULL")
    suspend fun updateDetails(id: Long, name: String, description: String?, updatedAt: Long)
    @Query("UPDATE habits SET isPaused=:paused, updatedAt=:updatedAt WHERE id=:id AND archivedAt IS NULL")
    suspend fun setPaused(id: Long, paused: Boolean, updatedAt: Long)
    @Query("UPDATE habits SET archivedAt=:archivedAt, updatedAt=:updatedAt WHERE id=:id")
    suspend fun setArchived(id: Long, archivedAt: Long?, updatedAt: Long)
    @Query("UPDATE habits SET reminderEnabled=:enabled, reminderMinutes=:minutes, updatedAt=:updatedAt WHERE id=:id")
    suspend fun updateReminder(id: Long, enabled: Boolean, minutes: Int, updatedAt: Long)
    @Query("DELETE FROM habits WHERE id=:id")
    suspend fun deleteById(id: Long)
}