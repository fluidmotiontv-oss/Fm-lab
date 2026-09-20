package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

data class FluidTimeState(
    val fluidHour: Int,
    val fluidMinute: Int,
    val fluidSecond: Int,
    val cycleNumber: Int,
    val isApexActive: Boolean,
    val apexType: String, // "Midday Apex", "Midnight Apex", or "Standard Shift"
    val apexProgressPercent: Float,
    val cycleProgressPercent: Float,
    val secondsUntilNextApex: Int,
    val standardHour: Int = 0,
    val standardMinute: Int = 0,
    val standardSecond: Int = 0,
    val standardTimeFormatted: String = "",
    val timeZoneDisplayName: String = ""
)

object FluidTimeUtils {
    // 1 Solar Day = 1440 solar minutes = 86,400 solar seconds
    // 1 Fluid Hour = 54 solar minutes = 3,240 solar seconds
    // 1 Fluid Cycle = 26.6667 Fluid Hours = 86,400 solar seconds
    // Apex periods occur around Solar Midday (11:51 to 12:09) and Solar Midnight (23:51 to 00:09) - 18 solar minutes long (1/3 of a Fluid Hour).

    fun calculateFluidTime(
        nowMs: Long = System.currentTimeMillis(),
        timeZoneId: String = "DEFAULT"
    ): FluidTimeState {
        val timeZone = if (timeZoneId == "DEFAULT") TimeZone.getDefault() else TimeZone.getTimeZone(timeZoneId)
        val calendar = Calendar.getInstance(timeZone).apply { timeInMillis = nowMs }
        val hours = calendar.get(Calendar.HOUR_OF_DAY)
        val minutes = calendar.get(Calendar.MINUTE)
        val seconds = calendar.get(Calendar.SECOND)

        // Seconds passed today in solar time
        val secondsPassedToday = (hours * 3600) + (minutes * 60) + seconds
        val totalSolarSecondsInDay = 86400

        // Calculate Fluid Hours (3240 seconds per Fluid Hour)
        val fluidSecondsInDay = secondsPassedToday
        val rawFluidHours = fluidSecondsInDay.toDouble() / 3240.0
        val fluidHourInt = floor(rawFluidHours).toInt()
        val remainingFluidSeconds = (fluidSecondsInDay % 3240)
        val fluidMinuteInt = remainingFluidSeconds / 60
        val fluidSecondInt = remainingFluidSeconds % 60

        // Calculate Cycle Number (Epoch anchor)
        val daysSinceEpoch = (nowMs / (86400 * 1000L)).toInt()
        val cycleNumber = 400 + (daysSinceEpoch % 1000)

        // Apex windows:
        // Midday Apex: 11:51 AM (42,660s) to 12:09 PM (43,740s) -> 1080 seconds duration
        // Midnight Apex: 11:51 PM (85,860s) to 12:09 AM (540s)
        val middayApexStart = 42660
        val middayApexEnd = 43740
        val midnightApexStart1 = 85860
        val midnightApexEnd2 = 540

        val isMiddayApex = secondsPassedToday in middayApexStart..middayApexEnd
        val isMidnightApex = secondsPassedToday >= midnightApexStart1 || secondsPassedToday <= midnightApexEnd2

        val isApex = isMiddayApex || isMidnightApex
        val apexType = when {
            isMiddayApex -> "Midday Apex Broadcast"
            isMidnightApex -> "Midnight Apex Broadcast"
            else -> "Standard Flow"
        }

        val apexProgressPercent = when {
            isMiddayApex -> (secondsPassedToday - middayApexStart).toFloat() / 1080f
            isMidnightApex -> {
                val currentInWindow = if (secondsPassedToday >= midnightApexStart1) {
                    secondsPassedToday - midnightApexStart1
                } else {
                    (86400 - midnightApexStart1) + secondsPassedToday
                }
                currentInWindow.toFloat() / 1080f
            }
            else -> 0f
        }

        // Seconds until next Apex
        val secondsUntilNextApex = when {
            isApex -> 0
            secondsPassedToday < middayApexStart -> middayApexStart - secondsPassedToday
            secondsPassedToday < midnightApexStart1 -> midnightApexStart1 - secondsPassedToday
            else -> (86400 - secondsPassedToday) + middayApexStart
        }

        val cycleProgress = secondsPassedToday.toFloat() / totalSolarSecondsInDay.toFloat()

        val sdf = SimpleDateFormat("hh:mm:ss a", Locale.US).apply { this.timeZone = timeZone }
        val standardTimeFormatted = sdf.format(calendar.time)

        return FluidTimeState(
            fluidHour = fluidHourInt,
            fluidMinute = fluidMinuteInt,
            fluidSecond = fluidSecondInt,
            cycleNumber = cycleNumber,
            isApexActive = isApex,
            apexType = apexType,
            apexProgressPercent = apexProgressPercent.coerceIn(0f, 1f),
            cycleProgressPercent = cycleProgress.coerceIn(0f, 1f),
            secondsUntilNextApex = secondsUntilNextApex,
            standardHour = hours,
            standardMinute = minutes,
            standardSecond = seconds,
            standardTimeFormatted = standardTimeFormatted,
            timeZoneDisplayName = timeZone.getDisplayName(timeZone.inDaylightTime(calendar.time), TimeZone.SHORT)
        )
    }

    fun formatFluidTime(state: FluidTimeState): String {
        return String.format(
            Locale.US,
            "FH %02d:%02d:%02d",
            state.fluidHour,
            state.fluidMinute,
            state.fluidSecond
        )
    }

    fun formatCountdown(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.US, "%02dh %02dm %02ds", h, m, s)
    }
}
