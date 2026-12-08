package com.dogo.klotinecommercemvvm.data.dataSource.remote.service

import com.dogo.klotinecommercemvvm.domain.model.AdminUser
import com.dogo.klotinecommercemvvm.domain.model.AuditEntry
import com.dogo.klotinecommercemvvm.domain.model.ReportSummary
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

// usuarios, auditoría y reportes (solo admin)
interface AdminService {
    @GET("admin/users")
    suspend fun users(@Query("q") query: String?, @Query("role") role: String?, @Query("active") active: Boolean?): Response<List<AdminUser>>

    @PUT("admin/users/{id}/active")
    suspend fun setActive(@Path("id") id: Long, @Query("value") value: Boolean): Response<AdminUser>

    @PUT("admin/users/{id}/promote")
    suspend fun promote(@Path("id") id: Long): Response<AdminUser>

    @PUT("admin/users/{id}/revoke")
    suspend fun revoke(@Path("id") id: Long): Response<AdminUser>

    @GET("admin/audit")
    suspend fun audit(
        @Query("entity") entity: String?,
        @Query("action") action: String?,
        @Query("actor") actor: String?,
        @Query("from") from: String?,
        @Query("to") to: String?,
        @Query("page") page: Int
    ): Response<List<AuditEntry>>

    @GET("reports/summary")
    suspend fun report(@Query("from") from: String, @Query("to") to: String): Response<ReportSummary>

    @Streaming
    @GET("reports/export.xlsx")
    suspend fun exportExcel(@Query("from") from: String, @Query("to") to: String): Response<ResponseBody>
}
