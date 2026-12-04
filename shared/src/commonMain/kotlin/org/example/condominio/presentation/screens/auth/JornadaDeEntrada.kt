package org.example.condominio.presentation.screens.auth

import kotlinx.serialization.json.JsonObject
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.session.Papel
import org.example.condominio.domain.model.referenciaDeFoto
import org.example.condominio.portal.*
import org.example.condominio.presentation.components.TipoAviso

/** Um condomínio que a conta acessa hoje, como a tela "Meus condomínios" o mostra. */
data class CondominioDoAcesso(
    val id: Long, val nome: String, val perfis: List<Papel>, val unidade: String?, val emVerificacao: Boolean,
    val local: String = "", val foto: String? = null
)

/** "Bairro · Cidade/UF" com o que a API tiver informado. */
fun LinhaJson.localDoCondominio(): String {
    val cidade = listOf(texto("cidade"), texto("uf")).filter(String::isNotBlank).joinToString("/")
    return listOf(texto("bairro"), cidade).filter(String::isNotBlank).joinToString(" · ")
}

fun LinhaJson.fotoDoCondominio(): String? = referenciaDeFoto(texto("fotoUrl").ifBlank { null }, texto("fotoVersao"))

/** Monta a lista a partir de GET /api/usuarios/me: `condominios` (só os que dão acesso) e `vinculos` (unidades). */
fun condominiosDoAcesso(me: JsonObject): List<CondominioDoAcesso> {
    val vinculos = me.lista("vinculos")
    return me.lista("condominios").mapNotNull { c ->
        val id = c.id() ?: return@mapNotNull null
        val perfis = c.strings("papeis").mapNotNull { n -> Papel.entries.find { it.name == n } }.sortedByDescending { it.ordinal }
        val unidades = vinculos
            .filter { it.texto("status") == "Aprovado" && it.id("condominioId") == id && it.id("apartamentoId") != null }
            .map { it.texto("unidade") }.filter(String::isNotBlank).distinct()
        CondominioDoAcesso(id, c.texto("nome"), perfis, unidades.joinToString(", ").ifBlank { null }, c.texto("statusVerificacao") == "PENDENTE",
            c.localDoCondominio(), c.fotoDoCondominio())
    }
}

data class ResultadoDaAtualizacao(val texto: String, val tipo: TipoAviso)

private fun LinhaJson.chaveDoPedido() = listOf(texto("vinculoId"), texto("condominioId"), texto("apartamentoId")).joinToString(":")

/** Compara os pedidos antes e depois de consultar a API, para o feedback de "Atualizar situação". */
fun resumoDaAtualizacao(antes: List<LinhaJson>, depois: List<LinhaJson>): ResultadoDaAtualizacao {
    val anterior = antes.associate { it.chaveDoPedido() to it.texto("status") }
    val mudaram = depois.filter { anterior[it.chaveDoPedido()] != it.texto("status") }
    val aprovado = mudaram.firstOrNull { it.texto("status") == "Aprovado" }
    val recusado = mudaram.firstOrNull { it.texto("status") == "Recusado" }
    return when {
        aprovado != null -> ResultadoDaAtualizacao(
            "Seu pedido para ${aprovado.texto("condominio")} foi aprovado. Já é possível abrir o condomínio, sem entrar de novo.", TipoAviso.CONFIRMACAO)
        recusado != null -> ResultadoDaAtualizacao("Seu pedido para ${recusado.texto("condominio")} foi recusado.", TipoAviso.ATENCAO)
        depois.any { it.texto("status") == "Aguardando" } ->
            ResultadoDaAtualizacao("Situação atualizada: seus pedidos continuam aguardando decisão.", TipoAviso.INFORMACAO)
        else -> ResultadoDaAtualizacao("Situação atualizada.", TipoAviso.INFORMACAO)
    }
}

/**
 * Mantém a mensagem que o servidor enviou. Só troca o texto genérico que o ApiClient usa quando a resposta
 * não trouxe mensagem, por outro que explica o que aconteceu no pedido de ingresso.
 */
fun Throwable.mensagemDoIngresso(): String {
    val recusa = this as? ApiException ?: return mensagemAmigavel()
    val texto = recusa.message.orEmpty()
    return when {
        recusa.status == 409 && texto.startsWith("Conflito:") ->
            "Já existe um pedido seu em andamento para este condomínio, perfil ou unidade, ou você já tem acesso. Confira em Minhas solicitações."
        recusa.status == 404 && texto == "Registro não encontrado." ->
            "O condomínio ou a unidade não está mais disponível. Refaça a busca."
        recusa.status == 403 && texto.startsWith("Você não possui permissão") ->
            "Sua conta não pode solicitar este acesso."
        else -> mensagemAmigavel()
    }
}

fun Portal.idsDosCondominios(): Set<Long> = condominios.mapNotNull { it.id() }.toSet()

/**
 * Depois de cadastrar um condomínio: recarrega a identidade, escolhe o condomínio que não existia em [idsAntes]
 * e o torna o condomínio em uso. Devolve false se nenhum novo apareceu (o chamador decide o que fazer).
 */
suspend fun Portal.selecionarCondominioCriado(idsAntes: Set<Long>): Boolean {
    carregar()
    val novo = idsDosCondominios().firstOrNull { it !in idsAntes } ?: return false
    usarCondominio(novo)
    return true
}
