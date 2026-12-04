package com.example.core.config

enum class AuthProviderMode(val displayLabel: String) {
    DEVELOPMENT_TEST_MODE("Development Testing Mode"),
    PRODUCTION_OTP_GATEWAY("Production OTP Gateway"),
}

data class AppConfig(
    val countryCode: String = "+91",
    val otpLength: Int = 6,
    val otpResendCooldownSeconds: Int = 30,
    val otpExpirySeconds: Int = 300,
    val maxOtpAttempts: Int = 5,
    val authProviderMode: AuthProviderMode = AuthProviderMode.DEVELOPMENT_TEST_MODE,
    val isLiveSmsGatewayConnected: Boolean = false,
)
