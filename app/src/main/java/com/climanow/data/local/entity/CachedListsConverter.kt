package com.climanow.data.local.entity

import kotlinx.serialization.Serializable

/**
 * Representações serializáveis das listas horárias/diárias
 * armazenadas como JSON dentro de WeatherEntity.
 */
@Serializable
data class HourCache(
    val horaIso: String,
    val temperatura: Double,
    val codigoWmo: Int,
    val probabilidadeChuva: Int,
)

@Serializable
data class DayCache(
    val dataIso: String,
    val min: Double,
    val max: Double,
    val codigoWmo: Int,
)
