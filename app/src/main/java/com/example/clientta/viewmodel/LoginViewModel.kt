// Fronteira (Parte 4 - Sofia): ViewModel de login integrado com AuthDataSource e preenchimento de UserSession.
// Motivo: Popula UserSession com o cliente ou profissional logado ao autenticar com sucesso, evitando crashes por nulos.
// Se sumir: As telas do aplicativo perdem o acesso aos dados da sessão do usuário logado.

package com.example.clientta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clientta.data.dao.ClienteDao
import com.example.clientta.data.dao.ProfissionalDao
import com.example.clientta.data.datasource.AuthDataSource
import com.example.clientta.data.entity.Cliente
import com.example.clientta.data.entity.Profissional
import com.example.clientta.data.entity.UsuarioEntity
import com.example.clientta.data.session.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authDataSource: AuthDataSource,
    private val clienteDao: ClienteDao,
    private val profissionalDao: ProfissionalDao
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
                    val tipoNormalizado = usuario.tipoUsuario.trim().uppercase()
                    if (tipoNormalizado == UsuarioEntity.TIPO_CLIENTE) {
                        val cliente = clienteDao.getByEmail(usuario.email) ?: Cliente(
                            nome = usuario.nome,
                            cpf = "000.000.000-00",
                            dataNascimento = "01/01/2000",
                            telefone = "(00) 00000-0000",
                            email = usuario.email,
                            senha = usuario.senha
                        )
                        UserSession.loginCliente(cliente)
                    } else {
                        val profissional = profissionalDao.getByEmail(usuario.email) ?: Profissional(
                            nome = usuario.nome,
                            email = usuario.email,
                            telefone = "(00) 00000-0000",
                            especialidade = "Estética Geral",
                            senha = usuario.senha,
                            ativo = usuario.ativo
                        )
                        UserSession.loginProfissional(profissional)
                    }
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
