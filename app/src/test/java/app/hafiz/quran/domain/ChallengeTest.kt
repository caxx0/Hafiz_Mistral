package app.hafiz.quran.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChallengeTest {

    @Test
    fun `les defis sont termines quand les quotas sont atteints`() {
        assertFalse(ChallengeProgress(4, 3, 3).allDone)
        assertFalse(ChallengeProgress(5, 2, 3).allDone)
        assertFalse(ChallengeProgress(5, 3, 2).allDone)
        assertTrue(ChallengeProgress(5, 3, 3).allDone)
        assertTrue(ChallengeProgress(8, 5, 4).allDone)
    }

    @Test
    fun `le coffre rapporte 20 points une fois par jour`() {
        assertEquals(20, Points.valueOf(ActionType.CHEST))
        val today = LocalDate.of(2026, 1, 15)
        var record = DayRecord(today)
        record = record.reward("COFFRE", ActionType.CHEST)
        record = record.reward("COFFRE", ActionType.CHEST)
        assertEquals(20, record.points)
        assertEquals(1, record.rewarded.size)
    }

    @Test
    fun `les points des actions restent ceux du cahier des charges`() {
        assertEquals(1, Points.valueOf(ActionType.READ_OR_LISTEN))
        assertEquals(10, Points.valueOf(ActionType.LEARN))
        assertEquals(5, Points.valueOf(ActionType.REVIEW))
    }
}
