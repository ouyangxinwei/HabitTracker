package com.ouyangxinwei.habittracker
import android.app.Application
import com.ouyangxinwei.habittracker.data.AppContainer
class HabitTrackerApplication : Application() {
    lateinit var container: AppContainer
        private set
    override fun onCreate() { super.onCreate(); container = AppContainer(this) }
}
