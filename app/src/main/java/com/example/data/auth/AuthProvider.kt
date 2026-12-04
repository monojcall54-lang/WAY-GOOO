package com.example.data.auth

import com.example.core.config.AuthProviderMode
import com.example.core.session.UserSession

data class OtpChallenge(
    val verificationId: String,
    val countryCode: String,
    val mobileNumber: String,
    val resendCooldownSeconds: Int,
    val expiresAtEpochMillis: Long,
    val authMode: AuthProviderMode,
    /**
     * Populated ONLY by [DevTestingOtpAuthProvider] so developers/testers can see the
     * dynamically generated test OTP when no live SMS gateway is connected. Always null
     * in production providers.
     */
    val devGeneratedOtpForBanner: String? = null,
)

sealed interface OtpRequestResult {
    data class Success(val challenge: OtpChallenge) : OtpRequestResult
    data class Error(val message: String) : OtpRequestResult
}

sealed interface OtpVerificationResult {
    data class Verified(val session: UserSession) : OtpVerificationResult
    data class InvalidCode(val remainingAttempts: Int) : OtpVerificationResult
    data object Expired : OtpVerificationResult
    data object AttemptsExhausted : OtpVerificationResult
    data class Error(val message: String) : OtpVerificationResult
}

/**
 * Abstraction for mobile OTP authentication.
 * Stage 1 binds [DevTestingOtpAuthProvider] (explicit development testing mode with dynamic
 * random OTP generation, never hardcoded). Production SMS / Firebase Phone Auth providers
 * implement this interface without modifying UI screens or ViewModels.
 */
interface AuthProvider {
    val mode: AuthProviderMode
    suspend fun requestOtp(countryCode: String, mobileNumber: String): OtpRequestResult
    suspend fun resendOtp(challenge: OtpChallenge): OtpRequestResult
    suspend fun verifyOtp(challenge: OtpChallenge, enteredOtp: String): OtpVerificationResult
}
