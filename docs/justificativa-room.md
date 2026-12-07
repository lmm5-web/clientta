# Defesa e Justificativa: Uso de `fallbackToDestructiveMigration()` no Room

**Autora:** Sofia (`sso6@discente.ifpe.edu.br`)

## Observação da Avaliação:
> *"O fallbackToDestructiveMigration apaga o banco do usuário a cada mudança de versão, então saiba justificar essa escolha na defesa (aceitável em desenvolvimento, não em produção)."*

## Justificativa Técnica para a Defesa:

### 1. Por que foi adotado no projeto atual?
Durante o ciclo de desenvolvimento acadêmico e prototipagem rápida do Clientta (fase de MVP), a modelagem de dados e o esquema do Room (`ClienttaDatabase`) sofreram adições frequentes de colunas e tabelas (como a introdução da tabela unificada de `usuarios`). 
O uso de `fallbackToDestructiveMigration()` garante que, ao atualizar a versão do banco no código, o Room recrie a base de dados de forma limpa e automatizada, evitando exceções de compilação ou falhas de migração manual na máquina dos avaliadores e desenvolvedores.

### 2. Riscos em Ambiente de Produção:
Em um cenário de aplicação comercial ou de produção real, o uso de `fallbackToDestructiveMigration()` é **inadequado e desaconselhado**, pois resultaria na **perda total dos dados locais do usuário** (agendamentos, cadastros, histórico) sempre que houvesse um update no aplicativo na Google Play Store.

### 3. Como seria feito em Produção?
Para um ambiente de produção, a estratégia correta consiste em:
- Remover o `fallbackToDestructiveMigration()`.
- Escrever **Migrações Explícitas** (`Migration(versionStart, versionEnd)`) utilizando comandos SQL `ALTER TABLE` seguros para preservar os dados existentes a cada incremento de versão.
