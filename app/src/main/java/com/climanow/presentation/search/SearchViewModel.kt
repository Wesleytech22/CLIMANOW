package com.climanow.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.climanow.core.Resource
import com.climanow.domain.model.City
import com.climanow.domain.usecase.SearchCitiesUseCase
import com.climanow.domain.usecase.ToggleFavoriteCityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val buscando: Boolean = false,
    val resultados: List<City> = emptyList(),
    val erro: String? = null,
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCities: SearchCitiesUseCase,
    private val toggleFavorite: ToggleFavoriteCityUseCase,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /**
     * Pipeline reativo de busca:
     * digitação -> debounce 400ms -> distinct -> chamada Ktor -> estado da UI.
     * flatMapLatest cancela buscas obsoletas automaticamente.
     */
    val uiState: StateFlow<SearchUiState> = _query
        .debounce(400)
        .distinctUntilChanged()
        .flatMapLatest { texto -> searchCities(texto) }
        .map { resultado ->
            when (resultado) {
                is Resource.Loading -> SearchUiState(buscando = true)
                is Resource.Success -> SearchUiState(resultados = resultado.data)
                is Resource.Error -> SearchUiState(erro = resultado.message)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SearchUiState(),
        )

    fun onQueryChange(novoTexto: String) {
        _query.value = novoTexto
    }

    fun onToggleFavorita(city: City) {
        viewModelScope.launch { toggleFavorite(city) }
    }
}
