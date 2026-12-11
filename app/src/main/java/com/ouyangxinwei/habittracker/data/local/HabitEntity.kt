package com.ouyangxinwei.habittracker.data.local
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
@Entity(tableName = "habits", indices = [Index("archivedAt")])
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String? = null,
    val iconKey: String? = null,
    val colorArgb: Long? = null,
    val scheduleType: String = "DAILY",
    val targetCountPerWeek: Int? = null,
    val isPaused: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val archivedAt: Long? = null,
    val reminderEnabled: Boolean = false,
    val reminderMinutes: Int? = null
)
