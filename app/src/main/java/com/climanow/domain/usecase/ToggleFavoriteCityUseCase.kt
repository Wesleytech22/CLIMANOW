package com.climanow.domain.usecase

import com.climanow.domain.model.City
import com.climanow.domain.repository.CityRepository
import javax.inject.Inject

class ToggleFavoriteCityUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {
    suspend operator fun invoke(city: City) = cityRepository.toggleFavorite(city)
}
