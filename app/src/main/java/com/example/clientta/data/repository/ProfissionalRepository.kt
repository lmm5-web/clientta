// Fronteira (Parte 2/4): Repositório de profissionais integrado com Room e sincronização de usuários no AuthDataSource.
// Motivo: Sincroniza profissionais cadastrados ou sincronizados com a tabela usuarios.
// Se sumir: Profissionais podem falhar ao autenticar pelo sistema unificado.

package com.example.clientta.data.repository

import com.example.clientta.data.dao.ProfissionalDao
import com.example.clientta.data.dao.UsuarioDao
import com.example.clientta.data.entity.Profissional
import com.example.clientta.data.entity.UsuarioEntity
import com.example.clientta.data.remote.RetrofitClient
import com.example.clientta.data.remote.api.ProfissionalApiService
import kotlinx.coroutines.flow.Flow

class ProfissionalRepository(
    private val profissionalDao: ProfissionalDao,
    private val usuarioDao: UsuarioDao,
    private val apiService: ProfissionalApiService = RetrofitClient.profissionalApiService
) {

    val allProfissionais: Flow<List<Profissional>> = profissionalDao.getAll()
    val profissionaisAtivos: Flow<List<Profissional>> = profissionalDao.getAtivos()

    fun getById(id: Long): Flow<Profissional?> = profissionalDao.getById(id)

    suspend fun getByEmail(email: String): Profissional? = profissionalDao.getByEmail(email)

    fun getByEspecialidade(especialidade: String): Flow<List<Profissional>> =
        profissionalDao.getByEspecialidade(especialidade)

    fun buscarProfissionais(query: String): Flow<List<Profissional>> =
        profissionalDao.buscarProfissionais(query)

    suspend fun login(email: String, senha: String): Profissional? = profissionalDao.login(email, senha)

    /**
     * Sincroniza a equipe de profissionais com o serviço remoto Retrofit e salva no banco Room local.
     */
    suspend fun sincronizarProfissionaisRemotos(): Result<Int> {
        return try {
            val response = apiService.getProfissionaisRemotos()
            if (response.isSuccessful) {
                val dtos = response.body() ?: emptyList()
                var count = 0
                dtos.forEach { dto ->
                    val prof = dto.toEntity()
                    profissionalDao.insert(prof)
                    usuarioDao.insert(
                        UsuarioEntity(
                            uid = "profissional_${prof.email.lowercase()}",
                            nome = prof.nome,
                            email = prof.email,
                            tipoUsuario = UsuarioEntity.TIPO_PROFISSIONAL,
                            ativo = prof.ativo,
                            senha = prof.senha
                        )
                    )
                    count++
                }
                Result.success(count)
            } else {
                Result.failure(Exception("Erro na resposta do servidor de profissionais: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun insert(profissional: Profissional): Result<Long> {
        return try {
            val id = profissionalDao.insert(profissional)
            usuarioDao.insert(
                UsuarioEntity(
                    uid = "profissional_${profissional.email.lowercase()}",
                    nome = profissional.nome,
                    email = profissional.email,
                    tipoUsuario = UsuarioEntity.TIPO_PROFISSIONAL,
                    ativo = profissional.ativo,
                    senha = profissional.senha
                )
            )
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun update(profissional: Profissional): Result<Unit> {
        return try {
            profissionalDao.update(profissional)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
