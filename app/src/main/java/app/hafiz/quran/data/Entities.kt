package app.hafiz.quran.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val nameAr: String,
    val nameFr: String,
    val versesCount: Int,
    val revelation: String,
)

@Entity(tableName = "verses", primaryKeys = ["surah", "number"])
data class VerseEntity(
    val surah: Int,
    val number: Int,
    val globalIndex: Int,
    val arabic: String,
    val transliteration: String,
    val translationFr: String,
    val translationEn: String,
    val translationTr: String,
    val juz: Int,
)

@Entity(tableName = "juz_starts")
data class JuzStartEntity(
    @PrimaryKey val juz: Int,
    val globalIndex: Int,
    val surah: Int,
    val number: Int,
)

@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val firstName: String,
    val guide: String,
    val language: String,
    val theme: String,
    val pinHash: String?,
    val pinSalt: String?,
    val createdAtEpochDay: Long,
)

@Entity(tableName = "day_records", primaryKeys = ["profileId", "dateEpochDay"])
data class DayRecordEntity(
    val profileId: Long,
    val dateEpochDay: Long,
    val rewardedJson: String,
)

@Entity(tableName = "profile_progress")
data class ProfileProgressEntity(
    @PrimaryKey val profileId: Long,
    val totalPoints: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val jokersUsed: Int = 0,
    val lastRecordedEpochDay: Long? = null,
    val dailyGoalOrdinal: Int = 1,
    val versesLearnedJson: String = "[]",
    val surahsCompletedJson: String = "[]",
)

@Entity(tableName = "bookmarks", primaryKeys = ["profileId", "verseKey"])
data class BookmarkEntity(
    val profileId: Long,
    val verseKey: String,
    val createdEpochDay: Long,
)

@Entity(tableName = "reviews", primaryKeys = ["profileId", "verseKey"])
data class ReviewEntity(
    val profileId: Long,
    val verseKey: String,
    val boxOrdinal: Int,
    val dueEpochDay: Long,
    val revisions: Int,
)
