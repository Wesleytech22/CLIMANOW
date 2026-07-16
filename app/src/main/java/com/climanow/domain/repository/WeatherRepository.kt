package com.climanow.domain.repository

import com.climanow.core.Resource
import com.climanow.domain.model.WeatherInfo
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    /**
     * Estratégia offline-first:
     * 1. Emite Loading (com cache do Room, se existir)
     * 2. Busca a API via Ktor e atualiza o Room
     * 3. Emite Success com dados frescos, ou Error mantendo o cache
     */
    fun getWeather(
        latitude: Double,
        longitude: Double,
        nomeCidade: String,
        forcarAtualizacao: Boolean = false,
    ): Flow<Resource<WeatherInfo>>
}
