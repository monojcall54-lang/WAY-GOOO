package com.example.data.auth

import com.example.core.config.AuthProviderMode
import com.example.core.session.SessionStore
import com.example.core.session.ThemeMode
import com.example.core.session.UserSession
import kotlinx.coroutines.flow.Flow

class AuthRepository(
    private val authProvider: AuthProvider,
    private val sessionStore: SessionStore,
) {
    val sessionFlow: Flow<UserSession?> = sessionStore.sessionFlow
    val themeModeFlow: Flow<ThemeMode> = sessionStore.themeModeFlow
    val authProviderMode: AuthProviderMode = authProvider.mode

    suspend fun requestOtp(countryCode: String, mobileNumber: String): OtpRequestResult =
        authProvider.requestOtp(countryCode, mobileNumber)

    suspend fun resendOtp(challenge: OtpChallenge): OtpRequestResult =
        authProvider.resendOtp(challenge)

    suspend fun verifyOtp(challenge: OtpChallenge, enteredOtp: String): OtpVerificationResult {
        val result = authProvider.verifyOtp(challenge, enteredOtp)
        if (result is OtpVerificationResult.Verified) {
            sessionStore.saveSession(result.session)
        }
        return result
    }

    suspend fun signOut() {
        sessionStore.clearSession()
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        sessionStore.setThemeMode(themeMode)
    }
}
