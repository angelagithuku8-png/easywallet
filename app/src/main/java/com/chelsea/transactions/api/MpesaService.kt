package com.chelsea.transactions.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface MpesaService {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") authHeader: String
    ): Response<MpesaAuthResponse>

    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun sendStkPush(
        @Header("Authorization") authHeader: String,
        @Body request: StkPushRequest
    ): Response<StkPushResponse>

    @POST("mpesa/accountbalance/v1/query")
    suspend fun getAccountBalance(
        @Header("Authorization") authHeader: String,
        @Body request: Map<String, String> // Simplified for now
    ): Response<AccountBalanceResponse>
}
