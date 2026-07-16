package com.climanow.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.climanow.domain.model.CurrentWeather
import com.climanow.domain.model.DailyWeather
import com.climanow.domain.model.HourlyWeather
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

private val localePtBr = Locale("pt", "BR")

@Composable
fun WeatherDetailChips(atual: CurrentWeather) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        DetalheItem("Sensação", "${atual.sensacaoTermica.toInt()}°")
        DetalheItem("Umidade", "${atual.umidade}%")
        DetalheItem("Vento", "${atual.ventoKmH.toInt()} km/h")
    }
}

@Composable
private fun DetalheItem(rotulo: String, valor: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, fontWeight = FontWeight.SemiBold)
        Text(rotulo, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun HourlyForecastCard(horas: List<HourlyWeather>) {
    // Mostra as próximas 24h a partir de agora
    val agora = LocalDateTime.now()
    val proximas = horas
        .filter { runCatching { LocalDateTime.parse(it.horaIso) >= agora.minusHours(1) }.getOrDefault(true) }
        .take(24)

    Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        ) {
            items(proximas) { hora ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(formatarHora(hora.horaIso), style = MaterialTheme.typography.labelMedium)
                    Text(hora.condicao.emoji, fontSize = 24.sp)
                    Text("${hora.temperatura.toInt()}°", fontWeight = FontWeight.SemiBold)
                    if (hora.probabilidadeChuva > 0) {
                        Text(
                            "💧${hora.probabilidadeChuva}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyForecastRow(dia: DailyWeather) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                formatarDiaSemana(dia.dataIso),
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium,
            )
            Text(dia.condicao.emoji, fontSize = 22.sp)
            Text(
                "  ${dia.temperaturaMin.toInt()}° / ${dia.temperaturaMax.toInt()}°",
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
            )
        }
    }
}

private fun formatarHora(horaIso: String): String = runCatching {
    LocalDateTime.parse(horaIso).format(DateTimeFormatter.ofPattern("HH'h'"))
}.getOrDefault(horaIso.takeLast(5))

private fun formatarDiaSemana(dataIso: String): String = runCatching {
    val data = LocalDate.parse(dataIso)
    if (data == LocalDate.now()) "Hoje"
    else data.dayOfWeek.getDisplayName(TextStyle.FULL, localePtBr)
        .replaceFirstChar { it.titlecase(localePtBr) }
}.getOrDefault(dataIso)
