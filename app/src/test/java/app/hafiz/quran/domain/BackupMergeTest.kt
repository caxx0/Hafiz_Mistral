package app.hafiz.quran.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupMergeTest {

    private fun profile(id: Long, name: String) = Profile(
        id = id,
        firstName = name,
        createdAtEpochDay = 100,
    )

    @Test
    fun `la fusion reunis les profils sans perte`() {
        val local = BackupData(profiles = listOf(profile(1, "Ali")))
        val remote = BackupData(profiles = listOf(profile(2, "Sara")))
        val merged = mergeBackups(local, remote)
        assertEquals(setOf(1L, 2L), merged.profiles.map { it.id }.toSet())
    }

    @Test
    fun `la progression fusionne par maximum sans rien effacer`() {
        val local = BackupData(
            verseProgress = mapOf(
                "1:002001" to VerseProgress("002001", points = 3, learned = false, lastActionEpochDay = 10),
                "1:002002" to VerseProgress("002002", points = 1),
            ),
        )
        val remote = BackupData(
            verseProgress = mapOf(
                "1:002001" to VerseProgress("002001", points = 7, learned = true, lastActionEpochDay = 12),
                "1:002003" to VerseProgress("002003", points = 5),
            ),
        )
        val merged = mergeBackups(local, remote)
        assertEquals(3, merged.verseProgress.size)
        val v1 = merged.verseProgress.getValue("1:002001")
        assertEquals(7, v1.points)
        assertTrue(v1.learned)
        assertEquals(12, v1.lastActionEpochDay)
        assertEquals(1, merged.verseProgress.getValue("1:002002").points)
        assertEquals(5, merged.verseProgress.getValue("1:002003").points)
    }

    @Test
    fun `les cartes de revision gardent la meilleure boite et la date la plus lointaine`() {
        val today = LocalDate.of(2026, 1, 15)
        val local = BackupData(
            reviews = mapOf(
                "1:002001" to ReviewCard("002001", box = ReviewBox.B1, dueDate = today.plusDays(1), revisions = 2),
            ),
        )
        val remote = BackupData(
            reviews = mapOf(
                "1:002001" to ReviewCard("002001", box = ReviewBox.B3, dueDate = today.plusDays(7), revisions = 4),
            ),
        )
        val merged = mergeBackups(local, remote)
        val card = merged.reviews.getValue("1:002001")
        assertEquals(ReviewBox.B3, card.box)
        assertEquals(today.plusDays(7), card.dueDate)
        assertEquals(4, card.revisions)
    }

    @Test
    fun `la date de mise a jour est la plus recente`() {
        val merged = mergeBackups(
            BackupData(updatedAtEpochDay = 100),
            BackupData(updatedAtEpochDay = 140),
        )
        assertEquals(140, merged.updatedAtEpochDay)
    }
}
