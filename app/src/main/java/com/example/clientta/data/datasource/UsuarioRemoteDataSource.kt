// Fronteira (Parte 2 - Duda): Interface abstrata para acesso a dados remotos/centrais de usuários.
// Motivo: Permite alternar facilmente entre Room local e Firebase Firestore no futuro sem alterar ViewModels.
// Se sumir: O repositório de usuários perde a abstração para operações de CRUD remoto.

package com.example.clientta.data.datasource

import com.example.clientta.data.entity.UsuarioEntity

interface UsuarioRemoteDataSource {
    suspend fun getUsuario(uid: String): Result<UsuarioEntity?>
    suspend fun criarUsuario(usuario: UsuarioEntity): Result<Unit>
    suspend fun atualizarUsuario(usuario: UsuarioEntity): Result<Unit>
}
