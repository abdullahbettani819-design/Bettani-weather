package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

data class RadarLayerItem(
    val id: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

val RADAR_LAYERS = listOf(
    RadarLayerItem("PRECIPITATION", "Rain Doppler", Icons.Default.WaterDrop),
    RadarLayerItem("WIND", "Wind Vectors", Icons.Default.Air),
    RadarLayerItem("TEMPERATURE", "Thermal Heatmap", Icons.Default.Thermostat),
    RadarLayerItem("CLOUDS", "Satellite Cloud", Icons.Default.Cloud),
    RadarLayerItem("PRESSURE", "Isobaric Lines", Icons.Default.Compress)
)

val TIMELINE_OFFSETS = listOf("-45m", "-30m", "-15m", "LIVE", "+15m", "+30m")

@Composable
fun VipRadarMapCard(
    cityName: String,
    activeLayer: String,
    onSelectLayer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sweepAngle by remember { mutableFloatStateOf(0f) }
    var pulseRadiusRatio by remember { mutableFloatStateOf(0f) }
    var isPlaying by remember { mutableStateOf(true) }
    var selectedTimeIndex by remember { mutableIntStateOf(3) }
    var zoomLevel by remember { mutableIntStateOf(1) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            sweepAngle = (sweepAngle + 4f) % 360f
            pulseRadiusRatio = (pulseRadiusRatio + 0.03f) % 1.0f
            delay(25)
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("vip_radar_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = "Radar",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "VIP Ultra Doppler Radar Map",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF00E676).copy(alpha = 0.15f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF00E676))
                ) {
                    Text(
                        text = if (isPlaying) "4K HD SCANNING" else "PAUSED",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF00E676)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Radar Layer Selector Tabs
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(RADAR_LAYERS) { layer ->
                    val isSelected = layer.id == activeLayer
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectLayer(layer.id) }
                            .testTag("radar_layer_${layer.id}"),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        tonalElevation = if (isSelected) 4.dp else 1.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = layer.icon,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = layer.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Canvas Radar Screen
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF070F26))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2f, h / 2f)
                    val baseRadius = minOf(w, h) / 2f * 0.88f
                    val scale = when (zoomLevel) {
                        2 -> 1.4f
                        4 -> 2.0f
                        else -> 1.0f
                    }
                    val maxRadius = baseRadius * scale

                    // Concentric Topographic / Distance rings
                    repeat(4) { i ->
                        val r = maxRadius * ((i + 1) / 4f)
                        drawCircle(
                            color = Color(0xFF1E2D5A),
                            radius = r,
                            center = center,
                            style = Stroke(width = 1.5f)
                        )
                    }

                    // Radar crosshairs & Compass axes
                    drawLine(Color(0xFF1E2D5A), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1.5f)
                    drawLine(Color(0xFF1E2D5A), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 1.5f)

                    // Compass points indicators
                    drawCircle(Color(0xFF00E676), radius = 3f, center = Offset(w / 2f, center.y - maxRadius))
                    drawCircle(Color(0xFF00E676), radius = 3f, center = Offset(w / 2f, center.y + maxRadius))
                    drawCircle(Color(0xFF00E676), radius = 3f, center = Offset(center.x + maxRadius, h / 2f))
                    drawCircle(Color(0xFF00E676), radius = 3f, center = Offset(center.x - maxRadius, h / 2f))

                    // Animated Radar Outer Ring Pulse
                    val sweepRadius = pulseRadiusRatio * maxRadius
                    drawCircle(
                        color = Color(0xFF00E676).copy(alpha = 0.3f * (1f - pulseRadiusRatio)),
                        radius = sweepRadius,
                        center = center,
                        style = Stroke(width = 3.5f)
                    )

                    // Layer specific Doppler render
                    when (activeLayer) {
                        "PRECIPITATION" -> {
                            val shift = (selectedTimeIndex - 3) * 15f
                            val blobCenter1 = Offset(w * 0.42f + shift, h * 0.35f)
                            val blobCenter2 = Offset(w * 0.68f + shift, h * 0.58f)
                            val blobCenter3 = Offset(w * 0.28f + shift, h * 0.72f)

                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF00E676).copy(alpha = 0.7f), Color(0xFF00B0FF).copy(alpha = 0.35f), Color.Transparent),
                                    center = blobCenter1,
                                    radius = 85f * scale
                                ),
                                radius = 85f * scale,
                                center = blobCenter1
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFF1744).copy(alpha = 0.85f), Color(0xFFFFD600).copy(alpha = 0.6f), Color.Transparent),
                                    center = blobCenter2,
                                    radius = 65f * scale
                                ),
                                radius = 65f * scale,
                                center = blobCenter2
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF00E5FF).copy(alpha = 0.6f), Color.Transparent),
                                    center = blobCenter3,
                                    radius = 50f * scale
                                ),
                                radius = 50f * scale,
                                center = blobCenter3
                            )
                        }
                        "WIND" -> {
                            for (x in 0..5) {
                                for (y in 0..4) {
                                    val px = w * 0.12f + x * (w * 0.16f)
                                    val py = h * 0.15f + y * (h * 0.18f)
                                    val angle = (x + y + (sweepAngle / 10f)) * 0.5f
                                    val dx = px + cos(angle.toDouble()).toFloat() * 24f
                                    val dy = py + sin(angle.toDouble()).toFloat() * 24f
                                    drawLine(Color(0xFF40C4FF), Offset(px, py), Offset(dx, dy), strokeWidth = 2.5f)
                                    drawCircle(Color(0xFF18FFFF), radius = 3f, center = Offset(dx, dy))
                                }
                            }
                        }
                        "TEMPERATURE" -> {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFFF5252).copy(alpha = 0.55f), Color(0xFFFFAB40).copy(alpha = 0.35f), Color.Transparent),
                                    center = center,
                                    radius = maxRadius * 0.85f
                                ),
                                radius = maxRadius * 0.85f,
                                center = center
                            )
                        }
                        "CLOUDS" -> {
                            val cloudPath = Path().apply {
                                moveTo(w * 0.15f, h * 0.5f)
                                cubicTo(w * 0.3f, h * 0.25f, w * 0.55f, h * 0.25f, w * 0.7f, h * 0.5f)
                                cubicTo(w * 0.8f, h * 0.35f, w * 0.92f, h * 0.6f, w * 0.85f, h * 0.75f)
                                close()
                            }
                            drawPath(cloudPath, color = Color.White.copy(alpha = 0.3f))
                        }
                        "PRESSURE" -> {
                            val path1 = Path().apply {
                                moveTo(w * 0.05f, h * 0.35f)
                                cubicTo(w * 0.35f, h * 0.1f, w * 0.65f, h * 0.2f, w * 0.95f, h * 0.45f)
                            }
                            val path2 = Path().apply {
                                moveTo(w * 0.1f, h * 0.65f)
                                cubicTo(w * 0.4f, h * 0.4f, w * 0.7f, h * 0.5f, w * 0.9f, h * 0.8f)
                            }
                            drawPath(path1, color = Color(0xFFB388FF), style = Stroke(width = 2.5f))
                            drawPath(path2, color = Color(0xFF7C4DFF), style = Stroke(width = 2.0f))
                        }
                    }

                    // 360 Degree Rotating Sweep Line
                    rotate(degrees = sweepAngle, pivot = center) {
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color(0xFF00E676).copy(alpha = 0.1f), Color(0xFF00E676))
                            ),
                            start = center,
                            end = Offset(center.x + maxRadius, center.y),
                            strokeWidth = 3f
                        )
                    }

                    // Surrounding Weather Station Markers
                    val station1 = Offset(center.x - 70f * scale, center.y - 45f * scale)
                    val station2 = Offset(center.x + 80f * scale, center.y + 50f * scale)
                    val station3 = Offset(center.x - 60f * scale, center.y + 65f * scale)

                    drawCircle(Color(0xFF00E5FF), radius = 5f, center = station1)
                    drawCircle(Color(0xFFFFD600), radius = 5f, center = station2)
                    drawCircle(Color(0xFF00E676), radius = 5f, center = station3)

                    // Main City Radar HQ Center Dot
                    drawCircle(Color(0xFFFF3D00), radius = 8f, center = center)
                    drawCircle(Color.White, radius = 3.5f, center = center)
                }

                // Top Left Info
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Station: $cityName Doppler",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(
                        text = "Range: ${100 / zoomLevel}km • ${zoomLevel}x",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Top Right: Zoom Buttons
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { if (zoomLevel < 4) zoomLevel *= 2 }
                            .testTag("radar_zoom_in"),
                        color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Zoom In", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { if (zoomLevel > 1) zoomLevel /= 2 }
                            .testTag("radar_zoom_out"),
                        color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Zoom Out", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Bottom Overlay: Intensity dBZ Color Scale
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Intensity (dBZ)",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IntensityBox(Color(0xFF00E676), "15")
                        IntensityBox(Color(0xFF00B0FF), "30")
                        IntensityBox(Color(0xFFFFD600), "45")
                        IntensityBox(Color(0xFFFF3D00), "60")
                        IntensityBox(Color(0xFFFF1744), "75+")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Playback Time Controls Scrubber
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Play / Pause button
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { isPlaying = !isPlaying }
                        .testTag("radar_play_pause"),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Toggle Playback",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Time scrubber chips
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TIMELINE_OFFSETS.forEachIndexed { index, timeLabel ->
                        val isSelected = index == selectedTimeIndex
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedTimeIndex = index }
                                .testTag("timeline_$timeLabel"),
                            color = if (isSelected) Color(0xFF00E676) else MaterialTheme.colorScheme.surface,
                        ) {
                            Text(
                                text = timeLabel,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 10.sp
                                ),
                                color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntensityBox(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

