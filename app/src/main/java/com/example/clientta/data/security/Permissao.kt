// Fronteira (Parte 3 - Ana Clara): Definição de permissões granulares do sistema Clientta.
// Motivo: Padroniza as ações permitidas para cada perfil (Admin, Profissional, Cliente).
// Se sumir: O controle de acesso granular deixa de existir.

package com.example.clientta.data.security

enum class Permissao {
    GERENCIAR_USUARIOS,
    CADASTRAR_TRATAMENTOS,
    VER_TODOS_AGENDAMENTOS,
    GERENCIAR_AGENDAMENTOS,
    FAZER_AGENDAMENTO
}
