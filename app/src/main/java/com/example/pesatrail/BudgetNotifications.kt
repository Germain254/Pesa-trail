package com.example.pesatrail

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import java.text.DecimalFormat

private const val BUDGET_CHANNEL_ID = "budget_warnings"
private const val BUDGET_PREFS = "pesa_trail"

@SuppressLint("MissingPermission")
internal fun checkBudgetNotifications(
    context: Context,
    budgets: List<Budget>,
    expenses: List<Expense>,
    timestamp: Long
) {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        context.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) return

    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        manager.createNotificationChannel(
            NotificationChannel(BUDGET_CHANNEL_ID, "Budget warnings", NotificationManager.IMPORTANCE_DEFAULT)
        )
    }

    val preferences = context.getSharedPreferences(BUDGET_PREFS, Context.MODE_PRIVATE)
    budgets.forEach { budget ->
        if (budget.limit <= 0.0 || !budget.limit.isFinite()) return@forEach
        val range = budgetPeriodRange(budget.period, timestamp)
        val usage = budgetUsage(budget, expenses, timestamp)
        val ratio = usage / budget.limit
        val reached = when {
            ratio >= 1.0 -> 100
            ratio >= 0.8 -> 80
            else -> return@forEach
        }
        val threshold = if (reached == 100) 100 else 80
        val key = "budget_warning_${budget.id}_${range.start}_$threshold"
        if (preferences.getBoolean(key, false)) return@forEach

        val requestCode = budget.id.hashCode() * 31 + threshold
        val contentIntent = PendingIntent.getActivity(
            context,
            requestCode,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val percent = (ratio * 100).toInt()
        val amount = DecimalFormat("#,##0.##")
        val notification = NotificationCompat.Builder(context, BUDGET_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(if (reached == 100) "Budget limit reached" else "Budget warning")
            .setContentText("${budget.category}: KES ${amount.format(usage)} of KES ${amount.format(budget.limit)} used ($percent%).")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "${budget.category} ${budget.period.label.lowercase()} budget: KES ${amount.format(usage)} used of KES ${amount.format(budget.limit)}."
                )
            )
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(requestCode, notification)
        val editor = preferences.edit().putBoolean(key, true)
        if (reached == 100) editor.putBoolean("budget_warning_${budget.id}_${range.start}_80", true)
        editor.apply()
    }
}
