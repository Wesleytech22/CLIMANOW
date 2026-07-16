package com.climanow.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.climanow.data.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {

    @Query("SELECT * FROM cities WHERE favorita = 1 ORDER BY nome ASC")
    fun observeFavoritas(): Flow<List<CityEntity>>

    @Query("SELECT * FROM cities WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(city: CityEntity)

    @Query("UPDATE cities SET favorita = :favorita WHERE id = :id")
    suspend fun setFavorita(id: Long, favorita: Boolean)
}
