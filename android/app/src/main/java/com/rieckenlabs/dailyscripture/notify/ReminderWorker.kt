package com.rieckenlabs.dailyscripture.notify

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.rieckenlabs.dailyscripture.MainActivity
import com.rieckenlabs.dailyscripture.R
import com.rieckenlabs.dailyscripture.data.AppRepository
import com.rieckenlabs.dailyscripture.data.ScriptureLibraryLoader
import com.rieckenlabs.dailyscripture.domain.ReminderScheduler
import com.rieckenlabs.dailyscripture.domain.VerseSelector
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val repo = AppRepository(applicationContext)
        val settings = repo.currentSettings()
        if (!settings.reminderEnabled) return Result.success()
        val library = ScriptureLibraryLoader.load(applicationContext)
        val verses = VerseSelector.versesForDay(library, settings.scriptureChoice, LocalDate.now())
        val primary = verses.first()
        showNotification(
            applicationContext,
            title = "Today's verse",
            body = ReminderScheduler.notificationBody(primary.reference, primary.text),
            badge = settings.showBadge,
        )
        schedule(applicationContext, settings.reminderHour, settings.reminderMinute)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "daily_reminder"
        const val WORK_NAME = "daily_scripture_reminder"
        const val NOTIFICATION_ID = 1001

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(NotificationManager::class.java)
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notification_channel_description)
            }
            manager.createNotificationChannel(channel)
        }

        fun schedule(context: Context, hour: Int, minute: Int) {
            val delay = ReminderScheduler.delayUntilNext(LocalDateTime.now(), hour, minute)
            val request = OneTimeWorkRequestBuilder<ReminderWorker>()
                .setInitialDelay(delay.toMillis().coerceAtLeast(1_000L), TimeUnit.MILLISECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request,
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        fun showNotification(context: Context, title: String, body: String, badge: Boolean) {
            ensureChannel(context)
            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_scripture)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(pending)
                .setAutoCancel(true)
                .setNumber(if (badge) 1 else 0)
                .build()
            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
                // Notification permission not granted.
            }
        }
    }
}
