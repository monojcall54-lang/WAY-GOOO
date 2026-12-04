package com.example.ui.auth

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.config.AuthProviderMode
import com.example.core.session.ThemeMode
import com.example.ui.components.WayGoooWordmark
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.TealMeridian
import com.example.ui.theme.WayGoooMonoDigitStyle
import com.example.ui.theme.WayGoooMonoLabelStyle

private enum class LegalSheetType {
    TERMS,
    PRIVACY,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MobileLoginScreen(
    uiState: AuthUiState,
    themeMode: ThemeMode,
    onMobileChanged: (String) -> Unit,
    onClearMobile: () -> Unit,
    onContinueClicked: () -> Unit,
    onCycleTheme: () -> Unit,
) {
    var activeLegalSheet by remember { mutableStateOf<LegalSheetType?>(null) }
    var showAuthModeDialog by remember { mutableStateOf(false) }

    val errorText = when (uiState.mobileError) {
        MobileErrorType.NONE -> uiState.requestErrorMessage
        MobileErrorType.EMPTY -> stringResource(R.string.error_mobile_empty)
        MobileErrorType.INVALID_LENGTH -> stringResource(R.string.error_mobile_length)
        MobileErrorType.INVALID_PREFIX -> stringResource(R.string.error_mobile_prefix)
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mobile_login_screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Full-bleed edge-to-edge editorial mobility hero header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_login_mobility_hero_1796374324415),
                    contentDescription = stringResource(R.string.login_hero_content_description),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )

                // Top-to-bottom atmospheric scrim blending seamlessly into surface background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to MidnightIndigo.copy(alpha = 0.72f),
                                    0.45f to MidnightIndigo.copy(alpha = 0.18f),
                                    0.85f to MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                                    1.0f to MaterialTheme.colorScheme.background,
                                ),
                            ),
                        ),
                )

                // Top floating brand + utility controls inside status bar safe area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WayGoooWordmark(lightContent = true, showTagline = true)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val themeIcon = when (themeMode) {
                            ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                            ThemeMode.LIGHT -> Icons.Outlined.LightMode
                            ThemeMode.DARK -> Icons.Outlined.DarkMode
                        }
                        Surface(
                            shape = CircleShape,
                            color = MidnightIndigo.copy(alpha = 0.65f),
                        ) {
                            IconButton(
                                onClick = onCycleTheme,
                                modifier = Modifier.testTag("theme_toggle_button"),
                            ) {
                                Icon(
                                    imageVector = themeIcon,
                                    contentDescription = stringResource(R.string.login_theme_toggle_cd),
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }

            // Constrained form container for tablets & foldables
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 24.dp)
                    .navigationBarsPadding(),
            ) {
                // Auth provider transparency badge
                if (uiState.authProviderMode == AuthProviderMode.DEVELOPMENT_TEST_MODE) {
                    Surface(
                        onClick = { showAuthModeDialog = true },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.testTag("auth_mode_info_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = stringResource(R.string.login_auth_mode_info_cd),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = stringResource(R.string.login_auth_mode_dev_badge),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                Text(
                    text = stringResource(R.string.login_welcome_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.login_welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = stringResource(R.string.login_mobile_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(10.dp))

                IndianPhoneNumberInput(
                    digits = uiState.mobileInputDigits,
                    countryCode = uiState.countryCode,
                    isError = errorText != null,
                    enabled = !uiState.isRequestingOtp,
                    onValueChange = onMobileChanged,
                    onClear = onClearMobile,
                    onDone = onContinueClicked,
                )

                if (errorText != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.testTag("mobile_error_text"),
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onContinueClicked,
                    enabled = !uiState.isRequestingOtp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("continue_login_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    if (uiState.isRequestingOtp) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.login_sending_otp),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.login_continue_button),
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Security trust strip
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = TealMeridian,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Quick OTP sign-in — straight to booking with zero lengthy forms.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Accessible Terms & Privacy links with full 48dp touch area
                LegalLinksFooter(
                    onOpenTerms = { activeLegalSheet = LegalSheetType.TERMS },
                    onOpenPrivacy = { activeLegalSheet = LegalSheetType.PRIVACY },
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showAuthModeDialog) {
        AlertDialog(
            onDismissRequest = { showAuthModeDialog = false },
            title = {
                Text(
                    text = stringResource(R.string.login_auth_mode_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.login_auth_mode_dialog_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showAuthModeDialog = false },
                    modifier = Modifier.testTag("auth_mode_dialog_close"),
                ) {
                    Text(stringResource(R.string.login_dialog_close))
                }
            },
        )
    }

    activeLegalSheet?.let { sheetType ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeLegalSheet = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .navigationBarsPadding(),
            ) {
                Text(
                    text = if (sheetType == LegalSheetType.TERMS) {
                        stringResource(R.string.legal_terms_title)
                    } else {
                        stringResource(R.string.legal_privacy_title)
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (sheetType == LegalSheetType.TERMS) {
                        stringResource(R.string.legal_terms_summary)
                    } else {
                        stringResource(R.string.legal_privacy_summary)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = { activeLegalSheet = null },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("legal_sheet_close_button"),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(stringResource(R.string.legal_sheet_dismiss))
                }
            }
        }
    }
}

@Composable
private fun IndianPhoneNumberInput(
    digits: String,
    countryCode: String,
    isError: Boolean,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
) {
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        digits.length == 10 -> TealMeridian
        digits.isNotEmpty() -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outline
    }

    val countryDesc = stringResource(R.string.login_country_code_content_description)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface)
            .border(width = 1.5.dp, color = borderColor, shape = MaterialTheme.shapes.medium)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Tricolour-accented +91 India prefix badge
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.semantics { contentDescription = countryDesc },
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(CircleShape),
                ) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().background(SaffronVermilion))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.White))
                    Box(modifier = Modifier.weight(1f).fillMaxWidth().background(Color(0xFF138808)))
                }
                Text(
                    text = countryCode,
                    style = WayGoooMonoLabelStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (digits.isEmpty()) {
                Text(
                    text = stringResource(R.string.login_mobile_placeholder),
                    style = WayGoooMonoDigitStyle.copy(fontWeight = FontWeight.Normal),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                )
            }
            BasicTextField(
                value = digits,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = WayGoooMonoDigitStyle.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                visualTransformation = IndianPhoneVisualTransformation,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("mobile_number_input"),
            )
        }

        if (digits.isNotEmpty() && enabled) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.testTag("clear_mobile_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.login_clear_number_cd),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private object IndianPhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val formatted = if (raw.length > 5) {
            "${raw.substring(0, 5)} ${raw.substring(5)}"
        } else {
            raw
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                if (offset <= 5) offset else offset + 1

            override fun transformedToOriginal(offset: Int): Int =
                if (offset <= 5) offset else (offset - 1).coerceAtMost(raw.length)
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

@Composable
private fun LegalLinksFooter(
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(R.string.login_terms_prefix).trim(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(R.string.login_terms_link),
                style = MaterialTheme.typography.labelMedium.copy(
                    textDecoration = TextDecoration.Underline,
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onOpenTerms)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .testTag("terms_of_service_link"),
            )
            Text(
                text = stringResource(R.string.login_terms_and),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.login_privacy_link),
                style = MaterialTheme.typography.labelMedium.copy(
                    textDecoration = TextDecoration.Underline,
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onOpenPrivacy)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
                    .testTag("privacy_policy_link"),
            )
        }
    }
}
