package com.climanow.core

/**
 * Erros de domínio tipados — evita propagar exceções cruas até a UI.
 */
sealed class AppError(message: String) : Exception(message) {
    data object SemConexao : AppError("Sem conexão com a internet. Exibindo dados salvos.") {
        private fun readResolve(): Any = SemConexao
    }
    data object PermissaoLocalizacaoNegada : AppError("Permissão de localização negada.") {
        private fun readResolve(): Any = PermissaoLocalizacaoNegada
    }
    data object LocalizacaoIndisponivel :
        AppError("Não foi possível obter sua localização. Verifique se o GPS está ativo.") {
        private fun readResolve(): Any = LocalizacaoIndisponivel
    }
    data class ErroApi(val codigo: Int, val detalhe: String) : AppError("Erro na API ($codigo): $detalhe")
    data class Desconhecido(val detalhe: String) : AppError(detalhe)
}
