package com.climanow.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.climanow.domain.location.LocationTracker
import com.climanow.domain.model.UserLocation
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.Executors
import javax.inject.Inject
import kotlin.coroutines.resume

/**
 * Localização usando APENAS o LocationManager do Android — sem Google Play Services.
 *
 * Essencial para terminais Sunmi (V2, V2 Pro, T2…), que normalmente NÃO possuem GMS:
 * o FusedLocationProviderClient simplesmente não funcionaria neles.
 *
 * Estratégia:
 * 1. Última localização conhecida de qualquer provider (instantânea, sem custo)
 * 2. Leitura única via LocationManagerCompat.getCurrentLocation (com timeout de 10s)
 *
 * Graças ao contrato LocationTracker no domínio, essa troca de implementação
 * não exigiu mudar NENHUMA outra linha do app — Clean Architecture pagando o aluguel.
 */
class GmsFreeLocationTracker @Inject constructor(
    private val application: Application,
) : LocationTracker {

    private val locationManager: LocationManager
        get() = application.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): UserLocation? {
        if (!hasPermission()) return null
        val lm = locationManager
        if (!LocationManagerCompat.isLocationEnabled(lm)) return null

        // 1) Última localização conhecida — o provider mais recente vence
        val lastKnown = lm.getProviders(true)
            .mapNotNull { provider -> runCatching { lm.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
        if (lastKnown != null) {
            return UserLocation(lastKnown.latitude, lastKnown.longitude)
        }

        // 2) Leitura única com timeout — tenta NETWORK primeiro (mais rápido em POS), depois GPS
        val provider = when {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
            else -> return null
        }

        return withTimeoutOrNull(TIMEOUT_MILLIS) {
            requestSingleLocation(lm, provider)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestSingleLocation(
        lm: LocationManager,
        provider: String,
    ): UserLocation? = suspendCancellableCoroutine { continuation ->
        val executor = Executors.newSingleThreadExecutor()
        val cancellationSignal = androidx.core.os.CancellationSignal()

        LocationManagerCompat.getCurrentLocation(
            lm,
            provider,
            cancellationSignal,
            executor,
        ) { location ->
            if (continuation.isActive) {
                continuation.resume(location?.let { UserLocation(it.latitude, it.longitude) })
            }
        }

        continuation.invokeOnCancellation {
            cancellationSignal.cancel()
            executor.shutdown()
        }
    }

    private fun hasPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            application, Manifest.permission.ACCESS_FINE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            application, Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private companion object {
        const val TIMEOUT_MILLIS = 10_000L
    }
}
