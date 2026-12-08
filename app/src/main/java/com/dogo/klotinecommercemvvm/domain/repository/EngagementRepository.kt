package com.dogo.klotinecommercemvvm.domain.repository

import com.dogo.klotinecommercemvvm.domain.model.Product
import com.dogo.klotinecommercemvvm.domain.model.ProductReviews
import com.dogo.klotinecommercemvvm.domain.model.Review
import com.dogo.klotinecommercemvvm.domain.model.ReviewRequest
import com.dogo.klotinecommercemvvm.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface EngagementRepository {
    suspend fun favorites(): Resource<List<Product>>
    suspend fun favoriteIds(): Resource<List<Long>>
    suspend fun setFavorite(productId: Long, favorite: Boolean): Resource<Boolean>
    suspend fun reviews(productId: Long): Resource<ProductReviews>
    suspend fun createReview(request: ReviewRequest): Resource<Review>
    suspend fun pendingReviews(): Resource<List<Product>>
    suspend fun alertIds(): Resource<List<Long>>
    suspend fun setAlert(productId: Long, subscribed: Boolean): Resource<Boolean>
    suspend fun adminReviews(): Resource<List<Review>>
    suspend fun reply(id: Long, text: String): Resource<Review>
    suspend fun setHidden(id: Long, hidden: Boolean): Resource<Review>
    fun recentViews(): Flow<List<Product>>
    suspend fun addRecentView(product: Product)
    suspend fun clearRecentViews()
}
