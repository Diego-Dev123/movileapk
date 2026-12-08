package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

// posventa: soporte, devoluciones, reembolsos, volver a comprar, recogida y lanzamientos
interface PostSaleService {

    @GET("support/conversation")
    suspend fun myConversation(): Response<SupportConversation>

    @GET("support/conversations")
    suspend fun inbox(): Response<List<SupportConversation>>

    @GET("support/conversations/{id}/messages")
    suspend fun messages(
        @Path("id") id: Long,
        @Query("before") before: Long? = null,
        @Query("after") after: Long? = null
    ): Response<List<SupportMessage>>

    @POST("support/conversations/{id}/messages")
    suspend fun send(@Path("id") id: Long, @Body body: SendSupportMessage): Response<SupportMessage>

    @Multipart
    @POST("support/conversations/{id}/images")
    suspend fun sendImage(
        @Path("id") id: Long,
        @Part file: MultipartBody.Part,
        @Part("caption") caption: RequestBody?
    ): Response<SupportMessage>

    @PUT("support/conversations/{id}/read")
    suspend fun markRead(@Path("id") id: Long): Response<Unit>

    @GET("support/unread")
    suspend fun unread(): Response<UnreadCount>

    @GET("orders/{id}/returnable")
    suspend fun returnable(@Path("id") orderId: Long): Response<Returnable>

    @POST("returns")
    suspend fun createReturn(@Body request: CreateReturnRequest): Response<ReturnRequest>

    @Multipart
    @POST("returns/{id}/evidences")
    suspend fun addEvidence(@Path("id") id: Long, @Part file: MultipartBody.Part): Response<ReturnRequest>

    @GET("returns/mine")
    suspend fun myReturns(): Response<List<ReturnRequest>>

    @GET("returns")
    suspend fun allReturns(@Query("status") status: String? = null): Response<List<ReturnRequest>>

    @GET("returns/{id}")
    suspend fun returnDetail(@Path("id") id: Long): Response<ReturnRequest>

    @PUT("returns/{id}/approve")
    suspend fun approve(@Path("id") id: Long, @Body request: ApproveReturnRequest): Response<ReturnRequest>

    @PUT("returns/{id}/reject")
    suspend fun reject(@Path("id") id: Long, @Body request: RejectReturnRequest): Response<ReturnRequest>

    @POST("orders/{id}/refunds")
    suspend fun refund(@Path("id") orderId: Long, @Body request: RefundRequest): Response<Refund>

    @GET("orders/{id}/refunds")
    suspend fun refunds(@Path("id") orderId: Long): Response<List<Refund>>

    @GET("orders/{id}/reorder")
    suspend fun reorder(@Path("id") orderId: Long): Response<List<ReorderLine>>

    @POST("orders/pickup/confirm")
    suspend fun confirmPickup(@Body request: ConfirmPickupRequest): Response<Order>

    @GET("pickup-points")
    suspend fun pickupPoints(): Response<List<PickupPoint>>

    @GET("pickup-points/all")
    suspend fun allPickupPoints(): Response<List<PickupPoint>>

    @POST("pickup-points")
    suspend fun createPickupPoint(@Body point: PickupPoint): Response<PickupPoint>

    @PUT("pickup-points/{id}")
    suspend fun updatePickupPoint(@Path("id") id: Long, @Body point: PickupPoint): Response<PickupPoint>

    @GET("launches")
    suspend fun launches(): Response<List<Product>>

    @PUT("products/{id}/launch")
    suspend fun configureLaunch(@Path("id") productId: String, @Body config: LaunchConfig): Response<Product>

    @PUT("products/{id}/offer")
    suspend fun productOffer(@Path("id") productId: String, @Body config: OfferConfig): Response<Product>

    @PUT("categories/{id}/offer")
    suspend fun categoryOffer(@Path("id") categoryId: String, @Body config: OfferConfig): Response<Category>

    @GET("reminders/ids")
    suspend fun reminders(): Response<List<Long>>

    @PUT("reminders/{id}")
    suspend fun remind(@Path("id") productId: String): Response<Unit>

    @DELETE("reminders/{id}")
    suspend fun forget(@Path("id") productId: String): Response<Unit>
}
