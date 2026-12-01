// Fronteira (Parte 4 - Sofia): ViewModel de login integrado com AuthDataSource e PermissionChecker.
// Motivo: Gerencia o fluxo de autenticação local, validação de status ativo e direcionamento por perfil.
// Se sumir: O login do aplicativo deixa de validar credenciais de forma segura.

package com.example.clientta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clientta.data.datasource.AuthDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authDataSource: AuthDataSource
) : ViewModel() {

    var emailState = MutableStateFlow("")
    var senhaState = MutableStateFlow("")

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _loginSuccessTipo = MutableStateFlow<String?>(null)
    val loginSuccessTipo: StateFlow<String?> = _loginSuccessTipo.asStateFlow()

    fun login() {
        val email = emailState.value.trim()
        val senha = senhaState.value.trim()

        if (email.isEmpty() || senha.isEmpty()) {
            _errorMessage.value = "Preencha todos os campos obrigatórios."
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = authDataSource.login(email, senha)
            result.onSuccess { usuario ->
                if (!usuario.ativo) {
                    _errorMessage.value = "Conta desativada. Entre em contato com o administrador."
                } else {
                    _loginSuccessTipo.value = usuario.tipoUsuario
                }
            }.onFailure { e ->
                _errorMessage.value = e.message ?: "E-mail ou senha incorretos."
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun resetSuccess() {
        _loginSuccessTipo.value = null
    }
}
