package com.example.pesatrail

import android.annotation.SuppressLint
import android.app.AlarmManager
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
import java.util.Calendar

internal const val ACTION_DAILY_BALANCE_REMINDER = "com.example.pesatrail.DAILY_BALANCE_REMINDER"
internal const val ACTION_REVIEW_BALANCES = "com.example.pesatrail.REVIEW_BALANCES"
private const val CHANNEL_ID = "daily_balance_reminders"
private const val NOTIFICATION_ID = 24
private const val PREFS_NAME = "pesa_trail"

internal fun scheduleDailyBalanceReminder(context: Context, hour: Int, minute: Int): Boolean {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) return false

    val nextRun = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
    }.timeInMillis
    val pendingIntent = reminderPendingIntent(context)
    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextRun, pendingIntent)
    return true
}

internal fun cancelDailyBalanceReminder(context: Context) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarmManager.cancel(reminderPendingIntent(context))
}

private fun reminderPendingIntent(context: Context): PendingIntent {
    val intent = Intent(context, BalanceReminderReceiver::class.java).setAction(ACTION_DAILY_BALANCE_REMINDER)
    return PendingIntent.getBroadcast(
        context,
        NOTIFICATION_ID,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class BalanceReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!preferences.getBoolean("daily_reminder_enabled", false)) return

        if (intent?.action == ACTION_DAILY_BALANCE_REMINDER) {
            showBalanceReminder(context)
        }

        scheduleDailyBalanceReminder(
            context,
            preferences.getInt("daily_reminder_hour", 8),
            preferences.getInt("daily_reminder_minute", 0)
        )
    }

    @SuppressLint("MissingPermission")
    private fun showBalanceReminder(context: Context) {
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "Balance reminders", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val openApp = Intent(context, MainActivity::class.java)
            .setAction(ACTION_REVIEW_BALANCES)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val contentIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openApp,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Daily balance check")
            .setContentText("Review and correct your account balances.")
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}
