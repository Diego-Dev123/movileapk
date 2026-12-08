package com.dogo.klotinecommercemvvm.domain.useCase.postsale

import com.dogo.klotinecommercemvvm.domain.model.ApproveReturnRequest
import com.dogo.klotinecommercemvvm.domain.model.ConfirmPickupRequest
import com.dogo.klotinecommercemvvm.domain.model.CreateReturnRequest
import com.dogo.klotinecommercemvvm.domain.model.LaunchConfig
import com.dogo.klotinecommercemvvm.domain.model.OfferConfig
import com.dogo.klotinecommercemvvm.domain.model.PickupPoint
import com.dogo.klotinecommercemvvm.domain.repository.PostSaleRepository
import java.io.File

// chat de soporte, devoluciones y reembolsos, volver a comprar, recogida y lanzamientos
class PostSaleUseCases(private val repository: PostSaleRepository) {
    suspend fun myConversation() = repository.myConversation()
    suspend fun inbox() = repository.inbox()
    suspend fun messages(id: Long, before: Long? = null, after: Long? = null) = repository.messages(id, before, after)
    suspend fun send(id: Long, body: String, orderId: Long? = null) = repository.send(id, body.trim(), orderId)
    suspend fun sendImage(id: Long, file: File, caption: String?) = repository.sendImage(id, file, caption)
    suspend fun markRead(id: Long) = repository.markRead(id)
    suspend fun unread() = repository.unread()

    suspend fun returnable(orderId: Long) = repository.returnable(orderId)
    suspend fun createReturn(request: CreateReturnRequest) = repository.createReturn(request)
    suspend fun addEvidence(returnId: Long, file: File) = repository.addEvidence(returnId, file)
    suspend fun myReturns() = repository.myReturns()
    suspend fun allReturns(status: String? = null) = repository.allReturns(status)
    suspend fun returnDetail(id: Long) = repository.returnDetail(id)
    suspend fun approve(id: Long, amount: Double?, restock: Boolean, note: String?) =
        repository.approve(id, ApproveReturnRequest(amount, restock, note?.trim()?.takeIf { it.isNotEmpty() }))
    suspend fun reject(id: Long, note: String) = repository.reject(id, note.trim())
    suspend fun refund(orderId: Long, amount: Double, reason: String) = repository.refund(orderId, amount, reason.trim())
    suspend fun refunds(orderId: Long) = repository.refunds(orderId)
    suspend fun reorder(orderId: Long) = repository.reorder(orderId)

    suspend fun confirmPickup(request: ConfirmPickupRequest) = repository.confirmPickup(request)
    suspend fun pickupPoints(all: Boolean = false) = repository.pickupPoints(all)
    suspend fun savePickupPoint(point: PickupPoint) = repository.savePickupPoint(point)
    suspend fun launches() = repository.launches()
    suspend fun configureLaunch(productId: String, config: LaunchConfig) = repository.configureLaunch(productId, config)
    suspend fun productOffer(productId: String, config: OfferConfig) = repository.productOffer(productId, config)
    suspend fun categoryOffer(categoryId: String, config: OfferConfig) = repository.categoryOffer(categoryId, config)
    suspend fun reminders() = repository.reminders()
    suspend fun setReminder(productId: String, on: Boolean) = repository.setReminder(productId, on)
}
