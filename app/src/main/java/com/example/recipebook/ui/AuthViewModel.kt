package com.example.recipebook.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipebook.data.repo.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val userId: String? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null
)

class AuthViewModel(private val repo: AuthRepository = AuthRepository()) : ViewModel() {
    private val _state = MutableStateFlow(AuthState(userId = repo.currentUserId()))
    val state: StateFlow<AuthState> = _state

    fun signIn(email: String, password: String) = viewModelScope.launch {
        val e = email.trim()
        val p = password
        if (e.isBlank() || p.isBlank()) {
            _state.value = _state.value.copy(error = "Заполни Email и пароль.", info = null)
            return@launch
        }
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null, info = null)
            repo.signIn(e, p)
            _state.value = _state.value.copy(userId = repo.currentUserId(), loading = false)
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun signUp(email: String, password: String) = viewModelScope.launch {
        val e = email.trim()
        val p = password
        if (e.isBlank() || p.isBlank()) {
            _state.value = _state.value.copy(error = "Заполни Email и пароль.", info = null)
            return@launch
        }
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null, info = null)
            repo.signUp(e, p)
            _state.value = _state.value.copy(userId = repo.currentUserId(), loading = false)
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun resetPassword(email: String) = viewModelScope.launch {
        val e = email.trim()
        if (e.isBlank()) {
            _state.value = _state.value.copy(error = "Введи Email, чтобы отправить письмо для сброса пароля.", info = null)
            return@launch
        }
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null, info = null)
            repo.resetPassword(e)
            _state.value = _state.value.copy(loading = false, info = "Письмо для сброса пароля отправлено")
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun updatePassword(newPassword: String) = viewModelScope.launch {
        runCatching {
            _state.value = _state.value.copy(loading = true, error = null, info = null)
            repo.updatePassword(newPassword)
            _state.value = _state.value.copy(loading = false, info = "Пароль обновлён")
        }.onFailure { _state.value = _state.value.copy(loading = false, error = ErrorMapper.map(it)) }
    }

    fun signOut() = viewModelScope.launch {
        repo.signOut()
        _state.value = AuthState(userId = null)
    }

    fun refreshSession() {
        _state.value = _state.value.copy(userId = repo.currentUserId())
    }
}
