package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.Pagamento

class RepositorioRemotoPagamento(private val api: ApiClient) {

    private val caminho = ApiConfig.CAMINHO_PAGAMENTOS

    suspend fun listar(): List<Pagamento> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Pagamento.serializer())
    }

    suspend fun criar(pagamento: Pagamento) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(pagamento)
        }
    }

    suspend fun atualizar(id: Long, pagamento: Pagamento) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(pagamento)
        }
    }

    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
