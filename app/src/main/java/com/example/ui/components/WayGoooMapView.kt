package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.FullscreenExit
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.domain.location.GeoPointData
import com.example.domain.location.LocationPlace
import com.example.domain.location.RoadRoutePreview
import com.example.ui.theme.MidnightIndigo
import com.example.ui.theme.SaffronVermilion
import com.example.ui.theme.TealMeridian
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.io.File

/**
 * Interactive OpenStreetMap view powered by osmdroid (100% free, zero API key, zero storage
 * permissions via app cacheDir). Supports multi-touch zoom, pan, drag-to-select center pickup
 * pin, custom Pickup/Stop/Destination markers, and real OSRM road route polyline preview.
 */
@Composable
fun WayGoooInteractiveMap(
    pickupLocation: LocationPlace,
    stops: List<LocationPlace>,
    destinationLocation: LocationPlace?,
    routePreview: RoadRoutePreview?,
    isPickupPinDragActive: Boolean,
    isLocatingGps: Boolean,
    isReverseGeocodingPin: Boolean,
    isMapExpanded: Boolean,
    cameraCenterTarget: GeoPointData?,
    cameraMoveSequence: Int,
    onMapDraggedToCenter: (GeoPointData) -> Unit,
    onRecenterGpsClicked: () -> Unit,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnDragged by rememberUpdatedState(onMapDraggedToCenter)
    val latestDragActive by rememberUpdatedState(isPickupPinDragActive)

    var mapViewRef by remember { mutableStateOf<MapView?>(null) }
    var lastAppliedCameraSeq by remember { mutableStateOf(0) }
    var isProgrammaticMove by remember { mutableStateOf(false) }

    // Configure osmdroid tile cache strictly inside app cacheDir (Play Policy compliant)
    remember(context) {
        val osmdroidBase = File(context.cacheDir, "osmdroid").apply { mkdirs() }
        val tileCache = File(osmdroidBase, "tiles").apply { mkdirs() }
        Configuration.getInstance().apply {
            userAgentValue = "WayGooo-Android/1.0 (${context.packageName})"
            osmdroidBasePath = osmdroidBase
            osmdroidTileCache = tileCache
        }
        true
    }

    DisposableEffect(lifecycleOwner, mapViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapViewRef?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapViewRef?.onDetach()
        }
    }

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .background(Color(0xFFE6ECE8))
            .testTag("waygooo_interactive_map"),
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    minZoomLevel = 4.2
                    maxZoomLevel = 19.0
                    isHorizontalMapRepetitionEnabled = false
                    isVerticalMapRepetitionEnabled = false
                    controller.setZoom(14.8)
                    controller.setCenter(
                        GeoPoint(pickupLocation.point.latitude, pickupLocation.point.longitude),
                    )
                    addMapListener(
                        object : MapListener {
                            override fun onScroll(event: ScrollEvent?): Boolean {
                                if (!isProgrammaticMove && latestDragActive) {
                                    val center = mapCenter
                                    latestOnDragged(GeoPointData(center.latitude, center.longitude))
                                }
                                return false
                            }

                            override fun onZoom(event: ZoomEvent?): Boolean = false
                        },
                    )
                    mapViewRef = this
                }
            },
            update = { mapView ->
                mapView.overlays.clear()

                // 1. Road route polyline (if destination selected)
                if (routePreview != null && routePreview.polylinePoints.size >= 2) {
                    val polyline = Polyline(mapView).apply {
                        setPoints(
                            routePreview.polylinePoints.map { GeoPoint(it.latitude, it.longitude) },
                        )
                        outlinePaint.color = AndroidColor.parseColor("#FF5A1F")
                        outlinePaint.strokeWidth = 11f
                        outlinePaint.strokeCap = Paint.Cap.ROUND
                        outlinePaint.strokeJoin = Paint.Join.ROUND
                    }
                    mapView.overlays.add(polyline)
                }

                // 2. Pickup marker (shown on map whenever not in active center-pin drag mode)
                if (!isPickupPinDragActive) {
                    mapView.overlays.add(
                        createPinMarker(
                            context = context,
                            mapView = mapView,
                            point = pickupLocation.point,
                            title = "Pickup: ${pickupLocation.shortTitle}",
                            badgeText = "P",
                            fillHex = "#00A896",
                        ),
                    )
                }

                // 3. Intermediate stops markers
                stops.forEachIndexed { idx, stop ->
                    mapView.overlays.add(
                        createPinMarker(
                            context = context,
                            mapView = mapView,
                            point = stop.point,
                            title = "Stop ${idx + 1}: ${stop.shortTitle}",
                            badgeText = "${idx + 1}",
                            fillHex = "#F59E0B",
                        ),
                    )
                }

                // 4. Destination marker
                if (destinationLocation != null) {
                    mapView.overlays.add(
                        createPinMarker(
                            context = context,
                            mapView = mapView,
                            point = destinationLocation.point,
                            title = "Drop: ${destinationLocation.shortTitle}",
                            badgeText = "D",
                            fillHex = "#FF5A1F",
                        ),
                    )
                }

                // 5. Animate camera only when cameraMoveSequence advances
                if (cameraMoveSequence != lastAppliedCameraSeq) {
                    lastAppliedCameraSeq = cameraMoveSequence
                    isProgrammaticMove = true
                    if (routePreview != null && routePreview.polylinePoints.size >= 2) {
                        val geoPoints = routePreview.polylinePoints.map {
                            GeoPoint(it.latitude, it.longitude)
                        }
                        val box = BoundingBox.fromGeoPointsSafe(geoPoints)
                        mapView.post {
                            runCatching {
                                mapView.zoomToBoundingBox(box, true, 96)
                            }
                            isProgrammaticMove = false
                        }
                    } else if (cameraCenterTarget != null) {
                        val target = GeoPoint(cameraCenterTarget.latitude, cameraCenterTarget.longitude)
                        mapView.controller.animateTo(target, 15.2, 450L)
                        mapView.postDelayed({ isProgrammaticMove = false }, 550L)
                    } else {
                        isProgrammaticMove = false
                    }
                }

                mapView.invalidate()
            },
        )

        // Center draggable pickup crosshair pin
        if (isPickupPinDragActive) {
            Column(
                modifier = Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MidnightIndigo.copy(alpha = 0.90f),
                    shadowElevation = 6.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isReverseGeocodingPin) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(12.dp),
                                strokeWidth = 1.8.dp,
                                color = Color.White,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = if (isReverseGeocodingPin) "Updating address…" else pickupLocation.shortTitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = TealMeridian,
                    modifier = Modifier.size(38.dp),
                )
                // Offset visual anchor upward so pin tip lands squarely on center point
                Spacer(modifier = Modifier.size(28.dp))
            }
        }

        // Top-left honest status chip (drag hint or no-fake-drivers notice)
        Surface(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
            shape = CircleShape,
            color = MidnightIndigo.copy(alpha = 0.84f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isPickupPinDragActive) TealMeridian else SaffronVermilion),
                )
                Text(
                    text = if (isPickupPinDragActive) {
                        stringResource(R.string.home_drag_map_hint)
                    } else {
                        stringResource(R.string.home_no_live_fleet_notice)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }

        // Top-right expand/collapse toggle
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            shadowElevation = 4.dp,
        ) {
            IconButton(
                onClick = onToggleExpand,
                modifier = Modifier.testTag("map_expand_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isMapExpanded) Icons.Outlined.FullscreenExit else Icons.Outlined.Fullscreen,
                    contentDescription = stringResource(R.string.home_expand_map_cd),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        // Bottom-right Zoom +/- and GPS recenter stack (48dp touch targets)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                shadowElevation = 4.dp,
            ) {
                Column {
                    IconButton(
                        onClick = { mapViewRef?.controller?.zoomIn() },
                        modifier = Modifier.testTag("map_zoom_in_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = stringResource(R.string.home_zoom_in_cd),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = { mapViewRef?.controller?.zoomOut() },
                        modifier = Modifier.testTag("map_zoom_out_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Remove,
                            contentDescription = stringResource(R.string.home_zoom_out_cd),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 5.dp,
            ) {
                IconButton(
                    onClick = onRecenterGpsClicked,
                    modifier = Modifier.testTag("map_recenter_gps_button"),
                ) {
                    if (isLocatingGps) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = stringResource(R.string.home_recenter_gps_cd),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

private fun createPinMarker(
    context: Context,
    mapView: MapView,
    point: GeoPointData,
    title: String,
    badgeText: String,
    fillHex: String,
): Marker {
    val sizePx = (36 * context.resources.displayMetrics.density).toInt().coerceAtLeast(64)
    val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = sizePx / 2f
    val cy = sizePx / 2f
    val radius = sizePx * 0.42f

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        style = Paint.Style.FILL
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor(fillHex)
        style = Paint.Style.FILL
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.WHITE
        textSize = sizePx * 0.44f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }

    canvas.drawCircle(cx, cy, radius + sizePx * 0.06f, borderPaint)
    canvas.drawCircle(cx, cy, radius, fillPaint)
    val textOffsetY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(badgeText, cx, textOffsetY, textPaint)

    return Marker(mapView).apply {
        position = GeoPoint(point.latitude, point.longitude)
        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
        this.title = title
        icon = BitmapDrawable(context.resources, bitmap)
    }
}
