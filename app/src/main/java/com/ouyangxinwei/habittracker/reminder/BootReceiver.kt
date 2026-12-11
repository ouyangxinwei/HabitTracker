package com.ouyangxinwei.habittracker.reminder
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.ouyangxinwei.habittracker.HabitTrackerApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val scheduler = (context.applicationContext as HabitTrackerApplication).container.reminderScheduler
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try { scheduler.rescheduleAll() } finally { pendingResult.finish() }
        }
    }
}