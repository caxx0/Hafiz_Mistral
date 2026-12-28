package app.hafiz.quran.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SurahDao {
    @Query("SELECT * FROM surahs ORDER BY id")
    suspend fun allSurahs(): List<SurahEntity>

    @Query("SELECT * FROM surahs WHERE id = :id")
    suspend fun surah(id: Int): SurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<SurahEntity>)

    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun count(): Int
}

@Dao
interface VerseDao {
    @Query("SELECT * FROM verses WHERE surah = :surah ORDER BY number")
    suspend fun versesOfSurah(surah: Int): List<VerseEntity>

    @Query("SELECT * FROM verses WHERE globalIndex BETWEEN :from AND :to ORDER BY globalIndex")
    suspend fun versesBetween(from: Int, to: Int): List<VerseEntity>

    @Query("SELECT * FROM verses WHERE surah = :surah AND number = :number")
    suspend fun verse(surah: Int, number: Int): VerseEntity?

    @Query("SELECT * FROM verses WHERE globalIndex = :index")
    suspend fun verseByIndex(index: Int): VerseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<VerseEntity>)

    @Query("SELECT COUNT(*) FROM verses")
    suspend fun count(): Int
}

@Dao
interface JuzDao {
    @Query("SELECT * FROM juz_starts ORDER BY juz")
    suspend fun allStarts(): List<JuzStartEntity>

    @Query("SELECT * FROM juz_starts WHERE juz = :juz")
    suspend fun start(juz: Int): JuzStartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<JuzStartEntity>)
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY id")
    fun allProfiles(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles ORDER BY id")
    suspend fun profilesList(): List<ProfileEntity>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun profile(id: Long): ProfileEntity?

    @Query("SELECT COUNT(*) FROM profiles")
    suspend fun count(): Int

    @Insert
    suspend fun insert(profile: ProfileEntity): Long

    @Update
    suspend fun update(profile: ProfileEntity)

    @Query("DELETE FROM profiles WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks WHERE profileId = :profileId ORDER BY createdEpochDay DESC")
    suspend fun bookmarks(profileId: Long): List<BookmarkEntity>

    @Query("SELECT * FROM bookmarks WHERE profileId = :profileId AND verseKey = :verseKey")
    suspend fun bookmark(profileId: Long, verseKey: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE profileId = :profileId AND verseKey = :verseKey")
    suspend fun delete(profileId: Long, verseKey: String)

    @Query("DELETE FROM bookmarks WHERE profileId = :profileId")
    suspend fun deleteForProfile(profileId: Long)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM day_records WHERE profileId = :profileId AND dateEpochDay = :day")
    suspend fun dayRecord(profileId: Long, day: Long): DayRecordEntity?

    @Query("SELECT * FROM day_records WHERE profileId = :profileId AND dateEpochDay BETWEEN :from AND :to")
    suspend fun dayRecords(profileId: Long, from: Long, to: Long): List<DayRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDayRecord(record: DayRecordEntity)

    @Query("SELECT * FROM profile_progress WHERE profileId = :profileId")
    suspend fun progress(profileId: Long): ProfileProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: ProfileProgressEntity)

    @Query("SELECT * FROM reviews WHERE profileId = :profileId AND dueEpochDay <= :today ORDER BY dueEpochDay")
    suspend fun dueReviews(profileId: Long, today: Long): List<ReviewEntity>

    @Query("SELECT * FROM reviews WHERE profileId = :profileId")
    suspend fun allReviews(profileId: Long): List<ReviewEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReview(review: ReviewEntity)

    @Query("SELECT * FROM day_records")
    suspend fun allDayRecords(): List<DayRecordEntity>

    @Query("SELECT * FROM profile_progress")
    suspend fun allProgress(): List<ProfileProgressEntity>

    @Query("SELECT * FROM reviews")
    suspend fun allReviews(): List<ReviewEntity>

    @Query("DELETE FROM day_records WHERE profileId = :profileId")
    suspend fun deleteDayRecords(profileId: Long)

    @Query("DELETE FROM reviews WHERE profileId = :profileId")
    suspend fun deleteReviews(profileId: Long)

    @Query("DELETE FROM profile_progress WHERE profileId = :profileId")
    suspend fun deleteProgress(profileId: Long)
}
