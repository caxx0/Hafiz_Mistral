package app.hafiz.quran.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LeitnerTest {

    private val today: LocalDate = LocalDate.of(2026, 1, 15)

    @Test
    fun `les boites sont 0 1 3 7 14 30 jours`() {
        assertEquals(
            listOf(0, 1, 3, 7, 14, 30),
            ReviewBox.entries.map { it.intervalDays },
        )
    }

    @Test
    fun `je sais fait monter dune boos et fixe la date dintervalle`() {
        val card = ReviewCard("002001", box = ReviewBox.B1, dueDate = today)
        val rated = card.rate(ReviewRating.KNOWS, today)
        assertEquals(ReviewBox.B2, rated.box)
        assertEquals(today.plusDays(3), rated.dueDate)
        assertEquals(1, rated.revisions)
    }

    @Test
    fun `je sais depuis la derniere boos la conserve a 30 jours`() {
        val card = ReviewCard("002001", box = ReviewBox.B5, dueDate = today)
        val rated = card.rate(ReviewRating.KNOWS, today)
        assertEquals(ReviewBox.B5, rated.box)
        assertEquals(today.plusDays(30), rated.dueDate)
    }

    @Test
    fun `a revoir renvoie en boos zero pour le jour meme`() {
        val card = ReviewCard("002001", box = ReviewBox.B3, dueDate = today.plusDays(7))
        val rated = card.rate(ReviewRating.AGAIN, today)
        assertEquals(ReviewBox.B0, rated.box)
        assertEquals(today, rated.dueDate)
    }

    @Test
    fun `hesitant fait reculer dune boos pour le lendemain`() {
        val card = ReviewCard("002001", box = ReviewBox.B2, dueDate = today.plusDays(3))
        val rated = card.rate(ReviewRating.HESITANT, today)
        assertEquals(ReviewBox.B1, rated.box)
        assertEquals(today.plusDays(1), rated.dueDate)
    }

    @Test
    fun `seules les cartes dues sont selectionnees`() {
        val cards = listOf(
            ReviewCard("1", dueDate = today),
            ReviewCard("2", dueDate = today.plusDays(1)),
            ReviewCard("3", dueDate = today.minusDays(1)),
        )
        assertEquals(setOf("1", "3"), dueCards(cards, today).map { it.verseKey }.toSet())
        assertTrue(dueCards(cards, today.minusDays(2)).isEmpty())
    }
}
