package com.climanow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.climanow.data.local.entity.WeatherEntity

@Dao
interface WeatherDao {

    @Query("SELECT * FROM weather_cache WHERE chaveCoordenada = :chave LIMIT 1")
    suspend fun getByCoordenada(chave: String): WeatherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: WeatherEntity)

    @Query("DELETE FROM weather_cache WHERE atualizadoEmMillis < :limiteMillis")
    suspend fun limparCacheAntigo(limiteMillis: Long)
}
