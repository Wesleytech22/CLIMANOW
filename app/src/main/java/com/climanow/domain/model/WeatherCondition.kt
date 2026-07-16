package com.climanow.domain.model

/**
 * Mapeia os códigos WMO retornados pela Open-Meteo para condições legíveis.
 * Referência: https://open-meteo.com/en/docs
 */
enum class WeatherCondition(val descricao: String, val emoji: String) {
    CEU_LIMPO("Céu limpo", "☀️"),
    PARCIALMENTE_NUBLADO("Parcialmente nublado", "⛅"),
    NUBLADO("Nublado", "☁️"),
    NEVOEIRO("Nevoeiro", "🌫️"),
    GAROA("Garoa", "🌦️"),
    CHUVA("Chuva", "🌧️"),
    CHUVA_FORTE("Chuva forte", "⛈️"),
    NEVE("Neve", "❄️"),
    TEMPESTADE("Tempestade", "🌩️"),
    DESCONHECIDO("Desconhecido", "❔");

    companion object {
        fun fromWmoCode(codigo: Int): WeatherCondition = when (codigo) {
            0 -> CEU_LIMPO
            1, 2 -> PARCIALMENTE_NUBLADO
            3 -> NUBLADO
            45, 48 -> NEVOEIRO
            51, 53, 55, 56, 57 -> GAROA
            61, 63, 80, 81 -> CHUVA
            65, 82 -> CHUVA_FORTE
            66, 67, 71, 73, 75, 77, 85, 86 -> NEVE
            95, 96, 99 -> TEMPESTADE
            else -> DESCONHECIDO
        }
    }
}
