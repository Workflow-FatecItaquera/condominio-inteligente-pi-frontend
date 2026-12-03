package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.AreaComum

class RepositorioRemotoAreaComum(private val api: ApiClient) {

    private val caminho = ApiConfig.CAMINHO_AREAS_COMUNS

    suspend fun listar(): List<AreaComum> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), AreaComum.serializer())
    }

    suspend fun criar(areaComum: AreaComum) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(areaComum)
        }
    }

    suspend fun atualizar(id: Long, areaComum: AreaComum) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(areaComum)
        }
    }

    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
