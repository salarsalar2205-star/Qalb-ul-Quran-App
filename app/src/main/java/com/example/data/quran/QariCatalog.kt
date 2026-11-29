package com.example.data.quran

data class QariReciter(
    val id: String,
    val name: String,
    val arabicName: String,
    val style: String,
    val editionId: String,
    val quranicAudioSlug: String = "",
    val everyAyahFolder: String = ""
)

object QariCatalog {
    val reciters: List<QariReciter> = listOf(
        QariReciter(
            id = "alafasy",
            name = "Mishary Rashid Alafasy",
            arabicName = "مشاري راشد العفاسي",
            style = "Murattal • Kuwait",
            editionId = "ar.alafasy",
            quranicAudioSlug = "mishaari_raashid_al_3afaasee",
            everyAyahFolder = "Alafasy_128kbps"
        ),
        QariReciter(
            id = "abdulbasit",
            name = "Abdul Basit Abdul Samad",
            arabicName = "عبد الباسط عبد الصمد",
            style = "Murattal • Egypt",
            editionId = "ar.abdulbasitmurattal",
            quranicAudioSlug = "abdul_basit_murattal",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps"
        ),
        QariReciter(
            id = "husary",
            name = "Mahmoud Khalil Al-Husary",
            arabicName = "محمود خليل الحصري",
            style = "Murattal • Egypt",
            editionId = "ar.husary",
            quranicAudioSlug = "mahmood_khaleel_al-husaree",
            everyAyahFolder = "Husary_128kbps"
        ),
        QariReciter(
            id = "minshawi",
            name = "Mohamed Siddiq El-Minshawi",
            arabicName = "محمد صديق المنشاوي",
            style = "Murattal • Egypt",
            editionId = "ar.minshawi",
            quranicAudioSlug = "muhammad_siddeeq_al-minshaawee",
            everyAyahFolder = "Minshawy_Murattal_128kbps"
        ),
        QariReciter(
            id = "muaiqly",
            name = "Maher Al-Muaiqly",
            arabicName = "ماهر المعيقلي",
            style = "Imam of Masjid al-Haram",
            editionId = "ar.mahermuaiqly",
            quranicAudioSlug = "maher_almuaiqly",
            everyAyahFolder = "MaherAlMuaiqly128kbps"
        )
    )

    fun findById(id: String): QariReciter {
        return reciters.find { it.id == id } ?: reciters.first()
    }

    fun surahAudioUrl(qari: QariReciter, surahNumber: Int): String {
        val validSurah = surahNumber.coerceIn(1, 114)
        return "https://cdn.islamic.network/quran/audio-surah/128/${qari.editionId}/$validSurah.mp3"
    }

    fun surahAudioCandidateUrls(qari: QariReciter, surahNumber: Int): List<String> {
        val validSurah = surahNumber.coerceIn(1, 114)
        val surahPadded = validSurah.toString().padStart(3, '0')
        return buildList {
            if (qari.quranicAudioSlug.isNotBlank()) {
                add("https://download.quranicaudio.com/quran/${qari.quranicAudioSlug}/$surahPadded.mp3")
            }
            add("https://cdn.islamic.network/quran/audio-surah/128/${qari.editionId}/$validSurah.mp3")
            add("https://cdn.islamic.network/quran/audio-surah/64/${qari.editionId}/$validSurah.mp3")
        }.distinct()
    }

    fun ayahAudioUrl(qari: QariReciter, surahNumber: Int, ayahInSurah: Int): String {
        val globalAyah = computeGlobalAyahNumber(surahNumber, ayahInSurah)
        return "https://cdn.islamic.network/quran/audio/128/${qari.editionId}/$globalAyah.mp3"
    }

    fun ayahAudioCandidateUrls(qari: QariReciter, surahNumber: Int, ayahInSurah: Int): List<String> {
        val validSurah = surahNumber.coerceIn(1, 114)
        val validAyah = ayahInSurah.coerceAtLeast(1)
        val globalAyah = computeGlobalAyahNumber(validSurah, validAyah)
        val surahPadded = validSurah.toString().padStart(3, '0')
        val ayahPadded = validAyah.toString().padStart(3, '0')
        return buildList {
            add("https://cdn.islamic.network/quran/audio/128/${qari.editionId}/$globalAyah.mp3")
            add("https://cdn.islamic.network/quran/audio/64/${qari.editionId}/$globalAyah.mp3")
            if (qari.everyAyahFolder.isNotBlank()) {
                add("https://everyayah.com/data/${qari.everyAyahFolder}/$surahPadded$ayahPadded.mp3")
            }
        }.distinct()
    }

    fun computeGlobalAyahNumber(surahNumber: Int, ayahInSurah: Int): Int {
        val validSurah = surahNumber.coerceIn(1, 114)
        val precedingAyahs = SurahCatalog.allSurahs
            .take(validSurah - 1)
            .sumOf { it.ayahCount }
        return precedingAyahs + ayahInSurah.coerceAtLeast(1)
    }
}
