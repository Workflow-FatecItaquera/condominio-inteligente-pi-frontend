package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.*

/** Autorizações de visita e controle de entrada e saída do condomínio em uso. */
class RepositorioRemotoVisita(private val api: ApiClient, private val condominio: () -> Long?) {

    private val caminho get() = ApiConfig.doCondominio(condominio(), "visitas")

    suspend fun listar(): List<Visita> =
        api.decodificarLista(api.enviar(HttpMethod.Get, caminho).bodyAsText(), Visita.serializer())

    /** Exclusivo de portaria e síndico. [data] no formato AAAA-MM-DD; vazia significa hoje. */
    suspend fun esperadas(data: String): List<VisitaEsperada> {
        val filtro = if (data.isBlank()) "" else "?data=${data.trim()}"
        return api.decodificarLista(api.enviar(HttpMethod.Get, "$caminho/esperadas$filtro").bodyAsText(), VisitaEsperada.serializer())
    }

    suspend fun autorizar(visita: NovaVisita): Visita = enviar("", visita, NovaVisita.serializer())

    suspend fun cancelar(id: Long, motivo: String?): Visita = enviar("/$id/cancelar", MotivoDeVisita(motivo), MotivoDeVisita.serializer())

    suspend fun recusar(id: Long, motivo: String): Visita = enviar("/$id/recusar", MotivoDeVisita(motivo), MotivoDeVisita.serializer())

    suspend fun registrarEntrada(id: Long, codigo: String): Visita = enviar("/$id/entrada", CodigoDeVisita(codigo), CodigoDeVisita.serializer())

    suspend fun validarCodigo(codigo: String): Visita = enviar("/validar-codigo", CodigoDeVisita(codigo), CodigoDeVisita.serializer())

    suspend fun registrarSaida(id: Long): Visita =
        api.conversor.decodeFromString(Visita.serializer(), api.enviar(HttpMethod.Post, "$caminho/$id/saida").bodyAsText())

    private suspend fun <T> enviar(sufixo: String, corpo: T, serializador: kotlinx.serialization.KSerializer<T>): Visita {
        val resposta = api.enviar(HttpMethod.Post, caminho + sufixo) {
            setBody(io.ktor.http.content.TextContent(api.conversor.encodeToString(serializador, corpo), ContentType.Application.Json))
        }
        return api.conversor.decodeFromString(Visita.serializer(), resposta.bodyAsText())
    }
}
