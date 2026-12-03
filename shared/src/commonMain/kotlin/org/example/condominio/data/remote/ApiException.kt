package org.example.condominio.data.remote

import kotlin.coroutines.cancellation.CancellationException

class ApiException(mensagem: String) : Exception(mensagem)

/** Converte qualquer erro em uma mensagem curta para o usuário. */
fun Throwable.mensagemAmigavel(): String = when (this) {
    is ApiException -> message ?: "Erro ao comunicar com o servidor."
    is CancellationException -> "Operação cancelada."
    else -> "Não foi possível processar a resposta do servidor."
}
