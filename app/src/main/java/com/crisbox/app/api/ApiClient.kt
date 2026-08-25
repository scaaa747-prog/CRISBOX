package com.crisbox.app.api

import android.content.Context
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okio.Buffer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {

    const val BASE_URL = "https://api6.aoneroom.com/"

    private var apiService: ApiService? = null
    private var okHttpClient: OkHttpClient? = null

    fun getOkHttpClient(context: Context): OkHttpClient {
        return okHttpClient ?: synchronized(this) {
            okHttpClient ?: buildOkHttpClient(context).also { okHttpClient = it }
        }
    }

    fun getService(context: Context): ApiService {
        return apiService ?: synchronized(this) {
            apiService ?: buildService(context).also { apiService = it }
        }
    }

    private fun buildOkHttpClient(context: Context): OkHttpClient {
        val tokenManager = TokenManager.getInstance(context)

        val signingInterceptor = Interceptor { chain ->
            val originalReq = chain.request()
            val ts = System.currentTimeMillis()
            val urlString = originalReq.url.toString()
            val method = originalReq.method
            val accept = "application/json"
            val contentType = "application/json"

            var bodyBytes: ByteArray? = null
            if (originalReq.body != null) {
                bodyBytes = requestBodyToBytes(originalReq.body)
            }

            val xClientToken = CryptoUtils.generateXClientToken(ts)
            val xTrSignature = CryptoUtils.generateXTrSignature(
                method = method,
                accept = accept,
                contentType = contentType,
                url = urlString,
                bodyBytes = bodyBytes,
                ts = ts
            )

            val reqBuilder = originalReq.newBuilder()
                .header("User-Agent", CryptoUtils.ANDROID_USER_AGENT)
                .header("Accept", accept)
                .header("Content-Type", contentType)
                .header("Connection", "keep-alive")
                .header("X-Client-Token", xClientToken)
                .header("x-tr-signature", xTrSignature)
                .header("X-Client-Info", CryptoUtils.CLIENT_INFO_JSON)
                .header("X-Client-Status", "0")

            tokenManager.token?.let {
                reqBuilder.header("Authorization", "Bearer $it")
            }

            val response = chain.proceed(reqBuilder.build())

            // Auto-extract JWT token from x-user response header
            val xUserHeader = response.header("x-user")
            if (!xUserHeader.isNullOrEmpty()) {
                tokenManager.parseAndSaveTokenFromHeader(xUserHeader)
            }

            response
        }

        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(signingInterceptor)
            .build()
    }

    private fun buildService(context: Context): ApiService {
        val client = getOkHttpClient(context)
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    private fun requestBodyToBytes(body: RequestBody?): ByteArray? {
        if (body == null) return null
        return try {
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readByteArray()
        } catch (_: IOException) {
            null
        }
    }
}
