package com.climanow.domain.repository

import com.climanow.core.Resource
import com.climanow.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    fun searchCities(query: String): Flow<Resource<List<City>>>
    fun observeFavorites(): Flow<List<City>>
    suspend fun toggleFavorite(city: City)
}
