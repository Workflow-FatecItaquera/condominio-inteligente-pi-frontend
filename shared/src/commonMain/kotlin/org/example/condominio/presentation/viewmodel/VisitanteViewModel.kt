package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoImagem
import org.example.condominio.data.repository.RepositorioRemotoVisitante
import org.example.condominio.domain.model.Visitante
import org.example.condominio.domain.model.VisitanteDados
import org.example.condominio.util.nomeDePessoaValido

class VisitanteViewModel(
    private val repositorio: RepositorioRemotoVisitante, imagens: RepositorioRemotoImagem
) : CrudViewModel<Visitante>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    var nome by mutableStateOf("")
    var documento by mutableStateOf("")
    var telefone by mutableStateOf("")
    var email by mutableStateOf("")
    /** Campo textual antigo: preservado nos registros que já o têm. */
    var foto by mutableStateOf("")
    val fotografia = EdicaoDeFoto(imagens)

    var carregando by mutableStateOf(false)
        private set
    var mensagem by mutableStateOf<String?>(null)
        private set
    var idEmEdicao by mutableStateOf<Long?>(null)
        private set

    val editando: Boolean
        get() = idEmEdicao != null

    fun dispensarMensagem() {
        mensagem = null
    }

    fun novo() {
        limparCampos()
        fotografia.abrir(null)
        idEmEdicao = null
    }

    fun editar(item: Visitante) {
        limparCampos()
        idEmEdicao = item.id
        nome = item.nome
        documento = item.documento
        telefone = item.telefone.orEmpty().filter(Char::isDigit)
        email = item.email.orEmpty()
        foto = item.foto.orEmpty()
        fotografia.abrir(item.referenciaDaFoto)
    }

    fun limparCampos() {
        nome = ""
        documento = ""
        telefone = ""
        email = ""
        foto = ""
        fotografia.limpar()
    }

    /**
     * A fotografia pendente é enviada depois, porque precisa do identificador. Se só ela falhar, o formulário
     * passa a editar o registro já gravado, para nova tentativa.
     */
    fun gravar(aoConcluir: () -> Unit) {
        if (carregando) return
        val erro = validar()
        if (erro != null) {
            mensagem = erro
            return
        }
        val dados = VisitanteDados(
            nome.trim(), documento.trim(), telefone.trim().ifBlank { null },
            email.trim().ifBlank { null }, foto.trim().ifBlank { null }
        )
        carregando = true
        viewModelScope.launch {
            try {
                val id = idEmEdicao
                val gravado = if (id == null) checkNotNull(repositorio.criar(dados).id)
                    else id.also { repositorio.atualizar(it, dados) }
                idEmEdicao = gravado
                if (fotografia.pendente) {
                    val removendo = fotografia.remover
                    try {
                        fotografia.aplicar(repositorio.rotaDaFoto(gravado))
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        mensagem = (if (id == null) "O visitante foi cadastrado" else "Os dados foram gravados") +
                            ", mas a fotografia não foi " + (if (removendo) "removida" else "gravada") + ". " +
                            e.mensagemAmigavel() + " Toque em Gravar para tentar novamente."
                        atualizarLista()
                        return@launch
                    }
                }
                limparCampos()
                idEmEdicao = null
                aoConcluir()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensagem = e.mensagemAmigavel()
            } finally {
                carregando = false
            }
        }
    }

    private fun emailValido(texto: String): Boolean {
        val arroba = texto.indexOf('@')
        return arroba > 0 && arroba == texto.lastIndexOf('@') && texto.indexOf('.', arroba) > arroba + 1 &&
            !texto.endsWith(".") && ' ' !in texto
    }

    private fun validar(): String? = when {
        !nomeDePessoaValido(nome) -> "Informe o nome com 3 a 100 letras, sem números ou símbolos."
        documento.trim().length !in 5..20 -> "Informe o documento com 5 a 20 caracteres."
        telefone.isNotBlank() && telefone.length !in 10..11 -> "Informe o telefone com DDD, 10 ou 11 dígitos."
        email.isNotBlank() && !emailValido(email.trim()) -> "Informe um e-mail válido, como nome@dominio.com."
        foto.trim().length > 255 -> "A referência da foto aceita até 255 caracteres."
        else -> null
    }
}
