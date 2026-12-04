package org.example.condominio.data.repository

import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.content.TextContent
import kotlinx.serialization.KSerializer
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.*

class RepositorioRemotoDispositivo(private val api: ApiClient, private val condominio: () -> Long?) {

    private val caminho get() = ApiConfig.doCondominio(condominio(), "dispositivos")

    suspend fun listar(): List<Dispositivo> =
        api.decodificarLista(api.enviar(HttpMethod.Get, caminho).bodyAsText(), Dispositivo.serializer())

    suspend fun situacao(id: Long): SituacaoDoDispositivo = ler("$caminho/$id/status", SituacaoDoDispositivo.serializer())

    /** Mais recentes primeiro. O servidor limita [tamanho] a 100. */
    suspend fun eventos(id: Long, tamanho: Int): Paginado<EventoDispositivo> =
        ler("$caminho/$id/eventos?pagina=0&tamanho=$tamanho", Paginado.serializer(EventoDispositivo.serializer()))

    suspend fun comandos(id: Long, tamanho: Int): Paginado<ComandoDispositivo> =
        ler("$caminho/$id/comandos?pagina=0&tamanho=$tamanho", Paginado.serializer(ComandoDispositivo.serializer()))

    /** Somente a portaria. Falha de comunicação (502) ou envio desligado (503) chegam como erro. */
    suspend fun solicitarAbertura(id: Long, visitaId: Long?): ComandoDispositivo = ler(
        "$caminho/$id/comandos", ComandoDispositivo.serializer(), HttpMethod.Post,
        corpo(PedidoDeComando(visitaId), PedidoDeComando.serializer())
    )

    suspend fun configurar(id: Long, configuracao: ConfiguracaoDoDispositivo): Dispositivo = ler(
        "$caminho/$id", Dispositivo.serializer(), HttpMethod.Put, corpo(configuracao, ConfiguracaoDoDispositivo.serializer())
    )

    /** Somente o síndico. Associa um equipamento livre ou reativa um desativado deste condomínio. */
    suspend fun associar(associacao: AssociacaoDeDispositivo): Dispositivo = ler(
        caminho, Dispositivo.serializer(), HttpMethod.Post, corpo(associacao, AssociacaoDeDispositivo.serializer())
    )

    suspend fun desativar(id: Long): Dispositivo = ler("$caminho/$id/desativar", Dispositivo.serializer(), HttpMethod.Post)

    /** O equipamento fica livre para nova associação; as movimentações já recebidas continuam gravadas. */
    suspend fun desvincular(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }

    /** Situação do recebimento por MQTT e do envio do comando demonstrativo neste servidor. */
    suspend fun integracao(): DiagnosticoIot = ler("$caminho/integracao", DiagnosticoIot.serializer())

    private fun <T> corpo(valor: T, serializador: KSerializer<T>) = api.corpoJson(valor, serializador)

    private suspend fun <T> ler(
        rota: String, serializador: KSerializer<T>, metodo: HttpMethod = HttpMethod.Get,
        bloco: HttpRequestBuilder.() -> Unit = {}
    ): T = api.ler(rota, serializador, metodo, bloco)
}

private fun <T> ApiClient.corpoJson(valor: T, serializador: KSerializer<T>): HttpRequestBuilder.() -> Unit = {
    setBody(TextContent(conversor.encodeToString(serializador, valor), ContentType.Application.Json))
}

private suspend fun <T> ApiClient.ler(
    rota: String, serializador: KSerializer<T>, metodo: HttpMethod = HttpMethod.Get,
    bloco: HttpRequestBuilder.() -> Unit = {}
): T = conversor.decodeFromString(serializador, enviar(metodo, rota, bloco).bodyAsText())
