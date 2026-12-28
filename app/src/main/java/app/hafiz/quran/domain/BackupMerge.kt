package app.hafiz.quran.domain

import java.time.LocalDate

data class VerseProgress(
    val verseKey: String,
    val points: Int = 0,
    val learned: Boolean = false,
    val lastActionEpochDay: Long = 0,
)

data class BackupData(
    val profiles: List<Profile> = emptyList(),
    val verseProgress: Map<String, VerseProgress> = emptyMap(),
    val reviews: Map<String, ReviewCard> = emptyMap(),
    val updatedAtEpochDay: Long = 0,
)

private fun mergeReview(a: ReviewCard, b: ReviewCard): ReviewCard {
    val winner = when {
        a.box.ordinal != b.box.ordinal -> if (a.box.ordinal > b.box.ordinal) a else b
        a.dueDate != b.dueDate -> if (a.dueDate.isAfter(b.dueDate)) a else b
        else -> a
    }
    return winner.copy(revisions = maxOf(a.revisions, b.revisions))
}

fun mergeBackups(local: BackupData, remote: BackupData): BackupData {
    val profiles = (local.profiles + remote.profiles).distinctBy { it.id }

    val progressKeys = local.verseProgress.keys + remote.verseProgress.keys
    val progress = progressKeys.associateWith { key ->
        val l = local.verseProgress[key]
        val r = remote.verseProgress[key]
        when {
            l == null -> r!!
            r == null -> l
            else -> VerseProgress(
                verseKey = l.verseKey,
                points = maxOf(l.points, r.points),
                learned = l.learned || r.learned,
                lastActionEpochDay = maxOf(l.lastActionEpochDay, r.lastActionEpochDay),
            )
        }
    }

    val reviewKeys = local.reviews.keys + remote.reviews.keys
    val reviews = reviewKeys.associateWith { key ->
        val l = local.reviews[key]
        val r = remote.reviews[key]
        when {
            l == null -> r!!
            r == null -> l
            else -> mergeReview(l, r)
        }
    }

    return BackupData(
        profiles = profiles,
        verseProgress = progress,
        reviews = reviews,
        updatedAtEpochDay = maxOf(local.updatedAtEpochDay, remote.updatedAtEpochDay),
    )
}

fun todayEpochDay(): Long = LocalDate.now().toEpochDay()
