package com.example.perpusapp.ui.books

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.perpusapp.models.BookModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete

@Composable
fun BookCard(
    book: BookModel,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var showDetail by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { showDetail = true }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "#${book.id}",
                    style = MaterialTheme.typography.labelSmall
                )

                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )

                Text(
                    text = "${book.author} · ${book.publishedYear} · Stok: ${book.stock}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit buku"
                    )
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus buku",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showDetail) {
        AlertDialog(
            onDismissRequest = { showDetail = false },
            title = {
                Text(book.title)
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Penulis: ${book.author}")

                    book.publisher?.let {
                        Text("Penerbit: $it")
                    }

                    Text("ISBN: ${book.isbn}")
                    Text("Tahun: ${book.publishedYear}")
                    Text("Stok: ${book.stock}")

                    if (!book.description.isNullOrBlank()) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 6.dp)
                        )

                        Text(book.description)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDetail = false }
                ) {
                    Text("Tutup")
                }
            }
        )
    }
}