package com.climanow.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.climanow.domain.model.City
import com.climanow.presentation.home.HomeScreen
import com.climanow.presentation.home.HomeViewModel
import com.climanow.presentation.search.SearchScreen
import kotlinx.serialization.Serializable

/**
 * Navegação type-safe (Navigation Compose 2.8+) — rotas como objetos serializáveis,
 * sem strings mágicas.
 */
@Serializable data object HomeRoute
@Serializable data object SearchRoute

private const val KEY_CIDADE = "cidade_selecionada"

@Composable
fun ClimaNowNavHost() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = HomeRoute) {
        composable<HomeRoute> { backStackEntry ->
            val homeViewModel: HomeViewModel = hiltViewModel()

            // Recebe a cidade escolhida na tela de busca via SavedStateHandle
            val cidadeSelecionada by backStackEntry.savedStateHandle
                .getLiveData<List<String>>(KEY_CIDADE)
                .observeAsState()

            LaunchedEffect(cidadeSelecionada) {
                cidadeSelecionada?.let { dados ->
                    homeViewModel.carregarClimaCidade(
                        City(
                            id = dados[0].toLong(),
                            nome = dados[1],
                            estado = dados[2].ifBlank { null },
                            pais = dados[3],
                            latitude = dados[4].toDouble(),
                            longitude = dados[5].toDouble(),
                        )
                    )
                    backStackEntry.savedStateHandle.remove<List<String>>(KEY_CIDADE)
                }
            }

            HomeScreen(
                onAbrirBusca = { navController.navigate(SearchRoute) },
                viewModel = homeViewModel,
            )
        }

        composable<SearchRoute> {
            SearchScreen(
                onVoltar = { navController.popBackStack() },
                onCidadeSelecionada = { cidade ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(
                        KEY_CIDADE,
                        listOf(
                            cidade.id.toString(),
                            cidade.nome,
                            cidade.estado.orEmpty(),
                            cidade.pais,
                            cidade.latitude.toString(),
                            cidade.longitude.toString(),
                        ),
                    )
                    navController.popBackStack()
                },
            )
        }
    }
}
