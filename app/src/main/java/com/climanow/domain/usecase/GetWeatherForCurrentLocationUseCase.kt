package com.climanow.domain.usecase

import com.climanow.core.AppError
import com.climanow.core.Resource
import com.climanow.domain.location.LocationTracker
import com.climanow.domain.model.WeatherInfo
import com.climanow.domain.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Orquestra: obter localização do usuário -> buscar clima para as coordenadas.
 * Regra de negócio isolada e testável.
 */
class GetWeatherForCurrentLocationUseCase @Inject constructor(
    private val locationTracker: LocationTracker,
    private val weatherRepository: WeatherRepository,
) {
    operator fun invoke(forcarAtualizacao: Boolean = false): Flow<Resource<WeatherInfo>> = flow {
        emit(Resource.Loading)
        val localizacao = locationTracker.getCurrentLocation()
        if (localizacao == null) {
            emit(
                Resource.Error(
                    AppError.LocalizacaoIndisponivel.message.orEmpty(),
                    AppError.LocalizacaoIndisponivel,
                )
            )
            return@flow
        }
        emitAll(
            weatherRepository.getWeather(
                latitude = localizacao.latitude,
                longitude = localizacao.longitude,
                nomeCidade = "Minha localização",
                forcarAtualizacao = forcarAtualizacao,
            )
        )
    }
}
