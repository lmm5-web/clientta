// Fronteira (Parte 2 - Duda): Entidade Room modelada para compatibilidade futura com a coleção "usuarios" do Firestore.
// Motivo: Padroniza atributos como uid, nome, email, tipoUsuario, ativo e dataCriacao para autenticação e papéis.
// Se sumir: O sistema perde a estrutura unificada de usuários e suporte a diferentes tipos de acesso (Admin, Cliente, Profissional).

package com.example.clientta.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey
    val uid: String = UUID.randomUUID().toString(),
    val nome: String,
    val email: String,
    val tipoUsuario: String, // "ADMINISTRADOR", "PROFISSIONAL", "CLIENTE"
    val ativo: Boolean = true,
    val dataCriacao: Long = System.currentTimeMillis(),
    val senha: String
) {
    companion object {
        const val TIPO_ADMIN = "ADMINISTRADOR"
        const val TIPO_PROFISSIONAL = "PROFISSIONAL"
        const val TIPO_CLIENTE = "CLIENTE"
    }
}
