package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.Apartamento

/** Acessa os endpoints REST de apartamento (GET, POST, PUT e DELETE). */
class RepositorioRemotoApartamento(private val api: ApiClient) {

    private val caminho = ApiConfig.CAMINHO_APARTAMENTOS

    /** GET: lista todos os registros. */
    suspend fun listar(): List<Apartamento> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Apartamento.serializer())
    }

    /** POST: cria um novo registro. */
    suspend fun criar(apartamento: Apartamento) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(apartamento)
        }
    }

    /** PUT: atualiza o registro com o id informado. */
    suspend fun atualizar(id: Long, apartamento: Apartamento) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(apartamento)
        }
    }

    /** DELETE: remove o registro com o id informado. */
    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
