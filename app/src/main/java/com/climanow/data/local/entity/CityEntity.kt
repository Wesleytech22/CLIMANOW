package com.climanow.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Cidades favoritas / histórico de busca do usuário.
 */
@Entity(
    tableName = "cities",
    indices = [Index(value = ["nome", "pais"], unique = false)],
)
data class CityEntity(
    @PrimaryKey val id: Long,        // id da API de geocoding
    val nome: String,
    val estado: String?,
    val pais: String,
    val latitude: Double,
    val longitude: Double,
    val favorita: Boolean,
    val buscadaEmMillis: Long,
)
