package com.ouyangxinwei.habittracker.data.local
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface CheckInDao {
    @Query("SELECT * FROM check_ins WHERE localDate=:date ORDER BY completedAt")
    fun observeByDate(date: String): Flow<List<CheckInEntity>>
    @Query("SELECT * FROM check_ins WHERE localDate BETWEEN :startDate AND :endDate ORDER BY localDate, completedAt")
    fun observeBetween(startDate: String, endDate: String): Flow<List<CheckInEntity>>
    @Query("SELECT * FROM check_ins ORDER BY localDate, completedAt")
    fun observeAll(): Flow<List<CheckInEntity>>
    @Query("SELECT * FROM check_ins WHERE habitId=:habitId ORDER BY localDate")
    fun observeByHabit(habitId: Long): Flow<List<CheckInEntity>>
    @Query("SELECT * FROM check_ins WHERE habitId=:habitId AND localDate=:date LIMIT 1")
    suspend fun find(habitId: Long, date: String): CheckInEntity?
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(checkIn: CheckInEntity): Long
    @Query("DELETE FROM check_ins WHERE habitId=:habitId AND localDate=:date")
    suspend fun delete(habitId: Long, date: String)
}
