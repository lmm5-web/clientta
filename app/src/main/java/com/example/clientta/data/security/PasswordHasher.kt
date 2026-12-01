// Fronteira (Parte 4 - Sofia): Utilitário de hash seguro com salt para senhas locais.
// Nota: Trecho preparado para ser substituído pelo Firebase Authentication na integração futura.
// Se sumir: O armazenamento de senhas locais deixa de utilizar hash com salt.

package com.example.clientta.data.security

import java.security.MessageDigest

object PasswordHasher {
    fun hashPassword(password: String, salt: String = "ClienttaSalt2026"): String {
        val combined = password + salt
        val bytes = MessageDigest.getInstance("SHA-256").digest(combined.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(inputPassword: String, storedHash: String, salt: String = "ClienttaSalt2026"): Boolean {
        return hashPassword(inputPassword, salt) == storedHash
    }
}
