// Fronteira (Parte 2 - Duda): Implementação local robusta de AuthDataSource para busca de usuários.
// Motivo: Melhora a busca por e-mail (com trim e lowerCase) para evitar erros de "usuário não encontrado".
// Se sumir: A autenticação local pode falhar por pequenas variações de maiúsculas/minúsculas no e-mail.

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
            val emailLimpo = email.trim().lowercase()
            val user = usuarioDao.getByEmail(emailLimpo) ?: usuarioDao.getByEmail(email.trim())
            if (user != null) {
                if (!user.ativo) {
                    return@withContext Result.failure(Exception("Usuário desativado."))
                }
                if (user.senha == senha.trim()) {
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
