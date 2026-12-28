package app.hafiz.quran.domain

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyTest {

    @Test
    fun `lobjectif hebdomadaire est une somme sans classement`() {
        assertTrue(weekGoalReached(WeekGoal.NONE, emptyList()))
        assertFalse(weekGoalReached(WeekGoal.HUNDRED, listOf(60, 30)))
        assertTrue(weekGoalReached(WeekGoal.HUNDRED, listOf(60, 40)))
        assertTrue(weekGoalReached(WeekGoal.FIVE_HUNDRED, listOf(200, 200, 100)))
        assertFalse(weekGoalReached(WeekGoal.TWO_HUNDRED_FIFTY, listOf(100, 100)))
    }

    @Test
    fun `pas de rappel si toute la famille a atteint son objectif`() {
        val goals = mapOf(
            1L to (5 to DailyGoal.FIVE),
            2L to (20 to DailyGoal.TWENTY),
        )
        assertTrue(familyDailyGoalReached(goals))
        val notReached = goals + (3L to (4 to DailyGoal.FIVE))
        assertFalse(familyDailyGoalReached(notReached))
        assertFalse(familyDailyGoalReached(emptyMap()))
    }

    @Test
    fun `le defi parental est une operation de calcul validee`() {
        val challenge = parentChallenge(Random(7))
        val good = when (challenge.operation) {
            '+' -> challenge.a + challenge.b
            '-' -> challenge.a - challenge.b
            else -> challenge.a * challenge.b
        }
        assertTrue(challenge.validate(good))
        assertFalse(challenge.validate(good + 1))
        assertTrue(challenge.question.endsWith("= ?"))
    }

    @Test
    fun `le code pin doit faire quatre chiffres`() {
        assertTrue(isValidPin("1234"))
        assertFalse(isValidPin("123"))
        assertFalse(isValidPin("12345"))
        assertFalse(isValidPin("12a4"))
        assertFalse(isValidPin(null))
    }

    @Test
    fun `le hash du pin est sale et verifiable`() {
        val salt = newPinSalt(Random(3))
        val hash = Pin.hash("1234", salt)
        assertTrue(Pin.verify("1234", salt, hash))
        assertFalse(Pin.verify("0000", salt, hash))
        assertNotEquals(Pin.hash("1234", "autre-sel"), hash)
    }

    @Test
    fun `le code est redemande apres une minute hors application`() {
        val now = 1_000_000L
        assertFalse(requiresPin(false, now - 120_000, now))
        assertFalse(requiresPin(true, null, now))
        assertFalse(requiresPin(true, now - 59_999, now))
        assertTrue(requiresPin(true, now - 60_000, now))
    }
}
