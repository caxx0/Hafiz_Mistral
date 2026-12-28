package app.hafiz.quran.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import app.hafiz.quran.MainActivity
import app.hafiz.quran.R
import app.hafiz.quran.data.AppDatabase
import app.hafiz.quran.data.QuranRepository
import app.hafiz.quran.data.SettingsStore
import app.hafiz.quran.domain.DailyGoal
import app.hafiz.quran.domain.Points
import app.hafiz.quran.domain.Stats
import app.hafiz.quran.domain.WeekGoal
import java.time.LocalDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

const val ACTION_REFRESH_WIDGETS = "app.hafiz.quran.REFRESH_WIDGETS"

class ReminderWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AppWidgetManager.ACTION_APPWIDGET_UPDATE && intent.action != ACTION_REFRESH_WIDGETS) {
            super.onReceive(context, intent)
            return
        }
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, ReminderWidgetProvider::class.java))
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ids.forEach { updateReminderWidget(context, manager, it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class ProgressWidgetProvider : AppWidgetProvider() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != AppWidgetManager.ACTION_APPWIDGET_UPDATE && intent.action != ACTION_REFRESH_WIDGETS) {
            super.onReceive(context, intent)
            return
        }
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, ProgressWidgetProvider::class.java))
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                ids.forEach { updateProgressWidget(context, manager, it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}

fun refreshWidgets(context: Context) {
    context.sendBroadcast(Intent(context, ReminderWidgetProvider::class.java).setAction(ACTION_REFRESH_WIDGETS))
    context.sendBroadcast(Intent(context, ProgressWidgetProvider::class.java).setAction(ACTION_REFRESH_WIDGETS))
}

private fun openAppPendingIntent(context: Context): PendingIntent = PendingIntent.getActivity(
    context,
    0,
    Intent(context, MainActivity::class.java),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
)

private suspend fun updateReminderWidget(context: Context, manager: AppWidgetManager, id: Int) {
    val db = AppDatabase.get(context)
    val activeId = SettingsStore(context).activeProfileId.first()
    val profile = activeId?.let { db.profileDao().profile(it) }
    val today = LocalDate.now()
    val record = activeId?.let { db.progressDao().dayRecord(it, today.toEpochDay()) }
    val points = record?.let {
        QuranRepository.parseRewarded(it.rewardedJson).sumOf { r -> Points.valueOf(r.second) }
    } ?: 0
    val progress = activeId?.let { db.progressDao().progress(it) }
    val goal = DailyGoal.entries[(progress?.dailyGoalOrdinal ?: 1).coerceIn(0, 2)]
    val streak = progress?.currentStreak ?: 0
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    val message = when {
        points >= goal.points -> context.getString(R.string.home_goal_reached)
        hour < 12 -> "🌅"
        hour < 18 -> "☀️"
        else -> "🌙"
    }
    val views = RemoteViews(context.packageName, R.layout.widget_reminder)
    views.setTextViewText(R.id.widget_streak_text, "🔥 $streak")
    views.setTextViewText(R.id.widget_message, "$message ${profile?.firstName ?: ""}: $points/${goal.points}")
    views.setOnClickPendingIntent(R.id.widget_reminder_root, openAppPendingIntent(context))
    manager.updateAppWidget(id, views)
}

private suspend fun updateProgressWidget(context: Context, manager: AppWidgetManager, id: Int) {
    val db = AppDatabase.get(context)
    val activeId = SettingsStore(context).activeProfileId.first()
    val stats: Stats
    val streak: Int
    if (activeId != null) {
        val progress = db.progressDao().progress(activeId)
        val today = LocalDate.now()
        stats = Stats(
            totalPoints = progress?.totalPoints ?: 0,
            versesLearned = progress?.versesLearnedJson?.let { QuranRepository.parseStringSet(it) } ?: emptySet(),
            surahsCompleted = progress?.surahsCompletedJson?.let { QuranRepository.parseStringSet(it).map { s -> s.toInt() }.toSet() } ?: emptySet(),
            bestStreak = progress?.bestStreak ?: 0,
        )
        streak = progress?.currentStreak ?: 0
    } else {
        stats = Stats()
        streak = 0
    }
    val goal = SettingsStore(context).weekGoal.first()
    val views = RemoteViews(context.packageName, R.layout.widget_progress)
    views.setTextViewText(R.id.widget_points_text, "⭐ ${stats.totalPoints}")
    views.setTextViewText(R.id.widget_streak_text, "🔥 $streak")
    views.setTextViewText(R.id.widget_week_text, "📅 ${goalLabel(context, goal)}")
    views.setOnClickPendingIntent(R.id.widget_progress_root, openAppPendingIntent(context))
    manager.updateAppWidget(id, views)
}

private fun goalLabel(context: Context, goal: WeekGoal): String = when (goal) {
    WeekGoal.NONE -> context.getString(R.string.week_goal_none)
    WeekGoal.HUNDRED -> context.getString(R.string.week_goal_100)
    WeekGoal.TWO_HUNDRED_FIFTY -> context.getString(R.string.week_goal_250)
    WeekGoal.FIVE_HUNDRED -> context.getString(R.string.week_goal_500)
}
