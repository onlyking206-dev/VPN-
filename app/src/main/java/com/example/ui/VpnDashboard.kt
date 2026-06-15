package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.vpnapi.VpnProtocol
import com.example.vpnapi.VpnServer
import com.example.vpnapi.VpnState
import com.example.vpnapi.VpnViewModel
import java.util.Locale

// Geometric Balance Design styling tokens
val GeometricBg = Color(0xFFFDFBFF)
val GeometricCardBg = Color(0xFFF3F3FA)
val GeometricBorder = Color(0xFFE1E2EC)
val GeometricTextPrimary = Color(0xFF1A1C1E)
val GeometricTextSecondary = Color(0xFF44474E)
val GeometricTextTertiary = Color(0xFF74777F)
val GeometricPrimaryBlue = Color(0xFF0061A4)
val GeometricHighlightBlue = Color(0xFFD1E4FF)
val GeometricDarkNavy = Color(0xFF001D36)

// Supporting legacy reference variables to prevent compile errors in main files if any
val ObsidianDark = GeometricBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VpnDashboard(
    viewModel: VpnViewModel,
    modifier: Modifier = Modifier
) {
    val connectionState by viewModel.connectionState.collectAsState()
    val selectedServer by viewModel.selectedServer.collectAsState()
    val protocol by viewModel.protocol.collectAsState()
    val durationSeconds by viewModel.durationSeconds.collectAsState()
    val downloadSpeedMbps by viewModel.downloadSpeedMbps.collectAsState()
    val uploadSpeedMbps by viewModel.uploadSpeedMbps.collectAsState()
    val totalBytesDownloaded by viewModel.totalBytesDownloaded.collectAsState()
    val totalBytesUploaded by viewModel.totalBytesUploaded.collectAsState()
    val currentPing by viewModel.currentPing.collectAsState()
    val speedHistory by viewModel.speedHistory.collectAsState()

    var showServerSelector by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GeometricBg)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Upper Header Branding Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GeometricHighlightBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Shield Guard",
                            tint = GeometricDarkNavy,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "SafeTunnel",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = GeometricTextPrimary,
                        letterSpacing = (-0.5).sp
                    )
                }

                IconButton(
                    onClick = { /* Settings context option */ },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GeometricCardBg)
                        .border(1.dp, GeometricBorder, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings Option",
                        tint = GeometricTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Central Pulsing Connection Controller
            ConnectionPowerButton(
                state = connectionState,
                durationSeconds = durationSeconds,
                onToggle = { viewModel.toggleConnection() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Active Connection Status Label
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    text = when (connectionState) {
                        VpnState.CONNECTED -> "CONNECTED"
                        VpnState.CONNECTING -> "ESTABLISHING TUNNEL..."
                        VpnState.DISCONNECTED -> "DISCONNECTED"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (connectionState == VpnState.CONNECTED) GeometricPrimaryBlue else GeometricTextTertiary,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (connectionState == VpnState.CONNECTED) {
                        "IP: ${selectedServer.ipAddress} (Secured)"
                    } else {
                        "Your IP: 73.155.42.10 (Exposed)"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (connectionState == VpnState.CONNECTED) GeometricPrimaryBlue else Color(0xFFBA1A1A)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Current Server Node Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("server_selection_card")
                    .border(1.dp, GeometricBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GeometricCardBg)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showServerSelector = !showServerSelector }
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = selectedServer.flagEmoji, fontSize = 24.sp)
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "CURRENT SERVER",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricTextSecondary,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${selectedServer.city}, ${selectedServer.countryName}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricTextPrimary
                            )
                        }
                    }

                    // Geometric selection action button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(GeometricHighlightBlue)
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Change",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = GeometricDarkNavy
                        )
                    }
                }
            }

            // Expandable Server Selection List integrated directly inside single-screen flow
            AnimatedVisibility(
                visible = showServerSelector,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(GeometricCardBg.copy(alpha = 0.95f))
                        .border(1.dp, GeometricBorder, RoundedCornerShape(24.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = "SELECT LOCATION NODE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeometricPrimaryBlue,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                    
                    VpnServer.DEFAULT_SERVERS.forEach { vpnServer ->
                        val isCurrent = vpnServer.id == selectedServer.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isCurrent) GeometricHighlightBlue.copy(alpha = 0.5f) else Color.Transparent)
                                .clickable {
                                    viewModel.selectServer(vpnServer)
                                    showServerSelector = false
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = vpnServer.flagEmoji, fontSize = 20.sp)
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = vpnServer.countryName,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) GeometricPrimaryBlue else GeometricTextPrimary
                                    )
                                    Text(
                                        text = vpnServer.city,
                                        fontSize = 12.sp,
                                        color = GeometricTextSecondary
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.End
                            ) {
                                val pingColor = when {
                                    vpnServer.basePing <= 50 -> Color(0xFF2E7D32)
                                    vpnServer.basePing <= 95 -> Color(0xFFE65100)
                                    else -> Color(0xFFC62828)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(pingColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${vpnServer.basePing} ms",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = GeometricTextPrimary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${vpnServer.loadPercent}%",
                                        fontSize = 10.sp,
                                        color = GeometricTextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(40.dp)
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(Color.Black.copy(alpha = 0.05f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(vpnServer.loadPercent / 100f)
                                                .background(
                                                    if (vpnServer.loadPercent > 60) Color(0xFFE65100) else Color(0xFF2E7D32)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Metrics Grid (2 columns: Down Rate, Up Rate)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Download Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(GeometricCardBg)
                        .border(1.dp, GeometricBorder, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Down Rate",
                                tint = GeometricPrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "DOWN",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", downloadSpeedMbps),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GeometricTextPrimary
                        )
                        Text(
                            text = "Mb/s",
                            fontSize = 12.sp,
                            color = GeometricTextTertiary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total: ${formatDataSize(totalBytesDownloaded)}",
                            fontSize = 10.sp,
                            color = GeometricTextSecondary
                        )
                    }
                }

                // Upload Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(GeometricCardBg)
                        .border(1.dp, GeometricBorder, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowUp,
                                contentDescription = "Up Rate",
                                tint = GeometricPrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "UP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricTextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f", uploadSpeedMbps),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = GeometricTextPrimary
                        )
                        Text(
                            text = "Mb/s",
                            fontSize = 12.sp,
                            color = GeometricTextTertiary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total: ${formatDataSize(totalBytesUploaded)}",
                            fontSize = 10.sp,
                            color = GeometricTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Real-Time Speed Line Canvas Graph & Details
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GeometricBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GeometricCardBg)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "REAL-TIME BANDWIDTH STREAMS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeometricTextSecondary,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    ) {
                        LiveSpeedGraph(
                            speedHistory = speedHistory,
                            active = connectionState == VpnState.CONNECTED
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = GeometricBorder)
                    Spacer(modifier = Modifier.height(12.dp))

                    // IP Addr and Duration side by side details
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "TUNNEL PROTOCOL",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = protocol.displayName.uppercase(Locale.getDefault()),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricPrimaryBlue,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(GeometricBorder)
                        )

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "LATENCY",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricTextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$currentPing ms",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GeometricPrimaryBlue,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tunneling Protocol Selection Card of safe design
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GeometricBorder, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = GeometricCardBg)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "TUNNELING PROTOCOL",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeometricTextSecondary,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.05f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        VpnProtocol.values().forEach { vpnProtocol ->
                            val isSelected = protocol == vpnProtocol
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) GeometricPrimaryBlue else Color.Transparent)
                                    .clickable { viewModel.selectProtocol(vpnProtocol) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = vpnProtocol.displayName.split(" ").first(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else GeometricTextPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = protocol.description,
                        fontSize = 12.sp,
                        color = GeometricTextSecondary,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Start
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ConnectionPowerButton(
    state: VpnState,
    durationSeconds: Long,
    onToggle: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "power_glow_pulse")
    val pulseRatio by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    // Smooth backgrounds
    val targetColor = when (state) {
        VpnState.CONNECTED -> GeometricPrimaryBlue
        VpnState.CONNECTING -> Color(0xFFE65100)
        VpnState.DISCONNECTED -> GeometricPrimaryBlue.copy(alpha = 0.82f)
    }
    val buttonColor by animateColorAsState(targetValue = targetColor, animationSpec = tween(400), label = "btn_color")

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(240.dp)
            .testTag("vpn_power_button_container")
    ) {
        // Geometric Ambient pulse background rings
        Box(
            modifier = Modifier
                .size((210f * pulseRatio).dp)
                .clip(CircleShape)
                .background(GeometricHighlightBlue.copy(alpha = 0.25f))
        )
        Box(
            modifier = Modifier
                .size(175.dp)
                .clip(CircleShape)
                .background(GeometricHighlightBlue.copy(alpha = 0.5f))
        )

        // Geometric Active Power button core
        Box(
            modifier = Modifier
                .size(140.dp)
                .clip(CircleShape)
                .background(buttonColor)
                .clickable { onToggle() }
                .testTag("vpn_power_button")
                .border(2.dp, Color.White.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (state == VpnState.CONNECTED) Icons.Default.Check else Icons.Default.PlayArrow,
                    contentDescription = "Power Control Toggle",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (state) {
                        VpnState.CONNECTED -> "ACTIVE"
                        VpnState.CONNECTING -> "LINKING"
                        VpnState.DISCONNECTED -> "START"
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.5.sp
                )

                if (state == VpnState.CONNECTED) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatDuration(durationSeconds),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GeometricHighlightBlue,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

@Composable
fun LiveSpeedGraph(
    speedHistory: List<Float>,
    active: Boolean
) {
    val activeColor = GeometricPrimaryBlue

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp)
    ) {
        if (speedHistory.isEmpty()) return@Canvas

        val maxSpeedVal = (speedHistory.maxOrNull() ?: 10f).coerceAtLeast(10f) * 1.25f
        val pointsCount = speedHistory.size
        val width = size.width
        val height = size.height

        val path = Path()
        val fillPath = Path()

        val stepX = width / (pointsCount - 1).coerceAtLeast(1)

        speedHistory.forEachIndexed { index, valSpeed ->
            val normalizedY = height - ((valSpeed / maxSpeedVal) * height)
            val currentX = index * stepX

            if (index == 0) {
                path.moveTo(currentX, normalizedY)
                fillPath.moveTo(currentX, height)
                fillPath.lineTo(currentX, normalizedY)
            } else {
                path.lineTo(currentX, normalizedY)
                fillPath.lineTo(currentX, normalizedY)
            }
        }

        fillPath.lineTo(width, height)
        fillPath.close()

        if (active) {
            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        activeColor.copy(alpha = 0.3f),
                        activeColor.copy(alpha = 0.0f)
                    )
                )
            )

            drawPath(
                path = path,
                color = activeColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            if (speedHistory.isNotEmpty()) {
                val headX = width
                val headY = height - ((speedHistory.last() / maxSpeedVal) * height)
                drawCircle(
                    color = activeColor,
                    radius = 5.5.dp.toPx(),
                    center = Offset(headX, headY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 2.5.dp.toPx(),
                    center = Offset(headX, headY)
                )
            }
        } else {
            drawLine(
                color = GeometricBorder,
                start = Offset(0f, height - 2f),
                end = Offset(width, height - 2f),
                strokeWidth = 2f
            )
        }
    }
}

fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) {
        String.format(Locale.getDefault(), "%02d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }
}

fun formatDataSize(bytes: Long): String {
    val mb = bytes.toDouble() / (1024 * 1024)
    return if (mb >= 1000) {
        String.format(Locale.getDefault(), "%.2f GB", mb / 1024)
    } else {
        String.format(Locale.getDefault(), "%.1f MB", mb)
    }
}
