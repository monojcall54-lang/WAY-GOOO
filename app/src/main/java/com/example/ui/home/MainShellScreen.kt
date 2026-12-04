package com.example.ui.home

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.session.ThemeMode
import com.example.core.session.UserSession

private data class NavDestinationSpec(
    val tab: MainNavTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val MainNavDestinations = listOf(
    NavDestinationSpec(MainNavTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestinationSpec(MainNavTab.BOOKINGS, R.string.nav_bookings, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong),
    NavDestinationSpec(MainNavTab.OFFERS, R.string.nav_offers, Icons.Filled.LocalOffer, Icons.Outlined.LocalOffer),
    NavDestinationSpec(MainNavTab.REWARDS, R.string.nav_rewards, Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium),
    NavDestinationSpec(MainNavTab.PROFILE, R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.PersonOutline),
)

@Composable
fun MainShellScreen(
    session: UserSession,
    themeMode: ThemeMode,
    homeUiState: HomeUiState,
    homeViewModel: HomeViewModel,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
) {
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        homeViewModel.onLocationPermissionResult(granted)
    }

    val requestOrFetchGps = {
        if (homeUiState.hasLocationPermission) {
            homeViewModel.fetchCurrentGpsForPickup()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION,
                ),
            )
        }
    }

    LaunchedEffect(homeUiState.hasLocationPermission) {
        if (homeUiState.hasLocationPermission) {
            homeViewModel.fetchCurrentGpsForPickup()
        }
    }

    // Back from secondary tabs returns to Home tab cleanly
    BackHandler(enabled = homeUiState.selectedTab != MainNavTab.HOME && homeUiState.activeSearchTarget == null) {
        homeViewModel.selectTab(MainNavTab.HOME)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            if (useNavigationRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .testTag("main_navigation_rail"),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        MainNavDestinations.forEach { dest ->
                            val selected = homeUiState.selectedTab == dest.tab
                            val label = stringResource(dest.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { homeViewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.testTag("nav_tab_${dest.tab.name.lowercase()}"),
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        MainTabContent(
                            session = session,
                            themeMode = themeMode,
                            homeUiState = homeUiState,
                            homeViewModel = homeViewModel,
                            onRequestOrFetchGps = requestOrFetchGps,
                            onSelectThemeMode = onSelectThemeMode,
                            onSignOut = onSignOut,
                        )
                    }
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.testTag("main_bottom_navigation_bar"),
                        ) {
                            MainNavDestinations.forEach { dest ->
                                val selected = homeUiState.selectedTab == dest.tab
                                val label = stringResource(dest.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { homeViewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_tab_${dest.tab.name.lowercase()}"),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        MainTabContent(
                            session = session,
                            themeMode = themeMode,
                            homeUiState = homeUiState,
                            homeViewModel = homeViewModel,
                            onRequestOrFetchGps = requestOrFetchGps,
                            onSelectThemeMode = onSelectThemeMode,
                            onSignOut = onSignOut,
                        )
                    }
                }
            }
        }

        // Full-screen India-wide Location Search Overlay
        homeUiState.activeSearchTarget?.let { target ->
            LocationSearchOverlay(
                target = target,
                query = homeUiState.searchQuery,
                searchResults = homeUiState.searchResults,
                isSearching = homeUiState.isSearching,
                isLocatingGps = homeUiState.isLocatingGps,
                savedLocations = homeUiState.savedLocations,
                popularCorridors = homeUiState.popularCorridors,
                onQueryChanged = homeViewModel::onSearchQueryChanged,
                onSelectPlace = homeViewModel::selectPlaceForActiveTarget,
                onSelectCorridor = homeViewModel::selectPopularCorridor,
                onUseCurrentGps = requestOrFetchGps,
                onToggleFavourite = homeViewModel::toggleFavourite,
                onSaveAddressLabel = homeViewModel::saveAddressLabel,
                onClose = homeViewModel::closeLocationSearch,
            )
        }

        // Manual Pickup Address Correction Bottom Sheet
        if (homeUiState.showManualAddressSheet) {
            ManualAddressCorrectionSheet(
                currentPickup = homeUiState.pickupLocation,
                onSave = homeViewModel::saveManualPickupCorrection,
                onDismiss = homeViewModel::closeManualAddressSheet,
            )
        }
    }
}

@Composable
private fun MainTabContent(
    session: UserSession,
    themeMode: ThemeMode,
    homeUiState: HomeUiState,
    homeViewModel: HomeViewModel,
    onRequestOrFetchGps: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSignOut: () -> Unit,
) {
    when (homeUiState.selectedTab) {
        MainNavTab.HOME -> {
            HomeTabScreen(
                uiState = homeUiState,
                onOpenSearch = homeViewModel::openLocationSearch,
                onMapDragged = homeViewModel::onMapDraggedToPickupPoint,
                onRequestGps = onRequestOrFetchGps,
                onConfirmPickup = homeViewModel::confirmPickup,
                onEnablePinDrag = homeViewModel::enablePickupPinDrag,
                onOpenManualAddress = homeViewModel::openManualAddressSheet,
                onToggleMapExpanded = homeViewModel::toggleMapExpanded,
                onRemoveStop = homeViewModel::removeStop,
                onClearRoute = homeViewModel::clearRoute,
                onSelectService = homeViewModel::onServiceCategorySelected,
                onDismissServicePreview = homeViewModel::dismissServicePreview,
                onOpenNotifications = homeViewModel::openNotificationsSheet,
                onDismissNotifications = homeViewModel::closeNotificationsSheet,
                onOpenProfile = { homeViewModel.selectTab(MainNavTab.PROFILE) },
            )
        }

        MainNavTab.BOOKINGS -> {
            MyBookingsTabScreen(
                onGoToHome = { homeViewModel.selectTab(MainNavTab.HOME) },
            )
        }

        MainNavTab.OFFERS -> {
            OffersTabScreen()
        }

        MainNavTab.REWARDS -> {
            RewardsTabScreen()
        }

        MainNavTab.PROFILE -> {
            ProfileTabScreen(
                session = session,
                themeMode = themeMode,
                savedLocations = homeUiState.savedLocations,
                onSelectThemeMode = onSelectThemeMode,
                onEditSavedAddress = { label ->
                    homeViewModel.openLocationSearch(SearchTarget.SaveLabeledAddress(label))
                },
                onRemoveSavedAddress = homeViewModel::removeSavedAddress,
                onSignOut = onSignOut,
            )
        }
    }
}
