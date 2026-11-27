package com.example.perpusapp.repositories

import com.example.perpusapp.core.constants.ApiConstants
import com.example.perpusapp.core.network.ApiException
import com.example.perpusapp.models.UserModel
import com.example.perpusapp.services.ApiService
import com.example.perpusapp.services.StorageService
import com.google.gson.JsonObject

class AuthRepository(
    private val api: ApiService,
    private val storage: StorageService
) {

    suspend fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String
    ): UserModel {
        val response = api.post(
            ApiConstants.REGISTER,
            mapOf(
                "name" to name,
                "email" to email,
                "password" to password,
                "password_confirmation" to passwordConfirmation
            )
        )

        val body = response.body()?.asJsonObject
            ?: throw ApiException("Respons register kosong.")

        return saveSession(body)
    }

    suspend fun login(
        email: String,
        password: String
    ): UserModel {
        val response = api.post(
            ApiConstants.LOGIN,
            mapOf(
                "email" to email,
                "password" to password,
                "device_name" to "perpus_app"
            )
        )

        val body = response.body()?.asJsonObject
            ?: throw ApiException("Respons login kosong.")

        return saveSession(body)
    }

    suspend fun restoreSession(): UserModel? {
        if (storage.getToken().isNullOrBlank()) {
            return null
        }

        return try {
            val response = api.get(ApiConstants.ME)

            val body = response.body()?.asJsonObject
                ?: return null

            val userJson = body.getAsJsonObject("data")
                ?: throw ApiException("Data user tidak ditemukan.")

            UserModel.fromJson(userJson)

        } catch (e: ApiException) {
            if (e.statusCode == 401) {
                storage.clearToken()
                null
            } else {
                throw e
            }
        }
    }

    suspend fun logout() {
        try {
            api.post(ApiConstants.LOGOUT)
        } catch (_: Exception) {
            // Logout lokal tetap dilakukan walaupun server offline.
        } finally {
            storage.clearToken()
        }
    }

    private fun saveSession(body: JsonObject): UserModel {
        val token = body.get("token")
            ?.takeUnless { it.isJsonNull }
            ?.asString
            ?: throw ApiException("Token tidak ditemukan pada respons server.")

        val userJson = body.getAsJsonObject("user")
            ?: throw ApiException("Data user tidak ditemukan pada respons server.")

        storage.saveToken(token)

        return UserModel.fromJson(userJson)
    }
}