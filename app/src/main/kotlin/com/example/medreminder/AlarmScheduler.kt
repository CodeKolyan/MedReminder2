package com.example.medreminder

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val scheduleProvider: ScheduleProvider
) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())

    private fun createAlarmIntent(reminder: Reminder, time: ReminderTime, timeIndex: Int, triggerTime: Long): Intent {
        return Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.medreminder.ALARM_ACTION_${reminder.id}_${timeIndex}"
            data = Uri.parse("medreminder://reminder/${reminder.id}/${timeIndex}?t=$triggerTime")
            putExtra("reminder_id", reminder.id)
            putExtra("reminder_name", reminder.name)
            putExtra("reminder_hour", time.hour)
            putExtra("reminder_minute", time.minute)
            putExtra("notification_type", reminder.notificationType.name)
            putExtra("sound_name", reminder.soundName)
            putExtra("icon_type", reminder.iconType)
            putExtra("doctor_note", reminder.doctorNote)
            setPackage(context.packageName)
        }
    }

    fun scheduleAlarm(reminder: Reminder, time: ReminderTime, timeIndex: Int) {
        val triggerTime = scheduleProvider.getNextOccurrence(reminder, time)
        val intent = createAlarmIntent(reminder, time, timeIndex, triggerTime)

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val requestCode = reminder.id * 1000 + timeIndex
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)

        try {
            val mainIntent = Intent(context, MainActivity::class.java)
            val mainPI = PendingIntent.getActivity(
                context, 
                requestCode + 500, 
                mainIntent, 
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0
            )
            
            val alarmInfo = AlarmManager.AlarmClockInfo(triggerTime, mainPI)
            alarmManager.setAlarmClock(alarmInfo, pendingIntent)
            Log.d("AlarmScheduler", "Alarm PLANNED: ${reminder.name} at ${sdf.format(Date(triggerTime))} (ID: ${reminder.id})")
        } catch (e: Exception) {
            Log.e("AlarmScheduler", "Error scheduling alarm", e)
        }
    }

    fun snoozeAlarm(reminderId: Int, reminderName: String, soundName: String?, iconType: String, doctorNote: String, hour: Int, minute: Int, notificationType: String = "LOUD") {
        val triggerTime = System.currentTimeMillis() + (10 * 60 * 1000)
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.medreminder.SNOOZE_ACTION_$reminderId"
            data = Uri.parse("medreminder://snooze/$reminderId?t=$triggerTime")
            putExtra("reminder_id", reminderId)
            putExtra("reminder_name", reminderName)
            putExtra("reminder_hour", hour)
            putExtra("reminder_minute", minute)
            putExtra("notification_type", notificationType)
            putExtra("sound_name", soundName)
            putExtra("icon_type", iconType)
            putExtra("doctor_note", doctorNote)
            setPackage(context.packageName)
        }
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE else PendingIntent.FLAG_UPDATE_CURRENT
        val pendingIntent = PendingIntent.getBroadcast(context, reminderId + 8000, intent, flags)
        alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerTime, null), pendingIntent)
    }

    fun cancelAllAlarmsForReminder(reminder: Reminder) {
        reminder.times.forEachIndexed { index, _ ->
            val intent = Intent(context, AlarmReceiver::class.java).apply { 
                action = "com.example.medreminder.ALARM_ACTION_${reminder.id}_${index}"
                setPackage(context.packageName)
            }
            
            val requestCode = reminder.id * 1000 + index
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE else PendingIntent.FLAG_NO_CREATE
            
            val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)
            
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }

        val snoozeIntent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.medreminder.SNOOZE_ACTION_${reminder.id}"
            setPackage(context.packageName)
        }
        val snoozePI = PendingIntent.getBroadcast(
            context, 
            reminder.id + 8000, 
            snoozeIntent, 
            PendingIntent.FLAG_NO_CREATE or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )
        if (snoozePI != null) {
            alarmManager.cancel(snoozePI)
            snoozePI.cancel()
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(reminder.id)
        notificationManager.cancel(reminder.id + 1000)

        context.stopService(Intent(context, ReminderService::class.java))
        SoundManager(context).stopSound()
        
        Log.d("AlarmScheduler", "All alarms and notifications CANCELLED for reminder ID: ${reminder.id}")
    }

    fun scheduleAllAlarmsForReminder(reminder: Reminder) {
        cancelAllAlarmsForReminder(reminder)
        if (reminder.isActive) {
            reminder.times.forEachIndexed { index, time -> scheduleAlarm(reminder, time, index) }
        }
    }
}
