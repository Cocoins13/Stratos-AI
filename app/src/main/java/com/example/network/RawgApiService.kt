package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

data class RawgGamesResponse(
    @Json(name = "results") val results: List<RawgGameItem> = emptyList(),
)

data class RawgGameItem(
    @Json(name = "id") val id: Int = 0,
    @Json(name = "name") val name: String = "",
    @Json(name = "background_image") val backgroundImage: String? = null,
)

sealed interface RawgFetchResult {
    data class Success(val item: RawgGameItem?) : RawgFetchResult
    data class Error(val message: String) : RawgFetchResult
}

interface RawgApiService {
    @GET("api/games")
    suspend fun searchGames(
        @Query("key") apiKey: String,
        @Query("search") query: String,
        @Query("page_size") pageSize: Int = 5,
    ): RawgGamesResponse
}

class RawgRepository(
    private val apiKey: String = BuildConfig.RAWG_API_KEY,
    private val apiServiceOverride: RawgApiService? = null,
) {
    companion object {
        private const val TAG = "RawgRepository"
        const val USER_AGENT = "StratosAI-Android/1.0"
    }

    private val okHttp: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(logging)
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .build()
    }

    private val service: RawgApiService by lazy {
        apiServiceOverride ?: run {
            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            Retrofit.Builder()
                .baseUrl("https://api.rawg.io/")
                .client(okHttp)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(RawgApiService::class.java)
        }
    }

    fun hasValidApiKey(): Boolean {
        return apiKey.isNotBlank() && apiKey != "MY_RAWG_API_KEY"
    }

    suspend fun searchFirstGameCover(query: String): RawgFetchResult {
        if (!hasValidApiKey()) {
            val msg = "Clé RAWG_API_KEY manquante : configurez-la dans le panneau Secrets d'AI Studio."
            Log.w(TAG, msg)
            return RawgFetchResult.Error(msg)
        }
        if (query.isBlank()) {
            return RawgFetchResult.Success(null)
        }
        return try {
            val response = service.searchGames(
                apiKey = apiKey,
                query = query,
                pageSize = 5,
            )
            val bestMatch = response.results.firstOrNull { !it.backgroundImage.isNullOrBlank() }
                ?: response.results.firstOrNull()
            Log.d(TAG, "RAWG search '$query' -> ${bestMatch?.name} (${bestMatch?.backgroundImage})")
            RawgFetchResult.Success(bestMatch)
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            val msg = "Erreur API RAWG (HTTP ${e.code()}) pour « $query »"
            Log.e(TAG, msg, e)
            RawgFetchResult.Error(msg)
        } catch (e: IOException) {
            val msg = "Connexion impossible à rawg.io : jaquettes locales affichées."
            Log.e(TAG, "$msg (${e.message})", e)
            RawgFetchResult.Error(msg)
        } catch (e: Exception) {
            val msg = "Erreur RAWG : ${e.localizedMessage ?: "inconnue"}"
            Log.e(TAG, msg, e)
            RawgFetchResult.Error(msg)
        }
    }
}
