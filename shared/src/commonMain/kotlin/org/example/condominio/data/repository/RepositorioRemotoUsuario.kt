package org.example.condominio.data.repository

import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiConfig
import org.example.condominio.domain.model.NovaPessoa
import org.example.condominio.domain.model.Usuario

class RepositorioRemotoUsuario(private val api: ApiClient) {

    @Serializable
    private data class Perfil(val nome: String, val cpf: String, val telefone: String?, val foto: String?)

    private val caminho = ApiConfig.CAMINHO_USUARIOS

    suspend fun listar(): List<Usuario> {
        val resposta = api.enviar(HttpMethod.Get, caminho)
        return api.decodificarLista(resposta.bodyAsText(), Usuario.serializer())
    }

    /** O síndico cadastra um morador ou porteiro já ligado ao condomínio informado. */
    suspend fun cadastrarNoCondominio(condominioId: Long?, pessoa: NovaPessoa) {
        api.enviar(HttpMethod.Post, ApiConfig.doCondominio(condominioId, "usuarios")) {
            contentType(ContentType.Application.Json)
            setBody(pessoa)
        }
    }

    /** Somente a própria conta: o servidor recusa alterar a de outra pessoa. */
    suspend fun atualizar(id: Long, usuario: Usuario) {
        api.enviar(HttpMethod.Put, "$caminho/$id") {
            contentType(ContentType.Application.Json)
            setBody(Perfil(usuario.nome, usuario.cpf, usuario.telefone, usuario.foto))
        }
    }

    suspend fun excluir(id: Long) {
        api.enviar(HttpMethod.Delete, "$caminho/$id")
    }
}
