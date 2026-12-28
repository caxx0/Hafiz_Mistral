package app.hafiz.quran.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressTest {

    private val today: LocalDate = LocalDate.of(2026, 1, 15)

    @Test
    fun `un verset ne rapporte ses points quune fois par jour et par action`() {
        var record = DayRecord(today)
        record = record.reward("002001", ActionType.READ_OR_LISTEN)
        record = record.reward("002001", ActionType.READ_OR_LISTEN)
        record = record.reward("002001", ActionType.LEARN)
        record = record.reward("002001", ActionType.REVIEW)
        record = record.reward("002002", ActionType.READ_OR_LISTEN)

        assertEquals(1 + 10 + 5 + 1, record.points)
        assertEquals(4, record.rewarded.size)
    }

    @Test
    fun `les valeurs des points sont celles du cahier des charges`() {
        assertEquals(1, Points.valueOf(ActionType.READ_OR_LISTEN))
        assertEquals(10, Points.valueOf(ActionType.LEARN))
        assertEquals(5, Points.valueOf(ActionType.REVIEW))
    }

    @Test
    fun `les badges sont devries selon les statistiques`() {
        assertTrue(badgesEarned(Stats(), 0).isEmpty())
        assertEquals(
            setOf(Badge.FIRST_STEP),
            badgesEarned(Stats(totalPoints = 1), 0),
        )
        assertTrue(Badge.STREAK_3 in badgesEarned(Stats(), 3))
        assertTrue(Badge.STREAK_7 in badgesEarned(Stats(bestStreak = 7), 0))
        assertTrue(Badge.STREAK_30 in badgesEarned(Stats(), 30))
        assertTrue(
            Badge.VERSES_10 in badgesEarned(
                Stats(versesLearned = (1..10).map { "%06d".format(it) }.toSet()),
                0,
            ),
        )
        assertTrue(Badge.FIRST_SURAH in badgesEarned(Stats(surahsCompleted = setOf(1)), 0))
        assertTrue(Badge.FIRST_SURAH !in badgesEarned(Stats(), 0))
    }

    @Test
    fun `dix niveaux avec seuils croissants`() {
        assertEquals(1, Levels.levelFor(0))
        assertEquals(1, Levels.levelFor(29))
        assertEquals(2, Levels.levelFor(30))
        assertEquals(5, Levels.levelFor(240))
        assertEquals(10, Levels.levelFor(1000))
        assertEquals(10, Levels.levelFor(999999))
        assertEquals(30, Levels.nextThreshold(0))
        assertEquals(null, Levels.nextThreshold(1000))
    }

    @Test
    fun `la serie grandit quand lobjectif quotidien est atteint`() {
        val start = LocalDate.of(2026, 1, 1)
        var state = StreakState()
        for (i in 0 until 3) {
            state = Streaks.advance(state, start.plusDays(i.toLong()), start, todayGoalMet = true)
        }
        assertEquals(3, state.streak)
    }

    @Test
    fun `un jour manqué consomme un joker automatiquement`() {
        val start = LocalDate.of(2026, 1, 1)
        var state = StreakState()
        state = Streaks.advance(state, start, start, todayGoalMet = true)
        state = Streaks.advance(state, start.plusDays(1), start, todayGoalMet = true)
        assertEquals(2, state.streak)

        state = Streaks.advance(state, start.plusDays(3), start, todayGoalMet = false)
        assertEquals(2, state.streak)
        assertEquals(1, state.jokersUsed)
    }

    @Test
    fun `sans joker disponible la serie est remise a zero`() {
        val start = LocalDate.of(2026, 1, 1)
        var state = StreakState(streak = 5, lastRecordedDay = start, jokersUsed = 2)
        val later = start.plusDays(20)
        state = Streaks.advance(state, later, start, todayGoalMet = false)
        assertEquals(0, state.streak)
    }

    @Test
    fun `les jokers sont limites a deux et gagnés tous les sept jours`() {
        val start = LocalDate.of(2026, 1, 1)
        assertEquals(1, Streaks.jokersEarnedOn(start, start))
        assertEquals(1, Streaks.jokersEarnedOn(start.plusDays(6), start))
        assertEquals(2, Streaks.jokersEarnedOn(start.plusDays(7), start))
        assertEquals(2, Streaks.jokersEarnedOn(start.plusDays(60), start))
    }

    @Test
    fun `avancer deux fois le meme jour est idempotent`() {
        val start = LocalDate.of(2026, 1, 1)
        val once = Streaks.advance(StreakState(), start, start, todayGoalMet = true)
        val twice = Streaks.advance(once, start, start, todayGoalMet = true)
        assertEquals(once, twice)
        assertEquals(1, twice.streak)
    }
}
