package com.example.fitpulsearena

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Kontrak REST API publik JSONPlaceholder untuk fitur Tips & Catatan Latihan
 * (Praktek_8: @GET, @POST, @Path, @Body & Praktek_9: @Query, @DELETE).
 */
interface ApiService {

    @GET("users")
    suspend fun getCoaches(): List<CoachUser>

    @GET("posts")
    suspend fun getRecentTips(@Query("_limit") limit: Int = 15): List<TrainingTipPost>

    @GET("users/{id}/posts")
    suspend fun getTipsByCoach(@Path("id") userId: Int): List<TrainingTipPost>

    @POST("posts")
    suspend fun createTip(@Body post: NewTrainingTipRequest): TrainingTipPost

    @DELETE("posts/{id}")
    suspend fun deleteTip(@Path("id") id: Int): Response<Unit>
}
