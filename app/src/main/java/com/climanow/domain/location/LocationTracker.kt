package com.climanow.domain.location

import com.climanow.domain.model.UserLocation

/**
 * Contrato de localização definido no domínio.
 * A implementação (Fused Location Provider) fica na camada de dados,
 * mantendo o domínio livre de dependências do Android.
 */
interface LocationTracker {
    suspend fun getCurrentLocation(): UserLocation?
}
