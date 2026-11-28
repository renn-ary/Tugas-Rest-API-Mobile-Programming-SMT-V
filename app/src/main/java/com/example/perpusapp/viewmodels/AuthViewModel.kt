package com.example.perpusapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.perpusapp.core.network.ApiException
import com.example.perpusapp.models.UserModel
import com.example.perpusapp.repositories.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val user: UserModel? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap()
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun clearError() {
        _state.value = _state.value.copy(
            error = null,
            fieldErrors = emptyMap()
        )
    }

    fun restoreSession(
        onComplete: ((UserModel?) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null
            )

            try {
                val user = authRepository.restoreSession()

                _state.value = _state.value.copy(
                    user = user,
                    loading = false
                )

                onComplete?.invoke(user)
            } catch (error: Throwable) {
                val apiError = ApiException.from(error)

                _state.value = _state.value.copy(
                    user = null,
                    loading = false,
                    error = apiError.message,
                    fieldErrors = apiError.fieldErrors
                )

                onComplete?.invoke(null)
            }
        }
    }

    fun login(
        email: String,
        password: String,
        onSuccess: ((UserModel) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null,
                fieldErrors = emptyMap()
            )

            try {
                val user = authRepository.login(
                    email = email,
                    password = password
                )

                _state.value = _state.value.copy(
                    user = user,
                    loading = false,
                    error = null,
                    fieldErrors = emptyMap()
                )

                onSuccess?.invoke(user)
            } catch (error: Throwable) {
                val apiError = ApiException.from(error)

                _state.value = _state.value.copy(
                    loading = false,
                    error = apiError.message,
                    fieldErrors = apiError.fieldErrors
                )
            }
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        passwordConfirmation: String,
        onSuccess: ((UserModel) -> Unit)? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null,
                fieldErrors = emptyMap()
            )

            try {
                val user = authRepository.register(
                    name = name,
                    email = email,
                    password = password,
                    passwordConfirmation = passwordConfirmation
                )

                _state.value = _state.value.copy(
                    user = user,
                    loading = false,
                    error = null,
                    fieldErrors = emptyMap()
                )

                onSuccess?.invoke(user)
            } catch (error: Throwable) {
                val apiError = ApiException.from(error)

                _state.value = _state.value.copy(
                    loading = false,
                    error = apiError.message,
                    fieldErrors = apiError.fieldErrors
                )
            }
        }
    }

    fun logout(
        onComplete: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                loading = true,
                error = null
            )

            try {
                authRepository.logout()
            } catch (error: Throwable) {
                // Tetap hapus sesi lokal jika logout server gagal
            }

            _state.value = AuthState()

            onComplete?.invoke()
        }
    }
}