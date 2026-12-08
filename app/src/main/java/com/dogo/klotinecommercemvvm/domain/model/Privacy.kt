package com.dogo.klotinecommercemvvm.domain.model

import com.google.gson.annotations.SerializedName

data class Consents(
    @SerializedName("marketing") val marketing: Boolean = false,
    @SerializedName("personalization") val personalization: Boolean = true,
    @SerializedName("analytics") val analytics: Boolean = false,
    @SerializedName("push_promos") val pushPromos: Boolean = false,
    @SerializedName("privacy_accepted_at") val privacyAcceptedAt: String? = null
)

data class ConsentHistory(
    @SerializedName("type") val type: String,
    @SerializedName("granted") val granted: Boolean,
    @SerializedName("created_at") val createdAt: String? = null
)

data class ActiveSession(
    @SerializedName("id") val id: String,
    @SerializedName("device") val device: String? = null,
    @SerializedName("ip") val ip: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("last_seen_at") val lastSeenAt: String? = null,
    @SerializedName("current") val current: Boolean = false
)

data class DeleteAccountRequest(
    @SerializedName("password") val password: String,
    @SerializedName("confirmation") val confirmation: String
)
