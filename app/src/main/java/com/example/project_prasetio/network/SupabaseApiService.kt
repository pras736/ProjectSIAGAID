package com.example.project_prasetio.network

import com.example.project_prasetio.model.CreateTasSiagaRequest
import com.example.project_prasetio.model.PanduanDaruratDto
import com.example.project_prasetio.model.TasSiagaItem
import com.example.project_prasetio.model.ToggleTasSiagaRequest
import com.example.project_prasetio.model.UpdateTasSiagaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Retrofit REST API interface untuk Supabase PostgREST (`/rest/v1/`).
 * Mencakup 2 tabel: `panduan_darurat` dan `tas_siaga_items`.
 */
interface SupabaseApiService {

    // ==================== TABEL 1: panduan_darurat ====================

    @GET("panduan_darurat")
    suspend fun getPanduanDarurat(
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<PanduanDaruratDto>

    // ==================== TABEL 2: tas_siaga_items ====================

    @GET("tas_siaga_items")
    suspend fun getTasSiagaItems(
        @Query("username") usernameFilter: String,
        @Query("select") select: String = "*",
        @Query("order") order: String = "is_siap.asc,id.desc"
    ): List<TasSiagaItem>

    @Headers("Prefer: return=representation")
    @POST("tas_siaga_items")
    suspend fun createTasSiagaItem(
        @Body request: CreateTasSiagaRequest
    ): List<TasSiagaItem>

    @Headers("Prefer: return=representation")
    @PATCH("tas_siaga_items")
    suspend fun updateTasSiagaItem(
        @Query("id") idFilter: String,
        @Body request: UpdateTasSiagaRequest
    ): List<TasSiagaItem>

    @Headers("Prefer: return=representation")
    @PATCH("tas_siaga_items")
    suspend fun toggleTasSiagaStatus(
        @Query("id") idFilter: String,
        @Body request: ToggleTasSiagaRequest
    ): List<TasSiagaItem>

    @DELETE("tas_siaga_items")
    suspend fun deleteTasSiagaItem(
        @Query("id") idFilter: String
    ): Response<Unit>
}
