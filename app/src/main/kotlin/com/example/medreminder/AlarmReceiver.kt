package com.example.medreminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class AlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var repository: ReminderRepository

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("AlarmReceiver", "!!! RECEIVED !!! Action: $action")

        val reminderId = intent.getIntExtra("reminder_id", -1)
        val reminderName = intent.getStringExtra("reminder_name") ?: "Лекарство"
        val hour = intent.getIntExtra("reminder_hour", 0)
        val minute = intent.getIntExtra("reminder_minute", 0)
        val notificationTypeName = intent.getStringExtra("notification_type") ?: "NORMAL"
        val soundName = intent.getStringExtra("sound_name")
        val iconType = intent.getStringExtra("icon_type") ?: "pill"
        val doctorNote = intent.getStringExtra("doctor_note") ?: ""

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (action == Intent.ACTION_BOOT_COMPLETED || action == "android.intent.action.QUICKBOOT_POWERON") {
                    val reminders = repository.allReminders.first()
                    reminders.forEach { entity -> 
                        repository.scheduleAllAlarmsForReminder(entity.toReminder()) 
                    }
                } else {
                    if (reminderId != -1) {
                        val reminderEntity = repository.getReminderById(reminderId)
                        
                        if (reminderEntity == null || !reminderEntity.isActive) {
                            Log.d("AlarmReceiver", "Reminder ID: $reminderId was deleted or deactivated. Ignoring alarm.")
                            return@launch
                        }

                        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                        val isScreenOn = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT_WATCH) {
                            powerManager.isInteractive
                        } else {
                            @Suppress("DEPRECATION")
                            powerManager.isScreenOn
                        }

                        if (notificationTypeName == "LOUD") {
                            val serviceIntent = Intent(context, ReminderService::class.java).apply {
                                putExtra("reminder_id", reminderId)
                                putExtra("reminder_name", reminderName)
                                putExtra("reminder_hour", hour)
                                putExtra("reminder_minute", minute)
                                putExtra("sound_name", soundName)
                                putExtra("icon_type", iconType)
                                putExtra("doctor_note", doctorNote)
                                if (!isScreenOn) {
                                    putExtra("ONLY_FULLSCREEN", true)
                                }
                            }
                            
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                context.startForegroundService(serviceIntent)
                            } else {
                                context.startService(serviceIntent)
                            }
                        } else {
                            val timeText = String.format("%02d:%02d", hour, minute)
                            val notificationHelper = NotificationHelper(context)
                            notificationHelper.showReminderNotification(
                                reminderName = reminderName,
                                timeText = timeText,
                                isLoud = false,
                                reminderId = reminderId,
                                soundName = soundName,
                                hour = hour,
                                minute = minute,
                                iconType = iconType,
                                doctorNote = doctorNote
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Error processing alarm: ${e.message}")
            } finally {
                pendingResult.finish()
            }
        }
    }
}
