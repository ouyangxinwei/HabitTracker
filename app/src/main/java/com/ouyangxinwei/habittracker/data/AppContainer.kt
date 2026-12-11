package com.ouyangxinwei.habittracker.data
import android.content.Context
import com.ouyangxinwei.habittracker.core.time.DateProvider
import com.ouyangxinwei.habittracker.core.time.DeviceDateProvider
import com.ouyangxinwei.habittracker.data.local.HabitDatabase
import com.ouyangxinwei.habittracker.data.repository.HabitRepositoryImpl
import com.ouyangxinwei.habittracker.domain.repository.HabitRepository
class AppContainer(context: Context) {
    private val database = HabitDatabase.getInstance(context.applicationContext)
    val dateProvider: DateProvider = DeviceDateProvider()
    val habitRepository: HabitRepository = HabitRepositoryImpl(database.habitDao(), database.checkInDao())
}
