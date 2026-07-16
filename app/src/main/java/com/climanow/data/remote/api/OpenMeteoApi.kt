package com.climanow.data.remote.api

import com.climanow.data.remote.dto.GeocodingResponseDto
import com.climanow.data.remote.dto.WeatherResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fonte de dados remota usando Ktor Client.
 * A Open-Meteo é gratuita e não exige API key — perfeita para estudo.
 */
@Singleton
class OpenMeteoApi @Inject constructor(
    private val client: HttpClient,
) {
    suspend fun getForecast(latitude: Double, longitude: Double): WeatherResponseDto =
        client.get(FORECAST_URL) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter(
                "current",
                "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m",
            )
            parameter("hourly", "temperature_2m,weather_code,precipitation_probability")
            parameter("daily", "temperature_2m_max,temperature_2m_min,weather_code")
            parameter("forecast_days", 7)
            parameter("timezone", "auto")
        }.body()

    suspend fun searchCities(query: String): GeocodingResponseDto =
        client.get(GEOCODING_URL) {
            parameter("name", query)
            parameter("count", 8)
            parameter("language", "pt")
            parameter("format", "json")
        }.body()

    private companion object {
        const val FORECAST_URL = "https://api.open-meteo.com/v1/forecast"
        const val GEOCODING_URL = "https://geocoding-api.open-meteo.com/v1/search"
    }
}
