package com.example

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.core.di.AppContainer
import com.example.ui.auth.AuthNavigationEvent
import com.example.ui.auth.AuthViewModel
import com.example.ui.auth.MobileLoginScreen
import com.example.ui.auth.OtpVerificationScreen
import com.example.ui.auth.SessionState
import com.example.ui.home.HomeViewModel
import com.example.ui.home.MainShellScreen
import com.example.ui.navigation.WayGoooRoutes
import com.example.ui.splash.SplashScreen
import com.example.ui.theme.WayGoooTheme

@Composable
fun WayGoooApp(appContainer: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(factory = appContainer.authViewModelFactory)
    val homeViewModel: HomeViewModel = viewModel(factory = appContainer.homeViewModelFactory)
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val themeMode by authViewModel.themeMode.collectAsStateWithLifecycle()
    val authUiState by authViewModel.uiState.collectAsStateWithLifecycle()
    val homeUiState by homeViewModel.uiState.collectAsStateWithLifecycle()

    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        authViewModel.navigationEvents.collect { event ->
            when (event) {
                AuthNavigationEvent.NavigateToOtp -> {
                    navController.navigate(WayGoooRoutes.ROUTE_OTP_VERIFICATION) {
                        launchSingleTop = true
                    }
                }
                AuthNavigationEvent.NavigateToHome -> {
                    navController.navigate(WayGoooRoutes.ROUTE_HOME) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                AuthNavigationEvent.NavigateToLogin -> {
                    navController.navigate(WayGoooRoutes.ROUTE_MOBILE_LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    WayGoooTheme(themeMode = themeMode) {
        NavHost(
            navController = navController,
            startDestination = WayGoooRoutes.ROUTE_SPLASH,
            enterTransition = {
                fadeIn(tween(260)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.Start,
                    tween(260),
                )
            },
            exitTransition = {
                fadeOut(tween(220))
            },
            popEnterTransition = {
                fadeIn(tween(220)) + slideIntoContainer(
                    AnimatedContentTransitionScope.SlideDirection.End,
                    tween(240),
                )
            },
            popExitTransition = {
                fadeOut(tween(220))
            },
        ) {
            composable(
                route = WayGoooRoutes.ROUTE_SPLASH,
                enterTransition = { fadeIn(tween(180)) },
                exitTransition = { fadeOut(tween(280)) },
            ) {
                SplashScreen(
                    sessionState = sessionState,
                    onNavigateToLogin = {
                        navController.navigate(WayGoooRoutes.ROUTE_MOBILE_LOGIN) {
                            popUpTo(WayGoooRoutes.ROUTE_SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(WayGoooRoutes.ROUTE_HOME) {
                            popUpTo(WayGoooRoutes.ROUTE_SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(route = WayGoooRoutes.ROUTE_MOBILE_LOGIN) {
                MobileLoginScreen(
                    uiState = authUiState,
                    themeMode = themeMode,
                    onMobileChanged = authViewModel::onMobileInputChanged,
                    onClearMobile = authViewModel::clearMobileInput,
                    onContinueClicked = authViewModel::requestOtp,
                    onCycleTheme = authViewModel::cycleThemeMode,
                )
            }

            composable(route = WayGoooRoutes.ROUTE_OTP_VERIFICATION) {
                OtpVerificationScreen(
                    uiState = authUiState,
                    onOtpChanged = authViewModel::onOtpChanged,
                    onVerifyClicked = authViewModel::verifyOtp,
                    onResendClicked = authViewModel::resendOtp,
                    onChangeNumberClicked = authViewModel::changePhoneNumber,
                    onAutofillDevCode = authViewModel::autofillDevTestOtp,
                )
            }

            composable(route = WayGoooRoutes.ROUTE_HOME) {
                val authenticated = sessionState as? SessionState.Authenticated
                if (authenticated != null) {
                    MainShellScreen(
                        session = authenticated.session,
                        themeMode = themeMode,
                        homeUiState = homeUiState,
                        homeViewModel = homeViewModel,
                        onSelectThemeMode = authViewModel::setThemeMode,
                        onSignOut = authViewModel::signOut,
                    )
                }
            }
        }
    }
}
