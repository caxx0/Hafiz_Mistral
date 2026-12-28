package app.hafiz.quran.domain

enum class Guide { GIRL, BOY }

enum class AppLanguage(val tag: String) {
    FR("fr"), EN("en"), AR("ar"), TR("tr")
}

enum class ThemeId {
    SYSTEM, LIGHT, DARK, PINK, PURPLE, SKY, BEIGE, WHITE, BLACK, NIGHT
}

data class Surah(
    val id: Int,
    val name: String,
    val nameAr: String,
    val nameFr: String,
    val versesCount: Int,
    val revelation: String,
)

data class VerseText(
    val surah: Int,
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val translations: Map<AppLanguage, String>,
    val juz: Int,
) {
    val key: String
        get() = "%03d%03d".format(surah, number)
}

data class Profile(
    val id: Long = 0,
    val firstName: String,
    val guide: Guide = Guide.GIRL,
    val language: AppLanguage = AppLanguage.FR,
    val theme: ThemeId = ThemeId.SYSTEM,
    val pinHash: String? = null,
    val pinSalt: String? = null,
    val createdAtEpochDay: Long,
)

fun isValidPin(pin: String?): Boolean =
    pin != null && pin.length == 4 && pin.all { it in '0'..'9' }
