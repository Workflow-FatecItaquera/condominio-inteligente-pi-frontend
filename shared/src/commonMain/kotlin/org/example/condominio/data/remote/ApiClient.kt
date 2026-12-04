package org.example.condominio.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.example.condominio.data.session.SessaoAuth

class ApiClient(private val sessao: SessaoAuth) {

    val conversor = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
        encodeDefaults = true
        isLenient = true
    }

    private val http = HttpClient {
        install(ContentNegotiation) { json(conversor) }
        // O banco remoto pode levar vários segundos para responder.
        install(HttpTimeout) { requestTimeoutMillis = 30_000 }
        expectSuccess = false
    }

    suspend fun enviar(
        metodo: HttpMethod,
        caminho: String,
        bloco: HttpRequestBuilder.() -> Unit = {}
    ): HttpResponse {
        // Cadastro e login são públicos: nenhum token anterior segue com eles.
        val publica = caminho.startsWith("/auth/")
        val tokenEnviado = sessao.token.takeUnless { publica }
        val resposta = try {
            http.request(ApiConfig.baseUrl + caminho) {
                method = metodo
                tokenEnviado?.let { bearerAuth(it); sessao.papel?.let { papel -> header("X-Perfil",papel.name) } }
                // O servidor trata o cabeçalho apenas como redução do que a conta já pode ver.
                val emUso = sessao.condominio?.takeIf { ApiConfig.ehColecao(caminho) }
                if (tokenEnviado != null && emUso != null) header("X-Condominio", emUso.toString())
                bloco()
            }
        } catch (e: Throwable) {
            if (generateSequence(e) { it.cause }.any { it is HttpRequestTimeoutException })
                throw ApiException("O servidor demorou demais para responder. Tente novamente.")
            if (e is CancellationException) throw e
            // Na Web, o motor do Ktor lança Error (e não Exception) quando o servidor não responde.
            throw ApiException("Não foi possível conectar ao servidor. Confira se o backend está ligado em ${ApiConfig.baseUrl}.")
        }

        if (resposta.status.isSuccess()) return resposta

        if (resposta.status == HttpStatusCode.Unauthorized && tokenEnviado != null && tokenEnviado == sessao.token) {
            sessao.encerrar()
        }
        throw recusa(resposta, publica)
    }

    /** Aceita uma lista JSON pura ou um objeto paginado com a lista em "content", "data", etc. */
    fun <T> decodificarLista(texto: String, serializer: KSerializer<T>): List<T> {
        if (texto.isBlank()) return emptyList()
        val array = when (val raiz = conversor.parseToJsonElement(texto)) {
            is JsonArray -> raiz
            is JsonObject -> listOf("content", "data", "items", "registros", "lista")
                .firstNotNullOfOrNull { raiz[it] as? JsonArray } ?: JsonArray(emptyList())
            else -> JsonArray(emptyList())
        }
        return conversor.decodeFromJsonElement(ListSerializer(serializer), array)
    }

    fun extrairToken(texto: String): String? {
        val limpo = texto.trim()
        if (limpo.isEmpty()) return null
        val elemento = runCatching { conversor.parseToJsonElement(limpo) }.getOrNull()
        if (elemento is JsonObject) {
            val chaves = listOf("token", "accessToken", "access_token", "jwt", "idToken")
            chaves.firstNotNullOfOrNull { (elemento[it] as? JsonPrimitive)?.contentOrNull }?.let { return it }
            val interno = elemento["data"] as? JsonObject
            if (interno != null) {
                chaves.firstNotNullOfOrNull { (interno[it] as? JsonPrimitive)?.contentOrNull }?.let { return it }
            }
            return null
        }
        if (elemento is JsonPrimitive && elemento.isString) return elemento.contentOrNull
        return if (limpo.count { it == '.' } == 2 && !limpo.contains(' ')) limpo else null
    }

    private suspend fun recusa(resposta: HttpResponse, publica: Boolean): ApiException {
        val status = resposta.status.value
        val texto = runCatching { resposta.bodyAsText() }.getOrDefault("")
        val corpo = runCatching { conversor.parseToJsonElement(texto) as? JsonObject }.getOrNull()
            // A resposta padrão do Spring ({"timestamp","error","path"}) não é escrita para a pessoa.
            ?.takeUnless { "timestamp" in it && "path" in it }
        if (corpo != null) {
            val textos = corpo.mapNotNull { (chave, valor) ->
                (valor as? JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }?.let { chave to it }
            }.toMap()
            listOf("mensagem", "message", "detail", "erro").firstNotNullOfOrNull { textos[it] }
                ?.let { return ApiException(it, status) }
            // Erros de validação chegam como {"campo": "mensagem"}.
            if (status == 400 && textos.isNotEmpty() && textos.size == corpo.size)
                return ApiException(textos.values.joinToString(" "), status, textos)
        }
        return ApiException(mensagemDoStatus(status, publica), status)
    }

    private fun mensagemDoStatus(status: Int, publica: Boolean): String = when {
        status == 400 -> "Dados inválidos. Revise os campos informados."
        status == 401 -> if (publica) "E-mail ou senha incorretos." else "Sua sessão expirou. Entre novamente."
        status == 403 -> "Você não possui permissão para realizar esta operação."
        status == 404 && publica ->
            "O endereço ${ApiConfig.baseUrl} não respondeu como o servidor do Lume. Confira a porta do backend."
        status == 404 -> "Registro não encontrado."
        status == 409 -> "Conflito: o registro já existe ou está em uso."
        status == 503 -> "O servidor está indisponível no momento. Tente novamente em instantes."
        status >= 500 -> "Erro interno do servidor. Tente novamente em instantes."
        else -> "Erro $status ao comunicar com o servidor."
    }

    fun fechar() {
        http.close()
    }
}
