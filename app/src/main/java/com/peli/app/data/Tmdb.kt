package com.peli.app.data

import com.peli.app.BuildConfig
import com.peli.app.log.LogInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class TmdbMovie(
    val id: Int,
    val title: String?,
    val original_title: String? = null,
    val overview: String?,
    val poster_path: String?,
    val release_date: String?,
    val genre_ids: List<Int>? = null,
    val vote_average: Double? = null,
    val vote_count: Int? = null,
)

data class TmdbPage(val results: List<TmdbMovie> = emptyList(), val page: Int = 1, val total_pages: Int = 1)

data class TmdbExternalIds(val imdb_id: String? = null)

data class TmdbKeyword(val name: String? = null)
data class TmdbKeywords(val keywords: List<TmdbKeyword>? = null)
data class TmdbCastMember(val name: String? = null)
data class TmdbCrewMember(val id: Int? = null, val name: String? = null, val job: String? = null)
data class TmdbCredits(val cast: List<TmdbCastMember>? = null, val crew: List<TmdbCrewMember>? = null)

/** Película de la filmografía de una persona (la lista de «crew» trae también el puesto: job). */
data class TmdbCreditMovie(
    val id: Int,
    val title: String? = null,
    val original_title: String? = null,
    val overview: String? = null,
    val poster_path: String? = null,
    val release_date: String? = null,
    val genre_ids: List<Int>? = null,
    val vote_average: Double? = null,
    val vote_count: Int? = null,
    val job: String? = null,
)

data class TmdbPersonCredits(val crew: List<TmdbCreditMovie>? = null)

data class TmdbVideo(
    val key: String? = null,
    val site: String? = null,
    val type: String? = null,
    val official: Boolean? = null,
    val iso_639_1: String? = null,
    val iso_3166_1: String? = null,
    val name: String? = null,
)

data class TmdbVideosPage(val results: List<TmdbVideo>? = null)

data class TmdbGenre(val id: Int, val name: String? = null)

data class TmdbDetails(
    val id: Int,
    val poster_path: String? = null,
    val genres: List<TmdbGenre>? = null,
    val original_title: String? = null,
    val title: String? = null,
    val overview: String? = null,
    val release_date: String? = null,
    val vote_average: Double? = null,
    val vote_count: Int? = null,
    val external_ids: TmdbExternalIds? = null,
    val keywords: TmdbKeywords? = null,
    val credits: TmdbCredits? = null,
)

data class TmdbAuthorDetails(val rating: Double? = null)

data class TmdbReview(
    val author: String? = null,
    val content: String? = null,
    val created_at: String? = null,
    val author_details: TmdbAuthorDetails? = null,
)

data class TmdbReviewsPage(val results: List<TmdbReview> = emptyList())

interface TmdbApi {
    @GET("movie/popular")
    suspend fun popular(@Query("page") page: Int = 1): TmdbPage

    /** Búsqueda por título con el año de estreno (para reconocer las películas del servidor que no traen número de TMDB). */
    @GET("search/movie")
    suspend fun searchYear(@Query("query") query: String, @Query("year") year: Int? = null): TmdbPage

    @GET("search/movie")
    suspend fun search(@Query("query") query: String, @Query("page") page: Int = 1): TmdbPage

    /**
     * Descubrir por géneros (ids separados por "|" = cualquiera de ellos) y/o rango de fechas de estreno.
     * Los parámetros nulos no se envían.
     */
    @GET("discover/movie")
    suspend fun discover(
        @Query("with_genres") genres: String? = null,
        @Query("page") page: Int = 1,
        @Query("sort_by") sortBy: String = "vote_average.desc",
        @Query("vote_count.gte") minVotes: Int = 500,
        @Query("primary_release_date.gte") releasedFrom: String? = null,
        @Query("primary_release_date.lte") releasedTo: String? = null,
    ): TmdbPage

    @GET("movie/{id}")
    suspend fun details(@Path("id") id: Int, @Query("append_to_response") append: String = "external_ids"): TmdbDetails

    /** Ficha de la película en un idioma concreto (para el título en inglés). */
    @GET("movie/{id}")
    suspend fun detailsIn(@Path("id") id: Int, @Query("language") language: String, @Query("append_to_response") append: String = ""): TmdbDetails

    /** Las reseñas de TMDB casi siempre están en inglés: se piden sin forzar el idioma. */
    @GET("movie/{id}/reviews")
    suspend fun reviews(@Path("id") id: Int, @Query("language") language: String = "en-US"): TmdbReviewsPage

    /** Filmografía de una persona; las que dirigió son las de «crew» con job = Director. */
    @GET("person/{id}/movie_credits")
    suspend fun personCredits(@Path("id") id: Int): TmdbPersonCredits

    /** Tráilers y videos: en español, inglés y sin idioma (los tráilers en español son pocos). */
    @GET("movie/{id}/videos")
    suspend fun videos(
        @Path("id") id: Int,
        @Query("language") language: String = Lang.tag,
        @Query("include_video_language") include: String = "es,en,null",
    ): TmdbVideosPage

    @GET("movie/{id}/recommendations")
    suspend fun recommendations(@Path("id") id: Int, @Query("page") page: Int = 1): TmdbPage

    companion object {
        const val POSTER_BASE = "https://image.tmdb.org/t/p/w342"
        const val POSTER_LARGE = "https://image.tmdb.org/t/p/w780"

        fun create(): TmdbApi {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val original = chain.request().url
                    val url = original.newBuilder()
                        .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
                        .apply { if (original.queryParameter("language") == null) addQueryParameter("language", Lang.tag) }
                        .build()
                    chain.proceed(chain.request().newBuilder().url(url).build())
                }
                .addInterceptor(LogInterceptor("TMDB"))
                .build()
            return Retrofit.Builder()
                .baseUrl("https://api.themoviedb.org/3/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(TmdbApi::class.java)
        }
    }
}

/** Ficha de una película de mi biblioteca (para ofrecerla aunque nadie la haya marcado). */
fun TmdbDetails.toLibraryEntry() = Entry(
    movieId = id,
    owner = OWNER_LIBRARY,
    title = title.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = poster_path,
    year = release_date.orEmpty().take(4),
    releaseDate = release_date?.takeIf { it.isNotBlank() },
    genres = genres?.map { it.id }?.takeIf { it.isNotEmpty() }?.joinToString(","),
    rating = vote_average,
    originalTitle = original_title?.trim().orEmpty(),
)

fun TmdbMovie.toEntry(owner: String) = Entry(
    movieId = id,
    owner = owner,
    title = title.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = poster_path,
    year = release_date.orEmpty().take(4),
    releaseDate = release_date?.takeIf { it.isNotBlank() },
    genres = genre_ids?.takeIf { it.isNotEmpty() }?.joinToString(","),
    rating = vote_average,
    originalTitle = original_title?.trim().orEmpty(),
)
