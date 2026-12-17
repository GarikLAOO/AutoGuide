package com.autoguide.app.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SecurityAndValidationTest {

    @Test
    fun `password hash uses salted SHA-256 format and verifies correctly`() {
        val hash1 = PasswordHasher.hash("secret123")
        val hash2 = PasswordHasher.hash("secret123")
        val parts = hash1.split(":")

        assertEquals(97, hash1.length)
        assertEquals(2, parts.size)
        assertEquals(32, parts[0].length)
        assertEquals(64, parts[1].length)
        assertNotEquals("secret123", hash1)
        assertNotEquals(hash1, hash2)

        assertTrue(PasswordHasher.verify("secret123", hash1))
        assertTrue(PasswordHasher.verify("secret123", hash2))
    }

    @Test
    fun `verify returns false for wrong password`() {
        val storedHash = PasswordHasher.hash("password1")

        assertFalse(PasswordHasher.verify("password2", storedHash))
    }

    @Test
    fun `different passwords produce different hashes`() {
        assertNotEquals(
            PasswordHasher.hash("password1"),
            PasswordHasher.hash("password2")
        )
    }

    @Test
    fun `validateProfileUpdate succeeds when password is blank and fields are valid`() {
        val error = InputValidator.validateProfileUpdate(
            name = "Ігор",
            email = "igor@autoguide.ua",
            newPassword = ""
        )
        assertNull(error)
    }

    @Test
    fun `validateProfileUpdate rejects too short name`() {
        val error = InputValidator.validateProfileUpdate(
            name = "А",
            email = "igor@autoguide.ua",
            newPassword = ""
        )
        assertNotNull(error)
    }

    @Test
    fun `validateProfileUpdate rejects invalid email`() {
        val error = InputValidator.validateProfileUpdate(
            name = "Ігор",
            email = "invalid-email",
            newPassword = ""
        )
        assertNotNull(error)
    }

    @Test
    fun `validateProfileUpdate rejects short new password when provided`() {
        val error = InputValidator.validateProfileUpdate(
            name = "Ігор",
            email = "igor@autoguide.ua",
            newPassword = "123"
        )
        assertNotNull(error)
    }
}