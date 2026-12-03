package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.Despesa

/** Acessa os endpoints REST de despesa (GET, POST, PUT e DELETE). */
class RepositorioRemotoDespesa(private val api: ApiClient) {

    private val caminho = ApiConfig.CAMINHO_DESPESAS

    /** GET: lista todos os registros. */
    suspend fun listar(): List<Despesa> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Despesa.serializer())
    }

    /** POST: cria um novo registro. */
    suspend fun criar(despesa: Despesa) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(despesa)
        }
    }

    /** PUT: atualiza o registro com o id informado. */
    suspend fun atualizar(id: Long, despesa: Despesa) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(despesa)
        }
    }

    /** DELETE: remove o registro com o id informado. */
    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
