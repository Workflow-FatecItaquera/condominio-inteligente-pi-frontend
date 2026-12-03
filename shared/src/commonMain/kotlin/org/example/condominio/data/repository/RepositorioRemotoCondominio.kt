package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.Condominio

/** Acessa os endpoints REST de condomínio (GET, POST, PUT e DELETE). */
class RepositorioRemotoCondominio(private val api: ApiClient) {

    private val caminho = ApiConfig.CAMINHO_CONDOMINIOS

    /** GET: lista todos os registros. */
    suspend fun listar(): List<Condominio> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Condominio.serializer())
    }

    /** POST: cria um novo registro. */
    suspend fun criar(condominio: Condominio) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(condominio)
        }
    }

    /** PUT: atualiza o registro com o id informado. */
    suspend fun atualizar(id: Long, condominio: Condominio) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(condominio)
        }
    }

    /** DELETE: remove o registro com o id informado. */
    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
