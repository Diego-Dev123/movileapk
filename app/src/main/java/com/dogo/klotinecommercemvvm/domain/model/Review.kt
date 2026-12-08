package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

data class Review(
    @SerializedName("id") val id: Long,
    @SerializedName("id_product") val productId: Long? = null,
    @SerializedName("product_name") val productName: String? = null,
    @SerializedName("user_name") val userName: String = "",
    @SerializedName("rating") val rating: Int = 0,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("comment_hidden") val commentHidden: Boolean = false,
    @SerializedName("admin_reply") val adminReply: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("mine") val mine: Boolean = false
)

data class ProductReviews(
    @SerializedName("average") val average: Double = 0.0,
    @SerializedName("count") val count: Long = 0,
    @SerializedName("distribution") val distribution: List<Long> = emptyList(),
    @SerializedName("can_review") val canReview: Boolean = false,
    @SerializedName("review_order_id") val reviewOrderId: Long? = null,
    @SerializedName("reviews") val reviews: List<Review> = emptyList()
)

data class ReviewRequest(
    @SerializedName("id_product") val productId: Long,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String?
)
