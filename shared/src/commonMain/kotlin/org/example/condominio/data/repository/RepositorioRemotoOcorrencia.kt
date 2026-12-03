package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.Ocorrencia

class RepositorioRemotoOcorrencia(private val api: ApiClient) {

    private val caminho = ApiConfig.CAMINHO_OCORRENCIAS

    suspend fun listar(): List<Ocorrencia> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Ocorrencia.serializer())
    }

    suspend fun criar(ocorrencia: Ocorrencia) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(ocorrencia)
        }
    }

    suspend fun atualizar(id: Long, ocorrencia: Ocorrencia) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(ocorrencia)
        }
    }

    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
