package com.climanow.data.printer

import android.app.Application
import com.climanow.domain.model.WeatherInfo
import com.sunmi.peripheral.printer.InnerPrinterCallback
import com.sunmi.peripheral.printer.InnerPrinterManager
import com.sunmi.peripheral.printer.SunmiPrinterService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Integração com a impressora térmica embutida dos terminais Sunmi (V2, V2 Pro…).
 *
 * O bind é feito via serviço interno da Sunmi; em aparelhos que não são Sunmi
 * o bind simplesmente falha e [disponivel] permanece false — o app segue
 * funcionando normalmente e o botão de imprimir nem aparece na UI.
 */
@Singleton
class SunmiWeatherPrinter @Inject constructor(
    private val application: Application,
) {
    private var printerService: SunmiPrinterService? = null

    private val _disponivel = MutableStateFlow(false)
    val disponivel: StateFlow<Boolean> = _disponivel.asStateFlow()

    private val callback = object : InnerPrinterCallback() {
        override fun onConnected(service: SunmiPrinterService) {
            printerService = service
            _disponivel.value = true
        }

        override fun onDisconnected() {
            printerService = null
            _disponivel.value = false
        }
    }

    fun conectar() {
        runCatching {
            InnerPrinterManager.getInstance().bindService(application, callback)
        } // Device não-Sunmi: exceção engolida de propósito, recurso fica desativado
    }

    fun desconectar() {
        runCatching {
            InnerPrinterManager.getInstance().unBindService(application, callback)
        }
        printerService = null
        _disponivel.value = false
    }

    /**
     * Imprime um "ticket do clima" na bobina de 58mm (32 colunas na fonte padrão).
     */
    fun imprimirTicket(clima: WeatherInfo) {
        val printer = printerService ?: return
        val dataHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))
            .format(Date(clima.atualizadoEmMillis))

        runCatching {
            printer.setAlignment(ALINHAMENTO_CENTRO, null)
            printer.printTextWithFont("CLIMANOW\n", null, 32f, null)
            printer.printText("${clima.cidade}\n", null)
            printer.printText(linha() + "\n", null)

            printer.printTextWithFont("${clima.atual.temperatura.toInt()} C\n", null, 48f, null)
            printer.printText("${clima.atual.condicao.descricao}\n", null)
            printer.printText(linha() + "\n", null)

            printer.setAlignment(ALINHAMENTO_ESQUERDA, null)
            printer.printText("Sensacao: ${clima.atual.sensacaoTermica.toInt()} C\n", null)
            printer.printText("Umidade:  ${clima.atual.umidade}%\n", null)
            printer.printText("Vento:    ${clima.atual.ventoKmH.toInt()} km/h\n", null)
            printer.printText(linha() + "\n", null)

            printer.printText("Proximos dias:\n", null)
            clima.proximosDias.take(3).forEach { dia ->
                printer.printText(
                    "${dia.dataIso.takeLast(5)}  ${dia.temperaturaMin.toInt()}/${dia.temperaturaMax.toInt()} C  ${dia.condicao.descricao}\n",
                    null,
                )
            }

            printer.setAlignment(ALINHAMENTO_CENTRO, null)
            printer.printText(linha() + "\n", null)
            printer.printText("Emitido em $dataHora\n", null)
            printer.lineWrap(3, null) // avança o papel para facilitar o corte
        }
    }

    private fun linha() = "-".repeat(32)

    private companion object {
        const val ALINHAMENTO_ESQUERDA = 0
        const val ALINHAMENTO_CENTRO = 1
    }
}
