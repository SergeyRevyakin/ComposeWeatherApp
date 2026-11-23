package ru.serg.model.enums

import ru.serg.strings.R.string

enum class Language(
    val code: String,
    val displayName: Int
) {
    SYSTEM("system", string.language_system),
    ENGLISH("en", string.language_english),
    SPANISH("es", string.language_spanish),
    FRENCH("fr", string.language_french),
    GERMAN("de", string.language_german),
    ITALIAN("it", string.language_italian),
    PORTUGUESE("pt", string.language_portuguese),
    RUSSIAN("ru", string.language_russian),
    ARABIC("ar", string.language_arabic),
    BENGALI("bn", string.language_bengali),
    CHINESE("zh", string.language_chinese),
    CZECH("cs", string.language_czech),
    DANISH("da", string.language_danish),
    DUTCH("nl", string.language_dutch),
    GREEK("el", string.language_greek),
    FARSI("fa", string.language_farsi),
    FINNISH("fi", string.language_finnish),
    HEBREW("iw", string.language_hebrew),
    HINDI("hi", string.language_hindi),
    INDONESIAN("id", string.language_indonesian),
    JAPANESE("ja", string.language_japanese),
    KOREAN("ko", string.language_korean),
    MALAY("ms", string.language_malay),
    NORWEGIAN("no", string.language_norwegian),
    POLISH("pl", string.language_polish),
    ROMANIAN("ro", string.language_romanian),
    SWEDISH("sv", string.language_swedish),
    THAI("th", string.language_thai),
    TURKISH("tr", string.language_turkish),
    UKRAINIAN("uk", string.language_ukrainian),
    URDU("ur", string.language_urdu),
    VIETNAMESE("vi", string.language_vietnamese);

    companion object {
        fun fromCode(code: String): Language {
            return entries.find { it.code == code } ?: SYSTEM
        }
    }
}
