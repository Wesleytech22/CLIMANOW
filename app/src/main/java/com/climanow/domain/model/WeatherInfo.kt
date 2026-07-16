package com.climanow.domain.model

/**
 * Modelos de domínio — puros, sem dependência de Android, Room ou Ktor.
 */
data class WeatherInfo(
    val cidade: String,
    val latitude: Double,
    val longitude: Double,
    val atual: CurrentWeather,
    val proximasHoras: List<HourlyWeather>,
    val proximosDias: List<DailyWeather>,
    val atualizadoEmMillis: Long,
)

data class CurrentWeather(
    val temperatura: Double,
    val sensacaoTermica: Double,
    val umidade: Int,
    val ventoKmH: Double,
    val condicao: WeatherCondition,
    val isDia: Boolean,
)

data class HourlyWeather(
    val horaIso: String,          // ex.: "2026-07-15T14:00"
    val temperatura: Double,
    val condicao: WeatherCondition,
    val probabilidadeChuva: Int,
)

data class DailyWeather(
    val dataIso: String,          // ex.: "2026-07-15"
    val temperaturaMin: Double,
    val temperaturaMax: Double,
    val condicao: WeatherCondition,
)
