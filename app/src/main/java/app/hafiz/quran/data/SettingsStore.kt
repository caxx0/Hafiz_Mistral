package app.hafiz.quran.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.hafiz.quran.domain.WeekGoal
import java.time.LocalTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hafizDataStore by preferencesDataStore(name = "hafiz_settings")

class SettingsStore(context: Context) {
    private val dataStore = context.applicationContext.hafizDataStore

    val activeProfileId: Flow<Long?> = dataStore.data.map { it[ACTIVE_PROFILE] }

    val weekGoal: Flow<WeekGoal> = dataStore.data.map {
        it[WEEK_GOAL]?.let { name -> runCatching { WeekGoal.valueOf(name) }.getOrNull() } ?: WeekGoal.NONE
    }

    val reminderTime: Flow<LocalTime?> = dataStore.data.map {
        it[REMINDER_TIME]?.let { value -> runCatching { LocalTime.parse(value) }.getOrNull() }
    }

    suspend fun setActiveProfile(id: Long?) = dataStore.edit { prefs ->
        if (id == null) prefs.remove(ACTIVE_PROFILE) else prefs[ACTIVE_PROFILE] = id
    }

    suspend fun setWeekGoal(goal: WeekGoal) = dataStore.edit { prefs ->
        if (goal == WeekGoal.NONE) prefs.remove(WEEK_GOAL) else prefs[WEEK_GOAL] = goal.name
    }

    suspend fun setReminderTime(time: LocalTime?) = dataStore.edit { prefs ->
        if (time == null) prefs.remove(REMINDER_TIME) else prefs[REMINDER_TIME] = time.toString()
    }

    private companion object {
        val ACTIVE_PROFILE = longPreferencesKey("active_profile")
        val WEEK_GOAL = stringPreferencesKey("week_goal")
        val REMINDER_TIME = stringPreferencesKey("reminder_time")
    }
}
