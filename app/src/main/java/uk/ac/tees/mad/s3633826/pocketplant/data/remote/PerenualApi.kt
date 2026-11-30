package uk.ac.tees.mad.s3633826.pocketplant.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import uk.ac.tees.mad.s3633826.pocketplant.BuildConfig
import uk.ac.tees.mad.s3633826.pocketplant.data.Plant

interface PerenualApi {

    @GET("api/v2/species-list")
    suspend fun search(
        @Query("q") query: String,
        @Query("key") key: String = BuildConfig.PERENUAL_API_KEY,
    ): SearchResponse

    @GET("api/v2/species/details/{id}")
    suspend fun details(
        @Path("id") id: Int,
        @Query("key") key: String = BuildConfig.PERENUAL_API_KEY,
    ): SpeciesDto

    companion object {
        val instance: PerenualApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://perenual.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PerenualApi::class.java)
        }
    }
}

data class SearchResponse(val data: List<SpeciesDto>)

data class SpeciesDto(
    val id: Int,
    @SerializedName("common_name") val commonName: String?,
    @SerializedName("scientific_name") val scientificName: List<String>?,
    val watering: String?,
    val sunlight: List<String>?,
    @SerializedName("care_level") val careLevel: String?,
    @SerializedName("default_image") val image: ImageDto?,
)

data class ImageDto(@SerializedName("medium_url") val mediumUrl: String?)

fun SpeciesDto.toPlant(): Plant {
    // The free plan sends a placeholder picture for some plants, so those get no photo.
    val photo = image?.mediumUrl.orEmpty()
    return Plant(
        commonName = commonName.orEmpty(),
        nickname = "",
        perenualId = id,
        scientificName = scientificName?.firstOrNull().orEmpty(),
        imageUrl = if ("upgrade_access" in photo) "" else photo,
    )
}
