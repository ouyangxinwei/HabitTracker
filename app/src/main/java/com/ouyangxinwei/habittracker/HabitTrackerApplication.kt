package com.ouyangxinwei.habittracker
import android.app.Application
import com.ouyangxinwei.habittracker.data.AppContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
class HabitTrackerApplication : Application() {
    lateinit var container: AppContainer
        private set
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.reminderScheduler.createNotificationChannel()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch { container.reminderScheduler.rescheduleAll() }
    }
}