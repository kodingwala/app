package com.example

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medId = intent.getIntExtra("medicine_id", -1)
        val medName = intent.getStringExtra("medicine_name") ?: "Medication"
        val doseTiming = intent.getStringExtra("dose_timing") ?: "Scheduled Time"
        val foodProtocol = intent.getStringExtra("food_protocol") ?: "As Directed"
        val imagePath = intent.getStringExtra("image_path")

        // Play loud medical fallback beep using ToneGenerator
        try {
            val toneG = ToneGenerator(AudioManager.STREAM_ALARM, 100)
            toneG.startTone(ToneGenerator.TONE_CDMA_PIP, 1200) // sharp bip beep
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "healthbuddy_alarms"
        
        // Setup high-priority channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "HealthBuddy Critical Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Critical daily medicine timetables and emergency safety alerts"
                enableLights(true)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 250, 500)
                val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                setSound(alarmUri, AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build())
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Action launch full screen alert activity
        val alertIntent = Intent(context, AlarmAlertActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("medicine_id", medId)
            putExtra("medicine_name", medName)
            putExtra("dose_timing", doseTiming)
            putExtra("food_protocol", foodProtocol)
            putExtra("image_path", imagePath)
        }

        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            medId,
            alertIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("⏰ Medicine Time: $medName")
            .setContentText("Dose details: $doseTiming • $foodProtocol")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setFullScreenIntent(fullScreenPendingIntent, true) // pop up heads-up alert / lock screen
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 500, 250, 400, 250, 500))

        notificationManager.notify(medId, notificationBuilder.build())

        // Recalculate next occurrence (tomorrow) to guarantee repeating alarms even when app closed!
        if (medId != -1) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val med = db.healthDao().getMedicineById(medId)
                    if (med != null) {
                        AlarmScheduler.scheduleAlarm(context, med)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
