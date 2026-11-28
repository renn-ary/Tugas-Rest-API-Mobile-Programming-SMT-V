package com.example.perpusapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.perpusapp.core.AppContainer
import com.example.perpusapp.ui.screens.AppNavHost
import com.example.perpusapp.ui.theme.PerpusAppTheme
import com.example.perpusapp.viewmodels.AppViewModelFactory
import com.example.perpusapp.viewmodels.AuthViewModel
import com.example.perpusapp.viewmodels.BookViewModel

class MainActivity : ComponentActivity() {

    private lateinit var appContainer: AppContainer
    private lateinit var viewModelFactory: AppViewModelFactory

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        appContainer = AppContainer(applicationContext)
        viewModelFactory = AppViewModelFactory(appContainer)

        setContent {
            PerpusAppTheme {
                val navController = rememberNavController()

                val authViewModel: AuthViewModel = viewModel(
                    factory = viewModelFactory
                )

                val bookViewModel: BookViewModel = viewModel(
                    factory = viewModelFactory
                )

                AppNavHost(
                    navController = navController,
                    authViewModel = authViewModel,
                    bookViewModel = bookViewModel
                )
            }
        }
    }
}