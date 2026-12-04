package com.example.data.auth

import com.example.core.config.AppConfig
import com.example.core.config.AuthProviderMode
import com.example.core.session.UserSession
import kotlinx.coroutines.delay
import java.security.SecureRandom
import java.util.UUID

/**
 * Explicit Development Testing Mode authentication provider.
 *
 * Security & honesty guarantees:
 * - Never uses a hardcoded OTP (such as "123456").
 * - Generates a fresh cryptographic random 6-digit OTP per request using [SecureRandom].
 * - Enforces expiry window and maximum failed attempt limits identical to production flows.
 * - Surfaces the generated code solely through [OtpChallenge.devGeneratedOtpForBanner] so
 *   the UI displays an unmistakable "Development Testing Mode" notice.
 */
class DevTestingOtpAuthProvider(
    private val config: AppConfig = AppConfig(),
    private val simulatedNetworkDelayMs: Long = 450L,
    private val clockMillis: () -> Long = { System.currentTimeMillis() },
) : AuthProvider {

    private data class ActiveOtpRecord(
        val verificationId: String,
        val countryCode: String,
        val mobileNumber: String,
        val code: String,
        val expiresAtMillis: Long,
        var failedAttempts: Int = 0,
    )

    private val secureRandom = SecureRandom()
    private val activeChallenges = mutableMapOf<String, ActiveOtpRecord>()

    override val mode: AuthProviderMode = AuthProviderMode.DEVELOPMENT_TEST_MODE

    override suspend fun requestOtp(countryCode: String, mobileNumber: String): OtpRequestResult {
        if (simulatedNetworkDelayMs > 0L) {
            delay(simulatedNetworkDelayMs)
        }
        val verificationId = "dev_ver_${UUID.randomUUID()}"
        val generatedCode = generateSixDigitCode()
        val expiresAt = clockMillis() + (config.otpExpirySeconds * 1000L)

        activeChallenges[verificationId] = ActiveOtpRecord(
            verificationId = verificationId,
            countryCode = countryCode,
            mobileNumber = mobileNumber,
            code = generatedCode,
            expiresAtMillis = expiresAt,
        )

        return OtpRequestResult.Success(
            OtpChallenge(
                verificationId = verificationId,
                countryCode = countryCode,
                mobileNumber = mobileNumber,
                resendCooldownSeconds = config.otpResendCooldownSeconds,
                expiresAtEpochMillis = expiresAt,
                authMode = mode,
                devGeneratedOtpForBanner = generatedCode,
            ),
        )
    }

    override suspend fun resendOtp(challenge: OtpChallenge): OtpRequestResult {
        activeChallenges.remove(challenge.verificationId)
        return requestOtp(challenge.countryCode, challenge.mobileNumber)
    }

    override suspend fun verifyOtp(
        challenge: OtpChallenge,
        enteredOtp: String,
    ): OtpVerificationResult {
        if (simulatedNetworkDelayMs > 0L) {
            delay(simulatedNetworkDelayMs)
        }

        val record = activeChallenges[challenge.verificationId]
            ?: return OtpVerificationResult.Expired

        val now = clockMillis()
        if (now > record.expiresAtMillis) {
            activeChallenges.remove(challenge.verificationId)
            return OtpVerificationResult.Expired
        }

        if (record.failedAttempts >= config.maxOtpAttempts) {
            activeChallenges.remove(challenge.verificationId)
            return OtpVerificationResult.AttemptsExhausted
        }

        val normalizedEntered = enteredOtp.filter { it.isDigit() }
        if (normalizedEntered == record.code) {
            activeChallenges.remove(challenge.verificationId)
            val session = UserSession(
                countryCode = record.countryCode,
                mobileNumber = record.mobileNumber,
                sessionToken = "dev_tok_${UUID.randomUUID()}",
                authMode = mode,
                signedInAtEpochMillis = now,
            )
            return OtpVerificationResult.Verified(session)
        }

        record.failedAttempts += 1
        val remaining = (config.maxOtpAttempts - record.failedAttempts).coerceAtLeast(0)
        return if (remaining == 0) {
            activeChallenges.remove(challenge.verificationId)
            OtpVerificationResult.AttemptsExhausted
        } else {
            OtpVerificationResult.InvalidCode(remainingAttempts = remaining)
        }
    }

    private fun generateSixDigitCode(): String {
        val number = secureRandom.nextInt(900_000) + 100_000
        return number.toString()
    }
}
