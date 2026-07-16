package com.climanow.presentation.home

import com.climanow.domain.model.City
import com.climanow.domain.model.WeatherInfo

/**
 * Estado imutável da tela — única fonte de verdade da UI (padrão UDF/MVI).
 */
data class HomeUiState(
    val carregando: Boolean = false,
    val atualizando: Boolean = false,
    val clima: WeatherInfo? = null,
    val favoritas: List<City> = emptyList(),
    val erro: String? = null,
    val permissaoNegada: Boolean = false,
    val impressoraDisponivel: Boolean = false,
)

/** Eventos únicos (snackbar etc.) — não pertencem ao estado. */
sealed interface HomeEvent {
    data class MostrarMensagem(val texto: String) : HomeEvent
}
