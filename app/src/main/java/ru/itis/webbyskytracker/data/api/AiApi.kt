package ru.itis.webbyskytracker.data.api

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import ru.itis.webbyskytracker.data.model.RecommendationResponse

interface AiApi {

    @GET("api/v1/ai/recommendations/latest")
    suspend fun getLatest(): Response<RecommendationResponse>

    @POST("api/v1/ai/recommendations")
    suspend fun generate(): Response<RecommendationResponse>

    @POST("api/v1/ai/recommendations/force")
    suspend fun forceRegenerate(): Response<RecommendationResponse>
}
