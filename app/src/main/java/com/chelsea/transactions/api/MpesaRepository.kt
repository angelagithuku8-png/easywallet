package com.chelsea.transactions.api

import android.util.Base64
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class MpesaRepository(
    private val consumerKey: String,
    private val consumerSecret: String
) {
    private val service: MpesaService

    init {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://sandbox.safaricom.co.ke/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()

        service = retrofit.create(MpesaService::class.java)
    }

    private suspend fun getAccessToken(): String? {
        val auth = Base64.encodeToString("$consumerKey:$consumerSecret".toByteArray(), Base64.NO_WRAP)
        val response = service.getAccessToken("Basic $auth")
        return if (response.isSuccessful) {
            response.body()?.accessToken
        } else {
            null
        }
    }

    suspend fun initiateStkPush(phoneNumber: String, amount: Int, accountReference: String): StkPushResponse? {
        val token = getAccessToken() ?: return null
        
        val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        val businessShortCode = "174379"
        val passkey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
        val password = Base64.encodeToString((businessShortCode + passkey + timestamp).toByteArray(), Base64.NO_WRAP)

        val request = StkPushRequest(
            businessShortCode = businessShortCode,
            password = password,
            timestamp = timestamp,
            amount = amount,
            partyA = phoneNumber,
            partyB = businessShortCode,
            phoneNumber = phoneNumber,
            callBackUrl = "https://mydomain.com/path",
            accountReference = accountReference,
            transactionDesc = "Payment for $accountReference"
        )

        val response = service.sendStkPush("Bearer $token", request)
        return if (response.isSuccessful) {
            response.body()
        } else {
            null
        }
    }
}
