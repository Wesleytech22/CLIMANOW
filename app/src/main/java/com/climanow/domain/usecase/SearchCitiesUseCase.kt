package com.climanow.domain.usecase

import com.climanow.core.Resource
import com.climanow.domain.model.City
import com.climanow.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

class SearchCitiesUseCase @Inject constructor(
    private val cityRepository: CityRepository,
) {
    operator fun invoke(query: String): Flow<Resource<List<City>>> {
        val limpo = query.trim()
        if (limpo.length < 2) return flowOf(Resource.Success(emptyList()))
        return cityRepository.searchCities(limpo)
    }
}
