package com.ouyangxinwei.habittracker.data
import android.content.Context
import com.ouyangxinwei.habittracker.core.time.DateProvider
import com.ouyangxinwei.habittracker.core.time.DeviceDateProvider
import com.ouyangxinwei.habittracker.data.local.HabitDatabase
import com.ouyangxinwei.habittracker.data.repository.HabitRepositoryImpl
import com.ouyangxinwei.habittracker.domain.repository.HabitRepository
import com.ouyangxinwei.habittracker.reminder.ReminderScheduler
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = HabitDatabase.getInstance(appContext)
    val dateProvider: DateProvider = DeviceDateProvider()
    val habitRepository: HabitRepository = HabitRepositoryImpl(database.habitDao(), database.checkInDao())
    val reminderScheduler = ReminderScheduler(appContext, habitRepository)
}