# Documentação da Camada de Domínio e Entidades — Clientta

**Autora:** Maria Eduarda (Duda) (`m.dudinha1384@gmail.com`)

## 1. Visão Geral
A modelagem de dados do Clientta foi estruturada para suportar o armazenamento local robusto via Room (offline-first) e garantir total compatibilidade com a futura integração ao Cloud Firestore (Firebase).

## 2. Entidades Principais
- **`Cliente`**: Armazena dados pessoais (nome, CPF, data de nascimento, telefone, email, senha) e endereço completo obtido via API ViaCEP, com suporte a formatação e mascaramento de CPF para privacidade.
- **`Profissional`**: Gerencia informações da equipe de profissionais de estética, especialidade e credenciais de acesso.
- **`UsuarioEntity`**: Entidade unificada de autenticação e controle de papéis (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`), preparada para espelhar a coleção `usuarios` do Firestore.
- **`Tratamento`**, **`Agendamento`**, **`PreAtendimento`**: Cobrem as operações principais do negócio de agendamento em espaço de beleza.
