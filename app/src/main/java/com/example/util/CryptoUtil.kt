package com.example.util

import java.security.MessageDigest

object CryptoUtil {
    fun normalizeToE164(phoneNumber: String): String {
        val hasPlus = phoneNumber.trim().startsWith("+")
        val digits = phoneNumber.filter { it.isDigit() }
        return if (hasPlus) "+$digits" else "+$digits"
    }

    fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
