package com.climanow.di

import com.climanow.core.DefaultDispatcherProvider
import com.climanow.core.DispatcherProvider
import com.climanow.data.location.GmsFreeLocationTracker
import com.climanow.data.repository.CityRepositoryImpl
import com.climanow.data.repository.WeatherRepositoryImpl
import com.climanow.domain.location.LocationTracker
import com.climanow.domain.repository.CityRepository
import com.climanow.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Liga interfaces (domínio) às implementações (dados).
 * O restante do app depende apenas das abstrações.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class BindsModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindCityRepository(impl: CityRepositoryImpl): CityRepository

    @Binds
    @Singleton
    abstract fun bindLocationTracker(impl: GmsFreeLocationTracker): LocationTracker

    @Binds
    @Singleton
    abstract fun bindDispatcherProvider(impl: DefaultDispatcherProvider): DispatcherProvider
}
