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

    // ----- Gestão pelo síndico -----

    suspend fun ativar(ativacao: AtivacaoDeDispositivo): Dispositivo = ler(
        "$caminho/ativar", Dispositivo.serializer(), HttpMethod.Post, corpo(ativacao, AtivacaoDeDispositivo.serializer())
    )

    suspend fun desativar(id: Long): Dispositivo = ler("$caminho/$id/desativar", Dispositivo.serializer(), HttpMethod.Post)

    /** Catálogo de produtos. Não há venda. */
    suspend fun produtos(): List<ProdutoIot> =
        api.decodificarLista(api.enviar(HttpMethod.Get, "/api/produtos-iot").bodyAsText(), ProdutoIot.serializer())

    private fun <T> corpo(valor: T, serializador: KSerializer<T>) = api.corpoJson(valor, serializador)

    private suspend fun <T> ler(
        rota: String, serializador: KSerializer<T>, metodo: HttpMethod = HttpMethod.Get,
        bloco: HttpRequestBuilder.() -> Unit = {}
    ): T = api.ler(rota, serializador, metodo, bloco)
}

/** Rotas exclusivas do administrador global: autorização e diagnóstico, sem operar condomínios. */
class RepositorioRemotoPlataformaIot(private val api: ApiClient) {

    private val caminho = "/admin/dispositivos"

    /** [status] nulo traz todos, inclusive os pendentes vistos apenas no MQTT. */
    suspend fun listar(status: String? = null): List<Dispositivo> = api.decodificarLista(
        api.enviar(HttpMethod.Get, caminho + (status?.let { "?status=$it" } ?: "")).bodyAsText(), Dispositivo.serializer()
    )

    suspend fun registrar(registro: RegistroDeDispositivo): Dispositivo = api.ler(
        caminho, Dispositivo.serializer(), HttpMethod.Post, api.corpoJson(registro, RegistroDeDispositivo.serializer())
    )

    suspend fun liberar(id: Long, codigo: String): Dispositivo = api.ler(
        "$caminho/$id/liberar", Dispositivo.serializer(), HttpMethod.Post,
        api.corpoJson(LiberacaoDeDispositivo(codigo), LiberacaoDeDispositivo.serializer())
    )

    suspend fun diagnostico(): DiagnosticoIot = api.ler("$caminho/diagnostico", DiagnosticoIot.serializer())
}

private fun <T> ApiClient.corpoJson(valor: T, serializador: KSerializer<T>): HttpRequestBuilder.() -> Unit = {
    setBody(TextContent(conversor.encodeToString(serializador, valor), ContentType.Application.Json))
}

private suspend fun <T> ApiClient.ler(
    rota: String, serializador: KSerializer<T>, metodo: HttpMethod = HttpMethod.Get,
    bloco: HttpRequestBuilder.() -> Unit = {}
): T = conversor.decodeFromString(serializador, enviar(metodo, rota, bloco).bodyAsText())
