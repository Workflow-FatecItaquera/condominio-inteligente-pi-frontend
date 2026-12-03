package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.Visitante
import org.example.condominio.domain.model.VisitanteDados

/** Acessa os endpoints REST de visitante do condomínio em uso (GET, POST, PUT e DELETE). */
class RepositorioRemotoVisitante(private val api: ApiClient, private val condominio: () -> Long?) {

    private val caminho get() = ApiConfig.doCondominio(condominio(), "visitantes")

    /** GET: lista os visitantes que a sessão alcança. */
    suspend fun listar(): List<Visitante> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Visitante.serializer())
    }

    /** GET por id. */
    suspend fun buscarPorId(id: Long): Visitante =
        api.conversor.decodeFromString(Visitante.serializer(), api.enviar(HttpMethod.Get, "$caminho/$id").bodyAsText())

    /** POST: cria um novo registro e o devolve, para enviar em seguida a fotografia. */
    suspend fun criar(dados: VisitanteDados): Visitante {
        val resposta = api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(dados)
        }
        return api.conversor.decodeFromString(Visitante.serializer(), resposta.bodyAsText())
    }

    /** Rota da fotografia do visitante no condomínio em uso. */
    fun rotaDaFoto(id: Long) = "$caminho/$id/foto"

    /** PUT: atualiza o registro com o id informado. */
    suspend fun atualizar(id: Long, dados: VisitanteDados) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(dados)
        }
    }

    /** DELETE: arquiva o registro com o id informado. */
    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
