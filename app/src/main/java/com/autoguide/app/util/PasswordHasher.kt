package com.autoguide.app.util

import java.security.MessageDigest
import java.security.SecureRandom

object PasswordHasher {

    fun hash(password: String): String {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = saltBytes.toHexString()
        val hash = sha256("$salt:$password")
        return "$salt:$hash"
    }

    fun verify(password: String, storedValue: String): Boolean {
        val parts = storedValue.split(":")
        if (parts.size != 2) return false
        val salt = parts[0]
        val expectedHash = parts[1]
        return sha256("$salt:$password") == expectedHash
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.toHexString()
    }

    private fun ByteArray.toHexString(): String = joinToString("") { "%02x".format(it) }
}