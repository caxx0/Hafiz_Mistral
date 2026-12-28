package app.hafiz.quran.services

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import app.hafiz.quran.MainActivity
import app.hafiz.quran.R
import app.hafiz.quran.data.AppDatabase
import app.hafiz.quran.data.QuranRepository
import app.hafiz.quran.data.SettingsStore
import app.hafiz.quran.domain.DailyGoal
import app.hafiz.quran.domain.Points
import java.time.LocalDate
import java.time.LocalTime
import java.util.Calendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object ReminderScheduler {
    const val CHANNEL_ID = "hafiz_reminders"

    fun schedule(context: Context, time: LocalTime?) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val intent = Intent(context, ReminderReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_CANCEL_CURRENT,
        )
        alarmManager.cancel(pending)
        if (time == null) return
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, time.hour)
            set(Calendar.MINUTE, time.minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pending)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.get(context)
                val profiles = db.profileDao().profilesList()
                val today = LocalDate.now()
                val allReached = profiles.isNotEmpty() && profiles.all { profile ->
                    val record = db.progressDao().dayRecord(profile.id, today.toEpochDay())
                    val points = record?.let { day ->
                        QuranRepository.parseRewarded(day.rewardedJson).sumOf { Points.valueOf(it.second) }
                    } ?: 0
                    val progress = db.progressDao().progress(profile.id)
                    val goal = DailyGoal.entries[(progress?.dailyGoalOrdinal ?: 1).coerceIn(0, 2)]
                    points >= goal.points
                }

                if (!allReached) {
                    val manager = context.getSystemService(NotificationManager::class.java)
                    manager.createNotificationChannel(
                        NotificationChannel(
                            ReminderScheduler.CHANNEL_ID,
                            context.getString(R.string.reminder_channel),
                            NotificationManager.IMPORTANCE_DEFAULT,
                        ),
                    )
                    val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle(context.getString(R.string.app_name))
                        .setContentText(context.getString(R.string.reminder_notification))
                        .setContentIntent(
                            PendingIntent.getActivity(
                                context,
                                0,
                                Intent(context, MainActivity::class.java),
                                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                            ),
                        )
                        .setAutoCancel(true)
                        .build()
                    runCatching {
                        NotificationManagerCompat.from(context).notify(1002, notification)
                    }
                }

                val time = SettingsStore(context).reminderTime.first()
                ReminderScheduler.schedule(context, time)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
