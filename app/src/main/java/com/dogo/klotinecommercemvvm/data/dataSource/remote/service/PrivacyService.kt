package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.ActiveSession
import com.dogo.klotinecommercemvvm.domain.model.ConsentHistory
import com.dogo.klotinecommercemvvm.domain.model.Consents
import com.dogo.klotinecommercemvvm.domain.model.DeleteAccountRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface PrivacyService {
    @GET("privacy/consents")
    suspend fun consents(): Response<Consents>

    @PUT("privacy/consents")
    suspend fun updateConsents(@Body consents: Consents): Response<Consents>

    @GET("privacy/consents/history")
    suspend fun history(): Response<List<ConsentHistory>>

    @GET("privacy/sessions")
    suspend fun sessions(): Response<List<ActiveSession>>

    @DELETE("privacy/sessions/{id}")
    suspend fun closeSession(@Path("id") id: String): Response<Unit>

    @DELETE("privacy/sessions")
    suspend fun closeOthers(): Response<Map<String, Int>>

    @POST("privacy/logout")
    suspend fun logout(): Response<Unit>

    @Streaming
    @GET("privacy/export")
    suspend fun export(): Response<ResponseBody>

    @POST("privacy/delete-account")
    suspend fun deleteAccount(@Body request: DeleteAccountRequest): Response<Unit>
}
