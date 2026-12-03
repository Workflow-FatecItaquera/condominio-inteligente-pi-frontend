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

/** Equipamentos, eventos e comandos do condomínio informado. O servidor confere vínculo e permissão. */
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

    /** Somente a portaria. Falha de comunicação (502) ou transporte bloqueado (503) chegam como erro. */
    suspend fun solicitarAbertura(id: Long, visitaId: Long?): ComandoDispositivo = ler(
        "$caminho/$id/comandos", ComandoDispositivo.serializer(), HttpMethod.Post,
        corpo(PedidoDeComando(visitaId), PedidoDeComando.serializer())
    )

    suspend fun configurar(id: Long, configuracao: ConfiguracaoDoDispositivo): Dispositivo = ler(
        "$caminho/$id", Dispositivo.serializer(), HttpMethod.Put, corpo(configuracao, ConfiguracaoDoDispositivo.serializer())
    )

    private fun <T> corpo(valor: T, serializador: KSerializer<T>): HttpRequestBuilder.() -> Unit = {
        setBody(TextContent(api.conversor.encodeToString(serializador, valor), ContentType.Application.Json))
    }

    private suspend fun <T> ler(
        rota: String, serializador: KSerializer<T>, metodo: HttpMethod = HttpMethod.Get,
        bloco: HttpRequestBuilder.() -> Unit = {}
    ): T = api.conversor.decodeFromString(serializador, api.enviar(metodo, rota, bloco).bodyAsText())
}
