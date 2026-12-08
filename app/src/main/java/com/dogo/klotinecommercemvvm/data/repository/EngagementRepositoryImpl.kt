package com.dogo.klotinecommercemvvm.data.repository

import com.dogo.klotinecommercemvvm.data.dataSource.local.dao.RecentViewsDao
import com.dogo.klotinecommercemvvm.data.dataSource.local.entity.RecentViewEntity
import com.dogo.klotinecommercemvvm.data.dataSource.remote.service.EngagementService
import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.ReviewRequest
import com.dogo.klotinecommercemvvm.domain.repository.EngagementRepository
import com.dogo.klotinecommercemvvm.domain.util.ResponseToRequest
import com.google.gson.Gson
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EngagementRepositoryImpl(
    private val service: EngagementService,
    private val recentViews: RecentViewsDao
) : EngagementRepository {
    private val gson = Gson()

    override suspend fun favorites() = ResponseToRequest.send { service.favorites() }
    override suspend fun favoriteIds() = ResponseToRequest.send { service.favoriteIds() }
    override suspend fun setFavorite(productId: Long, favorite: Boolean) =
        ResponseToRequest.send { if (favorite) service.addFavorite(productId) else service.removeFavorite(productId) }
    override suspend fun reviews(productId: Long) = ResponseToRequest.send { service.reviews(productId) }
    override suspend fun createReview(request: ReviewRequest) = ResponseToRequest.send { service.createReview(request) }
    override suspend fun pendingReviews() = ResponseToRequest.send { service.pendingReviews() }
    override suspend fun alertIds() = ResponseToRequest.send { service.alertIds() }
    override suspend fun setAlert(productId: Long, subscribed: Boolean) =
        ResponseToRequest.send { if (subscribed) service.subscribe(productId) else service.unsubscribe(productId) }
    override suspend fun adminReviews() = ResponseToRequest.send { service.adminReviews() }
    override suspend fun reply(id: Long, text: String) = ResponseToRequest.send { service.reply(id, mapOf("reply" to text)) }
    override suspend fun setHidden(id: Long, hidden: Boolean) = ResponseToRequest.send { service.setHidden(id, hidden) }

    // vistos recientemente: solo en el celular
    override fun recentViews(): Flow<List<Product>> = recentViews.observe().map { list ->
        list.mapNotNull { runCatching { gson.fromJson(it.productJson, Product::class.java) }.getOrNull() }
    }

    override suspend fun addRecentView(product: Product) {
        val id = product.id ?: return
        recentViews.upsert(RecentViewEntity(id, gson.toJson(product.copy(imageToUpdate = null)), System.currentTimeMillis()))
        recentViews.trim()
    }

    override suspend fun clearRecentViews() = recentViews.clear()
}
