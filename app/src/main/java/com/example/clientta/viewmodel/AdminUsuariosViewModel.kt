// Fronteira (Parte 3 - Ana Clara): ViewModel para gerenciamento administrativo de usuários.
// Motivo: Fornece listagem, ativação/desativação e alteração de perfis de usuários para administradores.
// Se sumir: A tela de administração perde a lógica de controle de contas.

package com.example.clientta.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.clientta.data.dao.UsuarioDao
import com.example.clientta.data.entity.UsuarioEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AdminUsuariosViewModel(
    private val usuarioDao: UsuarioDao
) : ViewModel() {

    val usuarios: StateFlow<List<UsuarioEntity>> =
        usuarioDao.getAllUsuarios()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    fun alternarStatusUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            val atualizado = usuario.copy(ativo = !usuario.ativo)
            usuarioDao.update(atualizado)
        }
    }

    fun alterarTipoUsuario(usuario: UsuarioEntity, novoTipo: String) {
        viewModelScope.launch {
            val atualizado = usuario.copy(tipoUsuario = novoTipo)
            usuarioDao.update(atualizado)
        }
    }
}
