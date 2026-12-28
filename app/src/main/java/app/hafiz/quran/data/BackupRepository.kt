package app.hafiz.quran.data

import android.content.Context
import app.hafiz.quran.domain.ActionType
import app.hafiz.quran.domain.AppLanguage
import app.hafiz.quran.domain.BackupData
import app.hafiz.quran.domain.Guide
import app.hafiz.quran.domain.Points
import app.hafiz.quran.domain.Profile
import app.hafiz.quran.domain.ReviewBox
import app.hafiz.quran.domain.ReviewCard
import app.hafiz.quran.domain.ThemeId
import app.hafiz.quran.domain.VerseProgress
import app.hafiz.quran.domain.mergeBackups
import java.time.LocalDate
import org.json.JSONArray
import org.json.JSONObject

class BackupRepository(context: Context) {
    private val db = AppDatabase.get(context.applicationContext)

    suspend fun exportData(): BackupData {
        val profiles = db.profileDao().profilesList()
        val progressByKey = mutableMapOf<String, VerseProgress>()
        db.progressDao().allDayRecords().forEach { record ->
            QuranRepository.parseRewarded(record.rewardedJson).forEach { (verseKey, type) ->
                val key = "${record.profileId}:$verseKey"
                val current = progressByKey[key] ?: VerseProgress(verseKey)
                progressByKey[key] = current.copy(
                    points = current.points + Points.valueOf(type),
                    learned = current.learned || type == ActionType.LEARN,
                    lastActionEpochDay = maxOf(current.lastActionEpochDay, record.dateEpochDay),
                )
            }
        }
        val reviews = db.progressDao().allReviews().associate { review ->
            "${review.profileId}:${review.verseKey}" to ReviewCard(
                verseKey = review.verseKey,
                box = ReviewBox.entries[review.boxOrdinal.coerceIn(0, ReviewBox.entries.lastIndex)],
                dueDate = LocalDate.ofEpochDay(review.dueEpochDay),
                revisions = review.revisions,
            )
        }
        return BackupData(
            profiles = profiles.map { it.toProfile() },
            verseProgress = progressByKey,
            reviews = reviews,
            updatedAtEpochDay = LocalDate.now().toEpochDay(),
        )
    }

    suspend fun exportJson(): String {
        val data = exportData()
        val root = JSONObject()
        root.put("updatedAtEpochDay", data.updatedAtEpochDay)
        root.put("profiles", JSONArray(data.profiles.map { profileJson(it) }))
        root.put("verseProgress", JSONObject(data.verseProgress.mapValues { (_, v) ->
            JSONObject()
                .put("verseKey", v.verseKey)
                .put("points", v.points)
                .put("learned", v.learned)
                .put("lastActionEpochDay", v.lastActionEpochDay)
        }))
        root.put("reviews", JSONObject(data.reviews.mapValues { (_, c) ->
            JSONObject()
                .put("verseKey", c.verseKey)
                .put("boxOrdinal", c.box.ordinal)
                .put("dueEpochDay", c.dueDate.toEpochDay())
                .put("revisions", c.revisions)
        }))
        return root.toString(2)
    }

    suspend fun importJson(json: String) {
        val remote = parseBackup(JSONObject(json))
        val merged = mergeBackups(exportData(), remote)

        merged.profiles.forEach { profile ->
            if (db.profileDao().profile(profile.id) == null) {
                db.profileDao().insert(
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
        }

        val byProfile = merged.verseProgress.entries.groupBy {
            it.key.substringBefore(":").toLong()
        }.mapValues { (_, entries) -> entries.map { it.value } }
        byProfile.forEach { (profileId, progresses) ->
            if (db.profileDao().profile(profileId) == null) return@forEach
            val existing = db.progressDao().progress(profileId) ?: ProfileProgressEntity(profileId)
            db.progressDao().upsertProgress(
                existing.copy(
                    totalPoints = progresses.sumOf { it.points },
                    versesLearnedJson = QuranRepository.serializeStringSet(
                        progresses.filter { it.learned }.map { it.verseKey },
                    ),
                ),
            )
        }

        merged.reviews.forEach { (key, card) ->
            val profileId = key.substringBefore(":").toLong()
            if (db.profileDao().profile(profileId) == null) return@forEach
            db.progressDao().upsertReview(
                ReviewEntity(
                    profileId = profileId,
                    verseKey = card.verseKey,
                    boxOrdinal = card.box.ordinal,
                    dueEpochDay = card.dueDate.toEpochDay(),
                    revisions = card.revisions,
                ),
            )
        }
    }

    private fun parseBackup(root: JSONObject): BackupData {
        val profiles = (0 until root.getJSONArray("profiles").length()).map { i ->
            val o = root.getJSONArray("profiles").getJSONObject(i)
            Profile(
                id = o.getLong("id"),
                firstName = o.getString("firstName"),
                guide = Guide.valueOf(o.getString("guide")),
                language = AppLanguage.valueOf(o.getString("language")),
                theme = ThemeId.valueOf(o.getString("theme")),
                pinHash = if (o.isNull("pinHash")) null else o.getString("pinHash"),
                pinSalt = if (o.isNull("pinSalt")) null else o.getString("pinSalt"),
                createdAtEpochDay = o.getLong("createdAtEpochDay"),
            )
        }
        val progress = mutableMapOf<String, VerseProgress>()
        val progressJson = root.optJSONObject("verseProgress")
        progressJson?.let { obj ->
            obj.keys().forEach { key ->
                val o = obj.getJSONObject(key)
                progress[key] = VerseProgress(
                    verseKey = o.getString("verseKey"),
                    points = o.getInt("points"),
                    learned = o.getBoolean("learned"),
                    lastActionEpochDay = o.getLong("lastActionEpochDay"),
                )
            }
        }
        val reviews = mutableMapOf<String, ReviewCard>()
        val reviewsJson = root.optJSONObject("reviews")
        reviewsJson?.let { obj ->
            obj.keys().forEach { key ->
                val o = obj.getJSONObject(key)
                reviews[key] = ReviewCard(
                    verseKey = o.getString("verseKey"),
                    box = ReviewBox.entries[o.getInt("boxOrdinal").coerceIn(0, ReviewBox.entries.lastIndex)],
                    dueDate = LocalDate.ofEpochDay(o.getLong("dueEpochDay")),
                    revisions = o.getInt("revisions"),
                )
            }
        }
        return BackupData(
            profiles = profiles,
            verseProgress = progress,
            reviews = reviews,
            updatedAtEpochDay = root.optLong("updatedAtEpochDay", 0),
        )
    }

    private fun profileJson(p: Profile) = JSONObject()
        .put("id", p.id)
        .put("firstName", p.firstName)
        .put("guide", p.guide.name)
        .put("language", p.language.name)
        .put("theme", p.theme.name)
        .put("pinHash", p.pinHash ?: JSONObject.NULL)
        .put("pinSalt", p.pinSalt ?: JSONObject.NULL)
        .put("createdAtEpochDay", p.createdAtEpochDay)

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
}
