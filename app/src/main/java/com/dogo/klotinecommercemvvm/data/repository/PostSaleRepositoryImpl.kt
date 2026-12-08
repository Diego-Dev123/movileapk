package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.PostSaleService
import com.dogo.klotinecommercemvvm.domain.model.*
import com.dogo.klotinecommercemvvm.domain.repository.PostSaleRepository
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

// sin caché: chat, devoluciones y reembolsos siempre son los del servidor
class PostSaleRepositoryImpl(private val service: PostSaleService) : PostSaleRepository {

    override suspend fun myConversation() = ResponseToRequest.send { service.myConversation() }
    override suspend fun inbox() = ResponseToRequest.send { service.inbox() }
    override suspend fun messages(conversationId: Long, before: Long?, after: Long?) =
        ResponseToRequest.send { service.messages(conversationId, before, after) }
    override suspend fun send(conversationId: Long, body: String, orderId: Long?) =
        ResponseToRequest.send { service.send(conversationId, SendSupportMessage(body, orderId)) }
    override suspend fun sendImage(conversationId: Long, file: File, caption: String?) = ResponseToRequest.send {
        service.sendImage(conversationId, part(file), caption?.takeIf { it.isNotBlank() }?.toRequestBody("text/plain".toMediaType()))
    }
    override suspend fun markRead(conversationId: Long) = ResponseToRequest.sendEmpty { service.markRead(conversationId) }
    override suspend fun unread() = ResponseToRequest.send { service.unread() }

    override suspend fun returnable(orderId: Long) = ResponseToRequest.send { service.returnable(orderId) }
    override suspend fun createReturn(request: CreateReturnRequest) = ResponseToRequest.send { service.createReturn(request) }
    override suspend fun addEvidence(returnId: Long, file: File) = ResponseToRequest.send { service.addEvidence(returnId, part(file)) }
    override suspend fun myReturns() = ResponseToRequest.send { service.myReturns() }
    override suspend fun allReturns(status: String?) = ResponseToRequest.send { service.allReturns(status) }
    override suspend fun returnDetail(id: Long) = ResponseToRequest.send { service.returnDetail(id) }
    override suspend fun approve(id: Long, request: ApproveReturnRequest) = ResponseToRequest.send { service.approve(id, request) }
    override suspend fun reject(id: Long, note: String) = ResponseToRequest.send { service.reject(id, RejectReturnRequest(note)) }
    override suspend fun refund(orderId: Long, amount: Double, reason: String) =
        ResponseToRequest.send { service.refund(orderId, RefundRequest(amount, reason)) }
    override suspend fun refunds(orderId: Long) = ResponseToRequest.send { service.refunds(orderId) }
    override suspend fun reorder(orderId: Long) = ResponseToRequest.send { service.reorder(orderId) }

    override suspend fun confirmPickup(request: ConfirmPickupRequest) = ResponseToRequest.send { service.confirmPickup(request) }
    override suspend fun pickupPoints(all: Boolean) =
        ResponseToRequest.send { if (all) service.allPickupPoints() else service.pickupPoints() }
    override suspend fun savePickupPoint(point: PickupPoint) = ResponseToRequest.send {
        val id = point.id
        if (id == null) service.createPickupPoint(point) else service.updatePickupPoint(id, point)
    }
    override suspend fun launches() = ResponseToRequest.send { service.launches() }
    override suspend fun configureLaunch(productId: String, config: LaunchConfig) =
        ResponseToRequest.send { service.configureLaunch(productId, config) }
    override suspend fun productOffer(productId: String, config: OfferConfig) =
        ResponseToRequest.send { service.productOffer(productId, config) }
    override suspend fun categoryOffer(categoryId: String, config: OfferConfig) =
        ResponseToRequest.send { service.categoryOffer(categoryId, config) }
    override suspend fun reminders() = ResponseToRequest.send { service.reminders() }
    override suspend fun setReminder(productId: String, on: Boolean) =
        ResponseToRequest.sendEmpty { if (on) service.remind(productId) else service.forget(productId) }

    private fun part(file: File): MultipartBody.Part {
        val type = when (file.extension.lowercase()) {
            "png" -> "image/png"
            "webp" -> "image/webp"
            else -> "image/jpeg"
        }
        return MultipartBody.Part.createFormData("file", file.name, file.asRequestBody(type.toMediaType()))
    }
}
