package app.hafiz.quran.data

import android.content.Context
import app.hafiz.quran.domain.ActionType
import app.hafiz.quran.domain.AppLanguage
import app.hafiz.quran.domain.DailyGoal
import app.hafiz.quran.domain.DayRecord
import app.hafiz.quran.domain.Guide
import app.hafiz.quran.domain.Pin
import app.hafiz.quran.domain.Points
import app.hafiz.quran.domain.Profile
import app.hafiz.quran.domain.ReviewCard
import app.hafiz.quran.domain.ReviewBox
import app.hafiz.quran.domain.ReviewRating
import app.hafiz.quran.domain.StreakState
import app.hafiz.quran.domain.Streaks
import app.hafiz.quran.domain.Stats
import app.hafiz.quran.domain.Surah
import app.hafiz.quran.domain.ThemeId
import app.hafiz.quran.domain.VerseText
import app.hafiz.quran.domain.badgesEarned
import app.hafiz.quran.domain.newPinSalt
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

class QuranRepository(context: Context) {
    private val appContext = context.applicationContext
    private val db = AppDatabase.get(appContext)

    suspend fun ensureDataLoaded() = QuranAssetLoader.load(appContext, db)

    suspend fun surahs(): List<Surah> = db.surahDao().allSurahs().map {
        Surah(it.id, it.name, it.nameAr, it.nameFr, it.versesCount, it.revelation)
    }

    suspend fun surahVerses(surahId: Int): List<VerseText> =
        db.verseDao().versesOfSurah(surahId).map { it.toVerseText() }

    suspend fun versesInJuz(juz: Int): List<VerseText> {
        val start = db.juzDao().start(juz) ?: return emptyList()
        val next = db.juzDao().start(juz + 1)
        val to = (next?.globalIndex ?: 6236) - 1
        return db.verseDao().versesBetween(start.globalIndex, to).map { it.toVerseText() }
    }

    suspend fun verse(surah: Int, number: Int): VerseText? =
        db.verseDao().verse(surah, number)?.toVerseText()

    val profiles: Flow<List<Profile>> = db.profileDao().allProfiles().map { entities ->
        entities.map { it.toProfile() }
    }

    suspend fun profile(id: Long): Profile? = db.profileDao().profile(id)?.toProfile()

    suspend fun createProfile(
        firstName: String,
        guide: Guide,
        language: AppLanguage,
        theme: ThemeId,
        pin: String?,
    ): Long {
        val salt = pin?.let { newPinSalt() }
        val hash = pin?.let { Pin.hash(it, salt!!) }
        return db.profileDao().insert(
            ProfileEntity(
                firstName = firstName,
                guide = guide.name,
                language = language.name,
                theme = theme.name,
                pinHash = hash,
                pinSalt = salt,
                createdAtEpochDay = LocalDate.now().toEpochDay(),
            ),
        )
    }

    suspend fun updateProfile(profile: Profile) {
        db.profileDao().update(
            ProfileEntity(
                id = profile.id,
                firstName = profile.firstName,
                guide = profile.guide.name,
                language = profile.language.name,
                theme = profile.theme.name,
                pinHash = profile.pinHash,
                pinSalt = profile.pinSalt,
                createdAtEpochDay = profile.createdAtEpochDay,
            ),
        )
    }

    suspend fun deleteProfile(id: Long) {
        db.progressDao().deleteDayRecords(id)
        db.progressDao().deleteReviews(id)
        db.progressDao().deleteProgress(id)
        db.bookmarkDao().deleteForProfile(id)
        db.profileDao().delete(id)
    }

    suspend fun bookmarks(profileId: Long): List<String> =
        db.bookmarkDao().bookmarks(profileId).map { it.verseKey }

    suspend fun toggleBookmark(profileId: Long, verseKey: String) {
        if (db.bookmarkDao().bookmark(profileId, verseKey) == null) {
            db.bookmarkDao().upsert(
                BookmarkEntity(profileId, verseKey, LocalDate.now().toEpochDay()),
            )
        } else {
            db.bookmarkDao().delete(profileId, verseKey)
        }
    }

    suspend fun recordAction(
        profileId: Long,
        verseKey: String,
        type: ActionType,
        today: LocalDate = LocalDate.now(),
    ): Int {
        val dayKey = today.toEpochDay()
        val existing = db.progressDao().dayRecord(profileId, dayKey)
        val record = DayRecord(today, existing?.let { parseRewarded(it.rewardedJson) } ?: emptySet())
        val updated = record.reward(verseKey, type)
        if (updated == record) return dailyPoints(profileId, today)
        db.progressDao().upsertDayRecord(
            DayRecordEntity(profileId, dayKey, serializeRewarded(updated.rewarded)),
        )

        val profile = db.profileDao().profile(profileId)
        val progress = db.progressDao().progress(profileId) ?: ProfileProgressEntity(profileId)
        val totalPoints = progress.totalPoints + Points.valueOf(type)
        val versesLearned = parseStringSet(progress.versesLearnedJson).toMutableSet()
        val surahsCompleted = parseStringSet(progress.surahsCompletedJson).map { it.toInt() }.toMutableSet()
        if (type == ActionType.LEARN) {
            versesLearned += verseKey
            val surah = verseKey.substring(0, 3).toInt()
            val keysOfSurah = db.verseDao().versesOfSurah(surah)
                .map { "%03d%03d".format(it.surah, it.number) }
            if (keysOfSurah.isNotEmpty() && keysOfSurah.all { it in versesLearned }) {
                surahsCompleted += surah
            }
        }
        val goal = DailyGoal.entries[progress.dailyGoalOrdinal.coerceIn(0, DailyGoal.entries.lastIndex)]
        val previousStreak = StreakState(
            streak = progress.currentStreak,
            lastRecordedDay = progress.lastRecordedEpochDay?.let { LocalDate.ofEpochDay(it) },
            jokersUsed = progress.jokersUsed,
        )
        val startDate = profile?.createdAtEpochDay?.let { LocalDate.ofEpochDay(it) } ?: today
        val streak = Streaks.advance(previousStreak, today, startDate, updated.points >= goal.points)

        db.progressDao().upsertProgress(
            progress.copy(
                totalPoints = totalPoints,
                currentStreak = streak.streak,
                bestStreak = maxOf(progress.bestStreak, streak.streak),
                jokersUsed = streak.jokersUsed,
                lastRecordedEpochDay = streak.lastRecordedDay?.toEpochDay(),
                versesLearnedJson = serializeStringSet(versesLearned),
                surahsCompletedJson = serializeStringSet(surahsCompleted.map { it.toString() }),
            ),
        )
        return updated.points
    }

    suspend fun challengeProgress(profileId: Long, date: LocalDate = LocalDate.now()): app.hafiz.quran.domain.ChallengeProgress {
        val record = db.progressDao().dayRecord(profileId, date.toEpochDay()) ?: return app.hafiz.quran.domain.ChallengeProgress(0, 0, 0)
        val rewarded = parseRewarded(record.rewardedJson)
        fun count(type: ActionType) = rewarded.count { it.second == type && it.first != "COFFRE" }
        return app.hafiz.quran.domain.ChallengeProgress(
            read = count(ActionType.READ_OR_LISTEN),
            learn = count(ActionType.LEARN),
            review = count(ActionType.REVIEW),
        )
    }

    suspend fun chestClaimed(profileId: Long, date: LocalDate = LocalDate.now()): Boolean {
        val record = db.progressDao().dayRecord(profileId, date.toEpochDay()) ?: return false
        return parseRewarded(record.rewardedJson).contains("COFFRE" to ActionType.CHEST)
    }

    suspend fun claimChest(profileId: Long, date: LocalDate = LocalDate.now()): Boolean {
        if (chestClaimed(profileId, date)) return false
        if (!challengeProgress(profileId, date).allDone) return false
        recordAction(profileId, "COFFRE", ActionType.CHEST, date)
        return true
    }

    suspend fun dailyPoints(profileId: Long, date: LocalDate): Int {
        val record = db.progressDao().dayRecord(profileId, date.toEpochDay()) ?: return 0
        return parseRewarded(record.rewardedJson).sumOf { Points.valueOf(it.second) }
    }

    suspend fun weekPoints(profileId: Long, from: LocalDate, to: LocalDate): Int =
        db.progressDao().dayRecords(profileId, from.toEpochDay(), to.toEpochDay())
            .sumOf { parseRewarded(it.rewardedJson).sumOf { r -> Points.valueOf(r.second) } }

    suspend fun stats(profileId: Long): Pair<Stats, Int> {
        val progress = db.progressDao().progress(profileId) ?: ProfileProgressEntity(profileId)
        val stats = Stats(
            totalPoints = progress.totalPoints,
            versesLearned = parseStringSet(progress.versesLearnedJson),
            surahsCompleted = parseStringSet(progress.surahsCompletedJson).map { it.toInt() }.toSet(),
            bestStreak = progress.bestStreak,
        )
        return stats to progress.currentStreak
    }

    suspend fun earnedBadges(profileId: Long): Set<app.hafiz.quran.domain.Badge> {
        val (stats, streak) = stats(profileId)
        return badgesEarned(stats, streak)
    }

    suspend fun setDailyGoal(profileId: Long, goal: DailyGoal) {
        val progress = db.progressDao().progress(profileId) ?: ProfileProgressEntity(profileId)
        db.progressDao().upsertProgress(progress.copy(dailyGoalOrdinal = goal.ordinal))
    }

    suspend fun dueReviews(profileId: Long, today: LocalDate = LocalDate.now()): List<ReviewCard> =
        db.progressDao().dueReviews(profileId, today.toEpochDay()).map { it.toReviewCard() }

    suspend fun rateReview(
        profileId: Long,
        card: ReviewCard,
        rating: ReviewRating,
        today: LocalDate = LocalDate.now(),
    ) {
        val rated = card.rate(rating, today)
        db.progressDao().upsertReview(
            ReviewEntity(
                profileId = profileId,
                verseKey = rated.verseKey,
                boxOrdinal = rated.box.ordinal,
                dueEpochDay = rated.dueDate.toEpochDay(),
                revisions = rated.revisions,
            ),
        )
        recordAction(profileId, rated.verseKey, ActionType.REVIEW, today)
    }

    private fun VerseEntity.toVerseText() = VerseText(
        surah = surah,
        number = number,
        arabic = arabic,
        transliteration = transliteration,
        translations = mapOf(
            AppLanguage.FR to translationFr,
            AppLanguage.EN to translationEn,
            AppLanguage.TR to translationTr,
        ),
        juz = juz,
    )

    private fun ProfileEntity.toProfile() = Profile(
        id = id,
        firstName = firstName,
        guide = Guide.valueOf(guide),
        language = AppLanguage.valueOf(language),
        theme = ThemeId.valueOf(theme),
        pinHash = pinHash,
        pinSalt = pinSalt,
        createdAtEpochDay = createdAtEpochDay,
    )

    private fun ReviewEntity.toReviewCard() = ReviewCard(
        verseKey = verseKey,
        box = ReviewBox.entries[boxOrdinal.coerceIn(0, ReviewBox.entries.lastIndex)],
        dueDate = LocalDate.ofEpochDay(dueEpochDay),
        revisions = revisions,
    )

    companion object {
        fun parseRewarded(json: String): Set<Pair<String, ActionType>> {
            if (json.isBlank()) return emptySet()
            val array = JSONArray(json)
            return (0 until array.length()).map { i ->
                val pair = array.getJSONArray(i)
                pair.getString(0) to ActionType.valueOf(pair.getString(1))
            }.toSet()
        }

        fun serializeRewarded(rewarded: Set<Pair<String, ActionType>>): String {
            val array = JSONArray()
            rewarded.forEach { (key, type) ->
                array.put(JSONArray().put(key).put(type.name))
            }
            return array.toString()
        }

        fun parseStringSet(json: String): Set<String> {
            if (json.isBlank()) return emptySet()
            val array = JSONArray(json)
            return (0 until array.length()).map { array.getString(it) }.toSet()
        }

        fun serializeStringSet(values: Collection<String>): String {
            val array = JSONArray()
            values.forEach { array.put(it) }
            return array.toString()
        }
    }
}
