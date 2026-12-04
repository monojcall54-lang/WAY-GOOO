package com.example.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.location.SavedLocationsSnapshot
import com.example.domain.location.LocationPlace
import com.example.domain.location.PopularIndiaCorridor
import com.example.domain.location.SavedAddressLabel
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.TealMeridian

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSearchOverlay(
    target: SearchTarget,
    query: String,
    searchResults: List<LocationPlace>,
    isSearching: Boolean,
    isLocatingGps: Boolean,
    savedLocations: SavedLocationsSnapshot,
    popularCorridors: List<PopularIndiaCorridor>,
    onQueryChanged: (String) -> Unit,
    onSelectPlace: (LocationPlace) -> Unit,
    onSelectCorridor: (PopularIndiaCorridor) -> Unit,
    onUseCurrentGps: () -> Unit,
    onToggleFavourite: (LocationPlace) -> Unit,
    onSaveAddressLabel: (LocationPlace, SavedAddressLabel) -> Unit,
    onClose: () -> Unit,
) {
    BackHandler { onClose() }

    val focusRequester = remember { FocusRequester() }
    var selectedShortcutTab by remember { mutableIntStateOf(0) }
    val favouriteIds = remember(savedLocations.favouriteLocations) {
        savedLocations.favouriteLocations.map { it.id }.toSet()
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val titleText = when (target) {
        SearchTarget.Pickup -> stringResource(R.string.search_screen_title_pickup)
        SearchTarget.Destination -> stringResource(R.string.search_screen_title_destination)
        SearchTarget.AddStop -> stringResource(R.string.search_screen_title_stop, 1)
        is SearchTarget.ReplaceStop -> stringResource(R.string.search_screen_title_stop, target.index + 1)
        is SearchTarget.SaveLabeledAddress -> "Save ${target.label.displayName} Address"
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("location_search_overlay"),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("search_close_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.search_back_cd),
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
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
            ) {
                // India-wide search box
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChanged,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_input_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChanged("") },
                                modifier = Modifier.testTag("search_clear_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = stringResource(R.string.search_clear_cd),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp)
                        .focusRequester(focusRequester)
                        .testTag("location_search_input"),
                )

                // Use current GPS location row (for Pickup)
                if (target == SearchTarget.Pickup) {
                    Surface(
                        onClick = {
                            onUseCurrentGps()
                            onClose()
                        },
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp)
                            .testTag("search_use_gps_row"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (isLocatingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = TealMeridian,
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.MyLocation,
                                    contentDescription = null,
                                    tint = TealMeridian,
                                )
                            }
                            Text(
                                text = stringResource(R.string.home_use_current_location),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    if (query.isBlank()) {
                        // Popular India Interstate Corridors strip (when picking destination)
                        if (target == SearchTarget.Destination && popularCorridors.isNotEmpty()) {
                            item {
                                Text(
                                    text = stringResource(R.string.search_popular_corridors),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    items(popularCorridors, key = { it.id }) { corridor ->
                                        AssistChip(
                                            onClick = { onSelectCorridor(corridor) },
                                            label = {
                                                Text(
                                                    text = corridor.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Route,
                                                    contentDescription = null,
                                                    tint = SaffronVermilion,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            },
                                            modifier = Modifier.testTag("corridor_chip_${corridor.id}"),
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        // Recent / Saved / Favourites Segmented Control
                        item {
                            val tabs = listOf(
                                stringResource(R.string.search_tab_recent),
                                stringResource(R.string.search_tab_saved),
                                stringResource(R.string.search_tab_favourites),
                            )
                            SingleChoiceSegmentedButtonRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 6.dp),
                            ) {
                                tabs.forEachIndexed { idx, label ->
                                    SegmentedButton(
                                        selected = selectedShortcutTab == idx,
                                        onClick = { selectedShortcutTab = idx },
                                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                                        modifier = Modifier.testTag("search_shortcut_tab_$idx"),
                                    ) {
                                        Text(text = label, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        val activeShortcutList = when (selectedShortcutTab) {
                            0 -> savedLocations.recentSearches
                            1 -> savedLocations.savedAddresses
                            else -> savedLocations.favouriteLocations
                        }

                        if (activeShortcutList.isEmpty()) {
                            item {
                                val emptyText = when (selectedShortcutTab) {
                                    0 -> stringResource(R.string.search_empty_recent)
                                    1 -> stringResource(R.string.search_empty_saved)
                                    else -> stringResource(R.string.search_empty_favourites)
                                }
                                Text(
                                    text = emptyText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                                )
                            }
                        } else {
                            items(activeShortcutList, key = { "shortcut_${selectedShortcutTab}_${it.id}_${it.savedLabel}" }) { place ->
                                LocationResultRow(
                                    place = place,
                                    isFavourite = favouriteIds.contains(place.id),
                                    showQuickSaveActions = target !is SearchTarget.SaveLabeledAddress,
                                    onSelect = { onSelectPlace(place) },
                                    onToggleFavourite = { onToggleFavourite(place) },
                                    onSaveHome = { onSaveAddressLabel(place, SavedAddressLabel.HOME) },
                                    onSaveWork = { onSaveAddressLabel(place, SavedAddressLabel.WORK) },
                                )
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 20.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }

                        item {
                            Text(
                                text = "India Cities, States & Hubs",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 16.dp,
                                    bottom = 6.dp,
                                ),
                            )
                        }
                    }

                    if (isSearching) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(
                                    text = stringResource(R.string.search_searching_india),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    items(searchResults, key = { "res_${it.id}_${it.point.latitude}_${it.point.longitude}" }) { place ->
                        LocationResultRow(
                            place = place,
                            isFavourite = favouriteIds.contains(place.id),
                            showQuickSaveActions = target !is SearchTarget.SaveLabeledAddress,
                            onSelect = { onSelectPlace(place) },
                            onToggleFavourite = { onToggleFavourite(place) },
                            onSaveHome = { onSaveAddressLabel(place, SavedAddressLabel.HOME) },
                            onSaveWork = { onSaveAddressLabel(place, SavedAddressLabel.WORK) },
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationResultRow(
    place: LocationPlace,
    isFavourite: Boolean,
    showQuickSaveActions: Boolean,
    onSelect: () -> Unit,
    onToggleFavourite: () -> Unit,
    onSaveHome: () -> Unit,
    onSaveWork: () -> Unit,
) {
    val leadingIcon = when (place.savedLabel) {
        SavedAddressLabel.HOME -> Icons.Outlined.Home
        SavedAddressLabel.WORK -> Icons.Outlined.WorkOutline
        SavedAddressLabel.OTHER -> Icons.Outlined.BookmarkBorder
        null -> if (isFavourite) Icons.Rounded.Star else Icons.Outlined.LocationOn
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag("location_result_${place.id}"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (isFavourite) SignalAmber else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = place.shortTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    place.savedLabel?.let { label ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = label.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                if (place.formattedSubtitle.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = place.formattedSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            IconButton(
                onClick = onToggleFavourite,
                modifier = Modifier.testTag("fav_toggle_${place.id}"),
            ) {
                Icon(
                    imageVector = if (isFavourite) Icons.Rounded.Star else Icons.Outlined.StarBorder,
                    contentDescription = stringResource(R.string.search_toggle_fav_cd),
                    tint = if (isFavourite) SignalAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        if (showQuickSaveActions && place.savedLabel == null) {
            Row(
                modifier = Modifier.padding(start = 52.dp, top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                TextButton(
                    onClick = onSaveHome,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.search_save_home),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                TextButton(
                    onClick = onSaveWork,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkOutline,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.search_save_work),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualAddressCorrectionSheet(
    currentPickup: LocationPlace,
    onSave: (addressLine: String, landmark: String, cityState: String, pinCode: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var addressLine by remember(currentPickup.id) { mutableStateOf(currentPickup.addressLine.ifBlank { currentPickup.name }) }
    var landmark by remember(currentPickup.id) { mutableStateOf("") }
    var cityState by remember(currentPickup.id) { mutableStateOf(currentPickup.compactCityState) }
    var pinCode by remember(currentPickup.id) { mutableStateOf(currentPickup.pinCode) }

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
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.manual_address_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = stringResource(R.string.manual_address_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = addressLine,
                onValueChange = { addressLine = it },
                label = { Text(stringResource(R.string.manual_address_line1_label)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_address_line_input"),
            )

            OutlinedTextField(
                value = landmark,
                onValueChange = { landmark = it },
                label = { Text(stringResource(R.string.manual_address_landmark_label)) },
                singleLine = true,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("manual_address_landmark_input"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = cityState,
                    onValueChange = { cityState = it },
                    label = { Text(stringResource(R.string.manual_address_city_label)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1.4f),
                )
                OutlinedTextField(
                    value = pinCode,
                    onValueChange = { raw -> pinCode = raw.filter { it.isDigit() }.take(6) },
                    label = { Text(stringResource(R.string.manual_address_pincode_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onSave(addressLine, landmark, cityState, pinCode) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("manual_address_save_button"),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text(
                    text = stringResource(R.string.manual_address_save),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
