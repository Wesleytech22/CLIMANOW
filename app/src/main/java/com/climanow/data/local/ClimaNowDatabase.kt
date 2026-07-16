package com.climanow.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.climanow.data.local.dao.CityDao
import com.climanow.data.local.dao.WeatherDao
import com.climanow.data.local.entity.CityEntity
import com.climanow.data.local.entity.WeatherEntity

@Database(
    entities = [WeatherEntity::class, CityEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class ClimaNowDatabase : RoomDatabase() {
    abstract fun weatherDao(): WeatherDao
    abstract fun cityDao(): CityDao

    companion object {
        const val NOME = "climanow.db"
    }
}
