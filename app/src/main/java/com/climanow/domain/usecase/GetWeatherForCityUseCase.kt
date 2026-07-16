package com.climanow.domain.usecase

import com.climanow.core.Resource
import com.climanow.domain.model.City
import com.climanow.domain.model.WeatherInfo
import com.climanow.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWeatherForCityUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository,
) {
    operator fun invoke(city: City, forcarAtualizacao: Boolean = false): Flow<Resource<WeatherInfo>> =
        weatherRepository.getWeather(
            latitude = city.latitude,
            longitude = city.longitude,
            nomeCidade = city.nome,
            forcarAtualizacao = forcarAtualizacao,
        )
}
