# Guia de Estudo e Ensaio para Apresentação — Projeto Clientta

> **Aviso importante:** Este documento é um material de estudo, ensaio e preparação para a defesa oral perante a banca avaliadora. Ele **não** faz parte do código-fonte oficial do aplicativo. *(Sugestão: Adicione a pasta `estudo/` ao seu `.gitignore` local caso não deseje versioná-la).*

---

## 1. Como Usar Este Guia

Este guia foi elaborado para transformar a equipe em especialistas unificados no projeto **Clientta**, garantindo que todas as integrantes (Letícia, Ana Clara, Sofia e Maria Eduarda/Duda) compreendam tanto o que programaram diretamente quanto o trabalho desenvolvido pelas colegas.

- **Ordem sugerida de leitura:**
  1. Leia primeiro a **Seção 2** e a **Seção 3** para fixar a proposta de valor e o escopo.
  2. Estude a **Seção 4** (Visão do Usuário) e a **Seção 5** (Visão Técnica) em conjunto com o código aberto no Android Studio.
  3. Pratique os diagramas da **Seção 7** em voz alta.
  4. Simule as perguntas da **Seção 11** em duplas, revezando entre avaliador e apresentador.
  5. Leia o roteiro de demonstração (**Seção 10**) e faça um teste prático no emulador.

---

## 2. O Projeto em 30 Segundos, 2 Minutos e 5 Minutos

### Versão de 30 Segundos (Para qualquer pessoa)
> *"O Clientta é um aplicativo Android desenvolvido em Jetpack Compose para gerenciamento completo de atendimentos em espaços de beleza. Ele conecta clientes a profissionais de estética, permitindo agendamentos, controle de pré-atendimento, perfis com controle de permissões e funcionamento offline-first robusto com Room."*

### Versão de 2 Minutos (Resumo executivo)
> *"O problema que resolvemos é a desorganização no agendamento e na gestão de procedimentos em salões e clínicas de estética, onde planilhas ou papel falham em manter histórico e agilidade. O Clientta resolve isso oferecendo uma interface limpa e intuitiva dividida em dois grandes fluxos: o perfil do **Cliente** (que pode navegar por tratamentos, realizar agendamentos, preencher pré-atendimentos e gerenciar seu perfil) e o perfil do **Profissional/Administrador** (que gerencia a agenda, equipe e permissões). Sob o capô, utilizamos uma arquitetura MVVM limpa com StateFlow, banco local Room com suporte a sincronização via Retrofit (ViaCEP e serviços remotos), além de uma camada de autenticação e segurança com controle granular de acesso (`PermissionChecker`), tudo preparado para futura migração para o Firebase."*

### Versão de 5 Minutos (Detalhamento técnico para a banca)
> *"O Clientta foi construído seguindo rigorosamente os padrões modernos de desenvolvimento Android. Nossa arquitetura separa claramente as camadas de UI (`Jetpack Compose` e `Navigation Compose`), lógica de apresentação (`ViewModel` e `StateFlow`), persistência local (`Room Database` com entidades relacionais e migração segura) e comunicação remota (`Retrofit` para consumo de APIs como ViaCEP). 
> 
> Um dos grandes diferenciais técnicos do nosso projeto foi a implementação de uma camada de abstração de autenticação e dados (`AuthDataSource` e `UsuarioRemoteDataSource`). Isso significa que nosso app roda 100% offline utilizando o SQLite do Room, mas está totalmente desacoplado para receber o Firebase Authentication e Cloud Firestore no futuro sem que nenhuma tela ou ViewModel precise ser reescrita. 
> 
> Além disso, implementamos um sistema robusto de controle de acesso baseado em papéis (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`) gerenciado pelo `PermissionChecker` e validado com hash de senha seguro (`PasswordHasher`). Tratamos rigorosamente os quatro estados da tela (`Carregando`, `Vazio`, `Erro` e `Sucesso`) através de `UiState` com `sealed interface`, eliminando qualquer tela em branco para o usuário."*

---

## 3. O Que É o Projeto

### Problema Resolvido e Justificativa
Salões de beleza e clínicas de estética de pequeno e médio porte frequentemente lidam com agendamentos descentralizados, perda de histórico de clientes e falta de padronização nas informações pré-atendimento. O Clientta centraliza essas operações em um aplicativo móvel nativo, organizado e acessível.

### Funcionalidades e Estado Atual
1. **Autenticação e Registro Local:** Implementado (com hash de senha SHA-256 com salt e sessão persistente via `UserSession`).
2. **Catálogo de Tratamentos:** Implementado (com filtros por categoria e tratamento de estados `UiState`).
3. **Agendamentos:** Implementado (listagem, criação, pré-atendimento e cancelamento).
4. **Área Profissional / Administrativa:** Implementado (gestão de agendamentos e tela de gerenciamento de usuários `AdminUsuariosScreen`).
5. **Integração com API ViaCEP:** Implementado (preenchimento automático de endereço por CEP).
6. **Integração Real com Firebase:** Planejada / Ausente (abstratamente pronta através das interfaces de datasource, mas atualmente operando 100% via Room local).

### O que o Projeto NÃO Faz
O projeto não realiza cobranças/pagamentos online, não envia notificações push reais via FCM e não está integrado a servidores de produção em nuvem (opera em modo offline-first local).

---

## 4. Como Funciona (Visão do Usuário)

1. **Acesso Inicial (Login / Cadastro):** O usuário abre o app e se depara com a `LoginScreen`. Pode entrar com e-mail e senha ou acessar a tela de cadastro (`CadastroScreen`), que valida campos e busca o endereço automaticamente pelo CEP via Retrofit.
2. **Perfil Cliente (`InicioScreen` / `TratamentosScreen`):** O cliente visualiza a saudação personalizada, busca tratamentos por categoria, visualiza detalhes, faz agendamentos e preenche formulários de pré-atendimento.
3. **Acompanhamento (`AgendamentosListScreen`):** O usuário acompanha seus agendamentos ativos, concluídos ou cancelados, podendo realizar o pré-atendimento ou cancelar o horário.
4. **Perfil Profissional / Administrador (`AreaProfissionalScreen` / `AdminUsuariosScreen`):** Profissionais e administradores gerenciam a agenda e, no caso de administradores, controlam contas de usuários (ativando/desativando ou alterando papéis).

---

## 5. Como Foi Feito (Visão Técnica)

### 5.1 Tecnologias e Ferramentas
- **Kotlin & Android Studio:** Linguagem moderna e IDE oficial.
- **Jetpack Compose:** Toolkit declarativo moderno para construção de interfaces nativas.
- **Navigation Compose:** Gerenciamento de rotas e navegação entre telas.
- **Room Database:** ORM SQLite local para persistência estruturada (versão 3 com `fallbackToDestructiveMigration()`).
- **Retrofit & OkHttp:** Cliente HTTP para consumo de APIs REST (ViaCEP).
- **Coroutines & Flow:** Programação assíncrona reativa para emissão de estados e fluxos de dados no `ViewModel`.

### 5.2 Arquitetura e Organização
- **MVVM (Model-View-ViewModel):** Separação estrita entre a UI (`ui/screens/`), o estado/lógica de negócios (`viewmodel/`) e a persistência/dados (`data/`).
- **Injeção via `ViewModelFactory`:** Centraliza a criação dos ViewModels injetando os repositórios e data sources necessários.

### 5.3 Segurança e Permissões
- **`PasswordHasher`:** Gera hash seguro com salt para senhas locais.
- **`PermissionChecker`:** Valida de forma centralizada e normalizada se um determinado tipo de usuário (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`) possui a permissão necessária para executar uma ação.

---

## 6. Decisões de Projeto

| Decisão Tomada | Alternativa Existente | Provável Benefício | Vantagem | Desvantagem / Risco | Motivo Real (A equipe confirma) |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Room Database local** | SQLite puro / Realm | Facilidade de mapeamento objeto-relacional com suporte a Coroutines e Flow. | Consultas tipadas em tempo de compilação, offline-first. | Requer migrações manuais ou fallback. | [ Preencher pela equipe ] |
| **Abstração via Datasources (`AuthDataSource`)** | Acesso direto ao Room nos ViewModels | Prepara o app para receber Firebase no futuro sem reescrever UI. | Desacoplamento total da fonte de dados. | Mais camadas de código eboilerplate. | [ Preencher pela equipe ] |
| **`UiState` com Sealed Interface** | Booleanos soltos (isLoading, isEmpty) | Exaustividade garantida pelo compilador Kotlin (`when` exaustivo). | Elimina telas em branco e estados inválidos. | Exige padronização em todas as ViewModels. | [ Preencher pela equipe ] |
| **`fallbackToDestructiveMigration()`** | Escrever migrações SQL complexas | Agilidade extrema durante a fase de prototipagem e testes. | Evita crashes de schema incompatível em desenvolvimento. | Apaga os dados locais do usuário a cada mudança de versão. | [ Preencher pela equipe ] |

---

## 7. Diagramas para Entender e para Mostrar

### 7.1 Arquitetura Geral e Fluxo de Dados
```mermaid
graph TD
    UI[Jetpack Compose / Screens] -->|Observa StateFlow| VM[ViewModel]
    VM -->|Solicita Dados| REPO[Repository / DataSource]
    REPO -->|Consulta / Grava| ROOM[(Room Database / SQLite)]
    REPO -->|Consulta Externa| API[Retrofit / ViaCEP]
```
* **Como explicar em 30 segundos:** *"Nossa arquitetura segue o padrão MVVM com fluxo unidirecional. A tela observa o `StateFlow` exposto pelo `ViewModel`, que por sua vez busca os dados nos repositórios e data sources, seja de forma local no `Room` ou remota via `Retrofit`."*

---

## 8. Mapa de Quem Explica o Quê (Sugestão de Divisão de Fala)

| Parte da Apresentação | Sugestão de Integrante | Tempo Estimado |
| :--- | :--- | :--- |
| **Abertura, Problema e Visão Geral** | Letícia | 1 minuto |
| **Arquitetura de Dados, Room e Preparação Firebase** | Maria Eduarda (Duda) | 1 minuto e 30 segundos |
| **Sistema de Perfis, Permissões (`PermissionChecker`) e Telas Admin** | Ana Clara | 1 minuto e 30 segundos |
| **Autenticação, Hash de Senhas, Sessão e Demonstração Prática** | Sofia | 2 minutos |

### Troca de Conhecimento (O que TODAS precisam saber):
1. Onde fica o banco de dados e como ele é instanciado (`ClienttaDatabase`).
2. Como funciona a navegação principal (`NavGraph`).
3. O que é e para que serve o `UiState` nas telas.
4. Como o `PermissionChecker` restringe o acesso.
5. Como é feito o login e o controle da sessão (`UserSession`).

---

## 9. Roteiro da Apresentação (10 Minutos)

1. **Aboerutra (1 min - Letícia):** Apresentação da equipe, o problema enfrentado por espaços de beleza e a proposta do Clientta.
2. **Arquitetura e Camada de Dados (2 min - Duda):** Explicação da modelagem de entidades (`UsuarioEntity`, `Cliente`, `Profissional`), padrão `AuthDataSource` preparado para o Firebase e persistência com Room.
3. **Segurança e Permissões (2 min - Ana Clara):** Detalhamento do `PermissionChecker`, distinção entre papéis (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`) e gerenciamento de contas.
4. **Autenticação, Sessão e Demo (3 min - Sofia):** Explicação do hash seguro (`PasswordHasher`), sessão persistente (`UserSession`) e execução da demonstração ao vivo no emulador.
5. **Considerações Finais e Conclusão (2 min - Equipe):** Resumo dos aprendizados, limitações atuais e próximos passos (integração real com Firebase).

---

## 10. Roteiro da Demonstração (Plano A e Plano B)

### Preparação (Plano A - Ao Vivo)
1. Iniciar o emulador Android Studio.
2. Abrir o app (ele já inicia na tela de login com contas de teste pré-semeadas).
3. **Passo 1 (Login Administrador):** Entrar com `admin@clientta.com` / `admin`. Mostrar o painel e a tela de gerenciamento de usuários (`AdminUsuariosScreen`). Fazer logout.
4. **Passo 2 (Login Cliente & Agendamento):** Entrar com `cliente@clientta.com` / `123`. Navegar pelos tratamentos, visualizar estados (`UiState`), selecionar um procedimento e realizar um agendamento.
5. **Passo 3 (Acompanhamento):** Ir em "Meus Agendamentos", abrir o pré-atendimento e demonstrar a interatividade.

### Plano B (Se algo falhar)
Caso ocorra qualquer imprevisto no emulador durante a apresentação, a equipe deve manter a calma, explicar o fluxo exibindo diretamente os trechos de código correspondentes no Android Studio (`LoginViewModel.kt`, `PermissionChecker.kt`, `TratamentosScreen.kt`) e descrever o comportamento esperado com segurança.

---

## 11. Perguntas Que o Professor Pode Fazer (Com Respostas)

1. **P: Por que vocês usaram `fallbackToDestructiveMigration()` no Room?**
   - **R:** Para agilizar o desenvolvimento e testes em ambiente acadêmico, permitindo que o Room recrie o banco automaticamente em caso de mudanças de versão. Reconhecemos que em produção isso causaria perda de dados e exigiria migrações explícitas em SQL.
2. **P: Como funciona a segurança das senhas no aplicativo?**
   - **R:** As senhas locais são armazenadas utilizando hash seguro com salt (`PasswordHasher` com SHA-256), preparadas para serem substituídas de forma transparente pelo Firebase Authentication no futuro.
3. **P: Por que normalizar o tipo de usuário no `PermissionChecker`?**
   - **R:** Para evitar falhas de permissão causadas por variações de caixa (`uppercase()`) ou espaços em branco acidentais (`trim()`) no banco de dados.
4. **P: O aplicativo funciona sem internet?**
   - **R:** Sim, o app adota uma arquitetura *offline-first* baseada no Room Database para todas as operações locais, consumindo a internet apenas para serviços auxiliares como a consulta de CEP via Retrofit.

---

## 12. Pontos Fracos e Como Falar Sobre Eles
- **Ausência de Backend em Nuvem Real:** Admitir com maturidade que o app opera localmente (Room) por enquanto, mas ressaltar que a arquitetura foi inteiramente projetada com interfaces (`AuthDataSource`, `UsuarioRemoteDataSource`) para plugar o Firebase com zero alteração nas telas.
- **Modo de Migração do Room:** Explicar que o `fallbackToDestructiveMigration` foi uma escolha consciente para o MVP acadêmico, sabendo que em produção exigiria scripts de migração SQL.

---

## 13. Autoteste para a Equipe
- [ ] Sei explicar o padrão MVVM utilizado no projeto?
- [ ] Sei qual é a diferença entre os papéis de Administrador e Cliente?
- [ ] Sei onde fica a lógica de verificação de permissões?
- [ ] Sei demonstrar o app no emulador sem gaguejar?

---

## 14. Checklist Final Antes de Apresentar
- [ ] Projeto compila sem erros (`BUILD SUCCESSFUL`).
- [ ] Emulador rodando e contas de teste verificadas.
- [ ] Divisão de falas combinada entre Letícia, Duda, Ana Clara e Sofia.
- [ ] Cada integrante leu este guia ao menos uma vez.

---

## 15. Glossário
- **MVVM:** Arquitetura que separa a interface (View), a lógica de estado (ViewModel) e os dados (Model).
- **StateFlow:** Fluxo reativo do Kotlin Coroutines que mantém um valor de estado observável pela UI.
- **Sealed Interface:** Recurso do Kotlin que restringe hierarquias de classes a um conjunto fechado, garantindo `when` exaustivo no Compose.
- **Offline-first:** Estratégia de software que prioriza o funcionamento local antes de depender de rede.
