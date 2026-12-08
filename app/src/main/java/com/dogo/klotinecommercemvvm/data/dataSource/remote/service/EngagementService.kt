package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.ProductReviews
import com.dogo.klotinecommercemvvm.domain.model.Review
import com.dogo.klotinecommercemvvm.domain.model.ReviewRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EngagementService {
    @GET("favorites") suspend fun favorites(): Response<List<Product>>
    @GET("favorites/ids") suspend fun favoriteIds(): Response<List<Long>>
    @PUT("favorites/{id}") suspend fun addFavorite(@Path("id") productId: Long): Response<Boolean>
    @DELETE("favorites/{id}") suspend fun removeFavorite(@Path("id") productId: Long): Response<Boolean>

    @GET("products/{id}/reviews") suspend fun reviews(@Path("id") productId: Long): Response<ProductReviews>
    @POST("reviews") suspend fun createReview(@Body request: ReviewRequest): Response<Review>
    @GET("reviews/pending") suspend fun pendingReviews(): Response<List<Product>>

    @GET("stock-alerts") suspend fun alertIds(): Response<List<Long>>
    @PUT("stock-alerts/{id}") suspend fun subscribe(@Path("id") productId: Long): Response<Boolean>
    @DELETE("stock-alerts/{id}") suspend fun unsubscribe(@Path("id") productId: Long): Response<Boolean>

    @GET("admin/reviews") suspend fun adminReviews(): Response<List<Review>>
    @PUT("admin/reviews/{id}/reply") suspend fun reply(@Path("id") id: Long, @Body body: Map<String, String>): Response<Review>
    @PUT("admin/reviews/{id}/hidden") suspend fun setHidden(@Path("id") id: Long, @Query("value") hidden: Boolean): Response<Review>
}
