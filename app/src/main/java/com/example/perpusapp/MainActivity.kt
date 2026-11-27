
package com.example.perpusapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.perpusapp.models.BookPage
import com.example.perpusapp.services.ApiService
import com.example.perpusapp.ui.theme.PerpusAppTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        apiService = ApiService(
            context = applicationContext,
            onUnauthorized = {
                runOnUiThread {
                    // Arahkan pengguna ke halaman login nanti.
                }
            }
        )

        setContent {
            PerpusAppTheme {

                var isLoading by remember {
                    mutableStateOf(true)
                }

                var resultText by remember {
                    mutableStateOf("Menghubungkan ke server...")
                }

                LaunchedEffect(Unit) {
                    try {
                        val response = withContext(Dispatchers.IO) {
                            apiService.get("books")
                        }

                        val json = response.body()

                        if (json == null || !json.isJsonObject) {
                            resultText = "Format respons API tidak sesuai."
                        } else {
                            val bookPage = BookPage.fromJson(
                                json.asJsonObject.toMap()
                            )

                            val bookTitles = bookPage.books.joinToString(
                                separator = "\n"
                            ) { book ->
                                "${book.id}. ${book.title} - ${book.author}"
                            }

                            resultText = buildString {
                                appendLine("Total buku: ${bookPage.total}")
                                appendLine(
                                    "Halaman: ${bookPage.currentPage} / ${bookPage.lastPage}"
                                )
                                appendLine(
                                    "Masih ada halaman berikutnya: ${bookPage.hasMore}"
                                )
                                appendLine()
                                appendLine("Daftar buku:")
                                append(
                                    bookTitles.ifBlank {
                                        "Belum ada data buku."
                                    }
                                )
                            }
                        }

                    } catch (e: Exception) {
                        resultText = e.message
                            ?: "Terjadi kesalahan saat menghubungkan ke server."
                    } finally {
                        isLoading = false
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Aplikasi Perpustakaan",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        Text(
                            text = "Pengujian REST API",
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(top = 24.dp)
                            )
                        } else {
                            Text(
                                text = resultText,
                                modifier = Modifier.padding(top = 24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
