# Documentação de Transição para o Firebase — Clientta

Este documento descreve o estado atual da camada de dados preparada para o Firebase e os passos necessários para realizar a integração real com o Firebase Authentication e o Cloud Firestore quando autorizado pelo responsável do projeto.

## 1. O que já está pronto (Abstração desacoplada)
- **Modelagem de Usuário (`UsuarioEntity`)**: Compatível com a futura coleção `usuarios` do Firestore, contendo `uid`, `nome`, `email`, `tipoUsuario` (`ADMINISTRADOR`, `PROFISSIONAL`, `CLIENTE`), `ativo` e `dataCriacao`.
- **Interfaces de Contrato (`AuthDataSource` e `UsuarioRemoteDataSource`)**: Definem todas as operações de autenticação e CRUD de usuários de forma agnóstica.
- **Implementações Locais (`LocalAuthDataSource` e `LocalUsuarioDataSource`)**: Garantem funcionamento 100% offline via Room Database, mantendo a arquitetura MVVM intacta sem acoplamento direto das telas com o banco local.
- **Segurança de Senhas (`PasswordHasher`)**: Utiliza hashing seguro (SHA-256 com salt) para validação de credenciais locais.
- **Permissões de Rede**: Configurado `INTERNET` e `ACCESS_NETWORK_STATE` no Manifesto Android.

---

## 2. Passo a Passo para Integrar o Firebase (Quando Solicitado)

### Passo 2.1: Adicionar o arquivo de configuração
- Obtenha o arquivo `google-services.json` fornecido pelo administrador do projeto Firebase e coloque-o na pasta `app/` (`clientta/app/google-services.json`).

### Passo 2.2: Configurar o Gradle do Projeto (`build.gradle.kts` raiz)
Adicione o plugin do Google Services no projeto:
```kotlin
plugins {
    id("com.google.gms.google-services") version "4.4.1" apply false
}
```

### Passo 2.3: Configurar o Gradle do App (`app/build.gradle.kts`)
Adicione o plugin e as dependências do Firebase (utilizando o BoM):
```kotlin
plugins {
    id("com.google.gms.google-services")
}

dependencies {
    // Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:32.8.1"))
    
    // Firebase Authentication & Cloud Firestore
    implementation("com.google.firebase:firebase-auth-ktx")
    implementation("com.google.firebase:firebase-firestore-ktx")
}
```

### Passo 2.4: Implementar os DataSources Remotos
Crie novas classes (`FirebaseAuthDataSource` e `FirestoreUsuarioDataSource`) implementando `AuthDataSource` e `UsuarioRemoteDataSource` utilizando `FirebaseAuth.getInstance()` e `FirebaseFirestore.getInstance()`, e altere a injeção de dependência para apontar para as versões remotas.

---

## 3. Estrutura da Coleção "usuarios" no Firestore
Cada documento na coleção `usuarios` possui o ID correspondente ao `uid` gerado pelo Firebase Authentication:

```json
{
  "uid": "string (Firebase Auth UID)",
  "nome": "string",
  "email": "string",
  "tipoUsuario": "string (ADMINISTRADOR | PROFISSIONAL | CLIENTE)",
  "ativo": "boolean",
  "dataCriacao": "timestamp / number"
}
```

---

## 4. Rascunho de Regras de Segurança do Firestore (`firestore.rules`)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Função auxiliar para verificar autenticação
    function isAuthenticated() {
      return request.auth != null;
    }
    
    // Função para verificar se o usuário é administrador
    function isAdmin() {
      return isAuthenticated() && 
        get(/databases/$(database)/documents/usuarios/$(request.auth.uid)).data.tipoUsuario == 'ADMINISTRADOR';
    }

    match /usuarios/{userId} {
      // Leitura permitida para usuários autenticados
      allow read: if isAuthenticated();
      
      // Criação permitida apenas por administradores ou no cadastro próprio
      allow create: if isAuthenticated() && (request.auth.uid == userId || isAdmin());
      
      // Atualização: usuários comuns não podem alterar o próprio tipoUsuario nem o campo ativo
      allow update: if isAuthenticated() && (
        isAdmin() || 
        (request.auth.uid == userId && 
         request.resource.data.tipoUsuario == resource.data.tipoUsuario && 
         request.resource.data.ativo == resource.data.ativo)
      );
      
      allow delete: if isAdmin();
    }
  }
}
```
