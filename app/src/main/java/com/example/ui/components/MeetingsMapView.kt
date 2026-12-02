package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessible
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Meeting
import com.example.ui.util.GeoPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sinh
import kotlin.math.tan

private object OsmTileCache {
    private val cache = object : LruCache<String, Bitmap>(64) {}
    private val inFlight = mutableSetOf<String>()
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun get(key: String): Bitmap? = cache.get(key)

    suspend fun fetchTile(z: Int, x: Int, y: Int): Bitmap? {
        val key = "$z/$x/$y"
        cache.get(key)?.let { return it }
        synchronized(inFlight) {
            if (!inFlight.add(key)) return null
        }
        return try {
            withContext(Dispatchers.IO) {
                val request = Request.Builder()
                    .url("https://tile.openstreetmap.org/$z/$x/$y.png")
                    .header("User-Agent", "ClearPath-Android/1.0 (AA Meeting Finder)")
                    .build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val bytes = resp.body?.bytes() ?: return@withContext null
                    val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                    if (bmp != null) {
                        cache.put(key, bmp)
                    }
                    bmp
                }
            }
        } catch (_: Exception) {
            null
        } finally {
            synchronized(inFlight) {
                inFlight.remove(key)
            }
        }
    }
}

@Composable
fun MeetingsMapView(
    meetings: List<Meeting>,
    userLocation: GeoPoint?,
    savedIds: Set<String>,
    onSelectMeetingDetail: (Meeting) -> Unit,
    onDirections: (Meeting) -> Unit,
    onToggleSave: (Meeting) -> Unit,
    onRequestLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mappableMeetings = remember(meetings) {
        meetings.filter { it.latitude != null && it.longitude != null }.take(250)
    }

    val initialCenter = remember(mappableMeetings.firstOrNull()?.id, userLocation) {
        when {
            userLocation != null && mappableMeetings.any {
                (it.distanceMilesFrom(userLocation.latitude, userLocation.longitude) ?: 9999.0) < 120.0
            } -> userLocation
            mappableMeetings.isNotEmpty() -> {
                val avgLat = mappableMeetings.take(40).mapNotNull { it.latitude }.average()
                val avgLng = mappableMeetings.take(40).mapNotNull { it.longitude }.average()
                GeoPoint(avgLat, avgLng)
            }
            userLocation != null -> userLocation
            else -> GeoPoint(37.7749, -122.4194)
        }
    }

    var centerLat by remember(initialCenter) { mutableDoubleStateOf(initialCenter.latitude) }
    var centerLng by remember(initialCenter) { mutableDoubleStateOf(initialCenter.longitude) }
    var zoom by remember { mutableDoubleStateOf(12.2) }
    var selectedPinMeeting by remember(meetings) { mutableStateOf<Meeting?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var tileRedrawTick by remember { mutableIntStateOf(0) }
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    val tileSizePx = with(density) { 256.dp.toPx() }
    val intZoom = zoom.toInt().coerceIn(3, 17)
    val scaleFactor = 2.0.pow(zoom - intZoom)
    val scaledTilePx = tileSizePx * scaleFactor

    // Preload visible OSM tiles asynchronously
    LaunchedEffect(centerLat, centerLng, intZoom, canvasSize) {
        if (canvasSize.width == 0 || canvasSize.height == 0) return@LaunchedEffect
        val maxTiles = 1 shl intZoom
        val centerWorldX = lonToTileX(centerLng, intZoom)
        val centerWorldY = latToTileY(centerLat, intZoom)
        val tilesAcross = ((canvasSize.width / scaledTilePx) / 2.0).toInt() + 2
        val tilesDown = ((canvasSize.height / scaledTilePx) / 2.0).toInt() + 2

        val startX = floor(centerWorldX).toInt() - tilesAcross
        val endX = floor(centerWorldX).toInt() + tilesAcross
        val startY = (floor(centerWorldY).toInt() - tilesDown).coerceAtLeast(0)
        val endY = (floor(centerWorldY).toInt() + tilesDown).coerceAtMost(maxTiles - 1)

        for (tx in startX..endX) {
            val wrappedX = ((tx % maxTiles) + maxTiles) % maxTiles
            for (ty in startY..endY) {
                val key = "$intZoom/$wrappedX/$ty"
                if (OsmTileCache.get(key) == null) {
                    coroutineScope.launch {
                        val bmp = OsmTileCache.fetchTile(intZoom, wrappedX, ty)
                        if (bmp != null) {
                            tileRedrawTick++
                        }
                    }
                }
            }
        }
    }

    val mapBgColor = MaterialTheme.colorScheme.surfaceContainerLow
    val gridColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    val pinPrimary = MaterialTheme.colorScheme.primary
    val pinSelected = MaterialTheme.colorScheme.tertiary
    val pinOutline = MaterialTheme.colorScheme.surfaceContainerLowest
    val userDotColor = Color(0xFF1A73E8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(mapBgColor)
            .testTag("meetings_map_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val nextZoom = (zoom + ln(zoomChange.toDouble()) / ln(2.0)).coerceIn(4.0, 17.0)
                        val worldSize = tileSizePx * 2.0.pow(nextZoom)
                        val currentPxX = lonToWorldPx(centerLng, worldSize) - pan.x
                        val currentPxY = latToWorldPx(centerLat, worldSize) - pan.y
                        centerLng = worldPxToLon(currentPxX, worldSize).coerceIn(-179.9, 179.9)
                        centerLat = worldPxToLat(currentPxY, worldSize).coerceIn(-82.0, 82.0)
                        zoom = nextZoom
                    }
                }
                .pointerInput(mappableMeetings, centerLat, centerLng, zoom, canvasSize) {
                    detectTapGestures { tapOffset ->
                        if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                        val worldSize = tileSizePx * 2.0.pow(zoom)
                        val cx = lonToWorldPx(centerLng, worldSize)
                        val cy = latToWorldPx(centerLat, worldSize)
                        val hitRadiusPx = 30.dp.toPx()

                        var bestMatch: Meeting? = null
                        var bestDist = Float.MAX_VALUE
                        for (m in mappableMeetings) {
                            val lat = m.latitude ?: continue
                            val lng = m.longitude ?: continue
                            val sx = (lonToWorldPx(lng, worldSize) - cx + canvasSize.width / 2f).toFloat()
                            val sy = (latToWorldPx(lat, worldSize) - cy + canvasSize.height / 2f).toFloat()
                            val dist = hypot(tapOffset.x - sx, tapOffset.y - sy)
                            if (dist <= hitRadiusPx && dist < bestDist) {
                                bestDist = dist
                                bestMatch = m
                            }
                        }
                        selectedPinMeeting = bestMatch
                    }
                }
        ) {
            // Read tick so Compose redraws as OSM tiles arrive
            val unusedTick = tileRedrawTick
            if (unusedTick < 0) return@Canvas

            val maxTiles = 1 shl intZoom
            val centerTileX = lonToTileX(centerLng, intZoom)
            val centerTileY = latToTileY(centerLat, intZoom)

            // Subtle cartographic grid fallback while tiles load
            val gridStep = 48.dp.toPx()
            var gx = 0f
            while (gx < size.width) {
                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                gx += gridStep
            }
            var gy = 0f
            while (gy < size.height) {
                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                gy += gridStep
            }

            // Render visible OSM tiles
            val tilesAcross = ((size.width / scaledTilePx) / 2.0).toInt() + 2
            val tilesDown = ((size.height / scaledTilePx) / 2.0).toInt() + 2
            val startX = floor(centerTileX).toInt() - tilesAcross
            val endX = floor(centerTileX).toInt() + tilesAcross
            val startY = (floor(centerTileY).toInt() - tilesDown).coerceAtLeast(0)
            val endY = (floor(centerTileY).toInt() + tilesDown).coerceAtMost(maxTiles - 1)
            val drawTileInt = scaledTilePx.toInt() + 2

            for (tx in startX..endX) {
                val wrappedX = ((tx % maxTiles) + maxTiles) % maxTiles
                val left = ((tx - centerTileX) * scaledTilePx + size.width / 2.0).toInt()
                for (ty in startY..endY) {
                    val top = ((ty - centerTileY) * scaledTilePx + size.height / 2.0).toInt()
                    val bmp = OsmTileCache.get("$intZoom/$wrappedX/$ty")
                    if (bmp != null) {
                        drawImage(
                            image = bmp.asImageBitmap(),
                            dstOffset = IntOffset(left, top),
                            dstSize = IntSize(drawTileInt, drawTileInt)
                        )
                    }
                }
            }

            val worldSize = tileSizePx * 2.0.pow(zoom)
            val cx = lonToWorldPx(centerLng, worldSize)
            val cy = latToWorldPx(centerLat, worldSize)

            // Draw user geolocation indicator
            if (userLocation != null) {
                val ux = (lonToWorldPx(userLocation.longitude, worldSize) - cx + size.width / 2.0).toFloat()
                val uy = (latToWorldPx(userLocation.latitude, worldSize) - cy + size.height / 2.0).toFloat()
                if (ux in -40f..(size.width + 40f) && uy in -40f..(size.height + 40f)) {
                    drawCircle(
                        color = userDotColor.copy(alpha = 0.22f),
                        radius = 22.dp.toPx(),
                        center = Offset(ux, uy)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 9.dp.toPx(),
                        center = Offset(ux, uy)
                    )
                    drawCircle(
                        color = userDotColor,
                        radius = 6.5.dp.toPx(),
                        center = Offset(ux, uy)
                    )
                }
            }

            // Draw meeting pins (selected pin drawn last so it sits on top)
            val pinRadius = 10.dp.toPx()
            val selectedId = selectedPinMeeting?.id
            val orderedMeetings = mappableMeetings.sortedBy { it.id == selectedId }

            for (meeting in orderedMeetings) {
                val lat = meeting.latitude ?: continue
                val lng = meeting.longitude ?: continue
                val mx = (lonToWorldPx(lng, worldSize) - cx + size.width / 2.0).toFloat()
                val my = (latToWorldPx(lat, worldSize) - cy + size.height / 2.0).toFloat()
                if (mx !in -32f..(size.width + 32f) || my !in -32f..(size.height + 32f)) continue

                val isSelected = meeting.id == selectedId
                val r = if (isSelected) pinRadius * 1.35f else pinRadius
                val fill = if (isSelected) pinSelected else pinPrimary

                // Teardrop marker tail
                val tailPath = Path().apply {
                    moveTo(mx - r * 0.65f, my + r * 0.35f)
                    lineTo(mx, my + r * 1.55f)
                    lineTo(mx + r * 0.65f, my + r * 0.35f)
                    close()
                }
                drawPath(path = tailPath, color = fill)
                drawCircle(color = fill, radius = r, center = Offset(mx, my))
                drawCircle(
                    color = pinOutline,
                    radius = r,
                    center = Offset(mx, my),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = pinOutline,
                    radius = r * 0.34f,
                    center = Offset(mx, my)
                )
            }
        }

        // Top overlay badge: mappable meeting count
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.94f),
            shape = RoundedCornerShape(14.dp),
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Text(
                text = if (mappableMeetings.isEmpty()) {
                    "No map coordinates in current filters"
                } else {
                    "${mappableMeetings.size} meetings on map • Tap a pin"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }

        // Right-side map zoom & recenter controls
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { zoom = (zoom + 1.0).coerceAtMost(17.0) },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("map_zoom_in")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.cd_zoom_in))
            }
            SmallFloatingActionButton(
                onClick = { zoom = (zoom - 1.0).coerceAtLeast(4.0) },
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                contentColor = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("map_zoom_out")
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = stringResource(R.string.cd_zoom_out))
            }
            SmallFloatingActionButton(
                onClick = {
                    if (userLocation != null) {
                        centerLat = userLocation.latitude
                        centerLng = userLocation.longitude
                        zoom = 13.0
                    } else {
                        onRequestLocation()
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("map_recenter")
            ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = stringResource(R.string.cd_recenter_map))
            }
        }

        // OpenStreetMap attribution pill
        Surface(
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Text(
                text = "© OpenStreetMap",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
        }

        // Floating selected meeting preview card
        AnimatedVisibility(
            visible = selectedPinMeeting != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            exit = slideOutVertically { it / 2 } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            val active = selectedPinMeeting
            if (active != null) {
                val isSaved = active.id in savedIds
                val distance = userLocation?.let { active.distanceMilesFrom(it.latitude, it.longitude) }
                val isWheelchair = active.types.any { it.equals("X", ignoreCase = true) }

                ElevatedCard(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("map_selected_meeting_card")
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "${active.daySummary()} • ${active.formattedTime()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (distance != null) {
                                        Text(
                                            text = "• ${String.format(Locale.US, "%.1f mi", distance)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isWheelchair) {
                                        Icon(
                                            imageVector = Icons.Rounded.Accessible,
                                            contentDescription = stringResource(R.string.filter_wheelchair),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = active.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = active.fullAddressLine().ifBlank { active.displaySubtitle() },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { selectedPinMeeting = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onSelectMeetingDetail(active) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Text("Details", maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(
                                onClick = { onDirections(active) },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Directions,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_directions),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { onToggleSave(active) },
                                shape = CircleShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = stringResource(
                                        if (isSaved) R.string.cd_bookmark_remove else R.string.cd_bookmark_add
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun lonToTileX(lon: Double, zoom: Int): Double =
    (lon + 180.0) / 360.0 * (1 shl zoom)

private fun latToTileY(lat: Double, zoom: Int): Double {
    val rad = Math.toRadians(lat.coerceIn(-85.05, 85.05))
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * (1 shl zoom)
}

private fun lonToWorldPx(lon: Double, worldSize: Double): Double =
    (lon + 180.0) / 360.0 * worldSize

private fun latToWorldPx(lat: Double, worldSize: Double): Double {
    val rad = Math.toRadians(lat.coerceIn(-85.05, 85.05))
    return (1.0 - ln(tan(rad) + 1.0 / cos(rad)) / PI) / 2.0 * worldSize
}

private fun worldPxToLon(px: Double, worldSize: Double): Double =
    px / worldSize * 360.0 - 180.0

private fun worldPxToLat(py: Double, worldSize: Double): Double {
    val n = PI - 2.0 * PI * (py / worldSize)
    return Math.toDegrees(atan(sinh(n)))
}
