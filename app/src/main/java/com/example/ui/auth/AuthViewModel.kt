package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.config.AppConfig
import com.example.core.config.AuthProviderMode
import com.example.core.session.ThemeMode
import com.example.core.session.UserSession
import com.example.data.auth.AuthRepository
import com.example.data.auth.OtpChallenge
import com.example.data.auth.OtpRequestResult
import com.example.data.auth.OtpVerificationResult
import com.example.domain.auth.IndianMobileValidator
import com.example.domain.auth.MobileValidationResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object Unauthenticated : SessionState
    data class Authenticated(val session: UserSession) : SessionState
}

enum class MobileErrorType {
    NONE,
    EMPTY,
    INVALID_LENGTH,
    INVALID_PREFIX,
}

sealed interface AuthNavigationEvent {
    data object NavigateToOtp : AuthNavigationEvent
    data object NavigateToHome : AuthNavigationEvent
    data object NavigateToLogin : AuthNavigationEvent
}

data class AuthUiState(
    val countryCode: String = "+91",
    val mobileInputDigits: String = "",
    val mobileError: MobileErrorType = MobileErrorType.NONE,
    val isRequestingOtp: Boolean = false,
    val requestErrorMessage: String? = null,
    val activeChallenge: OtpChallenge? = null,
    val otpDigits: String = "",
    val isVerifyingOtp: Boolean = false,
    val isResendingOtp: Boolean = false,
    val otpErrorMessage: String? = null,
    val resendSecondsRemaining: Int = 0,
    val authProviderMode: AuthProviderMode = AuthProviderMode.DEVELOPMENT_TEST_MODE,
) {
    val formattedMobileForDisplay: String
        get() = "$countryCode ${IndianMobileValidator.formatDisplay(activeChallenge?.mobileNumber ?: mobileInputDigits)}"

    val canSubmitMobile: Boolean
        get() = mobileInputDigits.length == 10 && !isRequestingOtp

    val canVerifyOtp: Boolean
        get() = otpDigits.length == 6 && !isVerifyingOtp && activeChallenge != null

    val canResendOtp: Boolean
        get() = resendSecondsRemaining == 0 && !isResendingOtp && !isVerifyingOtp && activeChallenge != null
}

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val appConfig: AppConfig,
) : ViewModel() {

    val sessionState: StateFlow<SessionState> = authRepository.sessionFlow
        .map { session ->
            if (session == null) SessionState.Unauthenticated else SessionState.Authenticated(session)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SessionState.Loading,
        )

    val themeMode: StateFlow<ThemeMode> = authRepository.themeModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ThemeMode.SYSTEM,
        )

    private val _uiState = MutableStateFlow(
        AuthUiState(
            countryCode = appConfig.countryCode,
            authProviderMode = authRepository.authProviderMode,
        ),
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<AuthNavigationEvent>(extraBufferCapacity = 4)
    val navigationEvents: SharedFlow<AuthNavigationEvent> = _navigationEvents.asSharedFlow()

    private var countdownJob: Job? = null

    fun onMobileInputChanged(raw: String) {
        val sanitized = IndianMobileValidator.sanitizeInput(raw)
        _uiState.update { state ->
            state.copy(
                mobileInputDigits = sanitized,
                mobileError = MobileErrorType.NONE,
                requestErrorMessage = null,
            )
        }
    }

    fun clearMobileInput() {
        _uiState.update { state ->
            state.copy(
                mobileInputDigits = "",
                mobileError = MobileErrorType.NONE,
                requestErrorMessage = null,
            )
        }
    }

    fun requestOtp() {
        val current = _uiState.value
        if (current.isRequestingOtp) return

        when (val validation = IndianMobileValidator.validate(current.mobileInputDigits)) {
            MobileValidationResult.Empty -> {
                _uiState.update { it.copy(mobileError = MobileErrorType.EMPTY) }
                return
            }
            MobileValidationResult.InvalidLength -> {
                _uiState.update { it.copy(mobileError = MobileErrorType.INVALID_LENGTH) }
                return
            }
            MobileValidationResult.InvalidIndianPrefix -> {
                _uiState.update { it.copy(mobileError = MobileErrorType.INVALID_PREFIX) }
                return
            }
            is MobileValidationResult.Valid -> {
                viewModelScope.launch {
                    _uiState.update {
                        it.copy(
                            isRequestingOtp = true,
                            mobileError = MobileErrorType.NONE,
                            requestErrorMessage = null,
                        )
                    }
                    when (val result = authRepository.requestOtp(current.countryCode, validation.normalizedTenDigits)) {
                        is OtpRequestResult.Success -> {
                            _uiState.update {
                                it.copy(
                                    isRequestingOtp = false,
                                    activeChallenge = result.challenge,
                                    otpDigits = "",
                                    otpErrorMessage = null,
                                )
                            }
                            startResendCountdown(result.challenge.resendCooldownSeconds)
                            _navigationEvents.emit(AuthNavigationEvent.NavigateToOtp)
                        }
                        is OtpRequestResult.Error -> {
                            _uiState.update {
                                it.copy(
                                    isRequestingOtp = false,
                                    requestErrorMessage = result.message,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun onOtpChanged(raw: String) {
        val sanitized = raw.filter { it.isDigit() }.take(appConfig.otpLength)
        _uiState.update { state ->
            state.copy(
                otpDigits = sanitized,
                otpErrorMessage = null,
            )
        }
    }

    fun autofillDevTestOtp() {
        val devCode = _uiState.value.activeChallenge?.devGeneratedOtpForBanner ?: return
        onOtpChanged(devCode)
    }

    fun verifyOtp() {
        val current = _uiState.value
        val challenge = current.activeChallenge ?: return
        if (current.isVerifyingOtp) return

        if (current.otpDigits.length != appConfig.otpLength) {
            _uiState.update {
                it.copy(otpErrorMessage = "Enter all ${appConfig.otpLength} digits to verify.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isVerifyingOtp = true, otpErrorMessage = null) }
            when (val result = authRepository.verifyOtp(challenge, current.otpDigits)) {
                is OtpVerificationResult.Verified -> {
                    countdownJob?.cancel()
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            activeChallenge = null,
                            otpDigits = "",
                            otpErrorMessage = null,
                            resendSecondsRemaining = 0,
                        )
                    }
                    _navigationEvents.emit(AuthNavigationEvent.NavigateToHome)
                }
                is OtpVerificationResult.InvalidCode -> {
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpErrorMessage = "Incorrect code. ${result.remainingAttempts} attempt(s) remaining.",
                        )
                    }
                }
                OtpVerificationResult.Expired -> {
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpErrorMessage = "This verification code has expired. Tap Resend OTP for a new code.",
                        )
                    }
                }
                OtpVerificationResult.AttemptsExhausted -> {
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpDigits = "",
                            otpErrorMessage = "Too many incorrect attempts. Please request a fresh OTP.",
                        )
                    }
                }
                is OtpVerificationResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isVerifyingOtp = false,
                            otpErrorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun resendOtp() {
        val current = _uiState.value
        val challenge = current.activeChallenge ?: return
        if (!current.canResendOtp) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResendingOtp = true, otpErrorMessage = null) }
            when (val result = authRepository.resendOtp(challenge)) {
                is OtpRequestResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isResendingOtp = false,
                            activeChallenge = result.challenge,
                            otpDigits = "",
                            otpErrorMessage = null,
                        )
                    }
                    startResendCountdown(result.challenge.resendCooldownSeconds)
                }
                is OtpRequestResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isResendingOtp = false,
                            otpErrorMessage = result.message,
                        )
                    }
                }
            }
        }
    }

    fun changePhoneNumber() {
        countdownJob?.cancel()
        _uiState.update {
            it.copy(
                activeChallenge = null,
                otpDigits = "",
                otpErrorMessage = null,
                resendSecondsRemaining = 0,
            )
        }
        viewModelScope.launch {
            _navigationEvents.emit(AuthNavigationEvent.NavigateToLogin)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            authRepository.setThemeMode(mode)
        }
    }

    fun cycleThemeMode() {
        val next = when (themeMode.value) {
            ThemeMode.SYSTEM -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.SYSTEM
        }
        setThemeMode(next)
    }

    fun signOut() {
        viewModelScope.launch {
            countdownJob?.cancel()
            authRepository.signOut()
            _uiState.update {
                AuthUiState(
                    countryCode = appConfig.countryCode,
                    authProviderMode = authRepository.authProviderMode,
                )
            }
            _navigationEvents.emit(AuthNavigationEvent.NavigateToLogin)
        }
    }

    private fun startResendCountdown(seconds: Int) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (remaining in seconds downTo 0) {
                _uiState.update { it.copy(resendSecondsRemaining = remaining) }
                if (remaining > 0) {
                    delay(1_000L)
                }
            }
        }
    }
}
