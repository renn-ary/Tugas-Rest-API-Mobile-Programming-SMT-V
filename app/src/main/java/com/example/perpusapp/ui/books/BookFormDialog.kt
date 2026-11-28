package com.example.perpusapp.ui.books

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.perpusapp.core.network.ApiException
import com.example.perpusapp.models.BookModel
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun BookFormDialog(
    book: BookModel? = null,
    onDismiss: () -> Unit,
    onSubmit: suspend (Map<String, Any?>) -> ApiException?
) {
    val isEdit = book != null
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(book?.title.orEmpty()) }
    var author by remember { mutableStateOf(book?.author.orEmpty()) }
    var publisher by remember { mutableStateOf(book?.publisher.orEmpty()) }
    var isbn by remember { mutableStateOf(book?.isbn.orEmpty()) }
    var year by remember { mutableStateOf(book?.publishedYear?.toString().orEmpty()) }
    var stock by remember { mutableStateOf(book?.stock?.toString() ?: "0") }
    var description by remember { mutableStateOf(book?.description.orEmpty()) }

    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var fieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    var titleValidation by remember { mutableStateOf<String?>(null) }
    var authorValidation by remember { mutableStateOf<String?>(null) }
    var isbnValidation by remember { mutableStateOf<String?>(null) }
    var yearValidation by remember { mutableStateOf<String?>(null) }
    var stockValidation by remember { mutableStateOf<String?>(null) }

    fun validate(): Boolean {
        titleValidation = if (title.isBlank()) "Judul wajib diisi" else null
        authorValidation = if (author.isBlank()) "Penulis wajib diisi" else null
        isbnValidation = if (isbn.isBlank()) "ISBN wajib diisi" else null

        val yearValue = year.toIntOrNull()
        yearValidation = when {
            yearValue == null -> "Tahun harus berupa angka"
            yearValue < 1000 || yearValue > currentYear ->
                "Tahun harus antara 1000 dan $currentYear"
            else -> null
        }

        val stockValue = stock.toIntOrNull()
        stockValidation = when {
            stockValue == null -> "Stok harus berupa angka"
            stockValue < 0 -> "Stok tidak boleh negatif"
            else -> null
        }

        return titleValidation == null &&
            authorValidation == null &&
            isbnValidation == null &&
            yearValidation == null &&
            stockValidation == null
    }

    AlertDialog(
        onDismissRequest = {
            if (!saving) onDismiss()
        },
        title = {
            Text(if (isEdit) "Edit Buku" else "Tambah Buku")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (error != null) {
                    Text(
                        text = error.orEmpty(),
                        color = Color.Red,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                }

                BookInputField(
                    value = title,
                    label = "Judul *",
                    error = titleValidation ?: fieldErrors["title"],
                    enabled = !saving,
                    onValueChange = {
                        title = it
                        titleValidation = null
                        fieldErrors = fieldErrors - "title"
                    }
                )

                BookInputField(
                    value = author,
                    label = "Penulis *",
                    error = authorValidation ?: fieldErrors["author"],
                    enabled = !saving,
                    onValueChange = {
                        author = it
                        authorValidation = null
                        fieldErrors = fieldErrors - "author"
                    }
                )

                BookInputField(
                    value = publisher,
                    label = "Penerbit",
                    error = fieldErrors["publisher"],
                    enabled = !saving,
                    onValueChange = {
                        publisher = it
                        fieldErrors = fieldErrors - "publisher"
                    }
                )

                BookInputField(
                    value = isbn,
                    label = "ISBN *",
                    error = isbnValidation ?: fieldErrors["isbn"],
                    enabled = !saving,
                    onValueChange = {
                        isbn = it
                        isbnValidation = null
                        fieldErrors = fieldErrors - "isbn"
                    }
                )

                BookInputField(
                    value = year,
                    label = "Tahun Terbit *",
                    error = yearValidation ?: fieldErrors["published_year"],
                    enabled = !saving,
                    keyboardType = KeyboardType.Number,
                    onValueChange = {
                        year = it.filter(Char::isDigit)
                        yearValidation = null
                        fieldErrors = fieldErrors - "published_year"
                    }
                )

                BookInputField(
                    value = stock,
                    label = "Stok *",
                    error = stockValidation ?: fieldErrors["stock"],
                    enabled = !saving,
                    keyboardType = KeyboardType.Number,
                    onValueChange = {
                        stock = it.filter(Char::isDigit)
                        stockValidation = null
                        fieldErrors = fieldErrors - "stock"
                    }
                )

                BookInputField(
                    value = description,
                    label = "Deskripsi",
                    error = fieldErrors["description"],
                    enabled = !saving,
                    singleLine = false,
                    onValueChange = {
                        description = it
                        fieldErrors = fieldErrors - "description"
                    }
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !saving,
                onClick = {
                    if (!validate() || saving) return@Button

                    saving = true
                    error = null
                    fieldErrors = emptyMap()

                    val payload = mapOf(
                        "title" to title.trim(),
                        "author" to author.trim(),
                        "publisher" to publisher.trim().ifEmpty { null },
                        "isbn" to isbn.trim(),
                        "published_year" to year.toInt(),
                        "stock" to stock.toInt(),
                        "description" to description.trim().ifEmpty { null }
                    )

                    scope.launch {
                        try {
                            val result = onSubmit(payload)

                            if (result == null) {
                                onDismiss()
                            } else {
                                saving = false
                                fieldErrors = result.fieldErrors
                                error = if (result.fieldErrors.isEmpty()) {
                                    result.message
                                } else {
                                    null
                                }
                            }
                        } catch (e: Exception) {
                            saving = false
                            error = e.message ?: "Gagal menyimpan buku."
                        }
                    }
                }
            ) {
                if (saving) {
                    CircularProgressIndicator(
                        modifier = Modifier.padding(end = 8.dp),
                        strokeWidth = 2.dp
                    )
                }

                Text(if (isEdit) "Simpan" else "Tambah")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !saving,
                onClick = onDismiss
            ) {
                Text("Batal")
            }
        }
    )
}

@Composable
private fun BookInputField(
    value: String,
    label: String,
    error: String?,
    enabled: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 10.dp),
        label = { Text(label) },
        enabled = enabled,
        isError = error != null,
        supportingText = {
            if (error != null) Text(error)
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4
    )
}