
package com.example.perpusapp.core.network

import com.google.gson.Gson
import com.google.gson.JsonObject
import retrofit2.HttpException
import java.io.IOException

class ApiException(
    val message: String,
    val statusCode: Int? = null,
    val fieldErrors: Map<String, String> = emptyMap()
) : Exception(message) {

    companion object {

        fun from(error: Throwable): ApiException {

            if (error is ApiException) {
                return error
            }

            if (error is IOException) {
                return ApiException(
                    "Tidak dapat terhubung ke server. " +
                    "Pastikan backend sudah berjalan."
                )
            }

            if (error is HttpException) {

                val status = error.code()
                val body = error.response()?.errorBody()?.string()

                var serverMessage: String? = null
                val fields = mutableMapOf<String, String>()

                try {
                    if (!body.isNullOrBlank()) {

                        val json = Gson().fromJson(
                            body,
                            JsonObject::class.java
                        )

                        serverMessage = json
                            .get("message")
                            ?.asString

                        val errors = json.getAsJsonObject("errors")

                        errors?.entrySet()?.forEach { entry ->

                            val value = entry.value

                            if (value.isJsonArray &&
                                value.asJsonArray.size() > 0
                            ) {
                                fields[entry.key] =
                                    value.asJsonArray[0].asString
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Response error bukan JSON yang valid
                }

                val message = when (status) {

                    401 ->
                        "Sesi berakhir. Silakan login kembali."

                    403 ->
                        "Anda tidak memiliki akses."

                    404 ->
                        "Data tidak ditemukan."

                    422 ->
                        fields.values.firstOrNull()
                            ?: serverMessage
                            ?: "Data tidak valid."

                    429 ->
                        "Terlalu banyak percobaan. " +
                        "Tunggu sebentar lalu coba lagi."

                    in 500..599 ->
                        "Terjadi kesalahan pada server ($status)."

                    else ->
                        serverMessage
                            ?: "Terjadi kesalahan tak terduga."
                }

                return ApiException(
                    message = message,
                    statusCode = status,
                    fieldErrors = fields
                )
            }

            return ApiException(
                "Terjadi kesalahan: ${error.message}"
            )
        }
    }

    override fun toString(): String = message
}
