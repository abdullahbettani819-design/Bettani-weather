package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_locations")
data class CityLocation(
    @PrimaryKey val id: String, // e.g. "lat_lon" or city name
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val isFavorite: Boolean = true
)

enum class TemperatureUnit {
    CELSIUS,
    FAHRENHEIT
}

enum class WindSpeedUnit(val label: String) {
    KM_H("km/h"),
    MPH("mph"),
    M_S("m/s")
}

enum class PressureUnit(val label: String) {
    HPA("hPa"),
    IN_HG("inHg")
}

enum class AppThemeStyle(val displayName: String) {
    SKY_BLUE("Sky Blue Default"),
    MIDNIGHT_NEON("VIP Midnight Dark"),
    SUNSET_GOLD("Atmospheric Sunset"),
    STORMY_SLATE("Stormy Slate")
}

data class AirQualityData(
    val aqiValue: Int,
    val aqiStatus: String, // e.g., "Good", "Moderate", "Unhealthy", "Hazardous"
    val pm25: Double,
    val pm10: Double,
    val o3: Double,
    val no2: Double,
    val healthAdvice: String
)

data class AstronomyData(
    val moonPhaseName: String, // e.g., "Waxing Gibbous"
    val moonIlluminationPercent: Int,
    val sunriseTime: String,
    val sunsetTime: String,
    val solarNoon: String,
    val dayLength: String
)

enum class AlertSeverity {
    INFO, WARNING, SEVERE, CRITICAL
}

data class WeatherAlertItem(
    val id: String,
    val title: String,
    val severity: AlertSeverity,
    val category: String,
    val description: String,
    val recommendedAction: String,
    val issuedTime: String
)

data class LifestyleIndex(
    val runningScore: Int, // 0-100
    val carWashScore: Int,
    val uvProtectionScore: Int,
    val stargazingScore: Int,
    val dryingClothesScore: Int,
    val outdoorDiningScore: Int
)

data class SecuritySettings(
    val isPinLockEnabled: Boolean = false,
    val pinCode: String = "1234",
    val isBiometricEnabled: Boolean = true,
    val isPrivacyModeEnabled: Boolean = false,
    val isLocked: Boolean = false,
    val encryptionStatus: String = "AES-256 GCM Active"
)

data class CurrentWeather(
    val tempC: Double,
    val apparentC: Double,
    val humidity: Int,
    val windSpeedKmH: Double,
    val windDirectionDeg: Int,
    val weatherCode: Int,
    val isDay: Int,
    val pressureHpa: Double,
    val uvIndex: Double,
    val precipitationMm: Double
) {
    val tempF: Double get() = (tempC * 9 / 5) + 32
    val apparentF: Double get() = (apparentC * 9 / 5) + 32

    fun formattedTemp(unit: TemperatureUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "${tempC.toInt()}°C"
            TemperatureUnit.FAHRENHEIT -> "${tempF.toInt()}°F"
        }
    }

    fun formattedApparentTemp(unit: TemperatureUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "${apparentC.toInt()}°C"
            TemperatureUnit.FAHRENHEIT -> "${apparentF.toInt()}°F"
        }
    }

    fun formattedWindSpeed(unit: WindSpeedUnit): String {
        return when (unit) {
            WindSpeedUnit.KM_H -> "${windSpeedKmH.toInt()} km/h"
            WindSpeedUnit.MPH -> "${(windSpeedKmH * 0.621371).toInt()} mph"
            WindSpeedUnit.M_S -> "${(windSpeedKmH / 3.6).toInt()} m/s"
        }
    }

    fun formattedPressure(unit: PressureUnit): String {
        return when (unit) {
            PressureUnit.HPA -> "${pressureHpa.toInt()} hPa"
            PressureUnit.IN_HG -> String.format("%.2f inHg", pressureHpa * 0.02953)
        }
    }
}

data class HourlyItem(
    val timeLabel: String,
    val tempC: Double,
    val weatherCode: Int,
    val precipitationProbability: Int,
    val isDay: Int = 1
) {
    val tempF: Double get() = (tempC * 9 / 5) + 32
    fun formattedTemp(unit: TemperatureUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "${tempC.toInt()}°"
            TemperatureUnit.FAHRENHEIT -> "${tempF.toInt()}°"
        }
    }
}

data class DailyItem(
    val dateLabel: String,
    val dayName: String,
    val maxTempC: Double,
    val minTempC: Double,
    val weatherCode: Int,
    val rainProbMax: Int,
    val uvMax: Double,
    val sunriseTime: String,
    val sunsetTime: String
) {
    val maxTempF: Double get() = (maxTempC * 9 / 5) + 32
    val minTempF: Double get() = (minTempC * 9 / 5) + 32

    fun formattedMaxTemp(unit: TemperatureUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "${maxTempC.toInt()}°"
            TemperatureUnit.FAHRENHEIT -> "${maxTempF.toInt()}°"
        }
    }

    fun formattedMinTemp(unit: TemperatureUnit): String {
        return when (unit) {
            TemperatureUnit.CELSIUS -> "${minTempC.toInt()}°"
            TemperatureUnit.FAHRENHEIT -> "${minTempF.toInt()}°"
        }
    }
}

data class WeatherDetails(
    val location: CityLocation,
    val current: CurrentWeather,
    val hourly: List<HourlyItem>,
    val daily: List<DailyItem>,
    val highTempC: Double,
    val lowTempC: Double,
    val summaryText: String,
    val airQuality: AirQualityData? = null,
    val astronomy: AstronomyData? = null,
    val alerts: List<WeatherAlertItem> = emptyList(),
    val lifestyle: LifestyleIndex? = null
)

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val details: WeatherDetails) : WeatherUiState()
    data class Error(val message: String, val fallbackDetails: WeatherDetails? = null) : WeatherUiState()
}

// Open-Meteo REST API Data Transfer Objects
data class OpenMeteoResponse(
    val latitude: Double?,
    val longitude: Double?,
    val current: Map<String, Any>?,
    val hourly: Map<String, List<Any>>?,
    val daily: Map<String, List<Any>>?
)

data class GeocodingResponse(
    val results: List<GeocodingResult>?
)

data class GeocodingResult(
    val id: Long,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String?,
    val admin1: String? // Region/State
)

// Weather WMO Code Utils
object WeatherCodeUtils {
    fun getConditionName(code: Int): String {
        return when (code) {
            0 -> "Clear Sky"
            1 -> "Mainly Clear"
            2 -> "Partly Cloudy"
            3 -> "Overcast"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            56, 57 -> "Freezing Drizzle"
            61, 63, 65 -> "Rainy"
            66, 67 -> "Freezing Rain"
            71, 73, 75, 77 -> "Snowy"
            80, 81, 82 -> "Rain Showers"
            85, 86 -> "Snow Showers"
            95 -> "Thunderstorm"
            96, 99 -> "Thunderstorm & Hail"
            else -> "Partly Cloudy"
        }
    }

    fun getUvRiskLevel(uvIndex: Double): String {
        return when {
            uvIndex < 3.0 -> "Low"
            uvIndex < 6.0 -> "Moderate"
            uvIndex < 8.0 -> "High"
            uvIndex < 11.0 -> "Very High"
            else -> "Extreme"
        }
    }
}
