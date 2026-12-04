package com.example.ui.auth

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DeveloperMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.TealMeridian
import com.example.ui.theme.WayGoooMonoDigitStyle
import com.example.ui.theme.WayGoooMonoLabelStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OtpVerificationScreen(
    uiState: AuthUiState,
    onOtpChanged: (String) -> Unit,
    onVerifyClicked: () -> Unit,
    onResendClicked: () -> Unit,
    onChangeNumberClicked: () -> Unit,
    onAutofillDevCode: () -> Unit,
) {
    BackHandler(enabled = !uiState.isVerifyingOtp) {
        onChangeNumberClicked()
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(uiState.activeChallenge?.verificationId) {
        runCatching { focusRequester.requestFocus() }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("otp_verification_screen"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(
                        onClick = onChangeNumberClicked,
                        enabled = !uiState.isVerifyingOtp,
                        modifier = Modifier.testTag("otp_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.otp_back_cd),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
            ) {
                Text(
                    text = stringResource(R.string.otp_screen_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.otp_sent_to),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = uiState.formattedMobileForDisplay,
                        style = WayGoooMonoLabelStyle.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                        modifier = Modifier.testTag("otp_target_phone_text"),
                    )
                    TextButton(
                        onClick = onChangeNumberClicked,
                        enabled = !uiState.isVerifyingOtp,
                        modifier = Modifier.testTag("change_number_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.otp_change_number),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }

                // Explicit Development Testing Mode banner (only when active provider supplies dynamic test code)
                val devOtpCode = uiState.activeChallenge?.devGeneratedOtpForBanner
                if (!devOtpCode.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    DevTestingOtpCard(
                        generatedOtp = devOtpCode,
                        enabled = !uiState.isVerifyingOtp,
                        onAutofill = onAutofillDevCode,
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                SixDigitOtpInput(
                    otpDigits = uiState.otpDigits,
                    isError = uiState.otpErrorMessage != null,
                    enabled = !uiState.isVerifyingOtp,
                    focusRequester = focusRequester,
                    onOtpChanged = onOtpChanged,
                    onDone = onVerifyClicked,
                )

                AnimatedVisibility(visible = uiState.otpErrorMessage != null) {
                    uiState.otpErrorMessage?.let { message ->
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp)
                                .testTag("otp_error_banner"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = onVerifyClicked,
                    enabled = uiState.canVerifyOtp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("verify_otp_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    if (uiState.isVerifyingOtp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.otp_verifying),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.otp_verify_button),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Resend OTP section with countdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.otp_resend_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    if (uiState.resendSecondsRemaining > 0) {
                        Text(
                            text = stringResource(
                                R.string.otp_resend_countdown,
                                uiState.resendSecondsRemaining,
                            ),
                            style = WayGoooMonoLabelStyle.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            modifier = Modifier
                                .padding(vertical = 12.dp)
                                .testTag("otp_resend_countdown_text"),
                        )
                    } else {
                        TextButton(
                            onClick = onResendClicked,
                            enabled = uiState.canResendOtp,
                            modifier = Modifier.testTag("resend_otp_button"),
                        ) {
                            if (uiState.isResendingOtp) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.otp_resend_action),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SixDigitOtpInput(
    otpDigits: String,
    isError: Boolean,
    enabled: Boolean,
    focusRequester: FocusRequester,
    onOtpChanged: (String) -> Unit,
    onDone: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) {
                runCatching { focusRequester.requestFocus() }
            },
        contentAlignment = Alignment.Center,
    ) {
        // Hidden synchronized BasicTextField supporting paste, backspace, keyboard Done & TalkBack
        BasicTextField(
            value = otpDigits,
            onValueChange = onOtpChanged,
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .size(1.dp)
                .alpha(0.01f)
                .focusRequester(focusRequester)
                .testTag("otp_input_field"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            for (index in 0 until 6) {
                val char = otpDigits.getOrNull(index)?.toString() ?: ""
                val isFocusedSlot = index == otpDigits.length && enabled
                val isFilled = char.isNotEmpty()
                val slotDesc = stringResource(R.string.otp_digit_box_cd, index + 1)

                val borderColor = when {
                    isError -> MaterialTheme.colorScheme.error
                    isFocusedSlot -> MaterialTheme.colorScheme.primary
                    isFilled -> TealMeridian
                    else -> MaterialTheme.colorScheme.outline
                }
                val bgColor = when {
                    isError -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f)
                    isFilled -> MaterialTheme.colorScheme.surface
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(60.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bgColor)
                        .border(
                            width = if (isFocusedSlot || isError) 2.dp else 1.25.dp,
                            color = borderColor,
                            shape = RoundedCornerShape(14.dp),
                        )
                        .semantics { contentDescription = slotDesc },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = char,
                        style = WayGoooMonoDigitStyle,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun DevTestingOtpCard(
    generatedOtp: String,
    enabled: Boolean,
    onAutofill: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dev_otp_banner"),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeveloperMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.otp_dev_banner_title),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.otp_dev_banner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = generatedOtp.chunked(3).joinToString(" "),
                    style = WayGoooMonoDigitStyle,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.testTag("dev_generated_otp_code"),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            FilledTonalButton(
                onClick = onAutofill,
                enabled = enabled,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.testTag("dev_autofill_otp_button"),
            ) {
                Text(
                    text = stringResource(R.string.otp_dev_autofill),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
