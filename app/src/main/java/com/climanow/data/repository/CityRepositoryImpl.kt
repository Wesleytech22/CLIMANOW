package com.climanow.data.repository

import com.climanow.core.AppError
import com.climanow.core.DispatcherProvider
import com.climanow.core.Resource
import com.climanow.data.local.dao.CityDao
import com.climanow.data.mapper.toDomain
import com.climanow.data.mapper.toEntity
import com.climanow.data.remote.api.OpenMeteoApi
import com.climanow.domain.model.City
import com.climanow.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class CityRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi,
    private val cityDao: CityDao,
    private val dispatchers: DispatcherProvider,
) : CityRepository {

    override fun searchCities(query: String): Flow<Resource<List<City>>> = flow {
        emit(Resource.Loading)
        try {
            val resposta = api.searchCities(query)
            val cidades = resposta.results.orEmpty().map { dto ->
                // Preserva o estado de favorita se a cidade já existir localmente
                val local = cityDao.getById(dto.id)
                dto.toEntity(
                    favorita = local?.favorita ?: false,
                    agoraMillis = System.currentTimeMillis(),
                ).toDomain()
            }
            emit(Resource.Success(cidades))
        } catch (e: IOException) {
            emit(Resource.Error(AppError.SemConexao.message.orEmpty(), AppError.SemConexao))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Erro ao buscar cidades"))
        }
    }.flowOn(dispatchers.io)

    override fun observeFavorites(): Flow<List<City>> =
        cityDao.observeFavoritas().map { lista -> lista.map { it.toDomain() } }

    override suspend fun toggleFavorite(city: City) {
        val existente = cityDao.getById(city.id)
        if (existente == null) {
            cityDao.upsert(city.copy(favorita = true).toEntity(System.currentTimeMillis()))
        } else {
            cityDao.setFavorita(city.id, !existente.favorita)
        }
    }
}
