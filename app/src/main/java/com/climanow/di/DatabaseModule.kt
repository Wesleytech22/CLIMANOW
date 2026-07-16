package com.climanow.di

import android.content.Context
import androidx.room.Room
import com.climanow.data.local.ClimaNowDatabase
import com.climanow.data.local.dao.CityDao
import com.climanow.data.local.dao.WeatherDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ClimaNowDatabase =
        Room.databaseBuilder(context, ClimaNowDatabase::class.java, ClimaNowDatabase.NOME)
            .fallbackToDestructiveMigration() // ok para app de estudo; em produção, escreva Migrations
            .build()

    @Provides
    fun provideWeatherDao(db: ClimaNowDatabase): WeatherDao = db.weatherDao()

    @Provides
    fun provideCityDao(db: ClimaNowDatabase): CityDao = db.cityDao()
}
