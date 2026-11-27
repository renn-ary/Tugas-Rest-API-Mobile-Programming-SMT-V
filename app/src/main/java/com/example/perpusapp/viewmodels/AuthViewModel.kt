package com.example.perpusapp.repositories

import com.example.perpusapp.core.constants.ApiConstants
import com.example.perpusapp.models.BookModel
import com.example.perpusapp.models.BookPage
import com.example.perpusapp.services.ApiService
import com.google.gson.JsonObject

class BookRepository(
    private val api: ApiService
) {

    suspend fun getBooks(
        search: String? = null,
        page: Int = 1
    ): BookPage {
        val params = mutableMapOf(
            "page" to page.toString(),
            "per_page" to ApiConstants.PER_PAGE.toString()
        )

        if (!search.isNullOrBlank()) {
            params["search"] = search
        }

        val response = api.get(
            path = ApiConstants.BOOKS,
            params = params
        )

        val json = response.body()?.asJsonObject
            ?: throw IllegalStateException("Respons daftar buku kosong.")

        return BookPage.fromJson(json)
    }

    suspend fun createBook(
        payload: Map<String, Any?>
    ): BookModel {
        val response = api.post(
            ApiConstants.BOOKS,
            payload
        )

        val body = response.body()?.asJsonObject
            ?: throw IllegalStateException("Respons tambah buku kosong.")

        return BookModel.fromJson(
            body.getAsJsonObject("data")
        )
    }

    suspend fun updateBook(
        id: Int,
        payload: Map<String, Any?>
    ): BookModel {
        val response = api.put(
            "${ApiConstants.BOOKS}/$id",
            payload
        )

        val body = response.body()?.asJsonObject
            ?: throw IllegalStateException("Respons update buku kosong.")

        return BookModel.fromJson(
            body.getAsJsonObject("data")
        )
    }

    suspend fun deleteBook(id: Int) {
        api.delete("${ApiConstants.BOOKS}/$id")
    }
}