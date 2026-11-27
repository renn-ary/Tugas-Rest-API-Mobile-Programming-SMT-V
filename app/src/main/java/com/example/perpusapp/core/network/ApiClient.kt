
package com.example.perpusapp.core.network

import com.example.perpusapp.core.constants.ApiConstants
import com.example.perpusapp.services.StorageService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(
    private val storage: StorageService,
    private val onUnauthorized: (() -> Unit)? = null
) {

    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

    private val okHttpClient: OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)

            .addInterceptor { chain ->

                val originalRequest = chain.request()

                val token = storage.getToken()

                val requestBuilder =
                    originalRequest.newBuilder()
                        .header(
                            "Accept",
                            "application/json"
                        )
                        .header(
                            "Content-Type",
                            "application/json"
                        )

                if (!token.isNullOrBlank()) {
                    requestBuilder.header(
                        "Authorization",
                        "Bearer $token"
                    )
                }

                val request = requestBuilder.build()

                val response = chain.proceed(request)

                if (response.code == 401 &&
                    !token.isNullOrBlank()
                ) {

                    storage.clearToken()

                    val path = request.url.encodedPath

                    if (!path.endsWith(
                            "/${ApiConstants.LOGOUT}"
                        )
                    ) {
                        onUnauthorized?.invoke()
                    }
                }

                response
            }

            .addInterceptor(loggingInterceptor)
            .build()

    val retrofit: Retrofit =
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
}
