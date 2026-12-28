package app.hafiz.quran.domain

import java.time.LocalDate

enum class ActionType { READ_OR_LISTEN, LEARN, REVIEW, CHEST }

object Points {
    const val READ_OR_LISTEN = 1
    const val LEARN = 10
    const val REVIEW = 5
    const val CHEST = 20

    fun valueOf(type: ActionType): Int = when (type) {
        ActionType.READ_OR_LISTEN -> READ_OR_LISTEN
        ActionType.LEARN -> LEARN
        ActionType.REVIEW -> REVIEW
        ActionType.CHEST -> CHEST
    }
}

data class ChallengeProgress(val read: Int, val learn: Int, val review: Int) {
    val readDone get() = read >= 5
    val learnDone get() = learn >= 3
    val reviewDone get() = review >= 3
    val allDone get() = readDone && learnDone && reviewDone
}

data class DayRecord(
    val date: LocalDate,
    val rewarded: Set<Pair<String, ActionType>> = emptySet(),
) {
    val points: Int
        get() = rewarded.sumOf { Points.valueOf(it.second) }

    fun reward(verseKey: String, type: ActionType): DayRecord =
        if (rewarded.contains(verseKey to type)) this
        else copy(rewarded = rewarded + (verseKey to type))
}

enum class DailyGoal(val points: Int) {
    FIVE(5), TEN(10), TWENTY(20)
}

data class Stats(
    val totalPoints: Int = 0,
    val versesLearned: Set<String> = emptySet(),
    val surahsCompleted: Set<Int> = emptySet(),
    val bestStreak: Int = 0,
)

enum class Badge { FIRST_STEP, STREAK_3, STREAK_7, STREAK_30, VERSES_10, FIRST_SURAH }

fun badgesEarned(stats: Stats, currentStreak: Int): Set<Badge> {
    val result = mutableSetOf<Badge>()
    val best = maxOf(stats.bestStreak, currentStreak)
    if (stats.totalPoints > 0) result += Badge.FIRST_STEP
    if (best >= 3) result += Badge.STREAK_3
    if (best >= 7) result += Badge.STREAK_7
    if (best >= 30) result += Badge.STREAK_30
    if (stats.versesLearned.size >= 10) result += Badge.VERSES_10
    if (stats.surahsCompleted.isNotEmpty()) result += Badge.FIRST_SURAH
    return result
}

object Levels {
    val thresholds = intArrayOf(0, 30, 80, 150, 240, 350, 480, 630, 800, 1000)

    fun levelFor(totalPoints: Int): Int {
        var level = 1
        for (i in thresholds.indices) {
            if (totalPoints >= thresholds[i]) level = i + 1
        }
        return level.coerceIn(1, 10)
    }

    fun nextThreshold(totalPoints: Int): Int? {
        val level = levelFor(totalPoints)
        return if (level < 10) thresholds[level] else null
    }
}

data class StreakState(
    val streak: Int = 0,
    val lastRecordedDay: LocalDate? = null,
    val jokersUsed: Int = 0,
)

object Streaks {
    fun jokersEarnedOn(day: LocalDate, startDate: LocalDate): Int {
        val days = java.time.temporal.ChronoUnit.DAYS.between(startDate, day)
        return (1 + (days / 7).toInt()).coerceAtMost(2)
    }

    fun advance(
        state: StreakState,
        today: LocalDate,
        startDate: LocalDate,
        todayGoalMet: Boolean,
    ): StreakState {
        if (state.lastRecordedDay == today) return state
        var s = state
        var d = (state.lastRecordedDay ?: startDate).plusDays(1)
        while (d.isBefore(today)) {
            val earned = jokersEarnedOn(d, startDate)
            s = if (earned > s.jokersUsed) {
                s.copy(jokersUsed = s.jokersUsed + 1)
            } else {
                s.copy(streak = 0)
            }
            d = d.plusDays(1)
        }
        if (todayGoalMet) s = s.copy(streak = s.streak + 1)
        return s.copy(lastRecordedDay = today)
    }
}
