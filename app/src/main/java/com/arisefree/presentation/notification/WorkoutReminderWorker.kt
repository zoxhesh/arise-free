package com.arisefree.presentation.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.arisefree.data.repository.ProfileRepository
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.work.HiltWorkerFactory
import kotlinx.coroutines.flow.first

@AndroidEntryPoint
class WorkoutReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val CHANNEL_ID = "workout_reminders"
    private val NOTIFICATION_ID = 1001

    override suspend fun doWork(): Result {
        val profileRepository = applicationContext.getComponent().profileRepository()
        val profile = profileRepository.getProfile("default").firstOrNull()

        return if (profile?.workoutRemindersEnabled == true) {
            sendNotification(profile)
            Result.success()
        } else {
            Result.success()
        }
    }

    private fun sendNotification(profile: com.arisefree.data.model.UserProfile) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create channel for Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Workout Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to workout"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time to Workout! 💪")
            .setContentText("Hey ${profile.name}, it's time for your workout!")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}