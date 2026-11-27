package com.example.perpusapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.perpusapp.core.network.ApiException
import com.example.perpusapp.models.BookModel
import com.example.perpusapp.repositories.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookState(
    val books: List<BookModel> = emptyList(),
    val loading: Boolean = false,
    val loadingMore: Boolean = false,
    val error: String? = null,
    val search: String = "",
    val page: Int = 0,
    val lastPage: Int = 1,
    val total: Int = 0
) {
    val hasMore: Boolean
        get() = page < lastPage
}

class BookViewModel(
    private val repository: BookRepository
) : ViewModel() {

    private val _state = MutableStateFlow(BookState())
    val state: StateFlow<BookState> = _state.asStateFlow()

    private var requestId = 0

    fun load(search: String? = null) {
        val query = (search ?: _state.value.search).trim()
        val id = ++requestId

        _state.value = _state.value.copy(
            loading = true,
            loadingMore = false,
            error = null,
            search = query
        )

        viewModelScope.launch {
            try {
                val result = repository.getBooks(
                    search = query,
                    page = 1
                )

                if (id != requestId) return@launch

                _state.value = BookState(
                    books = result.books,
                    search = query,
                    page = result.currentPage,
                    lastPage = result.lastPage,
                    total = result.total
                )

            } catch (e: Exception) {
                if (id != requestId) return@launch

                _state.value = _state.value.copy(
                    loading = false,
                    error = e.message ?: "Gagal memuat daftar buku."
                )
            }
        }
    }

    fun loadMore() {
        val current = _state.value

        if (current.loading || current.loadingMore || !current.hasMore) {
            return
        }

        val id = requestId

        _state.value = current.copy(
            loadingMore = true
        )

        viewModelScope.launch {
            try {
                val result = repository.getBooks(
                    search = current.search,
                    page = current.page + 1
                )

                if (id != requestId) return@launch

                val existingIds = _state.value.books
                    .map { it.id }
                    .toSet()

                val newBooks = result.books.filter {
                    it.id !in existingIds
                }

                _state.value = _state.value.copy(
                    books = _state.value.books + newBooks,
                    loadingMore = false,
                    page = result.currentPage,
                    lastPage = result.lastPage,
                    total = result.total
                )

            } catch (e: Exception) {
                if (id != requestId) return@launch

                _state.value = _state.value.copy(
                    loadingMore = false,
                    error = e.message ?: "Gagal memuat halaman berikutnya."
                )
            }
        }
    }

    suspend fun create(
        payload: Map<String, Any?>
    ): ApiException? {
        return try {
            val book = repository.createBook(payload)

            _state.value = _state.value.copy(
                books = listOf(book) + _state.value.books,
                total = _state.value.total + 1
            )

            null
        } catch (e: ApiException) {
            e
        }
    }

    suspend fun update(
        id: Int,
        payload: Map<String, Any?>
    ): ApiException? {
        return try {
            val updated = repository.updateBook(id, payload)

            _state.value = _state.value.copy(
                books = _state.value.books.map {
                    if (it.id == id) updated else it
                }
            )

            null
        } catch (e: ApiException) {
            e
        }
    }

    suspend fun delete(id: Int): String? {
        return try {
            repository.deleteBook(id)

            _state.value = _state.value.copy(
                books = _state.value.books.filterNot { it.id == id },
                total = (_state.value.total - 1).coerceAtLeast(0)
            )

            null
        } catch (e: ApiException) {
            e.message
        }
    }

    fun reset() {
        requestId++
        _state.value = BookState()
    }
}