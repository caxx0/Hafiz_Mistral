package app.hafiz.quran.domain

import java.time.LocalDate

enum class ReviewBox(val intervalDays: Int) {
    B0(0), B1(1), B2(3), B3(7), B4(14), B5(30);

    fun next(): ReviewBox = entries[(ordinal + 1).coerceAtMost(entries.size - 1)]

    fun previous(): ReviewBox = entries[(ordinal - 1).coerceAtLeast(0)]
}

enum class ReviewRating { AGAIN, HESITANT, KNOWS }

data class ReviewCard(
    val verseKey: String,
    val box: ReviewBox = ReviewBox.B0,
    val dueDate: LocalDate,
    val revisions: Int = 0,
) {
    fun rate(rating: ReviewRating, today: LocalDate): ReviewCard = when (rating) {
        ReviewRating.AGAIN -> copy(
            box = ReviewBox.B0,
            dueDate = today,
            revisions = revisions + 1,
        )
        ReviewRating.HESITANT -> copy(
            box = box.previous(),
            dueDate = today.plusDays(1),
            revisions = revisions + 1,
        )
        ReviewRating.KNOWS -> {
            val next = box.next()
            copy(
                box = next,
                dueDate = today.plusDays(next.intervalDays.toLong()),
                revisions = revisions + 1,
            )
        }
    }
}

fun dueCards(cards: List<ReviewCard>, today: LocalDate): List<ReviewCard> =
    cards.filter { !it.dueDate.isAfter(today) }
