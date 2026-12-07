# Defesa e Justificativa: Normalização do Tipo de Usuário (`PermissionChecker`)

**Autora:** Ana Clara (`acln1@discente.ifpe.edu.br`)

## Pergunta da Defesa:
> *"Por que normalizar o tipo de usuário evita o furo de permissão que você corrigiu em 01/12?"*

## Resposta e Análise Técnica:
Durante o desenvolvimento do sistema de permissões no `PermissionChecker`, identificamos um vetor de falha potencial na checagem de papéis (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`). 

### 1. O Problema (Furo de Permissão):
No banco de dados ou em cadastros manuais, strings como `"administrador"`, `"Administrador"`, `" ADMINISTRADOR "` (com espaços extras) ou `"admin"` podiam ser inseridas. 
Caso o comparativo de permissão fosse estrito (`tipoUsuario == UsuarioEntity.TIPO_ADMIN`), um usuário cadastrado com `"administrador"` em minúsculas ou com espaços acidentalmente passaria na validação básica de string pura, mas falharia na chave do mapa `permissoesPorPerfil`, resultando em negação de acesso (falso negativo) ou, pior, caso houvesse correspondência parcial em inputs não tratados, poderia permitir escalação de privilégios (falso positivo).

### 2. A Solução (Normalização):
A normalização aplicada (`tipoUsuario.trim().uppercase()`):
- **Remove espaços em branco acidentais** nas extremidades (`trim()`).
- **Padroniza a caixa alta** (`uppercase()`), garantindo que `"administrador"`, `"Administrador"` e `"ADMINISTRADOR"` sejam avaliados de forma idêntica contra as chaves canônicas (`"ADMINISTRADOR"`).

Isso blinda a camada de segurança contra inconsistências de digitação e variações de input, garantindo que apenas usuários explicitamente autorizados obtenham acesso às rotas restritas.
