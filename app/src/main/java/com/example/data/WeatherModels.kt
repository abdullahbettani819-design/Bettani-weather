package com.example.data

import androidx.compose.ui.graphics.vector.ImageVector

data class CityLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

enum class WeatherCondition(val label: String) {
    SUNNY("Sunny"),
    PARTLY_CLOUDY("Partly Cloudy"),
    CLOUDY("Cloudy"),
    RAINY("Rainy"),
    THUNDERSTORM("Thunderstorm"),
    SNOWY("Snowy"),
    FOGGY("Foggy"),
    WINDY("Windy")
}

data class HourlyForecast(
    val time: String,
    val tempC: Int,
    val condition: WeatherCondition,
    val popPercentage: Int
)

data class DailyForecast(
    val day: String,
    val condition: WeatherCondition,
    val minTempC: Int,
    val maxTempC: Int,
    val rainProbability: Int
)

data class WeatherMetrics(
    val windSpeedKmH: Int,
    val humidityPercentage: Int,
    val uvIndex: Int,
    val pressureHpa: Int,
    val visibilityKm: Int,
    val sunriseTime: String,
    val sunsetTime: String
)

data class WeatherData(
    val location: CityLocation,
    val currentTempC: Int,
    val feelsLikeC: Int,
    val highTempC: Int,
    val lowTempC: Int,
    val condition: WeatherCondition,
    val conditionDescription: String,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>,
    val metrics: WeatherMetrics,
    val weatherTip: String
)
