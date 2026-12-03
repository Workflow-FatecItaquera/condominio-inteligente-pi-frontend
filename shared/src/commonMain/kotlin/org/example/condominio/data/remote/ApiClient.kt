package org.example.condominio.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import org.example.condominio.data.session.Papel
import org.example.condominio.data.session.SessaoAuth
import kotlin.coroutines.cancellation.CancellationException

/** Cliente HTTP único da aplicação. Anexa o token JWT da sessão em todas as requisições. */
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
        install(HttpTimeout) { requestTimeoutMillis = 20_000 }
        expectSuccess = false
    }

    suspend fun enviar(
        metodo: HttpMethod,
        caminho: String,
        bloco: HttpRequestBuilder.() -> Unit = {}
    ): HttpResponse {
        val tokenEnviado = sessao.token
        val resposta = try {
            http.request(ApiConfig.baseUrl + caminho) {
                method = metodo
                tokenEnviado?.let { bearerAuth(it); sessao.papel?.let { papel -> header("X-Perfil",papel.name) } }
                // O administrador consulta todos; o servidor trata o cabeçalho apenas como redução.
                val emUso = sessao.condominio?.takeIf { sessao.papel != Papel.ADMIN && ApiConfig.ehColecao(caminho) }
                if (tokenEnviado != null && emUso != null) header("X-Condominio", emUso.toString())
                bloco()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Na Web, o motor do Ktor lança Error (e não Exception) quando o servidor não responde.
            throw ApiException("Não foi possível conectar ao servidor. Verifique a conexão e o endereço da API.")
        }

        if (resposta.status.isSuccess()) return resposta

        if (resposta.status == HttpStatusCode.Unauthorized && tokenEnviado != null && tokenEnviado == sessao.token) {
            sessao.encerrar()
        }
        throw ApiException(extrairMensagem(resposta, noLogin = caminho == ApiConfig.CAMINHO_LOGIN), resposta.status.value)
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

    /** Procura o token JWT na resposta (campos "token", "accessToken", "jwt"...). */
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

    private suspend fun extrairMensagem(resposta: HttpResponse, noLogin: Boolean): String {
        val texto = runCatching { resposta.bodyAsText() }.getOrDefault("")
        val doServidor = runCatching {
            val elemento = conversor.parseToJsonElement(texto)
            if (elemento is JsonObject) {
                listOf("message", "mensagem", "detail", "erro", "error")
                    .firstNotNullOfOrNull { (elemento[it] as? JsonPrimitive)?.contentOrNull?.takeIf { m -> m.isNotBlank() } }
            } else null
        }.getOrNull()
        if (doServidor != null) return doServidor

        // O backend devolve erros de validação como {"campo": "mensagem"}; junta todas as mensagens.
        val porCampo = runCatching {
            (conversor.parseToJsonElement(texto) as? JsonObject)
                ?.values?.mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.contentOrNull?.takeIf { m -> m.isNotBlank() } }
                ?.takeIf { it.isNotEmpty() && it.size == (conversor.parseToJsonElement(texto) as JsonObject).size }
                ?.joinToString(" ")
        }.getOrNull()
        if (porCampo != null && resposta.status.value == 400) return porCampo

        return when (resposta.status.value) {
            400 -> "Dados inválidos. Revise os campos informados."
            401 -> if (noLogin) "E-mail ou senha incorretos." else "Sua sessão expirou. Entre novamente."
            403 -> "Você não tem permissão para realizar esta operação."
            404 -> "Registro não encontrado."
            409 -> "Conflito: o registro já existe ou está em uso."
            in 500..599 -> "Erro interno do servidor. Tente novamente mais tarde."
            else -> "Erro ${resposta.status.value} ao comunicar com o servidor."
        }
    }

    fun fechar() {
        http.close()
    }
}
