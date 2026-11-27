package com.example.perpusapp.models

import com.google.gson.JsonArray
import com.google.gson.JsonObject

private fun toInt(value: Any?): Int {
    return when (value) {
        is Number -> value.toInt()
        is String -> value.toInt()
        else -> value.toString().toInt()
    }
}

private fun JsonObject.getNullableString(key: String): String? {
    val value = get(key)

    return if (value == null || value.isJsonNull) {
        null
    } else {
        value.asString
    }
}

data class BookModel(
    val id: Int,
    val title: String,
    val author: String,
    val publisher: String?,
    val isbn: String,
    val publishedYear: Int,
    val stock: Int,
    val description: String?
) {
    fun toJson(): JsonObject {
        return JsonObject().apply {
            addProperty("title", title)
            addProperty("author", author)

            if (publisher == null) {
                add("publisher", null)
            } else {
                addProperty("publisher", publisher)
            }

            addProperty("isbn", isbn)
            addProperty("published_year", publishedYear)
            addProperty("stock", stock)

            if (description == null) {
                add("description", null)
            } else {
                addProperty("description", description)
            }
        }
    }

    companion object {
        fun fromJson(json: JsonObject): BookModel {
            return BookModel(
                id = toInt(json.get("id").asStringOrNumber()),
                title = json.get("title").asString,
                author = json.get("author").asString,
                publisher = json.getNullableString("publisher"),
                isbn = json.get("isbn").asString,
                publishedYear = toInt(
                    json.get("published_year").asStringOrNumber()
                ),
                stock = toInt(
                    json.get("stock").asStringOrNumber()
                ),
                description = json.getNullableString("description")
            )
        }
    }
}

private fun com.google.gson.JsonElement.asStringOrNumber(): Any {
    return if (isJsonPrimitive) {
        val primitive = asJsonPrimitive

        when {
            primitive.isNumber -> primitive.asNumber
            primitive.isString -> primitive.asString
            else -> primitive.toString()
        }
    } else {
        toString()
    }
}

/**
 * Satu halaman hasil GET /api/books.
 *
 * Format yang diharapkan:
 * {
 *   "data": [...],
 *   "meta": {
 *     "current_page": 1,
 *     "last_page": 3,
 *     "total": 45
 *   }
 * }
 */
data class BookPage(
    val books: List<BookModel>,
    val currentPage: Int,
    val lastPage: Int,
    val total: Int
) {
    val hasMore: Boolean
        get() = currentPage < lastPage

    companion object {
        fun fromJson(json: JsonObject): BookPage {
            val data: JsonArray = json.getAsJsonArray("data")

            val books = data.map { item ->
                BookModel.fromJson(item.asJsonObject)
            }

            val meta = json.getAsJsonObject("meta")

            val currentPage = if (
                meta != null && meta.has("current_page")
            ) {
                toInt(meta.get("current_page").asStringOrNumber())
            } else {
                1
            }

            val lastPage = if (
                meta != null && meta.has("last_page")
            ) {
                toInt(meta.get("last_page").asStringOrNumber())
            } else {
                1
            }

            val total = if (
                meta != null && meta.has("total")
            ) {
                toInt(meta.get("total").asStringOrNumber())
            } else {
                books.size
            }

            return BookPage(
                books = books,
                currentPage = currentPage,
                lastPage = lastPage,
                total = total
            )
        }
    }
}