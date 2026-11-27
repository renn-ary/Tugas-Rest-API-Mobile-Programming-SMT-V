
package com.example.perpusapp.services

import android.content.Context
import com.example.perpusapp.core.network.ApiClient
import com.example.perpusapp.core.network.ApiException
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.QueryMap
import retrofit2.http.Url

// Interface Retrofit untuk request HTTP
interface RetrofitApi {

    @GET
    suspend fun get(
        @Url url: String,
        @QueryMap params: Map<String, String> = emptyMap()
    ): Response<JsonElement>

    @POST
    suspend fun post(
        @Url url: String,
        @Body data: Map<String, @JvmSuppressWildcards Any?>
    ): Response<JsonElement>

    @PUT
    suspend fun put(
        @Url url: String,
        @Body data: Map<String, @JvmSuppressWildcards Any?>
    ): Response<JsonElement>

    @DELETE
    suspend fun delete(
        @Url url: String
    ): Response<JsonElement>
}

// Pembungkus request API
class ApiService(
    context: Context,
    onUnauthorized: (() -> Unit)? = null
) {

    private val storage =
        StorageService(context.applicationContext)

    private val apiClient =
        ApiClient(
            storage = storage,
            onUnauthorized = onUnauthorized
        )

    private val api =
        apiClient.retrofit.create(RetrofitApi::class.java)

    suspend fun get(
        path: String,
        params: Map<String, String> = emptyMap()
    ): Response<JsonElement> {
        return guard {
            api.get(path, params)
        }
    }

    suspend fun post(
        path: String,
        data: Map<String, Any?> = emptyMap()
    ): Response<JsonElement> {
        return guard {
            api.post(path, data)
        }
    }

    suspend fun put(
        path: String,
        data: Map<String, Any?>
    ): Response<JsonElement> {
        return guard {
            api.put(path, data)
        }
    }

    suspend fun delete(
        path: String
    ): Response<JsonElement> {
        return guard {
            api.delete(path)
        }
    }

    private suspend fun <T> guard(
        call: suspend () -> Response<T>
    ): Response<T> {
        try {
            val response = call()

            if (!response.isSuccessful) {
                throw ApiException(
                    message = "Request gagal: HTTP ${response.code()}",
                    statusCode = response.code()
                )
            }

            return response

        } catch (e: ApiException) {
            throw e

        } catch (e: Exception) {
            throw ApiException.from(e)
        }
    }

    fun saveToken(token: String) {
        storage.saveToken(token)
    }

    fun getToken(): String? {
        return storage.getToken()
    }

    fun clearToken() {
        storage.clearToken()
    }
}
