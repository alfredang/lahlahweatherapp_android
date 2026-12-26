package com.tertiaryinfotech.weatherapp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Dehaze
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WbCloudy
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.vector.ImageVector
import java.util.TimeZone

data class GeoPlace(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String?,
    val timezone: String? = null,   // IANA id, e.g. "Asia/Shanghai"
) {
    val displaySubtitle: String
        get() = listOfNotNull(admin1, country).joinToString(", ")
}

data class CurrentWeather(
    val temperature: Double,
    val apparentTemperature: Double,
    val humidity: Int,
    val windSpeed: Double,
    val weatherCode: Int,
    val isDay: Boolean,
)

data class WeatherUnits(val temperature: String, val windSpeed: String)

data class WeatherResult(
    val place: GeoPlace,
    val current: CurrentWeather,
    val units: WeatherUnits,
    val timezoneId: String?,
) {
    val timeZone: TimeZone?
        get() = timezoneId?.let { id ->
            TimeZone.getTimeZone(id).takeIf { it.id == id || id == "UTC" }
        }
    val condition: WeatherCondition
        get() = WeatherCondition.from(current.weatherCode, current.isDay)
}

/** WMO weather code → human label + Material icon (day/night aware). */
data class WeatherCondition(val label: String, val icon: ImageVector) {
    companion object {
        fun from(code: Int, isDay: Boolean): WeatherCondition = when (code) {
            0 -> WeatherCondition("Clear sky", if (isDay) Icons.Filled.WbSunny else Icons.Filled.NightsStay)
            1 -> WeatherCondition("Mainly clear", if (isDay) Icons.Filled.WbSunny else Icons.Filled.NightsStay)
            2 -> WeatherCondition("Partly cloudy", if (isDay) Icons.Filled.WbCloudy else Icons.Filled.CloudQueue)
            3 -> WeatherCondition("Overcast", Icons.Filled.Cloud)
            45, 48 -> WeatherCondition("Fog", Icons.Filled.Dehaze)
            51, 53, 55 -> WeatherCondition("Drizzle", Icons.Filled.Grain)
            56, 57 -> WeatherCondition("Freezing drizzle", Icons.Filled.AcUnit)
            61, 63, 65 -> WeatherCondition("Rain", Icons.Filled.Umbrella)
            66, 67 -> WeatherCondition("Freezing rain", Icons.Filled.AcUnit)
            71, 73, 75, 77 -> WeatherCondition("Snow", Icons.Filled.AcUnit)
            80, 81, 82 -> WeatherCondition("Rain showers", Icons.Filled.Umbrella)
            85, 86 -> WeatherCondition("Snow showers", Icons.Filled.AcUnit)
            95 -> WeatherCondition("Thunderstorm", Icons.Filled.Thunderstorm)
            96, 99 -> WeatherCondition("Thunderstorm, hail", Icons.Filled.Thunderstorm)
            else -> WeatherCondition("Unknown", Icons.Filled.HelpOutline)
        }
    }
}
