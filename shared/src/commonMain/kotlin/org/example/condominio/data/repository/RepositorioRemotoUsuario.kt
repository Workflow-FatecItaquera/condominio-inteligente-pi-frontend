package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.data.remote.RegistroRequest
import kotlinx.serialization.Serializable

import org.example.condominio.domain.model.Usuario

/** Acessa os endpoints REST de usuário (GET, POST, PUT e DELETE). */
class RepositorioRemotoUsuario(private val api: ApiClient) {

    @Serializable
    private data class Perfil(val nome: String, val cpf: String, val telefone: String?, val foto: String?)

    private val caminho = ApiConfig.CAMINHO_USUARIOS

    /** GET: lista todos os registros. */
    suspend fun listar(): List<Usuario> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Usuario.serializer())
    }

    /** POST: cria uma conta. Restrito ao administrador; o autocadastro usa a tela de registro. */
    suspend fun criar(usuario: Usuario) {
        api.enviar(HttpMethod.Post, caminho) {
            contentType(ContentType.Application.Json)
            setBody(RegistroRequest(
                nome = usuario.nome,
                cpf = usuario.cpf,
                email = requireNotNull(usuario.email),
                senha = requireNotNull(usuario.senha),
                telefone = usuario.telefone
            ))
        }
    }

    /** PUT: atualiza o registro com o id informado. */
    suspend fun atualizar(id: Long, usuario: Usuario) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(Perfil(usuario.nome, usuario.cpf, usuario.telefone, usuario.foto))
        }
    }

    suspend fun alterarPapel(id: Long, papel: String) {
        api.enviar(HttpMethod.Put, "$caminho/$id/papeis") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("papel" to papel))
        }
    }

    /** DELETE: remove o registro com o id informado. */
    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
