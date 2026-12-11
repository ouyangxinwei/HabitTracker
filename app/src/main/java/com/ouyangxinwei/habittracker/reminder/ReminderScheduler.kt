package com.ouyangxinwei.habittracker.reminder

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.ouyangxinwei.habittracker.MainActivity
import com.ouyangxinwei.habittracker.data.local.HabitEntity
import com.ouyangxinwei.habittracker.domain.repository.HabitRepository
import java.time.LocalDateTime
import java.time.ZoneId

class ReminderScheduler(private val context: Context, private val repository: HabitRepository) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "习惯提醒", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "在设定时间提醒完成每日习惯" }
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }
    fun schedule(habit: HabitEntity) {
        val minutes = habit.reminderMinutes ?: run { cancel(habit.id); return }
        if (!habit.reminderEnabled || habit.isPaused || habit.archivedAt != null) { cancel(habit.id); return }
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atStartOfDay().plusMinutes(minutes.toLong())
        if (!next.isAfter(now)) next = next.plusDays(1)
        val triggerAt = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, reminderPendingIntent(habit.id))
    }
    fun cancel(habitId: Long) {
        val pending = PendingIntent.getBroadcast(context, requestCode(habitId), reminderIntent(habitId),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
        pending?.let { alarmManager.cancel(it); it.cancel() }
    }
    suspend fun rescheduleAll() { repository.getEnabledReminders().forEach { schedule(it) } }
    suspend fun showIfStillEligible(habitId: Long) {
        val habit = repository.getHabitById(habitId) ?: return
        if (!habit.reminderEnabled || habit.reminderMinutes == null || habit.isPaused || habit.archivedAt != null) return
        createNotificationChannel()
        val openApp = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("习惯提醒").setContentText("别忘了：" + habit.name)
            .setContentIntent(openApp).setAutoCancel(true).setPriority(NotificationCompat.PRIORITY_DEFAULT).build()
        if (Build.VERSION.SDK_INT < 33 || context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED)
            NotificationManagerCompat.from(context).notify(habit.id.toInt(), notification)
        schedule(habit)
    }
    private fun reminderPendingIntent(habitId: Long) = PendingIntent.getBroadcast(context, requestCode(habitId), reminderIntent(habitId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun reminderIntent(habitId: Long) = Intent(context, ReminderReceiver::class.java)
        .setAction(ACTION_REMIND).putExtra(EXTRA_HABIT_ID, habitId)
    private fun requestCode(habitId: Long) = (habitId xor (habitId ushr 32)).toInt()
    companion object {
        const val CHANNEL_ID = "habit_reminders"
        const val ACTION_REMIND = "com.ouyangxinwei.habittracker.ACTION_REMIND"
        const val EXTRA_HABIT_ID = "habit_id"
    }
}