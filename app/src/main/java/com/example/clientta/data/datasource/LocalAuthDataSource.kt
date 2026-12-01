// Fronteira (Parte 2 - Duda): Implementação local de AuthDataSource baseada em Room DAO.
// Motivo: Permite autenticação offline completa simulando o comportamento futuro do Firebase Auth.
// Se sumir: A autenticação local deixa de funcionar.

package com.example.clientta.data.datasource

import com.example.clientta.data.dao.UsuarioDao
import com.example.clientta.data.entity.UsuarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalAuthDataSource(
    private val usuarioDao: UsuarioDao
) : AuthDataSource {

    private var currentUser: UsuarioEntity? = null

    override suspend fun login(email: String, senha: String): Result<UsuarioEntity> = withContext(Dispatchers.IO) {
        try {
            val user = usuarioDao.getByEmail(email)
            if (user != null) {
                if (!user.ativo) {
                    return@withContext Result.failure(Exception("Usuário desativado."))
                }
                if (user.senha == senha) {
                    currentUser = user
                    Result.success(user)
                } else {
                    Result.failure(Exception("Senha incorreta."))
                }
            } else {
                Result.failure(Exception("Usuário não encontrado."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> = withContext(Dispatchers.IO) {
        currentUser = null
        Result.success(Unit)
    }

    override suspend fun getCurrentUser(): UsuarioEntity? {
        return currentUser
    }
}
