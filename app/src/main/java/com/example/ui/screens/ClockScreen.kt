package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Radio
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.FluidTimeState
import com.example.util.FluidTimeUtils
import com.example.viewmodel.FluidViewModel
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockScreen(
    viewModel: FluidViewModel,
    modifier: Modifier = Modifier
) {
    val clockState by viewModel.clockState.collectAsState()
    val selectedTz by viewModel.selectedTimeZone.collectAsState()
    val alarmEnabled by viewModel.apexAlarmEnabled.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DeepOceanNavy)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clock_header_card"),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Waves,
                            contentDescription = null,
                            tint = OceanCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FLUID MOTION TIME",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = OceanCyan,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "54-Minute Hours • 26.67h Cycles",
                        fontSize = 14.sp,
                        color = TextMutedGray
                    )
                }
                Surface(
                    color = if (clockState.isApexActive) SunsetAmber.copy(alpha = 0.2f) else CardBorderNavy,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Radio,
                            contentDescription = null,
                            tint = if (clockState.isApexActive) SunsetAmber else TextMutedGray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (clockState.isApexActive) "APEX LIVE" else "STANDARD",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (clockState.isApexActive) SunsetAmber else TextMutedGray
                        )
                    }
                }
            }
        }

        // Timezone Sync Selector
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("timezone_sync_card"),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "Timezone Sync Region",
                    fontSize = 11.sp,
                    color = TextMutedGray,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "Device Local" to "DEFAULT",
                        "New Zealand" to "Pacific/Auckland",
                        "UTC" to "UTC",
                        "US Pacific" to "America/Los_Angeles"
                    ).forEach { (label, tzId) ->
                        val isSelected = selectedTz == tzId
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.setTimeZone(tzId) },
                            label = { Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = OceanCyan,
                                selectedLabelColor = Color.Black,
                                containerColor = CardBorderNavy,
                                labelColor = TextPrimaryWhite
                            ),
                            modifier = Modifier.testTag("tz_chip_$tzId")
                        )
                    }
                }
            }
        }

        // Dual Digital Time Synchronization Display
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dual_time_card"),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "SOLAR TIME (${clockState.timeZoneDisplayName})", fontSize = 10.sp, color = TextMutedGray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (clockState.standardTimeFormatted.isBlank()) "12:00:00 PM" else clockState.standardTimeFormatted,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OceanCyan
                    )
                }

                Divider(
                    modifier = Modifier
                        .height(36.dp)
                        .width(1.dp),
                    color = CardBorderNavy
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "DRAGON FLUID TIME", fontSize = 10.sp, color = TextMutedGray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = FluidTimeUtils.formatFluidTime(clockState),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = SunsetAmber
                    )
                }
            }
        }

        // Live Animated Clock Wheel
        Box(
            modifier = Modifier
                .size(240.dp)
                .testTag("clock_wheel_canvas"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = (size.minDimension / 2f) - 16.dp.toPx()

                // Background Outer Ring
                drawCircle(
                    color = CardBorderNavy,
                    radius = radius + 8.dp.toPx(),
                    style = Stroke(width = 4.dp.toPx())
                )

                // Apex Broadcast Arc (Midday & Midnight windows)
                drawArc(
                    brush = Brush.sweepGradient(listOf(OceanCyan, SunsetAmber, GlowingEmerald, OceanCyan)),
                    startAngle = -90f,
                    sweepAngle = 360f * clockState.cycleProgressPercent,
                    useCenter = false,
                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                )

                // Hour Ticks (27 Fluid Hours)
                for (i in 0 until 27) {
                    val angleDeg = (i * (360f / 27f)) - 90f
                    val angleRad = Math.toRadians(angleDeg.toDouble())
                    val innerR = radius - 8.dp.toPx()
                    val outerR = radius
                    val start = Offset(
                        (center.x + innerR * cos(angleRad)).toFloat(),
                        (center.y + innerR * sin(angleRad)).toFloat()
                    )
                    val end = Offset(
                        (center.x + outerR * cos(angleRad)).toFloat(),
                        (center.y + outerR * sin(angleRad)).toFloat()
                    )
                    drawLine(
                        color = if (i % 3 == 0) OceanCyan else TextMutedGray.copy(alpha = 0.5f),
                        start = start,
                        end = end,
                        strokeWidth = if (i % 3 == 0) 3.dp.toPx() else 1.5.dp.toPx()
                    )
                }

                // Fluid Hour Hand
                val hourAngle = ((clockState.fluidHour % 27) * (360f / 27f)) + (clockState.fluidMinute * (360f / 27f / 54f)) - 90f
                val hourRad = Math.toRadians(hourAngle.toDouble())
                val hourEnd = Offset(
                    (center.x + (radius * 0.55f) * cos(hourRad)).toFloat(),
                    (center.y + (radius * 0.55f) * sin(hourRad)).toFloat()
                )
                drawLine(
                    color = OceanCyan,
                    start = center,
                    end = hourEnd,
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Fluid Minute Hand
                val minAngle = (clockState.fluidMinute * (360f / 54f)) - 90f
                val minRad = Math.toRadians(minAngle.toDouble())
                val minEnd = Offset(
                    (center.x + (radius * 0.8f) * cos(minRad)).toFloat(),
                    (center.y + (radius * 0.8f) * sin(minRad)).toFloat()
                )
                drawLine(
                    color = SunsetAmber,
                    start = center,
                    end = minEnd,
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Center Pin
                drawCircle(color = TextPrimaryWhite, radius = 6.dp.toPx())
            }

            // Digital Time Overlay inside wheel
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = FluidTimeUtils.formatFluidTime(clockState),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryWhite
                )
                Text(
                    text = "Cycle #${clockState.cycleNumber}",
                    fontSize = 12.sp,
                    color = SunsetAmber,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Apex Broadcast Countdown Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = SunsetAmber
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Next Apex Broadcast Window",
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryWhite,
                            fontSize = 15.sp
                        )
                    }
                    Switch(
                        checked = alarmEnabled,
                        onCheckedChange = { viewModel.toggleApexAlarm() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DeepOceanNavy,
                            checkedTrackColor = OceanCyan
                        ),
                        modifier = Modifier.testTag("apex_alarm_switch")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (clockState.isApexActive) {
                    Text(
                        text = "18-Minute Apex Premiere Broadcast is Currently LIVE!",
                        color = GlowingEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { clockState.apexProgressPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = SunsetAmber,
                        trackColor = CardBorderNavy
                    )
                } else {
                    val isNearApex = clockState.secondsUntilNextApex < 1800 // 30 minutes
                    Text(
                        text = if (isNearApex) "APEX APPROACHING: ${FluidTimeUtils.formatCountdown(clockState.secondsUntilNextApex)}" 
                               else "Countdown: ${FluidTimeUtils.formatCountdown(clockState.secondsUntilNextApex)}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isNearApex) SunsetAmber else OceanCyan
                    )
                    Text(
                        text = if (isNearApex) "Prepare for Sovereign Campground Broadcast..." 
                               else "Midday Apex (11:51 AM) & Midnight Apex (11:51 PM) Community Broadcasts",
                        fontSize = 12.sp,
                        color = if (isNearApex) SunsetAmber.copy(alpha = 0.8f) else TextMutedGray
                    )
                }
            }
        }

        // Solar to Fluid Motion Time Converter Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurfaceNavy),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = null,
                        tint = OceanCyan
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Fluid Time Conversions",
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryWhite,
                        fontSize = 15.sp
                    )
                }

                Divider(color = CardBorderNavy)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Standard Solar Hour", fontSize = 12.sp, color = TextMutedGray)
                        Text(text = "60 Minutes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimaryWhite)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Fluid Motion Hour", fontSize = 12.sp, color = TextMutedGray)
                        Text(text = "54 Solar Minutes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = OceanCyan)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = "Midday Apex Window", fontSize = 12.sp, color = TextMutedGray)
                        Text(text = "11:51 AM - 12:09 PM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SunsetAmber)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = "Midnight Apex Window", fontSize = 12.sp, color = TextMutedGray)
                        Text(text = "11:51 PM - 00:09 AM", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SunsetAmber)
                    }
                }
            }
        }

        // Friendly Mentor Quote Banner
        Surface(
            color = CardBorderNavy.copy(alpha = 0.5f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "\"The best surfer out there is the one having the most fun. Everyone brings value—riding waves, dropping beats, or deciphering clues. Catch you on the next set.\"",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = TextMutedGray,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
