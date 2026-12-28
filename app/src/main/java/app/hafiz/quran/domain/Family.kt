package app.hafiz.quran.domain

import java.security.MessageDigest
import kotlin.random.Random

enum class WeekGoal(val points: Int?) {
    NONE(null), HUNDRED(100), TWO_HUNDRED_FIFTY(250), FIVE_HUNDRED(500)
}

fun weekGoalReached(goal: WeekGoal, weeklyPoints: Collection<Int>): Boolean {
    val target = goal.points ?: return true
    return weeklyPoints.sum() >= target
}

fun familyDailyGoalReached(goals: Map<Long, Pair<Int, DailyGoal>>): Boolean =
    goals.isNotEmpty() && goals.values.all { (points, goal) -> points >= goal.points }

data class ParentChallenge(val a: Int, val b: Int, val operation: Char) {
    val question: String
        get() = "$a $operation $b = ?"

    fun validate(answer: Int): Boolean {
        val expected = when (operation) {
            '+' -> a + b
            '-' -> a - b
            '×' -> a * b
            else -> error("operation inconnue")
        }
        return answer == expected
    }
}

fun parentChallenge(random: Random = Random.Default): ParentChallenge {
    val a = random.nextInt(2, 10)
    val b = random.nextInt(2, 10)
    return when (random.nextInt(3)) {
        0 -> ParentChallenge(a, b, '+')
        1 -> ParentChallenge(maxOf(a, b), minOf(a, b), '-')
        else -> ParentChallenge(a, b, '×')
    }
}

object Pin {
    fun hash(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((salt + ":" + pin).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verify(pin: String, salt: String, expectedHash: String): Boolean =
        hash(pin, salt) == expectedHash
}

fun newPinSalt(random: Random = Random.Default): String =
    random.nextBytes(16).joinToString("") { "%02x".format(it) }

fun requiresPin(pinConfigured: Boolean, backgroundSinceEpochMillis: Long?, nowEpochMillis: Long): Boolean =
    pinConfigured && backgroundSinceEpochMillis != null &&
        nowEpochMillis - backgroundSinceEpochMillis >= 60_000L
