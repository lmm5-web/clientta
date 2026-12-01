# Diagrama de Permissões e Perfis — Clientta

Este diagrama ilustra a hierarquia de perfis, o sistema de permissões granulares (`PermissionChecker`) e o fluxo de autorização no aplicativo Clientta.

```mermaid
graph TD
    A[Início do App / Login] --> B{Autenticação Local / Firebase}
    B -->|Sucesso| C{Tipo de Usuário?}
    
    C -->|ADMINISTRADOR| D[Acesso Total: Gestão de Usuários, Tratamentos, Agendamentos]
    C -->|PROFISSIONAL| E[Acesso Operacional: Agendamentos, Atendimentos, Tratamentos]
    C -->|CLIENTE| F[Acesso do Cliente: Agendar, Histórico, Meu Perfil]

    subgraph "Verificação de Permissões (PermissionChecker)"
        D -->|GERENCIAR_USUARIOS| G[AdminUsuariosScreen]
        E -->|CADASTRAR_TRATAMENTOS| H[Área Profissional]
        F -->|FAZER_AGENDAMENTO| I[Tela de Agendamento]
    end

    subgraph "Seed Inicial"
        J[Primeira Execução do App] --> K[Criação Automática do Admin Padrão]
    end

    subgraph "Bloqueio de Tentativa Indevida"
        L[Usuário Comum / Cliente] -->|Tenta acessar /admin| M[PermissionChecker Bloqueia]
        M --> N[Acesso Negado / Redirecionamento]
    end
```

## Resumo dos Perfis
1. **Administrador (`ADMINISTRADOR`)**: Privilégios máximos, incluindo ativar/desativar contas e gerenciar papéis.
2. **Profissional (`PROFISSIONAL`)**: Gestão de agenda e serviços do espaço de beleza.
3. **Cliente (`CLIENTE`)**: Realização de agendamentos e acompanhamento de pré-atendimento.
