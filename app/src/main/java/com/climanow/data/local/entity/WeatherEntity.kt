package com.climanow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Cache do clima por coordenada (arredondada) — permite funcionamento offline.
 * As listas de horas/dias são serializadas em JSON via TypeConverter.
 */
@Entity(tableName = "weather_cache")
data class WeatherEntity(
    @PrimaryKey val chaveCoordenada: String,   // ex.: "-23.55,-46.63"
    val cidade: String,
    val latitude: Double,
    val longitude: Double,
    val temperatura: Double,
    val sensacaoTermica: Double,
    val umidade: Int,
    val ventoKmH: Double,
    val codigoWmo: Int,
    val isDia: Boolean,
    val horasJson: String,
    val diasJson: String,
    val atualizadoEmMillis: Long,
)
