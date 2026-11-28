package com.example.perpusapp.ui.books

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalContext
import com.example.perpusapp.models.BookModel
import com.example.perpusapp.ui.components.ResponsiveLayout
import com.example.perpusapp.viewmodels.AuthViewModel
import com.example.perpusapp.viewmodels.BookViewModel
import kotlinx.coroutines.launch

@Composable
fun BooksScreen(
    authViewModel: AuthViewModel,
    bookViewModel: BookViewModel,
    onLogout: () -> Unit
) {
    val bookState by bookViewModel.state.collectAsState()
    val authState by authViewModel.state.collectAsState()

    var search by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var selectedBook by remember { mutableStateOf<BookModel?>(null) }
    var showDeleteDialog by remember { mutableStateOf<BookModel?>(null) }
    var deleteError by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        bookViewModel.load()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedBook = null
                    showForm = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->
        ResponsiveLayout(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            mobile = {
                BooksContent(
                    search = search,
                    onSearchChange = { search = it },
                    onSearch = { bookViewModel.load(search) },
                    books = bookState.books,
                    loading = bookState.loading,
                    loadingMore = bookState.loadingMore,
                    hasMore = bookState.hasMore,
                    total = bookState.total,
                    error = bookState.error,
                    userName = authState.user?.name.orEmpty(),
                    onLoadMore = { bookViewModel.loadMore() },
                    onEdit = {
                        selectedBook = it
                        showForm = true
                    },
                    onDelete = {
                        deleteError = null
                        showDeleteDialog = it
                    },
                    onLogout = {
                        authViewModel.logout {
                            bookViewModel.reset()
                            onLogout()
                        }
                    }
                )
            },
            desktop = {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .width(220.dp)
                            .padding(end = 16.dp)
                    ) {
                        Text(
                            text = "Perpustakaan",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            text = "Pengguna: ${authState.user?.name ?: "-"}",
                            modifier = Modifier.padding(vertical = 12.dp)
                        )

                        Button(
                            onClick = {
                                authViewModel.logout {
                                    bookViewModel.reset()
                                    onLogout()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Logout")
                        }
                    }

                    BooksContent(
                        search = search,
                        onSearchChange = { search = it },
                        onSearch = { bookViewModel.load(search) },
                        books = bookState.books,
                        loading = bookState.loading,
                        loadingMore = bookState.loadingMore,
                        hasMore = bookState.hasMore,
                        total = bookState.total,
                        error = bookState.error,
                        userName = authState.user?.name.orEmpty(),
                        onLoadMore = { bookViewModel.loadMore() },
                        onEdit = {
                            selectedBook = it
                            showForm = true
                        },
                        onDelete = {
                            deleteError = null
                            showDeleteDialog = it
                        },
                        onLogout = {
                            authViewModel.logout {
                                bookViewModel.reset()
                                onLogout()
                            }
                        }
                    )
                }
            }
        )
    }

    if (showForm) {
        BookFormDialog(
            book = selectedBook,
            onDismiss = {
                showForm = false
                selectedBook = null
            },
            onSubmit = { payload ->
                if (selectedBook == null) {
                    bookViewModel.create(payload)
                } else {
                    bookViewModel.update(
                        selectedBook!!.id,
                        payload
                    )
                }
            }
        )
    }

    showDeleteDialog?.let { book ->
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = null
            },
            title = {
                Text("Hapus Buku")
            },
            text = {
                Column {
                    Text("Yakin ingin menghapus buku \"${book.title}\"?")
                    deleteError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            val result = bookViewModel.delete(book.id)

                            if (result == null) {
                                showDeleteDialog = null
                            } else {
                                deleteError = result
                            }
                        }
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = null
                    }
                ) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun BooksContent(
    search: String,
    onSearchChange: (String) -> Unit,
    onSearch: () -> Unit,
    books: List<BookModel>,
    loading: Boolean,
    loadingMore: Boolean,
    hasMore: Boolean,
    total: Int,
    error: String?,
    userName: String,
    onLoadMore: () -> Unit,
    onEdit: (BookModel) -> Unit,
    onDelete: (BookModel) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        Text(
            text = "Daftar Buku",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Login sebagai: $userName",
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                label = { Text("Cari buku") },
                singleLine = true
            )

            Spacer(modifier = Modifier.width(8.dp))

            Button(onClick = onSearch) {
                Text("Cari")
            }
        }

        Text(
            text = "Total buku: $total",
            modifier = Modifier.padding(vertical = 12.dp)
        )

        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (books.isEmpty()) {
            Text("Tidak ada buku ditemukan.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(
                    items = books,
                    key = { it.id }
                ) { book ->
                    BookCard(
                        book = book,
                        onEdit = { onEdit(book) },
                        onDelete = { onDelete(book) }
                    )
                }

                if (hasMore) {
                    item {
                        Button(
                            onClick = onLoadMore,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            enabled = !loadingMore
                        ) {
                            if (loadingMore) {
                                CircularProgressIndicator()
                            } else {
                                Text("Muat halaman berikutnya")
                            }
                        }
                    }
                }
            }
        }
    }
}