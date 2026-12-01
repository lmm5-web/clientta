// Fronteira (Parte 3 - Ana Clara): Verificador central de permissões baseado no perfil do usuário.
// Motivo: Centraliza as regras de autorização para reutilização em telas e repositórios, com normalização de strings.
// Se sumir: O sistema perde a validação robusta de acesso por perfil.

package com.example.clientta.data.security

import com.example.clientta.data.entity.UsuarioEntity

object PermissionChecker {

    private val permissoesPorPerfil = mapOf(
        UsuarioEntity.TIPO_ADMIN to setOf(
            Permissao.GERENCIAR_USUARIOS,
            Permissao.CADASTRAR_TRATAMENTOS,
            Permissao.VER_TODOS_AGENDAMENTOS,
            Permissao.GERENCIAR_AGENDAMENTOS,
            Permissao.FAZER_AGENDAMENTO
        ),
        UsuarioEntity.TIPO_PROFISSIONAL to setOf(
            Permissao.CADASTRAR_TRATAMENTOS,
            Permissao.VER_TODOS_AGENDAMENTOS,
            Permissao.GERENCIAR_AGENDAMENTOS,
            Permissao.FAZER_AGENDAMENTO
        ),
        UsuarioEntity.TIPO_CLIENTE to setOf(
            Permissao.FAZER_AGENDAMENTO
        )
    )

    fun temPermissao(tipoUsuario: String, permissao: Permissao): Boolean {
        val tipoNormalizado = tipoUsuario.trim().uppercase()
        val permissoes = permissoesPorPerfil[tipoNormalizado] ?: emptyList()
        return permissoes.contains(permissao)
    }

    fun isAdmin(tipoUsuario: String): Boolean {
        val tipoNormalizado = tipoUsuario.trim().uppercase()
        return tipoNormalizado == UsuarioEntity.TIPO_ADMIN || tipoNormalizado == UsuarioEntity.TIPO_PROFISSIONAL
    }
}
