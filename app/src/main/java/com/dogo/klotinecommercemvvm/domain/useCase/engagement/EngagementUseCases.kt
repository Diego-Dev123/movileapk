package com.dogo.klotinecommercemvvm.domain.useCase.engagement

import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.ReviewRequest
import com.dogo.klotinecommercemvvm.domain.repository.EngagementRepository

// favoritos, reseñas, alertas de stock y vistos recientemente
class EngagementUseCases(private val repository: EngagementRepository) {
    suspend fun favorites() = repository.favorites()
    suspend fun favoriteIds() = repository.favoriteIds()
    suspend fun setFavorite(productId: Long, favorite: Boolean) = repository.setFavorite(productId, favorite)
    suspend fun reviews(productId: Long) = repository.reviews(productId)
    suspend fun createReview(request: ReviewRequest) = repository.createReview(request)
    suspend fun pendingReviews() = repository.pendingReviews()
    suspend fun alertIds() = repository.alertIds()
    suspend fun setAlert(productId: Long, subscribed: Boolean) = repository.setAlert(productId, subscribed)
    suspend fun adminReviews() = repository.adminReviews()
    suspend fun reply(id: Long, text: String) = repository.reply(id, text)
    suspend fun setHidden(id: Long, hidden: Boolean) = repository.setHidden(id, hidden)
    fun recentViews() = repository.recentViews()
    suspend fun addRecentView(product: Product) = repository.addRecentView(product)
    suspend fun clearRecentViews() = repository.clearRecentViews()
}
