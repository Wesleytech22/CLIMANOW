package com.climanow.presentation.home

import android.Manifest
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.climanow.domain.model.WeatherInfo
import com.climanow.presentation.components.DailyForecastRow
import com.climanow.presentation.components.HourlyForecastCard
import com.climanow.presentation.components.WeatherDetailChips
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun HomeScreen(
    onAbrirBusca: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Permissões de localização
    val permissoes = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ),
    )

    LaunchedEffect(permissoes.allPermissionsGranted) {
        if (permissoes.allPermissionsGranted) {
            viewModel.carregarClimaLocalizacaoAtual()
        } else {
            permissoes.launchMultiplePermissionRequest()
        }
    }

    // Eventos únicos -> snackbar
    LaunchedEffect(Unit) {
        viewModel.events.collect { evento ->
            when (evento) {
                is HomeEvent.MostrarMensagem -> snackbarHostState.showSnackbar(evento.texto)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("ClimaNow", fontWeight = FontWeight.Bold) },
                actions = {
                    // Aparece apenas em terminais Sunmi com impressora térmica
                    if (state.impressoraDisponivel && state.clima != null) {
                        IconButton(onClick = viewModel::imprimirTicket) {
                            Icon(Icons.Default.Print, contentDescription = "Imprimir ticket do clima")
                        }
                    }
                    IconButton(onClick = onAbrirBusca) {
                        Icon(Icons.Default.Search, contentDescription = "Buscar cidade")
                    }
                    IconButton(onClick = viewModel::atualizar) {
                        Icon(Icons.Default.Refresh, contentDescription = "Atualizar")
                    }
                },
            )
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                state.carregando -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                state.clima != null -> ConteudoClima(
                    clima = state.clima!!,
                    favoritas = state.favoritas.map { it.nome },
                    onFavoritaClick = { nome ->
                        state.favoritas.firstOrNull { it.nome == nome }
                            ?.let(viewModel::carregarClimaCidade)
                    },
                )

                else -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = state.erro
                            ?: "Conceda a permissão de localização ou busque uma cidade.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoClima(
    clima: WeatherInfo,
    favoritas: List<String>,
    onFavoritaClick: (String) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
    ) {
        // Cartão principal com gradiente
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                                )
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text(clima.cidade, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(clima.atual.condicao.emoji, fontSize = 64.sp)
                    Text(
                        text = "${clima.atual.temperatura.toInt()}°C",
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                    )
                    Text(clima.atual.condicao.descricao, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    WeatherDetailChips(clima.atual)
                }
            }
        }

        // Favoritas
        if (favoritas.isNotEmpty()) {
            item {
                Text("Favoritas", style = MaterialTheme.typography.titleMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(favoritas) { nome ->
                        AssistChip(onClick = { onFavoritaClick(nome) }, label = { Text(nome) })
                    }
                }
            }
        }

        // Próximas horas
        item {
            Text("Próximas horas", style = MaterialTheme.typography.titleMedium)
            HourlyForecastCard(horas = clima.proximasHoras)
        }

        // Próximos dias
        item { Text("Próximos 7 dias", style = MaterialTheme.typography.titleMedium) }
        items(clima.proximosDias) { dia -> DailyForecastRow(dia) }
    }
}
