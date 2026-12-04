package org.example.condominio.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import io.ktor.client.plugins.timeout
import io.ktor.client.request.accept
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.setBody
import io.ktor.client.statement.readRawBytes
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import org.example.condominio.data.remote.ApiClient
import org.example.condominio.data.remote.ApiException
import org.example.condominio.data.session.SessaoAuth
import org.example.condominio.presentation.imagem.ImagemSelecionada

private const val LIMITE_GUARDADAS = 40
private const val ESPERA_DE_FOTO_MS = 120_000L

/**
 * Fotografias guardadas no servidor. Toda chamada leva o token da sessão; nada é público. A cópia em
 * memória vale somente para o token e o condomínio atuais e é descartada quando eles mudam.
 */
class RepositorioRemotoImagem(private val api: ApiClient, private val sessao: SessaoAuth) {

    /** Muda a cada gravação ou remoção feita neste aparelho. */
    var alteracoes by mutableIntStateOf(0)
        private set

    private var contexto: Pair<String?, Long?>? = null
    private val guardadas = LinkedHashMap<String, ByteArray>()

    val contextoAtual: Pair<String?, Long?> get() = sessao.token to sessao.condominio

    val quantidadeGuardada get() = guardadas.size

    fun conferirContexto(): Pair<String?, Long?> {
        val atual = contextoAtual
        if (atual != contexto) {
            guardadas.clear()
            contexto = atual
        }
        return atual
    }

    /** [referencia] é a rota informada pela API, opcionalmente seguida de `#versão`. */
    suspend fun baixar(referencia: String): ByteArray {
        val pedido = conferirContexto()
        guardadas[referencia]?.let { return it }
        val bytes = api.enviar(HttpMethod.Get, rotaDe(referencia)) {
            accept(ContentType.Image.Any)
            timeout { requestTimeoutMillis = ESPERA_DE_FOTO_MS }
        }.readRawBytes()
        // Uma resposta que chega depois da troca de contexto não é entregue nem guardada.
        if (conferirContexto() != pedido) throw ApiException("A sessão ou o condomínio mudou.")
        guardadas[referencia] = bytes
        if (guardadas.size > LIMITE_GUARDADAS) guardadas.remove(guardadas.keys.first())
        return bytes
    }

    suspend fun enviar(rota: String, imagem: ImagemSelecionada) {
        val nome = imagem.nome.filter { it.isLetterOrDigit() && it.code < 128 || it in ".-_" }.take(80)
            .ifBlank { if (imagem.tipoMime == "image/png") "foto.png" else "foto.jpg" }
        api.enviar(HttpMethod.Post, rotaDe(rota)) {
            timeout { requestTimeoutMillis = ESPERA_DE_FOTO_MS }
            setBody(MultiPartFormDataContent(formData {
                append("arquivo", imagem.bytes, Headers.build {
                    append(HttpHeaders.ContentType, imagem.tipoMime)
                    append(HttpHeaders.ContentDisposition, "filename=\"$nome\"")
                })
            }))
        }
        esquecer(rota)
    }

    suspend fun remover(rota: String) {
        api.enviar(HttpMethod.Delete, rotaDe(rota))
        esquecer(rota)
    }

    private fun esquecer(rota: String) {
        val base = rotaDe(rota)
        guardadas.keys.filter { rotaDe(it) == base }.forEach { guardadas.remove(it) }
        alteracoes++
    }

    private fun rotaDe(referencia: String): String = referencia.substringBefore('#').also {
        if (!it.startsWith("/api/")) throw ApiException("Endereço de fotografia inválido.")
    }
}
