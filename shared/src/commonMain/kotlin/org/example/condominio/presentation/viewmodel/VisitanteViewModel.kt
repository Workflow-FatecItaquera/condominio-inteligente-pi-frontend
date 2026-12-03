package org.example.condominio.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import org.example.condominio.data.remote.mensagemAmigavel
import org.example.condominio.data.repository.RepositorioRemotoVisitante
import org.example.condominio.domain.model.Visitante
import org.example.condominio.util.paraDataHoraOuNull
import org.example.condominio.util.paraTextoIso

/**
 * ViewModel do CRUD de visitante: guarda os campos do formulário e grava as alterações na API.
 */
class VisitanteViewModel(private val repositorio: RepositorioRemotoVisitante) : ViewModel() {

    // ----- Estado dos campos do formulário -----
    var nome by mutableStateOf("")
    var email by mutableStateOf("")
    var documento by mutableStateOf("")
    var telefone by mutableStateOf("")
    var visitaAutorizada by mutableStateOf(false)
    var ultimaVisita by mutableStateOf("")
    var foto by mutableStateOf("")
    var dataRegistro by mutableStateOf("")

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
        nome = item.nome.orEmpty()
        email = item.email.orEmpty()
        documento = item.documento.orEmpty()
        telefone = item.telefone.orEmpty()
        visitaAutorizada = item.visitaAutorizada
        ultimaVisita = item.ultimaVisita?.paraTextoIso().orEmpty()
        foto = item.foto.orEmpty()
        dataRegistro = item.dataRegistro?.paraTextoIso().orEmpty()
    }

    fun limparCampos() {
        nome = ""
        email = ""
        documento = ""
        telefone = ""
        visitaAutorizada = false
        ultimaVisita = ""
        foto = ""
    }

    /** POST (novo) ou PUT (edição). */
    fun gravar(aoConcluir: () -> Unit) {
        if (carregando) return
        val edicao = idEmEdicao != null
        val erro = validar(edicao)
        if (erro != null) {
            mensagem = erro
            return
        }
        val entidade = montarEntidade(edicao)
        viewModelScope.launch {
            carregando = true
            try {
                val id = idEmEdicao
                if (id == null) repositorio.criar(entidade) else repositorio.atualizar(id, entidade)
                limparCampos()
                idEmEdicao = null
                carregando = false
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

    private fun validar(edicao: Boolean): String? {
        if (nome.isBlank()) return "Informe Nome."
        if (documento.isBlank()) return "Informe Documento."
        if (ultimaVisita.isNotBlank() && ultimaVisita.paraDataHoraOuNull() == null) return "Informe Data e hora da última visita no formato AAAA-MM-DDTHH:mm:ss."
        return null
    }

    private fun montarEntidade(edicao: Boolean): Visitante = Visitante(
        id = idEmEdicao,
        nome = nome.trim(),
        email = email.trim().ifBlank { null },
        documento = documento.trim(),
        telefone = telefone.trim().ifBlank { null },
        visitaAutorizada = visitaAutorizada,
        ultimaVisita = ultimaVisita.paraDataHoraOuNull(),
        foto = foto.trim().ifBlank { null }
    )
}
