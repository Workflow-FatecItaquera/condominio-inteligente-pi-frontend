package org.example.condominio.data.remote

import kotlin.coroutines.cancellation.CancellationException

/** [status] é o código HTTP da recusa; nulo quando não houve resposta do servidor. */
class ApiException(mensagem: String, val status: Int? = null) : Exception(mensagem)

fun Throwable.mensagemAmigavel(): String = when (this) {
    is ApiException -> message ?: "Erro ao comunicar com o servidor."
    is CancellationException -> "Operação cancelada."
    else -> "Não foi possível processar a resposta do servidor."
}
