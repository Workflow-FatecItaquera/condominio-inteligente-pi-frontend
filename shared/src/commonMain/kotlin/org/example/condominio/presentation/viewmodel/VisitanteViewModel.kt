package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoVisitante
import org.example.condominio.domain.model.Visitante
import org.example.condominio.domain.model.VisitanteDados

/** ViewModel do CRUD de visitante: estado da listagem (na base) e dos campos do formulário. */
class VisitanteViewModel(private val repositorio: RepositorioRemotoVisitante) : CrudViewModel<Visitante>() {

    override suspend fun buscar() = repositorio.listar()

    override suspend fun remover(id: Long) = repositorio.excluir(id)

    // ----- Estado dos campos do formulário -----
    var nome by mutableStateOf("")
    var documento by mutableStateOf("")
    var telefone by mutableStateOf("")
    var email by mutableStateOf("")
    var foto by mutableStateOf("")

    // ----- Estado do formulário -----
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

    /** Prepara o formulário para um novo cadastro. */
    fun novo() {
        limparCampos()
        idEmEdicao = null
    }

    /** Preenche o formulário com os dados do item escolhido na listagem. */
    fun editar(item: Visitante) {
        limparCampos()
        idEmEdicao = item.id
        nome = item.nome
        documento = item.documento
        telefone = item.telefone.orEmpty()
        email = item.email.orEmpty()
        foto = item.foto.orEmpty()
    }

    fun limparCampos() {
        nome = ""
        documento = ""
        telefone = ""
        email = ""
        foto = ""
    }

    /** POST (novo) ou PUT (edição). */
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
                if (id == null) repositorio.criar(dados) else repositorio.atualizar(id, dados)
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

    private fun validar(): String? = when {
        nome.trim().length !in 3..100 -> "Informe o nome com 3 a 100 caracteres."
        documento.trim().length !in 5..20 -> "Informe o documento com 5 a 20 caracteres."
        telefone.isNotBlank() && telefone.trim().length !in 8..20 -> "O telefone precisa ter de 8 a 20 caracteres."
        email.isNotBlank() && '@' !in email -> "Informe um e-mail válido."
        foto.trim().length > 255 -> "A referência da foto aceita até 255 caracteres."
        else -> null
    }
}
