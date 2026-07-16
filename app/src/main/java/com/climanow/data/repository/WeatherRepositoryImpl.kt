package com.climanow.data.repository

import com.climanow.core.AppError
import com.climanow.core.DispatcherProvider
import com.climanow.core.Resource
import com.climanow.data.local.dao.WeatherDao
import com.climanow.data.mapper.chaveCoordenada
import com.climanow.data.mapper.toDomain
import com.climanow.data.mapper.toEntity
import com.climanow.data.remote.api.OpenMeteoApi
import com.climanow.domain.model.WeatherInfo
import com.climanow.domain.repository.WeatherRepository
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.ServerResponseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException
import javax.inject.Inject

/**
 * Repositório offline-first:
 * Room é a única fonte de verdade; a rede apenas atualiza o cache.
 */
class WeatherRepositoryImpl @Inject constructor(
    private val api: OpenMeteoApi,
    private val weatherDao: WeatherDao,
    private val dispatchers: DispatcherProvider,
) : WeatherRepository {

    override fun getWeather(
        latitude: Double,
        longitude: Double,
        nomeCidade: String,
        forcarAtualizacao: Boolean,
    ): Flow<Resource<WeatherInfo>> = flow {
        emit(Resource.Loading)

        val chave = chaveCoordenada(latitude, longitude)
        val cache = weatherDao.getByCoordenada(chave)
        val agora = System.currentTimeMillis()
        val cacheValido = cache != null && agora - cache.atualizadoEmMillis < CACHE_TTL_MILLIS

        // Cache fresco e sem pull-to-refresh: não gasta rede
        if (cacheValido && !forcarAtualizacao) {
            emit(Resource.Success(cache!!.toDomain()))
            return@flow
        }

        // Mostra o cache antigo enquanto a rede responde (UX melhor que spinner)
        cache?.let { emit(Resource.Success(it.toDomain())) }

        try {
            val dto = api.getForecast(latitude, longitude)
            val entity = dto.toEntity(nomeCidade, agora)
            weatherDao.upsert(entity)
            weatherDao.limparCacheAntigo(agora - LIMPEZA_MILLIS)
            emit(Resource.Success(entity.toDomain()))
        } catch (e: IOException) {
            emit(Resource.Error(AppError.SemConexao.message.orEmpty(), AppError.SemConexao))
        } catch (e: ClientRequestException) {
            emit(erroApi(e.response.status.value, e.message))
        } catch (e: ServerResponseException) {
            emit(erroApi(e.response.status.value, e.message))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Erro inesperado", AppError.Desconhecido(e.message.orEmpty())))
        }
    }.flowOn(dispatchers.io)

    private fun erroApi(codigo: Int, detalhe: String): Resource.Error {
        val erro = AppError.ErroApi(codigo, detalhe)
        return Resource.Error(erro.message.orEmpty(), erro)
    }

    private companion object {
        const val CACHE_TTL_MILLIS = 15 * 60 * 1000L      // 15 minutos
        const val LIMPEZA_MILLIS = 7 * 24 * 60 * 60 * 1000L // 7 dias
    }
}
