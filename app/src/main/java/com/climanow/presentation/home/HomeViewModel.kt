package com.climanow.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.climanow.core.Resource
import com.climanow.domain.model.City
import com.climanow.domain.usecase.GetWeatherForCityUseCase
import com.climanow.domain.usecase.GetWeatherForCurrentLocationUseCase
import com.climanow.data.printer.SunmiWeatherPrinter
import com.climanow.domain.usecase.ObserveFavoriteCitiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getWeatherForCurrentLocation: GetWeatherForCurrentLocationUseCase,
    private val getWeatherForCity: GetWeatherForCityUseCase,
    observeFavoriteCities: ObserveFavoriteCitiesUseCase,
    private val printer: SunmiWeatherPrinter,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var climaJob: Job? = null

    init {
        // Observa favoritas do Room em tempo real
        viewModelScope.launch {
            observeFavoriteCities().collect { favoritas ->
                _uiState.update { it.copy(favoritas = favoritas) }
            }
        }
        // Impressora térmica Sunmi (se o device tiver)
        printer.conectar()
        viewModelScope.launch {
            printer.disponivel.collect { disponivel ->
                _uiState.update { it.copy(impressoraDisponivel = disponivel) }
            }
        }
    }

    fun imprimirTicket() {
        val clima = _uiState.value.clima ?: return
        printer.imprimirTicket(clima)
        viewModelScope.launch {
            _events.send(HomeEvent.MostrarMensagem("Ticket do clima enviado para a impressora 🧾"))
        }
    }

    override fun onCleared() {
        printer.desconectar()
        super.onCleared()
    }

    /** Chamado quando a permissão de localização é concedida. */
    fun carregarClimaLocalizacaoAtual(forcar: Boolean = false) {
        climaJob?.cancel()
        climaJob = viewModelScope.launch {
            getWeatherForCurrentLocation(forcarAtualizacao = forcar).collect(::tratarResultado)
        }
    }

    fun carregarClimaCidade(city: City, forcar: Boolean = false) {
        climaJob?.cancel()
        climaJob = viewModelScope.launch {
            getWeatherForCity(city, forcarAtualizacao = forcar).collect(::tratarResultado)
        }
    }

    fun onPermissaoNegada() {
        _uiState.update { it.copy(permissaoNegada = true, carregando = false) }
    }

    fun atualizar() {
        _uiState.update { it.copy(atualizando = true) }
        val cidadeAtual = _uiState.value.clima
        if (cidadeAtual == null || cidadeAtual.cidade == "Minha localização") {
            carregarClimaLocalizacaoAtual(forcar = true)
        } else {
            carregarClimaCidade(
                City(
                    id = 0,
                    nome = cidadeAtual.cidade,
                    estado = null,
                    pais = "",
                    latitude = cidadeAtual.latitude,
                    longitude = cidadeAtual.longitude,
                ),
                forcar = true,
            )
        }
    }

    private suspend fun tratarResultado(resultado: Resource<com.climanow.domain.model.WeatherInfo>) {
        when (resultado) {
            is Resource.Loading -> _uiState.update {
                it.copy(carregando = it.clima == null, erro = null)
            }
            is Resource.Success -> _uiState.update {
                it.copy(carregando = false, atualizando = false, clima = resultado.data, erro = null)
            }
            is Resource.Error -> {
                _uiState.update { it.copy(carregando = false, atualizando = false, erro = resultado.message) }
                _events.send(HomeEvent.MostrarMensagem(resultado.message))
            }
        }
    }
}
