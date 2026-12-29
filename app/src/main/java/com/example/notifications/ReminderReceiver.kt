package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.ChallengeCalendar
import com.example.domain.ChallengePhase

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureChannels(context)

        val today = ChallengeCalendar.todayLocal()
        val phase = ChallengeCalendar.phaseFor(today)
        val bodyText = when (phase) {
            ChallengePhase.PRE_CHALLENGE -> {
                val days = ChallengeCalendar.daysBetween(today, ChallengeCalendar.START_DATE)
                "Your 2027 savings challenge starts in $days day${if (days == 1) "" else "s"}."
            }
            ChallengePhase.ACTIVE -> {
                val day = ChallengeCalendar.daysByKey[today.toDateKey()]
                if (day != null) {
                    "Today's saving target is ${ChallengeCalendar.formatInr(day.amount)}. Make every day count."
                } else {
                    "Take a quiet moment to log today's saving."
                }
            }
            ChallengePhase.POST_CHALLENGE ->
                "Review or complete any remaining entries in your 2027 savings journal."
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_save365)
            .setContentTitle("365 SAVE — Daily Reminder")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_DAILY, notification)
        } catch (_: SecurityException) {
            // Permission may be revoked concurrently on Android 13+
        }
    }

    companion object {
        const val CHANNEL_REMINDER = "save365_daily_reminder"
        const val CHANNEL_MILESTONE = "save365_milestones"
        const val NOTIFICATION_ID_DAILY = 36501
        const val NOTIFICATION_ID_MILESTONE = 36502

        fun hasNotificationPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        fun ensureChannels(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val dailyChannel = NotificationChannel(
                    CHANNEL_REMINDER,
                    "Daily Savings Reminder",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Optional daily check-in for your 365 SAVE — 2027 challenge."
                }
                val milestoneChannel = NotificationChannel(
                    CHANNEL_MILESTONE,
                    "Milestones & Completion",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Celebrates unlocked 365 SAVE milestones and challenge completion."
                }
                manager.createNotificationChannel(dailyChannel)
                manager.createNotificationChannel(milestoneChannel)
            }
        }

        fun postMilestoneNotification(context: Context, title: String, message: String) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
            ensureChannels(context)
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                1,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_MILESTONE)
                .setSmallIcon(R.drawable.ic_stat_save365)
                .setContentTitle(title)
                .setContentText(message)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()
            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID_MILESTONE, notification)
            } catch (_: SecurityException) {
                // Permission may be revoked concurrently on Android 13+
            }
        }
    }
}
