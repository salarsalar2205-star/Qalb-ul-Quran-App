package com.example.data.quran

enum class RevelationType(val label: String) {
    MECCAN("Meccan"),
    MEDINAN("Medinan")
}

data class SurahMeta(
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val englishTitle: String,
    val ayahCount: Int,
    val revelationType: RevelationType
)

data class AyahItem(
    val numberInSurah: Int,
    val arabicText: String,
    val translationText: String,
    val transliterationText: String = "",
    val pashtoText: String = "",
    val urduText: String = ""
)

data class SurahContent(
    val meta: SurahMeta,
    val ayahs: List<AyahItem>,
    val isPartialOfflinePreview: Boolean = false
)
