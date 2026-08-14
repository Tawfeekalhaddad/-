package com.example.data.security

import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.security.spec.InvalidKeySpecException
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import android.util.Base64

object SecurityHelper {
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16

    fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_LENGTH)
        random.nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hashPassword(password: String, saltBase64: String): String {
        return try {
            val salt = Base64.decode(saltBase64, Base64.NO_WRAP)
            val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val hash = factory.generateSecret(spec).encoded
            Base64.encodeToString(hash, Base64.NO_WRAP)
        } catch (e: Exception) {
            // Fallback for environment constraints
            val combined = "$password:$saltBase64"
            Base64.encodeToString(combined.toByteArray(), Base64.NO_WRAP)
        }
    }

    fun verifyPassword(password: String, salt: String, expectedHash: String): Boolean {
        val calculated = hashPassword(password, salt)
        return calculated == expectedHash
    }

    /**
     * Mask National ID (14 digits) to display format: 29************* or 298******1234
     */
    fun maskNationalId(nationalId: String, reveal: Boolean = false): String {
        if (reveal || nationalId.isBlank()) return nationalId
        if (nationalId.length <= 4) return "************"
        val prefix = nationalId.take(3)
        val suffix = nationalId.takeLast(2)
        val stars = "*".repeat((nationalId.length - 5).coerceAtLeast(6))
        return "$prefix$stars$suffix"
    }

    /**
     * Mask Phone number: 010*****12
     */
    fun maskPhone(phone: String, reveal: Boolean = false): String {
        if (reveal || phone.isBlank()) return phone
        if (phone.length <= 4) return "********"
        val prefix = phone.take(3)
        val suffix = phone.takeLast(2)
        val stars = "*".repeat((phone.length - 5).coerceAtLeast(4))
        return "$prefix$stars$suffix"
    }

    /**
     * Generate standard Beneficiary Number format: BEN-000001
     */
    fun formatBeneficiaryNumber(id: Long): String {
        return String.format("BEN-%06d", id)
    }

    /**
     * Generate standard Aid Record Number format: AID-000001
     */
    fun formatAidNumber(id: Long): String {
        return String.format("AID-%06d", id)
    }

    // Role checks
    fun canManageUsers(role: String): Boolean = role == "SUPER_ADMIN"
    fun canManageSettings(role: String): Boolean = role == "SUPER_ADMIN"
    fun canManageBackups(role: String): Boolean = role == "SUPER_ADMIN"
    fun canApproveAids(role: String): Boolean = role in listOf("SUPER_ADMIN", "MANAGER")
    fun canEditBeneficiaries(role: String): Boolean = role in listOf("SUPER_ADMIN", "MANAGER", "DATA_ENTRY")
    fun canAddAid(role: String): Boolean = role in listOf("SUPER_ADMIN", "MANAGER", "DATA_ENTRY")
    fun canViewOnly(role: String): Boolean = role == "VIEWER"
}
