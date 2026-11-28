
package com.example.perpusapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.perpusapp.core.routes.AppRoutes
import com.example.perpusapp.ui.books.BooksScreen
import com.example.perpusapp.viewmodels.AuthViewModel
import com.example.perpusapp.viewmodels.BookViewModel

@Composable
fun AppNavHost(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    bookViewModel: BookViewModel
) {
    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH
    ) {
        composable(AppRoutes.SPLASH) {
            SplashScreen(
                authViewModel = authViewModel,
                onLogin = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }
                    }
                },
                onBooks = {
                    navController.navigate(AppRoutes.BOOKS) {
                        popUpTo(AppRoutes.SPLASH) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(AppRoutes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onRegister = {
                    authViewModel.clearError()
                    navController.navigate(AppRoutes.REGISTER)
                },
                onSuccess = {
                    navController.navigate(AppRoutes.BOOKS) {
                        popUpTo(AppRoutes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(AppRoutes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onLogin = {
                    authViewModel.clearError()
                    navController.popBackStack()
                },
                onSuccess = {
                    navController.navigate(AppRoutes.BOOKS) {
                        popUpTo(AppRoutes.REGISTER) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(AppRoutes.BOOKS) {
            BooksScreen(
                authViewModel = authViewModel,
                bookViewModel = bookViewModel,
                onLogout = {
                    navController.navigate(AppRoutes.LOGIN) {
                        popUpTo(AppRoutes.BOOKS) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun SplashScreen(
    authViewModel: AuthViewModel,
    onLogin: () -> Unit,
    onBooks: () -> Unit
) {
    LaunchedEffect(Unit) {
        authViewModel.restoreSession { user ->
            if (user != null) {
                onBooks()
            } else {
                onLogin()
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Perpustakaan",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        CircularProgressIndicator()
    }
}

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onRegister: () -> Unit,
    onSuccess: () -> Unit
) {
    val auth by authViewModel.state.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    AuthPage(
        title = "Masuk",
        error = auth.error
    ) {
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                authViewModel.clearError()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true,
            isError = auth.fieldErrors.containsKey("email")
        )

        auth.fieldErrors["email"]?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                authViewModel.clearError()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            isError = auth.fieldErrors.containsKey("password")
        )

        auth.fieldErrors["password"]?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                authViewModel.login(
                    email.trim(),
                    password
                ) {
                    onSuccess()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !auth.loading
        ) {
            if (auth.loading) {
                CircularProgressIndicator()
            } else {
                Text("Masuk")
            }
        }

        TextButton(
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Belum punya akun? Daftar")
        }
    }
}

@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onLogin: () -> Unit,
    onSuccess: () -> Unit
) {
    val auth by authViewModel.state.collectAsState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    AuthPage(
        title = "Daftar Akun",
        error = auth.error
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                authViewModel.clearError()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nama") },
            singleLine = true,
            isError = auth.fieldErrors.containsKey("name")
        )

        auth.fieldErrors["name"]?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                authViewModel.clearError()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true,
            isError = auth.fieldErrors.containsKey("email")
        )

        auth.fieldErrors["email"]?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                authViewModel.clearError()
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            isError = auth.fieldErrors.containsKey("password")
        )

        auth.fieldErrors["password"]?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmation,
            onValueChange = {
                confirmation = it
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Konfirmasi Password") },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (password != confirmation) {
                    return@Button
                }

                authViewModel.register(
                    name.trim(),
                    email.trim(),
                    password,
                    confirmation
                ) {
                    onSuccess()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !auth.loading
        ) {
            if (auth.loading) {
                CircularProgressIndicator()
            } else {
                Text("Daftar")
            }
        }

        TextButton(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Sudah punya akun? Masuk")
        }
    }
}

@Composable
private fun AuthPage(
    title: String,
    error: String?,
    content: @Composable () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            content()
        }
    }
}

@Composable
fun BooksScreen(
    authViewModel: AuthViewModel,
    bookViewModel: BookViewModel,
    onLogout: () -> Unit
) {
    val bookState by bookViewModel.state.collectAsState()
    val authState by authViewModel.state.collectAsState()

    var search by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        bookViewModel.load()
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                text = "Daftar Buku",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Login sebagai: ${authState.user?.name ?: "-"}"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = {
                        search = it
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Cari buku") },
                    singleLine = true
                )

                Button(
                    onClick = {
                        bookViewModel.load(search)
                    },
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Cari")
                }
            }

            Text(
                text = "Total buku: ${bookState.total}",
                modifier = Modifier.padding(vertical = 12.dp)
            )

            bookState.error?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (bookState.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = bookState.books,
                        key = { it.id }
                    ) { book ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = book.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Penulis: ${book.author}")
                            Text("Stok: ${book.stock}")
                        }
                    }

                    if (bookState.hasMore) {
                        item {
                            Button(
                                onClick = {
                                    bookViewModel.loadMore()
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !bookState.loadingMore
                            ) {
                                Text(
                                    if (bookState.loadingMore) {
                                        "Memuat..."
                                    } else {
                                        "Muat halaman berikutnya"
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    authViewModel.logout {
                        onLogout()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout")
            }
        }
    }
}
