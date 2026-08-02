package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository {

    val popularCities = listOf(
        CityLocation("Islamabad", "Pakistan", 33.6844, 73.0479),
        CityLocation("Lahore", "Pakistan", 31.5204, 74.3587),
        CityLocation("Karachi", "Pakistan", 24.8607, 67.0011),
        CityLocation("Peshawar", "Pakistan", 34.0151, 71.5249),
        CityLocation("Quetta", "Pakistan", 30.1798, 66.9750),
        CityLocation("Multan", "Pakistan", 30.1575, 71.5249),
        CityLocation("Dubai", "UAE", 25.2048, 55.2708),
        CityLocation("London", "UK", 51.5074, -0.1278),
        CityLocation("New York", "USA", 40.7128, -74.0060),
        CityLocation("Tokyo", "Japan", 35.6762, 139.6503)
    )

    suspend fun getWeatherData(city: CityLocation): WeatherData = withContext(Dispatchers.IO) {
        // Generates consistent, high quality realistic weather data tailored per city
        val baseTemp = when (city.name) {
            "Karachi" -> 32
            "Islamabad" -> 28
            "Peshawar" -> 30
            "Lahore" -> 34
            "Quetta" -> 22
            "Multan" -> 36
            "Dubai" -> 39
            "London" -> 19
            "New York" -> 24
            "Tokyo" -> 26
            else -> 27
        }

        val condition = when (city.name) {
            "Islamabad", "Peshawar" -> WeatherCondition.PARTLY_CLOUDY
            "Karachi" -> WeatherCondition.WINDY
            "Lahore", "Dubai" -> WeatherCondition.SUNNY
            "London" -> WeatherCondition.RAINY
            "Quetta" -> WeatherCondition.SUNNY
            "Tokyo" -> WeatherCondition.CLOUDY
            else -> WeatherCondition.SUNNY
        }

        val conditionDescription = when (condition) {
            WeatherCondition.SUNNY -> "Clear skies with bright sunshine"
            WeatherCondition.PARTLY_CLOUDY -> "Mild breeze with pleasant scattered clouds"
            WeatherCondition.CLOUDY -> "Overcast skies throughout the day"
            WeatherCondition.RAINY -> "Intermittent light showers expected"
            WeatherCondition.THUNDERSTORM -> "Heavy rain with scattered thunderstorms"
            WeatherCondition.SNOWY -> "Light snowfall in higher elevations"
            WeatherCondition.FOGGY -> "Morning fog clearing by noon"
            WeatherCondition.WINDY -> "Breezy conditions along coastal lines"
        }

        val tip = when (condition) {
            WeatherCondition.SUNNY -> "☀️ High UV today! Remember your sunglasses and sunscreen."
            WeatherCondition.RAINY -> "🌧️ Light rain expected. Keep an umbrella handy."
            WeatherCondition.PARTLY_CLOUDY -> "⛅ Great weather for outdoor activities and walks."
            WeatherCondition.THUNDERSTORM -> "🌩️ Stay indoors when possible during thunderstorms."
            WeatherCondition.WINDY -> "🌬️ Moderate wind speed. Mind light outdoors items."
            else -> "🌡️ Pleasant conditions today. Stay hydrated!"
        }

        val hourly = listOf(
            HourlyForecast("Now", baseTemp, condition, 10),
            HourlyForecast("17:00", baseTemp + 1, condition, 15),
            HourlyForecast("18:00", baseTemp, WeatherCondition.PARTLY_CLOUDY, 20),
            HourlyForecast("19:00", baseTemp - 1, WeatherCondition.PARTLY_CLOUDY, 25),
            HourlyForecast("20:00", baseTemp - 2, WeatherCondition.CLOUDY, 30),
            HourlyForecast("21:00", baseTemp - 3, WeatherCondition.CLOUDY, 20),
            HourlyForecast("22:00", baseTemp - 4, WeatherCondition.CLOUDY, 10),
            HourlyForecast("23:00", baseTemp - 5, WeatherCondition.PARTLY_CLOUDY, 5),
            HourlyForecast("00:00", baseTemp - 5, WeatherCondition.SUNNY, 0)
        )

        val daily = listOf(
            DailyForecast("Today", condition, baseTemp - 5, baseTemp + 3, 15),
            DailyForecast("Tomorrow", WeatherCondition.SUNNY, baseTemp - 4, baseTemp + 4, 10),
            DailyForecast("Wed", WeatherCondition.PARTLY_CLOUDY, baseTemp - 3, baseTemp + 2, 25),
            DailyForecast("Thu", WeatherCondition.RAINY, baseTemp - 6, baseTemp - 1, 65),
            DailyForecast("Fri", WeatherCondition.THUNDERSTORM, baseTemp - 7, baseTemp - 2, 80),
            DailyForecast("Sat", WeatherCondition.PARTLY_CLOUDY, baseTemp - 5, baseTemp + 1, 30),
            DailyForecast("Sun", WeatherCondition.SUNNY, baseTemp - 4, baseTemp + 3, 5)
        )

        val metrics = WeatherMetrics(
            windSpeedKmH = if (city.name == "Karachi") 24 else 14,
            humidityPercentage = if (city.name == "Karachi") 72 else 48,
            uvIndex = if (baseTemp > 30) 9 else 5,
            pressureHpa = 1013,
            visibilityKm = 10,
            sunriseTime = "05:42 AM",
            sunsetTime = "07:15 PM"
        )

        WeatherData(
            location = city,
            currentTempC = baseTemp,
            feelsLikeC = baseTemp + 2,
            highTempC = baseTemp + 3,
            lowTempC = baseTemp - 5,
            condition = condition,
            conditionDescription = conditionDescription,
            hourlyForecast = hourly,
            dailyForecast = daily,
            metrics = metrics,
            weatherTip = tip
        )
    }

    fun searchCities(query: String): List<CityLocation> {
        if (query.isBlank()) return popularCities
        val filtered = popularCities.filter {
            it.name.contains(query, ignoreCase = true) || it.country.contains(query, ignoreCase = true)
        }
        return if (filtered.isEmpty()) {
            val formattedName = query.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            listOf(CityLocation(formattedName, "Custom Location", 0.0, 0.0))
        } else filtered
    }
}
