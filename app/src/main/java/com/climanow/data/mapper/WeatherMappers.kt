package com.climanow.data.mapper

import com.climanow.data.local.entity.CityEntity
import com.climanow.data.local.entity.DayCache
import com.climanow.data.local.entity.HourCache
import com.climanow.data.local.entity.WeatherEntity
import com.climanow.data.remote.dto.GeocodingResultDto
import com.climanow.data.remote.dto.WeatherResponseDto
import com.climanow.domain.model.City
import com.climanow.domain.model.CurrentWeather
import com.climanow.domain.model.DailyWeather
import com.climanow.domain.model.HourlyWeather
import com.climanow.domain.model.WeatherCondition
import com.climanow.domain.model.WeatherInfo
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Mapeadores entre DTO (rede) <-> Entity (Room) <-> Model (domínio).
 * Cada camada conhece apenas os próprios tipos.
 */
private val json = Json { ignoreUnknownKeys = true }

fun chaveCoordenada(lat: Double, lon: Double): String =
    String.format(java.util.Locale.US, "%.2f,%.2f", lat, lon)

fun WeatherResponseDto.toEntity(nomeCidade: String, agoraMillis: Long): WeatherEntity {
    val horas = hourly.time.indices.map { i ->
        HourCache(
            horaIso = hourly.time[i],
            temperatura = hourly.temperature[i],
            codigoWmo = hourly.weatherCode[i],
            probabilidadeChuva = hourly.precipitationProbability?.getOrNull(i) ?: 0,
        )
    }
    val dias = daily.time.indices.map { i ->
        DayCache(
            dataIso = daily.time[i],
            min = daily.temperatureMin[i],
            max = daily.temperatureMax[i],
            codigoWmo = daily.weatherCode[i],
        )
    }
    return WeatherEntity(
        chaveCoordenada = chaveCoordenada(latitude, longitude),
        cidade = nomeCidade,
        latitude = latitude,
        longitude = longitude,
        temperatura = current.temperature,
        sensacaoTermica = current.apparentTemperature,
        umidade = current.humidity,
        ventoKmH = current.windSpeed,
        codigoWmo = current.weatherCode,
        isDia = current.isDay == 1,
        horasJson = json.encodeToString(horas),
        diasJson = json.encodeToString(dias),
        atualizadoEmMillis = agoraMillis,
    )
}

fun WeatherEntity.toDomain(): WeatherInfo {
    val horas: List<HourCache> = json.decodeFromString(horasJson)
    val dias: List<DayCache> = json.decodeFromString(diasJson)
    return WeatherInfo(
        cidade = cidade,
        latitude = latitude,
        longitude = longitude,
        atual = CurrentWeather(
            temperatura = temperatura,
            sensacaoTermica = sensacaoTermica,
            umidade = umidade,
            ventoKmH = ventoKmH,
            condicao = WeatherCondition.fromWmoCode(codigoWmo),
            isDia = isDia,
        ),
        proximasHoras = horas.map {
            HourlyWeather(
                horaIso = it.horaIso,
                temperatura = it.temperatura,
                condicao = WeatherCondition.fromWmoCode(it.codigoWmo),
                probabilidadeChuva = it.probabilidadeChuva,
            )
        },
        proximosDias = dias.map {
            DailyWeather(
                dataIso = it.dataIso,
                temperaturaMin = it.min,
                temperaturaMax = it.max,
                condicao = WeatherCondition.fromWmoCode(it.codigoWmo),
            )
        },
        atualizadoEmMillis = atualizadoEmMillis,
    )
}

fun GeocodingResultDto.toEntity(favorita: Boolean, agoraMillis: Long) = CityEntity(
    id = id,
    nome = name,
    estado = admin1,
    pais = country ?: "",
    latitude = latitude,
    longitude = longitude,
    favorita = favorita,
    buscadaEmMillis = agoraMillis,
)

fun CityEntity.toDomain() = City(
    id = id,
    nome = nome,
    estado = estado,
    pais = pais,
    latitude = latitude,
    longitude = longitude,
    favorita = favorita,
)

fun City.toEntity(agoraMillis: Long) = CityEntity(
    id = id,
    nome = nome,
    estado = estado,
    pais = pais,
    latitude = latitude,
    longitude = longitude,
    favorita = favorita,
    buscadaEmMillis = agoraMillis,
)
