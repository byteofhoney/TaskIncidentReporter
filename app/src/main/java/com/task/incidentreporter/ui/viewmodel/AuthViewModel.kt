package com.task.incidentreporter.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.task.incidentreporter.data.model.User
import com.task.incidentreporter.data.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val error: String? = null
)

class AuthViewModel : ViewModel() {
    private val repository = AppRepository()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Check if user is already logged in
        repository.getCurrentUserId()?.let { userId ->

        }
    }

    fun signUp(name: String, email: String, password: String, role: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // First try to sign in (in case user already exists)
                val signInResult = repository.signIn(email, password)

                signInResult.onSuccess { user ->
                    // User exists and signed in successfully
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isAuthenticated = true,
                        user = user
                    )
                }.onFailure {
                    // User doesn't exist, create new user
                    val signUpResult = repository.signUp(name, email, password, role)

                    signUpResult.onSuccess { newUser ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            user = newUser
                        )
                    }.onFailure { signUpError ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = signUpError.message ?: "Registration failed"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Authentication failed"
                )
            }
        }
    }

    fun signOut() {
        repository.signOut()
        _uiState.value = AuthUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}