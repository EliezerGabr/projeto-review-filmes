package com.example.cinearquivo

import android.util.Base64
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.generators.PKCS5S2ParametersGenerator
import org.bouncycastle.crypto.params.KeyParameter
import java.security.MessageDigest
import java.security.SecureRandom

object PasswordHasher {
    private const val ITERATIONS = 600_000

    fun createSalt(): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        return Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun hash(password: String, salt: String): String {
        val generator = PKCS5S2ParametersGenerator(SHA256Digest())
        generator.init(
            password.toByteArray(Charsets.UTF_8),
            Base64.decode(salt, Base64.NO_WRAP),
            ITERATIONS
        )
        val key = generator.generateDerivedParameters(256) as KeyParameter
        return Base64.encodeToString(key.key, Base64.NO_WRAP)
    }

    fun matches(password: String, user: User): Boolean {
        val actual = Base64.decode(hash(password, user.passwordSalt), Base64.NO_WRAP)
        val expected = Base64.decode(user.passwordHash, Base64.NO_WRAP)
        return MessageDigest.isEqual(actual, expected)
    }
}
