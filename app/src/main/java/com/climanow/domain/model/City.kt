package com.climanow.domain.model

data class City(
    val id: Long,
    val nome: String,
    val estado: String?,
    val pais: String,
    val latitude: Double,
    val longitude: Double,
    val favorita: Boolean = false,
)
