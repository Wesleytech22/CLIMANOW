package com.climanow

import com.climanow.data.remote.api.OpenMeteoApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Testa o parsing da resposta da API usando o MockEngine do Ktor —
 * sem tocar a rede de verdade.
 */
class OpenMeteoApiTest {

    private val respostaJson = """
        {
          "latitude": -8.05,
          "longitude": -34.9,
          "current": {
            "time": "2026-07-15T12:00",
            "temperature_2m": 27.4,
            "relative_humidity_2m": 70,
            "apparent_temperature": 29.1,
            "is_day": 1,
            "weather_code": 1,
            "wind_speed_10m": 14.2
          },
          "hourly": {
            "time": ["2026-07-15T12:00"],
            "temperature_2m": [27.4],
            "weather_code": [1],
            "precipitation_probability": [10]
          },
          "daily": {
            "time": ["2026-07-15"],
            "temperature_2m_max": [29.0],
            "temperature_2m_min": [22.0],
            "weather_code": [1]
          }
        }
    """.trimIndent()

    private fun clienteMock(): HttpClient = HttpClient(MockEngine { _ ->
        respond(
            content = respostaJson,
            status = HttpStatusCode.OK,
            headers = headersOf(HttpHeaders.ContentType, "application/json"),
        )
    }) {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
    }

    @Test
    fun `parseia previsao corretamente`() = runTest {
        val api = OpenMeteoApi(clienteMock())
        val resultado = api.getForecast(-8.05, -34.9)

        assertEquals(27.4, resultado.current.temperature, 0.01)
        assertEquals(70, resultado.current.humidity)
        assertEquals(1, resultado.daily.time.size)
    }
}
