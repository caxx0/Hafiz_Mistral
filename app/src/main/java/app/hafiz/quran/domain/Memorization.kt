package app.hafiz.quran.domain

import java.time.LocalDate
import kotlin.random.Random

data class SessionVerse(
    val key: String,
    val arabic: String,
    val words: List<String>,
)

enum class SessionStep { LISTEN, HIDDEN_WORDS, CHOOSE_NEXT, ORDER_WORDS, RECITE, EVALUATE, DONE }

class MemorizationSession(
    private val verses: List<SessionVerse>,
    private val random: Random = Random.Default,
) {
    init {
        require(verses.isNotEmpty() && verses.size <= 20) { "une seance de 1 a 20 versets" }
    }

    var currentIndex: Int = 0
        private set

    var step: SessionStep = SessionStep.LISTEN
        private set

    val errors: MutableMap<String, Int> = mutableMapOf()

    val hiddenLevel: MutableMap<String, Int> = mutableMapOf()

    val currentVerse: SessionVerse
        get() = verses[currentIndex]

    fun registerError(verseKey: String = currentVerse.key) {
        errors[verseKey] = (errors[verseKey] ?: 0) + 1
    }

    fun canEvaluateKnows(verseKey: String = currentVerse.key): Boolean =
        (errors[verseKey] ?: 0) == 0

    fun hiddenWordIndices(verseKey: String = currentVerse.key): Set<Int> {
        val verse = verses.first { it.key == verseKey }
        val level = hiddenLevel[verseKey] ?: return emptySet()
        val count = when (level) {
            1 -> verse.words.size / 3
            else -> (verse.words.size * 2) / 3
        }
        if (count <= 0) return emptySet()
        return verse.words.indices.shuffled(random).take(count).toSet()
    }

    fun listenDone() {
        check(step == SessionStep.LISTEN)
        hiddenLevel[currentVerse.key] = 1
        step = SessionStep.HIDDEN_WORDS
    }

    fun hiddenStageDone() {
        check(step == SessionStep.HIDDEN_WORDS)
        val level = hiddenLevel[currentVerse.key] ?: 1
        if (level == 1) {
            hiddenLevel[currentVerse.key] = 2
        } else {
            step = SessionStep.CHOOSE_NEXT
        }
    }

    fun chooseNextDone(correct: Boolean) {
        check(step == SessionStep.CHOOSE_NEXT)
        if (!correct) registerError()
        step = SessionStep.ORDER_WORDS
    }

    fun orderWordsDone(correct: Boolean) {
        check(step == SessionStep.ORDER_WORDS)
        if (!correct) registerError()
        step = SessionStep.RECITE
    }

    fun reciteDone() {
        check(step == SessionStep.RECITE || step == SessionStep.LISTEN)
        step = SessionStep.EVALUATE
    }

    fun evaluate(rating: ReviewRating, today: LocalDate): ReviewCard {
        check(step == SessionStep.EVALUATE)
        if (rating == ReviewRating.AGAIN) registerError()
        val card = ReviewCard(currentVerse.key, dueDate = today).rate(rating, today)
        val last = currentIndex == verses.lastIndex
        if (last) {
            step = SessionStep.DONE
        } else {
            currentIndex += 1
            hiddenLevel.remove(verses[currentIndex].key)
            step = SessionStep.RECITE
        }
        return card
    }
}

fun loopPassage(verses: List<SessionVerse>, startIndex: Int, count: Int): List<SessionVerse> =
    verses.drop(startIndex).take(count.coerceIn(1, 20))

fun nextVerseQuiz(verses: List<SessionVerse>, index: Int): SessionVerse? =
    verses.getOrNull(index + 1)
