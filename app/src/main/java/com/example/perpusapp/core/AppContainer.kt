package com.example.perpusapp.core

import android.content.Context
import com.example.perpusapp.repositories.AuthRepository
import com.example.perpusapp.repositories.BookRepository
import com.example.perpusapp.services.ApiService
import com.example.perpusapp.services.StorageService

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val storageService = StorageService(appContext)

    val apiService = ApiService(
        context = appContext,
        onUnauthorized = {
            storageService.clearToken()
        }
    )

    val authRepository = AuthRepository(
        api = apiService,
        storage = storageService
    )

    val bookRepository = BookRepository(
        api = apiService
    )
}