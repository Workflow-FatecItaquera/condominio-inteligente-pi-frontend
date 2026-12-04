package org.example.condominio.data.remote

import kotlin.coroutines.cancellation.CancellationException

class ApiException(mensagem: String, val status: Int? = null, val campos: Map<String, String> = emptyMap()) : Exception(mensagem)

fun Throwable.camposRecusados(): Map<String, String> {
    val recusa = this as? ApiException ?: return emptyMap()
    if (recusa.campos.isNotEmpty()) return recusa.campos
    val texto = recusa.message.orEmpty()
    return when {
        recusa.status != 409 -> emptyMap()
        "e-mail" in texto.lowercase() -> mapOf("email" to texto)
        "CPF" in texto -> mapOf("cpf" to texto)
        else -> emptyMap()
    }
}

fun Throwable.mensagemAmigavel(): String = when (this) {
    is ApiException -> message ?: "Erro ao comunicar com o servidor."
    is CancellationException -> "Operação cancelada."
    else -> "Não foi possível processar a resposta do servidor."
}
