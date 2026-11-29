package com.example.data.quran

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class AlQuranResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranEditionData>
)

@JsonClass(generateAdapter = true)
data class AlQuranSingleResponse(
    val code: Int,
    val status: String,
    val data: AlQuranEditionData
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionData(
    val number: Int,
    val ayahs: List<AlQuranAyahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val numberInSurah: Int,
    val text: String
)

@JsonClass(generateAdapter = true)
data class AlQuranFullResponse(
    val code: Int,
    val status: String,
    val data: AlQuranFullData
)

@JsonClass(generateAdapter = true)
data class AlQuranFullData(
    val surahs: List<AlQuranFullSurahDto>
)

@JsonClass(generateAdapter = true)
data class AlQuranFullSurahDto(
    val number: Int,
    val ayahs: List<AlQuranAyahDto>,
    val name: String = "",
    val englishName: String = "",
    val englishNameTranslation: String = "",
    val revelationType: String = ""
)

interface AlQuranApi {
    @GET("v1/quran/{edition}")
    suspend fun getFullQuranEdition(
        @Path("edition") edition: String
    ): AlQuranFullResponse

    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,en.sahih,ps.abdulwali,ur.jalandhry")
    suspend fun getSurahWithTranslations(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranResponse

    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,en.sahih")
    suspend fun getSurahWithEnglishFallback(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranResponse

    @GET("v1/surah/{surahNumber}/ps.abdulwali")
    suspend fun getSurahPashtoOnly(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranSingleResponse

    @GET("v1/surah/{surahNumber}/ur.jalandhry")
    suspend fun getSurahUrduPrimary(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranSingleResponse

    @GET("v1/surah/{surahNumber}/ur.ahmedali")
    suspend fun getSurahUrduFallback(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranSingleResponse
}
