// Fronteira (Parte 2 - Duda): Implementação local de UsuarioRemoteDataSource baseada em Room.
// Motivo: Fornece persistência local simulando a Cloud Firestore.
// Se sumir: O gerenciamento de dados de usuários locais para a camada de abstração é perdido.

package com.example.clientta.data.datasource

import com.example.clientta.data.dao.UsuarioDao
import com.example.clientta.data.entity.UsuarioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class LocalUsuarioDataSource(
    private val usuarioDao: UsuarioDao
) : UsuarioRemoteDataSource {

    override suspend fun getUsuario(uid: String): Result<UsuarioEntity?> = withContext(Dispatchers.IO) {
        try {
            Result.success(usuarioDao.getByUid(uid))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun criarUsuario(usuario: UsuarioEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            usuarioDao.insert(usuario)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun atualizarUsuario(usuario: UsuarioEntity): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            usuarioDao.update(usuario)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
