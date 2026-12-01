// Fronteira (Parte 2 - Duda): Interface abstrata para operações de autenticação.
// Motivo: Desacopla a camada de apresentação/lógica da implementação de auth (local vs Firebase Auth futuro).
// Se sumir: O aplicativo perde o contrato agnóstico de autenticação.

package com.example.clientta.data.datasource

import com.example.clientta.data.entity.UsuarioEntity

interface AuthDataSource {
    suspend fun login(email: String, senha: String): Result<UsuarioEntity>
    suspend fun logout(): Result<Unit>
    suspend fun getCurrentUser(): UsuarioEntity?
}
