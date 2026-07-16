package com.climanow.core

/**
 * Wrapper genérico que representa o estado de uma operação de dados.
 * Permite que a UI reaja a carregamento, sucesso e erro de forma uniforme.
 */
sealed interface Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>
    data class Error(val message: String, val throwable: Throwable? = null) : Resource<Nothing>
    data object Loading : Resource<Nothing>
}
