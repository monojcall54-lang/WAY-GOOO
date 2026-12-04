package com.example.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PinDrop
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.location.GeoPointData
import com.example.domain.location.HomeServiceCategory
import com.example.domain.location.RoadRoutePreview
import com.example.domain.location.RouteDistanceSource
import com.example.ui.components.ServiceCategoryIllustration
import com.example.ui.components.WayGoooEmblem
import com.example.ui.components.WayGoooInteractiveMap
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.TealMeridian
import com.example.ui.theme.WayGoooMonoLabelStyle

private data class HomeServiceCardSpec(
    val category: HomeServiceCategory,
    val titleRes: Int,
    val subtitleRes: Int,
    val vehiclesSummary: String,
)

private val HomeServicesList = listOf(
    HomeServiceCardSpec(
        category = HomeServiceCategory.BOOK_A_RIDE,
        titleRes = R.string.service_book_ride,
        subtitleRes = R.string.service_book_ride_sub,
        vehiclesSummary = "Bike, Priority Bike, Bike Share, Auto, Priority Auto, Lite Auto, Auto Share, AC/Non-AC Cab, Mini, Sedan, SUV, Premium Car, Pet-Friendly, Rentals, Outstation, Van, Tempo Traveller & Bus.",
    ),
    HomeServiceCardSpec(
        category = HomeServiceCategory.SEND_A_PARCEL,
        titleRes = R.string.service_send_parcel,
        subtitleRes = R.string.service_send_parcel_sub,
        vehiclesSummary = "Bike Parcel, Auto Delivery, and small goods intracity express couriers for documents, clothes, electronics & business packages.",
    ),
    HomeServiceCardSpec(
        category = HomeServiceCategory.GOODS_TRANSPORTATION,
        titleRes = R.string.service_goods_transport,
        subtitleRes = R.string.service_goods_transport_sub,
        vehiclesSummary = "Mini Truck, Pickup Truck, Medium Truck, Large Truck, Heavy Commercial Truck, Container Truck & Trailer Truck across all Indian states.",
    ),
    HomeServiceCardSpec(
        category = HomeServiceCategory.HOUSE_SHIFTING,
        titleRes = R.string.service_house_shifting,
        subtitleRes = R.string.service_house_shifting_sub,
        vehiclesSummary = "1 BHK to 4 BHK complete shifting, partial shifting, furniture transport, professional packing, labour, dismantling & optional insurance.",
    ),
    HomeServiceCardSpec(
        category = HomeServiceCategory.OFFERS,
        titleRes = R.string.service_offers,
        subtitleRes = R.string.service_offers_sub,
        vehiclesSummary = "First eligible passenger ride free, seasonal promotions, and referral coupons.",
    ),
    HomeServiceCardSpec(
        category = HomeServiceCategory.REWARDS,
        titleRes = R.string.service_rewards,
        subtitleRes = R.string.service_rewards_sub,
        vehiclesSummary = "100 completed eligible passenger rides unlock 2 free rides.",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTabScreen(
    uiState: HomeUiState,
    onOpenSearch: (SearchTarget) -> Unit,
    onMapDragged: (GeoPointData) -> Unit,
    onRequestGps: () -> Unit,
    onConfirmPickup: () -> Unit,
    onEnablePinDrag: () -> Unit,
    onOpenManualAddress: () -> Unit,
    onToggleMapExpanded: () -> Unit,
    onRemoveStop: (Int) -> Unit,
    onClearRoute: () -> Unit,
    onSelectService: (HomeServiceCategory) -> Unit,
    onDismissServicePreview: () -> Unit,
    onOpenNotifications: () -> Unit,
    onDismissNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val mapHeight by animateDpAsState(
        targetValue = if (uiState.isMapExpanded) 410.dp else 255.dp,
        label = "interactive_map_height",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("home_tab_list"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Header: WAY GOOO logo, current location selector, notification bell, profile icon
            item {
                HomeTopHeader(
                    currentLocationLabel = uiState.pickupLocation.compactCityState
                        .ifBlank { uiState.pickupLocation.shortTitle },
                    onLocationSelectorClick = { onOpenSearch(SearchTarget.Pickup) },
                    onNotificationsClick = onOpenNotifications,
                    onProfileClick = onOpenProfile,
                )
            }

            // 2. Interactive Map Card + Confirm Pickup / Edit Address strip
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column {
                            WayGoooInteractiveMap(
                                pickupLocation = uiState.pickupLocation,
                                stops = uiState.stops,
                                destinationLocation = uiState.destinationLocation,
                                routePreview = uiState.routePreview,
                                isPickupPinDragActive = uiState.isPickupPinDragActive,
                                isLocatingGps = uiState.isLocatingGps,
                                isReverseGeocodingPin = uiState.isReverseGeocodingPin,
                                isMapExpanded = uiState.isMapExpanded,
                                cameraCenterTarget = uiState.cameraCenterTarget,
                                cameraMoveSequence = uiState.cameraMoveSequence,
                                onMapDraggedToCenter = onMapDragged,
                                onRecenterGpsClicked = onRequestGps,
                                onToggleExpand = onToggleMapExpanded,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(mapHeight),
                            )

                            // Docked pickup confirmation & manual address correction bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(TealMeridian),
                                        )
                                        Text(
                                            text = if (uiState.isPickupConfirmed) {
                                                stringResource(R.string.home_pickup_confirmed)
                                            } else {
                                                stringResource(R.string.home_pickup_label)
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TealMeridian,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = uiState.pickupLocation.shortTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("home_pickup_summary_text"),
                                    )
                                    if (uiState.pickupLocation.formattedSubtitle.isNotBlank()) {
                                        Text(
                                            text = uiState.pickupLocation.formattedSubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    IconButton(
                                        onClick = onOpenManualAddress,
                                        modifier = Modifier.testTag("home_edit_address_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.EditLocationAlt,
                                            contentDescription = stringResource(R.string.home_edit_address),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    if (uiState.isPickupConfirmed) {
                                        FilledTonalButton(
                                            onClick = onEnablePinDrag,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("home_adjust_pin_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.PinDrop,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Adjust pin",
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    } else {
                                        Button(
                                            onClick = onConfirmPickup,
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("home_confirm_pickup_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.home_confirm_pickup),
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Graceful GPS permission / status banner
                    AnimatedVisibility(visible = !uiState.hasLocationPermission || uiState.gpsStatusMessage != null) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = uiState.gpsStatusMessage
                                        ?: stringResource(R.string.home_gps_permission_needed),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(
                                    onClick = onRequestGps,
                                    modifier = Modifier.testTag("home_allow_gps_button"),
                                ) {
                                    Text(
                                        text = stringResource(R.string.home_gps_grant_permission),
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Prominent "Where do you want to go?" Search & Multi-Stop Card
            item {
                MainSearchAndRouteCard(
                    uiState = uiState,
                    onOpenSearch = onOpenSearch,
                    onRemoveStop = onRemoveStop,
                    onClearRoute = onClearRoute,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }

            // 4. Service Categories Grid (6 clean, uncluttered cards)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = stringResource(R.string.home_services_heading),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )

                    val rows = HomeServicesList.chunked(2)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { spec ->
                                    ServiceCategoryCard(
                                        spec = spec,
                                        onClick = { onSelectService(spec.category) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Service Readiness Preview Sheet (for Book a Ride / Send a Parcel / Goods / House Shifting in Stage 2)
    uiState.selectedServicePreview?.let { category ->
        val spec = HomeServicesList.first { it.category == category }
        ServiceReadinessSheet(
            spec = spec,
            uiState = uiState,
            onPickDestination = {
                onDismissServicePreview()
                onOpenSearch(SearchTarget.Destination)
            },
            onDismiss = onDismissServicePreview,
        )
    }

    // Notifications Sheet
    if (uiState.showNotificationsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissNotifications,
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 32.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.notifications_title),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.align(Alignment.Start),
                )
                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.notifications_empty_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.notifications_empty_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onDismissNotifications,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(stringResource(R.string.legal_sheet_dismiss))
                }
            }
        }
    }
}

@Composable
private fun HomeTopHeader(
    currentLocationLabel: String,
    onLocationSelectorClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 16.dp, end = 12.dp, top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f),
        ) {
            WayGoooEmblem(size = 38.dp, cornerRadius = 11.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                onClick = onLocationSelectorClick,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.testTag("home_location_selector"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = currentLocationLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 175.dp),
                    )
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("home_notifications_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = stringResource(R.string.home_notifications_cd),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.testTag("home_profile_icon_button"),
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = stringResource(R.string.home_profile_cd),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MainSearchAndRouteCard(
    uiState: HomeUiState,
    onOpenSearch: (SearchTarget) -> Unit,
    onRemoveStop: (Int) -> Unit,
    onClearRoute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Prominent "Where do you want to go?" Search Bar
            Surface(
                onClick = { onOpenSearch(SearchTarget.Destination) },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.25.dp,
                        color = if (uiState.destinationLocation == null) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                    .testTag("home_where_to_search_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(SaffronVermilion.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = SaffronVermilion,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.destinationLocation?.shortTitle
                                ?: stringResource(R.string.home_search_prompt),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (uiState.destinationLocation != null) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (uiState.destinationLocation != null) {
                            Text(
                                text = uiState.destinationLocation.formattedSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    if (uiState.canAddMoreStops) {
                        Surface(
                            onClick = { onOpenSearch(SearchTarget.AddStop) },
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.testTag("home_add_stop_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = stringResource(R.string.home_add_stop),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            // Pickup & Multi-stop list
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onOpenSearch(SearchTarget.Pickup) }
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("home_pickup_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(TealMeridian),
                )
                Text(
                    text = "${stringResource(R.string.home_pickup_label)}: ${uiState.pickupLocation.shortTitle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (uiState.isPickupConfirmed) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = TealMeridian,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            uiState.stops.forEachIndexed { index, stop ->
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenSearch(SearchTarget.ReplaceStop(index)) }
                        .padding(start = 8.dp, end = 2.dp, top = 4.dp, bottom = 4.dp)
                        .testTag("home_stop_row_$index"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(SignalAmber),
                    )
                    Text(
                        text = "${stringResource(R.string.home_stop_label, index + 1)}: ${stop.shortTitle}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(
                        onClick = { onRemoveStop(index) },
                        modifier = Modifier.testTag("remove_stop_button_$index"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = stringResource(R.string.home_remove_stop_cd),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Road Route Preview Strip
            if (uiState.isCalculatingRoute || uiState.routePreview != null) {
                Spacer(modifier = Modifier.height(10.dp))
                RoadRoutePreviewBanner(
                    isCalculating = uiState.isCalculatingRoute,
                    route = uiState.routePreview,
                    onClearRoute = onClearRoute,
                )
            }
        }
    }
}

@Composable
private fun RoadRoutePreviewBanner(
    isCalculating: Boolean,
    route: RoadRoutePreview?,
    onClearRoute: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("road_route_preview_banner"),
    ) {
        if (isCalculating) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text(
                    text = stringResource(R.string.home_route_calculating),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        } else if (route != null) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Route,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "${route.formattedDistance}  •  ${route.formattedDuration}",
                            style = WayGoooMonoLabelStyle.copy(
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier.testTag("route_distance_duration_text"),
                        )
                    }
                    if (route.isInterstate) {
                        Surface(
                            shape = CircleShape,
                            color = TealMeridian,
                        ) {
                            Text(
                                text = "Interstate",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (route.source == RouteDistanceSource.OSRM_LIVE_ROAD) {
                            stringResource(R.string.home_route_live_osrm)
                        } else {
                            stringResource(R.string.home_route_offline_fallback)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onClearRoute,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.testTag("clear_route_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.home_clear_route),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceCategoryCard(
    spec: HomeServiceCardSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.testTag("service_card_${spec.category.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            ServiceCategoryIllustration(
                category = spec.category,
                size = 52.dp,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(spec.titleRes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = stringResource(spec.subtitleRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ServiceReadinessSheet(
    spec: HomeServiceCardSpec,
    uiState: HomeUiState,
    onPickDestination: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 28.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                ServiceCategoryIllustration(category = spec.category, size = 56.dp)
                Column {
                    Text(
                        text = stringResource(spec.titleRes),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    Text(
                        text = "Dedicated booking workflow unlocks in Stage ${spec.category.targetStage}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TealMeridian,
                    )
                }
            }

            Text(
                text = spec.vehiclesSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Pickup: ${uiState.pickupLocation.shortTitle}",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "Destination: ${uiState.destinationLocation?.shortTitle ?: "Not selected yet"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    uiState.routePreview?.let { route ->
                        Text(
                            text = "Road Route: ${route.formattedDistance} (${route.formattedDuration})",
                            style = WayGoooMonoLabelStyle.copy(color = MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (uiState.destinationLocation == null) {
                    Button(
                        onClick = onPickDestination,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text("Select Destination")
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(stringResource(R.string.legal_sheet_dismiss))
                }
            }
        }
    }
}
