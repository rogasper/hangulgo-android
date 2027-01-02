package com.hangulgo.app.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.hangulgo.app.MainActivity
import com.hangulgo.app.R
import com.hangulgo.app.core.fsrs.FSRS6Scheduler
import com.hangulgo.app.core.fsrs.FSRSQueueItem
import com.hangulgo.app.core.widget.WidgetDeepLink
import com.hangulgo.app.data.local.HangulGoDatabase
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object FsrsReminderScheduler {
    const val CHANNEL_ID = "hangulgo_fsrs_reminder"
    private const val UNIQUE_WORK_NAME = "hangulgo_fsrs_daily_reminder"
    private const val NOTIFICATION_ID = 1001

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Pengingat Ulasan FSRS-6",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifikasi pengingat harian saat ada kartu Hangul jatuh tempo di jadwal FSRS-6."
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Pure helper to compute milliseconds until the next occurrence of [hour]:[minute].
     */
    fun computeInitialDelayMillis(
        now: ZonedDateTime,
        hour: Int,
        minute: Int
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        var target = now.withHour(safeHour).withMinute(safeMinute).withSecond(0).withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return Duration.between(now, target).toMillis().coerceAtLeast(1_000L)
    }

    fun scheduleDaily(context: Context, hour: Int, minute: Int) {
        ensureChannel(context)
        val delayMs = computeInitialDelayMillis(ZonedDateTime.now(), hour, minute)
        val request = PeriodicWorkRequestBuilder<FsrsReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    fun showDueNotification(context: Context, dueCount: Int, topWord: String?) {
        if (dueCount <= 0 || !hasNotificationPermission(context)) return
        ensureChannel(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(WidgetDeepLink.FSRS_REVIEW_URI)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = if (!topWord.isNullOrBlank() && dueCount > 1) {
            "Mulai dari \"$topWord\" dan ${dueCount - 1} kartu lainnya (5 menit)."
        } else if (!topWord.isNullOrBlank()) {
            "Kartu \"$topWord\" siap diulas sekarang."
        } else {
            "Luangkan 5 menit hari ini agar kosakata Korea tetap nempel."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("한글GO! · $dueCount Kartu Siap Diulas")
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }
}

class FsrsReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val db = HangulGoDatabase.getInstance(applicationContext)
        val profile = db.userProfileDao().getProfile()
        if (profile != null && !profile.reminderEnabled) {
            return Result.success()
        }

        val cards = db.vocabCardDao().getAll()
        val scheduler = FSRS6Scheduler()
        val queue = scheduler.buildDueQueue(
            items = cards.map { FSRSQueueItem(it.cardId, it.toFsrsSnapshot()) },
            freezeNewCards = profile?.freezeNewCards ?: false
        )

        if (queue.isNotEmpty()) {
            val topWord = cards.firstOrNull { it.cardId == queue.first().id }?.hangul
            FsrsReminderScheduler.showDueNotification(
                context = applicationContext,
                dueCount = queue.size,
                topWord = topWord
            )
        }
        return Result.success()
    }
}
