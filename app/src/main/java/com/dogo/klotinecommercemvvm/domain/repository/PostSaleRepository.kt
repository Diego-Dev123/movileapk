package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.*
import com.dogo.klotinecommercemvvm.domain.util.Resource
import java.io.File

interface PostSaleRepository {
    suspend fun myConversation(): Resource<SupportConversation>
    suspend fun inbox(): Resource<List<SupportConversation>>
    suspend fun messages(conversationId: Long, before: Long? = null, after: Long? = null): Resource<List<SupportMessage>>
    suspend fun send(conversationId: Long, body: String, orderId: Long? = null): Resource<SupportMessage>
    suspend fun sendImage(conversationId: Long, file: File, caption: String?): Resource<SupportMessage>
    suspend fun markRead(conversationId: Long): Resource<Unit>
    suspend fun unread(): Resource<UnreadCount>

    suspend fun returnable(orderId: Long): Resource<Returnable>
    suspend fun createReturn(request: CreateReturnRequest): Resource<ReturnRequest>
    suspend fun addEvidence(returnId: Long, file: File): Resource<ReturnRequest>
    suspend fun myReturns(): Resource<List<ReturnRequest>>
    suspend fun allReturns(status: String? = null): Resource<List<ReturnRequest>>
    suspend fun returnDetail(id: Long): Resource<ReturnRequest>
    suspend fun approve(id: Long, request: ApproveReturnRequest): Resource<ReturnRequest>
    suspend fun reject(id: Long, note: String): Resource<ReturnRequest>
    suspend fun refund(orderId: Long, amount: Double, reason: String): Resource<Refund>
    suspend fun refunds(orderId: Long): Resource<List<Refund>>
    suspend fun reorder(orderId: Long): Resource<List<ReorderLine>>

    suspend fun confirmPickup(request: ConfirmPickupRequest): Resource<Order>
    suspend fun pickupPoints(all: Boolean = false): Resource<List<PickupPoint>>
    suspend fun savePickupPoint(point: PickupPoint): Resource<PickupPoint>
    suspend fun launches(): Resource<List<Product>>
    suspend fun configureLaunch(productId: String, config: LaunchConfig): Resource<Product>
    suspend fun productOffer(productId: String, config: OfferConfig): Resource<Product>
    suspend fun categoryOffer(categoryId: String, config: OfferConfig): Resource<Category>
    suspend fun reminders(): Resource<List<Long>>
    suspend fun setReminder(productId: String, on: Boolean): Resource<Unit>
}
