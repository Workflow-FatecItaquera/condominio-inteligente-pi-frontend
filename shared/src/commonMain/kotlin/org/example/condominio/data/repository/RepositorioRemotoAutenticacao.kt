package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.remote.LoginRequest
import org.example.condominio.data.remote.RegistroRequest

class RepositorioRemotoAutenticacao(private val api: ApiClient) {

    /** Faz login e devolve o token JWT. */
    suspend fun login(email: String, senha: String): String {
        val resposta = api.enviar(HttpMethod.Post, ApiConfig.CAMINHO_LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email = email, senha = senha))
        }
        return api.extrairToken(resposta.bodyAsText())
            ?: throw ApiException("A resposta do servidor não trouxe o token de autenticação.")
    }

    /** Registra o usuário e devolve o token JWT (se o servidor não devolver, faz o login em seguida). */
    suspend fun registrar(dados: RegistroRequest): String {
        val resposta = api.enviar(HttpMethod.Post, ApiConfig.CAMINHO_REGISTRO) {
            contentType(ContentType.Application.Json)
            setBody(dados)
        }
        return api.extrairToken(resposta.bodyAsText()) ?: login(dados.email, dados.senha)
    }
}
