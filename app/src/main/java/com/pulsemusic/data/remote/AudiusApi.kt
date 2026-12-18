package com.pulsemusic.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface AudiusApi {

    @GET("v1/tracks/trending")
    suspend fun getTrendingTracks(
        @Query("app_name") appName: String,
        @Query("genre") genre: String? = null,
        @Query("time") time: String = "week",
        @Query("limit") limit: Int = 25,
        @Query("offset") offset: Int = 0
    ): AudiusListResponse<AudiusTrackDto>

    @GET("v1/tracks/search")
    suspend fun searchTracks(
        @Query("query") query: String,
        @Query("app_name") appName: String,
        @Query("limit") limit: Int = 30,
        @Query("offset") offset: Int = 0
    ): AudiusListResponse<AudiusTrackDto>

    companion object {
        const val BASE_URL = "https://api.audius.co/"
        fun streamUrl(trackId: String, appName: String): String =
            "${BASE_URL}v1/tracks/$trackId/stream?app_name=$appName"
    }
}
