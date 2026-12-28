package app.hafiz.quran.data

import android.content.Context
import androidx.room.withTransaction
import org.json.JSONArray
import org.json.JSONObject

object QuranAssetLoader {

    private fun readAsset(context: Context, name: String): String =
        context.assets.open("quran/$name").bufferedReader().use { it.readText() }

    suspend fun load(context: Context, db: AppDatabase) {
        if (db.surahDao().count() > 0 && db.verseDao().count() == 6236) return

        val meta = JSONObject(readAsset(context, "surahs.json"))
        val surahsJson = meta.getJSONArray("surahs")
        val juzStarts = meta.getJSONArray("juzStarts")

        val ar = JSONArray(readAsset(context, "ar.json"))
        val fr = JSONArray(readAsset(context, "fr.json"))
        val en = JSONArray(readAsset(context, "en.json"))
        val tr = JSONArray(readAsset(context, "tr.json"))
        val translit = JSONArray(readAsset(context, "translit.json"))
        val juzFlat = JSONArray(readAsset(context, "juz.json"))

        val surahEntities = mutableListOf<SurahEntity>()
        val verseEntities = mutableListOf<VerseEntity>()
        var globalIndex = 0

        for (s in 0 until surahsJson.length()) {
            val obj = surahsJson.getJSONObject(s)
            val surahId = obj.getInt("id")
            surahEntities += SurahEntity(
                id = surahId,
                name = obj.getString("name"),
                nameAr = obj.getString("nameAr"),
                nameFr = obj.getString("nameFr"),
                versesCount = obj.getInt("verses"),
                revelation = obj.getString("revelation"),
            )
            val versesAr = ar.getJSONArray(s)
            val versesFr = fr.getJSONArray(s)
            val versesEn = en.getJSONArray(s)
            val versesTr = tr.getJSONArray(s)
            val versesTranslit = translit.getJSONArray(s)
            for (v in 0 until obj.getInt("verses")) {
                globalIndex += 1
                verseEntities += VerseEntity(
                    surah = surahId,
                    number = v + 1,
                    globalIndex = globalIndex,
                    arabic = versesAr.getString(v),
                    transliteration = versesTranslit.getString(v),
                    translationFr = versesFr.getString(v),
                    translationEn = versesEn.getString(v),
                    translationTr = versesTr.getString(v),
                    juz = juzFlat.getInt(globalIndex - 1),
                )
            }
        }

        require(verseEntities.size == 6236) { "6236 versets attendus, ${verseEntities.size} lus" }

        val starts = mutableListOf<JuzStartEntity>()
        for (j in 0 until juzStarts.length()) {
            val key = juzStarts.getString(j) // ex. "2:142"
            val parts = key.split(":")
            val surah = parts[0].toInt()
            val number = parts[1].toInt()
            val startVerse = verseEntities.first { it.surah == surah && it.number == number }
            starts += JuzStartEntity(juz = j + 1, globalIndex = startVerse.globalIndex, surah = surah, number = number)
        }

        db.withTransaction {
            db.surahDao().insertAll(surahEntities)
            verseEntities.chunked(500).forEach { db.verseDao().insertAll(it) }
            db.juzDao().insertAll(starts)
        }
    }
}
