package app.hafiz.quran.domain

import java.time.LocalDate
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemorizationTest {

    private val today: LocalDate = LocalDate.of(2026, 1, 15)

    private fun verses(count: Int = 3, words: Int = 9): List<SessionVerse> =
        (1..count).map { s ->
            SessionVerse(
                key = "%03d001".format(s),
                arabic = "verset $s",
                words = (1..words).map { "mot$s-$it" },
            )
        }

    @Test
    fun `une seance accepte de 1 a 20 versets`() {
        try {
            MemorizationSession(emptyList())
            error("expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
        }
        try {
            MemorizationSession(verses(21))
            error("expected IllegalArgumentException")
        } catch (expected: IllegalArgumentException) {
        }
    }

    @Test
    fun `les etapes suivent le cahier des charges`() {
        val session = MemorizationSession(verses(1), Random(1))
        assertEquals(SessionStep.LISTEN, session.step)
        session.listenDone()
        assertEquals(SessionStep.HIDDEN_WORDS, session.step)
        session.hiddenStageDone()
        assertEquals(SessionStep.HIDDEN_WORDS, session.step)
        assertEquals(2, session.hiddenLevel["001001"])
        session.hiddenStageDone()
        assertEquals(SessionStep.CHOOSE_NEXT, session.step)
        session.chooseNextDone(correct = true)
        assertEquals(SessionStep.ORDER_WORDS, session.step)
        session.orderWordsDone(correct = true)
        assertEquals(SessionStep.RECITE, session.step)
        session.reciteDone()
        assertEquals(SessionStep.EVALUATE, session.step)
    }

    @Test
    fun `les mots caches passent dun tiers a deux tiers`() {
        val session = MemorizationSession(verses(1, words = 9), Random(42))
        session.listenDone()
        assertEquals(3, session.hiddenWordIndices().size)
        session.hiddenStageDone()
        assertEquals(6, session.hiddenWordIndices().size)
    }

    @Test
    fun `apres une erreur je sais disparait de lautoevaluation`() {
        val session = MemorizationSession(verses(1), Random(1))
        assertTrue(session.canEvaluateKnows())
        session.listenDone()
        session.hiddenStageDone()
        session.hiddenStageDone()
        session.chooseNextDone(correct = false)
        assertFalse(session.canEvaluateKnows())
        assertEquals(1, session.errors["001001"])
    }

    @Test
    fun `apres chaque nouveau verset on recite depuis le premier`() {
        val session = MemorizationSession(verses(3), Random(1))
        session.listenDone()
        session.hiddenStageDone()
        session.hiddenStageDone()
        session.chooseNextDone(true)
        session.orderWordsDone(true)
        session.reciteDone()
        val card = session.evaluate(ReviewRating.KNOWS, today)
        assertEquals("001001", card.verseKey)
        assertEquals(1, session.currentIndex)
        assertEquals(SessionStep.RECITE, session.step)
    }

    @Test
    fun `la seance se termine apres le dernier verset`() {
        val session = MemorizationSession(verses(1), Random(1))
        session.listenDone()
        session.hiddenStageDone()
        session.hiddenStageDone()
        session.chooseNextDone(true)
        session.orderWordsDone(true)
        session.reciteDone()
        session.evaluate(ReviewRating.HESITANT, today)
        assertEquals(SessionStep.DONE, session.step)
    }

    @Test
    fun `le passage en boucle est limite a vingt versets`() {
        val all = verses(30)
        assertEquals(20, loopPassage(all, 0, 25).size)
        assertEquals(5, loopPassage(all, 10, 5).size)
        assertEquals("011001", loopPassage(all, 10, 5).first().key)
    }

    @Test
    fun `lexercice a loreille propose le verset suivant`() {
        val all = verses(3)
        assertEquals("002001", nextVerseQuiz(all, 0)?.key)
        assertEquals(null, nextVerseQuiz(all, 2))
    }
}
