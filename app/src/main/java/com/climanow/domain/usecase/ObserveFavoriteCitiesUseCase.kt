package com.climanow.domain.usecase

import com.climanow.domain.model.City
import com.climanow.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFavoriteCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {
    operator fun invoke(): Flow<List<City>> = cityRepository.observeFavorites()
}
