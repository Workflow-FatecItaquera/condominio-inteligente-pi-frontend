package org.example.condominio.data.session

import org.example.condominio.data.remote.ApiException

/** Por que a sessão não pôde ser usada. Só [SESSAO_INVALIDA] justifica pedir um novo login. */
enum class FalhaDeSessao { SESSAO_INVALIDA, SEM_AUTORIZACAO, SERVIDOR_INDISPONIVEL, OUTRA }

fun Throwable.falhaDeSessao(): FalhaDeSessao {
    val recusa = this as? ApiException ?: return FalhaDeSessao.OUTRA
    return when (recusa.status) {
        401 -> FalhaDeSessao.SESSAO_INVALIDA
        403 -> FalhaDeSessao.SEM_AUTORIZACAO
        null, 502, 503, 504 -> FalhaDeSessao.SERVIDOR_INDISPONIVEL
        else -> FalhaDeSessao.OUTRA
    }
}

fun FalhaDeSessao.mensagem(): String = when (this) {
    FalhaDeSessao.SESSAO_INVALIDA -> "Sua sessão expirou. Entre novamente."
    FalhaDeSessao.SEM_AUTORIZACAO -> "Esta conta não tem mais acesso a este condomínio."
    FalhaDeSessao.SERVIDOR_INDISPONIVEL -> "Não foi possível falar com o servidor agora. Sua sessão foi mantida: tente novamente."
    FalhaDeSessao.OUTRA -> "Não foi possível carregar o seu acesso."
}
